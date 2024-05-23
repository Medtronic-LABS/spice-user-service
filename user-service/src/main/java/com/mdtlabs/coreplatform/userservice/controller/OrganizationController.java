package com.mdtlabs.coreplatform.userservice.controller;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.userservice.message.SuccessCode;
import com.mdtlabs.coreplatform.userservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.userservice.service.OrganizationService;


/**
 * <p>
 * Organization Controller used to perform any action in the organization module
 * like read and write.
 * </p>
 *
 * @author VigneshKumar created on Jan 30, 2022
 */
@RestController
@RequestMapping("/organization")
public class OrganizationController {

    @Autowired
    private OrganizationService organizationService;

    private ModelMapper mapper;

    /**
     * Creates organization
     *
     * @param request
     * @return ResponseEntity<Organization>
     */
    @PostMapping("/create")
    public ResponseEntity<Organization> createOrganization(@RequestBody OrganizationDTO request) {
        Organization organization = mapper.map(request, Organization.class);
        organization = organizationService.createOrganization(organization);
        return new ResponseEntity<Organization>(organization, HttpStatus.CREATED);
    }

    /**
     * Updates organization
     * 
     * @param request
     * @return ResponseEntity<Long>
     */
    @PutMapping("/update")
    public ResponseEntity<Long> updateOrganization(@RequestBody OrganizationDTO request) {
        Long tenantId = organizationService.updateOrganization(request);
        return new ResponseEntity<Long>(tenantId, HttpStatus.CREATED);
    }

    /**
     * Gets a organization details
     * 
     * @param tenantId
     * @return ResponseEntity<OrganiationDTO>
     */
    @PostMapping("/details")
    public ResponseEntity<OrganizationDTO> getOrganization(@RequestParam("tenantId") Long tenantId) {
        Organization organization = organizationService.getOrganization(tenantId);
        return new ResponseEntity<OrganizationDTO>(mapper.map(organization, OrganizationDTO.class), HttpStatus.OK);
    }

    /**
     * Deletes organization by id
     * 
     * @param id
     * @return ResponseEntity<String>
     */
    @PutMapping("/delete")
    public ResponseEntity<String> deleteOrganization(@RequestParam("id") Long id) {
        organizationService.deleteOrganization(id);
        return new ResponseEntity<String>("Organization deleted succesfully", HttpStatus.OK);
    }

    /**
     * Add user to organization
     * 
     * @param request
     * @return ResponseEntity<UserResponseDTO>
     */
    @PostMapping("/add-user")
    public ResponseEntity<UserResponseDTO> addAdmin(@RequestBody UserRequestDTO request) {
        return new ResponseEntity<>(organizationService.addAdmin(request), HttpStatus.CREATED);
    }

    /**
     * Updates the organization user
     * 
     * @param request
     * @return ResponseEntity<UserResponseDTO>
     */
    @PostMapping("/update-user")
    public ResponseEntity<UserResponseDTO> updateAdmin(@RequestBody UserRequestDTO request) {
        return new ResponseEntity<>(organizationService.updateAdmin(request), HttpStatus.OK);
    }

    /**
     * Removes the organization user
     * 
     * @param request
     * @return ResponseEntity<UserResponseDTO>
     */
    @PostMapping("/remove-user")
    public ResponseEntity<UserResponseDTO> deleteAdmin(@RequestBody SearchRequestDTO request) {
        return new ResponseEntity<>(organizationService.removeAdmin(request), HttpStatus.OK);
    }

    /**
     * <p>
     * Creates an country organization.
     * </p>
     *
     * @param countryOrganizationDTO - country details
     * @return CountryOrganizationDTO - response of adding country organization
     */
    @PostMapping("/create-country")
    public SuccessResponse<Country> createCountry(@RequestBody CountryRequestDTO request) {
        organizationService.createRegion(request);
        return new SuccessResponse<>(SuccessCode.SAVE_COUNTRY, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Creates an Health facility organization.
     * </p>
     *
     * @param HealthFacilityRequestDTO - health facility details
     * @return HealthFacility - response of adding health facility organization
     */
    @PostMapping("/create-healthfacility")
    public SuccessResponse<HealthFacility> createHealthFacility(@RequestBody HealthFacilityRequestDTO request) {
        organizationService.createHealthFacility(request);
        return new SuccessResponse<>(SuccessCode.SAVE_HEALTH_FACILITY, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Deletes an Health facility organization.
     * </p>
     *
     * @param HealthFacilityRequestDTO - health facility details
     * @return HealthFacility - response of adding health facility organization
     */
    @PostMapping("/delete-healthfacility")
    public SuccessResponse<HealthFacility> deleteHealthFacility(@RequestBody SearchRequestDTO request) {
        organizationService.deleteHealthFacility(request);
        return new SuccessResponse<>(SuccessCode.ORGANIZATION_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Deletes an Health facility organization.
     * </p>
     *
     * @param HealthFacilityRequestDTO - health facility details
     * @return HealthFacility - response of adding health facility organization
     */
    @PostMapping("/update-healthfacility")
    public ResponseEntity<Boolean> udpateHealthFacilityOrganization(@RequestBody HealthFacilityRequestDTO request) {
        organizationService.updateHealthFacility(request);
        return new ResponseEntity<>(Boolean.TRUE, HttpStatus.OK);
    }
}
