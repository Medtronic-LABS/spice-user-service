package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * <p>
 * UHIS-3986: checks, against the real Flyway-migrated Postgres, that V2026_12_16_003 grants SHASTIYA_KORMI
 * spice-service POST /patient/search and the two calls it makes for a community user, once each, without
 * dropping any role the row already had.
 * </p>
 */
class ShastiyaKormiPatientSearchPermissionMigrationIT extends AbstractUserServiceIT {

    @ParameterizedTest
    @CsvSource({
            "SPICE_SERVICE, POST, /patient/search, NURSE",
            "ADMIN_SERVICE, POST, /healthfacility/villages/id, NURSE",
            "FHIR_MAPPER_SERVICE, POST, /patient/search, NURSE"
    })
    void shastiyaKormiIsGrantedOnceAndExistingRolesAreKept(String serviceName, String method, String api,
            String existingRole) {
        List<String> roles = rolesOf(serviceName, method, api);

        assertEquals(1, roles.stream().filter("SHASTIYA_KORMI"::equals).count());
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
