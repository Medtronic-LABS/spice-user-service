package com.mdtlabs.coreplatform.userservice.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.validation.Valid;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.UserProfileDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrUserDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.RoleDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.SiteListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CultureRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PaginateDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserSuperAdminDto;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.spice.UserInfo;
import com.mdtlabs.coreplatform.userservice.AdminApiInterface;
import com.mdtlabs.coreplatform.userservice.CfrApiInterface;
import com.mdtlabs.coreplatform.userservice.SpiceApiInterface;
import com.mdtlabs.coreplatform.userservice.message.SuccessCode;
import com.mdtlabs.coreplatform.userservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.userservice.service.UserService;

/**
 * <p>
 * User Controller used to perform any action in the user module like read and
 * write.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private AdminApiInterface adminApiInterface;
    
    private ModelMapper modelMapper = new ModelMapper();
    
    @Autowired
    private SpiceApiInterface spiceApiInterface;

    @Autowired
    private CfrApiInterface cfrApiInterface;

    @Autowired
    private UserService userService;

    @Value("${app.page-count}")
    private int gridDisplayValue;

    /**
     * <p>
     * This method is used to add user information.
     * </p>
     *
     * @param user - user to be added
     * @return UserDTO - response of adding new user
     */
    @PostMapping
    public SuccessResponse<UserDTO> addUser(@Valid @RequestBody UserDTO requestUserDto) {
        User addUser = userService.addUser(modelMapper.map(requestUserDto, User.class));
        if (null != addUser) {
            UserDTO userDto = modelMapper.map(addUser, UserDTO.class);
            return new SuccessResponse<>(SuccessCode.USER_SAVE, userDto, HttpStatus.OK);
        }
        return new SuccessResponse<>(SuccessCode.USER_NOT_SAVED, requestUserDto, HttpStatus.BAD_REQUEST);
    }

    /**
     * <p>
     * This method is used to get all users information.
     * </p>
     *
     * @param pageNumber - page number of the grid
     * @return List(User) - list response of the users
     */
    @GetMapping("/all/{pageNumber}")
    public SuccessResponse<UserDTO> getUsers(@PathVariable(Constants.PAGE_NUMBER) int pageNumber) {
        List<User> allUsers = userService.getUsers(pageNumber);
        if (allUsers.isEmpty()) {
            return new SuccessResponse<>(SuccessCode.GET_USERS, new ArrayList<>(), null, HttpStatus.OK);
        }
        List<UserDTO> users = modelMapper.map(allUsers, new TypeToken<List<UserDTO>>() {
        }.getType());
        return new SuccessResponse<>(SuccessCode.GET_USERS, users, (long) userService.getTotalSize(), HttpStatus.OK);
    }

    /**
     * <p>
     * Update User details like password, name etc.
     * </p>
     *
     * @param user - user to be updated
     * @return User - response of the updated user
     */
    @PostMapping("/update")
    public SuccessResponse<UserDTO> updateUser(@RequestBody UserDTO userDto) {
        UserDTO updatedUserDto = modelMapper.map(userService.updateUser(modelMapper.map(userDto, User.class)),
                UserDTO.class);
        return new SuccessResponse<>(SuccessCode.USER_UPDATE, updatedUserDto, HttpStatus.OK);
    }

    /**
     * <p>
     * Deactivate the user account using their id.
     * </p>
     *
     * @param userId - id of the user
     * @return boolean - count response of the deleted user
     */
    @PutMapping("/delete")
    public SuccessResponse<Boolean> deleteUserById(@RequestBody CommonRequestDTO requestDto) {
        return new SuccessResponse<>(SuccessCode.USER_DELETE, userService.deleteUserById(requestDto.getId()), HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to get user by id.
     * </p>
     *
     * @param userId - id of the user
     * @return User - response of the user
     */
    @GetMapping("/details/{id}")
    public UserListDTO getUserById(@PathVariable(Constants.ID) long userId) {
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        User user = userService.getUserById(userId);
        return modelMapper.map(user, UserListDTO.class);
    }

    /**
     * <p>
     * This method is used to get user details by id.
     * </p>
     *
     * @param userId - id of the user
     * @return User - response of the user
     */
    @GetMapping("/user-details/{id}")
    public UserListDTO getUserDetailsById(@PathVariable(Constants.ID) long userId) {
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        User user = userService.getUserDetailsById(userId);
        return modelMapper.map(user, UserListDTO.class);
    }

    /**
     * <p>
     * This method is used to get user profile by id.
     * </p>
     *
     * @return UserProfileDTO - response of user profile
     */
    @GetMapping("/profile")
    public SuccessResponse<UserProfileDTO> getUserProfileById() {
        UserDTO userDto = UserContextHolder.getUserDto();
        User user = userService.getUserById(userDto.getId());
        if (null != user) {
            UserProfileDTO userProfileDto = modelMapper.map(user, UserProfileDTO.class);
            return new SuccessResponse<>(SuccessCode.GET_USER, userProfileDto, HttpStatus.OK);
        }
        return new SuccessResponse<>(SuccessCode.USER_NOT_FOUND, user, HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to get user by user name.
     * </p>
     *
     * @param username - username of the user
     * @return User - response of the user
     */
    @GetMapping("/username/{username}")
    public SuccessResponse<User> getUserByUsername(@PathVariable(FieldConstants.USERNAME) String username) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.getUserByUsername(username), HttpStatus.OK);
    }

    /**
     * <p>
     * Return false if user exceed the forget passowrd limit.
     * </p>
     *
     * @param username - username of the user.
     * @param appType - application type.
     * @return User Entity
     * @throws Exception - exception
     */
    @GetMapping(value="/forgot-password/{username}/{appType}", produces = "application/json")
    public SuccessResponse<String> forgotPasswordValidation(
            @PathVariable(FieldConstants.USERNAME) String username, @PathVariable(Constants.APP_TYPE) String appType) {
        Boolean response = userService.forgotPassword(username, null, Constants.BOOLEAN_FALSE, appType);
        return Boolean.TRUE.equals(response)
                ? new SuccessResponse<>(SuccessCode.SEND_EMAIL_USING_SMTP, response, HttpStatus.OK)
                : new SuccessResponse<>(SuccessCode.FORGOT_LIMIT_EXCEEDED, response, HttpStatus.OK);

    }

    /**
     * <p>
     * This method is used to clear the api permission role map.
     * </p>
     *
     * @return SuccessResponse
     */
    @GetMapping("/clear")
    public SuccessResponse<Boolean> clearApiPermissions() {
        userService.clearApiPermissions();
        String token = CommonUtil.getAuthToken();
        adminApiInterface.clearApiPermissions(token);
        spiceApiInterface.clearApiPermissions(token);
        cfrApiInterface.clearApiPermissions(token);
        return new SuccessResponse<>(SuccessCode.API_PERMISSION_CLEARED, Constants.API_ROLES_MAP_CLEARED,
                HttpStatus.OK);
    }

    /**
     * <p>
     * To get Users based on organization Id.
     * </p>
     *
     * @param tenantIds - list of tenant ids
     * @return List(User) - list of user
     */
    @PostMapping("/get-by-tenants")
    public List<UserOrganizationDTO> getUsersByTenantIds(@RequestBody List<Long> tenantIds) {
        return userService.getUsersByTenantIds(tenantIds);
    }

    /**
     * <p>
     * To check if the session is expired.
     * </p>
     *
     * @return session status
     */
    @GetMapping("/validate")
    public ResponseEntity<String> validateSession() {
        return ResponseEntity.ok().body(Constants.SESSION_ALIVE);
    }

    /**
     * <p>
     * Validates a user by its username and return it if exists.
     * </p>
     *
     * @param email username
     * @return User entity.
     */
    @PostMapping("/validate-user")
    public SuccessResponse<UserListDTO> validateUser(@RequestBody RequestDTO requestDto) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.validateUser(requestDto), HttpStatus.OK);
    }

    /**
     * <p>
     * To activate or deactivate users based on tenantIds.
     * </p>
     *
     * @param tenantIds - list of tenantIds
     * @param isActive  - isActive status
     * @return Boolean - response of user updated status
     */
    @PostMapping("/update-active-status")
    public ResponseEntity<Boolean> activateDeactivateUser(@RequestBody List<Long> tenantIds,
            @RequestParam(Constants.IS_ACTIVE) boolean isActive) {
        return ResponseEntity.ok().body(userService.activateDeactivateUser(tenantIds, isActive));
    }

    /**
     * <p>
     * To get admin users for an organization.
     * </p>
     *
     * @param requestDTO - request object containing tenantId and search term.
     * @return List(USerDTO) - List of admin users
     */
    @UserTenantValidation
    @PostMapping("/admin-users")
    public SuccessResponse<UserListDTO> searchUser(@RequestBody SearchRequestDTO requestDTO) {
        ResponseListDTO<UserListDTO> response = userService.searchUser(requestDTO);
        if (Objects.isNull(response.getTotalCount()) || 0L == response.getTotalCount()) {
            return new SuccessResponse<>(SuccessCode.GET_USERS, response.getData(), null, HttpStatus.OK);
        }
        return new SuccessResponse<>(SuccessCode.GET_USERS, response.getData(), response.getTotalCount(), HttpStatus.OK);
    }

    /**
     * <p>
     * Used to retrieve user details based on SearchTerm.
     * </p>
     *
     * @param requestObject - request dto
     * @return List of UserDto Entity
     */
    @UserTenantValidation
    @PostMapping("/list")
    public SuccessResponse<User> getUserBySearchTermAndTenantId(@RequestBody RequestDTO requestObject) {
        return new SuccessResponse<>(SuccessCode.GET_USERS,
                userService.getUserBySearchTermAndTenantId(requestObject.getTenantId(), requestObject.getSearchTerm()),
                Constants.LONG_ZERO, HttpStatus.OK);
    }

    /**
     * <p>
     * To get all super-admin users details
     * </p>
     *
     * @return List of UserSuperAdminDto entity.
     */
    @PostMapping("/super-admin/list")
    public SuccessResponse<UserSuperAdminDto> getSuperAdminUsers(@RequestBody PaginateDTO searchRequest) {
        Map<String, Object> responseMap = userService.getSuperAdminUsers(searchRequest);

        List<UserSuperAdminDto> usersData = (List<UserSuperAdminDto>) responseMap.get(Constants.USER_DATA);

        Long totalCount = !Objects.isNull(responseMap.get(Constants.TOTAL_COUNT))
                ? Long.parseLong(responseMap.get(Constants.TOTAL_COUNT).toString())
                : null;
        if (Objects.isNull(totalCount)) {
            return new SuccessResponse<>(SuccessCode.GET_SUPER_ADMIN_USER, usersData, null, HttpStatus.OK);
        }
        return new SuccessResponse<>(SuccessCode.GET_SUPER_ADMIN_USER, usersData, totalCount, HttpStatus.OK);
    }

    /**
     * <p>
     * Removes super-admin role for the provided user.
     * </p>
     *
     * @param id
     * @return Success Message
     */
    @PutMapping("/super-admin/remove/{id}")
    public SuccessResponse<String> removeSuperAdminRoleForUser(@PathVariable("id") long id) {
        userService.removeSuperAdmin(id);
        return new SuccessResponse<>(SuccessCode.REMOVE_SUPER_ADMIN_USER, HttpStatus.OK);
    }

    /**
     * <p>
     * Updates super admin user details by id
     * </p>
     *
     * @param userSuperAdminDto
     * @return Success Message
     */
    @PostMapping("/super-admin/update")
    public SuccessResponse<String> updateSuperAdminUser(@RequestBody UserSuperAdminDto userSuperAdminDto) {
        userService.updateSuperAdmin(userSuperAdminDto);
        return new SuccessResponse<>(SuccessCode.UPDATE_SUPER_ADMIN_USER, HttpStatus.OK);

    }

    /**
     * <p>
     * To get a super admin users details
     * </p>
     *
     * @return UserSuperAdminDto entity.
     */
    @GetMapping("/super-admin/details/{id}")
    public SuccessResponse<UserSuperAdminDto> getSuperAdminUserById(@PathVariable("id") long id) {
        return new SuccessResponse<>(SuccessCode.GET_SUPER_ADMIN_USER,
                userService.getSuperAdminById(id), HttpStatus.OK);
    }

    /**
     * <p>
     * To verify if an user's password was reset or not.
     * </p>
     *
     * @param token - forgetPassword token of an user.
     * @return Boolean - True or false based on the result
     */
    @GetMapping("/verify-set-password/{token}")
    public SuccessResponse<Map<String, Object>> verifySetPassword(@PathVariable(Constants.TOKEN) String token) {
        return new SuccessResponse<>(SuccessCode.GET_SUPER_ADMIN_USER, userService.verifySetPassword(token),
                HttpStatus.OK);
    }

    /**
     * <p>
     * To unlock an blocked user.
     * </p>
     *
     * @param requestDto - request data containing user Id.
     * @return Boolean - true or false.
     */
    @PostMapping("/unlock")
    public SuccessResponse<String> unlockUser(@RequestBody CommonRequestDTO requestDto) {
        userService.unlockUser(requestDto);
        return new SuccessResponse<>(SuccessCode.USER_UNLOCK, HttpStatus.OK);
    }
    
    /**
     * <p>
     * To get list of user by id's.
     * </p>
     *
     * @param ids
     * @return Map of id's and UserDTO entity.
     */
    @PostMapping("/get-by-ids")
    public ResponseEntity<Map<Long, UserDTO>> getUserByIds(@RequestBody Set<Long> ids) {
        Map<Long, UserDTO> userDtos = new HashMap<>();
        Map<Long, User> users = userService.getUserByIds(ids);
        if (!Objects.isNull(users) && !users.isEmpty()) {
            users.values().stream().forEach(
                user -> userDtos.put(user.getId(), modelMapper.map(user, UserDTO.class))
            );
        }
        return ResponseEntity.ok().body(userDtos);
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
     * To get the locked users when they are blocked
     * </p>
     *
     * @return userorganizationDto entity
     */
    @UserTenantValidation
    @PostMapping("/locked-users")
    public SuccessResponse<UserOrganizationDTO> getLockedUsers(@RequestBody RequestDTO requestObject) {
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
     * Update site users password based on user id.
     * </p>
     *
     * @param request - request data containing search term, pagination details,
     *                etc.,
     * @return Success Message
     */
    @PostMapping("/change-password")
    public SuccessResponse<Boolean> changeSiteUserPassword(@RequestBody RequestDTO request) {
        userService.changeSiteUserPassword(request.getUserId(), request.getNewPassword());
        return new SuccessResponse<>(SuccessCode.CHANGE_SITE_USER_PASSWORD, HttpStatus.OK);
    }

    /**
     * <p>
     * To reset password for an user using reset password link.
     * </p>
     *
     * @param token    - forget password token
     * @param userInfo - user information containing new password
     * @return Map(String, Object) - Password update Status.
     */
    @PostMapping("/reset-password/{token}")
    public SuccessResponse<Map<String, Boolean>> resetUserPassword(@PathVariable(Constants.TOKEN) String token,
            @RequestBody Map<String, String> userInfo) {
        return new SuccessResponse<>(SuccessCode.SET_PASSWORD,
                userService.resetUserPassword(token, userInfo), HttpStatus.OK);
    }

    /**
     * <p>
     * Sets password for a new user.
     * </p>
     *
     * @param token    - forget password token
     * @param userInfo - Request with new password.
     * @return Map(String, Object) - Password update Status.
     */
    @PostMapping("/set-password/{token}")
    public SuccessResponse<Map<String, Boolean>> setUserPassword(@PathVariable(Constants.TOKEN) String token,
            @RequestBody Map<String, String> userInfo) {
        return new SuccessResponse<>(SuccessCode.SET_PASSWORD,
                userService.setUserPassword(token, userInfo), HttpStatus.OK);
    }

    /**
     * <p>
     * Create super admin user details
     * </p>
     *
     * @param userSuperAdminDto
     * @return Success Message
     */
    @PostMapping("/super-admin/create")
    public SuccessResponse<String> createSuperAdminUser(@Validated(UserInfo.class) @RequestBody List<User> usersList) {
        userService.createSuperAdmin(usersList);
        return new SuccessResponse<>(SuccessCode.CREATE_SUPER_ADMIN_USER, HttpStatus.CREATED);
    }
    
    /**
     * <p>
     * Get user list based on role
     * </p>
     * @param CommonRequestDTO requestDTO
     * @return user list
     */
	@PostMapping("/role-user-list")
	public SuccessResponse<User> getUserListByRole(@RequestBody CommonRequestDTO requestDTO) {
	    List<User> response = userService.getUserListByRole(requestDTO);
		return new SuccessResponse<>(SuccessCode.GET_USERS, response, (long) response.size() , HttpStatus.OK);
	}
	
	/**
     * <p>
     * Update User details like password, name etc.
     * </p>
     *
     * @param user - user to be updated
     * @return User - response of the updated user
     */
    @PostMapping("/update-culture")
    public SuccessResponse<String> updateCulture(@RequestBody CultureRequestDTO requestDto) {
        userService.updateCulture(requestDto);
        return new SuccessResponse<>(SuccessCode.USER_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * Get list of users based on the country id.
     * </p>
     *
     * @param requestDTO {@link CfrRequestDTO} containing the country id.
     * @return List of {@link UserDTO} as {@link SuccessResponse<UserDTO>}.
     * @author Vishwaeaswaran M.
     */
    @PostMapping("/user-list")
    SuccessResponse<UserDTO> getUserList(@RequestBody CfrRequestDTO requestDTO) {
        Map<String, Object> response = userService.getUserList(requestDTO);
        return new SuccessResponse<>(SuccessCode.GET_USERS, (List<UserDTO>) response.get(Constants.DATA),
                ((Integer) response.get(Constants.TOTAL_COUNT)).longValue(), HttpStatus.OK);
    }

    /**
     * <p>
     * Get list of sites based on the user id.
     * </p>
     *
     * @param requestDTO {@link CfrRequestDTO} containing the user id.
     * @return List of {@link SiteListDTO} as {@link SuccessResponse<SiteListDTO>}.
     * @author Vishwaeaswaran M.
     */
    @PostMapping("/site-list")
    SuccessResponse<SiteListDTO> getSiteList(@RequestBody CfrRequestDTO requestDTO) {
        List<SiteListDTO> siteListDTOs = userService.getSiteList(requestDTO);
        return new SuccessResponse<>(SuccessCode.GET_SITE, siteListDTOs, null, HttpStatus.OK);
    }

    /**
     * <p>
     * Assign an EMR role to a user.
     * </p>
     *
     * @param requestDTO {@link CfrRequestDTO} containing the user id, role removed etc.
     * @return {@link SuccessResponse} with message.
     * @author Vishwaeaswaran M.
     */
    @PostMapping("/assign-role")
    SuccessResponse<String> assignRole(@RequestBody CfrRequestDTO requestDTO) {
        userService.assignRole(requestDTO);
        return new SuccessResponse<>(SuccessCode.ASSIGN_ROLE, HttpStatus.OK);
    }

    /**
     * <p>
     * Gets logged-in user details.
     * </p>
     *
     * @return User details as {@link CfrUserDTO}.
     * @author Vishwaeaswaran M.
     */
    @GetMapping(value = "/logged-in-user")
    public SuccessResponse<CfrUserDTO> getLoggedInUser() {
        UserDTO loggedInUserDTO = UserContextHolder.getUserDto();
        Logger.logInfo("Got logged-in user");
        CfrUserDTO userDTO = new ModelMapper().map(loggedInUserDTO, CfrUserDTO.class);
        Long countryId = Objects.nonNull(loggedInUserDTO.getCountry()) ? loggedInUserDTO.getCountry().getId() : null;
        String countryCode = Objects.nonNull(loggedInUserDTO.getCountry()) ? loggedInUserDTO.getCountry().getCountryCode() : null;
        userDTO.setCountryId(countryId);
        userDTO.setCountryCode(countryCode);
        return new SuccessResponse<>(SuccessCode.GET_USER, userDTO, HttpStatus.OK);
    }

    /**
     * <p>
     * Gets user's list of role.
     * </p>
     *
     * @return List of roles as {@link RoleDTO}.
     * @author Vishwaeaswaran M.
     */
    @GetMapping(value = "/get-user-roles")
    public SuccessResponse<RoleDTO> getUserRoles() {
        UserDTO loggedInUserDTO = UserContextHolder.getUserDto();
        List<RoleDTO> roles = userService.getUserRolesByUserId(loggedInUserDTO.getId());
        Logger.logInfo("Got list of user's roles");
        return new SuccessResponse<>(SuccessCode.GET_ROLES, roles, null, HttpStatus.OK);
    }

    /**
     * <p>
     * Update admin users password based on emailId.
     * </p>
     *
     * @param request - request data containing search term, pagination details,
     *                etc.,
     * @return Success Message
     */
    @PostMapping("/change-admin-password")
    public SuccessResponse<Boolean> changeAdminUserPassword(@RequestBody RequestDTO request) {
        userService.changeAdminPassword(request);
        return new SuccessResponse<>(SuccessCode.CHANGE_SITE_USER_PASSWORD, HttpStatus.OK);
    }


    @GetMapping(value = "/health-check")
	public SuccessResponse<Boolean> healthCheck() {
		return new SuccessResponse(SuccessCode.HEALTH_CHECK, 
				Boolean.TRUE, HttpStatus.OK);
	}
}
