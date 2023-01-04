package com.mdtlabs.coreplatform.spiceadminservice.site.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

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
		+ "site.tenantId in (:tenants)";

	public static String GET_SITE_LIST = "select site from Site as site where (:searchTerm is null "
		+ "or lower(site.name) LIKE CONCAT('%',lower(:searchTerm),'%')) and (:countryId is null or "
		+ "site.countryId=:countryId) and (:opreatingUnitId is null or site.operatingunit.id=:opreatingUnitId) " 
		+ "and (:accountId is null or site.accountId=:accountId)";

	public static String GET_SITE_LIST_COUNT = "select count(site.id) from Site as site where (:searchTerm is null "
		+ "or lower(site.name) LIKE CONCAT('%',lower(:searchTerm),'%')) and (:countryId is null or "
		+ "site.countryId=:countryId) and (:opreatingUnitId is null or site.operatingunit.id=:opreatingUnitId) " 
		+ "and (:accountId is null or site.accountId=:accountId)";

	public static String GET_BY_OPERATING_UNIT_AND_IS_DELETED_FALSE = "select site from Site "
		+ "as site where"
		+ " site.isDeleted=false AND "
		+ "site.operatingunit.id=:operatingUnitId";
	
	public static String GET_BY_OU_ID = "select site from Site as site where site.operatingunit.id = :operatingUnitId"
	    + " AND site.isDeleted=false";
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
	public List<Site> findByOperatingUnitIdAndIsDeletedFalse(@Param("operatingUnitId") Long operatingUnitId);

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
	List<Site> getSiteByTenants(@Param("searchTerm") String searchTerm, @Param("tenants") List<Long> tenants, Pageable pageable);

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
	int getAllSiteCount(@Param("searchTerm") String searchTerm, @Param("countryId") Long countryId,
		@Param("accountId") Long accountId, @Param("opreatingUnitId") Long opreatingUnitId);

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
	List<Site> getAllSite(@Param("searchTerm") String searchTerm, @Param("countryId") Long countryId,
		@Param("accountId") Long accountId, @Param("opreatingUnitId") Long opreatingUnitId,	Pageable pageable);

	/**
	 * Get site list based on OU id and is_deleted false.
	 * 
	 * @param operatingUnitId
	 * @return List of all sites
	 */
	@Query(value = GET_BY_OPERATING_UNIT_AND_IS_DELETED_FALSE)
	List<Site> getByOperatingunitAndIsDeletedFalse(@Param("operatingUnitId") Long operatingUnitId);
}
