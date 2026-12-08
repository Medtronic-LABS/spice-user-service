package com.mdtlabs.coreplatform.userservice.util;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials;

/**
 * One-time migration of legacy (pgcrypto-encrypted) credentials to Argon2id hashes.
 * <p>
 * Runs at startup only when {@code app.password-migration.enabled=true}, on a background thread so a large
 * user table cannot delay readiness or trip startup probes. Each row is converted with a
 * single conditional UPDATE that re-checks the legacy credential it read, so a concurrent password
 * reset, or another replica running the same job, is never overwritten and the job is safe to re-run.
 * </p>
 */
@Component
@ConditionalOnProperty(name = "app.password-migration.enabled", havingValue = "true")
public class PasswordHashMigration implements ApplicationRunner {

    private static final String SELECT_BATCH = "SELECT id, public.pgp_sym_decrypt(password::bytea, ?) AS credential "
            + "FROM public.\"user\" WHERE password_hash IS NULL AND password IS NOT NULL AND id > ? "
            + "ORDER BY id LIMIT ?";

    private static final String MIGRATE_ROW = "UPDATE public.\"user\" SET password_hash = ?, password = NULL "
            + "WHERE id = ? AND password_hash IS NULL AND public.pgp_sym_decrypt(password::bytea, ?) = ?";

    private final JdbcTemplate jdbcTemplate;

    @Value("${app.password-hashing-enabled:false}")
    private boolean passwordHashingEnabled;

    @Value("${app.password-migration.batch-size:200}")
    private int batchSize;

    /**
     * Key of the legacy pgcrypto column (UHIS-3487). Optional so a missing value never blocks
     * startup; the job refuses to run without it. Passed as a bound JDBC parameter, which works
     * through pgbouncer in transaction mode (unlike session settings).
     */
    @Value("${app.password-migration.key:}")
    private String legacyKey;

    /** The running job, exposed for tests. */
    volatile Thread worker;

    public PasswordHashMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!passwordHashingEnabled) {
            // Otherwise new legacy-format passwords keep being written behind the job.
            Logger.logError("[PASSWORD-MIGRATION] Refusing to run: app.password-hashing-enabled is false");
            return;
        }
        if (legacyKey == null || legacyKey.isBlank()) {
            Logger.logError("[PASSWORD-MIGRATION] Refusing to run: app.password-migration.key is not set");
            return;
        }
        // Daemon thread: a pod shutdown mid-run is fine because every row is converted atomically and the job is re-runnable.
        worker = new Thread(this::runAndLog, "password-hash-migration");
        worker.setDaemon(true);
        worker.start();
    }

    private void runAndLog() {
        try {
            int[] result = migrate();
            Logger.logInfo(String.format("[PASSWORD-MIGRATION] migrated=%d skipped=%d", result[0], result[1]));
        } catch (RuntimeException exception) {
            Logger.logError("[PASSWORD-MIGRATION] Failed, will resume on next start: " + exception.getMessage());
        }
    }

    /**
     * @return {migrated, skipped}; skipped rows hold a credential PasswordCredentials rejects
     *         (blank or over 128 characters) and keep their legacy value.
     */
    int[] migrate() {
        int migrated = 0;
        int skipped = 0;
        long lastId = 0;
        while (true) {
            List<Map<String, Object>> batch =
                    jdbcTemplate.queryForList(SELECT_BATCH, legacyKey, lastId, batchSize);
            if (batch.isEmpty()) {
                return new int[] {migrated, skipped};
            }
            for (Map<String, Object> row : batch) {
                long id = ((Number) row.get("id")).longValue();
                String credential = (String) row.get("credential");
                lastId = id;
                if (!PasswordCredentials.isAcceptable(credential)) {
                    skipped++;
                    Logger.logError(String.format("[PASSWORD-MIGRATION] Skipping user id=%d: unacceptable credential", id));
                    continue;
                }
                String hash = PasswordCredentials.encoder().encode(PasswordCredentials.canonicalize(credential));
                migrated += jdbcTemplate.update(MIGRATE_ROW, hash, id, legacyKey, credential);
            }
        }
    }
}
