package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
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
 * UHIS-3838: checks, against the real Flyway-migrated Postgres, that V2026_12_18_001 grants the Tele Support
 * roles cfr-service POST /tele-support/dashboard-count and that V2026_12_18_002 adds them to the spice-service and
 * fhir-mapper POST /screening/dashboard-count rows the app calls first. UHIS-4064: V2026_12_22_003 then takes
 * SHASTIYA_KORMI and CHCP off those three rows, so after every migration only NURSE, HE and the two
 * TeleCounsellor roles are on them, each exactly once. A re-run of the grants followed by the revoke must only merge
 * roles (never drop or duplicate one), the revoke must remove only those two roles and change nothing when run
 * again, and neither the screening grant nor the revoke may touch a row's is_active / is_deleted. Because the
 * context only starts once Flyway has applied every migration, a version clash with another migration fails this
 * class too.
 * </p>
 */
class TeleSupportDashboardCountPermissionMigrationIT extends AbstractUserServiceIT {

    private static final String CFR_MIGRATION =
            "db/migration/V2026_12_18_001__ADD_TELE_SUPPORT_DASHBOARD_COUNT_API_PERMISSION.sql";

    private static final String SCREENING_MIGRATION =
            "db/migration/V2026_12_18_002__GRANT_TELE_SUPPORT_ROLES_SCREENING_DASHBOARD_COUNT.sql";

    private static final String REVOKE_MIGRATION =
            "db/migration/V2026_12_22_003__REVOKE_SK_CHCP_DASHBOARD_COUNT_API_PERMISSIONS.sql";

    private static final String CFR_SERVICE = "CFR_SERVICE";

    private static final String SPICE_SERVICE = "SPICE_SERVICE";

    private static final String FHIR_MAPPER_SERVICE = "FHIR_MAPPER_SERVICE";

    private static final String CFR_API = "/tele-support/dashboard-count";

    private static final String SCREENING_API = "/screening/dashboard-count";

    /** The roles on the three rows once every migration has run. */
    private static final List<String> TELE_SUPPORT_ROLES = List.of("NURSE", "HE", "TECHNICAL_TELECOUNSELOR",
            "NON_TECHNICAL_TELECOUNSELOR");

    /** Granted by V2026_12_18_001 / 002, taken off again by V2026_12_22_003. */
    private static final List<String> REVOKED_ROLES = List.of("SHASTIYA_KORMI", "CHCP");

    /** Every row except the three dashboard-count rows, which are all V2026_12_22_003 may change. */
    private static final String OTHER_ROWS = " WHERE NOT (\"method\" = 'POST' AND ((api = '" + CFR_API
            + "' AND service_name = '" + CFR_SERVICE + "') OR (api = '" + SCREENING_API + "' AND service_name IN ('"
            + SPICE_SERVICE + "', '" + FHIR_MAPPER_SERVICE + "'))))";

    private static final String EXISTING_ROLE = "REGION_ADMIN";

    private static final String ROW = " WHERE service_name = ? AND \"method\" = 'POST' AND api = ? AND type = 'API_PERMISSION'";

    @ParameterizedTest
    @CsvSource({
            "CFR_SERVICE, /tele-support/dashboard-count",
            "SPICE_SERVICE, /screening/dashboard-count",
            "FHIR_MAPPER_SERVICE, /screening/dashboard-count"
    })
    void nurseHeAndTeleCounsellorsAreGrantedOnceAndSkAndChcpNotAtAllOnOneActiveRow(String serviceName, String api) {
        Integer rows = jdbc.queryForObject("SELECT count(*) FROM api_role_permission" + ROW
                + " AND is_active = true AND is_deleted = false", Integer.class, serviceName, api);
        List<String> roles = rolesOf(serviceName, api);

        assertEquals(1, rows, () -> serviceName + " " + api);
        TELE_SUPPORT_ROLES.forEach(role ->
                assertEquals(1, Collections.frequency(roles, role), () -> serviceName + " " + api + ": " + roles));
        REVOKED_ROLES.forEach(role ->
                assertFalse(roles.contains(role), () -> serviceName + " " + api + " still grants " + role + ": " + roles));
    }

    @ParameterizedTest
    @CsvSource({
            "2026.12.18.001, ADD TELE SUPPORT DASHBOARD COUNT API PERMISSION",
            "2026.12.18.002, GRANT TELE SUPPORT ROLES SCREENING DASHBOARD COUNT",
            "2026.12.22.003, REVOKE SK CHCP DASHBOARD COUNT API PERMISSIONS"
    })
    void everyMigrationIsAppliedUnderItsOwnVersion(String version, String description) {
        String applied = jdbc.queryForObject("SELECT description FROM flyway_schema_history"
                + " WHERE version = ? AND success = true", String.class, version);

        assertEquals(description, applied);
    }

    @Test
    void cfrRerunReactivatesASoftDeletedRowAndKeepsItsRoles() throws IOException {
        Map<String, Object> original = snapshot(CFR_SERVICE, CFR_API);
        try {
            jdbc.update("UPDATE api_role_permission SET roles = ARRAY['NURSE', '" + EXISTING_ROLE + "']::varchar[],"
                    + " is_active = false, is_deleted = true" + ROW, CFR_SERVICE, CFR_API);

            jdbc.execute(sqlOf(CFR_MIGRATION));
            jdbc.execute(sqlOf(REVOKE_MIGRATION));

            assertMergedOnce(CFR_SERVICE, CFR_API);
            assertEquals(Map.of("is_active", true, "is_deleted", false), flagsOf(CFR_SERVICE, CFR_API));
        } finally {
            restore(CFR_SERVICE, CFR_API, original);
        }
    }

    @Test
    void screeningRerunKeepsExistingRolesAndLeavesTheRowFlagsAlone() throws IOException {
        Map<String, Object> original = snapshot(SPICE_SERVICE, SCREENING_API);
        // V2026_12_18_002 also writes the fhir-mapper row, so it is put back too.
        Map<String, Object> fhirMapperOriginal = snapshot(FHIR_MAPPER_SERVICE, SCREENING_API);
        try {
            jdbc.update("UPDATE api_role_permission SET roles = ARRAY['NURSE', '" + EXISTING_ROLE + "']::varchar[],"
                    + " is_active = false" + ROW, SPICE_SERVICE, SCREENING_API);

            jdbc.execute(sqlOf(SCREENING_MIGRATION));
            jdbc.execute(sqlOf(REVOKE_MIGRATION));

            assertMergedOnce(SPICE_SERVICE, SCREENING_API);
            assertFalse((Boolean) flagsOf(SPICE_SERVICE, SCREENING_API).get("is_active"));
        } finally {
            restore(SPICE_SERVICE, SCREENING_API, original);
            restore(FHIR_MAPPER_SERVICE, SCREENING_API, fhirMapperOriginal);
        }
    }

    @Test
    void revokeRemovesOnlySkAndChcpLeavesFlagsAndOtherRowsAloneAndChangesNothingWhenRunAgain() throws IOException {
        Map<String, Object> original = snapshot(FHIR_MAPPER_SERVICE, SCREENING_API);
        String otherRowsBefore = otherRows();
        try {
            jdbc.update("UPDATE api_role_permission SET roles = ARRAY['NURSE', 'SHASTIYA_KORMI', '" + EXISTING_ROLE
                    + "', 'CHCP', 'HE']::varchar[], is_active = false" + ROW, FHIR_MAPPER_SERVICE, SCREENING_API);

            int firstRun = jdbc.update(sqlOf(REVOKE_MIGRATION));
            int secondRun = jdbc.update(sqlOf(REVOKE_MIGRATION));

            assertEquals(1, firstRun);
            assertEquals(0, secondRun);
            assertEquals(List.of("NURSE", EXISTING_ROLE, "HE"), rolesOf(FHIR_MAPPER_SERVICE, SCREENING_API));
            assertEquals(Map.of("is_active", false, "is_deleted", false), flagsOf(FHIR_MAPPER_SERVICE, SCREENING_API));
            assertEquals(otherRowsBefore, otherRows());
        } finally {
            restore(FHIR_MAPPER_SERVICE, SCREENING_API, original);
        }
    }

    /** Re-running a grant and then the revoke, in Flyway order, ends where a fresh database does. */
    private void assertMergedOnce(String serviceName, String api) {
        List<String> roles = rolesOf(serviceName, api);
        assertTrue(roles.containsAll(TELE_SUPPORT_ROLES), () -> "missing Tele Support roles: " + roles);
        REVOKED_ROLES.forEach(role -> assertFalse(roles.contains(role), () -> "still grants " + role + ": " + roles));
        assertTrue(roles.contains(EXISTING_ROLE), () -> "lost an existing role: " + roles);
        assertEquals(new HashSet<>(roles).size(), roles.size(), () -> "duplicate role: " + roles);
    }

    private List<String> rolesOf(String serviceName, String api) {
        String roles = jdbc.queryForObject("SELECT array_to_string(roles, ',') FROM api_role_permission" + ROW,
                String.class, serviceName, api);
        return Arrays.asList(roles.split(","));
    }

    /** Roles and flags of every row the revoke must not change, in id order. */
    private String otherRows() {
        return jdbc.queryForObject("SELECT string_agg(id || ':' || array_to_string(roles, ',') || ':' || is_active"
                + " || ':' || is_deleted, ';' ORDER BY id) FROM api_role_permission" + OTHER_ROWS, String.class);
    }

    private Map<String, Object> flagsOf(String serviceName, String api) {
        return jdbc.queryForMap("SELECT is_active, is_deleted FROM api_role_permission" + ROW, serviceName, api);
    }

    private Map<String, Object> snapshot(String serviceName, String api) {
        return jdbc.queryForMap("SELECT array_to_string(roles, ',') AS roles, is_active, is_deleted"
                + " FROM api_role_permission" + ROW, serviceName, api);
    }

    private void restore(String serviceName, String api, Map<String, Object> original) {
        jdbc.update("UPDATE api_role_permission SET roles = string_to_array(?, ',')::varchar[], is_active = ?,"
                + " is_deleted = ?" + ROW, original.get("roles"), original.get("is_active"), original.get("is_deleted"),
                serviceName, api);
    }

    private static String sqlOf(String migration) throws IOException {
        return StreamUtils.copyToString(new ClassPathResource(migration).getInputStream(), StandardCharsets.UTF_8);
    }
}
