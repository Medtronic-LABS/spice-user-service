package com.mdtlabs.coreplatform.userservice.util;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PasswordHashMigrationRunnerTest {

    private PasswordHashMigration job(JdbcTemplate jdbc, boolean hashingEnabled) {
        var job = new PasswordHashMigration(jdbc);
        ReflectionTestUtils.setField(job, "passwordHashingEnabled", hashingEnabled);
        ReflectionTestUtils.setField(job, "batchSize", 10);
        ReflectionTestUtils.setField(job, "legacyKey", "test-legacy-key");
        return job;
    }

    @Test
    void startupReturnsWhileTheMigrationIsStillRunning() throws Exception {
        var jdbc = Mockito.mock(JdbcTemplate.class);
        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        when(jdbc.queryForList(anyString(), any(Object[].class))).thenAnswer(invocation -> {
            started.countDown();
            release.await(10, TimeUnit.SECONDS);
            return List.<Map<String, Object>>of();
        });
        var job = job(jdbc, true);

        job.run(new DefaultApplicationArguments());

        assertTrue(started.await(5, TimeUnit.SECONDS));
        assertTrue(job.worker.isAlive(), "run() must not wait for the migration");
        assertTrue(job.worker.isDaemon());
        release.countDown();
        job.worker.join(5000);
        assertFalse(job.worker.isAlive());
    }

    @Test
    void failureIsContainedAndDoesNotStopTheApplication() throws Exception {
        var jdbc = Mockito.mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString(), any(Object[].class))).thenThrow(new IllegalStateException("db down"));
        var job = job(jdbc, true);

        assertDoesNotThrow(() -> job.run(new DefaultApplicationArguments()));
        job.worker.join(5000);
        assertFalse(job.worker.isAlive());
    }

    @Test
    void refusesToRunWhileHashingIsDisabled() {
        var jdbc = Mockito.mock(JdbcTemplate.class);
        var job = job(jdbc, false);

        job.run(new DefaultApplicationArguments());

        assertNull(job.worker);
        verify(jdbc, never()).queryForList(anyString(), any(Object[].class));
    }
}
