package com.mdtlabs.coreplatform.spiceadminservice.data.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.Country;

/**
 * <p>
 * This Repository interface maintains connection between Country entity and
 * database.
 * </p>
 *
 * @author Karthick M created on feb 09, 2023
 */
@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {

	public static final String GET_ALL_COUNTRIES = "select country from Country as country "
		+ "where country.isDeleted=false AND country.isActive = true";
	public static final String GET_COUNTRIES_BY_NAME = "select country from Country as "
		+ "country where lower(country.name) LIKE CONCAT('%',lower(:searchTerm),'%')"
		+ " AND country.isDeleted=false AND country.isActive = true order by country.updatedBy";
	public static final String GET_COUNTRIES_COUNT_BY_NAME = "select count(id) from Country "
        + "as country where lower(country.name) LIKE CONCAT('%',lower(:searchTerm),'%') "
        + "AND country.isDeleted=false AND country.isActive = true";

	/**
	* <p>
	* Finds a country based on countryCode and name.
	* </p>
	*
	* @param countryCode - country code
	* @param name - country name
	* @return List - list of countries
	*/
	List<Country> findByCountryCodeOrNameIgnoreCase(String countryCode, String name);

	/**
	* <p>
	* Retrieves the all countries.
	* </p>
	*
	* @param pageable - pageable
	* @return Pageable - pageable
	*/
	@Query(value = GET_ALL_COUNTRIES)
	Page<Country> getAllCountries(Pageable pageable);

	/**
	* <p>
	* Retrives the all countries based on the search term.
	* </p>
	*
	* @param searchTerm - search term
	* @param pageable - pageable
	* @return Page - country entity
	*/
	@Query(value = GET_COUNTRIES_BY_NAME)
	Page<Country> searchCountries(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm, Pageable pageable);

	/**
	 * <p>
	 * Retrives the all countries count based on the search term.
	 * </p>
	 *
	 * @param searchTerm
	 */
	@Query(value = GET_COUNTRIES_COUNT_BY_NAME)
	int getCountryCountByName(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm);

	/**
	* <p>
	* Finds the country based on country Id and is Deleted.
	* </p>
	*
	* @param countryId - country id
	* @param isDeleted - true or false
	* @return Country - entity
	*/
	Country findByIdAndIsDeleted(long countryId, boolean isDeleted);

	/**
	* <p>
	* To find the number of countries present.
	* </p> 
	*
	* @return Number of countries.
	*/
	int countByIsDeletedFalse();

	/**
	 * <p>
	 * To find Active countries.
	 * </p>
	 * 
	 * @param isActive - isActive status
	 * @return List of Country Entities
	 */
	List<Country> findByIsActive(Boolean isActive);

	/**
	 * <p>
	 * Gets country by tenantId and is Deleted.
	 * </p>
	 * 
	 * @param tenantId - tenantID
	 * @return Country - Country entity
	 */
	Country findByTenantIdAndIsDeletedFalse(Long tenantId);

	/**
	 * <p>
	 * To get country by tenant id and is Active status
	 * </p>
	 * 
	 * @param tenantId - tenantId
	 * @param isActive - isactive
	 * @return Country - country entity
	 */
	Country findByTenantIdAndIsDeletedFalseAndIsActive(Long tenantId, boolean isActive);

}
