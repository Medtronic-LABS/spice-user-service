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
	 * Retrieves list of Lifestyle for which isDelete is false 
	 * and is active is true.
	 *
	 * @return List of Lifestyle - list of entity
	 */	
	public List<Lifestyle> findByIsDeletedFalseAndIsActiveTrue();
	
	/**
	 * Retrieves list of Lifestyle for list of ids.
	 *
	 * @param  ids               - list of ids
	 * @return List of Lifestyle - list of entity
	 */	
	public List<Lifestyle> getLifestylesByIds(List<Long> ids);

	/**
	 * <p>
	 * Retrieves list of Lifestyle for culture id.
	 * </p>
	 *
	 * @param  cultureId
	 * @return List of Lifestyle - list of entity
	 */	
	public List<Lifestyle> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId);
}
