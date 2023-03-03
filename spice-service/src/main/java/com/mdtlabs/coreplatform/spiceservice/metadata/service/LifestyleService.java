package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.Lifestyle;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for life style module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface LifestyleService extends GenericService<Lifestyle> {
	
	/**
	 * <p>
	 * Retrieves list of Lifestyles.
	 * </p>
	 *
	 * @return List of Lifestyle - list of entity
	 */	
	public List<Lifestyle> getLifestyles();
	
	/**
	 * <p>
	 * Retrieves list of Lifestyles by id's.
	 * </p>
	 *
	 * @param lifestyleIds
	 * @return List of Lifestyle - list of entity
	 */
    public List<Lifestyle> getLifestylesByIds(List<Long> lifestyleIds);

}
