package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the user module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, PagingAndSortingRepository<User, Long> {

    public static final String GET_ALL_USERS = "select user from User as user where user.isActive =:status";

	public static final String GET_USER_BY_ID = "select user from User as user where"
			+ " user.id =:userId and user.isActive =:status";
	public static final String GET_USER_BY_USERNAME = "select user from User as user "
			+ "where user.username =:username and user.isActive =:status and user.isDeleted=false";
	public static final String GET_USERS_BY_USERNAME_NOT_BY_ID = "select user from User "
			+ "as user where user.isActive =:status and user.username =:username and user.id !=:userId";
	public static final String GET_USERS_BY_TENANT_IDS = "select user from User user "
			+ "join user.organizations as org where org.id in (:tenantIds) AND user.isDeleted=false";
	public static final String GET_USER_BY_SEARCHTERM_AND_TENANTID = "select user from User as user "
			+ "join user.organizations as org where org.id=:tenantId AND user.isDeleted=false "
			+ "AND ((:searchTerm is null or lower(user.firstName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
			+ "OR (:searchTerm is null or lower(user.lastName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
			+ "OR (:searchTerm is null or lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')))";

	public static final String GET_USERS_BY_ROLE_ID = "Select user from User user join user.roles as role where role.id = :roleId AND user.isDeleted=false";

	public static final String SEARCH_USERS = "select distinct user from User user "
			+ "join user.organizations as org where org.id in (:tenantIds) AND user.isDeleted=false and user.isActive=true "
			+ "AND ((:searchTerm is null or lower(user.firstName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
			+ "OR (:searchTerm is null or lower(user.lastName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
			+ "OR (:searchTerm is null or lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%'))) "
			+ "AND org.formName=:type";
	public static final String GET_USERS_COUNT_BY_TENANT_IDS = "select count(user.id) from User user "
			+ "join user.organizations as org where org.id in (:tenantIds) AND user.isDeleted=false AND "
			+ "org.formName=:type";
	public static final String SEARCH_USER_COUNT = "select count(user.id) from User user "
			+ "join user.organizations as org where org.id in (:tenantIds) AND user.isDeleted=false and user.isActive=true "
			+ "AND ((:searchTerm is null or lower(user.firstName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
			+ "OR (:searchTerm is null or lower(user.lastName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
			+ "OR (:searchTerm is null or lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%'))) "
			+ "AND org.formName=:type";

	public static final String GET_USERS_BY_ROLENAME = "select user from User as user join user.roles as role where role.name=:roleName and user.isActive=true";

	public static final String GET_LOCKED_USERS = "select user from User user "
			+ "join user.organizations as org where org.id in (:tenantIds)  AND user.isBlocked = true AND user.isDeleted = false "
			+ "AND (:searchTerm is null or lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')) ";

	public static final String GET_BLOCKED_USERS = "select user from User user where user.isBlocked = true AND user.isDeleted = false "
			+ "AND (:searchTerm is null or lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')) ";

	public static final String GET_LOCKED_USERS_COUNT = "select count(user.id) from User user "
			+ "join user.organizations as org where org.id in (:tenantIds)  AND user.isBlocked = true AND user.isDeleted = false "
			+ "AND (:searchTerm is null or lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')) ";

	public static final String GET_BLOCKED_USERS_COUNT = "select count(user.id) from User user where user.isBlocked = true AND user.isDeleted = false "
			+ "AND (:searchTerm is null or lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')) ";
	public static final String SEARCH_SUPER_ADMIN_USERS = "select user from User as user join user.roles as role"
			+ " WHERE role.id=:roleId AND user.isActive=true"
			+ " AND ((:searchTerm is null) or (lower(user.firstName) LIKE CONCAT('%',lower(:searchTerm),'%') "
			+ " OR (lower(user.lastName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
			+ " OR (lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')))) ";

	public static final String SEARCH_SUPER_ADMIN_USERS_COUNT = "select count(user.id) from User as user join user.roles as role"
			+ " WHERE role.id=:roleId AND user.isActive=true"
			+ " AND ((:searchTerm is null) OR ((lower(user.firstName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
			+ " OR (lower(user.lastName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
			+ " OR (lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')))) "
			+ "AND (:searchTerm is null or lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')) ";

	public static final String GET_USERS_BY_ROLE_IDS = "Select user from User user join user.roles as role join user.organizations as org where org.id=:tenantId AND role.id in :roleIds AND user.isDeleted=false";

	/**
	 * This method is used to get user with respect to id.
	 *
	 * @param userId - id of the user
	 * @param status - active status of user
	 * @return User - user entity
	 */
	@Query(value = GET_USER_BY_ID)

	public User getUserById(@Param(Constants.USER_ID_PARAM) long userId, @Param(FieldConstants.STATUS) Boolean status);

	/**
	 * This method is used to get user with respect to user name.
	 *
	 * @param username - user name of user
	 * @param status   - active status of the user
	 * @return User - user entity
	 */
	@Query(value = GET_USER_BY_USERNAME)
	public User getUserByUsername(@Param(FieldConstants.USERNAME) String username,
			@Param(FieldConstants.STATUS) Boolean status);

	/**
	 * This method is used to get users within an organization.
	 *
	 * @param status   - active status of the user
	 * @param pageable - pageable object
	 * @return Page(User) - pageable user entity
	 */
	@Query(value = GET_ALL_USERS)
	Page<User> getUsers(@Param(FieldConstants.STATUS) Boolean status, Pageable pageable);

	/**
	 * This method is used to get users within organization.
	 *
	 * @param status - active status of the user
	 * @return List(User) - list of user entity
	 */
	@Query(value = GET_ALL_USERS)
	List<User> getUsers(@Param(FieldConstants.STATUS) Boolean status);

	/**
	 * This method is used to find active users.
	 *
	 * @param existingUsersIds - existing user id
	 * @return List(User) - list of user
	 */
	public List<User> findByIsActiveTrueAndIdIn(List<Long> existingUsersIds);

	/**
	 * This method is used to find user by user name.
	 *
	 * @param newUserEmails - list of new user emails
	 * @return List(User) - list of users
	 */
	public List<User> findByUsernameInAndIsDeletedFalse(List<String> newUserEmails);

	/**
	 * This method is used to find users by tenant ids.
	 *
	 * @param tenantIds - tenant ids
	 * @return List(User) - list of users
	 */
	@Query(value = GET_USERS_BY_TENANT_IDS)
	public List<User> findUsersByTenantIds(@Param(Constants.TENANT_IDS) List<Long> tenantIds);

	/**
	 * Finds user by its Id and tenantId.
	 *
	 * @param id       - user id
	 * @param tenantId - tenant Id
	 * @return user - User entity
	 */
	public User findByIdAndTenantIdAndIsActiveTrue(Long id, Long tenantId);

	/**
	 * Finds user by its Id and isActive fields.
	 *
	 * @param userId - user Id
	 * @return User - user Entity.
	 */
	public User findByIdAndIsActiveTrue(Long userId);

	/**
	 * Validates a user by its username and return it if exists.
	 * 
	 * @param email username
	 * @return User entity.
	 */
	public User findByUsernameIgnoreCaseAndIsDeletedFalse(String email);

	/**
	 * Find user using searchTerm and tenantId.
	 *
	 * @param searchTerm
	 * @param tenantId
	 * @return List<User> list of entity
	 * @author Nandhakumar
	 */
	@Query(value = GET_USER_BY_SEARCHTERM_AND_TENANTID)
	public List<User> findUserBySerchTermAndTenantId(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
			@Param(Constants.TENANT_PARAMETER_NAME) Long tenantId);

	/**
	 * This method is used to find users by tenant IDs, username, firstName or
	 * lastName.
	 *
	 * @param tenantIds - tenant IDs
	 * @return List(User) - list of users
	 */
	@Query(value = SEARCH_USERS)
	public List<User> searchUsersByTenantIds(@Param(Constants.TENANT_IDS) List<Long> tenantIds,
			@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, @Param(Constants.TYPE) String userType,
			Pageable pageable);

	@Query(value = GET_USERS_BY_ROLE_ID)
	public List<User> findUsersByRoleId(@Param("roleId") long roleId);

	/**
	 * To find count of users by tenantIds
	 * 
	 * @param tenantIds - List of tenantIds
	 * @return Integer - count of User
	 * @author Niraimathi S
	 */
	@Query(value = GET_USERS_COUNT_BY_TENANT_IDS)
	public Integer countUsersByTenantIds(@Param(Constants.TENANT_IDS) List<Long> tenantIds,
			@Param(Constants.TYPE) String orgType);

	/**
	 * Gets user count by their tenantId and a search term.
	 * 
	 * @param tenantIds  - list of tenantIds
	 * @param searchTerm - searchTerm
	 * @return Integer - count of User
	 * @author Niraimathi S
	 */
	@Query(value = SEARCH_USER_COUNT)
	public Integer getSearchedUserCount(@Param(Constants.TENANT_IDS) List<Long> tenantIds,
			@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, @Param(Constants.TYPE) String orgType);

	/**
	 * Find user by ids
	 *
	 * @param ids
	 * @return List<User> list of entity
	 */
	public List<User> findByIdIn(Set<Long> ids);

	/**
	 * Find user using searchTerm and tenantId.
	 *
	 * @param searchTerm
	 * @param tenantId
	 * @return List<User> list of entity
	 * @author Nandhakumar
	 */
	@Query(value = GET_USERS_BY_ROLENAME)
	public List<User> getUsersByRoleName(@Param("roleName") String roleName);

	/**
	 * To get user based on forget password token.
	 * 
	 * @param token - forget Password token
	 * @return User - user Entity
	 * @author Niraimathi S
	 */
	public User findByForgetPasswordToken(String token);

	/**
	 * To find user based on user Id and isDeleted field.
	 * 
	 * @param id
	 * @return User - user entity
	 * @author Niraimathi S
	 */
	public User findByIdAndIsDeletedFalse(Long id);

	/**
	 * Gets locked users by getting blocked users
	 * 
	 * @param tenantIds  - list of tenantIds
	 * @param searchTerm - searchTerm
	 * @param pageable   - pageable object
	 * @return list of users
	 */
	@Query(value = GET_LOCKED_USERS)
	public List<User> getLockedUsers(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
			@Param(Constants.TENANT_IDS) List<Long> tenantIds, Pageable pageable);

	/**
	 * Gets locked users by getting blocked users when tenantId is Null
	 * 
	 * @param tenantIds  - list of tenantIds
	 * @param searchTerm - searchTerm
	 * @param pageable   - pageable object
	 * @return list of users
	 */
	@Query(value = GET_BLOCKED_USERS)
	public List<User> getBlockedUsers(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, Pageable pageable);

	/**
	 * Gets locked users count by getting blocked users
	 * 
	 * @param tenantIds  - list of tenantIds
	 * @param searchTerm - searchTerm
	 * @return Integer - count of User
	 */
	@Query(value = GET_LOCKED_USERS_COUNT)
	public Integer getLockedUsersCount(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
			@Param(Constants.TENANT_IDS) List<Long> tenantIds);

	/**
	 * Gets locked users count by getting blocked users when tenantId is Null
	 * 
	 * @param tenantIds  - list of tenantIds
	 * @param searchTerm - searchTerm
	 * @return Integer - count of User
	 */
	@Query(value = GET_BLOCKED_USERS_COUNT)
	public Integer getBlockedUsersCount(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm);

	/**
	 * Search super admin users with search term.
	 * 
	 * @param id
	 * @param searchTerm
	 * @return List<User> list of entity
	 */
	@Query(value = SEARCH_SUPER_ADMIN_USERS)
	public List<User> searchSuperAdminUsers(@Param("roleId") Long roleId, @Param("searchTerm") String searchTerm);

    /**
     * Get super admin users count based on search term.

     * 
     * @param roleId
     * @param searchTerm
     * @return List<User> list of entity
     */
    @Query(value = SEARCH_SUPER_ADMIN_USERS_COUNT)
    public int searchSuperAdminUsersCount(@Param("roleId") Long roleId, @Param("searchTerm") String searchTerm);

    /**
     * Search super admin users with search term with pagination.
     * 
     * @param roleIds
     * @param searchTerm
     * @param pageable
     * @return List<User> list of entity
     */
    @Query(value = SEARCH_SUPER_ADMIN_USERS)
    public List<User> searchSuperAdminUsersWithPagination(@Param("roleId") Long roleId,
            @Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Get users based on role ids.
     * 
     * @param roleIds
     * @param tenantId
     * @return List<User> list of entity
     */
	@Query(value = GET_USERS_BY_ROLE_IDS)
	public List<User> findUsersByRoleIdS(@Param("roleIds") List<Long> roleIds, Long tenantId);


}
