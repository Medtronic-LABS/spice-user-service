package com.mdtlabs.coreplatform.spiceservice.symptom.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.Symptom;

/**
 * <p>
 * This an interface class for symptom module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface SymptomService {

	/**
	 * <p>
	 * This method returns list of all symptoms.
	 * </p>
	 * 
	 * @return List of Symptom Entity
	 */
	public List<Symptom> getAllSymptoms();

	/**
	 * <p>
	 * This method adds a symptom.
	 * </p>
	 *
	 * @param symptom - entity
	 * @return Symptom Entity
	 */
	public Symptom addSymptom(Symptom symptom);

}
