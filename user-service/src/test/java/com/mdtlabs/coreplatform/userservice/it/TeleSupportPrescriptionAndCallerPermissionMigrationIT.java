package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

/**
 * <p>
 * UHIS-4122: checks, against the real Flyway-migrated Postgres, that V2026_12_24_002 grants the roles that open the
 * Tele Support patient record (and NURSE's prescription screens, PO/FO follow-up lists) the internal calls behind
 * it: fhir-mapper prescription lists, admin medication lookups, admin village/sub-village names (TC/NTC) and
 * user-service caller names. Each role must be on one active row exactly once and the roles already there must be
 * kept. A re-run must add only the missing roles to a live row and must never bring back a soft-deleted row
 * (UHIS-3587).
 * </p>
 */
class TeleSupportPrescriptionAndCallerPermissionMigrationIT extends AbstractUserServiceIT {

    private static final String MIGRATION =
            "db/migration/V2026_12_24_002__GRANT_TELE_SUPPORT_PRESCRIPTION_AND_CALLER_INTERNAL_CALL_PERMISSIONS.sql";

    private static final String ROW = " WHERE service_name = ? AND \"method\" = 'POST' AND api = ? AND type = 'API_PERMISSION'";

    @ParameterizedTest
    @CsvSource({
            "FHIR_MAPPER_SERVICE, /prescription-request/list, HE, NURSE",
            "FHIR_MAPPER_SERVICE, /prescription-request/list, TECHNICAL_TELECOUNSELOR, NURSE",
            "FHIR_MAPPER_SERVICE, /prescription-request/list, NON_TECHNICAL_TELECOUNSELOR, NURSE",
            "FHIR_MAPPER_SERVICE, /prescription-request/list, CHCP, NURSE",
            "FHIR_MAPPER_SERVICE, /prescription-request/ncd-list, HE, NURSE",
            "FHIR_MAPPER_SERVICE, /prescription-request/ncd-list, TECHNICAL_TELECOUNSELOR, NURSE",
            "FHIR_MAPPER_SERVICE, /prescription-request/ncd-list, NON_TECHNICAL_TELECOUNSELOR, NURSE",
            "FHIR_MAPPER_SERVICE, /prescription-request/ncd-list, CHCP, NURSE",
            "ADMIN_SERVICE, /medication/details-by-ids, HE, REGION_ADMIN",
            "ADMIN_SERVICE, /medication/details-by-ids, TECHNICAL_TELECOUNSELOR, REGION_ADMIN",
            "ADMIN_SERVICE, /medication/details-by-ids, NON_TECHNICAL_TELECOUNSELOR, REGION_ADMIN",
            "ADMIN_SERVICE, /medication/details-by-ids, CHCP, REGION_ADMIN",
            "ADMIN_SERVICE, /medication/details-by-ids, NURSE, REGION_ADMIN",
            "ADMIN_SERVICE, /medication/search-by-ids, HE, CHCP",
            "ADMIN_SERVICE, /medication/search-by-ids, TECHNICAL_TELECOUNSELOR, CHCP",
            "ADMIN_SERVICE, /medication/search-by-ids, NON_TECHNICAL_TELECOUNSELOR, CHCP",
            "ADMIN_SERVICE, /medication/search-by-ids, NURSE, CHCP",
            "USER_SERVICE, /user/by-ids, HE, SHASTIYA_KORMI",
            "USER_SERVICE, /user/by-ids, TECHNICAL_TELECOUNSELOR, SHASTIYA_KORMI",
            "USER_SERVICE, /user/by-ids, NON_TECHNICAL_TELECOUNSELOR, SHASTIYA_KORMI",
            "USER_SERVICE, /user/by-ids, CHCP, SHASTIYA_KORMI",
            "USER_SERVICE, /user/by-ids, NURSE, SHASTIYA_KORMI",
            "USER_SERVICE, /user/by-ids, PO, SHASTIYA_KORMI",
            "USER_SERVICE, /user/by-ids, FO, SHASTIYA_KORMI",
            "ADMIN_SERVICE, /villages-by-ids, TECHNICAL_TELECOUNSELOR, HE",
            "ADMIN_SERVICE, /villages-by-ids, NON_TECHNICAL_TELECOUNSELOR, HE",
            "ADMIN_SERVICE, /sub-villages-by-village-ids, TECHNICAL_TELECOUNSELOR, HE",
            "ADMIN_SERVICE, /sub-villages-by-village-ids, NON_TECHNICAL_TELECOUNSELOR, HE"
    })
    void roleIsGrantedOnceOnOneActiveRowAndExistingRolesAreKept(String serviceName, String api, String grantedRole,
            String existingRole) {
        Integer rows = jdbc.queryForObject("SELECT count(*) FROM api_role_permission" + ROW
                + " AND is_active = true AND is_deleted = false", Integer.class, serviceName, api);
        List<String> roles = rolesOf(serviceName, api);

        assertEquals(1, rows, () -> serviceName + " " + api);
        assertEquals(1, roles.stream().filter(grantedRole::equals).count(), () -> api + ": " + roles);
        assertTrue(roles.contains(existingRole), () -> api + " lost " + existingRole + ": " + roles);
    }

    @Test
    void migrationIsAppliedUnderItsOwnVersion() {
        String applied = jdbc.queryForObject("SELECT description FROM flyway_schema_history"
                + " WHERE version = '2026.12.24.002' AND success = true", String.class);

        assertEquals("GRANT TELE SUPPORT PRESCRIPTION AND CALLER INTERNAL CALL PERMISSIONS", applied);
    }

    @Test
    void rerunAddsOnlyTheMissingRolesToALiveRow() throws IOException {
        String serviceName = "USER_SERVICE";
        String api = "/user/by-ids";
        Map<String, Object> original = snapshot(serviceName, api);
        try {
            jdbc.update("UPDATE api_role_permission SET roles = ARRAY['SHASTIYA_KORMI', 'HE']::varchar[]" + ROW,
                    serviceName, api);

            jdbc.execute(sqlOf());

            List<String> roles = rolesOf(serviceName, api);
            assertTrue(roles.containsAll(List.of("SHASTIYA_KORMI", "HE", "TECHNICAL_TELECOUNSELOR",
                    "NON_TECHNICAL_TELECOUNSELOR", "CHCP", "NURSE", "PO", "FO")), roles::toString);
            assertEquals(new HashSet<>(roles).size(), roles.size(), () -> "duplicate role: " + roles);
        } finally {
            restore(serviceName, api, original);
        }
    }

    @Test
    void rerunNeverBringsBackASoftDeletedRow() throws IOException {
        String serviceName = "ADMIN_SERVICE";
        String api = "/medication/details-by-ids";
        Map<String, Object> original = snapshot(serviceName, api);
        try {
            jdbc.update("UPDATE api_role_permission SET roles = ARRAY['REGION_ADMIN']::varchar[], is_active = false,"
                    + " is_deleted = true" + ROW, serviceName, api);

            jdbc.execute(sqlOf());

            assertEquals(Map.of("roles", "REGION_ADMIN", "is_active", false, "is_deleted", true),
                    snapshot(serviceName, api));
        } finally {
            restore(serviceName, api, original);
        }
    }

    private void restore(String serviceName, String api, Map<String, Object> original) {
        jdbc.update("UPDATE api_role_permission SET roles = string_to_array(?, ',')::varchar[], is_active = ?,"
                + " is_deleted = ?" + ROW, original.get("roles"), original.get("is_active"),
                original.get("is_deleted"), serviceName, api);
    }

    private List<String> rolesOf(String serviceName, String api) {
        String roles = jdbc.queryForObject("SELECT array_to_string(roles, ',') FROM api_role_permission" + ROW
                + " AND is_deleted = false", String.class, serviceName, api);
        return Arrays.asList(roles.split(","));
    }

    private Map<String, Object> snapshot(String serviceName, String api) {
        return jdbc.queryForMap("SELECT array_to_string(roles, ',') AS roles, is_active, is_deleted"
                + " FROM api_role_permission" + ROW, serviceName, api);
    }

    private static String sqlOf() throws IOException {
        return StreamUtils.copyToString(new ClassPathResource(MIGRATION).getInputStream(), StandardCharsets.UTF_8);
    }
}
