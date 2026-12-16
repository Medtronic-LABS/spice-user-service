package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * <p>
 * UHIS-3986: checks, against the real Flyway-migrated Postgres, that V2026_12_16_005, V2026_12_16_006 and
 * V2026_12_16_004 grant SUPER_ADMIN the calls behind the Health Facility screens (including Disable), the user
 * forms, the Users page actions, My Profile, Lab/Imaging Database and Failed Sync, once each, without dropping any
 * role the row already had.
 * </p>
 */
class SuperAdminHealthFacilityPermissionMigrationIT extends AbstractUserServiceIT {

    @ParameterizedTest
    @CsvSource({
            "ADMIN_SERVICE, GET, /healthfacility-types-by-country/*, AREA_MANAGER",
            "USER_SERVICE, GET, /organization/check-facility-name-unique, AREA_MANAGER",
            "USER_SERVICE, GET, /organization/check-postal-code-unique, AREA_MANAGER",
            "ADMIN_SERVICE, POST, /healthfacility/check-postal-code-unique, AREA_MANAGER",
            "ADMIN_SERVICE, POST, /healthfacility/list-cities, AREA_MANAGER",
            "ADMIN_SERVICE, GET, /designation/list/*, AREA_MANAGER",
            "ADMIN_SERVICE, POST, /country-codes, AREA_MANAGER",
            "ADMIN_SERVICE, POST, /district-list, AREA_MANAGER",
            "FHIR_MAPPER_SERVICE, POST, /user/update, AREA_MANAGER",
            "USER_SERVICE, POST, /user/update, AREA_MANAGER",
            "ADMIN_SERVICE, POST, /healthfacility/user-activate, REGION_ADMIN",
            "USER_SERVICE, POST, /user/activate-user, AREA_MANAGER",
            "USER_SERVICE, POST, /user/reassign-chw, AREA_MANAGER",
            "USER_SERVICE, POST, /user/locked-users, AREA_MANAGER",
            "USER_SERVICE, POST, /user/unlock, AREA_MANAGER",
            "ADMIN_SERVICE, GET, /unit/list/*, REGION_ADMIN",
            "ADMIN_SERVICE, POST, /healthfacility-by-id/*, REGION_ADMIN"
    })
    void superAdminIsGrantedOnceAndExistingRolesAreKept(String serviceName, String method, String api,
            String existingRole) {
        List<String> roles = rolesOf(serviceName, method, api);

        assertEquals(1, roles.stream().filter("SUPER_ADMIN"::equals).count());
        assertTrue(roles.contains(existingRole), () -> api + " lost " + existingRole + ": " + roles);
    }

    @ParameterizedTest
    @CsvSource({
            "USER_SERVICE, POST, /user/offline-sync-details",
            "OFFLINE_SERVICE, POST, /offline-sync/user-log",
            "OFFLINE_SERVICE, GET, /offline-sync/failed",
            "OFFLINE_SERVICE, GET, /offline-sync/failed/recovered",
            "OFFLINE_SERVICE, POST, /offline-sync/failed/retry",
            "OFFLINE_SERVICE, GET, /offline-sync/health/users/*"
    })
    void newRowIsAddedOnceForSuperAdminOnly(String serviceName, String method, String api) {
        Integer rows = jdbc.queryForObject("SELECT count(*) FROM api_role_permission"
                        + " WHERE service_name = ? AND \"method\" = ? AND api = ? AND type = 'API_PERMISSION'",
                Integer.class, serviceName, method, api);

        assertEquals(1, rows);
        assertEquals(List.of("SUPER_ADMIN"), rolesOf(serviceName, method, api));
    }

    private List<String> rolesOf(String serviceName, String method, String api) {
        String roles = jdbc.queryForObject("SELECT array_to_string(roles, ',') FROM api_role_permission"
                        + " WHERE service_name = ? AND \"method\" = ? AND api = ? AND type = 'API_PERMISSION'"
                        + " AND is_deleted = false",
                String.class, serviceName, method, api);
        return Arrays.asList(roles.split(","));
    }
}
