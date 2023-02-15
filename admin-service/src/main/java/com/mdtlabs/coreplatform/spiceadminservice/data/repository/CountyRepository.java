package com.mdtlabs.coreplatform.spiceadminservice.data.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mdtlabs.coreplatform.common.model.entity.County;

/**
 * <p>
 * This is the repository interface helps maintain the DB connection to 
 * perform operations on County entity.
 * </p>
 *
 * @author Niraimathi S created on feb 09, 2023
 */
public interface CountyRepository extends JpaRepository<County, Long> {

	/**
	 * <p>
	 * Finds a single County based on its name and country.
	 * </p>
	 *
	 * @param countryId - county id
	 * @param name      - county name
	 * @return County Entity
	 */
	public County findByCountryIdAndName(Long countryId, String name);

	/**
	 * <p>
	 * Retrieves an County based on its Id and IsDeleted fields.
	 * </p>
	 *
	 * @param id - county id
	 * @param b  - true or false
	 * @return County Entity.
	 */
	public County findByIdAndIsDeleted(long id, boolean b);

	/**
	 * <p>
	 * Gets all counties under a country using country id.
	 * </p>
	 *
	 * @param countryId - country id
	 * @return List of County entites.
	 */
	public List<County> findByCountryId(long countryId);
}
