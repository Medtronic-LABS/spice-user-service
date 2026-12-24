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
 * UHIS-4054: checks, against the real Flyway-migrated Postgres, that V2026_12_22_001 grants SHASTIYA_KORMI the four
 * restored spice-service immunisation APIs (used by Leapwell app v1.1.3) and the fhir-mapper call behind each, on one
 * active row each, with SK as the only role. A re-run must re-activate a soft-deleted row and merge roles without
 * dropping or duplicating one.
 * </p>
 */
class ShastiyaKormiImmunisationPermissionMigrationIT extends AbstractUserServiceIT {

    private static final String MIGRATION =
            "db/migration/V2026_12_22_001__GRANT_SHASTIYA_KORMI_IMMUNISATION_PERMISSIONS.sql";

    private static final String SK = "SHASTIYA_KORMI";

    private static final String ROW = " WHERE service_name = ? AND \"method\" = 'POST' AND api = ? AND type = 'API_PERMISSION'";

    @ParameterizedTest
    @CsvSource({
            "SPICE_SERVICE, /immunisation/list",
            "SPICE_SERVICE, /immunisation/create",
            "SPICE_SERVICE, /immunisation/detail",
            "SPICE_SERVICE, /immunisation/summary-create",
            "FHIR_MAPPER_SERVICE, /immunisation/list",
            "FHIR_MAPPER_SERVICE, /immunisation/create",
            "FHIR_MAPPER_SERVICE, /immunisation/detail",
            "FHIR_MAPPER_SERVICE, /immunisation/create-summary"
    })
    void onlyShastiyaKormiIsGrantedOnOneActiveRow(String serviceName, String api) {
        Integer rows = jdbc.queryForObject("SELECT count(*) FROM api_role_permission" + ROW
                + " AND is_active = true AND is_deleted = false", Integer.class, serviceName, api);

        assertEquals(1, rows, () -> serviceName + " " + api);
        assertEquals(List.of(SK), rolesOf(serviceName, api), () -> serviceName + " " + api);
    }

    @Test
    void migrationIsAppliedUnderItsOwnVersion() {
        String applied = jdbc.queryForObject("SELECT description FROM flyway_schema_history"
                + " WHERE version = '2026.12.22.001' AND success = true", String.class);

        assertEquals("GRANT SHASTIYA KORMI IMMUNISATION PERMISSIONS", applied);
    }

    @Test
    void rerunReactivatesASoftDeletedRowAndKeepsItsRoles() throws IOException {
        String serviceName = "SPICE_SERVICE";
        String api = "/immunisation/list";
        Map<String, Object> original = snapshot(serviceName, api);
        try {
            jdbc.update("UPDATE api_role_permission SET roles = ARRAY['CHW']::varchar[], is_active = false,"
                    + " is_deleted = true" + ROW, serviceName, api);

            jdbc.execute(sqlOf());

            List<String> roles = rolesOf(serviceName, api);
            assertTrue(roles.containsAll(List.of(SK, "CHW")), roles::toString);
            assertEquals(new HashSet<>(roles).size(), roles.size(), () -> "duplicate role: " + roles);
            assertEquals(Map.of("is_active", true, "is_deleted", false),
                    jdbc.queryForMap("SELECT is_active, is_deleted FROM api_role_permission" + ROW, serviceName, api));
        } finally {
            jdbc.update("UPDATE api_role_permission SET roles = string_to_array(?, ',')::varchar[], is_active = ?,"
                    + " is_deleted = ?" + ROW, original.get("roles"), original.get("is_active"),
                    original.get("is_deleted"), serviceName, api);
        }
    }

    private List<String> rolesOf(String serviceName, String api) {
        String roles = jdbc.queryForObject("SELECT array_to_string(roles, ',') FROM api_role_permission" + ROW,
                String.class, serviceName, api);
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
