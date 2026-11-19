package com.mdtlabs.coreplatform.userservice.bootstrap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BaselineMigrationStrategyTest {

    @Test
    void theVersionIsTheNumberPartOfTheFileName() {
        assertEquals("2026_11_05_000", BaselineMigrationStrategy.versionOf("V2026_11_05_000__baseline_schema.sql"));
        assertEquals("1", BaselineMigrationStrategy.versionOf("V1__required_data.sql"));
    }

    @Test
    void aFileThatIsNotNamedLikeAMigrationIsRejected() {
        assertThrows(IllegalStateException.class, () -> BaselineMigrationStrategy.versionOf("baseline_schema.sql"));
        assertThrows(IllegalStateException.class, () -> BaselineMigrationStrategy.versionOf("V2026_11_05_000_schema.sql"));
        assertThrows(IllegalStateException.class, () -> BaselineMigrationStrategy.versionOf("V2026_11_05_000__schema.txt"));
    }
}
