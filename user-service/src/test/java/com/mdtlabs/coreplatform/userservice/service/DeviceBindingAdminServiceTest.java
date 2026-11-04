package com.mdtlabs.coreplatform.userservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.mockito.ArgumentCaptor;
import java.util.Optional;
import java.util.function.Consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.MessageValidator;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingService;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceWhitelistService;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DeviceWhitelistRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDeviceDetailsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceWhitelist;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.service.geoscope.GeoScopeService;

/**
 * Unit tests for {@link DeviceBindingAdminService} (UHIS-3229).
 */
@ExtendWith(MockitoExtension.class)
class DeviceBindingAdminServiceTest {

    private static final Long USER_ID = 7L;

    @InjectMocks
    private DeviceBindingAdminService adminService;

    @Mock
    private DeviceBindingService deviceBindingService;

    @Mock
    private DeviceWhitelistService deviceWhitelistService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private GeoScopeService geoScopeService;

    @AfterEach
    void clearContext() {
        UserContextHolder.clear();
    }

    private void callerWithRole(String roleName, boolean superUser) {
        UserContextDTO context = new UserContextDTO();
        context.setId(1L);
        context.setUsername("admin");
        context.setIsSuperUser(superUser);
        if (null != roleName) {
            context.setRoles(List.of(new Role(1L, roleName)));
        }
        UserContextHolder.setUserDto(context);
    }

    /** Error messages live in user-service's properties file; stub the lookup for exception construction. */
    private void withMessages(Consumer<MockedStatic<MessageValidator>> body) {
        MessageValidator validator = mock(MessageValidator.class);
        when(validator.getMessage(anyString(), anyString(), nullable(String.class))).thenReturn("message");
        try (MockedStatic<MessageValidator> messages = mockStatic(MessageValidator.class)) {
            messages.when(MessageValidator::getInstance).thenReturn(validator);
            body.accept(messages);
        }
    }

    @Test
    void superAdminUnbindsAndRevokesSessions() {
        callerWithRole(Constants.ROLE_SUPER_ADMIN, false);
        User user = new User();
        user.setUsername("sk.user");
        when(deviceBindingService.unbind(USER_ID, "admin", "Phone replaced")).thenReturn("D101");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        assertEquals("D101", adminService.unbind(USER_ID, "Phone replaced"));

        verify(userService).deleteUserTokenByUserName("sk.user", USER_ID);
    }

    @Test
    void superUserRoleIsAllowed() {
        callerWithRole(Constants.ROLE_SUPER_USER, false);
        when(deviceBindingService.unbind(USER_ID, "admin", null)).thenReturn("D101");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertEquals("D101", adminService.unbind(USER_ID, null));
    }

    @Test
    void areaAndDivisionalManagersCanUnbind() {
        for (String role : new String[]{Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER}) {
            callerWithRole(role, false);
            when(deviceBindingService.unbind(USER_ID, "admin", null)).thenReturn("D101");
            when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

            assertEquals("D101", adminService.unbind(USER_ID, null));
        }
    }

    @Test
    void managerCannotUnbindUserOutsideTheirArea() {
        for (String role : new String[]{Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER}) {
            callerWithRole(role, false);
            org.mockito.Mockito.doThrow(new ForbiddenException(1001)).when(geoScopeService).assertUserAccessible(USER_ID);

            assertThrows(ForbiddenException.class, () -> adminService.unbind(USER_ID, null));
        }
        verify(deviceBindingService, never()).unbind(any(), any(), any());
        verifyNoInteractions(userService);
    }

    @Test
    void managerCannotReadDeviceOfUserOutsideTheirArea() {
        for (String role : new String[]{Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER}) {
            callerWithRole(role, false);
            org.mockito.Mockito.doThrow(new ForbiddenException(1001)).when(geoScopeService).assertUserAccessible(USER_ID);

            assertThrows(ForbiddenException.class, () -> adminService.getDeviceDetails(USER_ID));
        }
        verify(deviceBindingService, never()).getActiveDevice(any());
    }

    @Test
    void scopeIsCheckedAfterTheRoleCheckAndNotForForbiddenCallers() {
        callerWithRole("SOME_OTHER_ROLE", false);

        assertThrows(ForbiddenException.class, () -> adminService.getDeviceDetails(USER_ID));
        assertThrows(ForbiddenException.class, () -> adminService.unbind(USER_ID, null));
        verifyNoInteractions(geoScopeService);
    }

    @Test
    void areaAndDivisionalManagersCannotManageWhitelist() {
        for (String role : new String[]{Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER}) {
            callerWithRole(role, false);
            withMessages(messages -> assertThrows(ForbiddenException.class,
                    () -> adminService.addWhitelistedDevice(request("QA-1", null, null))));
        }
        verifyNoInteractions(deviceWhitelistService);
    }

    @Test
    void managersAndAdministratorsCanReadDeviceDetails() {
        UserDeviceDetailsDTO details = new UserDeviceDetailsDTO("Galaxy", "SM-A145F", "Android", "D101");
        when(deviceBindingService.getActiveDevice(USER_ID)).thenReturn(details);
        for (String role : new String[]{Constants.ROLE_SUPER_ADMIN, Constants.ROLE_SUPER_USER,
                Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER}) {
            callerWithRole(role, false);

            assertSame(details, adminService.getDeviceDetails(USER_ID));
        }
    }

    @Test
    void deviceDetailsAreForbiddenForOtherRolesAndMissingContext() {
        callerWithRole("SPICE_KIT", false);
        withMessages(messages -> assertThrows(ForbiddenException.class, () -> adminService.getDeviceDetails(USER_ID)));
        UserContextHolder.clear();
        withMessages(messages -> assertThrows(ForbiddenException.class, () -> adminService.getDeviceDetails(USER_ID)));

        verifyNoInteractions(deviceBindingService);
    }

    @Test
    void deviceDetailsWithNullUserIdIsNotFound() {
        callerWithRole(Constants.ROLE_AREA_MANAGER, false);
        withMessages(messages -> assertThrows(DataNotFoundException.class, () -> adminService.getDeviceDetails(null)));
    }

    @Test
    void superUserFlagIsAllowed() {
        callerWithRole(null, true);
        when(deviceBindingService.unbind(USER_ID, "admin", null)).thenReturn("D101");

        assertEquals("D101", adminService.unbind(USER_ID, null));
    }

    @Test
    void nonAdministratorIsForbiddenAndNothingHappens() {
        callerWithRole("SPICE_KIT", false);
        withMessages(messages -> assertThrows(ForbiddenException.class, () -> adminService.unbind(USER_ID, null)));

        verifyNoInteractions(deviceBindingService, userService);
    }

    @Test
    void missingCallerContextIsForbidden() {
        UserContextHolder.clear();
        withMessages(messages -> assertThrows(ForbiddenException.class, () -> adminService.unbind(USER_ID, null)));

        verifyNoInteractions(deviceBindingService, userService);
    }

    @Test
    void missingActiveDevicePropagatesNotFoundAndDoesNotRevokeSessions() {
        callerWithRole(Constants.ROLE_SUPER_ADMIN, false);
        when(deviceBindingService.unbind(USER_ID, "admin", null)).thenAnswer(invocation -> {
            throw new DataNotFoundException(3011);
        });
        withMessages(messages -> assertThrows(DataNotFoundException.class, () -> adminService.unbind(USER_ID, null)));

        verify(userService, never()).deleteUserTokenByUserName(anyString(), anyLong());
    }

    @Test
    void nullUserIdIsNotFound() {
        callerWithRole(Constants.ROLE_SUPER_ADMIN, false);
        withMessages(messages -> assertThrows(DataNotFoundException.class, () -> adminService.unbind(null, null)));

        verifyNoInteractions(deviceBindingService);
    }

    @Test
    void remarksAreTruncatedTo500Characters() {
        callerWithRole(Constants.ROLE_SUPER_ADMIN, false);
        String longRemarks = "x".repeat(900);
        when(deviceBindingService.unbind(eq(USER_ID), eq("admin"), eq("x".repeat(500)))).thenReturn("D101");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertEquals("D101", adminService.unbind(USER_ID, longRemarks));
    }

    private static DeviceWhitelistRequestDTO request(String deviceId, String description, Boolean active) {
        DeviceWhitelistRequestDTO dto = new DeviceWhitelistRequestDTO();
        dto.setDeviceId(deviceId);
        dto.setDescription(description);
        dto.setActive(active);
        return dto;
    }

    @Test
    void administratorAddsWhitelistedDevice() {
        callerWithRole(Constants.ROLE_SUPER_ADMIN, false);
        DeviceWhitelist created = new DeviceWhitelist();
        when(deviceWhitelistService.add("QA-1", "QA phone", "admin")).thenReturn(created);

        assertSame(created, adminService.addWhitelistedDevice(request("QA-1", "QA phone", null)));
    }

    @Test
    void whitelistOperationsAreForbiddenForNonAdministrators() {
        callerWithRole("SPICE_KIT", false);
        withMessages(messages -> {
            assertThrows(ForbiddenException.class, () -> adminService.addWhitelistedDevice(request("QA-1", null, null)));
            assertThrows(ForbiddenException.class, () -> adminService.listWhitelistedDevices(null, null, 0, 20));
            assertThrows(ForbiddenException.class, () -> adminService.setWhitelistedDeviceStatus(1L, true));
        });

        verifyNoInteractions(deviceWhitelistService);
    }

    @Test
    void addWithoutBodyIsBadRequest() {
        callerWithRole(Constants.ROLE_SUPER_ADMIN, false);
        withMessages(messages -> assertThrows(BadRequestException.class, () -> adminService.addWhitelistedDevice(null)));

        verifyNoInteractions(deviceWhitelistService);
    }

    @Test
    void listClampsPagingAndSortsNewestFirst() {
        callerWithRole(Constants.ROLE_SUPER_USER, false);
        Page<DeviceWhitelist> page = new PageImpl<>(List.of());
        when(deviceWhitelistService.list(any(), any(), any(Pageable.class))).thenReturn(page);

        assertSame(page, adminService.listWhitelistedDevices(true, "qa", -3, 5000));

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(deviceWhitelistService).list(eq(true), eq("qa"), pageable.capture());
        assertEquals(0, pageable.getValue().getPageNumber());
        assertEquals(100, pageable.getValue().getPageSize());
        assertEquals("id: DESC", pageable.getValue().getSort().toString());
    }

    @Test
    void setStatusDelegatesWithCallerName() {
        callerWithRole(Constants.ROLE_SUPER_ADMIN, false);
        DeviceWhitelist updated = new DeviceWhitelist();
        when(deviceWhitelistService.setActive(3L, false, "admin")).thenReturn(updated);

        assertSame(updated, adminService.setWhitelistedDeviceStatus(3L, false));
    }

    @Test
    void setStatusWithoutActiveFlagIsBadRequest() {
        callerWithRole(Constants.ROLE_SUPER_ADMIN, false);
        withMessages(messages -> assertThrows(BadRequestException.class,
                () -> adminService.setWhitelistedDeviceStatus(3L, null)));

        verifyNoInteractions(deviceWhitelistService);
    }
}
