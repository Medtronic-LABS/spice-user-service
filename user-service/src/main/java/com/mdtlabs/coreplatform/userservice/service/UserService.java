package com.mdtlabs.coreplatform.userservice.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.RoleDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.SiteListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CultureRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PaginateDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserSuperAdminDto;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * <p>
 * This an interface class for user module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface UserService {

    /**
     * <p>
     * This method used to add a new user account.
     * </p>
     *
     * @param user - user to be added
     * @return User - user entity
     */
    User addUser(User user);

    /**
     * <p>
     * This method used to update a user account details.
     * </p>
     *
     * @param user - user to be updated
     * @return User - user entity
     */
    User updateUser(User user);

    /**
     * <p>
     * This method used to inactive a user account using id.
     * </p>
     *
     * @param userId - user id to be deleted
     * @return boolean - state of deleted user as true or false
     */
    boolean deleteUserById(long userId);

    /**
     * This method is used to get user with respect to id.
     *
     * @param userId - user id
     * @return User - user entity
     */
    User getUserById(long userId);

    /**
     * This method is used to get user details with respect to id.
     *
     * @param userId - user id
     * @return User - user entity
     */
    User getUserDetailsById(long userId);

    /**
     * <p>
     * This method will retrieve user based on user name. Used for spring security
     * authentication.
     * </p>
     *
     * @param username - user name of user
     * @return User - user entity
     */
    User getUserByUsername(String username);

    /**
     * <p>
     * This method is used to reset or update password.
     * </p>
     *
     * @param email - Email id of the user.
     * @param user - User entity.
     * @param isFromCreation - Is the user from creation.
     * @param appType - Application type.
     * @return boolean 
     */
    Boolean forgotPassword(String email, User user, boolean isFromCreation, String appType);

    /**
     * <p>
     * Get total soze of tenant.
     * </p>
     *
     * @return int - count of total tenant
     */
    int getTotalSize();

    /**
     * <p>
     * Get all users within specific organization.
     * </p>
     *
     * @param pageNumber - page number of the table
     * @return List(User) - list of user entity
     */
    List<User> getUsers(int pageNumber);

    /**
     * This method is used to clear the api role permission map.
     * 
     */
    void clearApiPermissions();

    /**
     * <p>
     * Get all users in the list of organizations.
     * </p>
     *
     * @param tenantIds - list of organization ids.
     * @return List of users.
     */
    List<UserOrganizationDTO> getUsersByTenantIds(List<Long> tenantIds);

    /**
     * <p>
     * Updates organization user.
     * </p>
     *
     * @param user - user details
     * @return User - User entity
     */
    User updateOrganizationUser(User user, boolean isSiteUser, boolean isRedRisk);

    /**
     * <p>
     * Deletes an organization User.
     * </p>
     *
     * @param requestDto - request data with user id and tenantId.
     * @return Boolean
     */
    Boolean deleteOrganizationUser(CommonRequestDTO requestDto);

    /**
     * <p>
     * Validates a list of users.
     * </p>
     *
     * @param parentOrganizationId - parent organizationId
     * @param requestUsers         - List of Users to be validated
     * @return List(User) - List of User entities
     */
    void validateUsers(List<String> requestUsers);

    /**
     * <p>
     * Get User Details Based on searchTerm
     * </p>
     *
     * @param tenantId   - tenantId of the user
     * @param searchTerm - searchTerm
     * @return List(User) - List of User entities
     */
    List<User> getUserBySearchTermAndTenantId(Long tenantId, String searchTerm);

    /**
     * <p>
     * Validates a user by its user name and return it if exists.
     * </p>
     *
     * @param email user name
     * @return User entity.
     */
    UserListDTO validateUser(RequestDTO requestDto);

    /**
     * <p>
     * Lists super admin users
     * </p>
     *
     * @return List of UserSuperAdminDto Entity
     */
    public Map<String, Object> getSuperAdminUsers(PaginateDTO searchRequest);

    /**
     * <p>
     * Removes super admin role for a user
     * </p>
     *
     * @param id
     */
    public void removeSuperAdmin(Long id);

    /**
     * <p>
     * Updates super admin user details
     * </p>
     *
     * @param userDto
     */
    public void updateSuperAdmin(UserSuperAdminDto userDto);

    /**
     * <p>
     * To get a super admin user details
     * </p>
     *
     * @param id
     * @return UserSuperAdminDto entity
     */
    public UserSuperAdminDto getSuperAdminById(Long id);

    /**
     * <p>
     * To activate or deactivate users based on tenantIds.
     * </p>
     *
     * @param tenantIds - list of tenantIds
     * @param isActive  - isActive status
     * @return Boolean - response of user updated status
     */
    Boolean activateDeactivateUser(List<Long> tenantIds, boolean isActive);

    /**
     * <p>
     * To get admin users for an organization.
     * </p>
     *
     * @param requestDTO - request object containing tenantId and search term.
     * @return List(USerDTO) - List of admin users
     */
    ResponseListDTO<UserListDTO> searchUser(SearchRequestDTO requestDTO);

    /**
     * <p>
     * Gets a list of users by ids
     * </p>
     *
     * @param ids
     * @return list of user
     */
    public Map<Long, User> getUserByIds(Set<Long> ids);

    /**
     * <p>
     * Gets a list of users by role name
     * </p>
     *
     * @param ids
     * @return list of user
     */
    public List<User> getUserByRoleName(String roleName);

    /**
     * <p>
     * To verify if an user's password was reset or not.
     * </p>
     *
     * @param token - forgetPassword token of an user.
     * @return Boolean - True or false based on the result
     */
    public Map<String, Object> verifySetPassword(String token);

    /**
     * <p>
     * To unlock an blocked user.
     * </p>
     *
     * @param requestDto - request data containing user Id.
     * @return Boolean - true or false.
     */
    public Boolean unlockUser(CommonRequestDTO requestDto);

    /**
     * <p>
     * To get the locked users when they are blocked
     * </p>
     *
     * @param requestObject - request object containing tenantId and search term.
     * @return List(UserOrganizationDTO) - List of locked users
     */
    Map<String, Object> getLockedUsers(RequestDTO requestObject);

    /**
     * <p>
     * To update site users password based on user id.
     * </p>
     *
     * @param userId      - User id.
     * @param newPassword - New password to be update.
     * @return Success message
     */
    void changeSiteUserPassword(Long userId, String newPassword);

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
     * Sets password for user with forgetPassword token.
     * </p>
     *
     * @param token    - forget password token
     * @param userInfo - Request with new password.
     * @return Map(String, Object) - Password update Status.
     */
    public Map<String, Object> setUserPassword(String token, Map<String, String> userInfo);
   
    /**
     * <p>
     * To create a super admin user.
     * </p>
     *
     * @param usersList - List of users
     */
    void createSuperAdmin(List<User> usersList);
    
    /**
     * <p>
     * To add new users.
     * </p>
     * @param users - List of users to add
     * @param newUsernames - List of new users
     */
    public void addUsers(List<User> users, List<String> newUsernames);

    
    /**
     * <p>
     * To get the users based on role.
     * </p>
     *
     * @param requestObject - request object containing tenantId and search term.
     * @return List(UserOrganizationDTO) - List of users
     */
    public List<User> getUserListByRole(CommonRequestDTO requestDTO);
    
    /**
     * <p>
     * This method used to update culture for user.
     * </p>
     *
     * @param requestDTO
     */
    public void updateCulture(CultureRequestDTO requestDTO);
    
    /**
     * <p>
     * Update red risk value for an user.
     * </p>
     * 
     * @param existingUser - Existng user
     * @param isRedRisk - red risk value
     */
    public void redRiskUserUpdate(User existingUser, boolean isRedRisk);

    /**
     * <p>
     * Get list of role details based on userId.
     * </p>
     *
     * @param userId userId of the user.
     * @return List of role information as {@link RoleDTO}.
     * @author Vishweaswaran M.
     */
    List<RoleDTO> getUserRolesByUserId(Long userId);

    /**
     * <p>
     * Get list of user details based on countryId.
     * </p>
     *
     * @param requestDTO {@link CfrRequestDTO} contains the request parameters like countryId, etc.
     * @return Map of {@link UserDTO} list with count.
     * @author Vishwaeaswaran M.
     */
    Map<String, Object> getUserList(CfrRequestDTO requestDTO);

    /**
     * <p>
     * Get list of site details based on userId.
     * </p>
     *
     * @param requestDTO {@link CfrRequestDTO} contains the request parameters like userId.
     * @return List of {@link SiteListDTO}.
     * @author Vishwaeaswaran M.
     */
    List<SiteListDTO> getSiteList(CfrRequestDTO requestDTO);

    /**
     * <p>
     * Assign an EMR role to a user based on userId.
     * </p>
     *
     * @param requestDTO {@link CfrRequestDTO} contains the request parameters like userId.
     * @author Vishwaeaswaran M.
     */
    void assignRole(CfrRequestDTO requestDTO);

    /**
     * <p>
     * To change admin user password
     * </p>
     *
     * @param requestObject - request object containing new and old passwords.
     */
    void changeAdminPassword(RequestDTO requestObject);
}
