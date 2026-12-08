package com.mdtlabs.coreplatform.userservice.util;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The migration's decrypt key must be bound as a JDBC parameter (UHIS-3601: a session GUC is
 * dropped by pgbouncer) and come from configuration, not a code constant (UHIS-3487). These run
 * with a mocked {@link JdbcTemplate}, so they need no database.
 */
class PasswordHashMigrationQueryTest {

    private static final String MOBILE = "ab".repeat(63);
    private static final String KEY = "test-legacy-key";

    private PasswordHashMigration job(JdbcTemplate jdbc) {
        var job = new PasswordHashMigration(jdbc);
        ReflectionTestUtils.setField(job, "passwordHashingEnabled", true);
        ReflectionTestUtils.setField(job, "batchSize", 10);
        ReflectionTestUtils.setField(job, "legacyKey", KEY);
        return job;
    }

    @Test
    void selectDecryptsWithTheKeyBoundAsAParameter() {
        var jdbc = Mockito.mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString(), any(Object[].class))).thenReturn(List.of());
        var job = job(jdbc);

        int[] result = job.migrate();

        assertArrayEquals(new int[] {0, 0}, result);
        var sql = ArgumentCaptor.forClass(String.class);
        var args = ArgumentCaptor.forClass(Object[].class);
        verify(jdbc).queryForList(sql.capture(), args.capture());
        assertTrue(sql.getValue().contains("pgp_sym_decrypt(password::bytea, ?)"),
                "SELECT must decrypt with the key bound as a parameter, not a session GUC");
        assertArrayEquals(new Object[] {KEY, 0L, 10}, args.getValue(),
                "key, lastId and batchSize should be bound in that order");
    }

    @Test
    void updateDecryptsWithTheKeyBoundAsAParameter() {
        var jdbc = Mockito.mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString(), any(Object[].class)))
                .thenReturn(List.of(Map.of("id", 1L, "credential", MOBILE)))
                .thenReturn(List.of());
        when(jdbc.update(anyString(), any(Object[].class))).thenReturn(1);
        var job = job(jdbc);

        int[] result = job.migrate();

        assertArrayEquals(new int[] {1, 0}, result);
        var sql = ArgumentCaptor.forClass(String.class);
        var args = ArgumentCaptor.forClass(Object[].class);
        verify(jdbc).update(sql.capture(), args.capture());
        assertTrue(sql.getValue().contains("pgp_sym_decrypt(password::bytea, ?)"),
                "UPDATE must decrypt with the key bound as a parameter, not a session GUC");
        assertEquals(4, args.getValue().length,
                "hash, id, key and credential should be bound");
        assertEquals(1L, args.getValue()[1]);
        assertEquals(KEY, args.getValue()[2]);
        assertEquals(MOBILE, args.getValue()[3]);
    }

    @Test
    void skipsAnUnacceptableCredentialWithoutCallingUpdate() {
        var jdbc = Mockito.mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString(), any(Object[].class)))
                .thenReturn(List.of(Map.of("id", 4L, "credential", "x".repeat(129))))
                .thenReturn(List.of());
        var job = job(jdbc);

        int[] result = job.migrate();

        assertArrayEquals(new int[] {0, 1}, result);
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void refusesToRunWithoutAConfiguredKey() {
        var jdbc = Mockito.mock(JdbcTemplate.class);
        for (String key : new String[] {null, "", "   "}) {
            var job = job(jdbc);
            ReflectionTestUtils.setField(job, "legacyKey", key);

            job.run(null);

            assertNull(job.worker, "the job must not start without app.password-migration.key");
        }
        verify(jdbc, never()).queryForList(anyString(), any(Object[].class));
    }
}
