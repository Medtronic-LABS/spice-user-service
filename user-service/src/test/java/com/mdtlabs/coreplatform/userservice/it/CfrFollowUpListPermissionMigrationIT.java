package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

/**
 * <p>
 * UHIS-4003: checks, against the real Flyway-migrated Postgres, that V2026_12_16_002 lets the Tele Support roles
 * call cfr-service POST /patient/followup-list, with the same roles as the spice-service follow-up list the app
 * falls back to, and that re-running it re-activates a soft-deleted row without dropping roles it already had.
 * </p>
 */
class CfrFollowUpListPermissionMigrationIT extends AbstractUserServiceIT {

    private static final String MIGRATION = "db/migration/V2026_12_16_002__ADD_CFR_FOLLOWUP_LIST_API_PERMISSION.sql";

    private static final String API = "/patient/followup-list";

    private static final Set<String> TELE_SUPPORT_ROLES =
            Set.of("HE", "NURSE", "TECHNICAL_TELECOUNSELOR", "NON_TECHNICAL_TELECOUNSELOR");

    @Test
    void teleSupportRolesAreGrantedOnce() {
        Integer rows = jdbc.queryForObject("SELECT count(*) FROM api_role_permission"
                + " WHERE service_name = 'CFR_SERVICE' AND \"method\" = 'POST' AND api = ?"
                + " AND type = 'API_PERMISSION' AND is_active = true AND is_deleted = false", Integer.class, API);

        assertEquals(1, rows);
        assertEquals(TELE_SUPPORT_ROLES, rolesOf("CFR_SERVICE"));
    }

    @Test
    void cfrRolesMatchTheSpiceServiceFollowUpList() {
        assertEquals(rolesOf("SPICE_SERVICE"), rolesOf("CFR_SERVICE"));
    }

    @Test
    void rerunReactivatesASoftDeletedRowAndKeepsItsRoles() throws IOException {
        String sql = StreamUtils.copyToString(new ClassPathResource(MIGRATION).getInputStream(), StandardCharsets.UTF_8);
        String where = " WHERE service_name = 'CFR_SERVICE' AND \"method\" = 'POST' AND api = '" + API + "'";
        try {
            jdbc.update("UPDATE api_role_permission SET roles = ARRAY['NURSE', 'REGION_ADMIN']::varchar[],"
                    + " is_active = false, is_deleted = true" + where);

            jdbc.execute(sql);

            Set<String> roles = rolesOf("CFR_SERVICE");
            assertTrue(roles.containsAll(TELE_SUPPORT_ROLES), () -> "missing Tele Support roles: " + roles);
            assertTrue(roles.contains("REGION_ADMIN"), () -> "lost an existing role: " + roles);
            assertEquals(roles.size(), jdbc.queryForObject(
                    "SELECT cardinality(roles) FROM api_role_permission" + where, Integer.class));
        } finally {
            jdbc.update("UPDATE api_role_permission SET roles = ARRAY['HE', 'NURSE', 'TECHNICAL_TELECOUNSELOR',"
                    + " 'NON_TECHNICAL_TELECOUNSELOR']::varchar[], is_active = true, is_deleted = false" + where);
        }
    }

    private Set<String> rolesOf(String serviceName) {
        String roles = jdbc.queryForObject("SELECT array_to_string(roles, ',') FROM api_role_permission"
                        + " WHERE service_name = ? AND \"method\" = 'POST' AND api = ? AND type = 'API_PERMISSION'"
                        + " AND is_active = true AND is_deleted = false",
                String.class, serviceName, API);
        List<String> list = Arrays.asList(roles.split(","));
        return new HashSet<>(list);
    }
}
