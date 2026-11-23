package com.mdtlabs.coreplatform.userservice.util;

import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials;

import static org.junit.jupiter.api.Assertions.*;

/** Only run against the disposable database documented in docs/PASSWORD_HASHING_ROLLOUT.md. */
@EnabledIfSystemProperty(named = "password.test.jdbc.url", matches = "jdbc:postgresql://127.0.0.1:55433/uhis1033_test")
class PasswordHashMigrationTest {

    private static final String WEB = "00" + "ab".repeat(63);
    private static final String MOBILE = "ab".repeat(63);

    /**
     * Disposable per-test key (UHIS-3487). The job and the {@code User} entity's
     * {@code @ColumnTransformer} both decrypt via {@code current_setting('app.pwd_key')} rather than
     * a literal, so every connection to this test database - however it was opened - needs that GUC
     * set. {@code ALTER DATABASE ... SET} stores it as the database's session default, which a plain
     * {@code SET} on one connection would not do.
     */
    private static final String TEST_KEY = "uhis-3487-test-key";

    private static void setPwdKey(JdbcTemplate jdbc) {
        jdbc.execute("ALTER DATABASE uhis1033_test SET app.pwd_key = '" + TEST_KEY + "'");
    }

    public static class TestDialect extends org.hibernate.dialect.PostgreSQLDialect {
        @Override
        protected void registerColumnTypes(org.hibernate.boot.model.TypeContributions contributions,
                                           org.hibernate.service.ServiceRegistry registry) {
            super.registerColumnTypes(contributions, registry);
            // Existing JsonBinaryType entity fields omit columnDefinition; production uses Flyway.
            contributions.getTypeConfiguration().getDdlTypeRegistry().addDescriptor(
                    new org.hibernate.type.descriptor.sql.internal.DdlTypeImpl(
                            org.hibernate.type.SqlTypes.OTHER, "jsonb", this));
        }
    }

    private static DriverManagerDataSource dataSource() {
        return new DriverManagerDataSource(System.getProperty("password.test.jdbc.url"), "postgres", "uhis1033-test");
    }

    private static String encrypt(String value) {
        return "pgp_sym_encrypt('" + value + "', '" + TEST_KEY + "')";
    }

    @Test
    void migratesLegacyRowsAndLeavesEverythingElseAlone() throws Exception {
        var dataSource = dataSource();
        var jdbc = new JdbcTemplate(dataSource);
        setPwdKey(jdbc);
        jdbc.execute("CREATE TABLE public.\"user\" (id BIGINT PRIMARY KEY, password BYTEA)");
        try {
            jdbc.execute("INSERT INTO public.\"user\" VALUES (1, " + encrypt(MOBILE) + ")");
            jdbc.execute("INSERT INTO public.\"user\" VALUES (2, " + encrypt(WEB) + ")");
            jdbc.execute("INSERT INTO public.\"user\" VALUES (3, NULL)");
            jdbc.execute("INSERT INTO public.\"user\" VALUES (4, " + encrypt("x".repeat(129)) + ")");
            jdbc.execute("INSERT INTO public.\"user\" VALUES (5, " + encrypt("legacy-non-hex") + ")");
            try (var connection = dataSource.getConnection()) {
                ScriptUtils.executeSqlScript(connection, new FileSystemResource(
                        "src/main/resources/db/migration/V2026_10_12_001__ADD_PASSWORD_HASH.sql"));
            }

            var job = new PasswordHashMigration(jdbc);
            ReflectionTestUtils.setField(job, "batchSize", 2);
            assertArrayEquals(new int[] {3, 1}, job.migrate());

            User migrated = new User();
            migrated.setPasswordHash(jdbc.queryForObject(
                    "SELECT password_hash FROM public.\"user\" WHERE id = 1", String.class));
            assertTrue(PasswordCredentials.matches(migrated, WEB));
            assertTrue(PasswordCredentials.matches(migrated, MOBILE));
            assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM public.\"user\" "
                    + "WHERE password_hash IS NOT NULL AND password IS NOT NULL", Integer.class));
            assertNull(jdbc.queryForObject("SELECT password_hash FROM public.\"user\" WHERE id = 3", String.class));
            assertNull(jdbc.queryForObject("SELECT password_hash FROM public.\"user\" WHERE id = 4", String.class));
            assertEquals("x".repeat(129), jdbc.queryForObject("SELECT pgp_sym_decrypt(password, '"
                    + TEST_KEY + "') FROM public.\"user\" WHERE id = 4", String.class));

            // Re-running only revisits the skipped row.
            assertArrayEquals(new int[] {0, 1}, job.migrate());
        } finally {
            jdbc.execute("DROP TABLE public.\"user\"");
        }
    }

    @Test
    void doesNotOverwriteAResetThatLandsBetweenReadAndWrite() {
        var jdbc = new JdbcTemplate(dataSource());
        setPwdKey(jdbc);
        jdbc.execute("CREATE TABLE public.\"user\" (id BIGINT PRIMARY KEY, password BYTEA, password_hash TEXT)");
        try {
            jdbc.execute("INSERT INTO public.\"user\" VALUES (1, " + encrypt(MOBILE) + ", NULL)");
            // A reset commits a new credential after the job has read the old one.
            jdbc.execute("UPDATE public.\"user\" SET password = " + encrypt("reset-credential") + " WHERE id = 1");
            int updated = jdbc.update("UPDATE public.\"user\" SET password_hash = ?, password = NULL "
                            + "WHERE id = ? AND password_hash IS NULL AND public.pgp_sym_decrypt(password::bytea, "
                            + "current_setting('app.pwd_key')) = ?",
                    "stale-hash", 1, MOBILE);
            assertEquals(0, updated);
            assertNull(jdbc.queryForObject("SELECT password_hash FROM public.\"user\" WHERE id = 1", String.class));
        } finally {
            jdbc.execute("DROP TABLE public.\"user\"");
        }
    }

    @Test
    void staleProfileSaveDoesNotRestoreAnOldCredential() {
        setPwdKey(new JdbcTemplate(dataSource()));
        var factory = new LocalContainerEntityManagerFactoryBean();
        factory.setDataSource(dataSource());
        factory.setPackagesToScan("com.mdtlabs.coreplatform.commonservice.common.model.entity");
        factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        factory.setJpaPropertyMap(Map.of("hibernate.hbm2ddl.auto", "create-drop",
                "hibernate.dialect", TestDialect.class.getName()));
        factory.afterPropertiesSet();
        try (EntityManagerFactory emf = factory.getObject();
             EntityManager profile = emf.createEntityManager();
             EntityManager reset = emf.createEntityManager()) {
            profile.getTransaction().begin();
            User user = new User();
            user.setUsername("password-test");
            user.setPassword(MOBILE);
            profile.persist(user);
            profile.getTransaction().commit();
            profile.clear();

            profile.getTransaction().begin();
            User stale = profile.find(User.class, user.getId());
            reset.getTransaction().begin();
            PasswordCredentials.replace(reset.find(User.class, user.getId()), "cd".repeat(64), true);
            reset.getTransaction().commit();

            stale.setFirstName("Updated");
            profile.getTransaction().commit();
            profile.clear();

            User stored = profile.find(User.class, user.getId());
            assertEquals("Updated", stored.getFirstName());
            assertNull(stored.getPassword());
            assertTrue(PasswordCredentials.matches(stored, "cd".repeat(64)));
            assertFalse(PasswordCredentials.matches(stored, MOBILE));
        } finally {
            factory.destroy();
        }
    }
}
