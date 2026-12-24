package com.mdtlabs.coreplatform.userservice.repository;

import java.util.Date;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the role module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar
 * @since Aug 26, 2022
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * <p>
     * {@code flushAutomatically = true} is load-bearing: every caller runs this immediately after
     * {@code userRepository.save(user)}, which only enqueues the new {@code user_village} row in
     * Hibernate's action queue. This is a native query, so Hibernate's usual auto-flush-before-JPQL
     * heuristic doesn't apply to it - without an explicit flush, this UPDATE runs against
     * whatever's already committed, matches zero rows, and a caller-supplied backdated
     * {@code effective_from} silently falls back to the column's own {@code DEFAULT
     * CURRENT_TIMESTAMP} instead of being applied. {@code clearAutomatically} is deliberately NOT
     * set: several callers (e.g. {@code activateAdmin}) keep using the same managed {@code User}
     * afterward, including touching its lazy associations, and clearing the persistence context
     * would detach it.
     * </p>
     */
    @Modifying(flushAutomatically = true)
    @Query(value = "UPDATE user_village SET effective_from = :effectiveFrom "
            + "WHERE user_id = :userId AND is_active = true AND is_deleted = false", nativeQuery = true)
    void updateActiveVillageEffectiveFrom(@Param("userId") Long userId,
            @Param("effectiveFrom") Date effectiveFrom);

    String GET_USER_BY_USERNAME = "FROM User as user where user.username=:username and user.isDeleted=false and user.isActive=true";

    String GET_USER_BY_USERNAME_ISACTIVE = "FROM User as user where user.username=:username and user.isDeleted=false and user.isActive=:isActive";

    String SEARCH_TERM = " AND ( " +
        " COALESCE(:searchTerm) IS NULL OR ( " +
        " lower(user.firstName) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
        " OR lower(user.lastName) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
        " OR lower(user.username) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
        " OR lower(CONCAT(user.firstName, ' ', user.lastName)) " +
        "    LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
        " OR lower(user.email) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
        " OR (COALESCE(:phoneNumber) is not null AND user.phoneNumber LIKE CONCAT('%', CAST(:phoneNumber AS text), '%')) " +
        " ) )";

    String PHONE_NUMBER_SEARCH = " AND (COALESCE(:phoneNumber) is null OR COALESCE(:searchTerm) IS NOT NULL OR user.phoneNumber LIKE CONCAT('%', CAST(:phoneNumber AS text), '%'))";

    String GET_USERS = "select distinct user from User as user join user.roles as role left join user.organizations as uo "
            + " WHERE (coalesce (:roles) is null or role.name in (:roles)) "
            + " AND (:countryId is null or user.country.id = :countryId)"
            + " AND (:countryId IS null OR role.name NOT IN ('SUPER_USER', 'JOB_USER'))"
            + " AND (COALESCE(:tenantIds) is null OR uo.id in (:tenantIds)) "
            + " AND user.isDeleted=false AND user.isActive=true " + SEARCH_TERM + PHONE_NUMBER_SEARCH;

    String GET_HEALTH_FACILITY_USERS = "SELECT DISTINCT u.* " +
            "FROM \"user\" u " +
            "LEFT JOIN user_organization uo ON u.id = uo.user_id AND uo.organization_id = :tenantId " +
            "LEFT JOIN insight_user_organization iuo ON u.id = iuo.user_id AND iuo.organization_id = :tenantId " +
            "LEFT JOIN report_user_organization ruo ON u.id = ruo.user_id AND ruo.organization_id = :tenantId " +
            "LEFT JOIN organization o ON o.id = :tenantId AND o.is_active = TRUE AND o.is_deleted = FALSE " +
            "WHERE u.is_active = :isActive " +
            "AND (uo.user_id IS NOT NULL OR ruo.user_id IS NOT NULL OR iuo.user_id IS NOT NULL)";

    String GET_ALL_USERS_BY_ROLES = "select distinct user FROM User user" +
            " left join fetch user.roles as role " +
            " join user.organizations as org WHERE role.name in (:roleNames)" +
            " AND user.isDeleted=false AND user.isActive=true";

    String GET_ALL_USERS_BY_SUITE_ACCESS = "select distinct user FROM User user" +
            " left join fetch user.roles as role " +
            " join user.organizations as org WHERE role.suiteAccessName = :suiteAccessName" +
            " AND user.isDeleted=false AND user.isActive=true";

    String GET_ALL_USERS_BY_TENANT_ID_AND_ROLES = GET_ALL_USERS_BY_ROLES + " AND org.id in (:tenantIds)";

    String GET_ALL_USERS_BY_TENANT_ID = "select distinct user FROM User user" +
            " join user.organizations as org WHERE user.isDeleted=false AND user.isActive=true AND org.id in " +
            "(:tenantIds)";
    String GET_USERNAME_AND_PHONE_NUMBER_OR_EMAIL = "FROM User as user where (user.username=:username OR user.phoneNumber = :phoneNumber OR user.email = :email) and user.countryCode = :countryCode and user.isDeleted=false and user.isActive=true";

    String GET_USERNAME_AND_PHONE_NUMBER_IN = "FROM User as user where (user.username in (:usernames) OR user.phoneNumber in (:phoneNumbers)) and user.isDeleted=false and user.isActive=true";

    String GET_USERS_BY_ROLE = "select user from User as user join user.roles as role"
            + " join user.organizations as org WHERE ((COALESCE(:tenantIds) is null OR org.id in (:tenantIds)) "
            + " AND role.name=:roleName AND user.isActive=true AND user.isDeleted=false) ";

    String GETS_BY_ROLE_OR_ID = GET_USERS_BY_ROLE + " OR user.id in (:userIds)";

    String SUPER_ADMIN_USERS = "select user from User as user join user.roles as role"
            + " WHERE role.name=:roleName AND user.isActive=true AND user.isDeleted=false "
            + " AND (COALESCE(:searchTerm) is null OR (lower(user.firstName) LIKE"
            + " lower(CONCAT('%', CAST(:searchTerm AS text), '%')) OR lower(user.lastName) LIKE"
            + " lower(CONCAT('%', CAST(:searchTerm AS text), '%')) OR lower(user.username) LIKE"
            + " lower(CONCAT('%', CAST(:searchTerm AS text), '%')))) ";

    String GET_PEER_SUPERVISOR_BY_USERID = "select u.* from \"user\" as u join user_supervisor as us ON u.id =us.supervisor_id " +
            "where us.user_id = :userId AND u.is_active = true AND u.is_deleted = false AND us.is_active = true AND us.is_deleted = false";

    String GET_PEER_SUPERVISOR_MAPPED_USERS_WITH_PAGINATION =
            "select distinct (u.id) as id, u.first_name as firstName, u.last_name as lastName, u.fhir_id as fhirId, " +
                    "uv.village_id as villageId, v.name as villageName " +
                    "from \"user\" as u join user_supervisor as us on u.id = us.user_id AND us.is_active = true join user_village uv on " +
                    "u.id = uv.user_id AND uv.is_active = true AND uv.is_deleted = false join village v on v.id = uv.village_id where " +
                    "(:userId is null or us.supervisor_id = :userId) and u.is_active = true and " +
                    "(COALESCE(:userIds) is null or u.id in (:userIds)) and " +
                    "(COALESCE(:villageIds) is null or v.id in (:villageIds)) and u.is_deleted = false";

    String GET_PEER_SUPERVISOR_USERS_WITH_PAGINATION =
            "select u.id as id,u.username as username, u.gender as gender, u.first_name as firstName," +
                    "u.last_name as lastName, u.fhir_id as fhirId,  " +
                    "u.phone_number as phoneNumber from \"user\" as u " +
                    "join user_supervisor us on u.id = us.user_id AND us.is_active = true and us.is_deleted =false " +
                    "and u.id not in (:userId) where (coalesce(:userId is null or us.supervisor_id = :userId))";

    public static final String GET_USERS_BY_TENANT_IDS = "select user from User user "
            + "join user.organizations as org where org.id in (:tenantIds) AND user.isDeleted=false"
            + " and user.isActive=:isActive";

    public static final String SEARCH_TERM_CHECK = "AND (:searchTerm is null or lower(user.username) "
            + "LIKE CONCAT('%',lower(cast(:searchTerm as string)),'%')) ";

    public static final String GET_LOCKED_USERS = "select distinct user from User user join user.organizations "
            + "as org where org.id in (:tenantIds)  AND user.isBlocked = true AND user.isDeleted = false "
            + SEARCH_TERM_CHECK;

    public static final String GET_BLOCKED_USERS = "select user from User user where user.isBlocked = true"
            + " AND user.isDeleted = false "
            + SEARCH_TERM_CHECK;

    public static final String GET_USERS_BY_ROLENAME = "select user from User as user join user.roles "
            + "as role where role.name=:roleName and user.isActive=true";

    public static final String GET_USERS_BY_ROLE_IDS = "Select user from User user join user.roles as role "
            + "join user.organizations as org where org.id=:tenantId AND (COALESCE(:searchTerm) is null or lower(user.username) "
            + "LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%'))) AND role.id in :roleIds AND user.isDeleted=false";

    public static final String GET_USERS_BY_ROLE_IDS_ONLY = "select distinct user from User user join fetch user.roles as role "
            + "where role.id in :roleIds and user.isDeleted=false and user.isActive=true";

    public static final String GET_USERS_BY_ROLE_IDS_AND_CHIEFDOM_ID = "select distinct user from User user "
            + "join fetch user.roles as role "
            + "left join UserChiefdom userChiefdom on userChiefdom.userId = user.id and userChiefdom.isDeleted = false and userChiefdom.isActive = true "
            + "left join user.villages as village "
            + "where role.id in :roleIds and user.isDeleted = false and user.isActive = true "
            + "and (userChiefdom.chiefdomId = :chiefdomId or village.chiefdomId = :chiefdomId)";

    public static final String GET_USERS_BY_ROLE_IDS_AND_BRANCH_IDS = "select distinct user from User user "
            + "join fetch user.roles as role "
            + "join UserBranch userBranch on userBranch.userId = user.id "
            + "and userBranch.isDeleted = false and userBranch.isActive = true "
            + "where role.id in :roleIds and userBranch.branchId in :branchIds "
            + "and user.isDeleted = false and user.isActive = true";


    /**
     * Slim projection for the paginated/count "list users" queries — only the columns the
     * WHERE clauses in {@link #GET_USERS_NATIVE_WHERE} / {@link #GET_USERS_WITH_SUPER_ADMINS_NATIVE}
     * actually filter on, plus {@code id} (the only column the Java side reads — see
     * {@code UserServiceImpl#extractOrderedUserIds}, which re-hydrates full {@code User} entities
     * separately via {@code findWithListResponseAssociationsByIdIn}). This used to project ~50
     * display-only columns (country/culture/timezone/designation/district/chiefdom/health-facility
     * joins, plus two {@code JSON_AGG(distinct jsonb_build_object(...))} blocks) that were computed
     * on every row and then discarded.
     */
    public static final String GET_USERS_BASE = "SELECT " +
            " \"result\".id as id " +
            " FROM (" +
            " SELECT " +
            " distinct on (u.id) u.id as id, " +
            " u.updated_at as updatedAt, " +
            " u.tenant_id as tenantId, " +
            " u.username as username, " +
            " u.country_id as countryId, " +
            " u.is_deleted as isDeleted, " +
            " u.is_active as isActive, " +
            " u.first_name as firstName, " +
            " u.last_name as lastName, " +
            " u.email as email, " +
            " u.phone_number as phoneNumber, " +
            " array_to_string(ARRAY_AGG(role.name), ',') as role_string, " +
            " ARRAY_AGG(role.name) as roleNames, " +
            " ARRAY_AGG(uo.organization_id) AS organizationId, " +
            " ARRAY_AGG(ruo.organization_id) AS reportOrganizationId " +
            " FROM  " +
            " \"user\" AS u " +
            " LEFT JOIN " +
            " user_role ur ON ur.user_id = u.id " +
            " LEFT JOIN " +
            " role ON role.id = ur.role_id " +
            " LEFT JOIN " +
            " user_organization uo ON uo.user_id = u.id " +
            " LEFT JOIN " +
            " report_user_organization ruo ON ruo.user_id = u.id " +
            " GROUP BY " +
            " u.id " +
            " ) as \"result\" " ;

    public static final String SEARCH_TERM_BASE = " AND result.isDeleted = false " +
            " AND (:includesDisabled = true OR result.isActive = true) " +
            " AND (COALESCE(:searchTerm) is null OR " +
            " (lower(result.firstName) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
            " OR lower(result.lastName) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
            " OR lower(result.username) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
            " OR lower(CONCAT(result.firstName, ' ', result.lastName)) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
            " OR lower(result.email) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%')) " +
            " OR CAST(result.phoneNumber AS text) LIKE CONCAT('%', CAST(:searchTerm AS text), '%'))) ";

    public static final String USER_MIN_ROLE_LEVEL_SUBQUERY =
            " (SELECT MIN(r.level) FROM user_role ur"
            + " INNER JOIN role r ON r.id = ur.role_id"
            + " WHERE ur.user_id = result.id AND r.is_deleted = false AND r.is_active = true)";

    public static final String USER_ROLE_LEVEL_VISIBILITY_FILTER =
            " AND (:applyRoleLevelFilter = false OR result.id = :loggedInUserId"
            + " OR " + USER_MIN_ROLE_LEVEL_SUBQUERY + " > :viewerRoleLevel)";

    public static final String SUPER_ADMINS_SEARCH_TERM =
            " AND result.isDeleted = false " +
            " AND (:#{#query.includesDisabled} = true OR result.isActive = true) " +
            " AND (COALESCE(:#{#query.searchTerm}) is null OR " +
            " (lower(result.firstName) LIKE lower(CONCAT('%', :#{#query.searchTerm}, '%')) " +
            " OR lower(result.lastName) LIKE lower(CONCAT('%', :#{#query.searchTerm}, '%')) " +
            " OR lower(result.username) LIKE lower(CONCAT('%', :#{#query.searchTerm}, '%')) " +
            " OR lower(CONCAT(result.firstName, ' ', result.lastName)) LIKE lower(CONCAT('%', :#{#query.searchTerm}, '%')) " +
            " OR lower(result.email) LIKE lower(CONCAT('%', :#{#query.searchTerm}, '%')) " +
            " OR CAST(result.phoneNumber AS text) LIKE CONCAT('%', CAST(:#{#query.searchTerm} AS text), '%'))) ";

    public static final String SUPER_ADMINS_ROLE_LEVEL_VISIBILITY_FILTER =
            " AND (:#{#query.applyRoleLevelFilter} = false OR result.id = :#{#query.loggedInUserId}"
            + " OR " + USER_MIN_ROLE_LEVEL_SUBQUERY + " > :#{#query.viewerRoleLevel})";

    // The caller's own row is added past the role filter only for an unfiltered list (includeLoggedInUser);
    // once the request names roles, it is listed only if it matches them like any other row (UHIS-4047).
    public static final String GET_USERS_WITH_SUPER_ADMINS_NATIVE = GET_USERS_BASE +
            " WHERE " +
            " ((:#{#query.applyRoleLevelFilter} = true AND :#{#query.includeLoggedInUser} = true" +
            " AND result.id = :#{#query.loggedInUserId})" +
            " OR (CAST(:#{#query.roles} AS VARCHAR[]) is null OR result.roleNames && CAST(:#{#query.roles} as varchar[]))) " +
            " AND  (CAST(:#{#query.notInRoles} AS VARCHAR[]) is null OR NOT (result.roleNames && CAST(:#{#query.notInRoles} as varchar[]))) " +
            " AND ((result.tenantId is null and result.username not in (:#{#query.userName})) or ((COALESCE(:#{#query.tenantIds}) is null) OR (result.organizationId && CAST(:#{#query.tenantIds} AS bigint[])))) " +
            SUPER_ADMINS_ROLE_LEVEL_VISIBILITY_FILTER +
            SUPER_ADMINS_SEARCH_TERM;

    // Explicit count query — without it Spring's auto-derived count re-runs the full
    // aggregation query for every page request (same reasoning as the chiefdom/district
    // scoped count queries below).
    public static final String GET_USERS_WITH_SUPER_ADMINS_NATIVE_COUNT =
            "SELECT count(*) FROM (" + GET_USERS_WITH_SUPER_ADMINS_NATIVE + ") super_admins_users_count";


    public static final String USER_GEO_CHIEFDOM_SUBQUERY =
            " SELECT scoped_geo.user_id FROM ("
            + " SELECT uc.user_id AS user_id, uc.chiefdom_id AS chiefdom_id"
            + " FROM user_chiefdom uc"
            + " WHERE uc.is_deleted = false AND uc.is_active = true"
            + " UNION ALL"
            + " SELECT uv.user_id, v.chiefdom_id"
            + " FROM user_village uv"
            + " JOIN village v ON v.id = uv.village_id"
            + " WHERE v.is_deleted = false AND v.is_active = true"
            + " AND uv.is_deleted = false AND uv.is_active = true"
            + " UNION ALL"
            + " SELECT ub.user_id, b.chiefdom_id"
            + " FROM user_branch ub"
            + " JOIN branch b ON b.id = ub.branch_id"
            + " WHERE ub.is_deleted = false AND ub.is_active = true"
            + " UNION ALL"
            + " SELECT uo.user_id, c.id"
            + " FROM user_organization uo"
            + " JOIN organization o ON o.id = uo.organization_id"
            + " JOIN chiefdom c ON c.tenant_id = o.id"
            + " WHERE o.form_name = 'chiefdom' AND o.is_deleted = false AND o.is_active = true"
            + " UNION ALL"
            + " SELECT uo.user_id, hf.chiefdom_id"
            + " FROM user_organization uo"
            + " JOIN organization o ON o.id = uo.organization_id"
            + " JOIN health_facility hf ON hf.tenant_id = o.id"
            + " WHERE o.form_name = 'healthfacility' AND o.is_deleted = false AND o.is_active = true"
            + " AND hf.is_deleted = false AND hf.is_active = true"
            + " UNION ALL"
            + " SELECT u.id, c.id"
            + " FROM \"user\" u"
            + " JOIN organization o ON o.id = u.tenant_id"
            + " JOIN chiefdom c ON c.tenant_id = o.id"
            + " WHERE o.form_name = 'chiefdom' AND o.is_deleted = false AND o.is_active = true"
            + " UNION ALL"
            + " SELECT u.id, hf.chiefdom_id"
            + " FROM \"user\" u"
            + " JOIN organization o ON o.id = u.tenant_id"
            + " JOIN health_facility hf ON hf.tenant_id = o.id"
            + " WHERE o.form_name = 'healthfacility' AND o.is_deleted = false AND o.is_active = true"
            + " AND hf.is_deleted = false AND hf.is_active = true"
            + " ) scoped_geo"
            + " WHERE scoped_geo.chiefdom_id IN (:chiefdomIds)";

    public static final String USER_GEO_DISTRICT_SUBQUERY =
            " SELECT scoped_geo.user_id FROM ("
            + " SELECT ud.user_id AS user_id, ud.district_id AS district_id"
            + " FROM user_district ud"
            + " WHERE ud.is_deleted = false AND ud.is_active = true"
            + " UNION ALL"
            + " SELECT uc.user_id, c.district_id"
            + " FROM user_chiefdom uc"
            + " JOIN chiefdom c ON c.id = uc.chiefdom_id"
            + " WHERE uc.is_deleted = false AND uc.is_active = true"
            + " UNION ALL"
            + " SELECT uv.user_id, v.district_id"
            + " FROM user_village uv"
            + " JOIN village v ON v.id = uv.village_id"
            + " WHERE v.is_deleted = false AND v.is_active = true"
            + " AND uv.is_deleted = false AND uv.is_active = true"
            + " UNION ALL"
            + " SELECT ub.user_id, b.district_id"
            + " FROM user_branch ub"
            + " JOIN branch b ON b.id = ub.branch_id"
            + " WHERE ub.is_deleted = false AND ub.is_active = true"
            + " UNION ALL"
            + " SELECT uo.user_id, d.id"
            + " FROM user_organization uo"
            + " JOIN organization o ON o.id = uo.organization_id"
            + " JOIN district d ON d.tenant_id = o.id"
            + " WHERE o.form_name = 'district' AND o.is_deleted = false AND o.is_active = true"
            + " UNION ALL"
            + " SELECT uo.user_id, c.district_id"
            + " FROM user_organization uo"
            + " JOIN organization o ON o.id = uo.organization_id"
            + " JOIN chiefdom c ON c.tenant_id = o.id"
            + " WHERE o.form_name = 'chiefdom' AND o.is_deleted = false AND o.is_active = true"
            + " UNION ALL"
            + " SELECT uo.user_id, hf.district_id"
            + " FROM user_organization uo"
            + " JOIN organization o ON o.id = uo.organization_id"
            + " JOIN health_facility hf ON hf.tenant_id = o.id"
            + " WHERE o.form_name = 'healthfacility' AND o.is_deleted = false AND o.is_active = true"
            + " AND hf.is_deleted = false AND hf.is_active = true"
            + " UNION ALL"
            + " SELECT u.id, d.id"
            + " FROM \"user\" u"
            + " JOIN organization o ON o.id = u.tenant_id"
            + " JOIN district d ON d.tenant_id = o.id"
            + " WHERE o.form_name = 'district' AND o.is_deleted = false AND o.is_active = true"
            + " UNION ALL"
            + " SELECT u.id, c.district_id"
            + " FROM \"user\" u"
            + " JOIN organization o ON o.id = u.tenant_id"
            + " JOIN chiefdom c ON c.tenant_id = o.id"
            + " WHERE o.form_name = 'chiefdom' AND o.is_deleted = false AND o.is_active = true"
            + " UNION ALL"
            + " SELECT u.id, hf.district_id"
            + " FROM \"user\" u"
            + " JOIN organization o ON o.id = u.tenant_id"
            + " JOIN health_facility hf ON hf.tenant_id = o.id"
            + " WHERE o.form_name = 'healthfacility' AND o.is_deleted = false AND o.is_active = true"
            + " AND hf.is_deleted = false AND hf.is_active = true"
            + " ) scoped_geo"
            + " WHERE scoped_geo.district_id IN (:districtIds)";

    // The caller's own row is added past the role filter only for an unfiltered list (includeLoggedInUser);
    // once the request names roles, it is listed only if it matches them like any other row (UHIS-4047).
    // USER_ROLE_LEVEL_VISIBILITY_FILTER's own loggedInUserId exception is separate and stays: it only keeps
    // the caller's row from being dropped by the level check, it never adds a row.
    public static final String GET_USERS_NATIVE_WHERE =
            " WHERE " +
            " ((:applyRoleLevelFilter = true AND :includeLoggedInUser = true AND result.id = :loggedInUserId)" +
            " OR (CAST(:roles AS VARCHAR[]) is null OR result.roleNames && CAST(:roles as varchar[]))) " +
            " AND (CAST(:notInRoles AS VARCHAR[]) is null OR NOT (result.roleNames && CAST(:notInRoles as varchar[]))) " +
            " AND (:countryId is null OR result.countryId = :countryId) " +
            " AND (:countryId IS null OR result.role_string NOT IN ('SUPER_USER', 'JOB_USER')) " +
            " AND (COALESCE(:tenantIds) IS NULL OR result.organizationId && CAST(:tenantIds AS bigint[]) " +
            " or ((:isFacilityUsersOnly = false and result.tenantId is null) and (CAST(:cfrRoles as varchar[]) is null or result.roleNames && CAST(:cfrRoles as varchar[])))" +
            " or result.reportOrganizationId && CAST(:tenantIds AS bigint[])) " +
            USER_ROLE_LEVEL_VISIBILITY_FILTER +
            SEARCH_TERM_BASE;

    // "= ANY(ARRAY(subquery))", not "IN (subquery)": result is an aggregated subquery whose other filters
    // Postgres cannot estimate (it guesses 1 row), so it picks a nested-loop semi join that re-runs the whole
    // UNION ALL geo subquery once per outer row (UHIS-3327: ~36 s for ~1,550 rows on prod). ARRAY(...) is an
    // uncorrelated InitPlan evaluated once, and "id = ANY(...)" also pushes down to the user table's pkey.
    public static final String USER_GEO_CHIEFDOM_SCOPE_FILTER =
            " AND result.id = ANY(ARRAY(" + USER_GEO_CHIEFDOM_SUBQUERY + "))";

    public static final String USER_GEO_DISTRICT_SCOPE_FILTER =
            " AND result.id = ANY(ARRAY(" + USER_GEO_DISTRICT_SUBQUERY + "))";

    // Maps a user to the health facility they belong to, keyed by health_facility.tenant_id - which is
    // what the facility filter sends as tenantIds. Membership is the org link or the user's own tenant,
    // the same thing the organizationId array match in GET_USERS_NATIVE_WHERE tests for unrestricted
    // callers, so the facility filter means the same thing for every role.
    //
    // Deliberately NOT resolved through user_village -> health_facility_village: a village is served by
    // several facilities, so village coverage matches users who belong to a different facility entirely
    // (verified against dev data - filtering by one facility returned users of four others).
    //
    // This filter exists because the geo-scoped branch has to discard tenantIdArray: that array is the
    // caller's own tenant subtree whenever no facility is picked, and ANDing it onto the geo scope drops
    // users with no user_organization row. Carrying only an explicit facility selection here keeps that
    // fix intact while still honouring the filter (see UserServiceImpl.getUsersByTenants).
    public static final String USER_FACILITY_SUBQUERY =
            " SELECT scoped_facility.user_id FROM ("
            + " SELECT uo.user_id AS user_id, hf.tenant_id AS tenant_id"
            + " FROM user_organization uo"
            + " JOIN organization o ON o.id = uo.organization_id"
            + " JOIN health_facility hf ON hf.tenant_id = o.id"
            + " WHERE o.form_name = 'healthfacility' AND o.is_deleted = false AND o.is_active = true"
            + " AND hf.is_deleted = false AND hf.is_active = true"
            + " UNION ALL"
            + " SELECT u.id, hf.tenant_id"
            + " FROM \"user\" u"
            + " JOIN organization o ON o.id = u.tenant_id"
            + " JOIN health_facility hf ON hf.tenant_id = o.id"
            + " WHERE o.form_name = 'healthfacility' AND o.is_deleted = false AND o.is_active = true"
            + " AND hf.is_deleted = false AND hf.is_active = true"
            + " ) scoped_facility"
            + " WHERE scoped_facility.tenant_id IN (:facilityTenantIds)";

    // ARRAY(...) rather than IN (subquery) for the same planner reason as the geo filters above (UHIS-3327).
    public static final String USER_FACILITY_SCOPE_FILTER =
            " AND result.id = ANY(ARRAY(" + USER_FACILITY_SUBQUERY + "))";

    public static final String GET_USERS_NATIVE = GET_USERS_BASE + GET_USERS_NATIVE_WHERE;

    // Explicit count query — without it Spring's auto-derived count re-runs the full
    // aggregation query for every page request.
    public static final String GET_USERS_NATIVE_COUNT =
            "SELECT count(*) FROM (" + GET_USERS_NATIVE + ") native_users_count";

    public static final String GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE =
            GET_USERS_BASE + GET_USERS_NATIVE_WHERE + USER_GEO_CHIEFDOM_SCOPE_FILTER;

    public static final String GET_USERS_NATIVE_WITH_DISTRICT_SCOPE =
            GET_USERS_BASE + GET_USERS_NATIVE_WHERE + USER_GEO_DISTRICT_SCOPE_FILTER;

    // Explicit count queries — Spring's auto-derived count breaks on nested UNION geo subqueries.
    public static final String GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE_COUNT =
            "SELECT count(*) FROM (" + GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE + ") geo_scoped_users_count";

    public static final String GET_USERS_NATIVE_WITH_DISTRICT_SCOPE_COUNT =
            "SELECT count(*) FROM (" + GET_USERS_NATIVE_WITH_DISTRICT_SCOPE + ") geo_scoped_users_count";

    // Geo scope AND facility scope: the facility filter only ever narrows what the geo scope already
    // allows, so a facility outside that scope yields no rows instead of widening the list.
    public static final String GET_USERS_NATIVE_WITH_CHIEFDOM_AND_FACILITY_SCOPE =
            GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE + USER_FACILITY_SCOPE_FILTER;

    public static final String GET_USERS_NATIVE_WITH_DISTRICT_AND_FACILITY_SCOPE =
            GET_USERS_NATIVE_WITH_DISTRICT_SCOPE + USER_FACILITY_SCOPE_FILTER;

    public static final String GET_USERS_NATIVE_WITH_CHIEFDOM_AND_FACILITY_SCOPE_COUNT =
            "SELECT count(*) FROM (" + GET_USERS_NATIVE_WITH_CHIEFDOM_AND_FACILITY_SCOPE
                    + ") geo_facility_scoped_users_count";

    public static final String GET_USERS_NATIVE_WITH_DISTRICT_AND_FACILITY_SCOPE_COUNT =
            "SELECT count(*) FROM (" + GET_USERS_NATIVE_WITH_DISTRICT_AND_FACILITY_SCOPE
                    + ") geo_facility_scoped_users_count";

    // Geo-scoped variants of GET_USERS_WITH_SUPER_ADMINS_NATIVE: the base query has no geo filter at all
    // (it's normally reached only by unrestricted SUPER_ADMIN/SUPER_USER callers), so a geo-scoped caller
    // (AM/DM/HO) who happens to satisfy the superAdminUsers conditions would otherwise see every super
    // admin across the whole country, bypassing their chiefdom/district scope entirely.
    public static final String GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_CHIEFDOM_SCOPE =
            GET_USERS_WITH_SUPER_ADMINS_NATIVE + USER_GEO_CHIEFDOM_SCOPE_FILTER;

    public static final String GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_CHIEFDOM_SCOPE_COUNT =
            "SELECT count(*) FROM (" + GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_CHIEFDOM_SCOPE + ") super_admins_chiefdom_scope_count";

    public static final String GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_DISTRICT_SCOPE =
            GET_USERS_WITH_SUPER_ADMINS_NATIVE + USER_GEO_DISTRICT_SCOPE_FILTER;

    public static final String GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_DISTRICT_SCOPE_COUNT =
            "SELECT count(*) FROM (" + GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_DISTRICT_SCOPE + ") super_admins_district_scope_count";

    /**
     * Role/tenant/country/super-user eligibility for the unrestricted (SUPER_ADMIN/SUPER_USER) admin-user
     * list on the COMMUNITY app. An EXISTS over a per-row (role, organization) combination, mirroring the
     * semantics the old JPQL query got for free by joining {@code user.roles} and left-joining
     * {@code user.organizations} then selecting distinct users: a user qualifies if there's at least one
     * (role, organization) pairing that satisfies every condition together.
     */
    public static final String GET_ALL_USERS_NATIVE_EXISTS =
            " EXISTS ("
            + " SELECT 1 FROM user_role ur"
            + " JOIN role r ON r.id = ur.role_id"
            + " LEFT JOIN user_organization uo ON uo.user_id = u.id"
            + " WHERE ur.user_id = u.id"
            + " AND (CAST(:roles AS VARCHAR[]) IS NULL OR r.name = ANY(CAST(:roles AS VARCHAR[])))"
            + " AND ((COALESCE(:tenantIds) IS NULL AND (u.country_id IS NULL OR u.country_id = :countryId))"
            + " OR (COALESCE(:tenantIds) IS NOT NULL AND u.country_id = :countryId))"
            + " AND (:countryId IS NULL OR r.name NOT IN ('SUPER_USER', 'JOB_USER'))"
            + " AND (:isSuperUser = true OR NOT EXISTS ("
            + " SELECT 1 FROM user_role ur2 JOIN role r2 ON r2.id = ur2.role_id"
            + " WHERE ur2.user_id = u.id AND r2.name = 'SUPER_USER'))"
            + " AND ((:includesDisabled = true AND u.id IN (:userIds))"
            + " OR (:includesDisabled = false AND COALESCE(:tenantIds) IS NULL)"
            + " OR uo.organization_id = ANY(CAST(:tenantIds AS bigint[])))"
            + " )";

    public static final String GET_ALL_USERS_NATIVE_SEARCH_TERM =
            " AND (" +
            " COALESCE(:searchTerm) IS NULL OR (" +
            " lower(u.first_name) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%'))" +
            " OR lower(u.last_name) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%'))" +
            " OR lower(u.username) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%'))" +
            " OR lower(CONCAT(u.first_name, ' ', u.last_name))" +
            "    LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%'))" +
            " OR lower(u.email) LIKE lower(CONCAT('%', CAST(:searchTerm AS text), '%'))" +
            " OR (COALESCE(:phoneNumber) IS NOT NULL AND u.phone_number"
            + "     LIKE CONCAT('%', CAST(:phoneNumber AS text), '%'))" +
            " ) )";

    public static final String GET_ALL_USERS_NATIVE_PHONE_NUMBER_SEARCH =
            " AND (COALESCE(:phoneNumber) IS NULL OR COALESCE(:searchTerm) IS NOT NULL"
            + " OR u.phone_number LIKE CONCAT('%', CAST(:phoneNumber AS text), '%'))";

    // No DISTINCT needed: unlike GET_USERS_NATIVE's joins, the role/org match is an EXISTS subquery,
    // so this is already one row per user.
    public static final String GET_ALL_USERS_NATIVE =
            " SELECT u.id AS id, u.updated_at AS updatedAt"
            + " FROM \"user\" u"
            + " WHERE u.is_deleted = false"
            + " AND " + GET_ALL_USERS_NATIVE_EXISTS
            + GET_ALL_USERS_NATIVE_SEARCH_TERM
            + GET_ALL_USERS_NATIVE_PHONE_NUMBER_SEARCH;

    // Explicit count query — same reasoning as the other native list queries above.
    public static final String GET_ALL_USERS_NATIVE_COUNT =
            "SELECT count(*) FROM (" + GET_ALL_USERS_NATIVE + ") all_users_count";

    // Filters by district directly in SQL via USER_GEO_DISTRICT_SUBQUERY, instead of materializing a
    // (potentially huge) set of matching user ids in Java and re-binding them as an IN-list.
    public static final String GET_ALL_USERS_NATIVE_WITH_DISTRICT_SCOPE =
            GET_ALL_USERS_NATIVE + " AND u.id IN (" + USER_GEO_DISTRICT_SUBQUERY + ")";

    public static final String GET_ALL_USERS_NATIVE_WITH_DISTRICT_SCOPE_COUNT =
            "SELECT count(*) FROM (" + GET_ALL_USERS_NATIVE_WITH_DISTRICT_SCOPE + ") all_users_district_scope_count";

    /**
     * Gets User by username
     *
     * @param username
     * @return User
     */
    @Query(value = GET_USER_BY_USERNAME)
    User getUserByUsername(@Param("username") String username);

    /**
     * Gets a User id and isDeleted and isActive
     *
     * @param id
     * @return User
     */
    User findByIdAndIsDeletedFalseAndIsActiveTrue(Long id);

    /**
     * Checks that an active, non-deleted user exists, without loading it.
     *
     * @param id the user id
     * @return true when the user exists and is active and not deleted
     */
    boolean existsByIdAndIsDeletedFalseAndIsActiveTrue(Long id);

    String GET_USER_VILLAGE_IDS = "select uv.village_id from user_village uv "
            + "where uv.user_id = :userId "
            + "and uv.is_active = true "
            + "and uv.is_deleted = false";

    /**
     * Gets the ids of the villages currently assigned to a user, without loading the villages.
     * <p>
     * This is a native query on the {@code user_village} join table that filters on
     * {@code is_active = true and is_deleted = false} itself. The earlier JPQL
     * {@code select village.id ... join user.villages as village} must not be used: when only {@code village.id}
     * is selected, Hibernate reads the join table's foreign key and skips joining {@code village}, which drops the
     * {@code @SQLJoinTableRestriction} on {@link User#getVillages()} (it is attached to that join), so the ended
     * assignments that {@code user_village}'s history trigger keeps as closed rows were returned too.
     * </p>
     *
     * @param userId the user id
     * @return the village ids, one per active assignment
     */
    @Query(value = GET_USER_VILLAGE_IDS, nativeQuery = true)
    List<Long> findVillageIdsByUserId(@Param("userId") Long userId);

    /**
     * Returns true when the user has at least one of the given role names.
     */
    boolean existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(Long id, Collection<String> roleNames);
    
     /**
     * Returns true when the user is equal to the given role name.
     */
    boolean existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(Long id, String roleName);

    /**
     * UHIS-3593 P1 fix: the token's {@code geoScopeLevel} can be missing or stale (a session that
     * started before this role's level existed, or a role granted after login), so this re-reads
     * the user's CURRENT active roles' {@code geo_scope_level} straight from the database -
     * independent of what the token already says - for {@link com.mdtlabs.coreplatform.userservice.service.geoscope.GeoScopeServiceImpl}
     * to fold into the resolved roles.
     */
    @Query("select distinct r.geoScopeLevel from User u join u.roles r "
            + "where u.id = :id and r.isDeleted = false and r.isActive = true and r.geoScopeLevel is not null")
    List<String> findActiveGeoScopeLevelsByUserId(@Param("id") Long id);

    /**
     * Every role the user holds, active or not, with its group. Used to decide whether a
     * {@code MULTI_DISTRICT_ADMIN} caller may see or change this user (UHIS-3796). Inactive and
     * deleted roles are included on purpose: the user list filters on all of a user's role rows, so the
     * per-user check must read the same rows to agree with it.
     */
    @Query("select r from User u join u.roles r where u.id = :id")
    List<Role> findRolesByUserId(@Param("id") Long id);

    /**
     * Gets User by forgetpassword token
     *
     * @param token
     * @return User
     */
    User findByForgetPasswordToken(String token);

    /**
     * Finds a List of users by usernames and isDeleted and isActive
     *
     * @param list
     * @param isDeleted
     * @param isActive
     * @return List<User>
     */
    List<User> findByUsernameInAndIsDeletedAndIsActive(List<String> list, boolean isDeleted, boolean isActive);

    /**
     * Find a List of Users by ids
     *
     * @param linkedSupervisorIds
     * @return List<User>
     */
    List<User> findByIdIn(List<Long> linkedSupervisorIds);

    /**
     * Finds List of user by ids
     *
     * @param ids
     * @param isDeleted
     * @param isActive
     * @return List<User>
     */
    List<User> findByIdInAndIsDeletedAndIsActive(List<Long> ids, boolean isDeleted, boolean isActive);

    /**
     * <p>
     * The IDs, among those given, of users holding the named role.
     * </p>
     *
     * <p>
     * Returns IDs rather than entities on purpose: the callers are bulk activate/deactivate paths
     * that hold detached users, where touching the lazy {@code roles} collection would throw.
     * </p>
     *
     * @param userIds  The user IDs to filter.
     * @param roleName The role to filter by.
     * @return The matching user IDs, empty when none match.
     */
    @Query("SELECT user.id FROM User user JOIN user.roles role "
            + "WHERE user.id IN :userIds AND role.name = :roleName")
    List<Long> findIdsByIdInAndRoleName(@Param("userIds") List<Long> userIds,
            @Param("roleName") String roleName);

    String FIND_USERS_FOR_LIST_RESPONSE = "SELECT DISTINCT u FROM User u "
            + "LEFT JOIN FETCH u.country "
            + "LEFT JOIN FETCH u.timezone "
            + "LEFT JOIN FETCH u.culture "
            + "LEFT JOIN FETCH u.designation "
            + "WHERE u.id IN :ids AND u.isDeleted = false";

    /**
     * Loads users with scalar associations needed for list response mapping (country displayValues, timezone, etc.).
     */
    @Query(FIND_USERS_FOR_LIST_RESPONSE)
    List<User> findWithListResponseAssociationsByIdIn(@Param("ids") List<Long> ids);

    /**
     * Gets users by given tenant ids.
     *
     * @param tenantIds  tenant ids for which the users need to be listed is given
     * @param searchTerm the search term for which the users need to be listed is given
     * @param pageable   Pageable of for which the users need to be listed is given
     * @return Page<User> Page of users with super admins are retrieved
     */
    @Query(value = GET_USERS)
    Page<User> getUsers(@Param(Constants.TENANT_IDS) Set<Long> tenantIds, @Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
                        @Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.ROLE_REDIS_KEY) List<String> roles,
                        Pageable pageable, @Param(Constants.PARAM_PHONE_NUMBER) Long phoneNumber);

    /**
     * <p>
     * Executes a native SQL query to retrieve a paginated list of users, including super admins, based on various filtering criteria.
     * The query fetches user data and returns results in a pageable format, considering tenant IDs, roles, and search terms.
     * </p>
     *
     * @param tenantIds   a Set of tenant IDs to filter the users by their associated tenant(s).
     * @param searchTerm  a String term to search within user data (e.g., username, name, etc.).
     * @param roles       an array of Strings representing the roles to filter users by their assigned roles.
     * @param userName    a String representing the username to filter users by their username.
     * @param pageable    a Pageable object containing pagination information (e.g., page number, page size, sorting).
     *
     * @return a Page object containing a paginated result of Map<String, Object> entries,
     *         where each Map represents a row of user data retrieved from the query.
     *
     * This method uses a native SQL query (specified by the GET_USERS_WITH_SUPER_ADMINS_NATIVE constant)
     * to retrieve user data, including super admin users, filtered by the provided criteria such as
     * tenant IDs, roles, search term, and username. The results are returned in a paginated format
     * based on the provided Pageable parameter.
     *
     */
    @Query(value = GET_USERS_WITH_SUPER_ADMINS_NATIVE, countQuery = GET_USERS_WITH_SUPER_ADMINS_NATIVE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getUsersWithSuperAdminsNative(@Param("query") UsersWithSuperAdminsNativeQueryParams query,
                                                            Pageable pageable);

    /**
     * Same as {@link #getUsersWithSuperAdminsNative}, narrowed to the given chiefdoms — for a geo-scoped
     * (AM) caller who also satisfies the superAdminUsers conditions.
     */
    @Query(value = GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_CHIEFDOM_SCOPE,
            countQuery = GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_CHIEFDOM_SCOPE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getUsersWithSuperAdminsNativeWithChiefdomScope(
            @Param("query") UsersWithSuperAdminsNativeQueryParams query,
            @Param("chiefdomIds") List<Long> chiefdomIds, Pageable pageable);

    /**
     * Same as {@link #getUsersWithSuperAdminsNative}, narrowed to the given districts — for a geo-scoped
     * (DM/HO) caller, or an unrestricted caller filtering by district, who also satisfies the
     * superAdminUsers conditions.
     */
    @Query(value = GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_DISTRICT_SCOPE,
            countQuery = GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_DISTRICT_SCOPE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getUsersWithSuperAdminsNativeWithDistrictScope(
            @Param("query") UsersWithSuperAdminsNativeQueryParams query,
            @Param("districtIds") List<Long> districtIds, Pageable pageable);

    /**
     * <p>
     * Executes a native SQL query to retrieve a paginated list of users based on various filtering criteria.
     * The query fetches user data, including roles, tenant IDs, and country information, and returns the result
     * in a pageable format.
     * </p>
     *
     * @param tenantIds   a Set of tenant IDs to filter the users by their associated tenant(s).
     * @param searchTerm  a String term to search within the user data (e.g., username, name).
     * @param countryId   a Long representing the country ID to filter users by their associated country.
     * @param roles       an array of Strings representing roles to filter users by their assigned roles.
     * @param cfrRoles    an array of Strings representing specific CFR roles to filter users.
     * @param pageable    a Pageable object containing pagination information (e.g., page number, size).
     *
     * @return a Page object containing a paginated result of Map<String, Object> entries,
     *         where each map represents a row of user data retrieved from the query.
     *
     * This method uses a native SQL query (specified by the GET_USERS_NATIVE constant) to fetch user data
     * based on the provided filtering criteria, such as tenant IDs, search terms, country ID, roles, and CFR roles.
     * It returns the results in a paginated format using the Pageable parameter, which determines the page size
     * and sorting behavior.
     *
     */
    @Query(value = GET_USERS_NATIVE, countQuery = GET_USERS_NATIVE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getUsersnative(@Param("tenantIds") Long[] tenantIds, @Param("searchTerm") String searchTerm, @Param("countryId") Long countryId,
                                             @Param("roles") String[] roles, @Param("notInRoles") String[] notInRoles, @Param("cfrRoles") String[] cfrRoles,
                                             @Param("isFacilityUsersOnly") boolean isFacilityUsersOnly,
                                             @Param(Constants.INCLUDES_DISABLED) boolean includesDisabled,
                                             @Param("loggedInUserId") Long loggedInUserId,
                                             @Param("applyRoleLevelFilter") boolean applyRoleLevelFilter,
                                             @Param("viewerRoleLevel") Long viewerRoleLevel,
                                             @Param("includeLoggedInUser") boolean includeLoggedInUser,
                                             Pageable pageable);

    @Query(value = GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE, countQuery = GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getUsersnativeWithChiefdomScope(@Param("tenantIds") Long[] tenantIds, @Param("searchTerm") String searchTerm,
                                                              @Param("countryId") Long countryId, @Param("roles") String[] roles,
                                                              @Param("notInRoles") String[] notInRoles, @Param("cfrRoles") String[] cfrRoles,
                                                              @Param("isFacilityUsersOnly") boolean isFacilityUsersOnly,
                                                              @Param(Constants.INCLUDES_DISABLED) boolean includesDisabled,
                                                              @Param("chiefdomIds") List<Long> chiefdomIds,
                                                              @Param("loggedInUserId") Long loggedInUserId,
                                                              @Param("applyRoleLevelFilter") boolean applyRoleLevelFilter,
                                                              @Param("viewerRoleLevel") Long viewerRoleLevel,
                                                              @Param("includeLoggedInUser") boolean includeLoggedInUser,
                                                              Pageable pageable);

    @Query(value = GET_USERS_NATIVE_WITH_DISTRICT_SCOPE, countQuery = GET_USERS_NATIVE_WITH_DISTRICT_SCOPE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getUsersnativeWithDistrictScope(@Param("tenantIds") Long[] tenantIds, @Param("searchTerm") String searchTerm,
                                                              @Param("countryId") Long countryId, @Param("roles") String[] roles,
                                                              @Param("notInRoles") String[] notInRoles, @Param("cfrRoles") String[] cfrRoles,
                                                              @Param("isFacilityUsersOnly") boolean isFacilityUsersOnly,
                                                              @Param(Constants.INCLUDES_DISABLED) boolean includesDisabled,
                                                              @Param("districtIds") List<Long> districtIds,
                                                              @Param("loggedInUserId") Long loggedInUserId,
                                                              @Param("applyRoleLevelFilter") boolean applyRoleLevelFilter,
                                                              @Param("viewerRoleLevel") Long viewerRoleLevel,
                                                              @Param("includeLoggedInUser") boolean includeLoggedInUser,
                                                              Pageable pageable);

    /**
     * Same as {@link #getUsersnativeWithChiefdomScope}, additionally narrowed to the health facilities the
     * caller selected. Used when a geo-scoped (AM) caller filters by facility: the org-based tenant filter
     * cannot be applied on top of the chiefdom scope without dropping users who have no user_organization
     * row, so the facility selection is applied through USER_FACILITY_SUBQUERY instead.
     */
    @Query(value = GET_USERS_NATIVE_WITH_CHIEFDOM_AND_FACILITY_SCOPE,
            countQuery = GET_USERS_NATIVE_WITH_CHIEFDOM_AND_FACILITY_SCOPE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getUsersnativeWithChiefdomAndFacilityScope(@Param("tenantIds") Long[] tenantIds,
                                                                        @Param("searchTerm") String searchTerm,
                                                                        @Param("countryId") Long countryId,
                                                                        @Param("roles") String[] roles,
                                                                        @Param("notInRoles") String[] notInRoles,
                                                                        @Param("cfrRoles") String[] cfrRoles,
                                                                        @Param("isFacilityUsersOnly") boolean isFacilityUsersOnly,
                                                                        @Param(Constants.INCLUDES_DISABLED) boolean includesDisabled,
                                                                        @Param("chiefdomIds") List<Long> chiefdomIds,
                                                                        @Param("facilityTenantIds") List<Long> facilityTenantIds,
                                                                        @Param("loggedInUserId") Long loggedInUserId,
                                                                        @Param("applyRoleLevelFilter") boolean applyRoleLevelFilter,
                                                                        @Param("viewerRoleLevel") Long viewerRoleLevel,
                                                                        @Param("includeLoggedInUser") boolean includeLoggedInUser,
                                                                        Pageable pageable);

    /**
     * Same as {@link #getUsersnativeWithDistrictScope}, additionally narrowed to the health facilities the
     * caller selected. Used when a geo-scoped (DM/HO) caller filters by facility - see
     * {@link #getUsersnativeWithChiefdomAndFacilityScope} for why the org tenant filter is not reused.
     */
    @Query(value = GET_USERS_NATIVE_WITH_DISTRICT_AND_FACILITY_SCOPE,
            countQuery = GET_USERS_NATIVE_WITH_DISTRICT_AND_FACILITY_SCOPE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getUsersnativeWithDistrictAndFacilityScope(@Param("tenantIds") Long[] tenantIds,
                                                                        @Param("searchTerm") String searchTerm,
                                                                        @Param("countryId") Long countryId,
                                                                        @Param("roles") String[] roles,
                                                                        @Param("notInRoles") String[] notInRoles,
                                                                        @Param("cfrRoles") String[] cfrRoles,
                                                                        @Param("isFacilityUsersOnly") boolean isFacilityUsersOnly,
                                                                        @Param(Constants.INCLUDES_DISABLED) boolean includesDisabled,
                                                                        @Param("districtIds") List<Long> districtIds,
                                                                        @Param("facilityTenantIds") List<Long> facilityTenantIds,
                                                                        @Param("loggedInUserId") Long loggedInUserId,
                                                                        @Param("applyRoleLevelFilter") boolean applyRoleLevelFilter,
                                                                        @Param("viewerRoleLevel") Long viewerRoleLevel,
                                                                        @Param("includeLoggedInUser") boolean includeLoggedInUser,
                                                                        Pageable pageable);

    /**
     * Unrestricted (SUPER_ADMIN/SUPER_USER) admin-user list on the COMMUNITY app, with no district filter.
     */
    @Query(value = GET_ALL_USERS_NATIVE, countQuery = GET_ALL_USERS_NATIVE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getAllUsersNative(@Param("tenantIds") Long[] tenantIds, @Param("searchTerm") String searchTerm,
                                                @Param("countryId") Long countryId, @Param("roles") String[] roles,
                                                @Param("phoneNumber") Long phoneNumber,
                                                @Param(Constants.INCLUDES_DISABLED) boolean includesDisabled,
                                                @Param("userIds") Set<Long> userIds,
                                                @Param("isSuperUser") boolean isSuperUser,
                                                Pageable pageable);

    /**
     * Unrestricted (SUPER_ADMIN/SUPER_USER) admin-user list on the COMMUNITY app, filtered by district.
     */
    @Query(value = GET_ALL_USERS_NATIVE_WITH_DISTRICT_SCOPE, countQuery = GET_ALL_USERS_NATIVE_WITH_DISTRICT_SCOPE_COUNT, nativeQuery = true)
    Page<Map<String, Object>> getAllUsersNativeWithDistrictScope(@Param("tenantIds") Long[] tenantIds, @Param("searchTerm") String searchTerm,
                                                @Param("countryId") Long countryId, @Param("roles") String[] roles,
                                                @Param("phoneNumber") Long phoneNumber,
                                                @Param(Constants.INCLUDES_DISABLED) boolean includesDisabled,
                                                @Param("userIds") Set<Long> userIds,
                                                @Param("isSuperUser") boolean isSuperUser,
                                                @Param("districtIds") List<Long> districtIds,
                                                Pageable pageable);

    /**
     * Gets a user by username and phonenumber.
     *
     * @param username
     * @param phoneNumber
     * @return User
     */
    @Query(value = GET_USERNAME_AND_PHONE_NUMBER_OR_EMAIL)
    User getUserByUsernameOrPhoneNumberOrEmail(@Param("username") String username, @Param("phoneNumber") String phoneNumber,@Param("email") String email, @Param("countryCode") String countryCode);

    /**
     * Gets a users by usernames and phonenumbers.
     *
     * @param username
     * @param phoneNumber
     * @return List<User>
     */
    @Query(value = GET_USERNAME_AND_PHONE_NUMBER_IN)
    List<User> getUsersByUsernameOrPhoneNumber(@Param("usernames") List<String> username,
                                               @Param("phoneNumbers") List<String> phoneNumber);

    /**
     * Gets a list super admins
     *
     * @param roleSuperAdmin
     * @param searchTerm
     * @param pageable
     * @return Page<User>
     */
    @Query(value = SUPER_ADMIN_USERS)
    Page<User> getSuperAdminUsers(@Param("roleName") String roleSuperAdmin, @Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Gets User by username
     *
     * @param username
     * @return User
     */
    @Query(value = GET_USER_BY_USERNAME_ISACTIVE)
    User getUserByUsername(@Param("username") String username, @Param("isActive") boolean isActive);


    /**
     * Finds a user by phone number.
     *
     * @param phoneNumber
     * @return User
     */
    User findByPhoneNumberAndIsDeletedFalse(String phoneNumber);

    /**
     * Finds a user by id and isactive false.
     *
     * @param id
     * @return UserResponseDTO
     */
    User findByIdAndIsActiveFalse(Long id);

    /**
     * Finds a user by phone number and country code.
     *
     * @param phoneNumber
     * @param countryCode
     * @return User
     */
    User findByPhoneNumberAndCountryCodeAndIsDeletedFalse(String phoneNumber, String countryCode);

    /**
     * Gets a user by roleName.
     *
     * @param roleName
     * @param tenantIds
     * @return List<User>
     */
    @Query(value = GET_USERS_BY_ROLE)
    List<User> getUsersByRoleName(@Param("roleName") String roleName, @Param("tenantIds") Set<Long> tenantIds);


    /**
     * Fetches all users from the database that have any of the roles specified.
     *
     * @param roleNames A list of role names to filter users by.
     * @return List<User> - Returns a list of User entities that have any of the specified roles.
     */
    @Query(value = GET_ALL_USERS_BY_ROLES)
    List<User> findAllByRoleNames(@Param("roleNames") List<String> roleNames);

    String GET_ALL_USERS_BY_VILLAGES = "select distinct user FROM User user" +
            " join user.villages as village WHERE village.id in (:villageIds)" +
            " AND user.isDeleted=false AND user.isActive=true AND user.id != :id";

    /**
     * Fetches active, non-deleted users linked to any of the given villages (excluding one user id).
     *
     * @param villageIds village primary keys
     * @param id         user id to exclude from results
     * @return users matching the village filter
     */
    @Query(value = GET_ALL_USERS_BY_VILLAGES)
    List<User> findAllByVillageIds(@Param("villageIds") Set<Long> villageIds, @Param("id") Long id);

    /**
     * Active Shasthya Kormi users assigned to any of the given villages and linked to the tenant organization.
     */
    String GET_SHASTHYA_KORMI_USERS_BY_VILLAGE_IDS =
    "select distinct u.* from \"user\" u "
            + "join user_village uv on uv.user_id = u.id "
            + "join user_role ur on ur.user_id = u.id "
            + "join role r on r.id = ur.role_id "
            + "where uv.village_id in (:villageIds) "
            + "and uv.is_active = true and uv.is_deleted = false "
            + "and r.name = :skRoleName "
            + "and u.is_deleted = false "
            + "and u.is_active = true "
            + "and u.id <> :excludeUserId";

    @Query(value = GET_SHASTHYA_KORMI_USERS_BY_VILLAGE_IDS, nativeQuery = true)
    List<User> findActiveShasthyaKormiUsersByVillageIdsAndTenant(
            @Param("villageIds") Set<Long> villageIds,
            @Param("skRoleName") String skRoleName,
            @Param("excludeUserId") Long excludeUserId);

    /**
     * Active Program Organizer users assigned to any of the given villages (unions). Feeds the
     * Program Organizer field on the Shasthya Kormi form.
     */
    String GET_PROGRAM_ORGANIZER_USERS_BY_VILLAGE_IDS =
    "select distinct u.* from \"user\" u "
            + "join user_village uv on uv.user_id = u.id "
            + "join user_role ur on ur.user_id = u.id "
            + "join role r on r.id = ur.role_id "
            + "where uv.village_id in (:villageIds) "
            + "and uv.is_active = true and uv.is_deleted = false "
            + "and r.name = :poRoleName "
            + "and u.is_deleted = false "
            + "and u.is_active = true";

    @Query(value = GET_PROGRAM_ORGANIZER_USERS_BY_VILLAGE_IDS, nativeQuery = true)
    List<User> findActiveProgramOrganizerUsersByVillageIds(
            @Param("villageIds") Set<Long> villageIds,
            @Param("poRoleName") String poRoleName);

    /**
     * <p>
     * Active Shasthya Kormi users assigned to any of the given unions, for the Program Organizer
     * form's picker.
     * </p>
     *
     * <p>
     * Identical to {@link #GET_SHASTHYA_KORMI_USERS_BY_VILLAGE_IDS} but without its
     * {@code excludeUserId} clause. That clause exists for the PO/FO dashboard, which excludes the
     * caller; here the caller is an admin who is not in the list at all, and excluding anyone would
     * silently drop a taggable SK.
     * </p>
     */
    String GET_SHASTHYA_KORMI_USERS_FOR_PICKER =
    "select distinct u.* from \"user\" u "
            + "join user_village uv on uv.user_id = u.id "
            + "join user_role ur on ur.user_id = u.id "
            + "join role r on r.id = ur.role_id "
            + "where uv.village_id in (:villageIds) "
            + "and uv.is_active = true and uv.is_deleted = false "
            + "and r.name = :skRoleName "
            + "and u.is_deleted = false "
            + "and u.is_active = true";

    @Query(value = GET_SHASTHYA_KORMI_USERS_FOR_PICKER, nativeQuery = true)
    List<User> findActiveShasthyaKormiUsersByVillageIds(
            @Param("villageIds") Set<Long> villageIds,
            @Param("skRoleName") String skRoleName);

    /**
     * Fetches all users from the database that have the specified suite access.
     *
     * @param suiteAccessName The name of the suite access to filter users by.
     * @return List<User> - Returns a list of User entities that have the specified suite access.
     */
    @Query(value = GET_ALL_USERS_BY_SUITE_ACCESS)
    List<User> findAllBySuiteAccess(@Param("suiteAccessName") String suiteAccessName);

    /**
     * Fetches all users from the database that have any of the roles specified and belong to the specified tenant.
     *
     * @param roleNames A list of role names to filter users by.
     * @param tenantIds The ID of the tenant to filter users by.
     * @return List<User> - Returns a list of User entities that have any of the specified roles and belong to the specified tenant.
     */
    @Query(value = GET_ALL_USERS_BY_TENANT_ID_AND_ROLES)
    List<User> findAllByRoleNamesAndTenantId(@Param("roleNames") List<String> roleNames, @Param("tenantIds") List<Long> tenantIds);

    /**
     * Fetches all users from the database that have any of the roles specified and belong to the specified tenant.
     *
     * @param tenantIds The ID of the tenant to filter users by.
     * @return List<User> - Returns a list of User entities that have any of the specified roles and belong to the specified tenant.
     */
    @Query(value = GET_ALL_USERS_BY_TENANT_ID)
    List<User> findAllByTenantId(@Param("tenantIds") List<Long> tenantIds);

    /**
     * Finds user by organization  id.
     *
     * @param tenantId
     * @param b
     * @param c
     * @return
     */
    List<User> findByOrganizations_IdAndIsDeletedAndIsActive(Long tenantId, boolean b, boolean c);

    /**
     * Gets users by role names and id.
     *
     * @param roleName
     * @param tenantIds
     * @param userIds
     * @return
     */
    @Query(value = GETS_BY_ROLE_OR_ID)
    List<User> getUserByRoleOrId(@Param("roleName") String roleName, @Param("tenantIds") List<Long> tenantIds, @Param("userIds") List<Long> userIds);

    /**
     * Get mapped user to PeerSupervisor
     * @param userId user id
     * @return  supervisor
     */
    @Query(value = GET_PEER_SUPERVISOR_BY_USERID, nativeQuery = true)
    User getPeerSupervisorsByUserId(@Param("userId")Long userId);

    /**
     * Get mapped user to PeerSupervisor
     *
     * @param l supervisor id
     * @return List of users
     */
    @Query(value = GET_PEER_SUPERVISOR_MAPPED_USERS_WITH_PAGINATION, nativeQuery = true)
    Page<Map<String, Object>> getUsersMappedToPeerSupervisorWithPagination(@Param("userId") Long l,
                                                                           @Param("userIds") Set<Long> userIds,
                                                                           @Param("villageIds") Set<Long> villageIds,
                                                                           Pageable pageable);

    /**
     * <p>
     * This method find active user with Forget password short token.
     * </p>
     *
     * @param token {@link String} - Forgot password Short token
     * @return {@link User} - User Entity
     */
    User findByForgetPasswordShortTokenAndIsDeletedFalseAndIsActiveTrue(String token);

    /**
     * <p>
     * This method is used to get the users by an tenants ids.
     * </p>
     *
     * @param tenantIds {@link List<Long>} The request contains necessary information
     *                  to get the users
     * @return {@link List<User>} Return the list users details
     */
    @Query(value = GET_USERS_BY_TENANT_IDS)
    public List<User> findUsersByTenantIds(@Param(Constants.TENANT_IDS) List<Long> tenantIds,
                                           @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * <p>
     * This method is used to get the list of distinct users of given search term
     * and list of tenant ids with pageable from the database who are all
     * blocked and not deleted.
     * </p>
     *
     * @param tenantIds  {@link List<Long>} The list of tenantIds that belongs to the users who are locked is given
     * @param searchTerm {@link String} The term or keyword that is being searched for in the query to filter the
     *                   results is given
     * @param pageable   {@link Pageable} The pagination information that contains information such as the page number,
     *                   page size, sorting criteria, and more is given
     * @return {@link List<User>} The list of locked users for given search term, list of tenant ids and pagination
     * is retrieved and returned from database
     */
    @Query(value = GET_LOCKED_USERS)
    public Page<User> getLockedUsers(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
                                     @Param(Constants.TENANT_IDS) List<Long> tenantIds, Pageable pageable);

    /**
     * <p>
     * This method is used to get the list of users of given search term with pageable
     * from the database who are all blocked and not deleted.
     * </p>
     *
     * @param searchTerm {@link String} The term or keyword that is being searched for in the query to filter the results is given
     * @param pageable   {@link Pageable} The pagination information that contains information such as the page number,
     *                   page size, sorting criteria, and more is given
     * @return {@link List<User>} The list of blocked users for given search term and pagination is retrieved and
     * returned from database
     */
    @Query(value = GET_BLOCKED_USERS)
    public Page<User> getBlockedUsers(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, Pageable pageable);


    /**
     * Gets a user by roleName.
     *
     * @param roleName
     * @return List<User>
     */
    @Query(value = GET_USERS_BY_ROLENAME)
    List<User> getUsersByRole(@Param("roleName") String roleName);

    /**
     * <p>
     * Validates a user by its user name and return it if exists.
     * </p>
     *
     * @param email user name
     * @return User entity.
     */
    public User findByUsernameIgnoreCaseAndIsDeletedFalse(String username);



    /**
     * <p>
     * Validates a user by its email and return it if exists.
     * </p>
     *
     * @param email email
     * @return User entity.
     */
    public User findByEmailIgnoreCaseAndIsDeletedFalse(String email);

    /**
     * Finds users whose email (case-insensitive) is in the given list.
     * Caller should pass lowercased emails for correct matching.
     *
     * @param emails list of lowercased email values
     * @return list of users with matching email (non-deleted, active)
     */
    @Query("FROM User u WHERE LOWER(u.email) IN :emails AND u.isDeleted = false AND u.isActive = true")
    List<User> findUsersByEmailInIgnoreCaseAndIsDeletedFalse(@Param("emails") List<String> emails);

    /**
     * <p>
     * Retrieves a list of users based on the specified role IDs, tenant ID, and an optional search term.
     * </p>
     *
     * @param roleIds    the list of role IDs to filter users by.
     * @param tenantId   the tenant ID to filter users by.
     * @param searchTerm an optional search term to further filter users.
     * @return a list of users matching the specified criteria.
     */
    @Query(value = GET_USERS_BY_ROLE_IDS)
    public List<User> findUsersByRoleIdS(@Param("roleIds") List<Long> roleIds, @Param("tenantId") Long tenantId,
                                         @Param("searchTerm") String searchTerm);

    /**
     * Retrieves active users for the given role ids.
     *
     * @param roleIds list of role ids.
     * @return matching active users.
     */
    @Query(value = GET_USERS_BY_ROLE_IDS_ONLY)
    List<User> findUsersByRoleIds(@Param("roleIds") List<Long> roleIds);

    /**
     * Retrieves active users for the given role ids and chiefdom id.
     * For PO/FO users, filtering is applied from user_chiefdom mapping and
     * for SK users, filtering is applied from village to chiefdom mapping.
     *
     * @param roleIds    list of role ids.
     * @param chiefdomId chiefdom (upazila) id.
     * @return matching active users.
     */
    @Query(value = GET_USERS_BY_ROLE_IDS_AND_CHIEFDOM_ID)
    List<User> findUsersByRoleIdsAndChiefdomId(@Param("roleIds") List<Long> roleIds,
                                                @Param("chiefdomId") Long chiefdomId);

    /**
     * Retrieves active users for the given role ids assigned to any of the given branches.
     *
     * @param roleIds   list of role ids.
     * @param branchIds list of branch ids.
     * @return matching active users.
     */
    @Query(value = GET_USERS_BY_ROLE_IDS_AND_BRANCH_IDS)
    List<User> findUsersByRoleIdsAndBranchIds(@Param("roleIds") List<Long> roleIds,
                                              @Param("branchIds") List<Long> branchIds);

    /**
     * <p>
     * Retrieves a list of all the linked chw users based on the specified peer supervisor id.
     * </p>
     *
     * @param userId   the peer supervisor id.
     * @param pageable {@link Pageable} The pagination information that contains information such as the page number,
     *                 page size, sorting criteria, and more is given
     * @return returns a list of all the linked chw users based on the specified peer supervisor id.
     */
    @Query(value = GET_PEER_SUPERVISOR_USERS_WITH_PAGINATION, nativeQuery = true)
    Page<Map<String, Object>> getChwsByPeerSupervisors(@Param("userId") Long userId, Pageable pageable);

    /**
     * <p>
     *  Retrieves a list of all the linked healFacility users based on the specified organizationId.
     * </p>
     *
     * @param tenantId  organizationId
     * @return          list of all the linked healFacility users
     */
    @Query(value = GET_HEALTH_FACILITY_USERS, nativeQuery = true)
    List<User> findAllUsersInHealthFacility(@Param(Constants.TENANT_IDS_CLAIM) Long tenantId, @Param(Constants.IS_ACTIVE) Boolean isActive);

    /**
     * <p>
     * This method used to retrieve not deleted user based on given id.
     * </p>
     *
     * @param id the user id is given.
     * @return the user based on the given user id is returned.
     */
    User findByIdAndIsDeletedFalse(Long id);

    /**
     * <p>
     *     This method used to retrieve user based on the userUnitId.
     * </p>
     * @param userUnitId the user unit id.
     * @return the user based on the userUnitId.
     */
//    User findByUserUnitIdAndIsDeletedFalse(String userUnitId);

    /**
     * <p>
     *     This method returns the user based on the user unit id not in user id.
     * </p>
     *
     * @param userUnitId the request user unit id
     * @param id the user id.
     * @return the user based on the user unit id and not in user id.
     */
//    User findByUserUnitIdAndIdNotAndIsDeletedFalse(String userUnitId, Long id);

    /**
     * Active users matching any of the given FHIR Practitioner ids, with roles eagerly loaded.
     */
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles "
            + "WHERE u.fhirId IN :fhirIds AND u.isDeleted = false")
    List<User> findByFhirIdInAndIsDeletedFalseWithRoles(@Param("fhirIds") Collection<String> fhirIds);
}
