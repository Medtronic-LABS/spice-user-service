package com.mdtlabs.coreplatform.userservice.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PaginateDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserSuperAdminDto;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.entity.UserToken;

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
     * This method is used to update user with new password.
     * </p>
     *
     * @param token    - authorization token of logged in user
     * @param password - password to be updated
     * @return Boolean - status of update as true or false
     */
    Boolean updatePassword(String token, String password);

    /**
     * This method is used to reset or update password.
     *
     * @param email          - email of the user
     * @param isFromCreation - form availablity as true or false
     * @return boolean - status of password reset or update as true or false
     */
    Boolean forgotPassword(String email, boolean isFromCreation);

    /**
     * This method is used to update user token.
     *
     * @param id       - user id
     * @param userInfo - token information in map
     * @return int - response of token update
     */
    UserToken createUserToken(long id, Map<String, String> userInfo);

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
     * <p>
     * To check login limit exceeds or not.
     * </p>
     *
     * @param username - user name of user
     * @return Boolean - true or false on login limit exceed state
     */
    boolean loginLimitExceed(String username);

    /**
     * <p>
     * To check reset password limit exceeds or not.
     * </p>
     *
     * @param username - user name of user
     * @return Boolean - true or false of reset password limit exceed state
     */
    boolean isResetPasswordLimitExceed(String username);

    /**
     * This method is used to clear the api role permission map.
     * 
     */
    void clearApiPermissions();

    /**
     * <p>
     * Add the user in organizations.
     * </p>
     *
     * @param users      - list of users
     * @param roles      - list of roles
     * @param isSiteUser - boolean
     * @return List(User) - list of users
     */
    List<User> addOrganizationUsers(List<User> users, List<String> roles, boolean isSiteUser);

    /**
     * <p>
     * Get all users in the list of organizations.
     * </p>
     *
     * @param tenantIds - list of organization ids.
     * @return List of users.
     */
    List<User> getUsersByTenantIds(List<Long> tenantIds);

    /**
     * <p>
     * Check the forget password limit is exceed or not.
     * </p>
     *
     * @param username       - username
     * @param isFromCreation - From user creation
     * @return True or False
     */
    Boolean isForgetPasswordLimitExceed(String username, boolean isFromCreation);

    /**
     * Updates organization user.
     *
     * @param user - user details
     * @return User - User entity
     * @author Niraimathi S
     */
    User updateOrganizationUser(User user, boolean isSiteUser, boolean isRedRisk);

    /**
     * Deletes an organization User.
     *
     * @param requestDto - request data with user id and tenantId.
     * @return Boolean
     * @author Niraimathi S
     */
    Boolean deleteOrganizationUser(CommonRequestDTO requestDto);

    /**
     * Validates a list of users.
     *
     * @param parentOrganizationId - parent organizationId
     * @param requestUsers         - List of Users to be validated
     * @return List(User) - List of User entities
     * @author Niraimathi S
     */
    List<User> validateUsers(Long parentOrganizationId, List<User> requestUsers);

    /**
     * Get User Details Based on searchTerm
     *
     * @param tenantId   - tenantId of the user
     * @param searchTerm - searchTerm
     * @return List(User) - List of User entities
     * @author Nandhakumar Karthikeyan
     */
    List<User> getUserBySearchTermAndTenantId(Long tenantId, String searchTerm);

    /**
     * Validates a user by its username and return it if exists.
     * 
     * @param email username
     * @return User entity.
     */
    UserDTO validateUser(Map<String, String> email);

    /**
     * Lists super admin users
     * 
     * @return List of UserSuperAdminDto Entity
     */
    public Map<String, Object> getSuperAdminUsers(PaginateDTO searchRequest);

    /**
     * Removes super admin role for a user
     * 
     * @param id
     */
    public void removeSuperAdmin(Long id);

    /**
     * Updates super admin user details
     * 
     * @param userDto
     */
    public void updateSuperAdmin(UserSuperAdminDto userDto);

    /**
     * To get a super admin user details
     * 
     * @param id
     * @return
     */
    public UserSuperAdminDto getSuperAdminById(Long id);

    /**
     * To activate or deactivate users based on tenantIds.
     * 
     * @param tenantIds - list of tenantIds
     * @param isActive  - isActive status
     * @return Boolean - response of user updated status
     */
    Boolean activateDeactivateUser(List<Long> tenantIds, boolean isActive);

    /**
     * To get admin users for an organization.
     * 
     * @param requestDTO - request object containing tenantId and search term.
     * @return List(USerDTO) - List of admin users
     * @author Niraimathi S
     */
    Map<String, Object> searchUser(SearchRequestDTO requestDTO);

    /**
     * Gets a list of users by ids
     * 
     * @param ids
     * @return list of user
     */
    public List<User> getUserByIds(Set<Long> ids);

    /**
     * Gets a list of users by rolename
     * 
     * @param ids
     * @return list of user
     */
    public List<User> getUserByRoleName(String roleName);

    /**
     * To verify if an user's password was reset or not.
     * 
     * @param token - forgetPassword token of an user.
     * @return Boolean - True or false based on the result
     * @author Niraimathi S
     */
    public Map<String, Object> verifySetPassword(String token);

    /**
     * To unlock an blocked user.
     * 
     * @param requestDto - request data containing user Id.
     * @return Boolean - true or false.
     * @author Niraimathi S
     */
    public Boolean unlockUser(CommonRequestDTO requestDto);

    /**
     * To get the locked users when they are blocked
     * 
     * @param requestObject - request object containing tenantId and search term.
     * @return List(UserOrganizationDTO) - List of locked users
     * @author arunkarthik
     */
    Map<String, Object> getLockedUsers(RequestDTO requestObject);

    /**
     * To update site users password based on user id.
     * 
     * @param userId      - User id.
     * @param newPassword - New password to be update.
     * @return Success message
     * @author Gopinath R
     */
    void changeSiteUserPassword(Long userId, String newPassword);

    /**
     * To reset password for an user using reset password link.
     * 
     * @param token    - forget password token
     * @param userInfo - user information containing new password
     * @return Map(String, Object) - Password update Status.
     * @author Niraimathi S
     */
    public Map<String, Object> resetUserPassword(String token, Map<String, String> userInfo);

    /**
     * Sets password for user with forgetPassword token.
     * 
     * @param token    - forget password token
     * @param userInfo - Request with new password.
     * @return Map(String, Object) - Password update Status.
     * @author Niraimathi S
     */
    public Map<String, Object> setUserPassword(String token, Map<String, String> userInfo);

    /**
     * To create a super admin user
     * 
     * @param usersList
     */
    void createSuperAdmin(List<User> usersList);

}
