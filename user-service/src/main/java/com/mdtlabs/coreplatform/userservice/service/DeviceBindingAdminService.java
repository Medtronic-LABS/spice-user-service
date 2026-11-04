package com.mdtlabs.coreplatform.userservice.service;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingService;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceWhitelistService;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DeviceWhitelistRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDeviceDetailsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceWhitelist;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.service.geoscope.GeoScopeService;

/**
 * Administrative operations of device binding (UHIS-3229): releasing a user's device and managing the
 * device whitelist. Whitelist management is restricted to SUPER_ADMIN / SUPER_USER; the device lookup and
 * unbind are also open to AREA_MANAGER and DIVISIONAL_MANAGER, limited to users in their own area
 * ({@link GeoScopeService#assertUserAccessible}).
 */
@Service
public class DeviceBindingAdminService {

    private static final int MAX_REMARKS_LENGTH = 500;
    private static final int MAX_PAGE_SIZE = 100;

    private final DeviceBindingService deviceBindingService;
    private final DeviceWhitelistService deviceWhitelistService;
    private final UserRepository userRepository;
    private final UserService userService;
    private final GeoScopeService geoScopeService;

    public DeviceBindingAdminService(DeviceBindingService deviceBindingService,
                                     DeviceWhitelistService deviceWhitelistService,
                                     UserRepository userRepository, UserService userService,
                                     GeoScopeService geoScopeService) {
        this.deviceBindingService = deviceBindingService;
        this.deviceWhitelistService = deviceWhitelistService;
        this.userRepository = userRepository;
        this.userService = userService;
        this.geoScopeService = geoScopeService;
    }

    /**
     * Releases the user's device (deactivating their device_details rows), audits it, and revokes
     * the user's active sessions so the old device stops syncing.
     *
     * @param userId  the user whose mapping is removed
     * @param remarks optional reason, truncated to 500 characters
     * @return the device id that was released
     * @throws ForbiddenException    if the caller is not a device manager
     * @throws DataNotFoundException if the user has no active device
     */
    public String unbind(Long userId, String remarks) {
        UserContextDTO caller = UserContextHolder.getUserDto();
        assertDeviceManager(caller);
        if (Objects.isNull(userId)) {
            throw new DataNotFoundException(2003);
        }
        // Area / divisional managers may only release devices of users in their own area.
        geoScopeService.assertUserAccessible(userId);
        String previousDeviceId = deviceBindingService.unbind(userId, caller.getUsername(), truncate(remarks));
        // Best effort, after the unbind has committed. deleteUserTokenByUserName logs and swallows failures.
        User user = userRepository.findById(userId).orElse(null);
        if (Objects.nonNull(user)) {
            userService.deleteUserTokenByUserName(user.getUsername(), userId);
        }
        return previousDeviceId;
    }

    /**
     * Returns the device the user is currently registered on.
     *
     * @throws ForbiddenException    if the caller is not a device manager
     * @throws DataNotFoundException if the user is unknown or has no active device
     */
    public UserDeviceDetailsDTO getDeviceDetails(Long userId) {
        assertDeviceManager(UserContextHolder.getUserDto());
        if (Objects.isNull(userId)) {
            throw new DataNotFoundException(2003);
        }
        // Area / divisional managers may only read devices of users in their own area.
        geoScopeService.assertUserAccessible(userId);
        return deviceBindingService.getActiveDevice(userId);
    }

    /**
     * Adds a device to the whitelist.
     *
     * @throws ForbiddenException    if the caller is not SUPER_ADMIN / SUPER_USER
     * @throws BadRequestException   if the device id is not valid
     * @throws DataConflictException if the device is already whitelisted
     */
    public DeviceWhitelist addWhitelistedDevice(DeviceWhitelistRequestDTO request) {
        UserContextDTO caller = UserContextHolder.getUserDto();
        assertAdministrator(caller);
        if (Objects.isNull(request)) {
            throw new BadRequestException(DeviceWhitelistService.INVALID_DEVICE_ID);
        }
        return deviceWhitelistService.add(request.getDeviceId(), request.getDescription(), caller.getUsername());
    }

    /**
     * Lists whitelisted devices, newest first.
     *
     * @param active optional filter on the active flag
     * @param search optional case-insensitive match on device id or description
     */
    public Page<DeviceWhitelist> listWhitelistedDevices(Boolean active, String search, int page, int size) {
        assertAdministrator(UserContextHolder.getUserDto());
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "id"));
        return deviceWhitelistService.list(active, search, pageable);
    }

    /**
     * Enables or disables a whitelisted device.
     *
     * @throws DataNotFoundException if the whitelist entry does not exist
     */
    public DeviceWhitelist setWhitelistedDeviceStatus(Long id, Boolean active) {
        UserContextDTO caller = UserContextHolder.getUserDto();
        assertAdministrator(caller);
        if (Objects.isNull(active)) {
            throw new BadRequestException(DeviceWhitelistService.INVALID_DEVICE_ID);
        }
        return deviceWhitelistService.setActive(id, active, caller.getUsername());
    }

    /**
     * AuthenticationFilter lets mobile roles and several web roles bypass api_role_permission, so the
     * permission row alone cannot restrict this endpoint. Check the role here as well.
     */
    private void assertAdministrator(UserContextDTO caller) {
        boolean allowed = Objects.nonNull(caller) && (Boolean.TRUE.equals(caller.getIsSuperUser())
                || (Objects.nonNull(caller.getRoles()) && caller.getRoles().stream().map(RoleDTO::getName)
                .anyMatch(name -> Constants.ROLE_SUPER_ADMIN.equalsIgnoreCase(name)
                        || Constants.ROLE_SUPER_USER.equalsIgnoreCase(name))));
        if (!allowed) {
            throw new ForbiddenException(20001);
        }
    }

    /**
     * Device lookup and unbind are open to the administrators plus area and divisional managers.
     * Whitelist management stays with {@link #assertAdministrator}.
     */
    private void assertDeviceManager(UserContextDTO caller) {
        boolean allowed = Objects.nonNull(caller) && (Boolean.TRUE.equals(caller.getIsSuperUser())
                || (Objects.nonNull(caller.getRoles()) && caller.getRoles().stream().map(RoleDTO::getName)
                .anyMatch(name -> Constants.ROLE_SUPER_ADMIN.equalsIgnoreCase(name)
                        || Constants.ROLE_SUPER_USER.equalsIgnoreCase(name)
                        || Constants.ROLE_AREA_MANAGER.equalsIgnoreCase(name)
                        || Constants.ROLE_DIVISIONAL_MANAGER.equalsIgnoreCase(name))));
        if (!allowed) {
            throw new ForbiddenException(20001);
        }
    }

    private String truncate(String remarks) {
        if (Objects.isNull(remarks) || remarks.length() <= MAX_REMARKS_LENGTH) {
            return remarks;
        }
        return remarks.substring(0, MAX_REMARKS_LENGTH);
    }
}
