package com.mdtlabs.coreplatform.userservice.controller;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Date;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.userservice.model.SupportDataRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.SupportTicketDTO;
import com.mdtlabs.coreplatform.userservice.service.SupportRequestService;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CommonRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResponseListDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserOrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.BranchDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserBranchDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserChiefdomDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDistrictDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ProgramOrganizerUserSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaKormiLinkStatusDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaKormiUserSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserFhirSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserSuperAdminDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserVillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.VillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.userservice.message.SuccessCode;
import com.mdtlabs.coreplatform.userservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.userservice.model.UserBranchUpdateRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UserChiefdomUpdateRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.DistrictDTO;
import com.mdtlabs.coreplatform.userservice.model.UpazilaDTO;
import com.mdtlabs.coreplatform.userservice.model.UserDistrictUpdateRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.BranchUsersReportRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncFreezeOutcome;
import com.mdtlabs.coreplatform.userservice.model.ResyncFreezeRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncListRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncRequestDetailsDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UserRoleSummaryDTO;
import com.mdtlabs.coreplatform.userservice.service.DeviceBindingAdminService;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DeviceWhitelistRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceWhitelist;
import org.springframework.data.domain.Page;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDeviceDetailsDTO;
import com.mdtlabs.coreplatform.userservice.service.UserService;
import com.mdtlabs.coreplatform.userservice.util.GeoEnrichmentUtil;

/**
 * <p>
 * User Controller class that defines various REST API endpoints for managing users,
 * including updating, retrieving, creating, and deleting using user service.
 * </p>
 *
 * @author JeyahariniTA created on Feb 14, 2023
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    private final DeviceBindingAdminService deviceBindingAdminService;

    private final GeoEnrichmentUtil geoEnrichmentUtil;

    private final SupportRequestService supportRequestService;

    /** Lenient reader for the multipart {@code request} part: unknown fields (e.g. userId) are ignored. */
    private final ObjectMapper supportRequestObjectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private ModelMapper modelMapper = new ModelMapper();

    public UserController(UserService userService, DeviceBindingAdminService deviceBindingAdminService,
                          GeoEnrichmentUtil geoEnrichmentUtil, SupportRequestService supportRequestService) {
        this.userService = userService;
        this.deviceBindingAdminService = deviceBindingAdminService;
        this.geoEnrichmentUtil = geoEnrichmentUtil;
        this.supportRequestService = supportRequestService;
    }

    private static void validateUserId(Long userId) {
        if (userId == null) {
            throw new BadRequestException(2019);
        }
    }

    /**
     * <p>
     * Fetches the user profile based on the user context.
     * This method retrieves the user profile from the UserContextHolder and uses the userService to fetch the user profile.
     * If the user profile is not found, it returns a response indicating that the user was not found.
     * </p>
     *
     * @return A SuccessResponsesResponse containing the UserResponseDTO of the fetched user profile and the HTTP status.
     */
    @PostMapping("/profile")
    public SuccessResponse<UserResponseDTO> getUserProfileById() {
        UserResponseDTO userDto = null;
        if (null != UserContextHolder.getUserDto()) {
            userDto = userService.getUserProfile();
            return new SuccessResponse<>(SuccessCode.GET_USER, userDto, HttpStatus.OK);
        }
        return new SuccessResponse<>(SuccessCode.USER_NOT_FOUND, userDto, HttpStatus.OK);
    }

    /**
     * <p>
     * Creates a new user.
     * This method takes a UserDTO as a parameter, creates the user using the userService, and returns a success response.
     * If the user creation fails, it returns a response indicating that the user was not saved.
     * </p>
     *
     * @param requestUserDto The UserDTO containing the details of the user to be created.
     * @return A SuccessResponse containing the created UserDTO and the HTTP status.
     */
    @PostMapping("/create")
    public SuccessResponse<UserDTO> createUser(@RequestBody UserDTO requestUserDto) {
        User addUser = userService.createUser(modelMapper.map(requestUserDto, User.class), true);
        if (null != addUser) {
            UserDTO userDto = modelMapper.map(addUser, UserDTO.class);
            return new SuccessResponse<>(SuccessCode.USER_SAVE, userDto, HttpStatus.CREATED);
        }
        return new SuccessResponse<>(SuccessCode.USER_NOT_SAVED, requestUserDto, HttpStatus.BAD_REQUEST);
    }

    /**
     * <p>
     * This method is used to handle a forgot password validation request .
     * </p>
     *
     * @param username {@link String} The username of the user who need to reset their password is given
     * @param appType  {@link String} The appType parameter is a path variable that is used to specify the
     *                 type of application for which the email template is being requested is given
     * @return {@link SuccessResponse<String>} Returns a message indicating that the password has been validated.
     */
    @PostMapping(value = "/forgot-password/{username}/{appType}", produces = "application/json")
    public SuccessResponse<String> forgotPasswordValidation(
            @PathVariable(FieldConstants.USERNAME) String username, @PathVariable(Constants.APP_TYPE) String appType,
            @RequestHeader(Constants.HEADER_CLIENT) String client) {
        Boolean response = userService.forgetPassword(username, appType, null, client);
        return Boolean.TRUE.equals(response)
                ? new SuccessResponse<>((Constants.CLIENT_SPICE_MOBILE.equals(appType) ?
                SuccessCode.SEND_SMS
                : SuccessCode.SEND_EMAIL_USING_SMTP), response, HttpStatus.OK)
                : new SuccessResponse<>(SuccessCode.PASSWORD_UPDATED, response, HttpStatus.OK);
    }

    /**
     * <p>
     * Verifies a JWT token.
     * This method takes a JWT token as a parameter, verifies the token using the userService, and returns a success response.
     * </p>
     *
     * @param token The JWT token to be verified.
     * @return A SuccessResponse containing a Map of String and Object indicating the verification result and the HTTP status.
     */
    @PostMapping("/verify-token/{token}")
    public SuccessResponse<Map<String, Object>> verifyJwtToken(@PathVariable(Constants.TOKEN) String token) {
        userService.verifyJwtToken(token);
        return new SuccessResponse<>(SuccessCode.VERIFY_TOKEN, HttpStatus.OK);
    }

    /**
     * <p>
     * Updates the password for a user.
     * This method takes a token and a Map of user information as parameters, uses the userService to update the user's password, and returns a success response.
     * </p>
     *
     * @param token    The token associated with the user.
     * @param userInfo A Map containing the user's information.
     * @return A SuccessResponse containing a Boolean value indicating the success of the password update operation and the HTTP status.
     */
    @PostMapping("/update-password/{token}")
    public SuccessResponse<Boolean> setUserPassword(@PathVariable(Constants.TOKEN) String token,
                                                    @RequestBody Map<String, String> userInfo) {
        return new SuccessResponse<>(SuccessCode.PASSWORD_UPDATED,
                userService.updatePassword(token, userInfo), HttpStatus.OK);
    }


    /**
     * <p>
     * Fetches a user by their ID.
     * This method takes a user ID as a parameter, uses the userService to fetch the user details, and returns a success response.
     * </p>
     *
     * @param userId                  The ID of the user to be fetched.
     * @param includeShasthyaShebikas Whether to populate Shasthya Shebikas for SK users
     *                                (defaults to true; admin-service's SK validation passes false).
     * @return A SuccessResponse containing the UserResponseDTO of the fetched user and the HTTP status.
     */
    @PostMapping("/details/{id}")
    public SuccessResponse<UserResponseDTO> getUserById(@PathVariable(Constants.ID) Long userId,
            @RequestParam(value = "includeShasthyaShebikas", required = false, defaultValue = "true")
            boolean includeShasthyaShebikas) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.getUserDetails(userId, includeShasthyaShebikas),
                HttpStatus.OK);
    }

    /**
     * <p>
     * Validates a user.
     * This method takes a SearchRequestDTO as a parameter, validates the user using the userService, and returns a success response.
     * </p>
     *
     * @param requestDto The SearchRequestDTO containing the details of the user to be validated.
     * @return A SuccessResponse containing the UserResponseDTO of the validated user and the HTTP status.
     */
    @PostMapping("/validate-user")
    public SuccessResponse<UserResponseDTO> validateUser(@RequestBody SearchRequestDTO requestDto) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.validateUser(requestDto), HttpStatus.OK);
    }

    /**
     * Searches for users by their tenants.
     * This method takes a SearchRequestDTO as a parameter, uses the userService to fetch the users by their tenants, and returns a success response.
     * If no users are found, it returns a response with null total count.
     *
     * @param requestDTO The SearchRequestDTO containing the details of the tenants to be searched.
     * @return A SuccessResponse containing a list of UserResponseDTO of the fetched users, the total count of users, and the HTTP status.
     */
    @PostMapping("/admin-users")
    public SuccessResponse<UserResponseDTO> searchUser(@RequestBody SearchRequestDTO requestDTO) {
        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(requestDTO);
        if (Objects.isNull(response.getTotalCount()) || 0L == response.getTotalCount()) {
            return new SuccessResponse<>(SuccessCode.GET_USERS, response.getData(), null, HttpStatus.OK);
        }
        return new SuccessResponse<>(SuccessCode.GET_USERS, response.getData(), response.getTotalCount(), HttpStatus.OK);
    }

    /**
     * <p>
     * Fetches all mobile users.
     * This method uses the userService to fetch all mobile users and returns a success response.
     * </p>
     *
     * @return A SuccessResponse containing a list of UserResponseDTO of the fetched mobile users, the total count of users, and the HTTP status.
     */
    @PostMapping("/mobile-users")
    public SuccessResponse<UserResponseDTO> getAllMobileUsers() {
        List<UserResponseDTO> users = userService.getAllMobileUsers();
        return new SuccessResponse<>(SuccessCode.GET_ALL_MOBILE_USERS, users,
                Long.valueOf(users.size()),
                HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to get the users by an tenants ids.
     * </p>
     *
     * @param request {@link SearchRequestDTO} The request contains necessary information
     *                   to activate the list of districts is given
     * @return {@link List<UserResponseDTO>} Return the list users details
     */
    @PostMapping("/get-by-tenants")
    public List<UserResponseDTO> getUserByTenants(@RequestBody SearchRequestDTO request) {
         return userService.getAllUsersByTenantId(request);
    }

    /**
     * <p>
     * Fetches all super-admin users.
     * This method takes a SearchRequestDTO as a parameter, uses the userService to fetch all super-admin users, and returns a success response.
     * </p>
     *
     * @param searchRequest The SearchRequestDTO containing the search parameters.
     * @return A SuccessResponse containing a list of UserSuperAdminDto of the fetched super-admin users, the total count of users, and the HTTP status.
     */
    @PostMapping("/super-admin/list")
    public SuccessResponse<UserSuperAdminDto> getSuperAdminUsers(@RequestBody SearchRequestDTO searchRequest) {
        ResponseListDTO<UserSuperAdminDto> response = userService.getSuperAdminUsers(searchRequest);
        return new SuccessResponse<>(SuccessCode.GET_SUPER_ADMIN_USER, response.getData(), response.getTotalCount(), HttpStatus.OK);
    }

    /**
     * <p>
     * Removes super-admin role for the provided user.
     * This method takes a user ID as a parameter, uses the userService to remove the super-admin role from the user, and returns a success response.
     * </p>
     *
     * @param id The ID of the user from whom the super-admin role is to be removed.
     * @return A SuccessResponse containing a success message and the HTTP status.
     */
    @PutMapping("/super-admin/remove/{id}")
    public SuccessResponse<String> removeSuperAdminRoleForUser(@PathVariable("id") long id) {
        userService.removeSuperAdmin(id);
        return new SuccessResponse<>(SuccessCode.REMOVE_SUPER_ADMIN_USER, HttpStatus.OK);
    }

    /**
     * <p>
     * Updates super admin user details.
     * This method takes a UserSuperAdminDto as a parameter, uses the userService to update the super admin user details, and returns a success response.
     * </p>
     *
     * @param userSuperAdminDto The UserSuperAdminDto containing the details of the super admin user to be updated.
     * @return A SuccessResponse containing a success message and the HTTP status.
     */
    @PostMapping("/super-admin/update")
    public SuccessResponse<String> updateSuperAdminUser(@RequestBody UserSuperAdminDto userSuperAdminDto) {
        userService.updateSuperAdmin(userSuperAdminDto);
        return new SuccessResponse<>(SuccessCode.UPDATE_SUPER_ADMIN_USER, HttpStatus.OK);

    }

    /**
     * <p>
     * Updates a user's profile.
     * This method takes a UserRequestDTO as a parameter, uses the userService to update the user's profile, and returns a success response.
     * </p>
     *
     * @param userRequestDTO The UserRequestDTO containing the details of the user to be updated.
     * @return A SuccessResponse containing a success message and the HTTP status.
     */
    @PostMapping("/update")
    public SuccessResponse<String> userProfileUpdate(@RequestBody UserRequestDTO userRequestDTO) {
        userService.userProfileUpdate(userRequestDTO);
        return new SuccessResponse<>(SuccessCode.USER_UPDATE, HttpStatus.OK);

    }

    /**
     * <p>
     * Unlocks a blocked user.
     * This method takes a SearchRequestDTO as a parameter, uses the userService to unlock the user, and returns a success response.
     * </p>
     *
     * @param requestDto The SearchRequestDTO containing the user Id to be unlocked.
     * @return A SuccessResponse containing a success message and the HTTP status.
     */
    @PostMapping("/unlock")
    public SuccessResponse<String> unlockUser(@RequestBody SearchRequestDTO requestDto) {
        userService.unlockUser(requestDto);
        return new SuccessResponse<>(SuccessCode.USER_UNLOCK, HttpStatus.OK);
    }

    /**
     * <p>
     * Returns the device a user is currently registered on: name, model, type and device id (UHIS-3229).
     * Restricted to SUPER_ADMIN, SUPER_USER, AREA_MANAGER and DIVISIONAL_MANAGER.
     * </p>
     *
     * @param userId The id of the user.
     * @return A SuccessResponse containing the device details; 404 when the user has no active device.
     */
    @GetMapping("/device-mapping/{userId}")
    public SuccessResponse<UserDeviceDetailsDTO> getUserDeviceDetails(@PathVariable("userId") Long userId) {
        return new SuccessResponse<>(SuccessCode.DEVICE_DETAILS_FETCHED,
                deviceBindingAdminService.getDeviceDetails(userId), HttpStatus.OK);
    }

    /**
     * <p>
     * Releases a user's device binding so the user can log in from a new device (UHIS-3229).
     * Restricted to SUPER_ADMIN, SUPER_USER, AREA_MANAGER and DIVISIONAL_MANAGER. The unbind is audited and the user's sessions are revoked.
     * </p>
     *
     * @param userId  The id of the user whose device mapping is removed.
     * @param remarks Optional reason for the unbind.
     * @return A SuccessResponse containing a success message and the HTTP status.
     */
    @DeleteMapping("/device-mapping/{userId}")
    public SuccessResponse<String> unbindDevice(@PathVariable("userId") Long userId,
                                                @RequestParam(value = "remarks", required = false) String remarks) {
        deviceBindingAdminService.unbind(userId, remarks);
        return new SuccessResponse<>(SuccessCode.DEVICE_UNBOUND, HttpStatus.OK);
    }

    /**
     * <p>
     * Adds a device to the whitelist; whitelisted devices can be used by any user without being bound.
     * Restricted to SUPER_ADMIN / SUPER_USER (UHIS-3229).
     * </p>
     *
     * @param request The device id and optional description.
     * @return A SuccessResponse containing the created whitelist entry.
     */
    @PostMapping("/device-whitelist")
    public SuccessResponse<DeviceWhitelist> addWhitelistedDevice(@RequestBody DeviceWhitelistRequestDTO request) {
        return new SuccessResponse<>(SuccessCode.DEVICE_WHITELIST_ADDED,
                deviceBindingAdminService.addWhitelistedDevice(request), HttpStatus.CREATED);
    }

    /**
     * <p>
     * Lists whitelisted devices, newest first. Restricted to SUPER_ADMIN / SUPER_USER (UHIS-3229).
     * </p>
     *
     * @param active Optional filter on the active flag.
     * @param search Optional match on device id or description.
     * @param page   Zero-based page number.
     * @param size   Page size, capped at 100.
     * @return A SuccessResponse containing the page of entries and the total count.
     */
    @GetMapping("/device-whitelist")
    public SuccessResponse<DeviceWhitelist> listWhitelistedDevices(
            @RequestParam(value = "active", required = false) Boolean active,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        Page<DeviceWhitelist> entries = deviceBindingAdminService.listWhitelistedDevices(active, search, page, size);
        return new SuccessResponse<>(SuccessCode.DEVICE_WHITELIST_LIST, entries.getContent(),
                entries.getTotalElements(), HttpStatus.OK);
    }

    /**
     * <p>
     * Enables or disables a whitelisted device. Restricted to SUPER_ADMIN / SUPER_USER (UHIS-3229).
     * </p>
     *
     * @param id      The whitelist entry id.
     * @param request Body with the new {@code active} flag.
     * @return A SuccessResponse containing the updated entry.
     */
    @PutMapping("/device-whitelist/{id}")
    public SuccessResponse<DeviceWhitelist> updateWhitelistedDeviceStatus(@PathVariable("id") Long id,
                                                                          @RequestBody DeviceWhitelistRequestDTO request) {
        return new SuccessResponse<>(SuccessCode.DEVICE_WHITELIST_UPDATED,
                deviceBindingAdminService.setWhitelistedDeviceStatus(id, request.getActive()), HttpStatus.OK);
    }

    /**
     * <p>
     * Creates super admin users.
     * This method takes a list of UserRequestDTO as a parameter, uses the userService to create super admin users, and returns a success response.
     * </p>
     *
     * @param usersList The list of UserRequestDTO containing the details of the super admin users to be created.
     * @return A SuccessResponse containing a success message and the HTTP status.
     */
    @PostMapping("/super-admin/create")
    public SuccessResponse<String> createSuperAdminUser(@RequestBody List<UserRequestDTO> usersList) {
        userService.createSuperAdmin(usersList);
        return new SuccessResponse<>(SuccessCode.CREATE_SUPER_ADMIN_USER, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Resets a user's password using a reset password link.
     * This method takes a token and a Map of user information as parameters, uses the userService to reset the user's password, and returns a success response.
     * </p>
     *
     * @param token    The token associated with the user.
     * @param userInfo A Map containing the user's information including the new password.
     * @return A SuccessResponse containing a Map of String and Boolean indicating the status of the password reset operation and the HTTP status.
     */
    @PostMapping("/reset-password/{token}")
    public SuccessResponse<Map<String, Boolean>> resetUserPassword(@PathVariable(Constants.TOKEN) String token,
                                                                   @RequestBody Map<String, String> userInfo) {
        return new SuccessResponse<>(SuccessCode.SET_PASSWORD,
                userService.resetUserPassword(token, userInfo), HttpStatus.OK);
    }

    /**
     * <p>
     * Changes a user's password.
     * This method takes a SearchRequestDTO as a parameter, which includes the user's ID, old password, and new password.
     * It uses the userService to change the user's password and returns a success response.
     * </p>
     *
     * @param requestDTO The SearchRequestDTO containing the user's ID, old password, and new password.
     * @return A SuccessResponse containing a Boolean value indicating the success of the password change operation and the HTTP status.
     */
    @PostMapping("/change-password")
    public SuccessResponse<Boolean> changePassword(@RequestBody SearchRequestDTO requestDTO) {
        userService.changeOldToNewPassword(requestDTO);
        return new SuccessResponse<>(SuccessCode.CHANGE_SITE_USER_PASSWORD, HttpStatus.OK);
    }

    /**
     * <p>
     * Changes another user's password.
     * This method takes a SearchRequestDTO as a parameter, which includes the user's ID and new password.
     * It uses the userService to change the user's password and returns a success response.
     * </p>
     *
     * @param requestDTO The SearchRequestDTO containing the user's ID and new password.
     * @return A SuccessResponse containing a Boolean value indicating the success of the password change operation and the HTTP status.
     */
    @PostMapping("/change-user-password")
    public SuccessResponse<Boolean> changeSiteUserPassword(@RequestBody SearchRequestDTO requestDTO) {
        userService.changeSiteUserPassword(requestDTO);
        return new SuccessResponse<>(SuccessCode.CHANGE_SITE_USER_PASSWORD, HttpStatus.OK);
    }

    /**
     * <p>
     * Fetches the roles metadata.
     * This method takes a SearchRequestDTO as a parameter, uses the userService to fetch the roles metadata, and returns a success response.
     * </p>
     *
     * @param request The SearchRequestDTO containing the request details.
     * @return A SuccessResponse containing a Map of String and List of RoleResponseDTO indicating the roles metadata and the HTTP status.
     */
    @PostMapping("/roles-list")
    public SuccessResponse<Map<String, List<RoleResponseDTO>>> getRolesMeta(@RequestBody SearchRequestDTO request) {
        Map<String, List<RoleResponseDTO>> roles = userService.getRoleGroupes(request);
        return new SuccessResponse<>(SuccessCode.GET_ROLE_GROUP, roles, HttpStatus.OK);
    }


    /**
     * <p>
     * Fetches a user's villages and enriches district/chiefdom summaries on the response.
     * The User entity has no {@code @ManyToMany} to chiefdom/district (those live in
     * {@code user_chiefdom} / {@code user_district}), so ModelMapper leaves those fields null.
     * {@link GeoEnrichmentUtil} fills them from explicit assignments (and village/branch
     * fallbacks when present) for downstream consumers such as spice-service static-data
     * chiefdom-scoped fallback for HE-style users.
     * </p>
     *
     * @param userId The ID of the user whose villages are to be fetched.
     * @return A ResponseEntity containing the enriched UserResponseDTO and the HTTP status.
     */
    @PostMapping("/user-villages/{userId}")
    public ResponseEntity<UserResponseDTO> getUserVillages(@PathVariable("userId") Long userId) {
        UserResponseDTO userResponseDTO = userService.getUserResponseById(userId);
        geoEnrichmentUtil.enrichFromVillages(userResponseDTO);
        geoEnrichmentUtil.enrichFromUserAssignments(List.of(userResponseDTO));
        return new ResponseEntity<>(userResponseDTO, HttpStatus.OK);
    }

    /**
     * <p>
     * Returns just the ids of the villages assigned to a user. Used by fhir-mapper's PO/FO dashboard
     * count APIs to resolve a practitioner's team scope without pulling the full enriched user. The ids
     * are the same distinct, non-null {@code villages} ids that {@link #getUserVillages} returns, which
     * is what spice-service's static-data sync uses to scope a PO/FO's team.
     * </p>
     *
     * @param userId The internal user id whose village ids are to be fetched.
     * @return The distinct village ids assigned to the user; empty when none are assigned.
     */
    @PostMapping("/village-ids/{userId}")
    public ResponseEntity<List<Long>> getUserVillageIds(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(userService.getUserVillageIds(userId));
    }

    /**
     * Resolves active users by FHIR Practitioner id (assessment-history service provider enrichment).
     *
     * @param fhirIds practitioner FHIR ids
     * @return user name and role summaries, empty when no matches
     */
    @PostMapping("/by-fhir-ids")
    public ResponseEntity<List<UserFhirSummaryDTO>> getUsersByFhirIds(@RequestBody List<String> fhirIds) {
        return ResponseEntity.ok(userService.getUsersByFhirIds(fhirIds));
    }

    /**
     * Resolves active, non-deleted users for a batch of user ids in a single call.
     * <p>
     * Used by downstream services (e.g. follow-up/call-register enrichment during offline sync) to avoid issuing
     * one {@code /user/{id}} request per user. Returns an empty list when the input is null or empty.
     * </p>
     *
     * @param ids the user ids to resolve
     * @return list of {@link UserResponseDTO} for the matching users, empty when none match
     */
    @PostMapping("/by-ids")
    public ResponseEntity<List<UserResponseDTO>> getUsersByIds(@RequestBody List<Long> ids) {
        if (Objects.isNull(ids) || ids.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(userService.getUserResponsesByIds(ids));
    }

    @PostMapping("/shasthya-kormi-by-village-ids")
    public ResponseEntity<List<ShasthyaKormiUserSummaryDTO>> getShasthyaKormiUsersByVillageIds(
            @RequestBody List<Long> villageIds) {
        Long excludeUserId = UserContextHolder.getUserDto() != null ? UserContextHolder.getUserDto().getId() : null;
        List<User> users = userService.getShasthyaKormiUsersByVillageIds(villageIds, excludeUserId);
        return ResponseEntity.ok(mapUsersToVillageSummaries(users, ShasthyaKormiUserSummaryDTO.class));
    }

    /**
     * Lists active Program Organizer (PO) users assigned to any of the given unions (villages).
     * Used by the SK creation/edit form to populate the "Program Organizer" dropdown, filtered
     * to POs eligible for the SK's selected union(s).
     *
     * Each PO is returned as id and name only (see {@link ProgramOrganizerUserSummaryDTO}).
     *
     * @param villageIds Union (village) IDs selected for the SK.
     * @return Matching PO user summaries; empty list when no villageIds or no matches.
     */
    @PostMapping("/program-organizers-by-village-ids")
    public ResponseEntity<List<ProgramOrganizerUserSummaryDTO>> getProgramOrganizersByVillageIds(
            @RequestBody List<Long> villageIds) {
        List<User> users = userService.getProgramOrganizersByVillageIds(villageIds);
        if (Objects.isNull(users) || users.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(users.stream()
                .map(user -> modelMapper.map(user, ProgramOrganizerUserSummaryDTO.class))
                .toList());
    }

    /**
     * <p>
     * Lists every active Shasthya Kormi in the given unions, linked and unlinked alike, each with
     * its current linking status. Populates the Shasthya Kormi picker on the Program Organizer
     * form.
     * </p>
     *
     * <p>
     * Returning the whole list with status, rather than only the unlinked ones, is what makes edit
     * mode work: a PO's own SKs come back as linked with {@code linkedPoId} equal to the PO being
     * edited, so the client keeps them selectable instead of having them vanish from their own
     * form.
     * </p>
     *
     * @param villageIds Union (village) IDs selected in the PO form.
     * @return The candidates with their linking status; empty list when no villageIds or no matches.
     */
    @PostMapping("/shasthya-kormi/link-status")
    public ResponseEntity<List<ShasthyaKormiLinkStatusDTO>> getShasthyaKormiLinkStatus(
            @RequestBody List<Long> villageIds) {
        return ResponseEntity.ok(userService.getShasthyaKormiLinkStatus(villageIds));
    }

    private <T> List<T> mapUsersToVillageSummaries(List<User> users, Class<T> summaryType) {
        if (Objects.isNull(users) || users.isEmpty()) {
            return List.of();
        }
        return users.stream().map(user -> mapUserToVillageSummary(user, summaryType)).toList();
    }

    private <T> T mapUserToVillageSummary(User user, Class<T> summaryType) {
        T summary = modelMapper.map(user, summaryType);
        List<VillageDTO> villages = mapUserVillages(user);
        if (summary instanceof ShasthyaKormiUserSummaryDTO shasthyaKormiSummary) {
            shasthyaKormiSummary.setVillages(villages);
        }
        return summary;
    }

    private List<VillageDTO> mapUserVillages(User user) {
        if (user.getVillages() != null && !user.getVillages().isEmpty()) {
            return modelMapper.map(user.getVillages(), new TypeToken<List<VillageDTO>>() {
            }.getType());
        }
        return List.of();
    }

    /**
     * Sets branches for a user (Phase 3: Branch/AM/DM). Replaces existing assignments.
     *
     * @param request userId and list of branchIds.
     * @return Success response.
     */
    @PostMapping("/update-branches")
    public SuccessResponse<Boolean> updateBranches(@RequestBody UserBranchUpdateRequestDTO request) {
        validateUserId(request.getUserId());
        userService.setBranchesForUser(request.getUserId(), request.getBranchIds());
        return new SuccessResponse<>(SuccessCode.USER_BRANCHES_UPDATED, HttpStatus.OK);
    }

    /**
     * Gets branches assigned to a user.
     *
     * @param userId The user ID.
     * @return List of UserBranchDTO.
     */
    @GetMapping("/{userId}/branches")
    public SuccessResponse<List<UserBranchDTO>> getUserBranches(@PathVariable("userId") Long userId) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.getBranchesByUserId(userId), HttpStatus.OK);
    }

    /**
     * Gets branches assigned to multiple users.
     *
     * @param request SearchRequestDTO containing userIds.
     * @return Map of userId to list of UserBranchDTO.
     */
    @PostMapping("/branches")
    public SuccessResponse<Map<Long, List<UserBranchDTO>>> getUserBranchesByUserIds(
            @Valid @RequestBody SearchRequestDTO request) {
        if (request == null || request.getUserIds() == null) {
            throw new BadRequestException(2019);
        }
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.getBranchesByUserIds(request.getUserIds()),
                HttpStatus.OK);
    }

    /**
     * Sets districts for a user (Phase 3: DM). Replaces existing assignments.
     *
     * @param request userId and list of districtIds.
     * @return Success response.
     */
    @PostMapping("/update-districts")
    public SuccessResponse<Boolean> updateDistricts(@RequestBody UserDistrictUpdateRequestDTO request) {
        validateUserId(request.getUserId());
        userService.setDistrictsForUser(request.getUserId(), request.getDistrictIds());
        return new SuccessResponse<>(SuccessCode.USER_DISTRICTS_UPDATED, HttpStatus.OK);
    }

    /**
     * Gets districts assigned to a user (design: GET /user/{userId}/districts).
     *
     * @param userId The user ID.
     * @return List of UserDistrictDTO.
     */
    @GetMapping("/{userId}/districts")
    public SuccessResponse<List<UserDistrictDTO>> getUserDistricts(@PathVariable("userId") Long userId) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.getDistrictsByUserId(userId), HttpStatus.OK);
    }

    /**
     * Returns districts for report filters based on the user's role and division(s).
     * Area Manager and Divisional Manager receive only assigned districts; other roles receive all active districts.
     * When division is omitted, returns all districts tagged to the logged-in user (scoped roles) or all active
     * districts in the user's country (other roles).
     *
     * @param divisionIds Division filter(s); optional (repeat {@code divisionId} for multiple).
     * @return List of DistrictDTO.
     */
    @GetMapping("/tagged-districts")
    public SuccessResponse<List<DistrictDTO>> getReportDistricts(
            @RequestParam(value = "divisionId", required = false) List<Long> divisionIds) {
        return new SuccessResponse<>(SuccessCode.GET_USER,
                userService.getReportDistrictsForUser(divisionIds), HttpStatus.OK);
    }

    /**
     * Returns upazilas (chiefdoms) for report filters based on the user's role and district(s).
     * Area Manager receives only assigned upazilas; Divisional Manager receives all active upazilas in assigned district(s);
     * other roles receive all active upazilas in the district(s).
     *
     * @param districtIds District filter(s) (required; repeat {@code districtId} for multiple).
     * @return List of UpazilaDTO.
     */
    @GetMapping("/tagged-chiefdoms")
    public SuccessResponse<List<UpazilaDTO>> getReportUpazilas(
            @RequestParam("districtId") List<Long> districtIds) {
        if (districtIds == null || districtIds.stream().filter(Objects::nonNull).findAny().isEmpty()) {
            throw new BadRequestException(2019);
        }
        return new SuccessResponse<>(SuccessCode.GET_USER,
                userService.getReportUpazilasForUser(districtIds), HttpStatus.OK);
    }

    /**
     * Returns branches for report filters based on the user's role and chiefdom.
     * Area Manager and Divisional Manager receive only assigned branches; other roles receive all active branches in the chiefdom.
     *
     * @param chiefdomId Chiefdom (upazila) filter (required).
     * @return List of BranchDTO.
     */
    @GetMapping("/tagged-branches")
    public SuccessResponse<List<BranchDTO>> getReportBranches(
            @RequestParam("chiefdomId") Long chiefdomId) {
        if (chiefdomId == null) {
            throw new BadRequestException(2019);
        }
        return new SuccessResponse<>(SuccessCode.GET_USER,
                userService.getReportBranchesForUser(chiefdomId), HttpStatus.OK);
    }

    /**
     * Returns users for report filters by branch assignment and role.
     * Only active users with any of the requested roles and assigned to any of the given branches are returned.
     *
     * @param request branchIds and userRoles (e.g. PO, FO, SHASTIYA_KORMI).
     * @return List of UserRoleSummaryDTO (id, name, username, role).
     */
    @PostMapping("/tagged-users")
    public SuccessResponse<UserRoleSummaryDTO> getUsersByBranchesAndRoles(
            @Valid @RequestBody BranchUsersReportRequestDTO request) {
        if (request == null
                || request.getBranchIds() == null || request.getBranchIds().isEmpty()
                || request.getUserRoles() == null || request.getUserRoles().isEmpty()) {
            throw new BadRequestException(2019);
        }
        List<UserRoleSummaryDTO> response = userService.getUsersByBranchesAndRoles(request);
        return new SuccessResponse<>(SuccessCode.GET_USERS, response, (long) response.size(), HttpStatus.OK);
    }

    /**
     * Sets upazilas (chiefdoms) for a user (Phase 3: AM). Replaces existing assignments.
     *
     * @param request userId and list of chiefdomIds.
     * @return Success response.
     */
    @PostMapping("/update-upazilas")
    public SuccessResponse<Boolean> updateUpazilas(@RequestBody UserChiefdomUpdateRequestDTO request) {
        validateUserId(request.getUserId());
        userService.setUpazilasForUser(request.getUserId(), request.getChiefdomIds());
        return new SuccessResponse<>(SuccessCode.USER_UPAZILAS_UPDATED, HttpStatus.OK);
    }

    /**
     * Gets upazilas (chiefdoms) assigned to a user.
     *
     * @param userId The user ID.
     * @return List of UserChiefdomDTO.
     */
    @GetMapping("/{userId}/upazilas")
    public SuccessResponse<List<UserChiefdomDTO>> getUserUpazilas(@PathVariable("userId") Long userId) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.getUpazilasByUserId(userId), HttpStatus.OK);
    }

    /**
     * <p>
     * Validates a user's phone number.
     * This method takes a SearchRequestDTO as a parameter, which includes the user's phone number.
     * It uses the userService to validate the phone number and returns a success response.
     * </p>
     *
     * @param request The SearchRequestDTO containing the user's phone number to be validated.
     * @return A SuccessResponse containing a Boolean value indicating the success of the phone number validation operation and the HTTP status.
     */
    @PostMapping("/validate-phonenumber")
    public SuccessResponse<Boolean> validatePhoneNumberForUser(@RequestBody SearchRequestDTO request) {
        userService.phoneNumberValidation(request);
        return new SuccessResponse<>(SuccessCode.GET_USER, HttpStatus.OK);
    }

    /**
     * <p>
     * Fetches peer supervisors based on tenantId.
     * This method takes a SearchRequestDTO as a parameter, which includes the tenantId.
     * It uses the userService to fetch the peer supervisors and returns a success response.
     * </p>
     *
     * @param request The SearchRequestDTO containing the tenantId to fetch the peer supervisors.
     * @return A SuccessResponse containing a UserResponseDTO of the fetched peer supervisors and the HTTP status.
     */
    @PostMapping("/peer-supervisors")
    public SuccessResponse<UserResponseDTO> getPeerSupervisors(@RequestBody SearchRequestDTO request) {
        return new SuccessResponse<>(SuccessCode.GET_ALL_COMMUNITY_HEALTH_ASSISTANTS, userService.getPeerSupervisor(request),
                HttpStatus.OK);
    }

    /**
     * <p>
     * Fetches peer supervisors based on tenantId.
     * This method takes a SearchRequestDTO as a parameter, which includes the tenantId.
     * It uses the userService to fetch the peer supervisors and returns a ResponseEntity with a list of UserResponseDTO and the HTTP status.
     * </p>
     *
     * @param request The SearchRequestDTO containing the tenantId to fetch the peer supervisors.
     * @return A ResponseEntity containing a list of UserResponseDTO of the fetched peer supervisors and the HTTP status.
     */
    @PostMapping("/tenant-peer-supervisors")
    public ResponseEntity<List<UserResponseDTO>> getPeerSupervisorsByTenant(@RequestBody SearchRequestDTO request) {
        return new ResponseEntity<List<UserResponseDTO>>(userService.getPeerSupervisorByTenants(request), HttpStatus.OK);
    }

    /**
     * <p>
     * Validates peer supervisors based on tenantId.
     * This method takes a SearchRequestDTO as a parameter, which includes the tenantId.
     * It uses the userService to validate the peer supervisors and returns a success response.
     * </p>
     *
     * @param requestDTO The SearchRequestDTO containing the tenantId to validate the peer supervisors.
     * @return A SuccessResponse containing a success message and the HTTP status.
     */
    @PostMapping("/validate-peer-supervisors")
    public ResponseEntity<Boolean> validatePeerSupervisors(@RequestBody SearchRequestDTO requestDTO) {
        userService.validatePeerSupervisors(requestDTO);
        return new ResponseEntity<>(Boolean.TRUE, HttpStatus.OK);
    }

    /**
     * <p>
     * Return false if user exceed the forget passowrd limit.
     * </p>
     *
     * @param username - username of the user.
     * @param appType  - application type.
     * @return User Entity
     * @throws Exception - exception
     */
    @PostMapping(value = "/forgot-password/sms/{username}/{appType}", produces = "application/json")
    public SuccessResponse<String> forgotPasswordSmsValidation(
            @PathVariable(FieldConstants.USERNAME) String username, @PathVariable(Constants.APP_TYPE) String appType) {
        Boolean response = userService.forgetPassword(username, appType, Constants.SMS, null);
        return new SuccessResponse<>(SuccessCode.SEND_SMS, response, HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to activate an user based on the provided request DTO.
     * </p>
     *
     * @param tenantIds {@link List<Long>} The request contains necessary information
     *                   to activate the list of users is given
     * @return {@link ResponseEntity} Returns a success message and status
     * after activating the user for the given ids
     */
    @PostMapping("/update-active-status")
    public ResponseEntity<Boolean> activateDeactivateUser(@RequestBody List<Long> tenantIds,
                                                          @RequestParam(Constants.IS_ACTIVE) boolean isActive) {
        return ResponseEntity.ok().body(userService.activateDeactivateUser(tenantIds, isActive));
    }

    /**
     * <p>
     * This method is used to activate an user based on the provided request DTO.
     * </p>
     *
     * @param request {@link SearchRequestDTO} The request contains necessary information
     *                to activate the list of users is given
     * @return {@link ResponseEntity} Returns a success message and status
     * after activating the user for the given ids
     */
    @PostMapping("/activate-user")
    public ResponseEntity<UserResponseDTO> activateAdmin(@RequestBody UserRequestDTO request) {
        return new ResponseEntity<>(userService.activateAdmin(request), HttpStatus.OK);
    }

    /**
     * <p>
     * Redirect to original reset password url from encode short url
     * </p>
     *
     * @param url - Encoded short url
     * @return
     */
    @GetMapping("/reset-password/sms/{url}")
    public ResponseEntity<Void> resetPassword(@PathVariable(Constants.URL) String url) {
        String originalUrl = userService.getPasswordResetUrl(url);
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(originalUrl));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    /**
     * <p>
     * get Peer supervisor linked chw users with village
     * and pagination
     * </p>
     *
     * @param request page details
     * @return list of chw users
     */
    @PostMapping("/peer-supervisor/chw-list")
    List<UserVillageDTO> getPeerSupervisorLinkedUsersWithPagination(@RequestBody SearchRequestDTO request) {
        return userService.getUserVillagesOfPeerSupervisorWithPagination(request);
    }

    /**
     * <p>
     * get Peer supervisor linked with chw users
     * </p>
     *
     * @param userId
     * @return supervisor user
     */
    @PostMapping("/peer-supervisor/{userId}")
    public UserResponseDTO getPeerSupervisorsByUserId(@PathVariable("userId") Long userId) {
        return userService.getPeerSupervisorsByUserId(userId);
    }

    /**
     * <p>
     * This method is used to retrieve a list of locked users with respect
     * to the provided details.
     * </p>
     *
     * @param requestObject {@link SearchRequestDTO} The conditions to get the locked users is given
     * @return {@link SuccessResponse<UserOrganizationDTO>} The list of locked users is retrieved and
     * returned with the status
     */
    @UserTenantValidation
    @PostMapping("/locked-users")
    public SuccessResponse<UserOrganizationDTO> getLockedUsers(@RequestBody SearchRequestDTO requestObject) {
        Map<String, Object> response = userService.getLockedUsers(requestObject);
        List<UserOrganizationDTO> userList = response.containsKey(Constants.DATA)
                ? (List<UserOrganizationDTO>) response.get(Constants.DATA)
                : new ArrayList<>();
        Long totalCount = (response.containsKey(Constants.COUNT) && !Objects.isNull(response.get(Constants.COUNT)))
                ? Long.parseLong(response.get(Constants.COUNT).toString())
                : 0;
        return new SuccessResponse<>(SuccessCode.GET_USERS, userList, totalCount, HttpStatus.OK);
    }

    /**
     * <p>
     * To get users by role.
     * </p>
     *
     * @param roleName
     * @return List of UserDTO entity
     */
    @PostMapping("/get-by-rolename")
    public ResponseEntity<List<UserResponseDTO>> getUserByRoleName(@RequestBody String roleName) {
        List<UserResponseDTO> userDTOS = new ArrayList<>();
        List<User> users = userService.getUserByRoleName(roleName);
        if (!Objects.isNull(users) && !users.isEmpty()) {
            userDTOS = modelMapper.map(users, new TypeToken<List<UserResponseDTO>>() {
            }.getType());
        }
        return ResponseEntity.ok().body(userDTOS);
    }

    /**
     * <p>
     * Update Terms and Condition Value in User Table.
     * </p>
     *
     * @return {@link SuccessResponse} The success message is returned
     */
    @PostMapping("/terms-and-conditions/update")
    public SuccessResponse<UserDTO> updateTermsAndConditionValue() {
        userService.updateUserTermsAndConditionDetailsById();
        return new SuccessResponse<>(SuccessCode.TERMS_AND_CONDITIONS_SAVE, HttpStatus.OK);
    }

    /**
     * <p>
     * Retrieves users by role names and returns only id, name and role.
     * This endpoint relies on gateway-level authentication and authorization.
     * </p>
     *
     * @param requestDTO request containing role names ({@code role_names}).
     * @return a SuccessResponse containing user id, name and role.
     */
    @PostMapping("/user-list-by-role-names")
    public SuccessResponse<UserRoleSummaryDTO> getUserListByRoleNames(@RequestBody CommonRequestDTO requestDTO) {
        List<UserRoleSummaryDTO> response = userService.getUserListByRoleNames(requestDTO);
        return new SuccessResponse<>(SuccessCode.GET_USERS, response, (long) response.size(), HttpStatus.OK);
    }

    /**
     * <p>
     * Update Culture of the User
     * </p>
     *
     * @param requestDto - user to be updated
     * @return a SuccessResponse containing a success code, and the HTTP status.
     */
    @PostMapping("/update-culture")
    public SuccessResponse<String> updateCulture(@RequestBody UserDTO requestDto) {
        userService.updateCulture(requestDto);
        return new SuccessResponse<>(SuccessCode.USER_UPDATE, HttpStatus.OK);
    }
    
    /**
     * Reassign given chw users to given peer supervisor in deactivate module
     * </p>
     *
     * @param requestDTO the request data transfer object containing the role criteria.
     * @return a SuccessResponse
     */
    @PostMapping("/reassign-chw")
    public SuccessResponse<UserResponseDTO> reassignUser(@RequestBody UserRequestDTO requestDTO) {
        userService.reassignUser(requestDTO);
        return new SuccessResponse<>(SuccessCode.USER_REASSIGN, HttpStatus.OK);
    }

    /**
     * <p>
     *     This method used to retrieve chw users based on the peer supervisor.
     * </p>
     *
     * @param requestDTO the request data with the peer supervisor information.
     * @return a SuccessResponse containing the list of chw users.
     */
    @PostMapping("/peer-supervisors/chw-list")
    public SuccessResponse<UserDTO> getChwListByPeerSupervisors(@RequestBody SearchRequestDTO requestDTO) {
        List<UserDTO> userList = userService.getChwsByPeerSupervisors(requestDTO);
        return new SuccessResponse<>(SuccessCode.GET_CHW_USERS, userList, (long) userList.size(), HttpStatus.OK);

    }

    /**
     * <p>
     * Deactivates the health facility user
     * </p>
     *
     * @param searchRequestDTO the request data transfer object containing the request data.
     * @return a SuccessResponse
     */
    @PostMapping("/deactivate-healthfacility-user")
    public SuccessResponse<UserResponseDTO> deactivateHealthFacilityUser(@RequestBody SearchRequestDTO searchRequestDTO) {
        userService.deactivateHealthFacilityUser(searchRequestDTO);
        return new SuccessResponse<>(SuccessCode.USER_REASSIGN, HttpStatus.OK);
    }

    /**
     * <p>
     * Fetch offline sync details of user
     * </p>
     *
     * @param searchRequestDTO the request data transfer object containing the request data.
     * @return a Map<String, Date>
     */
    @PostMapping("/offline-sync-details")
    public Map<String, Date> fetchUserOfflineSyncDetails(@RequestBody SearchRequestDTO searchRequestDTO) {
        return userService.fetchUserOfflineSyncDetails(searchRequestDTO);
    }

    /**
     * Used to send support email.
     * <p>
     * No {@code consumes} on purpose: a client that sends no or a different {@code Content-Type}
     * must keep reaching this handler; only multipart requests go to {@link #uploadSupportData}.
     * </p>
     *
     * @param requestDTO user id, health facility id and summary
     * @return a success response
     */
    @PostMapping("/support")
    SuccessResponse<String> supportUsers(@RequestBody SearchRequestDTO requestDTO) {
        userService.supportUsers(requestDTO);
        return new SuccessResponse<>(SuccessCode.SUPPORT_RESPONSE_MESSAGE, HttpStatus.OK);
    }

    /**
     * <p>
     * Sends a health worker's request to the support team (UHIS-3757), with a copy of their app data
     * when they chose to include it. Stores the file, if any, as uploaded in the support folder of the
     * bucket and records a {@code support_request} row; no
     * email is sent. A retry with the same {@code requestId} returns the first ticket.
     * </p>
     *
     * @param request        JSON {@code { healthFacilityId, summary, requestId }}; read as text so a
     *                       JSON part, a part without a content type or a plain form field all work
     * @param file           the zipped, device-encrypted DB export (max 150 MB); the part is left out when
     *                       the health worker does not include app data
     * @param deviceId       the {@code X-Device-Id} header
     * @param legacyDeviceId the {@code deviceId} header the app sends today, used when
     *                       {@code X-Device-Id} is absent
     * @return 201 with the ticket reference
     */
    @PostMapping(value = "/support", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SuccessResponse<SupportTicketDTO> uploadSupportData(
            @RequestPart("request") String request,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestHeader(value = Constants.HEADER_DEVICE_ID, required = false) String deviceId,
            @RequestHeader(value = Constants.HEADER_DEVICE_ID_LEGACY, required = false) String legacyDeviceId) {
        SupportDataRequestDTO requestDTO;
        try {
            requestDTO = supportRequestObjectMapper.readValue(request, SupportDataRequestDTO.class);
        } catch (JsonProcessingException _) {
            throw new SpiceValidation(SupportRequestService.ERROR_REQUEST_FIELDS);
        }
        String device = Objects.isNull(deviceId) || deviceId.isBlank() ? legacyDeviceId : deviceId;
        SupportTicketDTO ticket = supportRequestService.uploadAppData(requestDTO, file, device);
        return new SuccessResponse<>(SuccessCode.SUPPORT_DATA_UPLOADED, ticket, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Activates the health facility user
     * </p>
     *
     * @param searchRequestDTO the request data transfer object containing the request data.
     * @return A success response of health facility activation is returned
     */
    @PostMapping("/activate-healthfacility-user")
    public SuccessResponse<UserResponseDTO> activateHealthFacilityUser(@RequestBody SearchRequestDTO searchRequestDTO) {
        userService.activateHealthFacilityUser(searchRequestDTO);
        return new SuccessResponse<>(SuccessCode.USER_REASSIGN, HttpStatus.OK);
    }

    /**
     * <p>
     * Makes the given users' devices delete the chosen part of their synced data and download it
     * again on their next login (UHIS-3301). With {@code freeze} the reset is held until released
     * through {@link #updateResyncFreeze} (PUT /user/resync).
     * </p>
     *
     * @param request {@link ResyncRequestDTO} users, scope, and whether to freeze, log out and clear slices
     * @return {@link SuccessResponse} the token minted for each user id
     */
    @PostMapping("/resync")
    public SuccessResponse<Map<Long, String>> requestResync(@RequestBody ResyncRequestDTO request) {
        return new SuccessResponse<>(SuccessCode.RESYNC_REQUESTED, userService.requestResync(request), HttpStatus.OK);
    }

    /**
     * <p>
     * Freezes or releases the given users' active resync request, keeping its token (UHIS-3301).
     * When {@code scope} is given, the request's scope is updated too; otherwise it is kept. A freeze
     * logs the users out; a release logs out only the users who were actually frozen, and leaves
     * everyone else untouched (UHIS-3355).
     * </p>
     *
     * @param request {@link ResyncFreezeRequestDTO} users, the new frozen state, optional scope, and whether to clear slices on release
     * @return {@link SuccessResponse} each user's outcome ({@code FROZEN}, {@code RELEASED} or {@code NOT_FROZEN});
     *         code 27024 when no user was frozen and nothing was changed
     */
    @PutMapping("/resync")
    public SuccessResponse<Map<Long, String>> updateResyncFreeze(@RequestBody ResyncFreezeRequestDTO request) {
        Map<Long, String> outcomes = userService.updateResyncFreeze(request);
        // A release where no target was frozen changed nothing; say so instead of a generic success.
        boolean nothingChanged = Objects.nonNull(outcomes) && !outcomes.isEmpty() && outcomes.values().stream()
                .allMatch(ResyncFreezeOutcome.NOT_FROZEN.name()::equals);
        return new SuccessResponse<>(nothingChanged ? SuccessCode.RESYNC_NOT_FROZEN : SuccessCode.RESYNC_FREEZE_UPDATED,
                outcomes, HttpStatus.OK);
    }

    /**
     * <p>
     * Lists remote resync requests (UHIS-3301), newest first: each user's current request by
     * default, optionally with history, filtered by users and frozen state.
     * </p>
     *
     * @param request {@link ResyncListRequestDTO} filters and paging
     * @return {@link SuccessResponse} the requests and their total count
     */
    @PostMapping("/resync/list")
    public SuccessResponse<ResyncRequestDetailsDTO> getResyncRequests(@RequestBody ResyncListRequestDTO request) {
        ResponseListDTO<ResyncRequestDetailsDTO> response = userService.getResyncRequests(request);
        return new SuccessResponse<>(SuccessCode.RESYNC_REQUESTS_LISTED, response.getData(), response.getTotalCount(),
                HttpStatus.OK);
    }

    /** Gets user details by id.
     * 
     * @param id
     * @return ResponseEntity<UserResponseDTO>
     */
    @PostMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable("id") Long id) {
        return new ResponseEntity<UserResponseDTO>(userService.getUser(id), HttpStatus.OK);
    }
}
