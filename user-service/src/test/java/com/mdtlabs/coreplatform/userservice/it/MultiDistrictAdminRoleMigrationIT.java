package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * <p>
 * UHIS-3794 / UHIS-3796: checks, against the real Flyway-migrated Postgres, the rows seeded for the
 * {@code MULTI_DISTRICT_ADMIN} ("DSO") role by V2026_12_11_000, V2026_12_11_002, V2026_12_11_003 and
 * V2026_12_13_000.
 * The Bangladesh {@code country_role} row (V2026_12_11_001) is not asserted: a fresh test database has no
 * country with {@code region_code = 'BD'}, so that migration correctly inserts nothing here.
 * </p>
 */
class MultiDistrictAdminRoleMigrationIT extends AbstractUserServiceIT {

    private static final String ROLE_NAME = "MULTI_DISTRICT_ADMIN";

    @Test
    void roleIsSeededAtLevel11WithDistrictScope() {
        Map<String, Object> role = jdbc.queryForMap(
                "SELECT level, geo_scope_level, suite_access_name, group_name, app_types::text AS app_types"
                        + " FROM role WHERE name = ? AND is_deleted = false", ROLE_NAME);

        assertEquals(11, ((Number) role.get("level")).intValue());
        assertEquals("DISTRICT", role.get("geo_scope_level"));
        assertEquals("admin", role.get("suite_access_name"));
        assertEquals("SPICE", role.get("group_name"));
        assertEquals("{COMMUNITY}", role.get("app_types"));
    }

    @Test
    void noRoleNamedDsoExists() {
        Integer count = jdbc.queryForObject("SELECT count(*) FROM role WHERE name = 'DSO'", Integer.class);
        assertEquals(0, count);
    }

    @Test
    void menuIsCountryIndependentAndHasOnlyTheSixRegionEntries() {
        Map<String, Object> menu = jdbc.queryForMap(
                "SELECT country_id, app_types::text AS app_types FROM menu"
                        + " WHERE role_name = ? AND is_deleted = false", ROLE_NAME);
        assertNull(menu.get("country_id"));
        assertEquals("{COMMUNITY}", menu.get("app_types"));

        List<String> entries = jdbc.queryForList(
                "SELECT e->>'name' FROM menu m, jsonb_array_elements(m.menu::jsonb->0->'BY_REGION') e"
                        + " WHERE m.role_name = ? ORDER BY (e->>'order')::int", String.class, ROLE_NAME);
        assertEquals(List.of("REGION", "BRANCH", "LAB_TEST_DATABASE_BY_REGION", "MEDICATION_DATABASE_BY_REGION",
                "HEALTH_FACILITY_BY_REGION", "USERS_BY_REGION"), entries);
    }

    @Test
    void baseAndModuleApiPermissionsAreGrantedOnce() {
        // 8 base rows (V2026_12_11_003) + 99 module rows (V2026_12_13_000) - PUT /organization/update (V2026_12_18_000).
        Integer granted = jdbc.queryForObject(
                "SELECT count(*) FROM api_role_permission WHERE ? = ANY(roles) AND is_deleted = false",
                Integer.class, ROLE_NAME);
        assertEquals(106, granted);

        Integer duplicated = jdbc.queryForObject(
                "SELECT count(*) FROM api_role_permission a"
                        + " WHERE (SELECT count(*) FROM unnest(a.roles) r WHERE r = ?) > 1",
                Integer.class, ROLE_NAME);
        assertEquals(0, duplicated);
    }

    @ParameterizedTest
    @CsvSource({
            "POST,   /branch/create,                   ADMIN_SERVICE",
            "PUT,    /branch/update,                   ADMIN_SERVICE",
            "GET,    /branch/{id},                     ADMIN_SERVICE",
            "POST,   /medication/list,                 ADMIN_SERVICE",
            "POST,   /lab-test-customization/list,     ADMIN_SERVICE",
            "POST,   /region-details/upload-file,      ADMIN_SERVICE",
            "POST,   /healthfacility/create,           ADMIN_SERVICE",
            "PUT,    /healthfacility/user-update,      ADMIN_SERVICE",
            "POST,   /organization/add-user,           USER_SERVICE",
            "POST,   /organization/create,             FHIR_MAPPER_SERVICE",
            // Internal hops made with the caller's token: without them the top-level call returns 401.
            "POST,   /user/create,                     FHIR_MAPPER_SERVICE",
            "POST,   /healthfacility-by-id/*,          ADMIN_SERVICE",
            "POST,   /shasthya-kormi/link-status,      ADMIN_SERVICE",
            "POST,   /user/shasthya-kormi/link-status, USER_SERVICE",
            "POST,   /user/program-organizers-by-village-ids, USER_SERVICE",
    })
    void moduleEndpointsAreGranted(String method, String api, String serviceName) {
        assertEquals(1, grantCount(List.of(ROLE_NAME), method, api, serviceName));
    }

    /**
     * Neither MULTI_DISTRICT_ADMIN nor REPORT_ADMIN holds these rows, so a user with both roles is denied them:
     * AuthenticationFilter allows a call only when one of the user's roles is listed on a matching row.
     */
    @ParameterizedTest
    @CsvSource({
            "POST,   /medication/create,               ADMIN_SERVICE",
            "PUT,    /medication/update,               ADMIN_SERVICE",
            "POST,   /medication/remove,               ADMIN_SERVICE",
            "POST,   /lab-test-customization/create,   ADMIN_SERVICE",
            "POST,   /lab-test-customization/update,   ADMIN_SERVICE",
            "POST,   /lab-test-customization/delete,   ADMIN_SERVICE",
            "DELETE, /branch/{id},                     ADMIN_SERVICE",
            "PUT,    /chiefdom/update,                 ADMIN_SERVICE",
            "POST,   /user/device-whitelist,           USER_SERVICE",
            "GET,    /user/device-whitelist,           USER_SERVICE",
            "GET,    /user/device-mapping/*,           USER_SERVICE",
            "DELETE, /user/device-mapping/*,           USER_SERVICE",
    })
    void dsoWithReportAdminIsNotGrantedRestrictedEndpoints(String method, String api, String serviceName) {
        assertEquals(0, grantCount(List.of(ROLE_NAME, "REPORT_ADMIN"), method, api, serviceName));
    }

    /**
     * V2026_12_18_000: PUT /organization/update writes any organization by id with no location check and no DSO
     * flow calls it, so the DSO loses it. HO keeps it, and the facility edit hop stays granted to the DSO.
     */
    @Test
    void dsoIsNotGrantedUnscopedOrganizationUpdate() {
        assertEquals(0, grantCount(List.of(ROLE_NAME), "PUT", "/organization/update", "USER_SERVICE"));
        assertEquals(1, grantCount(List.of("HO"), "PUT", "/organization/update", "USER_SERVICE"));
        assertEquals(1, grantCount(List.of(ROLE_NAME), "POST", "/organization/update-healthfacility", "USER_SERVICE"));
    }

    @Test
    void dsoIsNotGrantedAnyMedicationOrLabTestWrite() {
        List<String> writes = jdbc.queryForList(
                "SELECT method || ' ' || api FROM api_role_permission"
                        + " WHERE ? = ANY(roles) AND is_deleted = false AND service_name = 'ADMIN_SERVICE'"
                        + " AND (api LIKE '/medication/%' OR api LIKE '/lab-test-customization/%')"
                        + " AND api NOT IN ('/medication/list', '/medication/details', '/medication/classification-list',"
                        + " '/medication/dosageform-list', '/medication/group-list', '/lab-test-customization/list',"
                        + " '/lab-test-customization/get-by-unique-name')",
                String.class, ROLE_NAME);
        assertEquals(List.of(), writes);
    }

    private int grantCount(List<String> roles, String method, String api, String serviceName) {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM api_role_permission"
                        + " WHERE method = ? AND api = ? AND service_name = ? AND is_deleted = false"
                        + " AND roles && ?::varchar[]",
                Integer.class, method, api, serviceName, "{" + String.join(",", roles) + "}");
        return count == null ? 0 : count;
    }
}
