package com.mdtlabs.coreplatform.userservice.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.AccountOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteUserDTO;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.User;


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
	 * <p>
	 * This method used to update a organization details.
	 * </p>
	 *
	 * @param organization - updating organization
	 * @return Organization - update organization entity
	 */
	Organization updateOrganization(Organization organization);

	/**
	 * <p>
	 * This method used to get a organization detail by id.
	 * </p>
	 *
	 * @param organizationId - organization id
	 * @return Organization - organization entity
	 */
	Organization getOrganizationById(long organizationId);
	
	/**
	 * <p>
     * Gets child organization id's of an organization.
     * </p>
     *
     * @param tenantId organization tenantId
     * @param formName organization form name
     * @return Map(String, List(Long)) - collection of child organization id's.
     */
    Map<String, List<Long>> getChildOrganizations(long tenantId, String formName);
	
    /**
     * <p>
	 * Creates an admin user for an organization.
	 * </p>
	 *
	 * @param user - user details
	 * @return user - User entity.
	 */
	User addAdminUsers(User user, boolean isRedRisk);

	/**
	 * <p>
	 * To update an admin user for an organization.
	 * </p>
	 *
	 * @param user - user details
	 * @return user - user entity
	 */
	User updateAdminUsers(User user);

	/**
	 * <p>
	 * To remove an user from an organizations.
	 * </p>
	 *
	 * @param requestDto - request data containing user id and tenantId
	 * @return Boolean 
	 */
	Boolean deleteAdminUsers(CommonRequestDTO requestDTO);
	
	/**
	 * <p>
	 * To validate parent organization.
	 * </p>
	 *
	 * @param parentOrganizationId - parent organization Id
	 * @param User - user
	 */
	void validateParentOrganization(Long parentOrganizationId, User user);

	/**
	 * <p>
	 * To activate or deactivate an organization by id.
	 * </p>
	 *
	 * @param tenantId - tenantId
	 * @param isActive - active status
	 * @return Map(String,List) - Collection of child organization Ids
	 */
	Boolean activateOrDeactivateOrganization(List<Long> tenantIds, boolean isActive);
	
    /**
     * <p>
     * Creates an country organization.
     * </p>
     *
     * @param CountryOrganizationDTO - country details
     * @return CountryOrganizationDTO - response of adding country organization
     */
    void createCountry(CountryOrganizationDTO countryOrganizationDTO);

    /**
     * <p>
     * Creates an operating unit organization.
     * </p>
     *
     * @param OperatingUnitOrganizationDTO - operating unit details
     * @return OperatingUnitOrganizationDTO - response of adding operating unit organization
     */
    void createOU(OperatingUnitOrganizationDTO operatingUnitDTO);

    /**
     * <p>
     * Creates an account organization.
     * </p>
     *
     * @param AccountOrganizationDTO - account details
     * @return AccountOrganizationDTO - response of adding account organization
     */
    void createAccount(AccountOrganizationDTO accountDTO);

    /**
     * <p>
     * Creates an site organization.
     * </p>
     *
     * @param SiteOrganizationDTO - site details
     * @return SiteOrganizationDTO - response of adding site organization
     */
    void createSite(SiteOrganizationDTO siteDto);
    
    /**
     * <p>
     * To update an site user for an organization.
     * </p>
     *
     * @param user - site user details
     * @return user - user entity
     */
    User updateSiteUser(SiteUserDTO user);
    
    /**
     * <p>
     * To get an organization by id's form data id and name.
     * </p>
     *
     * @param formDataId
     * @return Organization entity
     */
    public Organization getOrganizationByFormDataIdAndName(long formDataId, String formName);

}
