package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;
import java.util.Map;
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
import com.mdtlabs.coreplatform.common.model.entity.Role;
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
    
    public static final String SEARCH_TERM_CHECK = "AND (:searchTerm is null or lower(user.username) "
        + "LIKE CONCAT('%',lower(:searchTerm),'%')) ";

    public static final String GET_ALL_USERS = "select user from User as user where user.isActive =:status";

	public static final String GET_USER_BY_ID = "select user from User as user where"
		+ " user.id =:userId and user.isActive =:status and user.isDeleted=false";

	public static final String GET_USER_DETAILS_BY_ID = "select user from User as user where"
			+ " user.id =:userId";
	
	public static final String GET_USER_BY_USERNAME = "select user from User as user "
		+ "where user.username =:username and user.isActive =:status and user.isDeleted=false";
	
	public static final String GET_USERS_BY_TENANT_IDS = "select user from User user "
		+ "join user.organizations as org where org.id in (:tenantIds) AND user.isDeleted=false"
		+ " and user.isActive=:isActive";
	
	public static final String GET_USER_BY_SEARCHTERM_AND_TENANTID = "select user from User as user "
		+ "join user.organizations as org where org.id=:tenantId AND user.isDeleted=false "
		+ "AND ((:searchTerm is null or lower(user.firstName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
		+ "OR (:searchTerm is null or lower(user.lastName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
		+ "OR (:searchTerm is null or lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')))";

	public static final String GET_USERS_BY_ROLE_ID = "Select user from User user join user.roles as "
        + "role where role.id = :roleId AND user.isDeleted=false";

	public static final String SEARCH_USERS = "select distinct user from User user "
		+ "join user.organizations as org where org.id in (:tenantIds) AND user.isDeleted=false and "
		+ "user.isActive=true AND ((:searchTerm is null or lower(user.firstName) LIKE"
		+ " CONCAT('%',lower(:searchTerm),'%')) OR (:searchTerm is null or lower(user.lastName) LIKE "
		+ "CONCAT('%',lower(:searchTerm),'%')) OR (:searchTerm is null or lower(user.username) LIKE "
		+ "CONCAT('%',lower(:searchTerm),'%'))) AND org.formName=:type";

	public static final String GET_USERS_BY_ROLENAME = "select user from User as user join user.roles "
        + "as role where role.name=:roleName and user.isActive=true";

    public static final String GET_LOCKED_USERS = "select distinct user from User user join user.organizations "
        + "as org where org.id in (:tenantIds)  AND user.isBlocked = true AND user.isDeleted = false "
        + SEARCH_TERM_CHECK;

    public static final String GET_BLOCKED_USERS = "select user from User user where user.isBlocked = true"
        + " AND user.isDeleted = false "
        + SEARCH_TERM_CHECK;

    public static final String GET_LOCKED_USERS_COUNT = "select distinct count(user.id) from User user join "
        + "user.organizations as org where org.id in (:tenantIds)  AND user.isBlocked = true AND "
        + "user.isDeleted = false "
        + SEARCH_TERM_CHECK;

    public static final String GET_BLOCKED_USERS_COUNT = "select count(user.id) from User user where "
        + "user.isBlocked = true AND user.isDeleted = false "
        + SEARCH_TERM_CHECK;
	
	public static final String SEARCH_SUPER_ADMIN_USERS = "select user from User as user join user.roles as role"
		+ " WHERE role.id=:roleId AND user.isActive=true AND user.isDeleted=false "
		+ " AND ((:searchTerm is null) or (lower(user.firstName) LIKE CONCAT('%',lower(:searchTerm),'%') "
		+ " OR (lower(user.lastName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
		+ " OR (lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')))) ";

    public static final String SEARCH_SUPER_ADMIN_USERS_COUNT = "select count(user.id) from User as user join "
        + " user.roles as role WHERE role.id=:roleId AND user.isActive=true"
        + " AND ((:searchTerm is null) OR ((lower(user.firstName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
        + " OR (lower(user.lastName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
        + " OR (lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')))) " + SEARCH_TERM_CHECK;

    public static final String GET_USERS_BY_ROLE_IDS = "Select user from User user join user.roles as role "
        + "join user.organizations as org where org.id=:tenantId AND (:searchTerm is null or lower(user.username) "
        + "LIKE CONCAT('%',lower(:searchTerm),'%')) AND role.id in :roleIds AND user.isDeleted=false";

	String GET_ROLES_BY_USER_ID = "select u.roles from User u where u.id = :userId";

	String GET_USERS = "select u as user, "
			+ "o.formName as applicationName, o.name as orgName, o.parentOrganizationId as parentOrganization from "
			+ "User u left outer join Organization o on u.tenantId=o.id where "
			+ "u.country.id = :countryId and u.isDeleted = false and u.isActive = true and u.tenantId is not null and "
			+ "(:searchTerm is null or u.username LIKE CONCAT('%',:searchTerm,'%')) ";

	String GET_SITE_LIST_BY_USER_ID = "select s.\"name\", s.tenant_id as tenantId, s.id, "
			+ "(select r.\"name\" from user_organization uo, \"user\" u1, user_role ur, \"role\" r "
			+ "where u1.id = uo.user_id and u1.id = ur.user_id and ur.role_id = r.id and u1.id = u.id "
			+ "and uo.organization_id = s.tenant_id and r.\"name\" = 'EMR_SITE_ADMIN') is not null as isAssigned, "
			+ "s.tenant_id = u.tenant_id as isDefault from  \"user\" u, site s where  u.id = :userId "
			+ "and s.operating_unit_id = (select site.operating_unit_id from site where site.tenant_id = u.tenant_id) "
			+ "and u.is_deleted = false and s.is_deleted = false and s.is_active = true order by s.\"name\"";

	String GET_USER_AND_ORGANIZATION_BY_USER_ID = "select u as user, o.formName as applicationName from User u left "
			+ "outer join Organization o on u.tenantId=o.id where u.id = :userId and u.isDeleted = false ";

	/**
	 * <p>
	 * This method is used to get user with respect to id.
	 * </p>
	 *
	 * @param userId - id of the user
	 * @param status - active status of user
	 * @return User - user entity
	 */
	@Query(value = GET_USER_BY_ID)
    public User getUserById(@Param(Constants.USER_ID_PARAM) long userId, @Param(FieldConstants.STATUS) Boolean status);

	/**
	 * <p>
	 * This method is used to get user with respect to id.
	 * </p>
	 *
	 * @param userId - id of the user
	 * @return User - user entity
	 */
	@Query(value = GET_USER_DETAILS_BY_ID)
	public User getUserDetailsById(@Param(Constants.USER_ID_PARAM) long userId);

	/**
	 * <p>
	 * This method is used to get user with respect to user name.
	 * </p>
	 *
	 * @param username - user name of user
	 * @param status   - active status of the user
	 * @return User - user entity
	 */
	@Query(value = GET_USER_BY_USERNAME)
	public User getUserByUsername(@Param(FieldConstants.USERNAME) String username,
		@Param(FieldConstants.STATUS) Boolean status);

	/**
	 * <p>
	 * This method is used to get users within an organization.
	 * </p>
	 *
	 * @param status   - active status of the user
	 * @param pageable - pageable object
	 * @return Page(User) - pageable user entity
	 */
	@Query(value = GET_ALL_USERS)
	Page<User> getUsers(@Param(FieldConstants.STATUS) Boolean status, Pageable pageable);

	/**
	 * <p>
	 * This method is used to get users within organization.
	 * </p>
	 *
	 * @param status - active status of the user
	 * @return List(User) - list of user entity
	 */
	@Query(value = GET_ALL_USERS)
	List<User> getUsers(@Param(FieldConstants.STATUS) Boolean status);

	/**
	 * <p>
	 * This method is used to find user by user name.
	 * </p>
	 *
	 * @param newUserEmails - list of new user email's
	 * @return List(User) - list of users
	 */
	public List<User> findByUsernameInAndIsDeletedFalse(List<String> newUserEmails);

	/**
	 * <p>
	 * This method is used to find users by tenant id's.
	 * </p>
	 *
	 * @param tenantIds - tenant id's
	 * @return List(User) - list of users
	 */
	@Query(value = GET_USERS_BY_TENANT_IDS)
    public List<User> findUsersByTenantIds(@Param(Constants.TENANT_IDS) List<Long> tenantIds,
        @Param(Constants.IS_ACTIVE) boolean isActive);

	/**
	 * <p>
	 * Finds user by its Id and tenantId.
	 * </p>
	 *
	 * @param id       - user id
	 * @param tenantId - tenant Id
	 * @return user - User entity
	 */
	public User findByIdAndTenantIdAndIsActiveTrue(Long id, Long tenantId);

	/**
	 * <p>
	 * Finds user by its Id and isActive fields.
	 * </p>
	 *
	 * @param userId - user Id
	 * @return User - user Entity.
	 */
	public User findByIdAndIsActiveTrue(Long userId);

	/**
	 * <p>
	 * Validates a user by its user name and return it if exists.
	 * </p>
	 *
	 * @param email user name
	 * @return User entity.
	 */
	public User findByUsernameIgnoreCaseAndIsDeletedFalse(String email);

	/**
	 * <p>
	 * Find user using searchTerm and tenantId.
	 * </p>
	 *
	 * @param searchTerm
	 * @param tenantId
	 * @return List<User> list of entity
	 */
	@Query(value = GET_USER_BY_SEARCHTERM_AND_TENANTID)
	public List<User> findUserBySerchTermAndTenantId(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
			@Param(Constants.TENANT_PARAMETER_NAME) Long tenantId);

	/**
	 * <p>
	 * This method is used to find users by tenant id's, user name, first name or
	 * last name.
	 * </p>
	 *
	 * @param tenantIds - tenant IDs
	 * @return List(User) - list of users
	 */
	@Query(value = SEARCH_USERS)
	public Page<User> searchUsersByTenantIds(@Param(Constants.TENANT_IDS) List<Long> tenantIds,
		@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, @Param(Constants.TYPE) String userType,
		Pageable pageable);

	/**
     * <p>
     * Find user by id's.
     * </p>
     *
     * @param ids - user IDs
     * @return List(User) list of entity
     */
	public List<User> findByIdIn(Set<Long> ids);

	/**
	 * <p>
	 * Find user using searchTerm and tenantId.
	 * </p>
	 *
	 * @param searchTerm
	 * @param tenantId
	 * @return List<User> list of entity
	 */
	@Query(value = GET_USERS_BY_ROLENAME)
	public List<User> getUsersByRoleName(@Param(Constants.ROLE_NAME_CLAIM) String roleName);

	/**
	 * <p>
	 * To get user based on forget password token.
	 * </p>
	 *
	 * @param token - forget Password token
	 * @return User - user Entity
	 */
	public User findByForgetPasswordToken(String token);

	/**
	 * <p>
	 * To find user based on user Id and isDeleted field.
	 * </p>
	 *
	 * @param id
	 * @return User - user entity
	 */
	public User findByIdAndIsDeletedFalse(Long id);

	/**
	 * <p>
	 * Gets locked users by getting blocked users
	 * </p>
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
	 * <p>
	 * Gets locked users by getting blocked users when tenantId is Null
	 * </p>
	 *
	 * @param tenantIds  - list of tenantIds
	 * @param searchTerm - searchTerm
	 * @param pageable   - pageable object
	 * @return list of users
	 */
	@Query(value = GET_BLOCKED_USERS)
	public List<User> getBlockedUsers(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, Pageable pageable);

	/**
	 * <p>
	 * Gets locked users count by getting blocked users
	 * </p>
	 *
	 * @param tenantIds  - list of tenantIds
	 * @param searchTerm - searchTerm
	 * @return Integer - count of User
	 */
	@Query(value = GET_LOCKED_USERS_COUNT)
	public Integer getLockedUsersCount(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
		@Param(Constants.TENANT_IDS) List<Long> tenantIds);

	/**
	 * <p>
	 * Gets locked users count by getting blocked users when tenantId is Null
	 * </p>
	 *
	 * @param tenantIds  - list of tenantIds
	 * @param searchTerm - searchTerm
	 * @return Integer - count of User
	 */
	@Query(value = GET_BLOCKED_USERS_COUNT)
	public Integer getBlockedUsersCount(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm);

	/**
	 * <p>
	 * Search super admin users with search term.
	 * </p>
	 *
	 * @param id
	 * @param searchTerm
	 * @return List<User> list of entity
	 */
	@Query(value = SEARCH_SUPER_ADMIN_USERS)
    public List<User> searchSuperAdminUsers(@Param(Constants.ROLE_ID_CLAIM) Long roleId,
        @Param("searchTerm") String searchTerm);

    /**
     * <p>
     * Get super admin users count based on search term.
     * </p>
     *
     * @param roleId
     * @param searchTerm
     * @return List<User> list of entity
     */
    @Query(value = SEARCH_SUPER_ADMIN_USERS_COUNT)
    public int searchSuperAdminUsersCount(@Param(Constants.ROLE_ID_CLAIM) Long roleId,
        @Param("searchTerm") String searchTerm);

    /**
     * <p>
     * Search super admin users with search term with pagination.
     * </p>
     *
     * @param roleIds
     * @param searchTerm
     * @param pageable
     * @return List<User> list of entity
     */
    @Query(value = SEARCH_SUPER_ADMIN_USERS)
    public Page<User> searchSuperAdminUsersWithPagination(@Param(Constants.ROLE_ID_CLAIM) Long roleId,
        @Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * <p>
     * Get users based on role id's.
     * </p>
     *
     * @param roleIds
     * @param tenantId
     * @return List<User> list of entity
     */
	@Query(value = GET_USERS_BY_ROLE_IDS)
    public List<User> findUsersByRoleIdS(@Param("roleIds") List<Long> roleIds, @Param("tenantId") Long tenantId,
        @Param("searchTerm") String searchTerm);

	/**
	 * <p>
	 * Get user's set of roles by userId.
	 * </p>
	 *
	 * @param userId userId of the user.
	 * @return Set of {@link Role}.
	 * @author Vishwaeaswaran M.
	 */
	@Query(value = GET_ROLES_BY_USER_ID)
	Set<Role> findRolesById(@Param("userId") Long userId);

	/**
	 * <p>
	 * Find list of users based on the countryId and search term.
	 * </p>
	 *
	 * @param countryId countryId of the user.
	 * @param searchTerm search term of the user.
	 * @param pageable pageable of the user.
	 * @return List of users.
	 * @author Vishwaeaswaran M.
	 */
	@Query(value = GET_USERS)
	Page<Map<String, Object>> findUsers(@Param("countryId") Long countryId, @Param("searchTerm") String searchTerm,
			Pageable pageable);

	/**
	 * <p>
	 * Get list of sites based on the userId.
	 * </p>
	 *
	 * @param userId userId of the user.
	 * @return List of sites.
	 * @author Vishwaeaswaran M.
	 */
	@Query(value = GET_SITE_LIST_BY_USER_ID, nativeQuery = true)
	List<Map<String, Object>> findSiteListByUserId(@Param("userId") Long userId);

	/**
	 * <p>
	 * Get the user based on the userId and is deleted false.
	 * </p>
	 *
	 * @param id ID of the user.
	 * @return {@link User} entity.
	 * @author Vishwaeaswaran M.
	 */
	@Query(value = GET_USER_AND_ORGANIZATION_BY_USER_ID)
	Map<String, Object> findUserAndOrganizationByUserId(@Param("userId") Long id);
}
