package com.mdtlabs.coreplatform.userservice.service;

import java.util.List;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;

/**
 * <p>
 * This an interface class for organization module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface OrganizationService {

    /**
     * Creates a Organization.
     * @param organization
     * @return Organization
     */
    Organization createOrganization(Organization organization);

    /**
     * UPdates Organization.
     * 
     * @param organiation
     * @return Long
     */
    Long updateOrganization(OrganizationDTO organiation);

    /**
     * Gets organization by tenantId
     * 
     * @param tenantId
     * @return Organization
     */
    Organization getOrganization(Long tenantId);

    /**
     * Gets child organization by id
     * 
     * @param id
     * @return List<Organization>
     */
    List<Organization> getChildOrganization(Long id);

    /**
     * Deletes a organization by id.
     * 
     * @param id
     */
    void deleteOrganization(Long id);

    /**
     * Validates the organization
     * 
     * @param name
     */
    void validateOrganization(String name, String formName);

    /**
     * Add admin to organization.
     * 
     * @param request
     * @return UserResponseDTO
     */
    UserResponseDTO addAdmin(UserRequestDTO request);

    /**
     * Updates admin user.
     * 
     * @param request
     * @return UserResponseDTO
     */
    UserResponseDTO updateAdmin(UserRequestDTO request);

    /**
     * Creates a region 
     * 
     * @param request
     * @return Country
     */
    Country createRegion(CountryRequestDTO request);

    /**
     * Creates a healthfacility 
     * 
     * @param request
     * @return HealthFacility
     */
    HealthFacility createHealthFacility(HealthFacilityRequestDTO request);

    /**
     * Removes a admin from organization
     * 
     * @param request
     * @return
     */
    UserResponseDTO removeAdmin(SearchRequestDTO request);

    /**
     * Deletes health facility.
     * 
     * @param request
     */
    void deleteHealthFacility(SearchRequestDTO request);

    /**
     * Update organization for healthfacility
     * 
     * @param request
     */
    void updateHealthFacility(HealthFacilityRequestDTO request);

    
}
