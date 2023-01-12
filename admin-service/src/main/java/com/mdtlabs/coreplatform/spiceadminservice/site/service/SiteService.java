package com.mdtlabs.coreplatform.spiceadminservice.site.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteUserDTO;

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
     * To add a site.
     *
     * @param site - entity
     * @return Site entity
     * @author Jeyaharini T A
     */
    public Site addSite(Site site);

    /**
     * To get site list.
     *
     * @param requestDto - request data containing searchTerm, etc.,
     * @return Map - map of site entities and site count.
     * @author Gopinath
     */
    public Map<String, Object> getSites(RequestDTO requestDto);

    /**
     * To update a site.
     *
     * @param site entity
     * @return Site entity
     * @author Jeyaharini T A
     */
    public Site updateSite(Site site);

    /**
     * To activate or deactive a site.
     *
     * @param id - site id
     * @param isActiveStatus - true or false
     * @return Site entity
     * @author Jeyaharini T A
     */
    public Site activateDeactivateSite(long id, boolean isActiveStatus);

    /**
     * Gets list of sites using tenantIds.
     *
     * @param tenants List of tenantIds
     * @return List of Site Entities.
     * @author Niraimathi S
     */
    public List<Site> getSitesByTenantIds(List<Long> tenants);

    /**
     * Gets list if sites based onperating unit Id.
     *
     * @param operatingUnitId operating unit Id.
     * @return List of Site Entities.
     */
    public List<Site> getSitesByOperatingUnitId(Long operatingUnitId);

    /**
     * Gets a site using id and isDeleted fields.
     *
     * @param siteId site id
     * @return Site entity
     */
    public Site getSiteById(Long siteId);

    /**
     * To get Count of Sites using countryId
     *
     * @param countryId - country Id
     * @param isActive - isActive
     * @return Integer - count of sites
     * @author Niraimathi S
     */
    public Integer getCount(Long countryId, Long accountId, Long operatingUnitId, boolean isActive);

    /**
     * To activate or deactivate list of sites based on its tenantIds
     *
     * @param tenantIds - list of tenant Ids
     * @param isActive - isActive
     * @return Boolean - Activation Status
     * @author Niraimathi S
     */
    public List<Long> activateOrDeactivateSites(Long countryId, Long accountId, Long operatingUnitId,
                                                boolean isActive);

    /**
     * To find List of sites by list of site IDs.
     *
     * @param ids - List of site Ids
     * @return Set(Site) - List of Site entity
     * @author Niraimathi S
     */
    public Set<Site> getSiteByIds(Set<Long> ids);

    /**
     * To add site admin user.
     *
     * @param user - account admin user details
     * @return User - User entity
     * @author Niraimathi S
     */
    public User addSiteAdmin(SiteUserDTO user);

    /**
     * To update site admin user.
     *
     * @param user - updated user details
     * @return User - user entity
     * @author Niraimathi S
     */
    public User updateSiteAdmin(SiteUserDTO user);

    /**
     * To delete site admin user.
     *
     * @param requestDto - request data containing user id and tenantId.
     * @return Boolean
     * @author Niraimathi S
     */
    public Boolean deleteSiteAdmin(CommonRequestDTO requestDto);

    /**
     *
     * Get a site details based on its id and TenantId
     *
     * @param requestDTO - rquest data containing id and tenantID
     * @return SiteDetailsDTO - site details
     * @author Niraimathi S 
     */
    public SiteDetailsDTO getSiteDetails(CommonRequestDTO requestDTO);

    /**
     * Gets count of sites based on countryId.
     *
     * @param countryIds - List of country Ids
     * @return Map(String, Object) - count of site
     * @author Niraimathi S
     */
    public Map<Long, Integer> getCountByCountryIds(List<Long> countryIds);

    /**
     * Gets count of site using accountIds.
     *
     * @param accountIds - List of accountIds
     * @return Map(String, Object) - count of site
     * @author Niraimathi S
     */
    public Map<Long, Integer> getCountByAccountIds(List<Long> accountIds);

    /**
     * Gets count of sites using operating unit Ids.
     *
     * @param operatingUnitIds - list of operating unit Ids.
     * @return Map(String, Object) - count of site
     * @author Niraimathi S
     */
    public Map<Long, Integer> getCountByOperatingUnitIds(List<Long> operatingUnitIds);
    
    /**
     * Gets site details by refId.
     * 
     * @param refId
     * @return site entity
     */
    public Site getSiteByRefId(String refId);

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
    public List<Map<String, Object>> getSiteCounts(Long countryId,  Long operatingUnitId, boolean isActive);
}
