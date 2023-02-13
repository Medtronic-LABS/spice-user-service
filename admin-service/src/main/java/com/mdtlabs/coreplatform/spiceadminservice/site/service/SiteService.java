package com.mdtlabs.coreplatform.spiceadminservice.site.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteUserDTO;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * <p>
 * This an interface class for site module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface SiteService {

    /**
     * <p>
     * To add a site.
     * </p>
     *
     * @param site - entity
     * @return Site entity
     */
    public Site addSite(Site site);

    /**
     * <p>
     * To get site details using its Id and tenantId.
     * </p>
     *
     * @param requestDto - request data containing searchTerm, etc.,
     * @return Map - map of site entities and site count.
     */
    public ResponseListDTO getSites(RequestDTO requestDto);

    /**
     * <p>
     * To update a site details.
     * </p>
     *
     * @param site entity
     * @return Site entity
     */
    public Site updateSite(Site site);

    /**
     * <p>
     * To activate or deactive a site.
     * </p>
     *
     * @param id             - site id
     * @param isActiveStatus - true or false
     * @return Site entity
     */
    public Site activateDeactivateSite(long id, boolean isActiveStatus);

    /**
     * <p>
     * Gets list of sites using tenantIds.
     * </p>
     *
     * @param tenants List of tenantIds
     * @return List of Site Entities.
     */
    public List<Site> getSitesByTenantIds(List<Long> tenants);

    /**
     * <p>
     * Gets list if sites based onperating unit Id.
     * </p>
     *
     * @param operatingUnitId operating unit Id.
     * @return List of Site Entities.
     */
    public List<Site> getSitesByOperatingUnitId(Long operatingUnitId);

    /**
     * <p>
     * Gets a site using id and isDeleted fields.
     * </p>
     *
     * @param siteId site id
     * @return Site entity
     */
    public Site getSiteById(Long siteId);

    /**
     * <p>
     * To get Count of Sites using countryId.
     * </p>
     *
     * @param countryId - country Id
     * @param isActive  - isActive
     * @return Integer - count of sites
     */
    public Integer getCount(Long countryId, Long accountId, Long operatingUnitId, boolean isActive);

    /**
     * <p>
     * To activate or deactivate list of sites based on its tenantIds.
     * </p>
     *
     * @param countryId - Country ID
     * @param accountId - Account ID
     * @param operatingUnitId - Operating Unit ID
     * @param isActive - isActive status
     * @return List - List of sites
     */
    public List<Long> activateOrDeactivateSites(Long countryId, Long accountId, Long operatingUnitId, boolean isActive);

    /**
     * <p>
     * To find List of sites by list of site IDs.
     * </p>
     *
     * @param ids - List of site Ids
     * @return Set(Site) - List of Site entity
     */
    public Set<Site> getSiteByIds(Set<Long> ids);

    /**
     * <p>
     * To add site admin user.
     * </p>
     *
     * @param user - account admin user details
     * @return User - User entity
     */
    public User addSiteAdmin(SiteUserDTO user);

    /**
     * <p>
     * To update site admin user.
     * </p>
     *
     * @param user - updated user details
     * @return User - user entity
     */
    public User updateSiteAdmin(SiteUserDTO user);

    /**
     * <p>
     * To delete site admin user.
     * </p>
     *
     * @param requestDto - request data containing user id and tenantId.
     * @return Boolean
     */
    public Boolean deleteSiteAdmin(CommonRequestDTO requestDto);

    /**
     * <p>
     * Get a site details based on its id and TenantId.
     * </p>
     *
     * @param requestDto - request data containing id and tenantID
     * @return SiteDetailsDTO - site details
     */
    public SiteDetailsDTO getSiteDetails(CommonRequestDTO requestDto);

    /**
     * <p>
     * Gets count of sites based on countryId.
     * </p>
     *
     * @param countryIds - List of country Ids
     * @return Map(String, Object) - count of site
     */
    public Map<Long, Integer> getCountByCountryIds(List<Long> countryIds);

    /**
     * <p>
     * Gets count of site using accountIds.
     * </p>
     *
     * @param accountIds - List of accountIds
     * @return Map(String, Object) - count of site
     */
    public List<Map<String, Object>> getCountByAccountIds(List<Long> accountIds);

    /**
     * <p>
     * Gets count of sites using operating unit Ids.
     * </p>
     *
     * @param operatingUnitIds - list of operating unit Ids.
     * @return Map(String, Object) - count of site
     */
    public Map<Long, Integer> getCountByOperatingUnitIds(List<Long> operatingUnitIds);

    /**
     * <p>
     * Gets site details by refId.
     * </p>
     *
     * @param refId - refIf of a site.
     * @return site entity
     */
    public Site getSiteByRefId(String refId);
    
    /**
     * <p>
     * Gets site details by CountrtId.
     * </p>
     *
     * @param CountrtId - CountrtId of a site.
     * @return site entity
     */    
    public List<Site> getSiteByCountry(CommonRequestDTO requestDTO);

    /**
     * <p>
     * To get the list of Counts of Sites grouped by account id for the given
     * Country id.
     * </p>
     *
     * @param countryId       {@link Long} country id
     * @param operatingUnitId {@link Long} operating unit Id
     * @param isActive        True or false
     * @return {@link List} List of site counts
     */
    public List<Map<String, Object>> getSiteCounts(Long countryId, List<Long> accountIds, boolean isActive);
    

    /**
     * <p>
     * To get the list of Counts of Sites grouped by operating unit ID.
     * </p>
     *
     * @param operatingUnitId {@link Long} operating unit Id
     * @param isActive        True or false
     * @return {@link List} List of site counts
     */
    public List<Map<String, Object>> getSiteCountByOperatingUnitIds(List<Long> operatingUnitIds, boolean isActive);

    /**
     * <p>
     * Gets site count by country ids.
     * </p>
     *
     * @param countryIds - list of country ids
     * @param booleanTrue - is active
     * @return List - list of site
     */
    public List<Map<String, Object>> getSiteCountByCountryIds(List<Long> list, Boolean booleanTrue);
}
