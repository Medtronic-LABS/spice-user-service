package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.mdtlabs.coreplatform.userservice.model.ResyncFreezeRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncScope;
import com.mdtlabs.coreplatform.userservice.service.UserService;

/**
 * UHIS-3301: user_resync_request against a real PostgreSQL with the real Flyway migrations: the
 * one-active-row partial unique index, the trigger replacing the previous row, freeze/release in
 * place, the audit columns, and the permission rows.
 */
class UserResyncIT extends AbstractUserServiceIT {

    @Autowired
    private UserService userService;

    // UHIS-3355: only SK users can be frozen, so the default test user is an SK
    private long newUser() {
        return newUser(UserItData.ROLE_SK);
    }

    private long newUser(long roleId) {
        long userId = data.user("it.resync." + System.nanoTime(), UserItData.SEED_TENANT_ID, true);
        data.role(userId, roleId);
        return userId;
    }

    private ResultActions send(MockHttpServletRequestBuilder request, Object body) throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private void insertRow(long userId, String token, boolean active) {
        jdbc.update("insert into user_resync_request (user_id, resync_token, resync_scope, is_frozen, created_by, "
                + "updated_by, is_active, is_deleted) values (?, ?, 'MEMBERS', false, 1, 1, ?, false)", userId, token, active);
    }

    private long activeRows(long userId) {
        return data.count("select count(*) from user_resync_request where user_id = ? and is_active and not is_deleted", userId);
    }

    private static ResyncRequestDTO trigger(long userId, boolean freeze) {
        ResyncRequestDTO request = new ResyncRequestDTO();
        request.setUserIds(List.of(userId));
        request.setScope(ResyncScope.MEMBERS);
        request.setFreeze(freeze);
        return request;
    }

    private static ResyncFreezeRequestDTO freeze(long userId, boolean frozen) {
        ResyncFreezeRequestDTO request = new ResyncFreezeRequestDTO();
        request.setUserIds(List.of(userId));
        request.setFreeze(frozen);
        return request;
    }

    @Test
    void partialUniqueIndexRejectsSecondActiveRowForAUser() {
        long userId = newUser();
        insertRow(userId, "token-1", true);

        assertThrows(DuplicateKeyException.class, () -> insertRow(userId, "token-2", true));
    }

    @Test
    void deactivatedRowAllowsANewActiveRow() {
        long userId = newUser();
        insertRow(userId, "token-1", false);
        insertRow(userId, "token-2", true);

        assertEquals(1, activeRows(userId));
        assertEquals(2, data.count("select count(*) from user_resync_request where user_id = ?", userId));
    }

    @Test
    void triggerReplacesThePreviousRowAndKeepsHistory() {
        long userId = newUser();

        String first = userService.requestResync(trigger(userId, false)).get(userId);
        String second = userService.requestResync(trigger(userId, false)).get(userId);

        assertNotEquals(first, second);
        assertEquals(1, activeRows(userId));
        assertEquals(second, jdbc.queryForObject("select resync_token from user_resync_request where user_id = ? "
                + "and is_active and not is_deleted", String.class, userId));
        assertEquals(1, data.count("select count(*) from user_resync_request where user_id = ? and resync_token = ? "
                + "and not is_active and updated_by = ?", userId, first, UserItData.SUPER_USER_ID));
        verify(offlineServiceApiInterface, org.mockito.Mockito.times(2)).invalidatePreSyncFiles(any(), any(), any(), any());
    }

    @Test
    void freezeAndReleaseLeaveOneActiveRowWithTheSameTokenAndRecordTheAudit() {
        long userId = newUser();

        Map<Long, String> tokens = userService.requestResync(trigger(userId, true));
        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
        assertEquals(1, data.count("select count(*) from user_resync_request where user_id = ? and is_active "
                + "and is_frozen and created_by = ? and created_at is not null", userId, UserItData.SUPER_USER_ID));

        userService.updateResyncFreeze(freeze(userId, false));

        assertEquals(1, activeRows(userId));
        assertEquals(1, data.count("select count(*) from user_resync_request where user_id = ?", userId));
        Map<String, Object> row = jdbc.queryForMap("select resync_token, resync_scope, is_frozen, updated_by, "
                + "updated_at >= created_at as updated_after_create from user_resync_request where user_id = ?", userId);
        assertEquals(tokens.get(userId), row.get("resync_token"));
        assertEquals("MEMBERS", row.get("resync_scope"));
        assertEquals(Boolean.FALSE, row.get("is_frozen"));
        assertEquals(UserItData.SUPER_USER_ID, ((Number) row.get("updated_by")).longValue());
        assertEquals(Boolean.TRUE, row.get("updated_after_create"));
        verify(offlineServiceApiInterface).invalidatePreSyncFiles(any(), any(), any(), any());
    }

    @Test
    void releaseOnNeverFrozenUserIsANoOp() {
        long neverResynced = newUser();
        long notFrozen = newUser();
        insertRow(notFrozen, "token-nf", true);
        Map<String, Object> before = jdbc.queryForMap("select is_frozen, updated_at from user_resync_request "
                + "where user_id = ?", notFrozen);

        Map<Long, String> first = userService.updateResyncFreeze(freeze(neverResynced, false));
        Map<Long, String> second = userService.updateResyncFreeze(freeze(notFrozen, false));
        Map<Long, String> repeated = userService.updateResyncFreeze(freeze(notFrozen, false));

        assertEquals("NOT_FROZEN", first.get(neverResynced));
        assertEquals("NOT_FROZEN", second.get(notFrozen));
        assertEquals("NOT_FROZEN", repeated.get(notFrozen));
        assertEquals(0, data.count("select count(*) from user_resync_request where user_id = ?", neverResynced));
        assertEquals(before, jdbc.queryForMap("select is_frozen, updated_at from user_resync_request "
                + "where user_id = ?", notFrozen));
        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
    }

    @Test
    void failedInvalidationPersistsNothing() {
        long userId = newUser();
        when(offlineServiceApiInterface.invalidatePreSyncFiles(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("offline-service down"));

        assertThrows(RuntimeException.class, () -> userService.requestResync(trigger(userId, false)));

        assertEquals(0, data.count("select count(*) from user_resync_request where user_id = ?", userId));
    }

    @Test
    void permissionRowsAreRegisteredForSupportRoles() {
        for (String[] api : new String[][] {{"POST", "/user/resync", "USER_SERVICE"},
                {"PUT", "/user/resync", "USER_SERVICE"},
                {"POST", "/offline-sync/pre-sync/invalidate", "OFFLINE_SERVICE"},
                {"POST", "/user/resync/list", "USER_SERVICE"}}) {
            assertTrue(data.count("select count(*) from api_role_permission where method = ? and api = ? "
                    + "and service_name = ? and not is_deleted and 'SUPER_ADMIN' = any(roles) "
                    + "and 'SUPER_USER' = any(roles)", (Object[]) api) == 1, api[1]);
        }
    }

    @Test
    void listReturnsCurrentRowByDefaultAndHistoryOnRequest() {
        long userId = newUser();
        userService.requestResync(trigger(userId, false));
        String current = userService.requestResync(trigger(userId, true)).get(userId);
        com.mdtlabs.coreplatform.userservice.model.ResyncListRequestDTO filter =
                new com.mdtlabs.coreplatform.userservice.model.ResyncListRequestDTO();
        filter.setUserIds(List.of(userId));

        var currentOnly = userService.getResyncRequests(filter);
        filter.setActiveOnly(false);
        var history = userService.getResyncRequests(filter);
        filter.setFrozen(Boolean.FALSE);
        var unfrozenHistory = userService.getResyncRequests(filter);

        assertEquals(1L, currentOnly.getTotalCount());
        assertEquals(current, currentOnly.getData().getFirst().getResyncToken());
        assertTrue(currentOnly.getData().getFirst().isFrozen());
        assertTrue(currentOnly.getData().getFirst().getUsername().startsWith("it.resync."));
        assertEquals(2L, history.getTotalCount());
        assertEquals(current, history.getData().getFirst().getResyncToken());
        assertEquals(1L, unfrozenHistory.getTotalCount());
    }

    // UHIS-3355: the SK-only freeze guard holds for a direct API call, through the controller and
    // the shared exception handler, not just at the service layer.
    @Test
    void freezeOfNonSkUserIsRejectedThroughTheApi() throws Exception {
        long poUser = newUser(UserItData.ROLE_PO);

        send(MockMvcRequestBuilders.post("/user/resync"), trigger(poUser, true))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Freeze is only allowed for SK")));

        assertEquals(0, data.count("select count(*) from user_resync_request where user_id = ?", poUser));
        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
    }

    @Test
    void freezeUpdateOfNonSkUserIsRejectedThroughTheApi() throws Exception {
        long poUser = newUser(UserItData.ROLE_PO);
        insertRow(poUser, "token-1", true);

        send(MockMvcRequestBuilders.put("/user/resync"), freeze(poUser, true))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Freeze is only allowed for SK")));

        assertEquals(0, data.count("select count(*) from user_resync_request where user_id = ? and is_frozen", poUser));
    }

    @Test
    void skFreezeThroughTheApiSucceeds() throws Exception {
        long skUser = newUser();

        send(MockMvcRequestBuilders.post("/user/resync"), trigger(skUser, true)).andExpect(status().isOk());

        assertEquals(1, data.count("select count(*) from user_resync_request where user_id = ? and is_active "
                + "and is_frozen and not is_deleted", skUser));
    }
}
