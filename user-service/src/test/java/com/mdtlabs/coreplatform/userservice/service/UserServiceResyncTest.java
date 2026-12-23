package com.mdtlabs.coreplatform.userservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.RedisTemplate;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ServicesException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserResyncRequest;
import com.mdtlabs.coreplatform.commonservice.common.repository.UserTokenRepository;
import com.mdtlabs.coreplatform.userservice.apiinterface.OfflineServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.model.ResyncFreezeOutcome;
import com.mdtlabs.coreplatform.userservice.model.ResyncFreezeRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncScope;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserResyncRequestRepository;
import com.mdtlabs.coreplatform.userservice.service.impl.UserServiceImpl;
import com.mdtlabs.coreplatform.userservice.util.UserTransactionExecutor;

/**
 * UHIS-3301: remote resync trigger ({@code requestResync}) and freeze/release
 * ({@code updateResyncFreeze}) in {@link UserServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceResyncTest {

    private static final Long USER_A = 123L;
    private static final Long USER_B = 456L;

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    com.mdtlabs.coreplatform.userservice.service.geoscope.MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserResyncRequestRepository userResyncRequestRepository;

    @Mock
    private OfflineServiceApiInterface offlineServiceApiInterface;

    @Mock
    private UserTransactionExecutor userTransactionExecutor;

    @Mock
    private UserTokenRepository userTokenRepository;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private com.mdtlabs.coreplatform.userservice.util.PersistentSessionRevoker persistentSessionRevoker;

    private MockedStatic<CommonUtil> commonUtil;

    @BeforeEach
    void setUp() {
        commonUtil = mockStatic(CommonUtil.class);
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("Bearer caller-token");
        commonUtil.when(CommonUtil::getAuthCookie).thenReturn(null);
        commonUtil.when(CommonUtil::getClient).thenReturn("admin");
        setCaller(Constants.ROLE_SUPER_ADMIN);
        // The executor is a proxy-backed transaction boundary in production; here it just runs the work.
        when(userTransactionExecutor.write(any())).thenAnswer(invocation -> ((Supplier<?>) invocation.getArgument(0)).get());
        when(userTransactionExecutor.loadUsers(any(), any())).thenAnswer(invocation -> ((Supplier<?>) invocation.getArgument(0)).get());
        when(userResyncRequestRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(userResyncRequestRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(userResyncRequestRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        when(userTokenRepository.findByUserIdAndIsActiveTrue(anyLong())).thenReturn(new ArrayList<>());
    }

    @AfterEach
    void tearDown() {
        commonUtil.close();
        UserContextHolder.clear();
    }

    private static void setCaller(String roleName) {
        Role role = new Role();
        role.setName(roleName);
        UserContextDTO caller = new UserContextDTO();
        caller.setId(1L);
        caller.setRoles(List.of(role));
        UserContextHolder.setUserDto(caller);
    }

    private static User user(Long id) {
        return user(id, Constants.ROLE_SHASTIYA_KORMI);
    }

    private static User user(Long id, String roleName) {
        User user = new User();
        user.setId(id);
        user.setUsername("user-" + id);
        Role role = new Role();
        role.setName(roleName);
        user.setRoles(new java.util.HashSet<>(List.of(role)));
        return user;
    }

    private void givenUsers(Long... ids) {
        List<User> users = new ArrayList<>();
        for (Long id : ids) {
            users.add(user(id));
        }
        when(userRepository.findByIdInAndIsDeletedAndIsActive(anyList(), eq(false), eq(true))).thenReturn(users);
    }

    @Test
    void freezeIsRejectedForNonSkUsersAndNothingIsWritten() {
        for (String roleName : List.of(Constants.ROLE_NURSE, Constants.ROLE_PROGRAM_ORGANIZER,
                Constants.ROLE_FIELD_ORGANIZER)) {
            when(userRepository.findByIdInAndIsDeletedAndIsActive(anyList(), eq(false), eq(true)))
                    .thenReturn(List.of(user(5L, roleName)));
            org.junit.jupiter.api.Assertions.assertThrows(
                    com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException.class,
                    () -> userService.requestResync(trigger(true, true, true, 5L)));
            org.junit.jupiter.api.Assertions.assertThrows(
                    com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException.class,
                    () -> userService.updateResyncFreeze(freezeRequest(true, false, 5L)));
        }
        verify(userResyncRequestRepository, org.mockito.Mockito.never()).save(any());
        verify(userResyncRequestRepository, org.mockito.Mockito.never()).saveAll(anyList());
    }

    @Test
    void freezeIsRejectedWhenAnyTargetIsNotSk() {
        when(userRepository.findByIdInAndIsDeletedAndIsActive(anyList(), eq(false), eq(true)))
                .thenReturn(List.of(user(5L), user(6L, Constants.ROLE_NURSE)));
        org.junit.jupiter.api.Assertions.assertThrows(
                com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException.class,
                () -> userService.requestResync(trigger(true, true, true, 5L, 6L)));
        verify(userResyncRequestRepository, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void releaseIsStillAllowedForNonSkUsers() {
        when(userRepository.findByIdInAndIsDeletedAndIsActive(anyList(), eq(false), eq(true)))
                .thenReturn(List.of(user(5L, Constants.ROLE_NURSE)));
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList()))
                .thenReturn(List.of(activeRow(5L, "t", true)));
        userService.updateResyncFreeze(freezeRequest(false, false, 5L));
        verify(userResyncRequestRepository).saveAll(anyList());
    }

    private static UserResyncRequest activeRow(Long userId, String token, boolean frozen) {
        UserResyncRequest row = new UserResyncRequest();
        row.setId(userId * 10);
        row.setUserId(userId);
        row.setResyncToken(token);
        row.setResyncScope(ResyncScope.HOUSEHOLDS.name());
        row.setFrozen(frozen);
        return row;
    }

    private static ResyncRequestDTO trigger(boolean freeze, boolean revokeSession, boolean clearPreSyncFiles, Long... ids) {
        ResyncRequestDTO request = new ResyncRequestDTO();
        request.setUserIds(List.of(ids));
        request.setScope(ResyncScope.MEMBERS);
        request.setFreeze(freeze);
        request.setRevokeSession(revokeSession);
        request.setClearPreSyncFiles(clearPreSyncFiles);
        return request;
    }

    private static ResyncFreezeRequestDTO freezeRequest(boolean frozen, boolean clearPreSyncFiles, Long... ids) {
        ResyncFreezeRequestDTO request = new ResyncFreezeRequestDTO();
        request.setUserIds(List.of(ids));
        request.setFreeze(frozen);
        request.setClearPreSyncFiles(clearPreSyncFiles);
        return request;
    }

    private List<UserResyncRequest> savedNewRows() {
        ArgumentCaptor<UserResyncRequest> captor = ArgumentCaptor.forClass(UserResyncRequest.class);
        verify(userResyncRequestRepository, org.mockito.Mockito.atLeast(0)).save(captor.capture());
        return captor.getAllValues();
    }

    // ---- requestResync -------------------------------------------------------------------------

    @Test
    void requestResyncRejectsEmptyOrNullUserIds() {
        ResyncRequestDTO empty = trigger(false, true, true);
        ResyncRequestDTO nullIds = trigger(false, true, true);
        nullIds.setUserIds(null);

        assertEquals(3015, assertThrows(BadRequestException.class, () -> userService.requestResync(empty)).getCode());
        assertEquals(3015, assertThrows(BadRequestException.class, () -> userService.requestResync(nullIds)).getCode());
        verify(userResyncRequestRepository, never()).save(any());
    }

    @Test
    void requestResyncRejectsMissingScope() {
        ResyncRequestDTO request = trigger(false, true, true, USER_A);
        request.setScope(null);

        ServicesException exception = assertThrows(BadRequestException.class, () -> userService.requestResync(request));

        assertEquals(3016, exception.getCode());
        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
    }

    @Test
    void unknownScopeNameMapsToNullAndIsRejected() {
        assertEquals(ResyncScope.ASSESSMENT_HISTORY, ResyncScope.fromName("ASSESSMENT_HISTORY"));
        assertEquals(null, ResyncScope.fromName("EVERYTHING"));
    }

    @Test
    void requestResyncRejectsUnknownUserIds() {
        givenUsers(USER_A);

        ServicesException exception = assertThrows(DataNotFoundException.class,
                () -> userService.requestResync(trigger(false, true, true, USER_A, USER_B)));

        assertEquals(3017, exception.getCode());
        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
        verify(userResyncRequestRepository, never()).save(any());
    }

    @Test
    void requestResyncRejectsCallerWithoutAdministratorRole() {
        setCaller("SHASTIYA_KORMI");
        givenUsers(USER_A);

        assertThrows(ForbiddenException.class, () -> userService.requestResync(trigger(false, true, true, USER_A)));
        verify(userResyncRequestRepository, never()).save(any());
    }

    @Test
    void requestResyncMintsDistinctTokenPerUserWithScopeAndOneActiveRowEach() {
        givenUsers(USER_A, USER_B);

        Map<Long, String> tokens = userService.requestResync(trigger(false, true, true, USER_A, USER_B));

        assertEquals(2, tokens.size());
        assertNotEquals(tokens.get(USER_A), tokens.get(USER_B));
        tokens.values().forEach(token -> assertNotNull(UUID.fromString(token)));
        List<UserResyncRequest> saved = savedNewRows();
        assertEquals(2, saved.size());
        saved.forEach(row -> {
            assertEquals(ResyncScope.MEMBERS.name(), row.getResyncScope());
            assertFalse(row.isFrozen());
            assertTrue(row.isActive());
            assertEquals(tokens.get(row.getUserId()), row.getResyncToken());
        });
    }

    @Test
    void requestResyncDeactivatesAndFlushesPreviousRowBeforeInsertingTheNewOne() {
        givenUsers(USER_A);
        UserResyncRequest previous = activeRow(USER_A, "old-token", true);
        when(userResyncRequestRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_A)).thenReturn(previous);

        Map<Long, String> tokens = userService.requestResync(trigger(false, true, true, USER_A));

        assertFalse(previous.isActive());
        InOrder order = inOrder(userResyncRequestRepository);
        order.verify(userResyncRequestRepository).saveAndFlush(previous);
        order.verify(userResyncRequestRepository).save(any(UserResyncRequest.class));
        assertNotEquals("old-token", tokens.get(USER_A));
        // The replacement is frozen only if the new call says so.
        assertFalse(savedNewRows().getFirst().isFrozen());
    }

    @Test
    void requestResyncWithoutPreviousRowInsertsWithoutDeactivation() {
        givenUsers(USER_A);

        userService.requestResync(trigger(false, true, true, USER_A));

        verify(userResyncRequestRepository, never()).saveAndFlush(any());
        verify(userResyncRequestRepository, times(1)).save(any());
    }

    @Test
    void requestResyncOrdersInvalidationThenPersistenceThenRevocation() {
        givenUsers(USER_A);
        UserResyncRequest previous = activeRow(USER_A, "old-token", false);
        when(userResyncRequestRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_A)).thenReturn(previous);

        userService.requestResync(trigger(false, true, true, USER_A));

        InOrder order = inOrder(offlineServiceApiInterface, userResyncRequestRepository, userTokenRepository);
        order.verify(offlineServiceApiInterface).invalidatePreSyncFiles("Bearer caller-token", null, "admin", List.of("user-123"));
        order.verify(userResyncRequestRepository).saveAndFlush(previous);
        order.verify(userResyncRequestRepository).save(any(UserResyncRequest.class));
        order.verify(userTokenRepository).findByUserIdAndIsActiveTrue(USER_A);
    }

    @Test
    void requestResyncPersistsNothingWhenInvalidationFails() {
        givenUsers(USER_A);
        when(offlineServiceApiInterface.invalidatePreSyncFiles(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("offline-service down"));

        assertThrows(RuntimeException.class, () -> userService.requestResync(trigger(false, true, true, USER_A)));

        verify(userTransactionExecutor, never()).write(any());
        verify(userResyncRequestRepository, never()).save(any());
        verify(userResyncRequestRepository, never()).saveAndFlush(any());
        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(anyLong());
    }

    @Test
    void requestResyncWithFreezeSkipsInvalidationSavesFrozenAndAlwaysRevokes() {
        givenUsers(USER_A);

        userService.requestResync(trigger(true, false, true, USER_A));

        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
        assertTrue(savedNewRows().getFirst().isFrozen());
        verify(userTokenRepository).findByUserIdAndIsActiveTrue(USER_A);
    }

    @Test
    void requestResyncWithoutRevokeSessionSkipsRevocationForANormalReset() {
        givenUsers(USER_A);

        userService.requestResync(trigger(false, false, true, USER_A));

        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(anyLong());
    }

    @Test
    void requestResyncWithoutClearPreSyncFilesSkipsInvalidation() {
        givenUsers(USER_A);

        userService.requestResync(trigger(false, true, false, USER_A));

        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
        verify(userResyncRequestRepository).save(any());
    }

    @Test
    void requestResyncReportsConcurrentTriggerAsConflictAndDoesNotRevoke() {
        givenUsers(USER_A);
        org.mockito.Mockito.doThrow(
                new DataIntegrityViolationException("duplicate key value violates unique constraint \"uq_user_resync_request_active\""))
                .when(userTransactionExecutor).write(any());

        ServicesException exception = assertThrows(DataConflictException.class,
                () -> userService.requestResync(trigger(false, true, true, USER_A)));

        assertEquals(3019, exception.getCode());
        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(anyLong());
    }

    // ---- updateResyncFreeze --------------------------------------------------------------------

    @Test
    void updateResyncFreezeRejectsEmptyUserIds() {
        assertEquals(3015, assertThrows(BadRequestException.class,
                () -> userService.updateResyncFreeze(freezeRequest(true, true))).getCode());
    }

    @Test
    void updateResyncFreezeRejectsWholeRequestWhenAnyUserHasNoActiveRow() {
        givenUsers(USER_A, USER_B);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList()))
                .thenReturn(List.of(activeRow(USER_A, "token-a", false)));

        ServicesException exception = assertThrows(BadRequestException.class,
                () -> userService.updateResyncFreeze(freezeRequest(true, true, USER_A, USER_B)));

        assertEquals(3018, exception.getCode());
        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
        verify(userResyncRequestRepository, never()).saveAll(anyList());
        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(anyLong());
    }

    @Test
    void freezeUpdatesExistingRowKeepsTokenSkipsInvalidationAndRevokes() {
        givenUsers(USER_A);
        UserResyncRequest active = activeRow(USER_A, "token-a", false);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList())).thenReturn(List.of(active));

        Map<Long, String> outcomes = userService.updateResyncFreeze(freezeRequest(true, true, USER_A));

        assertEquals(Map.of(USER_A, ResyncFreezeOutcome.FROZEN.name()), outcomes);
        assertTrue(active.isFrozen());
        assertTrue(active.isActive());
        assertEquals("token-a", active.getResyncToken());
        assertEquals(ResyncScope.HOUSEHOLDS.name(), active.getResyncScope());
        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
        verify(userResyncRequestRepository, never()).save(any());
        verify(userResyncRequestRepository).saveAll(List.of(active));
        verify(userTokenRepository).findByUserIdAndIsActiveTrue(USER_A);
    }

    @Test
    void releaseInvalidatesSlicesBeforeUpdatingRowThenRevokes() {
        givenUsers(USER_A);
        UserResyncRequest active = activeRow(USER_A, "token-a", true);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList())).thenReturn(List.of(active));

        Map<Long, String> outcomes = userService.updateResyncFreeze(freezeRequest(false, true, USER_A));

        assertEquals(Map.of(USER_A, ResyncFreezeOutcome.RELEASED.name()), outcomes);
        assertFalse(active.isFrozen());
        assertEquals("token-a", active.getResyncToken());
        InOrder order = inOrder(offlineServiceApiInterface, userResyncRequestRepository, userTokenRepository);
        order.verify(offlineServiceApiInterface).invalidatePreSyncFiles(any(), any(), any(), eq(List.of("user-123")));
        order.verify(userResyncRequestRepository).saveAll(List.of(active));
        order.verify(userTokenRepository).findByUserIdAndIsActiveTrue(USER_A);
        verify(userResyncRequestRepository, never()).save(any());
    }

    @Test
    void releaseWithoutClearPreSyncFilesSkipsInvalidationButStillRevokes() {
        givenUsers(USER_A);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList()))
                .thenReturn(List.of(activeRow(USER_A, "token-a", true)));

        userService.updateResyncFreeze(freezeRequest(false, false, USER_A));

        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
        verify(userTokenRepository).findByUserIdAndIsActiveTrue(USER_A);
    }

    @Test
    void releaseUpdatesNothingWhenInvalidationFails() {
        givenUsers(USER_A);
        UserResyncRequest active = activeRow(USER_A, "token-a", true);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList())).thenReturn(List.of(active));
        when(offlineServiceApiInterface.invalidatePreSyncFiles(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("offline-service down"));

        assertThrows(RuntimeException.class, () -> userService.updateResyncFreeze(freezeRequest(false, true, USER_A)));

        assertTrue(active.isFrozen());
        verify(userTransactionExecutor, never()).write(any());
        verify(userResyncRequestRepository, never()).saveAll(anyList());
        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(anyLong());
    }

    // ---- UHIS-3355: release acts only on frozen users -----------------------------------------

    private void verifyNoReleaseSideEffects() {
        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
        verify(userResyncRequestRepository, never()).saveAll(anyList());
        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(anyLong());
    }

    @Test
    void releaseOnNotFrozenUserIsNoOp() {
        givenUsers(USER_A);
        UserResyncRequest active = activeRow(USER_A, "token-a", false);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList())).thenReturn(List.of(active));

        Map<Long, String> outcomes = userService.updateResyncFreeze(freezeRequest(false, true, USER_A));

        assertEquals(Map.of(USER_A, ResyncFreezeOutcome.NOT_FROZEN.name()), outcomes);
        assertFalse(active.isFrozen());
        verifyNoReleaseSideEffects();
        verify(userTransactionExecutor, never()).write(any());
    }

    @Test
    void releaseOnUserWithNoActiveRowIsNoOp() {
        givenUsers(USER_A);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList())).thenReturn(List.of());

        Map<Long, String> outcomes = userService.updateResyncFreeze(freezeRequest(false, true, USER_A));

        assertEquals(Map.of(USER_A, ResyncFreezeOutcome.NOT_FROZEN.name()), outcomes);
        verifyNoReleaseSideEffects();
        verify(userTransactionExecutor, never()).write(any());
    }

    @Test
    void releaseIsIdempotent() {
        givenUsers(USER_A);
        UserResyncRequest active = activeRow(USER_A, "token-a", true);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList())).thenReturn(List.of(active));

        Map<Long, String> first = userService.updateResyncFreeze(freezeRequest(false, true, USER_A));
        Map<Long, String> second = userService.updateResyncFreeze(freezeRequest(false, true, USER_A));

        assertEquals(Map.of(USER_A, ResyncFreezeOutcome.RELEASED.name()), first);
        assertEquals(Map.of(USER_A, ResyncFreezeOutcome.NOT_FROZEN.name()), second);
        assertFalse(active.isFrozen());
        verify(offlineServiceApiInterface, times(1)).invalidatePreSyncFiles(any(), any(), any(), any());
        verify(userResyncRequestRepository, times(1)).saveAll(anyList());
        verify(userTokenRepository, times(1)).findByUserIdAndIsActiveTrue(USER_A);
    }

    @Test
    void releaseMixedBatchOnlyActsOnFrozenUsers() {
        givenUsers(USER_A, USER_B);
        UserResyncRequest frozenA = activeRow(USER_A, "token-a", true);
        UserResyncRequest notFrozenB = activeRow(USER_B, "token-b", false);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList()))
                .thenReturn(List.of(frozenA, notFrozenB));

        Map<Long, String> outcomes = userService.updateResyncFreeze(freezeRequest(false, true, USER_A, USER_B));

        assertEquals(Map.of(USER_A, ResyncFreezeOutcome.RELEASED.name(), USER_B, ResyncFreezeOutcome.NOT_FROZEN.name()),
                outcomes);
        assertFalse(frozenA.isFrozen());
        verify(offlineServiceApiInterface).invalidatePreSyncFiles(any(), any(), any(), eq(List.of("user-" + USER_A)));
        verify(userResyncRequestRepository).saveAll(List.of(frozenA));
        verify(userTokenRepository).findByUserIdAndIsActiveTrue(USER_A);
        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(USER_B);
    }

    @Test
    void releaseSkipsRowReleasedConcurrentlyBeforeTheWrite() {
        givenUsers(USER_A);
        UserResyncRequest frozen = activeRow(USER_A, "token-a", true);
        UserResyncRequest releasedMeanwhile = activeRow(USER_A, "token-a", false);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList()))
                .thenReturn(List.of(frozen), List.of(releasedMeanwhile));

        Map<Long, String> outcomes = userService.updateResyncFreeze(freezeRequest(false, false, USER_A));

        assertEquals(Map.of(USER_A, ResyncFreezeOutcome.NOT_FROZEN.name()), outcomes);
        verify(userResyncRequestRepository, never()).saveAll(anyList());
        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(anyLong());
    }

    @Test
    void releaseWithScopeUpdatesScopeAndKeepsToken() {
        givenUsers(USER_A);
        UserResyncRequest active = activeRow(USER_A, "token-a", true);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList())).thenReturn(List.of(active));
        ResyncFreezeRequestDTO request = freezeRequest(false, true, USER_A);
        request.setScope(ResyncScope.ASSESSMENT_HISTORY.name());

        userService.updateResyncFreeze(request);

        assertFalse(active.isFrozen());
        assertEquals(ResyncScope.ASSESSMENT_HISTORY.name(), active.getResyncScope());
        assertEquals("token-a", active.getResyncToken());
        verify(userResyncRequestRepository).saveAll(List.of(active));
        verify(userTokenRepository).findByUserIdAndIsActiveTrue(USER_A);
    }

    @Test
    void updateResyncFreezeWithBlankScopeKeepsCurrentScope() {
        givenUsers(USER_A);
        UserResyncRequest active = activeRow(USER_A, "token-a", false);
        when(userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(anyList())).thenReturn(List.of(active));
        ResyncFreezeRequestDTO request = freezeRequest(true, true, USER_A);
        request.setScope("  ");

        userService.updateResyncFreeze(request);

        assertTrue(active.isFrozen());
        assertEquals(ResyncScope.HOUSEHOLDS.name(), active.getResyncScope());
    }

    @Test
    void updateResyncFreezeRejectsUnknownScopeBeforeAnyCallOrWrite() {
        givenUsers(USER_A);
        ResyncFreezeRequestDTO request = freezeRequest(false, true, USER_A);
        request.setScope("HOUSHOLDS");

        ServicesException exception = assertThrows(BadRequestException.class, () -> userService.updateResyncFreeze(request));

        assertEquals(3016, exception.getCode());
        verify(offlineServiceApiInterface, never()).invalidatePreSyncFiles(any(), any(), any(), any());
        verify(userTransactionExecutor, never()).write(any());
        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(anyLong());
    }

    // ---- getResyncRequests ---------------------------------------------------------------------

    @Test
    void getResyncRequestsListsCurrentRowsWithUserNamesNewestFirst() {
        UserResyncRequest row = activeRow(USER_A, "token-a", true);
        when(userResyncRequestRepository.searchResyncRequests(eq(true), eq(List.of(-1L)), eq(true), eq(null), any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(row)));
        when(userRepository.findByIdIn(List.of(USER_A))).thenReturn(List.of(user(USER_A)));

        var response = userService.getResyncRequests(new com.mdtlabs.coreplatform.userservice.model.ResyncListRequestDTO());

        assertEquals(1L, response.getTotalCount());
        var dto = response.getData().getFirst();
        assertEquals(USER_A, dto.getUserId());
        assertEquals("user-123", dto.getUsername());
        assertEquals("token-a", dto.getResyncToken());
        assertTrue(dto.isFrozen());
        ArgumentCaptor<org.springframework.data.domain.Pageable> pageable =
                ArgumentCaptor.forClass(org.springframework.data.domain.Pageable.class);
        verify(userResyncRequestRepository).searchResyncRequests(eq(true), any(), eq(true), eq(null), pageable.capture());
        assertTrue(pageable.getValue().getSort().getOrderFor("createdAt").isDescending());
    }

    @Test
    void getResyncRequestsPassesUserHistoryAndFrozenFilters() {
        when(userResyncRequestRepository.searchResyncRequests(anyBooleanArg(), anyList(), anyBooleanArg(), any(), any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of()));
        var request = new com.mdtlabs.coreplatform.userservice.model.ResyncListRequestDTO();
        request.setUserIds(List.of(USER_A));
        request.setActiveOnly(false);
        request.setFrozen(Boolean.FALSE);

        var response = userService.getResyncRequests(request);

        assertEquals(0L, response.getTotalCount());
        verify(userResyncRequestRepository).searchResyncRequests(eq(false), eq(List.of(USER_A)), eq(false), eq(Boolean.FALSE), any());
        verify(userRepository, never()).findByIdIn(anyList());
    }

    @Test
    void getResyncRequestsRejectsCallerWithoutAdministratorRole() {
        setCaller("SHASTIYA_KORMI");

        assertThrows(ForbiddenException.class,
                () -> userService.getResyncRequests(new com.mdtlabs.coreplatform.userservice.model.ResyncListRequestDTO()));
    }

    private static boolean anyBooleanArg() {
        return org.mockito.ArgumentMatchers.anyBoolean();
    }
}
