package com.mdtlabs.coreplatform.userservice.controller;

import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteUserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserDetailsDTO;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.User;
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
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     * Update Organization details like change the name.
     * </p>
     *
     * @param organizationDto - organization information to be updated
     * @return Organization - response of the updated organization
     */
    @PutMapping("/update")
    public SuccessResponse<Organization> updateOrganization(@RequestBody OrganizationDTO organizationDto) {
        Organization updatedOrganization = organizationService
            .updateOrganization(modelMapper.map(organizationDto, Organization.class));
        return new SuccessResponse<>(
                (null == updatedOrganization) ? SuccessCode.ORGANIZATION_UPDATE_ERROR : SuccessCode.ORGANIZATION_UPDATE,
                updatedOrganization, HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to get organization information by organization id.
     * </p>
     *
     * @param organizationId - the id of the organization
     * @return Organization - organization information
     */
    @GetMapping("/details/{id}")
    public ResponseEntity<Organization> getOrganizationById(
        @PathVariable(value = Constants.ID) long organizationId) {
        return ResponseEntity.ok().body(organizationService.getOrganizationById(organizationId));
    }

    /**
     * <p>
     * Creates an admin user for an organization.
     * </p>
     *
     * @param userDto - user details.
     * @param isRedRisk - redrisk value
     * @return ResponseEntity(User) - User entity
     */
    @PostMapping("/add-admin-user")
    public ResponseEntity<User> addAdminUsers(@RequestBody UserDetailsDTO userDto, @RequestParam boolean isRedRisk) {
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        return ResponseEntity.ok()
            .body(organizationService.addAdminUsers(modelMapper.map(userDto, User.class), isRedRisk));
    }

    /**
     * <p>
     * Updates an admin user for an organization.
     * </p>
     *
     * @param userDto - user details.
     * @return ResponseEntity(User) - User entity
     */
    @PutMapping("/update-admin-user")
    public ResponseEntity<User> updateAdminUsers(@RequestBody UserDTO userDto) {
        return ResponseEntity.ok().body(organizationService.updateAdminUsers(modelMapper.map(userDto, User.class)));
    }

    /**
     * <p>
     * This method is used to delete the admin user.
     * </p>
     *
     * @param requestDto - request dto
     * @return ResponseEntity(Boolean) - true or false
     */
    @DeleteMapping("/delete-admin-user")
    public ResponseEntity<Boolean> deleteAdminUser(@RequestBody CommonRequestDTO requestDto) {
        return ResponseEntity.ok().body(organizationService.deleteAdminUsers(requestDto));
    }

    /**
     * <p>
     * To activate or deactivate an organization by id.
     * </p>
     *
     * @param tenantIds - tenantId
     * @param isActive - active status
     * @return Map(String,List) - Collection of child organization Ids
     */
    @PostMapping("/activate-deactivate")
    public Boolean activateOrDeactivateOrganization(@RequestBody List<Long> tenantIds, @RequestParam Boolean isActive) {
        return organizationService.activateOrDeactivateOrganization(tenantIds, isActive);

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
    public SuccessResponse<CountryOrganizationDTO> createCountry(
        @Valid @RequestBody CountryOrganizationDTO countryOrganizationDTO) {
        organizationService.createCountry(countryOrganizationDTO);
        return new SuccessResponse<>(SuccessCode.ORGANIZATION_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Creates an account organization.
     * </p>
     *
     * @param accountOrganizationDto - account details
     * @return AccountOrganizationDTO - response of adding account organization
     */
    @UserTenantValidation
    @PostMapping("/create-account")
    public SuccessResponse<AccountOrganizationDTO> createAccount(
        @Valid @RequestBody AccountOrganizationDTO accountOrganizationDto) {
        organizationService.createAccount(accountOrganizationDto);
        return new SuccessResponse<>(SuccessCode.ORGANIZATION_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Creates an operating unit organization.
     * </p>
     *
     * @param OperatingUnitOrganizationDTO - operating unit details
     * @return OperatingUnitOrganizationDTO - response of adding country
     *         organization
     */
    @UserTenantValidation
    @PostMapping("/create-operating-unit")
    public SuccessResponse<OperatingUnitOrganizationDTO> createOperatingUnit(
            @Valid @RequestBody OperatingUnitOrganizationDTO operatingUnitOrganizationDTO) {
        organizationService.createOU(operatingUnitOrganizationDTO);
        return new SuccessResponse<>(SuccessCode.ORGANIZATION_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Creates an Site organization.
     * </p>
     *
     * @param SiteOrganizationDTO - site details
     * @return SiteOrganizationDTO - response of adding site organization
     */
    @UserTenantValidation
    @PostMapping("/create-site")
    public SuccessResponse<SiteOrganizationDTO> createSite(@Valid @RequestBody SiteOrganizationDTO siteDto) {
        organizationService.createSite(siteDto);
        return new SuccessResponse<>(SuccessCode.ORGANIZATION_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Updates an site user for an organization.
     * </p>
     *
     * @param user - user details.
     * @return ResponseEntity(User) - User entity
     */
    @PutMapping("/update-site-user")
    public ResponseEntity<User> updateSiteUsers(@RequestBody SiteUserDTO user) {
        return ResponseEntity.ok().body(organizationService.updateSiteUser(user));
    }
    
    @GetMapping("/details/{formDataId}/{formName}")
    public ResponseEntity<Organization> getOrganizationByFormDataIdAndName(
        @PathVariable(Constants.FORM_DATA_ID) long organizationId,
        @PathVariable(Constants.FORM_NAME) String formName) {
        return ResponseEntity.ok()
                .body(organizationService.getOrganizationByFormDataIdAndName(organizationId, formName));
    }
}
