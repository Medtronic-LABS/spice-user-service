package com.mdtlabs.coreplatform.userservice.bootstrap;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The baseline path against a real PostgreSQL (16, to also cover servers older than the one the baseline was dumped from).
 * Run with {@code mvn -Pintegration-tests verify}; it needs Docker.
 */
class BaselineMigrationStrategyIT {

    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

    @BeforeAll
    static void start() {
        POSTGRES.start();
    }

    @AfterAll
    static void stop() {
        POSTGRES.stop();
    }

    @BeforeEach
    void emptyDatabase() throws SQLException {
        sql("DROP SCHEMA public CASCADE", "CREATE SCHEMA public");
    }

    /** The settings the service uses (application.yml), plus any extra locations. */
    private static Flyway flyway(String... extraLocations) {
        String[] locations = Stream.concat(Stream.of("classpath:db/migration"), Stream.of(extraLocations))
                .toArray(String[]::new);
        return Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations(locations).baselineOnMigrate(true).outOfOrder(true).validateOnMigrate(false)
                .ignoreMigrationPatterns("*:missing", "*:future").load();
    }

    private static void sql(String... statements) throws SQLException {
        try (Connection connection = connection(); Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        }
    }

    private static Connection connection() throws SQLException {
        return DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    }

    private static List<String> column(String query) throws SQLException {
        try (Connection connection = connection(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(query)) {
            var values = new java.util.ArrayList<String>();
            while (result.next()) {
                values.add(result.getString(1));
            }
            return values;
        }
    }

    private static long count(String table) throws SQLException {
        return Long.parseLong(column("SELECT count(*) FROM public.\"" + table + "\"").get(0));
    }

    @Test
    void anEmptyDatabaseGetsTheBaselineAndNothingElse() throws SQLException {
        new BaselineMigrationStrategy().migrate(flyway());

        assertEquals(List.of("SUPER_USER", "JOB_USER"), column("SELECT name FROM role ORDER BY id"));
        assertEquals(0, count("user"), "no account comes from the baseline");
        assertEquals(0, count("country"));
        assertEquals(0, count("menu"));
        assertEquals(List.of("OPEN_URI"), column("SELECT DISTINCT type FROM api_role_permission"));
        // One history row: the baseline, at the version of the latest migration. None of the 267 migrations ran.
        assertEquals(List.of("BASELINE|2026.12.17.000"),
                column("SELECT type || '|' || version FROM flyway_schema_history ORDER BY installed_rank"));
    }

    @Test
    void aMigrationNewerThanTheBaselineStillRuns() throws SQLException {
        new BaselineMigrationStrategy().migrate(flyway("classpath:db/test-migration"));

        assertEquals(List.of("after_baseline_marker"),
                column("SELECT table_name FROM information_schema.tables WHERE table_name = 'after_baseline_marker'"));
        assertEquals(List.of("BASELINE|2026.12.17.000", "SQL|2099.01.01.000"),
                column("SELECT type || '|' || version FROM flyway_schema_history ORDER BY installed_rank"));
        assertEquals(2, count("role"));
    }

    @Test
    void aDatabaseThatAlreadyHasItsHistoryIsLeftAlone() throws SQLException {
        flyway().migrate(); // an existing deployment: every migration, with its seed data
        long roles = count("role");
        long history = count("flyway_schema_history");
        assertTrue(roles > 2 && count("user") > 0);

        new BaselineMigrationStrategy().migrate(flyway());

        assertEquals(roles, count("role"));
        assertEquals(history, count("flyway_schema_history"));
        assertTrue(column("SELECT type FROM flyway_schema_history WHERE type = 'BASELINE'").isEmpty());
    }

    @Test
    void replicasStartingTogetherApplyItOnce() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        try {
            List<Callable<Boolean>> starts = List.of(
                    () -> run(), () -> run(), () -> run());
            for (Future<Boolean> start : pool.invokeAll(starts)) {
                assertTrue(start.get());
            }
        } finally {
            pool.shutdownNow();
        }

        assertEquals(2, count("role"));
        assertEquals(1, count("flyway_schema_history"));
    }

    private static boolean run() {
        new BaselineMigrationStrategy().migrate(flyway());
        return true;
    }

    @Test
    void aFailureLeavesTheDatabaseEmptyAndSaysSo() throws SQLException {
        // A read-only database makes the baseline's first DDL statement fail, after the lock and the empty check.
        sql("ALTER DATABASE " + POSTGRES.getDatabaseName() + " SET default_transaction_read_only = on");
        try {
            var failure = assertThrows(RuntimeException.class, () -> new BaselineMigrationStrategy().migrate(flyway()));
            assertFalse(failure.getMessage().isBlank());
        } finally {
            // New sessions are read-only until the database setting is reset, so lift it for this one first.
            sql("SET default_transaction_read_only = off",
                    "ALTER DATABASE " + POSTGRES.getDatabaseName() + " RESET default_transaction_read_only");
        }

        assertEquals(0L, Long.parseLong(column("SELECT count(*) FROM information_schema.tables "
                + "WHERE table_schema = 'public'").get(0)), "nothing is left behind");
    }
}
