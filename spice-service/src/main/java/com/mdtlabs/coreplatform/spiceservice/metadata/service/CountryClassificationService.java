package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.CountryClassification;
import com.mdtlabs.coreplatform.common.service.GenericTenantService;

/**
 * <p>
 * This an interface class for country module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface CountryClassificationService extends GenericTenantService<CountryClassification> {
	
	/**
	 * Retrieves list of Country Classification by country Id.
	 *
	 * @param countryId                         - long Id 
	 * @return List of CountryClassification    - list of entity
	 */
    public List<CountryClassification> getClassificationsByCountryId(Long countryId);
}
