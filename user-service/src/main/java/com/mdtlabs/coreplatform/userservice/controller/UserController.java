package com.mdtlabs.coreplatform.userservice.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResponseListDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserSuperAdminDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.VillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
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
    private UserService userService;

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     * This method is used to get user profile by id.
     * </p>
     *
     * @return UserProfileDTO - response of user profile
     */
    @PostMapping("/profile")
        public SuccessResponse<UserResponseDTO> getUserProfileById() {
        UserResponseDTO userDto = null ;
        if (null != UserContextHolder.getUserDto()) {
            userDto = userService.getUserProfile();
            return new SuccessResponse<>(SuccessCode.GET_USER, userDto, HttpStatus.OK);
        }
        return new SuccessResponse<>(SuccessCode.USER_NOT_FOUND, userDto, HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to add user information.
     * </p>
     *
     * @param user - user to be added
     * @return UserDTO - response of adding new user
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
     * Return false if user exceed the forget passowrd limit.
     * </p>
     *
     * @param username - username of the user.
     * @param appType - application type.
     * @return User Entity
     * @throws Exception - exception
     */
    @PostMapping(value="/forgot-password/{username}/{appType}", produces = "application/json")
    public SuccessResponse<String> forgotPasswordValidation(
            @PathVariable(FieldConstants.USERNAME) String username, @PathVariable(Constants.APP_TYPE) String appType) {
        Boolean response = userService.forgetPassword(username, appType, null);
        return Boolean.TRUE.equals(response)
                ? new SuccessResponse<>(SuccessCode.SEND_EMAIL_USING_SMTP, response, HttpStatus.OK)
                : new SuccessResponse<>(SuccessCode.PASSWORD_UPDATED, response, HttpStatus.OK);

    }

    /**
     * <p>
     * To verify if an user's password was reset or not.
     * </p>
     *
     * @param token - forgetPassword token of an user.
     * @return Boolean - True or false based on the result
     */
    @PostMapping("/verify-token/{token}")
    public SuccessResponse<Map<String, Object>> verifyJwtToken(@PathVariable(Constants.TOKEN) String token) {
        userService.verifyJwtToken(token);
        return new SuccessResponse<>(SuccessCode.VERIFY_TOKEN, HttpStatus.OK);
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
    @PostMapping("/update-password/{token}")
    public SuccessResponse<Boolean> setUserPassword(@PathVariable(Constants.TOKEN) String token,
            @RequestBody Map<String, String> userInfo) {
        return new SuccessResponse<>(SuccessCode.PASSWORD_UPDATED,
                userService.updatePassword(token, userInfo), HttpStatus.OK);
    }


    /**
     * <p>
     * This method is used to get user by id.
     * </p>
     *
     * @param userId - id of the user
     * @return User - response of the user
     */
    @PostMapping("/details/{id}")
    public SuccessResponse<UserResponseDTO> getUserById(@PathVariable(Constants.ID) Long userId) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.getUserDetails(userId), HttpStatus.OK);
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
    public SuccessResponse<UserResponseDTO> validateUser(@RequestBody SearchRequestDTO requestDto) {
        return new SuccessResponse<>(SuccessCode.GET_USER, userService.validateUser(requestDto), HttpStatus.OK);
    }

    /**
     * <p>
     * To get admin users for an organization.
     * </p>
     *
     * @param requestDTO - request object containing tenantId and search term.
     * @return List(USerDTO) - List of admin users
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
     * To get all mobile users details
     * </p>
     *
     * @return List of UserResponseDTO entity.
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
     * To get all users details by tenantId
     * </p>
     *
     * @return List of UserResponseDTO entity.
     */
    @PostMapping("/users-by-tenant-id")
    public SuccessResponse<UserResponseDTO> getAllUsersByTenantId(@RequestBody SearchRequestDTO request) {
        List<UserResponseDTO> users = userService.getAllUsersByTenantId(request);
        return new SuccessResponse<>(SuccessCode.GET_ALL_USERS,
                users,
                Long.valueOf(users.size()),
                HttpStatus.OK);
    }

        /**
     * <p>
     * To get all super-admin users details
     * </p>
     *
     * @return List of UserSuperAdminDto entity.
     */
    @PostMapping("/super-admin/list")
    public SuccessResponse<UserSuperAdminDto> getSuperAdminUsers(@RequestBody SearchRequestDTO searchRequest) {
        ResponseListDTO<UserSuperAdminDto> response = userService.getSuperAdminUsers(searchRequest);
        return new SuccessResponse<>(SuccessCode.GET_SUPER_ADMIN_USER, response.getData(), response.getTotalCount(), HttpStatus.OK);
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
     * Updates user's Profile
     * </p>
     *
     * @param userRequestDTO
     * @return Success Message
     */
    @PostMapping("/update")
    public SuccessResponse<String> userProfileUpdate(@RequestBody UserRequestDTO userRequestDTO) {
        userService.userProfileUpdate(userRequestDTO);
        return new SuccessResponse<>(SuccessCode.USER_UPDATE, HttpStatus.OK);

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
    public SuccessResponse<String> unlockUser(@RequestBody SearchRequestDTO requestDto) {
        userService.unlockUser(requestDto);
        return new SuccessResponse<>(SuccessCode.USER_UNLOCK, HttpStatus.OK);
    }

    /**
     * <p>
     * Create super admin user details
     * </p>
     *
     * @param usersList
     * @return Success Message
     */
    @PostMapping("/super-admin/create")
    public SuccessResponse<String> createSuperAdminUser(@RequestBody List<UserRequestDTO> usersList) {
        userService.createSuperAdmin(usersList);
        return new SuccessResponse<>(SuccessCode.CREATE_SUPER_ADMIN_USER, HttpStatus.CREATED);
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
     * Endpoint to change a user's password.
     *
     * @param requestDTO A SearchRequestDTO object containing the user's ID, old password, and new password.
     * @return A SuccessResponse indicating the result of the password change operation.
     */
    @PostMapping("/change-password")
    public SuccessResponse<Boolean> changePassword(@RequestBody SearchRequestDTO requestDTO) {
        userService.changeOldToNewPassword(requestDTO);
        return new SuccessResponse<>(SuccessCode.CHANGE_SITE_USER_PASSWORD, HttpStatus.OK);
    }

    /**
     * Endpoint to change other(site) user's password.
     *
     * @param requestDTO A SearchRequestDTO object containing the user's ID and new password.
     * @return A SuccessResponse indicating the result of the password change operation.
     */
    @PostMapping("/change-user-password")
    public SuccessResponse<Boolean> changeSiteUserPassword(@RequestBody SearchRequestDTO requestDTO) {
        userService.changeSiteUserPassword(requestDTO);
        return new SuccessResponse<>(SuccessCode.CHANGE_SITE_USER_PASSWORD, HttpStatus.OK);
    }

    /**
     * <p>
     * Create super admin user details
     * </p>
     *
     * @return Success Message
     */
    @PostMapping("/roles-list")
    public SuccessResponse<Map<String, List<RoleResponseDTO>>> getRolesMeta(@RequestBody SearchRequestDTO request) {
        Map<String, List<RoleResponseDTO>> roles = userService.getRoleGroupes(request);
        return new SuccessResponse<>(SuccessCode.GET_ROLE_GROUP, roles, HttpStatus.OK);
    }

    /**
     * Gets User's villages
     * 
     * @param userId
     * @return List<VillageDTO>
     */
    @PostMapping("/user-villages/{userId}")
    public ResponseEntity<UserResponseDTO> getUserVillages(@PathVariable("userId") Long userId) {
        UserResponseDTO userResponseDTO = modelMapper.map(userService.getUserById(userId), UserResponseDTO.class);
        return new ResponseEntity<UserResponseDTO>(userResponseDTO, HttpStatus.OK);
    }

    /**
     * Validates phone numbe for user.
     * 
     * @param request
     * @return SuccessResponse<Boolean>
     */
    @PostMapping("/validate-phonenumber")
    public SuccessResponse<Boolean> validatePhoneNumberForUser(@RequestBody SearchRequestDTO request) {
        userService.phoneNumberValidation(request);
        return new SuccessResponse<>(SuccessCode.GET_USER, HttpStatus.OK);
    }

    /**
     * Gets a peer supervisors based on tenantId.
     * 
     * @param request
     * @return SuccessResponse<UserResponseDTO>
     */
    @PostMapping("/peer-supervisors")
    public SuccessResponse<UserResponseDTO> getPeerSupervisors(@RequestBody SearchRequestDTO request) {
        return new SuccessResponse<>(SuccessCode.GET_ALL_PEER_SUPERVISORS, userService.getPeerSupervisor(request.getTenantIds()),
                HttpStatus.OK);
    }

    /**
     * Gets a peer supervisors based on tenantId.
     * 
     * @param request
     * @return ResponseEntity<List<UserResponseDTO>>
     */
    @PostMapping("/tenant-peer-supervisors")
    public ResponseEntity<List<UserResponseDTO>> getPeerSupervisorsByTenant(@RequestBody SearchRequestDTO request) {
        return new ResponseEntity<List<UserResponseDTO>>(userService.getPeerSupervisorByTenants(request.getTenantIds()), HttpStatus.OK);
    }

    /**
     * validate peer-supervisors based on tenantId.
     * @param requestDTO
     * @return SuccessResponse<String>
     */
    @PostMapping("/validate-peer-supervisors")
    public SuccessResponse<String> validatePeerSupervisors(@RequestBody SearchRequestDTO requestDTO) {
        userService.validatePeerSupervisors(requestDTO);
        return new SuccessResponse<>(SuccessCode.GET_ALL_PEER_SUPERVISORS, HttpStatus.OK);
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
    @PostMapping(value="/forgot-password/sms/{username}/{appType}", produces = "application/json")
    public SuccessResponse<String> forgotPasswordSmsValidation(
            @PathVariable(FieldConstants.USERNAME) String username, @PathVariable(Constants.APP_TYPE) String appType) {
        Boolean response = userService.forgetPassword(username, appType, Constants.SMS);
        return new SuccessResponse<>(SuccessCode.SEND_SMS, response, HttpStatus.OK);
    }

    /**
     * <p>
     * Redirect to original reset password url from encode short url
     * </p>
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
}
