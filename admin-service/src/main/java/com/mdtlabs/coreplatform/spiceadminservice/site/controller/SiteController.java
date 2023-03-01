package com.mdtlabs.coreplatform.spiceadminservice.site.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteUserDTO;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.site.service.SiteService;

/**
 * <p>
 * This controller class maintains CRUD operation for site data.
 * </p>
 *
 * @author Jeyaharini T A created on Jun 30, 2022
 */

@RestController
@RequestMapping("/site")
@Validated
public class SiteController {

    @Autowired
    private SiteService siteService;
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     * To add a new site.
     * </p>
     *
     * @param site - esite ntity
     * @return Site entity
     */
    @PostMapping("/create")
    public Site addSite(@RequestBody SiteDTO siteDto) {
        return siteService.addSite(modelMapper.map(siteDto, Site.class));
    }

    /**
     * <p>
     * To update a site details.
     * </p>
     *
     * @param site entity
     * @return Site entity
     */
    @UserTenantValidation
    @PutMapping("/update")
    public SuccessResponse<Site> updateSite(@Valid @RequestBody SiteDTO siteDto) {
        return new SuccessResponse<>(SuccessCode.SITE_UPDATE,
                siteService.updateSite(modelMapper.map(siteDto, Site.class)), HttpStatus.OK);
    }

    /**
     * <p>
     * Get site list of cities based on searchTerm.
     * </p>
     *
     * @param requestDto - request data containing search term, pagination details,
     *                   etc.,
     * @return List(Map) - List of cities
     */
    @UserTenantValidation
    @PostMapping("/list-cities")
    public List<Map<String, String>> getCitiesList(@RequestBody RequestDTO requestDto) {
        return siteService.getCitiesList(requestDto);
    }

    /**
     * <p>
     * Get site list of getCityCoordinates based on locationId.
     * </p>
     *
     * @param requestDto - request data containing search term, pagination details,
     *                   etc.,
     * @return Map - location detatils
     */
    @UserTenantValidation
    @PostMapping("/get-city-coordinates")
    public Map<String, Object> getCityCoordinates(@RequestBody RequestDTO requestDto) {
        return siteService.getCityCoordinates(requestDto);
    }

    /**
     * <p>
     * Get site list based on organization id.
     * </p>
     *
     * @param requestDto - request data containing search term, pagination details,
     *                   etc.,
     * @return List(Site) - List of site Entities
     */
    @UserTenantValidation
    @PostMapping("/list")
    public SuccessResponse<List<SiteListDTO>> getSiteList(@RequestBody RequestDTO requestDto) {
        ResponseListDTO response = siteService.getSites(requestDto);
        return new SuccessResponse(SuccessCode.GET_SITE, response.getData(), response.getTotalCount(), HttpStatus.OK);
    }

    /**
     * <p>
     * Gets Sites based on operating unit Id.
     * </p>
     *
     * @param operatingUnitId operating unit Id
     * @return List of Site Entities
     */
    @GetMapping("/get-by-ou-id/{operatingUnitId}")
    public List<Site> getSitesByOperatingUnitId(@PathVariable(Constants.OPERATING_UNIT_ID) Long operatingUnitId) {
        return siteService.getSitesByOperatingUnitId(operatingUnitId);
    }

    /**
     * <p>
     * Gets site details by refId.
     * </p>
     *
     * @param refId - refId of Site
     * @return Site - site entity
     */
    @GetMapping("/get-by-refid/{refId}")
    public Site getSiteByRefId(@PathVariable(Constants.REF_ID) String refId) {
        return siteService.getSiteByRefId(refId);
    }

    /**
     * <p>
     * Get a site details based on its id and TenantId.
     * </p>
     *
     * @param requestDto - rquest data containing id and tenantID
     * @return SiteDetailsDTO - site details
     */
    @UserTenantValidation
    @PostMapping("/details")
    public SuccessResponse<SiteDetailsDTO> getSiteDetails(@RequestBody CommonRequestDTO requestDto) {
        return new SuccessResponse<>(SuccessCode.GET_SITE, siteService.getSiteDetails(requestDto), HttpStatus.OK);
    }

    /**
     * <p>
     * To add site admin user.
     * </p>
     *
     * @param user - account admin user details
     * @return User - User entity
     */
    @UserTenantValidation
    @PostMapping("/user-add")
    public SuccessResponse<User> addSiteUser(@RequestBody @Valid SiteUserDTO user) {
        siteService.addSiteAdmin(user);
        return new SuccessResponse<>(SuccessCode.SITE_ADMIN_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Gets a site using id and isDeleted fields.
     * </p>
     *
     * @param siteId site id
     * @return Site entity
     */
    @GetMapping("/get-by-id/{siteId}")
    public ResponseEntity<Site> getSiteById(@PathVariable(Constants.SITE_ID) Long siteId) {
        return ResponseEntity.ok().body(siteService.getSiteById(siteId));
    }

    /**
     * <p>
     * To update site admin user.
     * </p>
     *
     * @param user - updated user details
     * @return User - user entity
     */
    @UserTenantValidation
    @PutMapping("/user-update")
    public SuccessResponse<User> updateAccountAdmin(@RequestBody @Valid SiteUserDTO user) {
        siteService.updateSiteAdmin(user);
        return new SuccessResponse<>(SuccessCode.SITE_ADMIN_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * To delete site admin user.
     * </p>
     *
     * @param requestDto - request data containing user id and tenantId.
     * @return Boolean
     */
    @UserTenantValidation
    @DeleteMapping("/user-remove")
    public SuccessResponse<User> deleteAccountAdmin(@RequestBody CommonRequestDTO requestDto) {
        siteService.deleteSiteAdmin(requestDto);
        return new SuccessResponse<>(SuccessCode.SITE_ADMIN_REMOVE, HttpStatus.OK);
    }

    /**
     * <p>
     * Gets Sites based on tenant its tenant Ids.
     * </p>
     *
     * @param tenants list if tenant IDs
     * @return List of Site Entities
     */
    @PostMapping("/get-sites-by-tenants")
    public List<Site> getSitesByTenantIds(@RequestBody List<Long> tenants) {
        return siteService.getSitesByTenantIds(tenants);
    }

    /**
     * <p>
     * Gets Sites based on country Id.
     * </p>
     *
     * @param requestDto - request data containing countryId.
     * @return List of Site Entities
     */	    
    @PostMapping("/country/site-list")
	public SuccessResponse<List<Site>> getSiteByCountry(@RequestBody CommonRequestDTO requestDto) {
        List<Site> response = siteService.getSiteByCountry(requestDto);
		return new SuccessResponse(SuccessCode.GET_SITE, response, response.size() , HttpStatus.OK);
	}
}
