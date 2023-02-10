package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.CurrentMedication;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for current medication module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface CurrentMedicationService extends GenericService<CurrentMedication> {

	/**
	 * Retrieves list of Current Medication for which isDelete is false 
	 * and is active is true.
	 *
	 * @return List of Current Medication    - list of entity
	 */	
	public List<CurrentMedication> findByIsDeletedFalseAndIsActiveTrue();

	/**
	 * <p>
	 * Retrieves list of Current Medication for which isDelete is false 
	 * and is active is true and culture id.
	 * </p>
	 *
	 * @return List of Current Medication    - list of entity
	 */	
	public List<CurrentMedication> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId);

}
