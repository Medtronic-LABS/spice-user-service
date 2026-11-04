package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingAction;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingException;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingService;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceMappingAuditService;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;

/**
 * UHIS-3229: device binding over {@code device_details} against a real PostgreSQL with the real Flyway migrations.
 * Covers the migration columns, the login check, the audit trail, the admin unbind endpoint and the whitelist API.
 * Authorization is checked through {@code UserContextHolder} and the in-code role check because these ITs run with
 * {@code addFilters=false}.
 */
class DeviceBindingIT extends AbstractUserServiceIT {

    @Autowired
    private DeviceBindingService deviceBindingService;

    @Autowired
    private DeviceMappingAuditService auditService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private String unique(String prefix) {
        return prefix + System.nanoTime();
    }

    private long newUser() {
        return data.user(unique("it.sk."), UserItData.SEED_TENANT_ID, true);
    }

    private void deviceRow(long userId, String deviceId, boolean active, boolean deleted) {
        jdbc.update("insert into device_details (user_id, device_id, tenant_id, created_by, updated_by, is_active, "
                + "is_deleted, app_version, version_code) values (?, ?, ?, 1, 1, ?, ?, '2.4.1', '120')",
                userId, deviceId, UserItData.SEED_TENANT_ID, active, deleted);
    }

    private long activeRows(String where, Object... args) {
        return data.count("select count(*) from device_details where is_active and not is_deleted and " + where, args);
    }

    private long audits(String action, long userId) {
        return data.count("select count(*) from device_mapping_audit where action = ? and user_id = ?", action, userId);
    }

    private long deviceAudits(String action, String deviceId) {
        return data.count("select count(*) from device_mapping_audit where action = ? and device_id = ?", action, deviceId);
    }

    private void login(long userId, String deviceId) {
        deviceBindingService.validateAndBind(userId, "u" + userId, deviceId);
    }

    @Test
    void migrationAddsVersionColumnsAndIndexes() {
        long user = newUser();
        deviceRow(user, unique("dev"), true, false);

        Map<String, Object> row = jdbc.queryForMap(
                "select app_version, version_code from device_details where user_id = ?", user);
        assertEquals("2.4.1", row.get("app_version"));
        assertEquals("120", row.get("version_code"));
        assertEquals(3, data.count("select count(*) from pg_indexes where tablename = 'device_details' and indexname in "
                + "('uq_device_details_active_user', 'uq_device_details_active_device', 'idx_device_details_ref_id')"));
    }

    @Test
    void userWithoutRowOnFreeDeviceIsBoundAtLogin() {
        long user = newUser();
        String device = unique("dev");

        login(user, device);

        assertEquals(1, activeRows("user_id = ? and device_id = ?", user, device));
        assertEquals(0, data.count("select count(*) from device_mapping_audit where user_id = ?", user));
    }

    @Test
    void deviceIdIsStoredLowerCasedAndUpperCaseVariantOfAnotherUsersDeviceIsRejected() {
        long userA = newUser();
        long userB = newUser();
        String device = unique("dev");

        login(userA, "  " + device.toUpperCase() + " ");
        assertEquals(1, activeRows("user_id = ? and device_id = ?", userA, device));

        assertThrows(DeviceBindingException.class, () -> login(userB, device.toUpperCase()));
        assertEquals(0, activeRows("user_id = ?", userB));
    }

    @Test
    void uniqueIndexesRejectSecondActiveRowForUserAndForDevice() {
        long userA = newUser();
        long userB = newUser();
        String device = unique("dev");
        deviceRow(userA, device, true, false);

        assertThrows(org.springframework.dao.DuplicateKeyException.class,
                () -> deviceRow(userA, unique("dev"), true, false));
        assertThrows(org.springframework.dao.DuplicateKeyException.class, () -> deviceRow(userB, device, true, false));
        deviceRow(userA, unique("dev"), false, false);
    }

    @Test
    void concurrentLoginsOfTwoUsersOnOneFreeDeviceBindExactlyOne() throws Exception {
        for (int round = 0; round < 5; round++) {
            long userA = newUser();
            long userB = newUser();
            String device = unique("dev");
            java.util.concurrent.CountDownLatch start = new java.util.concurrent.CountDownLatch(1);
            java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(2);
            java.util.List<java.util.concurrent.Future<Boolean>> results = new java.util.ArrayList<>();
            for (long user : new long[]{userA, userB}) {
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        login(user, device);
                        return true;
                    } catch (DeviceBindingException rejected) {
                        return false;
                    }
                }));
            }
            start.countDown();
            int allowed = 0;
            for (java.util.concurrent.Future<Boolean> result : results) {
                allowed += result.get() ? 1 : 0;
            }
            pool.shutdown();

            assertEquals(1, allowed);
            assertEquals(1, activeRows("device_id = ?", device));
        }
    }

    @Test
    void concurrentLoginsOfOneUserOnTwoDevicesBindExactlyOne() throws Exception {
        long user = newUser();
        String deviceA = unique("dev");
        String deviceB = unique("dev");
        java.util.concurrent.CountDownLatch start = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(2);
        java.util.List<java.util.concurrent.Future<Boolean>> results = new java.util.ArrayList<>();
        for (String device : new String[]{deviceA, deviceB}) {
            results.add(pool.submit(() -> {
                start.await();
                try {
                    login(user, device);
                    return true;
                } catch (DeviceBindingException rejected) {
                    return false;
                }
            }));
        }
        start.countDown();
        int allowed = 0;
        for (java.util.concurrent.Future<Boolean> result : results) {
            allowed += result.get() ? 1 : 0;
        }
        pool.shutdown();

        assertEquals(1, allowed);
        assertEquals(1, activeRows("user_id = ?", user));
    }

    @Test
    void concurrentLoginsOfSameUserOnSameDeviceBothSucceed() throws Exception {
        long user = newUser();
        String device = unique("dev");
        java.util.concurrent.CountDownLatch start = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(2);
        java.util.List<java.util.concurrent.Future<?>> results = new java.util.ArrayList<>();
        for (int i = 0; i < 2; i++) {
            results.add(pool.submit(() -> {
                start.await();
                login(user, device);
                return null;
            }));
        }
        start.countDown();
        for (java.util.concurrent.Future<?> result : results) {
            result.get();
        }
        pool.shutdown();

        assertEquals(1, activeRows("user_id = ? and device_id = ?", user, device));
    }

    @Test
    void activeRowWithoutDeviceIdIsRejectedNotTreatedAsUnbound() {
        long user = newUser();
        deviceRow(user, null, true, false);

        assertThrows(DeviceBindingException.class, () -> login(user, unique("dev")));
    }

    @Test
    void repeatLoginFromBoundDeviceIsAllowed() {
        long user = newUser();
        String device = unique("dev");
        deviceRow(user, device, true, false);

        login(user, device);
        login(user, device);

        assertEquals(1, activeRows("user_id = ?", user));
    }

    @Test
    void userCannotLoginFromSecondDevice() {
        long user = newUser();
        deviceRow(user, unique("dev"), true, false);

        assertThrows(DeviceBindingException.class, () -> login(user, unique("dev")));

        assertEquals(1, audits("LOGIN_REJECTED_USER_MISMATCH", user));
    }

    @Test
    void deviceCannotServeSecondUser() {
        long userA = newUser();
        long userB = newUser();
        String device = unique("dev");
        deviceRow(userA, device, true, false);

        assertThrows(DeviceBindingException.class, () -> login(userB, device));

        assertEquals(1, audits("LOGIN_REJECTED_DEVICE_MISMATCH", userB));
    }

    @Test
    void inactiveAndDeletedRowsDoNotBind() {
        long user = newUser();
        String oldDevice = unique("old");
        String deletedDevice = unique("del");
        deviceRow(user, oldDevice, false, false);
        deviceRow(user, deletedDevice, true, true);
        long other = newUser();
        long third = newUser();

        login(user, unique("new"));
        login(other, oldDevice);
        login(third, deletedDevice);
    }

    @Test
    void invalidDeviceIdIsRejectedAndAudited() {
        long user = newUser();

        assertThrows(DeviceBindingException.class, () -> login(user, null));
        assertThrows(DeviceBindingException.class, () -> login(user, "bad id;--"));

        assertEquals(2, audits("LOGIN_REJECTED_INVALID_DEVICE", user));
    }

    @Test
    void whitelistedDeviceServesManyUsersEvenWhenBoundElsewhere() {
        String device = unique("qa");
        jdbc.update("insert into device_whitelist (device_id, description, active) values (?, 'QA', true)", device);
        long userA = newUser();
        long userB = newUser();
        deviceRow(userA, unique("other"), true, false);

        login(userA, device);
        login(userB, device);

        assertEquals(1, audits("WHITELIST_LOGIN", userA));
        assertEquals(1, audits("WHITELIST_LOGIN", userB));
    }

    @Test
    void inactiveWhitelistRowDoesNotBypassBinding() {
        String device = unique("qa");
        jdbc.update("insert into device_whitelist (device_id, active) values (?, false)", device);
        long user = newUser();
        deviceRow(user, unique("other"), true, false);

        assertThrows(DeviceBindingException.class, () -> login(user, device));
        assertEquals(0, audits("WHITELIST_LOGIN", user));
    }

    @Test
    void rejectionAuditSurvivesOuterRollback() {
        long user = newUser();
        TransactionTemplate outer = new TransactionTemplate(transactionManager);

        outer.executeWithoutResult(status -> {
            auditService.recordEvent(DeviceBindingAction.LOGIN_REJECTED_USER_MISMATCH, user, "dev-x", "u", "rolled back outer");
            status.setRollbackOnly();
        });

        assertEquals(1, audits("LOGIN_REJECTED_USER_MISMATCH", user));
    }

    @Test
    void auditWriteFailureDoesNotThrowIntoLogin() {
        // device_id longer than the column: the insert fails, record() must swallow it.
        auditService.recordEvent(DeviceBindingAction.WHITELIST_LOGIN, newUser(), "x".repeat(300), "u", null);
    }

    @Test
    void unbindFreesBothSidesAndNewDeviceCanLogin() throws Exception {
        long user = newUser();
        long otherUser = newUser();
        String oldDevice = unique("old");
        String newDevice = unique("new");
        deviceRow(user, oldDevice, true, false);
        assertThrows(DeviceBindingException.class, () -> login(otherUser, oldDevice));

        MvcResult result = unbindRequest(user, "Phone replaced");
        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        assertEquals(0, activeRows("user_id = ?", user));

        login(otherUser, oldDevice);
        login(user, newDevice);
    }

    @Test
    void unbindAuditHoldsPreviousDeviceAdminAndRemarks() throws Exception {
        long user = newUser();
        String device = unique("dev");
        deviceRow(user, device, true, false);
        // the shared super-user context carries no username; the authentication filter always sets one
        UserContextHolder.getUserDto().setUsername("it.admin");

        unbindRequest(user, "Phone replaced");

        Map<String, Object> audit = jdbc.queryForMap(
                "select device_id, performed_by, remarks, created_at from device_mapping_audit "
                        + "where action = 'DEVICE_UNBOUND' and user_id = ?", user);
        assertEquals(device, audit.get("device_id"));
        assertEquals("Phone replaced", audit.get("remarks"));
        assertEquals("it.admin", audit.get("performed_by"));
        assertTrue(audit.get("created_at") != null);
    }

    @Test
    void unbindWithoutActiveDeviceIsNotFound() throws Exception {
        MvcResult result = unbindRequest(newUser(), null);

        assertEquals(HttpStatus.NOT_FOUND.value(), result.getResponse().getStatus());
    }

    @Test
    void nonAdministratorCannotUnbind() throws Exception {
        long user = newUser();
        deviceRow(user, unique("dev"), true, false);
        asStaff();

        MvcResult result = unbindRequest(user, null);

        assertEquals(HttpStatus.FORBIDDEN.value(), result.getResponse().getStatus());
        assertEquals(1, activeRows("user_id = ?", user));
        assertFalse(data.count("select count(*) from device_mapping_audit where action = 'DEVICE_UNBOUND' and user_id = ?",
                user) > 0);
    }

    @Test
    void deviceDetailsReturnNameModelTypeAndDeviceId() throws Exception {
        long user = newUser();
        String device = unique("dev");
        jdbc.update("insert into device_details (user_id, device_id, name, model, type, tenant_id, created_by, updated_by, "
                + "is_active, is_deleted) values (?, ?, 'Galaxy A14', 'SM-A145F', 'Android', ?, 1, 1, true, false)",
                user, device, UserItData.SEED_TENANT_ID);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/user/device-mapping/{userId}", user)).andReturn();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        String body = result.getResponse().getContentAsString();
        assertTrue(body.contains("Galaxy A14") && body.contains("SM-A145F") && body.contains("Android")
                && body.contains(device), body);
        assertFalse(body.contains("aesKey") || body.contains("rsaPrivateKey"), body);
    }

    @Test
    void deviceDetailsWithoutActiveDeviceIsNotFound() throws Exception {
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/user/device-mapping/{userId}", newUser())).andReturn();

        assertEquals(HttpStatus.NOT_FOUND.value(), result.getResponse().getStatus());
    }

    @Test
    void nonManagerCannotReadDeviceDetails() throws Exception {
        long user = newUser();
        deviceRow(user, unique("dev"), true, false);
        asStaff();

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/user/device-mapping/{userId}", user)).andReturn();

        assertEquals(HttpStatus.FORBIDDEN.value(), result.getResponse().getStatus());
    }

    @Test
    void areaManagerCanReadAndUnbindButNotManageWhitelist() throws Exception {
        long user = newUser();
        deviceRow(user, unique("dev"), true, false);
        asRole(Constants.ROLE_AREA_MANAGER);

        assertEquals(HttpStatus.OK.value(),
                mockMvc.perform(MockMvcRequestBuilders.get("/user/device-mapping/{userId}", user)).andReturn()
                        .getResponse().getStatus());
        assertEquals(HttpStatus.OK.value(), unbindRequest(user, "moved").getResponse().getStatus());
        assertEquals(0, activeRows("user_id = ?", user));
        assertEquals(HttpStatus.FORBIDDEN.value(), whitelistPost("{\"deviceId\":\"" + unique("QA-") + "\"}")
                .getResponse().getStatus());
    }

    @Test
    void divisionalManagerCanUnbind() throws Exception {
        long user = newUser();
        deviceRow(user, unique("dev"), true, false);
        asRole(Constants.ROLE_DIVISIONAL_MANAGER);

        assertEquals(HttpStatus.OK.value(), unbindRequest(user, null).getResponse().getStatus());
    }

    @Test
    void migrationOpensDeviceEndpointsToManagerRoles() {
        for (String method : new String[]{"GET", "DELETE"}) {
            String roles = jdbc.queryForObject("select array_to_string(roles, ',') from api_role_permission "
                    + "where method = ? and api = '/user/device-mapping/*' and is_deleted = false", String.class, method);
            assertTrue(roles.contains("AREA_MANAGER") && roles.contains("DIVISIONAL_MANAGER")
                    && roles.contains("SUPER_ADMIN") && roles.contains("SUPER_USER"), method + ": " + roles);
        }
    }

    @Test
    void whitelistAddListToggleLifecycle() throws Exception {
        UserContextHolder.getUserDto().setUsername("it.admin");
        String device = unique("qa-");

        MvcResult created = whitelistPost("{\"deviceId\":\"" + device + "\",\"description\":\"QA phone\"}");
        assertEquals(HttpStatus.CREATED.value(), created.getResponse().getStatus());
        assertEquals(1, deviceAudits("WHITELIST_ADDED", device));
        long id = jdbc.queryForObject("select id from device_whitelist where device_id = ?", Long.class, device);

        MvcResult listed = mockMvc.perform(MockMvcRequestBuilders.get("/user/device-whitelist")
                .param("search", device).param("active", "true")).andReturn();
        assertEquals(HttpStatus.OK.value(), listed.getResponse().getStatus());
        assertTrue(listed.getResponse().getContentAsString().contains(device));

        MvcResult disabled = whitelistPut(id, "{\"active\":false}");
        assertEquals(HttpStatus.OK.value(), disabled.getResponse().getStatus());
        assertEquals(1, deviceAudits("WHITELIST_DISABLED", device));
        long user = newUser();
        deviceRow(user, unique("other"), true, false);
        assertThrows(DeviceBindingException.class, () -> login(user, device));

        whitelistPut(id, "{\"active\":true}");
        assertEquals(1, deviceAudits("WHITELIST_ENABLED", device));
        login(user, device);

        MvcResult inactiveOnly = mockMvc.perform(MockMvcRequestBuilders.get("/user/device-whitelist")
                .param("search", device).param("active", "false")).andReturn();
        assertFalse(inactiveOnly.getResponse().getContentAsString().contains(device));
    }

    @Test
    void whitelistRejectsDuplicateInvalidAndUnknown() throws Exception {
        String device = unique("qa-");
        assertEquals(HttpStatus.CREATED.value(), whitelistPost("{\"deviceId\":\"" + device + "\"}").getResponse().getStatus());

        assertEquals(HttpStatus.CONFLICT.value(),
                whitelistPost("{\"deviceId\":\"" + device + "\"}").getResponse().getStatus());
        assertEquals(HttpStatus.BAD_REQUEST.value(),
                whitelistPost("{\"deviceId\":\"bad id\"}").getResponse().getStatus());
        assertEquals(HttpStatus.NOT_FOUND.value(), whitelistPut(987654321L, "{\"active\":false}").getResponse().getStatus());
        assertEquals(1, data.count("select count(*) from device_whitelist where device_id = ?", device));
    }

    @Test
    void nonAdministratorCannotManageWhitelist() throws Exception {
        asStaff();
        String device = unique("qa-");

        assertEquals(HttpStatus.FORBIDDEN.value(),
                whitelistPost("{\"deviceId\":\"" + device + "\"}").getResponse().getStatus());
        assertEquals(HttpStatus.FORBIDDEN.value(),
                mockMvc.perform(MockMvcRequestBuilders.get("/user/device-whitelist")).andReturn().getResponse().getStatus());
        assertEquals(0, data.count("select count(*) from device_whitelist where device_id = ?", device));
    }

    private MvcResult whitelistPost(String json) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post("/user/device-whitelist")
                .contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
    }

    private MvcResult whitelistPut(long id, String json) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.put("/user/device-whitelist/{id}", id)
                .contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
    }

    private MvcResult unbindRequest(long userId, String remarks) throws Exception {
        var request = MockMvcRequestBuilders.delete("/user/device-mapping/{userId}", userId);
        if (remarks != null) {
            request.param("remarks", remarks);
        }
        return mockMvc.perform(request).andReturn();
    }

    /** A non-administrator caller: a mobile health worker role, which AuthenticationFilter would let through. */
    private void asStaff() {
        asRole("SPICE_KIT_USER");
    }

    private void asRole(String roleName) {
        UserContextDTO context = new UserContextDTO();
        context.setId(UserItData.SUPER_USER_ID);
        context.setUsername("sk.caller");
        context.setTenantId(UserItData.SEED_TENANT_ID);
        context.setClient(Constants.CLIENT_SPICE_MOBILE);
        context.setIsSuperUser(false);
        context.setRoles(List.of(new Role(UserItData.ROLE_SK, roleName)));
        UserContextHolder.setUserDto(context);
    }
}
