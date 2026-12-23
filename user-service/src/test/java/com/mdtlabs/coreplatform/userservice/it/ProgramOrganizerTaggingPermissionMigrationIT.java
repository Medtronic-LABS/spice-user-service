package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * <p>
 * UHIS-3774: checks, against the real Flyway-migrated Postgres, the rows V2026_12_11_004 grants on both hops
 * of the Program Organizer and Shasthya Kormi tagging lookups. MULTI_DISTRICT_ADMIN is not granted by
 * V2026_12_11_004 but by V2026_12_13_000 (UHIS-3796), so the final rows hold it too.
 * </p>
 */
class ProgramOrganizerTaggingPermissionMigrationIT extends AbstractUserServiceIT {

    private static final List<String> ROLES = List.of("SUPER_ADMIN", "REGION_ADMIN", "DISTRICT_ADMIN",
            "CHIEFDOM_ADMIN", "HEALTH_FACILITY_ADMIN", "AREA_MANAGER", "DIVISIONAL_MANAGER", "HO");

    @ParameterizedTest
    @CsvSource({
            "/program-organizers/by-village-ids, ADMIN_SERVICE",
            "/user/program-organizers-by-village-ids, USER_SERVICE",
            "/shasthya-kormi/link-status, ADMIN_SERVICE",
            "/user/shasthya-kormi/link-status, USER_SERVICE"
    })
    void lookupIsGrantedToEveryAdminRoleOnce(String api, String serviceName) {
        Map<String, Object> row = jdbc.queryForMap(
                "SELECT is_active, is_deleted, type FROM api_role_permission"
                        + " WHERE method = 'POST' AND api = ? AND service_name = ?", api, serviceName);
        assertTrue((Boolean) row.get("is_active"));
        assertFalse((Boolean) row.get("is_deleted"));
        assertEquals("API_PERMISSION", row.get("type"));

        List<String> roles = jdbc.queryForList(
                "SELECT unnest(roles) FROM api_role_permission"
                        + " WHERE method = 'POST' AND api = ? AND service_name = ?", String.class, api, serviceName);
        assertTrue(roles.containsAll(ROLES), () -> api + " is missing roles: " + roles);
        assertEquals(roles.size(), roles.stream().distinct().count(), () -> api + " has duplicate roles: " + roles);
        assertTrue(roles.contains("MULTI_DISTRICT_ADMIN"), () -> api + " is missing MULTI_DISTRICT_ADMIN: " + roles);
    }
}
