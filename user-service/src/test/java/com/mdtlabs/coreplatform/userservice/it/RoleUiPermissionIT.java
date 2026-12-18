package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;

/**
 * UHIS-3797, against the real database: the {@code role_ui_permission} seed (V2026_12_14_002) and the
 * permission keys the user profile call returns.
 */
class RoleUiPermissionIT extends AbstractUserServiceIT {

    private static final List<String> DSO_KEYS = List.of("BRANCH_EDIT", "BRANCH_VIEW", "HEALTH_FACILITY_EDIT",
            "HEALTH_FACILITY_VIEW", "LAB_TEST_VIEW", "MEDICATION_VIEW", "REGION_DOWNLOAD", "REGION_UPLOAD",
            "REGION_VIEW", "USER_EDIT", "USER_VIEW");

    @Test
    void migration_seedsOnlyTheMultiDistrictAdminKeys() {
        List<String> seeded = jdbc.queryForList("select permission_key from role_ui_permission"
                + " where role_name = 'MULTI_DISTRICT_ADMIN' and is_active and not is_deleted order by permission_key",
                String.class);

        assertEquals(DSO_KEYS, seeded);
        assertEquals(0L, data.count("select count(*) from role_ui_permission where role_name <> 'MULTI_DISTRICT_ADMIN'"));
        assertEquals(0L, data.count("select count(*) from role_ui_permission where permission_key like '%DELETE%'"
                + " or permission_key like '%EXPORT%'"));
    }

    @Test
    void profile_multiDistrictAdmin_returnsItsKeys() throws Exception {
        long dsoId = dsoUser();

        assertEquals(DSO_KEYS, profilePermissions(dsoId));
    }

    @Test
    void profile_otherRole_returnsAnEmptyList() throws Exception {
        long amId = data.user("uhis3797_am_" + System.nanoTime(), UserItData.SEED_TENANT_ID, true);
        data.role(amId, UserItData.ROLE_AREA_MANAGER);

        assertTrue(profilePermissions(amId).isEmpty());
    }

    @Test
    void profile_softDeletedKey_isNoLongerReturned() throws Exception {
        long dsoId = dsoUser();
        jdbc.update("update role_ui_permission set is_active = false, is_deleted = true"
                + " where role_name = 'MULTI_DISTRICT_ADMIN' and permission_key = 'BRANCH_EDIT'");
        try {
            List<String> keys = profilePermissions(dsoId);

            assertFalse(keys.contains("BRANCH_EDIT"));
            assertTrue(keys.contains("BRANCH_VIEW"));
        } finally {
            jdbc.update("update role_ui_permission set is_active = true, is_deleted = false"
                    + " where role_name = 'MULTI_DISTRICT_ADMIN' and permission_key = 'BRANCH_EDIT'");
        }
    }

    private long dsoUser() {
        long dsoId = data.user("uhis3797_dso_" + System.nanoTime(), UserItData.SEED_TENANT_ID, true);
        data.role(dsoId, data.count("select id from role where name = 'MULTI_DISTRICT_ADMIN'"));
        return dsoId;
    }

    private List<String> profilePermissions(long userId) throws Exception {
        asSuperUser(Constants.CLIENT_WEB);
        UserContextHolder.getUserDto().setId(userId);
        JsonNode permissions = post("/user/profile", Map.of()).get("entity").get("permissions");
        List<String> keys = new ArrayList<>();
        permissions.forEach(key -> keys.add(key.asText()));
        return keys;
    }
}
