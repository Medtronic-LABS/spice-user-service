package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * <p>
 * UHIS-3896: checks, against the real Flyway-migrated Postgres, that V2026_12_15_001 moves both
 * telecounselor roles from {@code DIVISION} to {@code DISTRICT} and changes no other role's level.
 * </p>
 */
class TelecounselorGeoScopeMigrationIT extends AbstractUserServiceIT {

    @Test
    void bothTelecounselorRolesAreDistrictScoped() {
        assertEquals("DISTRICT", geoScopeLevelOf("TECHNICAL_TELECOUNSELOR"));
        assertEquals("DISTRICT", geoScopeLevelOf("NON_TECHNICAL_TELECOUNSELOR"));
    }

    @Test
    void noRoleIsDivisionScopedAnyMore() {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM role WHERE geo_scope_level = 'DIVISION' AND is_deleted = false", Integer.class);
        assertEquals(0, count);
    }

    /**
     * The other seeded geo-scoped roles keep their levels. Checked role by role rather than as the full set,
     * because other IT classes share this database and may add their own test roles.
     */
    @Test
    void otherGeoScopedRolesAreUnchanged() {
        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("AREA_MANAGER", "CHIEFDOM");
        expected.put("HE", "CHIEFDOM");
        expected.put("DIVISIONAL_MANAGER", "DISTRICT");
        expected.put("HO", "DISTRICT");
        expected.put("MULTI_DISTRICT_ADMIN", "DISTRICT");

        Map<String, String> actual = new LinkedHashMap<>();
        expected.keySet().forEach(roleName -> actual.put(roleName, geoScopeLevelOf(roleName)));

        assertEquals(expected, actual);
    }

    private String geoScopeLevelOf(String roleName) {
        return jdbc.queryForObject("SELECT geo_scope_level FROM role WHERE name = ? AND is_deleted = false",
                String.class, roleName);
    }
}
