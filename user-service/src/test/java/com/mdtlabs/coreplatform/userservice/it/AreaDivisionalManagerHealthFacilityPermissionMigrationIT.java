package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * <p>
 * UHIS-4003: checks, against the real Flyway-migrated Postgres, that V2026_12_17_000 grants AREA_MANAGER and
 * DIVISIONAL_MANAGER the internal calls behind Health Facility Add User (fhir-mapper POST /user/create) and
 * Health Facility Disable (admin-service POST /healthfacility-by-id/*), once each, without dropping any role the
 * row already had.
 * </p>
 */
class AreaDivisionalManagerHealthFacilityPermissionMigrationIT extends AbstractUserServiceIT {

    @ParameterizedTest
    @CsvSource({
            "FHIR_MAPPER_SERVICE, POST, /user/create, AREA_MANAGER, REGION_ADMIN",
            "FHIR_MAPPER_SERVICE, POST, /user/create, DIVISIONAL_MANAGER, REGION_ADMIN",
            "ADMIN_SERVICE, POST, /healthfacility-by-id/*, AREA_MANAGER, SUPER_ADMIN",
            "ADMIN_SERVICE, POST, /healthfacility-by-id/*, DIVISIONAL_MANAGER, SUPER_ADMIN"
    })
    void roleIsGrantedOnceAndExistingRolesAreKept(String serviceName, String method, String api, String grantedRole,
            String existingRole) {
        List<String> roles = rolesOf(serviceName, method, api);

        assertEquals(1, roles.stream().filter(grantedRole::equals).count(), () -> api + ": " + roles);
        assertTrue(roles.contains(existingRole), () -> api + " lost " + existingRole + ": " + roles);
    }

    private List<String> rolesOf(String serviceName, String method, String api) {
        String roles = jdbc.queryForObject("SELECT array_to_string(roles, ',') FROM api_role_permission"
                        + " WHERE service_name = ? AND \"method\" = ? AND api = ? AND type = 'API_PERMISSION'"
                        + " AND is_deleted = false",
                String.class, serviceName, method, api);
        return Arrays.asList(roles.split(","));
    }
}
