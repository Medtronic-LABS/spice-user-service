package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * <p>
 * UHIS-4018: checks, against the real Flyway-migrated Postgres, that V2026_12_17_001 grants CHCP the patient details
 * call used by the mobile Dispense flow (spice-service and its fhir-mapper call) and the medicine lookup behind the
 * dispense list, the admin calls inside form-data,
 * follow-up criteria and the patient search calls (admin facility villages, fhir-mapper search), and grants PO and FO the internal calls behind form-data,
 * patient search, offline follow-up sync and Contact Support, once each, without dropping any role the row already
 * had.
 * </p>
 */
class ChcpDispenseAndPoFoInternalCallPermissionMigrationIT extends AbstractUserServiceIT {

    @ParameterizedTest
    @CsvSource({
            "SPICE_SERVICE, POST, /patient/patientDetails, CHCP, NURSE",
            "FHIR_MAPPER_SERVICE, POST, /patient/patientDetails, CHCP, NURSE",
            "ADMIN_SERVICE, POST, /workflow-customization/static-data/get-list, CHCP, NURSE",
            "ADMIN_SERVICE, POST, /clinical-workflow/get-all-workflows, CHCP, NURSE",
            "ADMIN_SERVICE, POST, /clinical-workflow/get-workflows, CHCP, NURSE",
            "ADMIN_SERVICE, POST, /country-customization/static-data/get-list/*, CHCP, NURSE",
            "SPICE_SERVICE, POST, /follow-up/criteria, CHCP, SHASTIYA_KORMI",
            "FHIR_MAPPER_SERVICE, POST, /patient/search, CHCP, NURSE",
            "ADMIN_SERVICE, POST, /healthfacility/villages/id, CHCP, NURSE",
            "ADMIN_SERVICE, POST, /medication/search-by-ids, CHCP, REGION_ADMIN",
            "ADMIN_SERVICE, POST, /workflow-customization/static-data/get-list, PO, NURSE",
            "ADMIN_SERVICE, POST, /workflow-customization/static-data/get-list, FO, NURSE",
            "ADMIN_SERVICE, POST, /clinical-workflow/get-all-workflows, PO, NURSE",
            "ADMIN_SERVICE, POST, /clinical-workflow/get-all-workflows, FO, NURSE",
            "ADMIN_SERVICE, POST, /clinical-workflow/get-workflows, PO, NURSE",
            "ADMIN_SERVICE, POST, /clinical-workflow/get-workflows, FO, NURSE",
            "ADMIN_SERVICE, POST, /country-customization/static-data/get-list/*, PO, NURSE",
            "ADMIN_SERVICE, POST, /country-customization/static-data/get-list/*, FO, NURSE",
            "FHIR_MAPPER_SERVICE, POST, /patient/search, PO, NURSE",
            "FHIR_MAPPER_SERVICE, POST, /patient/search, FO, NURSE",
            "SPICE_SERVICE, POST, /follow-up/criteria, PO, SHASTIYA_KORMI",
            "SPICE_SERVICE, POST, /follow-up/criteria, FO, SHASTIYA_KORMI",
            "ADMIN_SERVICE, POST, /healthfacility-by-id/*, PO, SUPER_ADMIN",
            "ADMIN_SERVICE, POST, /healthfacility-by-id/*, FO, SUPER_ADMIN"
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
