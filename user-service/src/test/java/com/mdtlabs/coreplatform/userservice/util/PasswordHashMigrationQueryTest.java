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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * UHIS-3487: the migration's decrypt key now comes from {@code current_setting('app.pwd_key')}
 * baked into the SQL text, not a bound {@code Constants.CORE_PLATFORM} parameter. These run with
 * a mocked {@link JdbcTemplate} so they catch a regression back to a literal/bound key without
 * needing the real disposable Postgres that {@link PasswordHashMigrationTest} requires.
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
    void selectDecryptsViaTheSessionGucWithNoKeyParameterBound() {
        var jdbc = Mockito.mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString(), any(Object[].class))).thenReturn(List.of());
        var job = job(jdbc);

        int[] result = job.migrate();

        assertArrayEquals(new int[] {0, 0}, result);
        var sql = ArgumentCaptor.forClass(String.class);
        var args = ArgumentCaptor.forClass(Object[].class);
        verify(jdbc).queryForList(sql.capture(), args.capture());
        assertTrue(sql.getValue().contains("current_setting('app.pwd_key')"),
                "SELECT must decrypt via the session GUC, not a literal/bound key");
        assertArrayEquals(new Object[] {0L, 10}, args.getValue(),
                "only lastId and batchSize should be bound - no key parameter");
    }

    @Test
    void updateDecryptsViaTheSessionGucWithNoKeyParameterBound() {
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
        assertTrue(sql.getValue().contains("current_setting('app.pwd_key')"),
                "UPDATE must decrypt via the session GUC, not a literal/bound key");
        assertEquals(3, args.getValue().length,
                "only hash, id, credential should be bound - no key parameter");
        assertEquals(1L, args.getValue()[1]);
        assertEquals(MOBILE, args.getValue()[2]);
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
