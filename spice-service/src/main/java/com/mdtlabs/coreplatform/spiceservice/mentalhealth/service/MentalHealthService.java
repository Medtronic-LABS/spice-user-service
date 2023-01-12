package com.mdtlabs.coreplatform.spiceservice.mentalhealth.service;

import com.mdtlabs.coreplatform.common.model.dto.spice.MentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;

/**
 * This is an interface to perform any actions in mentalHealth related entities.
 *
 * @author Karthick Murugesan
 *
 */
public interface MentalHealthService {

	/**
	 * Creates the Mental health details for patient.
	 *
	 * @param mentalHealth - entity
	 * @return MentalHealth - entity
	 * @author Karthick Murugesan
	 */
	public MentalHealth createOrUpdateMentalHealth(MentalHealth mentalHealth);

	/**
	 * Gets a mental health details for a patient based on type.
	 *
	 * @param requestData a MentalHealthRequestDTO object
	 * @return MentalHealthDTO - entity
	 * @author Karthick Murugesan
	 */
	public MentalHealthDTO getMentalHealthDetails(RequestDTO requestData);

	/**
	 * Creates mental health.
	 *
	 * @param mentalHealth - entity
	 * @return MentalHealth - entity
	 */
	public MentalHealth createMentalHealth(MentalHealth mentalHealth, PatientTracker patientTracker);

	/**
	 * This method is used to set phq4 score.
	 *
	 * @param mentalHealth entity
	 */
	public void setPhq4Score(MentalHealth mentalHealth);

}
