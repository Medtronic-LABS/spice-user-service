package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

/**
 * <p>
 * UHIS-4153: checks, against the real Flyway-migrated Postgres, that V2026_12_28_000 removes the medication import of
 * V2026_03_12_000 from meta_code_details and nothing else.
 * </p>
 */
class RemoveUnusedMedicationMetaCodesMigrationIT extends AbstractUserServiceIT {

    private static final String MIGRATION =
            "db/migration/V2026_12_28_000__REMOVE_UNUSED_MEDICATION_META_CODES.sql";

    private static final String IMPORTED = "SELECT count(*) FROM meta_code_details"
            + " WHERE created_at >= TIMESTAMPTZ '2025-03-06 00:00:00+00'"
            + " AND created_at < TIMESTAMPTZ '2025-03-07 00:00:00+00'";

    private static final String ALL = "SELECT count(*) FROM meta_code_details";

    @Test
    void noRowOfTheMedicationImportSurvivesAndOtherRowsDo() {
        assertEquals(0, count(IMPORTED));
        assertTrue(count(ALL) > 0);
    }

    @Test
    void onlyRowsWithTheImportDateAndShapeAreDeleted() throws IOException {
        try {
            insert("it-imported", null, "2025-03-06 12:00:00+00");
            insert("it-other-date", null, "2025-03-07 00:00:00+00");
            insert("it-workflow-row", "ncd", "2025-03-06 12:00:00+00");
            int before = count(ALL);

            int deleted = jdbc.update(StreamUtils.copyToString(new ClassPathResource(MIGRATION).getInputStream(),
                    StandardCharsets.UTF_8));

            assertEquals(1, deleted);
            assertEquals(before - 1, count(ALL));
            assertEquals(0, count("SELECT count(*) FROM meta_code_details WHERE name = 'it-imported'"));
        } finally {
            jdbc.update("DELETE FROM meta_code_details WHERE name LIKE 'it-%'");
        }
    }

    private void insert(String name, String workflow, String createdAt) {
        jdbc.update("INSERT INTO meta_code_details (name, codes, workflow, created_by, updated_by, created_at,"
                + " updated_at, is_active, is_deleted) VALUES (?, '[{\"code\": \"1\", \"system\":"
                + " \"http://snomed.info/sct\"}]', ?, 1, 1, CAST(? AS timestamptz), now(), true, false)",
                name, workflow, createdAt);
    }

    private int count(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }
}
