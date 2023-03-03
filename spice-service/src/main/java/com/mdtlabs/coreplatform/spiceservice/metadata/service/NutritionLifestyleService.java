package com.mdtlabs.coreplatform.spiceservice.metadata.service;
import java.util.Set;

import com.mdtlabs.coreplatform.common.model.entity.spice.NutritionLifestyle;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for Nutrition Lifestyle module services.
 * </p>
 *
 * @since Feb 03, 2023
 * @author Shajini Varghese
 */
public interface NutritionLifestyleService extends GenericService<NutritionLifestyle> {
	
	/**
	 * This service retrieves Nutrition Lifestyle by Id.
	 *
	 * @param ids - set of Nutrition Lifestyle ids
	 * @return Nutrition Lifestyle Set
	 */
	public Set<NutritionLifestyle> getNutritionLifestyleByIds(Set<Long> ids);

}