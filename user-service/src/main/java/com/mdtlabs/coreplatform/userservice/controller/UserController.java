package com.mdtlabs.coreplatform.userservice.controller;

import java.util.ArrayList;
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
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.UserProfileDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PaginateDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserSuperAdminDto;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.entity.UserToken;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.spice.UserInfo;
import com.mdtlabs.coreplatform.userservice.AdminApiInterface;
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
@RequestMapping(value = "/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Value("${app.page-count}")
    private int gridDisplayValue;

    ModelMapper modelMapper = new ModelMapper();

    @Autowired
    private AdminApiInterface adminApiInterface;

    @Autowired
    private SpiceApiInterface spiceApiInterface;

    /**
     * This method is used to add user information.
     *
     * @param user - user to be added
     * @return UserDTO - response of adding new user
     */
    @PostMapping
    public SuccessResponse<UserDTO> addUser(@Valid @RequestBody User user) {
        User addUser = userService.addUser(user);
        if (null != addUser) {
            UserDTO userDto = modelMapper.map(addUser, UserDTO.class);
            return new SuccessResponse<>(SuccessCode.USER_SAVE, userDto, HttpStatus.OK);
        }
        return new SuccessResponse<>(SuccessCode.USER_NOT_SAVED, user, HttpStatus.BAD_REQUEST);
    }

    /**
     * This method is used to get all users information.
     *
     * @param pageNumber - page number of the grid
     * @return List(User) - list response of the users
     */
    @GetMapping(value = "/all/{pageNumber}")
    public SuccessResponse<List<UserDTO>> getUsers(@PathVariable(value = Constants.PAGE_NUMBER) int pageNumber) {
        List<User> allUsers = userService.getUsers(pageNumber);
        if (allUsers.isEmpty()) {
            return new SuccessResponse(SuccessCode.GET_USERS, Constants.NO_DATA_LIST, HttpStatus.OK);
        }
        List<UserDTO> users = modelMapper.map(allUsers, new TypeToken<List<UserDTO>>() {
        }.getType());
        return new SuccessResponse(SuccessCode.GET_USERS, users, userService.getTotalSize(), HttpStatus.OK);
    }

    /**
     * <p>
     * Update User details like password, name etc.
     * </p>
     *
     * @param user - user to be updated
     * @return User - response of the updated user
     */
    @PostMapping(value = "/update")
    public SuccessResponse<UserDTO> updateUser(@RequestBody User user) {
        UserDTO userDto = modelMapper.map(userService.updateUser(user), UserDTO.class);
        return new SuccessResponse(SuccessCode.USER_UPDATE, userDto, HttpStatus.OK);
    }

    /**
     * <p>
     * Deactivate the user account using their id.
     * </p>
     *
     * @param userId - id of the user
     * @return boolean - count response of the deleted user
     */
    @PutMapping(value = "/delete/{id}")
    public SuccessResponse<Boolean> deleteUserById(@PathVariable(value = FieldConstants.ID) long userId) {
        return new SuccessResponse(SuccessCode.USER_DELETE, userService.deleteUserById(userId), HttpStatus.OK);
    }

    /**
     * This method is used to get user by id.
     *
     * @param userId - id of the user
     * @return User - response of the user
     */
    @GetMapping(value = "/{id}")
    public UserDTO getUserById(@PathVariable(value = FieldConstants.ID) long userId) {
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        User user = userService.getUserById(userId);
        UserDTO userDto = modelMapper.map(user, UserDTO.class);
        return userDto;
    }

    /**
     * This method is used to get user profile by id.
     *
     * @return UserProfileDTO - response of user profile
     */
    @GetMapping(value = "/profile")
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
     * This method is used to get user by user name.
     *
     * @param username - username of the user
     * @return User - response of the user
     */
    @GetMapping(value = "username/{username}")
    public SuccessResponse<User> getUserByUsername(@PathVariable(value = FieldConstants.USERNAME) String username) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.getUserByUsername(username), HttpStatus.OK);
    }

    /**
     * This method is used to save or update user name of user.
     *
     * @param token    - auth token of logged in user
     * @param userInfo - password information of the user
     * @return boolean - response of updating user as true/false
     */
    @PutMapping(value = "/update-password/{token}")
    public SuccessResponse<Boolean> updatePassword(@PathVariable(Constants.TOKEN) String token,
            @RequestBody Map<String, String> userInfo) {
        return new SuccessResponse<>(SuccessCode.PASSWORD_UPDATED,
                userService.updatePassword(token, userInfo.get(FieldConstants.PASSWORD)), HttpStatus.OK);
    }

    /**
     * This method is used to update user token.
     *
     * @param id       - id of the user
     * @param userInfo - user information as map
     * @return User - response of the user token update
     */
    @PostMapping(value = "/user-token/{id}")
    public SuccessResponse<UserToken> createUserToken(@PathVariable(FieldConstants.ID) long id,
            @RequestBody Map<String, String> userInfo) {
        UserToken userToken = modelMapper.map(userService.createUserToken(id, userInfo), UserToken.class);
        return new SuccessResponse(SuccessCode.GET_USER, userToken, HttpStatus.OK);
    }

    /**
     * This method is used to check login limit exceeded or not.
     *
     * @param username - user name of the user
     * @return boolean - response of the limit exceed as true or false
     */
    @GetMapping(value = "/login-limit-exceed/{username}")
    public SuccessResponse<Boolean> loginLimitExceed(@PathVariable(value = FieldConstants.USERNAME) String username) {
        Boolean response = userService.loginLimitExceed(username);
        return Boolean.TRUE.equals(response)
                ? new SuccessResponse<>(SuccessCode.DISABLED_ACCOUNT, response, HttpStatus.OK)
                : new SuccessResponse<>(SuccessCode.PASSWORD_DOES_NOT_MATCH, response, HttpStatus.OK);
    }

    /**
     * <p>
     * Return false if user exceed the forget passowrd limit.
     * </p>
     *
     * @return User Entity
     * @throws Exception - exception
     */
    @GetMapping(value = "/forgot-password/{username}", produces = "application/json")
    public SuccessResponse<String> forgotPasswordValidation(
            @PathVariable(value = FieldConstants.USERNAME) String username) {
//        Boolean response = userService.isForgetPasswordLimitExceed(username, Constants.BOOLEAN_FALSE);
//        if (response) {
//            return new SuccessResponse<String>(SuccessCode.FORGOT_LIMIT_EXCEEDED, response, HttpStatus.OK);
//        }
        Boolean response = userService.forgotPassword(username, Constants.BOOLEAN_FALSE);
        return Boolean.TRUE.equals(response)
                ? new SuccessResponse<String>(SuccessCode.SEND_EMAIL_USING_SMTP, response, HttpStatus.OK)
                : new SuccessResponse<>(SuccessCode.FORGOT_LIMIT_EXCEEDED, response, HttpStatus.OK);

    }

    /**
     * This method is used to check reset password limit exceeded or not.
     *
     * @param username - user name fo the user
     * @return boolean - response of limit exceeded as true or false
     */
    @PostMapping(value = "/is-reset-password-limit-exceed/{username}")
    public SuccessResponse<Boolean> resetPasswordLimitExceed(
            @PathVariable(value = FieldConstants.USERNAME) String username) {
        Boolean response = userService.isResetPasswordLimitExceed(username);
        return Boolean.TRUE.equals(response)
                ? new SuccessResponse<>(SuccessCode.DISABLED_ACCOUNT, response, HttpStatus.OK)
                : new SuccessResponse<>(SuccessCode.PASSWORD_UPDATED, response, HttpStatus.OK);
    }

    /**
     * This method is used to clear the api permission role map.
     *
     * @return SuccessResponse
     */
    @GetMapping(value = "/clear")
    public SuccessResponse<Boolean> clearApiPermissions() {
        userService.clearApiPermissions();
        String token = CommonUtil.getAuthToken();
        adminApiInterface.clearApiPermissions(token);
        spiceApiInterface.clearApiPermissions(token);
        return new SuccessResponse<>(SuccessCode.API_PERMISSION_CLEARED, Constants.API_ROLES_MAP_CLEARED,
                HttpStatus.OK);
    }

    /**
     * To get Users based on organization Id.
     *
     * @param tenantIds - list of tenant ids
     * @return List(User) - list of user
     */
    @PostMapping("/get-by-tenants")
    public List<User> getUsersByTenantIds(@RequestBody List<Long> tenantIds) {
        return userService.getUsersByTenantIds(tenantIds);
    }

    /**
     * To check if the session is expired.
     *
     * @return session status
     */
    @GetMapping("/validate")
    public ResponseEntity<String> validateSession() {
        return ResponseEntity.ok().body(Constants.SESSION_ALIVE);
    }

    /**
     * Validates a user by its username and return it if exists.
     * 
     * @param email username
     * @return User entity.
     */
    @PostMapping("/validate-user")
    public SuccessResponse<UserDTO> validateUsers(@RequestBody Map<String, String> email) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.validateUser(email), HttpStatus.OK);
    }

    /**
     * To activate or deactivate users based on tenantIds.
     * 
     * @param tenantIds - list of tenantIds
     * @param isActive  - isActive status
     * @return Boolean - response of user updated status
     */
    @PostMapping("/update-active-status")
    public SuccessResponse<Boolean> activateDeactivateUser(@RequestBody List<Long> tenantIds,
            @RequestParam("isActive") boolean isActive) {
        return new SuccessResponse(SuccessCode.UPDATE_USER_STATUS,
                userService.activateDeactivateUser(tenantIds, isActive), HttpStatus.OK);
    }

    /**
     * To get admin users for an organization.
     * 
     * @param requestDTO - request object containing tenantId and search term.
     * @return List(USerDTO) - List of admin users
     * @author Niraimathi S
     */
    @PostMapping("/admin-users")
    public SuccessResponse<List<UserDTO>> searchUser(@RequestBody SearchRequestDTO requestDTO) {
        Map<String, Object> response = userService.searchUser(requestDTO);

        List<UserDTO> userList = response.containsKey(Constants.DATA) ? (List<UserDTO>) response.get(Constants.DATA)
                : new ArrayList<>();
        Integer totalCount = (response.containsKey(Constants.COUNT) && !Objects.isNull(response.get(Constants.COUNT)))
                ? Integer.parseInt(response.get(Constants.COUNT).toString())
                : null;
        return new SuccessResponse(SuccessCode.GET_USERS, userList, totalCount, HttpStatus.OK);
    }

    /**
     * used to retreive user details based on SearchTerm.
     *
     * @param requestObject - request dto
     * @return List of UserDto Entity
     * @author Nandhakumar Karthikeyan
     */
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public SuccessResponse<List<UserDTO>> getUserBySearchTermAndTenantId(@RequestBody RequestDTO requestObject) {
        return new SuccessResponse<List<UserDTO>>(SuccessCode.GET_USERS,
                userService.getUserBySearchTermAndTenantId(requestObject.getTenantId(), requestObject.getSearchTerm()),
                0, HttpStatus.OK);
    }

    /**
     * To get all super-admin users details
     * 
     * @return List of UserSuperAdminDto entity.
     */
    @PostMapping("/super-admin/list")
    public SuccessResponse<List<UserSuperAdminDto>> getSuperAdminUsers(@RequestBody PaginateDTO searchRequest) {
        Map<String, Object> responseMap = userService.getSuperAdminUsers(searchRequest);

        List<UserSuperAdminDto> usersData = (List<UserSuperAdminDto>) responseMap.get(Constants.USER_DATA);

        Integer totalCount = !Objects.isNull(responseMap.get(Constants.TOTAL_COUNT))
                ? Integer.parseInt(responseMap.get(Constants.TOTAL_COUNT).toString())
                : null;
        if (Objects.isNull(totalCount)) {
            return new SuccessResponse(SuccessCode.GET_SUPER_ADMIN_USER, usersData, HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_SUPER_ADMIN_USER, usersData, totalCount, HttpStatus.OK);
    }

    /**
     * Removes super-admin role for the provided user.
     * 
     * @param id
     * @return Success Message
     */
    @PutMapping("/super-admin/{id}")
    public SuccessResponse removeSuperAdminRoleForUser(@PathVariable("id") long id) {
        userService.removeSuperAdmin(id);
        return new SuccessResponse(SuccessCode.REMOVE_SUPER_ADMIN_USER, HttpStatus.OK);
    }

    /**
     * Updates super admin user details by id
     * 
     * @param userSuperAdminDto
     * @return Success Message
     */
    @PostMapping("/super-admin/update")
    public SuccessResponse updateSuperAdminUser(@RequestBody UserSuperAdminDto userSuperAdminDto) {
        userService.updateSuperAdmin(userSuperAdminDto);
        return new SuccessResponse(SuccessCode.UPDATE_SUPER_ADMIN_USER, HttpStatus.OK);

    }

    /**
     * To get a super-admin users details
     * 
     * @return UserSuperAdminDto entity.
     */
    @GetMapping("/super-admin/details/{id}")
    public SuccessResponse<UserSuperAdminDto> getSuperAdminUserById(@PathVariable("id") long id) {
        return new SuccessResponse<UserSuperAdminDto>(SuccessCode.GET_SUPER_ADMIN_USER,
                userService.getSuperAdminById(id), HttpStatus.OK);
    }

    /**
     * To verify if an user's password was reset or not.
     * 
     * @param token - forgetPassword token of an user.
     * @return Boolean - True or false based on the result
     * @author Niraimathi S
     */
    @GetMapping("/verify-set-password/{token}")
    public SuccessResponse<Map<String, Object>> verifySetPassword(@PathVariable(Constants.TOKEN) String token) {
        return new SuccessResponse<>(SuccessCode.GET_SUPER_ADMIN_USER, userService.verifySetPassword(token),
                HttpStatus.OK);
    }

    /**
     * To unlock an blocked user.
     * 
     * @param requestDto - request data containing user Id.
     * @return Boolean - true or false.
     * @author Niraimathi S
     */
    @PostMapping("/unlock")
    public SuccessResponse unlockUser(@RequestBody CommonRequestDTO requestDto) {
        userService.unlockUser(requestDto);
        return new SuccessResponse(SuccessCode.USER_UNLOCK, HttpStatus.OK);
    }

    @PostMapping("/get-by-ids")
    public ResponseEntity<List<UserDTO>> getUserByIds(@RequestBody Set<Long> ids) {
        List<UserDTO> userDTOS = new ArrayList<>();
        List<User> users = userService.getUserByIds(ids);
        if (!Objects.isNull(users) && !users.isEmpty()) {
            userDTOS = modelMapper.map(users, new TypeToken<List<UserDTO>>() {
            }.getType());
        }
        return ResponseEntity.ok().body(userDTOS);
    }

    @PostMapping("/get-by-rolename")
    public ResponseEntity<List<UserDTO>> getUserByRoleName(@RequestBody String roleName) {
        List<UserDTO> userDTOS = new ArrayList<>();
        List<User> users = userService.getUserByRoleName(roleName);
        if (!Objects.isNull(users) && !users.isEmpty()) {
            userDTOS = modelMapper.map(users, new TypeToken<List<UserDTO>>() {
            }.getType());
        }
        return ResponseEntity.ok().body(userDTOS);
    }

    /**
     * To get the locked users when they are blocked
     *
     * @return userorganizationDto entity
     */
    @RequestMapping(value = "/locked-users", method = RequestMethod.POST)
    public SuccessResponse<List<UserOrganizationDTO>> getLockedUsers(@RequestBody RequestDTO requestObject) {
        Map<String, Object> response = userService.getLockedUsers(requestObject);
        List<UserOrganizationDTO> userList = response.containsKey(Constants.DATA)
                ? (List<UserOrganizationDTO>) response.get(Constants.DATA)
                : new ArrayList<>();
        Integer totalCount = (response.containsKey(Constants.COUNT) && !Objects.isNull(response.get(Constants.COUNT)))
                ? Integer.parseInt(response.get(Constants.COUNT).toString())
                : null;
        return new SuccessResponse(SuccessCode.GET_USERS, userList, totalCount, HttpStatus.OK);
    }

    /**
     * Update site users password based on user id.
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
     * To reset password for an user using reset password link.
     * 
     * @param token    - forget password token
     * @param userInfo - user information containing new password
     * @return Map(String, Object) - Password update Status.
     * @author Niraimathi S
     */
    @PostMapping("/reset-password/{token}")
    public SuccessResponse<Map<String, Boolean>> resetUserPassword(@PathVariable(Constants.TOKEN) String token,
            @RequestBody Map<String, String> userInfo) {
        return new SuccessResponse<Map<String, Boolean>>(SuccessCode.SET_PASSWORD,
                userService.resetUserPassword(token, userInfo), HttpStatus.OK);
    }

    /**
     * Sets password for a new user.
     * 
     * @param token    - forget password token
     * @param userInfo - Request with new password.
     * @return Map(String, Object) - Password update Status.
     * @author Niraimathi S
     */
    @PostMapping("/set-password/{token}")
    public SuccessResponse<Map<String, Boolean>> setUserPassword(@PathVariable(Constants.TOKEN) String token,
            @RequestBody Map<String, String> userInfo) {
        return new SuccessResponse<Map<String, Boolean>>(SuccessCode.SET_PASSWORD,
                userService.setUserPassword(token, userInfo), HttpStatus.OK);
    }

    /**
     * Create super admin user details
     * 
     * @param userSuperAdminDto
     * @return Success Message
     */
    @PostMapping("/super-admin")
    public SuccessResponse createSuperAdminUser(@Validated(UserInfo.class) @RequestBody List<User> usersList) {
        userService.createSuperAdmin(usersList);
        return new SuccessResponse(SuccessCode.CREATE_SUPER_ADMIN_USER, HttpStatus.OK);
    }
}
