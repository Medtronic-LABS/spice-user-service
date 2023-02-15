package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.ClassificationBrand;
import com.mdtlabs.coreplatform.common.service.GenericTenantService;

/**
 * <p>
 * This an interface class for classification brand module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface ClassificationBrandService extends GenericTenantService<ClassificationBrand> {
	
	/**
	 * Retrieves classification brand by country Id and classification Id.
	 *
	 * @param countryId        - long Id 
	 * @param classificationId - long Id
	 * @return ClassificationBrand    - entity
	 */
    public List<ClassificationBrand> getByCountryAndClassificationId(Long countryId, Long classificationId);

}
