package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * <p>
 * UHIS-3794: checks, against the real Flyway-migrated Postgres, the rows seeded for the
 * {@code MULTI_DISTRICT_ADMIN} ("DSO") role by V2026_12_11_000, V2026_12_11_002 and V2026_12_11_003.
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
    void baseApiPermissionsAreGrantedOnce() {
        Integer granted = jdbc.queryForObject(
                "SELECT count(*) FROM api_role_permission WHERE ? = ANY(roles) AND is_deleted = false",
                Integer.class, ROLE_NAME);
        assertEquals(8, granted);

        Integer duplicated = jdbc.queryForObject(
                "SELECT count(*) FROM api_role_permission a"
                        + " WHERE (SELECT count(*) FROM unnest(a.roles) r WHERE r = ?) > 1",
                Integer.class, ROLE_NAME);
        assertEquals(0, duplicated);
    }
}
