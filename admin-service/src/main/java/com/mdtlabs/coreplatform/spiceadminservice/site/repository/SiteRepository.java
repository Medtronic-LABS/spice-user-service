package com.mdtlabs.coreplatform.spiceadminservice.site.repository;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.Site;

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
public interface SiteRepository extends JpaRepository<Site, Long> {

    public static String GET_ALL_SITE_BY_TENANTS = "select site from Site "
        + "as site where lower(site.name) LIKE CONCAT('%',lower(:searchTerm),'%') AND site.isDeleted=false AND "
        + "site.tenantId in (:tenantIds)";

    public static String GET_SITE_LIST = "select site from Site as site where (:searchTerm is null "
        + "or lower(site.name) LIKE CONCAT('%',lower(:searchTerm),'%')) and (:countryId is null or "
        + "site.countryId=:countryId) and (:operatingUnitId is null or site.operatingUnit.id=:operatingUnitId) "
        + "and (:accountId is null or site.accountId=:accountId) AND site.isDeleted=false AND site.isActive=true";

    public static String GET_SITE_LIST_COUNT = "select count(site.id) from Site as site where (:searchTerm is null "
        + "or lower(site.name) LIKE CONCAT('%',lower(:searchTerm),'%')) and (:countryId is null or "
        + "site.countryId=:countryId) and (:operatingUnitId is null or site.operatingUnit.id=:operatingUnitId) "
        + "and (:accountId is null or site.accountId=:accountId) AND site.isDeleted=false AND site.isActive=true";

    public static String GET_BY_OPERATING_UNIT_AND_IS_DELETED_FALSE = "select site from Site as site where"
        + " site.isDeleted=false AND site.operatingUnit.id=:operatingUnitId";

    public static String GET_BY_OU_ID = "select site from Site as site where site.operatingUnit.id = :operatingUnitId"
        + " AND site.isDeleted=false";

    public static String COUNT_BY_COUNTRY_ACCOUNT_OU_ID = "select count(site.id) from Site as "
        + "site where (:countryId is null or site.countryId=:countryId) AND (:accountId "
        + "is null or site.accountId=:accountId) AND (:operatingUnitId is null or site.operatingUnit.id="
        + ":operatingUnitId) AND site.isDeleted=false AND site.isActive=:isActive";

    public static String COUNT_BY_COUNTRY_ACCOUNT_OU_IDS = "select site.id,count(site.id) from Site as "
        + "site where (:countryId is null or site.countryId=:countryId) AND (:accountId "
        + "is null or site.accountId=:accountId) AND (:operatingUnitId is null or site.operatingUnit.id="
        + ":operatingUnitId) AND site.isDeleted=false AND site.isActive=:isActive group by site.id";

    public static String GET_SITE = "select site from Site as site where (:countryId is null or "
        + "site.countryId=:countryId) AND (:accountId is null or site.accountId=:accountId) AND (:operatingUnitId "
        + "is null or site.operatingUnit.id =:operatingUnitId) AND site.isDeleted=false AND site.isActive=:isActive";

    public static String COUNT_BY_COUNTRY_IDS = "select site.countryId, count(site.id) from Site as site where "
        + "site.countryId in (:countryIds) AND site.isDeleted=false AND site.isActive=true group by site.countryId";

    public static String COUNT_BY_ACCOUNT_IDS = "select site.accountId as accountId, count(site.id) as count from Site as site where "
        + "site.accountId in (:accountIds) AND site.isDeleted=false AND site.isActive=true group by site.accountId";

    public static String COUNT_BY_OU_IDS = "select site.operatingUnit.id, count(site.id) from Site as site where "
        + "site.operatingUnit.id in (:operatingUnitIds) AND site.isDeleted=false AND site.isActive=true group by site.operatingUnit.id";
    
	public static String GET_SITES_BY_COUNTRY_TENANT = "select site from Site "
		+ "as site where lower(site.name)"
		+ " LIKE CONCAT('%',lower(:searchTerm),'%') AND site.isDeleted=false AND "
		+ "site.tenantId!=:tenantId AND (:countryId is null or site.countryId=:countryId)";

    public static String COUNT_BY_ACCOUNT_ID = "SELECT site.accountId as accountId, COUNT(site.id) AS count FROM "
        + "Site as site WHERE (:countryId is null or site.countryId=:countryId) AND site.accountId=:accountId AND "
        + "site.isDeleted=false AND site.isActive=:isActive GROUP BY site.accountId";
    
    public static String COUNT_BY_OU_ID = "SELECT site.operatingUnit.id as operatingUnitId, COUNT(site.id) AS count "
        + "FROM Site as site WHERE site.operatingUnit.id in :operatingUnitIds AND site.isDeleted=false AND "
        + "site.isActive=:isActive GROUP BY site.operatingUnit.id";
    public static String COUNT_BY_COUNTRY_OU_ID = "SELECT site.accountId as accountId, COUNT(site.id) AS count FROM "
        + "Site as site WHERE (:countryId is null OR site.countryId=:countryId)  AND (:operatingUnitId is null OR "
        + "site.operatingUnit.id=:operatingUnitId) AND site.isDeleted=false AND site.isActive=:isActive "
        + "GROUP BY site.accountId";
    
    public static String COUNT_BY_COUNTRY_ID = "SELECT site.countryId as countryId, COUNT(site.id) AS count "
        + "FROM Site as site WHERE site.countryId in :countryIds AND site.isDeleted=false AND "
        + "site.isActive=:booleanTrue GROUP BY site.countryId";

    /**
     * <p>
     * Gets list of sites based on list of tenant Ids.
     * </p>
     *
     * @param tenants list of tenant IDs
     * @return List of site entities
     */
    public List<Site> findByIsDeletedFalseAndTenantIdIn(List<Long> tenants);

    /**
     * <p>
     * Gets a site using id and isDeleted fields.
     * </p>
     *
     * @param siteId site id
     * @return Site entity
     */
    public Site findByIdAndIsDeletedFalse(Long siteId);

    /**
     * <p>
     * Get site list based on account, OU, country id.
     * </p>
     *
     * @param searchTerm - searchTerm to find sites
     * @param countryId - Country Id
     * @param accountId - Account Id
     * @param opreatingUnitId - Operating unit Id
     * @param pageable - Pagable object with pagination details
     * @return List Of all sites
     */
    @Query(value = GET_SITE_LIST)
    public Page<Site> getAllSite(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
        @Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.ACCOUNT_ID) Long accountId,
        @Param(Constants.OPERATING_UNIT_ID) Long opreatingUnitId, Pageable pageable);

    /**
     * <p>
     * Get site list based on OU id and is_deleted false.
     * </p>
     *
     * @param operatingUnitId - Operating unit ID
     * @return List of all sites
     */
    @Query(value = GET_BY_OPERATING_UNIT_AND_IS_DELETED_FALSE)
    List<Site> getByOperatingunitAndIsDeletedFalse(@Param(Constants.OPERATING_UNIT_ID) Long operatingUnitId);

    /**
     * <p>
     * Return the count of sites using countryId, isDeleted and isActive fields.
     * </p>
     *
     * @param countryId - country Id
     * @param isActive - isActive
     * @return integer - count of operting units
     */
    @Query(value = COUNT_BY_COUNTRY_ACCOUNT_OU_ID)
    public Integer getCount(@Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.ACCOUNT_ID) Long accountId,
        @Param(Constants.OPERATING_UNIT_ID) Long operaitngUnitId, @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * <p>
     * Gets Lsit of sites based on country Id, account Id or operating unit Id.
     * </p>
     *
     * @param countryId - country Id
     * @param accountId - Account Id
     * @param operaitngUnitId - OperatingUnit Id
     * @param isActive - isActive Status
     * @return List(Site) - List of Site entities
     */
    @Query(value = GET_SITE)
    public List<Site> findSite(@Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.ACCOUNT_ID) Long accountId,
        @Param(Constants.OPERATING_UNIT_ID) Long operaitngUnitId, @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * <p>
     * Gets count of sites based on countryId.
     * </p>
     *
     * @param countryIds - List of country Ids
     * @return Map(String, Object) - count of site
     */
    @Query(value = COUNT_BY_COUNTRY_IDS)
    public Map<Long, Integer> getCountByCountryIds(@Param(Constants.COUNTRY_IDS) List<Long> countryIds);

    /**
     * <p>
     * Gets count of site using accountIds.
     * </p>
     *
     * @param accountIds - List of accountIds
     * @return Map(String, Object) - count of site
     */
    @Query(value = COUNT_BY_ACCOUNT_IDS)
    public List<Map<String, Object>> getCountByAccountIds(@Param(Constants.ACCOUNT_IDS) List<Long> accountIds);

    /**
     * <p>
     * Gets count of sites using operating unit Ids.
     * </p>
     *
     * @param operatingUnitIds - list of operating unit Ids.
     * @return Map(String, Object) - count of site
     */
    @Query(value = COUNT_BY_OU_IDS)
    public Map<Long, Integer> getCountByOperatingUnitIds(
        @Param(Constants.OPERATING_UNIT_IDS) List<Long> operatingUnitIds);

    /**
     * <p>
     * To find site by its Id and tenantId.
     * </p>
     *
     * @param id - site Id
     * @param tenantId - tenantId
     * @return Site - Site entity
     */
    public Site findByIdAndIsDeletedFalseAndTenantId(Long id, Long tenantId);

    /**
     * <p>
     *   To find List of sites by list of site IDs.
     * </p>
     *
     * @param ids {@link Set} List of site IDs
     * @return {@link Set} List of Site entity
     */
    public Set<Site> findByIdInAndIsDeletedFalse(Set<Long> ids);

    /**
     * <p>
     * This method gets a site details based on RefId value.
     * </p>
     *
     * @param refId - RefId of a Site
     * @return Site - Site Entity
     */
    public Site findByRefId(String refId);

    /**
     * <p>
     *   To get the list of Counts of Sites grouped by account id for the given Country id.
     * </p>
     *
     * @param countryId {@link Long} country id
     * @param operatingUnitId {@link Long} operating unit Id
     * @param isActive True or false
     * @return {@link List} List of site counts
     */
    @Query(value = COUNT_BY_ACCOUNT_ID)
    public List<Map<String, Object>> getSiteCounts(@Param(Constants.COUNTRY_ID) Long countryId,
        @Param(Constants.ACCOUNT_ID) List<Long> accountId, @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * <p>
     *   Finds a site based on its isActive status and ID.
     * </p>
     *
     * @param id - site ID
     * @param isActiveStatus - isActiveStatus
     * @return Site - site entity
     */
    public Site findByIdAndIsActive(long id, boolean isActiveStatus);

    /**
     * <p>
     *   To get the list of Counts of Sites grouped by account id for the given Country id.
     * </p>
     *
     * @param countryId {@link Long} country id
     * @param operatingUnitId {@link Long} operating unit Id
     * @param isActive True or false
     * @return {@link List} List of site counts
     */
    @Query(value = COUNT_BY_OU_ID)
    public List<Map<String, Object>> getSiteCountByOperatingUnitIds(
        @Param(Constants.OPERATING_UNIT_IDS) List<Long> operatingUnitId, @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * <p>
     * Gets site count by country ids.
     * </p>
     *
     * @param countryIds - list of country ids
     * @param booleanTrue - is active
     * @return List - list of site
     */
    @Query(value = COUNT_BY_COUNTRY_ID)
    public List<Map<String, Object>> getSiteCountByCountryIds(List<Long> countryIds, Boolean booleanTrue);

    /**
     * <p>
     *   Finds a site based on its isActive status and ID.
     * </p>
     *
     * @param searchTerm - search value
     * @param tenantId 
     * @param countryId 
     * @return Site - site entity
     */
    @Query(value = GET_SITES_BY_COUNTRY_TENANT)
    List<Site> getSiteByCountryAndTenant(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, Long tenantId, @Param(Constants.COUNTRY_ID) Long CountryId);
}
