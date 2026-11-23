package com.mdtlabs.coreplatform.userservice.util;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * UHIS-3601: UHIS-3487's {@code current_setting('app.pwd_key')} session GUC never reached
 * Postgres - pgbouncer's {@code ignore_startup_parameters} drops the startup option that was
 * supposed to set it, failing every password-column query. The migration's decrypt key is back
 * to a bound {@code Constants.CORE_PLATFORM} parameter. These run with a mocked
 * {@link JdbcTemplate} so they catch a regression back to the GUC without needing the real
 * disposable Postgres that {@link PasswordHashMigrationTest} requires.
 */
class PasswordHashMigrationQueryTest {

    private static final String MOBILE = "ab".repeat(63);

    private PasswordHashMigration job(JdbcTemplate jdbc) {
        var job = new PasswordHashMigration(jdbc);
        ReflectionTestUtils.setField(job, "passwordHashingEnabled", true);
        ReflectionTestUtils.setField(job, "batchSize", 10);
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
        assertArrayEquals(new Object[] {Constants.CORE_PLATFORM, 0L, 10}, args.getValue(),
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
        assertEquals(Constants.CORE_PLATFORM, args.getValue()[2]);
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
}
