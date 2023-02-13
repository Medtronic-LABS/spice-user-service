package com.mdtlabs.coreplatform.spiceadminservice.data.service;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.County;
import com.mdtlabs.coreplatform.common.model.entity.Subcounty;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * <p>
 * This interface contains business logic for manipulating Country, County and
 * SubCounty entities.
 * </p>
 *
 * @author Karthick M created on feb 09, 2023
 */
public interface DataService {

	/**
	 * <p>
	 * This method is used to add a new Country.
	 * </p>
	 *
	 * @param country - entity
	 * @return Country Entity
	 */
	Country createCountry(Country country);

	/**
	 * <p>
	 * This method is used to update a country details.
	 * </p>
	 *
	 * @param country - entity
	 * @return country Entity
	 */
	Country updateCountry(Country country);

	/**
	 * <p>
	 * This method is used to add a new county under a country.
	 * </p>
	 *
	 * @param county - entity
	 * @return County entity
	 */
	County addCounty(County county);

	/**
	 * <p>
	 * Used to get single county details using county id.
	 * </p>
	 *
	 * @param id - county id
	 * @return County entity
	 */
	County getCountyById(long id);

	/**
	 * <p>
	 * Gets all counties under a country using country id.
	 * </p>
	 *
	 * @param id - county id
	 * @return List of county entities.
	 */
	List<County> getAllCountyByCountryId(long id);

	/**
	 * <p>
	 * This method is used to update a county.
	 * </p>
	 *
	 * @param county - county id
	 * @return Updated county entity.
	 */
	County updateCounty(County county);

	/**
	 * <p>
	 * Used to get all countries and search countries using country name.
	 * </p>
	 *
	 * @param requestDto - request dto
	 * @return List of county entities
	 */
	List<Country> getAllCountries(RequestDTO requestDto);
	
	/**
	 * <p>
	 * To get all active countries.
	 * </p>
	 *
	 * @param isActive - isactive status
	 * @return List of country entities.
	 */
	List<Country> getAllCountries(Boolean isActive);

	/**
	 * <p>
	 * This method is used to add a new SubCounty.
	 * </p>
	 *
	 * @param subCounty - sub county entity
	 * @return SubCounty Entity
	 */
	Subcounty createSubCounty(Subcounty subCounty);

	/**
	 * <p>
	 * Used to get single country details using country id.
	 * </p>
	 *
	 * @param countryId - country id
	 * @return Country entity
	 */
	CountryOrganizationDTO getCountryById(long countryId);

	/**
	 * <p>
	 * Used to soft delete sub county details using sub county id.
	 * </p>
	 *
	 * @param subCounty - sub county entity
	 * @return subcounty entity
	 */
	Subcounty updateSubCounty(Subcounty subCounty);

	/**
	 * <p>
	 * Gets all subcounties based on country and county id.
	 * </p>
	 *
	 * @param countryId - country id
	 * @param countyId  - county id
	 * @return List of SubCounty entities.
	 */
	List<Subcounty> getAllSubCounty(long countryId, long countyId);

	/**
	 * <p>
	 * Used to get single country details using country id.
	 * </p>
	 *
	 * @param id - sub county id
	 * @return Country entity
	 */
	Subcounty getSubCountyById(long id);

	/**
	 * <p>
	 * Gets country list with child organization counts.
	 * </p>
	 *
	 * @param countryId - country id
	 * @return List of countryListDTO
	 */
	List<Subcounty> getAllSubCountyByCountryId(Long countryId);

	/**
	 * <p>
	 * To get country list based on country id.
	 * </p>
	 *
	 * @param requestDto - request dto
	 * @return Map of Country
	 */
	Map<String, Object> getCountryList(RequestDTO requestDto);

	/**
	 * <p>
	 * Gets country by Id without users.
	 * </p>
	 *
	 * @param countryId country Id
	 * @return Country entity
	 */
	Country findCountryById(Long countryId);

	/**
	 * <p>
	 * To create a region admin.
	 * </p>
	 *
	 * @param user user details
	 * @return User entity.
	 */
	User addRegionAdmin(User user);

	/**
	 * <p>
	 * To update an region admin user.
	 * </p>
	 *
	 * @param user - User details
	 * @return user - user entity
	 */
	User updateRegionAdmin(@Valid User user);

	/**
	 * <p>
	 * To remove an user from country.
	 * </p>
	 *
	 * @param requestDto - request dto
	 * @return boolean - true or false
	 */
	Boolean deleteRegionAdmin(CommonRequestDTO requestDto);


	/**
	 * <p>
	 * Get all sub counties based on county Id.
	 * </p>
	 *
	 * @param countyId - countyId
	 * @return List - List of subcounty entities.
	 */
	List<Subcounty> getAllSubCountyByCountyId(long countyId);
	
	/**
	 * <p>
	 * To activate or deactivate an region by its tenantId.
	 * </p>
	 *
	 * @param tenantId - tenantId
	 * @return Boolean - Activation confirmation
	 */
	boolean activateOrDeactiveRegion(Long tenantId, Boolean isActive);
}
