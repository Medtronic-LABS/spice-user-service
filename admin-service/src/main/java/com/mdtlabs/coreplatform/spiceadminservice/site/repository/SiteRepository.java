package com.mdtlabs.coreplatform.spiceadminservice.site.repository;

import java.util.List;
import java.util.Map;
import java.util.Set;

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
            + "as site where lower(site.name)"
            + " LIKE CONCAT('%',lower(:searchTerm),'%') AND site.isDeleted=false AND "
            + "site.tenantId in (:tenantIds)";

    public static String GET_SITE_LIST = "select site from Site as site where (:searchTerm is null "
            + "or lower(site.name) LIKE CONCAT('%',lower(:searchTerm),'%')) and (:countryId is null or "
            + "site.countryId=:countryId) and (:operatingUnitId is null or site.operatingUnit.id=:operatingUnitId) "
            + "and (:accountId is null or site.accountId=:accountId) AND site.isDeleted=false AND site.isActive=true";

    public static String GET_SITE_LIST_COUNT = "select count(site.id) from Site as site where (:searchTerm is null "
            + "or lower(site.name) LIKE CONCAT('%',lower(:searchTerm),'%')) and (:countryId is null or "
            + "site.countryId=:countryId) and (:operatingUnitId is null or site.operatingUnit.id=:operatingUnitId) "
            + "and (:accountId is null or site.accountId=:accountId) AND site.isDeleted=false AND site.isActive=true";

    public static String GET_BY_OPERATING_UNIT_AND_IS_DELETED_FALSE = "select site from Site "
            + "as site where"
            + " site.isDeleted=false AND "
            + "site.operatingUnit.id=:operatingUnitId";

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

    public static String GET_SITE = "select site from Site as site where (:countryId is null or site.countryId=:countryId) "
            + "AND (:accountId is null or site.accountId=:accountId) AND (:operatingUnitId is null or site.operatingUnit.id =:operatingUnitId) "
            + "AND site.isDeleted=false AND site.isActive=:isActive";

    public static String COUNT_BY_COUNTRY_IDS = "select site.countryId, count(site.id) from Site as site where "
            + "site.countryId in (:countryIds) AND site.isDeleted=false AND site.isActive=true group by site.countryId";

    public static String COUNT_BY_ACCOUNT_IDS = "select site.accountId, count(site.id) from Site as site where "
            + "site.accountId in (:accountIds) AND site.isDeleted=false AND site.isActive=true group by site.accountId";

    public static String COUNT_BY_OU_IDS = "select site.operatingUnit.id, count(site.id) from Site as site where "
        + "site.operatingUnit.id in (:operatingUnitIds) AND site.isDeleted=false AND site.isActive=true group by site.operatingUnit.id";

    String COUNT_BY_COUNTRY_OU_ID = "SELECT site.accountId as accountId, COUNT(site.id) AS count FROM Site as site "
            + "WHERE (:countryId is null OR site.countryId=:countryId)  AND (:operatingUnitId is null OR site.operatingUnit.id="
            + ":operatingUnitId) AND site.isDeleted=false AND site.isActive=:isActive GROUP BY site.accountId";

	public boolean existsByName(String name);

	/**
	 * Gets list of sites based on list of tenant Ids.
	 *
	 * @param tenants list of tenant IDs
	 * @return List of site entities
	 */
    public List<Site> findByIsDeletedFalseAndTenantIdIn(List<Long> tenants);


	/**
	 * Gets list of sites based on oeprating unit Id.
	 *
	 * @param operatingUnitId Operating unit ID
	 * @return List of site entities
	 */
    @Query(value = GET_BY_OU_ID)
    public List<Site> findByOperatingUnitIdAndIsDeletedFalse(@Param(Constants.OPERATING_UNIT_ID) Long operatingUnitId);

    /**
     * Gets a site using id and isDeleted fields.
     *
     * @param siteId site id
     * @return Site entity
     */
    public Site findByIdAndIsDeletedFalse(Long siteId);

    /**
     * Get site list based on the tenants.
     *
     * @param searchTerm
     * @param tenants
     * @param pageable
     * @return
     */
    @Query(value = GET_ALL_SITE_BY_TENANTS)
    List<Site> getSiteByTenants(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
                                @Param(Constants.TENANT_IDS) List<Long> tenants, Pageable pageable);

    /**
     * To get count of all operating units.
     *
     * @return int - count of operating units
     */
    int countByIsDeletedFalse();

    /**
     * Get site list count based on account, OU, country id.
     *
     * @param searchTerm
     * @param countryId
     * @param accountId
     * @param opreatingUnitId
     * @return Site list count
     */
    @Query(value = GET_SITE_LIST_COUNT)
    int getAllSiteCount(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
                        @Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.ACCOUNT_ID) Long accountId,
                        @Param(Constants.OPERATING_UNIT_ID) Long opreatingUnitId);

    /**
     * Get site list based on account, OU, country id.
     *
     * @param searchTerm
     * @param countryId
     * @param accountId
     * @param opreatingUnitId
     * @param pageable
     * @return List Of all sites
     */
    @Query(value = GET_SITE_LIST)
    List<Site> getAllSite(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
                          @Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.ACCOUNT_ID) Long accountId,
                          @Param(Constants.OPERATING_UNIT_ID) Long opreatingUnitId, Pageable pageable);

    /**
     * Get site list based on OU id and is_deleted false.
     *
     * @param operatingUnitId
     * @return List of all sites
     */
    @Query(value = GET_BY_OPERATING_UNIT_AND_IS_DELETED_FALSE)
    List<Site> getByOperatingunitAndIsDeletedFalse(@Param(Constants.OPERATING_UNIT_ID) Long operatingUnitId);

    /**
     * Return the count of sites using countryId, isDeleted and isActive fields.
     *
     * @param countryId - country Id
     * @param isActive - isActive
     * @return integer - count of operting units
     * @author Niraimathi S
     */
    @Query(value = COUNT_BY_COUNTRY_ACCOUNT_OU_ID)
    Integer getCount(@Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.ACCOUNT_ID) Long accountId,
                     @Param(Constants.OPERATING_UNIT_ID) Long operaitngUnitId, @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * Gets Lsit of sites based on country Id, account Id or operating unit Id.
     *
     * @param countryId - country Id
     * @param accountId - Account Id
     * @param operaitngUnitId - OperatingUnit Id
     * @param isActive - isActive Status
     * @return List(Site) - List of Site entities
     * @author Niraimathi S
     */
    @Query(value = GET_SITE)
    public List<Site> findSite(@Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.ACCOUNT_ID) Long accountId,
                               @Param(Constants.OPERATING_UNIT_ID) Long operaitngUnitId, @Param(Constants.IS_ACTIVE) boolean isActive);

    /**
     * Gets count of sites based on countryId.
     *
     * @param countryIds - List of country Ids
     * @return Map(String, Object) - count of site
     * @author Niraimathi S
     */
    @Query(value = COUNT_BY_COUNTRY_IDS)
    public Map<Long, Integer> getCountByCountryIds(@Param(Constants.COUNTRY_IDS) List<Long> countryIds);

    /**
     * Gets count of site using accountIds.
     *
     * @param accountIds - List of accountIds
     * @return Map(String, Object) - count of site
     * @author Niraimathi S
     */
    @Query(value = COUNT_BY_ACCOUNT_IDS)
    public Map<Long, Integer> getCountByAccountIds(@Param(Constants.ACCOUNT_IDS) List<Long> accountIds);

    /**
     * Gets count of sites using operating unit Ids.
     *
     * @param operatingUnitIds - list of operating unit Ids.
     * @return Map(String, Object) - count of site
     * @author Niraimathi S
     */
    @Query(value = COUNT_BY_OU_IDS)
    public Map<Long, Integer> getCountByOperatingUnitIds(
            @Param(Constants.OPERATING_UNIT_IDS) List<Long> operatingUnitIds);

    /**
     * To find site by its Id and tenantId.
     *
     * @param id - site Id
     * @param tenantId - tenantId
     * @return Site - Site entity
     * @author Niraimathi S
     */
    public Site findByIdAndIsDeletedFalseAndTenantId(Long id, Long tenantId);

    /**
     * <p>
     *   To find List of sites by list of site IDs.
     * </p>
     *
     * @param ids {@link Set<Long>} List of site Ids
     * @return {@link Set<Site>} List of Site entity
     * @author Niraimathi S
     */
    public Set<Site> findByIdInAndIsDeletedFalse(Set<Long> ids);


	public Site findByRefId(String refId);

    /**
     * <p>
     *   To get the list of Counts of Sites grouped by account id for the given Country id.
     * </p>
     *
     * @param countryId {@link Long} country id
     * @param operatingUnitId {@link Long} operating unit Id
     * @param isActive True or false
     * @return {@link List<Map<String, Object>>} List of site counts
     */
    @Query(value = COUNT_BY_COUNTRY_OU_ID)
    List<Map<String, Object>> getSiteCounts(@Param(Constants.COUNTRY_ID) Long countryId,
                                             @Param(Constants.OPERATING_UNIT_ID) Long operatingUnitId,
                                             @Param(Constants.IS_ACTIVE) boolean isActive);
}
