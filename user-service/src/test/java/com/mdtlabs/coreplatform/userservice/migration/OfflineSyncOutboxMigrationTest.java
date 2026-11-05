package com.mdtlabs.coreplatform.userservice.migration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class OfflineSyncOutboxMigrationTest {

    @Test
    void syncIdIndexIsNotPartialAndPublishedRowsHaveTheirOwnIndex() throws Exception {
        String sql = Files.readString(Path.of(
                "src/main/resources/db/migration/V2026_10_30_000__ADD_OFFLINE_SYNC_OUTBOX.sql"));
        String syncIdIndex = statement(sql, "CREATE INDEX IF NOT EXISTS idx_offline_sync_outbox_sync_id");
        assertTrue(syncIdIndex.contains("(offline_sync_id)"));
        assertFalse(syncIdIndex.contains("WHERE"));

        String publishedIndex = statement(sql, "CREATE INDEX IF NOT EXISTS idx_offline_sync_outbox_published");
        assertTrue(publishedIndex.contains("(published_at, id)"));
        assertTrue(publishedIndex.contains("WHERE publish_status = 'PUBLISHED'"));
    }

    private static String statement(String sql, String start) {
        int from = sql.indexOf(start);
        assertTrue(from >= 0, start);
        return sql.substring(from, sql.indexOf(';', from));
    }
}
