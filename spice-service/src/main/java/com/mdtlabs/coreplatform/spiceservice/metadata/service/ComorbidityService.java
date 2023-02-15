package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.Comorbidity;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for comorbidity module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface ComorbidityService extends GenericService<Comorbidity> {

	/**
	 * Retrieves Comorbidity by isDelete false and isActive true.
	 *
	 * @return List of Comorbidity    - List of entity
	 */
	public List<Comorbidity> findByIsDeletedFalseAndIsActiveTrue();

	/**
	 * <p>
	 * Retrieves Comorbidity by isDelete false and isActive true and culture id.
	 * </p>
	 *
	 * @return List of Comorbidity    - List of entity
	 */
	List<Comorbidity> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId);
}
