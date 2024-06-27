package com.mdtlabs.coreplatform.userservice.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResponseListDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserSuperAdminDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.VillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/**
 * <p>
 * This an interface class for role module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface UserService {

    /**
     * Creates a user
     *
     * @param user
     * @return User
     */
    User createUser(User user, boolean isValidate);

    /**
     * creates a token for forgetpassword
     *
     * @param username
     * @param appType
     * @return Boolean
     */
    Boolean forgetPassword(String username, String appType, String type);

    /**
     * Changes the password of a site user.
     *
     * @param requestDTO A SearchRequestDTO object containing the user's ID, old password, and new password.
     * @return Boolean indicating the success of the password change operation.
     */
    void changeSiteUserPassword(SearchRequestDTO requestDTO);

    /**
     * Updates the password
     *
     * @param token
     * @param userInfo
     * @return Boolean
     */
    Boolean updatePassword(String token, Map<String, String> userInfo);

    /**
     * Verifies jwt token.
     *
     * @param token
     * @return User
     */
    User verifyJwtToken(String token);

    /**
     * Validates list of users
     *
     * @param users List<UserRequestDTO>
     */
    void validateUsers(List<UserRequestDTO> users);

    /**
     * Creates a list of users
     *
     * @param users
     * @param existingIds
     */
    List<User> createUsers(List<User> users, List<Long> existingIds);

    /**
     * Creates a list of users
     *
     * @param users
     */
    List<User> createUsers(List<User> users);

    /**
     * Updates a list of users
     *
     * @param users
     */
    List<User> saveAllUsers(List<User> users);

    /**
     * Update user
     *
     * @param user
     */
    User saveUser(User user);

    /**
     * Update user
     *
     * @param villageIds List of villageIds
     */
    List<User> getUserByVillageIds(Set<Long> villageIds, Long userId);

    /**
     * Adds organization in User
     *
     * @param linkedSupervisorIds
     * @param organization
     */
    void addOrganizationForUsers(List<Long> linkedSupervisorIds, Organization organization);

    /**
     * Gets Users by ids
     *
     * @param ids
     * @return List<User>
     */
    List<User> getUsersByIds(List<Long> ids);

    /**
     * Gets Users by id
     *
     * @param id
     * @return User
     */
    User getUserById(Long id);

    /**
     * Updates User
     *
     * @param request
     * @return UserResponseDTO
     */
    User updateOrganizationUser(UserRequestDTO request);


    /**
     * Update the User's Profile
     *
     * @param request
     * @return User
     */
    User userProfileUpdate(UserRequestDTO request);


        /**
         * Deletes a User
         *
         * @param request
         * @return UserResponseDTO
         */
    UserResponseDTO deleteOrganizationUser(SearchRequestDTO request);

    /**
     * Gets user ids.
     *
     * @param ids
     * @return Map<Long, User>
     */
    Map<Long, User> getUsersByIdsAsMap(List<Long> ids);

    /**
     *
     * @param request
     * @return
     */
    ResponseListDTO<UserResponseDTO> getUsersByTenants(SearchRequestDTO request);

    /**
     * Removes a super admin by id
     *
     * @param id
     */
    void removeSuperAdmin(Long id);

    /**
     * Updates a super admin
     *
     * @param userDto
     */
    void updateSuperAdmin(UserSuperAdminDto userDto);

    /**
     * Validates user
     *
     * @param requestData
     * @return
     */
    UserResponseDTO validateUser(SearchRequestDTO requestData);

    /**
     * Gets a super admin list
     * 
     * @param searchRequest
     * @return ResponseListDTO<UserSuperAdminDto>
     */
    ResponseListDTO<UserSuperAdminDto> getSuperAdminUsers(SearchRequestDTO searchRequest);

    /**
     * Unlocks the user.
     * 
     * @param request
     * @return
     */
    Boolean unlockUser(SearchRequestDTO request);

    /**
     * Creates a super admin.
     * 
     * @param usersList
     */
    void createSuperAdmin(List<UserRequestDTO> usersList);

    /**
     * Gets roles meta
     *
     * @return
     */
    Map<String, List<RoleResponseDTO>> getRoleGroupes(SearchRequestDTO request);

    /**
     * Gets a user details
     *
     * @param userId
     * @return
     */
    UserResponseDTO getUserDetails(Long userId);

    /**
     * <p>
     * To reset password for an user using reset password link.
     * </p>
     *
     * @param token    - forget password token
     * @param userInfo - user information containing new password
     * @return Map(String, Object) - Password update Status.
     */
    public Map<String, Object> resetUserPassword(String token, Map<String, String> userInfo);

    /**
     * <p>
     * To change old password to new password.
     * </p>
     *
     * @param requestDTO A SearchRequestDTO object containing the user's ID, old password, and new password.
     */
    void changeOldToNewPassword(SearchRequestDTO requestDTO);


    /**
     * Gets a user village details
     *
     * @param userId
     * @return List<VillageDTO>
     */
    List<VillageDTO> getUserVillages(Long userId);

    /**
     * Validates the phone number already present for user.
     * 
     * @param request
     */
    void phoneNumberValidation(SearchRequestDTO request);

    /**
     * Gets a peer supervisor based on tenantId.
     * 
     * @param tenantId
     * @return List<UserResponseDTO>
     */
    List<UserResponseDTO> getPeerSupervisor(List<Long> tenantId);

    /**
     * Gets a peer supervisor for list of tenants
     * 
     * @param tenantIds
     * @return List<UserResponseDTO>
     */
    List<UserResponseDTO> getPeerSupervisorByTenants(List<Long> tenantIds);

    /**
     * Fetches all mobile users from the database.
     * It maps the User entity to UserResponseDTO and returns a list of UserResponseDTO.
     *
     * @return List<UserResponseDTO> - Returns a list of UserResponseDTO representing all mobile users.
     */
    List<UserResponseDTO> getAllMobileUsers();

    /**
     * Fetches all users from the database that belong to the specified tenant.
     * It maps the User entity to UserResponseDTO and returns a list of UserResponseDTO.
     *
     * @param  requestDTO The DTO that contains the ID of the tenant to filter users by.
     * @return List<UserResponseDTO> - Returns a list of UserResponseDTO representing all mobile users that belong to the specified tenant.
     */
    List<UserResponseDTO> getAllUsersByTenantId(SearchRequestDTO requestDTO);

    /**
     * Deletes organization users.
     * 
     * @param request
     */
    void deleteOrganizationUsers(SearchRequestDTO request);

    /**
     * Gets user profile.
     * 
     * @return UserResponseDTO
     */
    UserResponseDTO getUserProfile();

    /**
     * Adds organization in User
     *
     * @param linkedSupervisorIds
     * @param organization
     */
    void addPeerSupervisors(List<Long> linkedSupervisorIds, Organization organization);

    /**
     * validate peer-Supervisors based on tenantId.
     *
     * @param request
     */
    void validatePeerSupervisors(SearchRequestDTO request);

    /**
     * Get the original password reset url from redisserver
     * @param url - Contains short url.
     * @return - Returns orignal url from redisserver
     */
    String getPasswordResetUrl(String url);
}
