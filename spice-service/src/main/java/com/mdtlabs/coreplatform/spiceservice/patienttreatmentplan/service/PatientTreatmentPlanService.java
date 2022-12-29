package com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;

/**
 * <p>
 * This an interface class for patient treatment plan module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface PatientTreatmentPlanService {

	/**
	 * Adds a new patient treatment plan.
	 *
	 * @param treatmentPlan - entity
	 * @return PatientTreatmentPlan - entity
	 * @author Niraimathi S
	 */
	public PatientTreatmentPlan addPatientTreatmentPlan(PatientTreatmentPlan treatmentPlan);

	/**
	 * Gets a patient treatment plan based on patient track id.
	 *
	 * @param patientTrackId - patient track id
	 * @return PatientTreatmentPlan - entity
	 * @author Niraimathi S
	 */
	public PatientTreatmentPlan getPatientTreatmentPlan(Long patientTrackId);

	/**
	 * This method is used to get patient treatment plan details.
	 *
	 * @param id - id
	 * @param tenantId - tenant id
	 * @return PatientTreatmentPlan - entity
	 * @author Niraimathi S
	 */
	public PatientTreatmentPlan getPatientTreatmentPlanDetails(Long id);

	/**
	 * This method is used to get patient treatment plan details.
	 *
	 * @param id - id
	 * @param cvdRiskLevel - cvd risk level
	 * @param tenantId - tenant id
	 * @return PatientTreatmentPlan - entity
	 * @author Niraimathi S
	 */
	public PatientTreatmentPlan getPatientTreatmentPlanDetails(Long id, String cvdRiskLevel, Long tenantId);

	/**
	 * Creates a psovisional treatment plan for a patient.
	 *
	 * @param patientTracker - entity
	 * @param cvdRiskLevel - cvd risk level
	 * @param tenantId - tenant id
	 * @return treatment plan response
	 * @author Niraimathi S
	 */
	public List<Map<String, String>> createProvisionalTreatmentPlan(PatientTracker patientTracker,
		String cvdRiskLevel, Long tenantId);

	/**
	 * This method is used to get treatment plan follow up date.
	 *
	 * @param frequencyName - frequency name
	 * @param frequencyType - frequency type
	 * @return Date - follow up date
	 */
	public Date getTreatmentPlanFollowupDate(String frequencyName, String frequencyType);

	/**
	 * Updates the ptient treatment paln data.
	 *
	 * @param patientTreatmentPlan - entity
	 * @return boolean - true or false
	 * @author Karthick Muruegesan
	 */
	public boolean updateTreatmentPlanData(PatientTreatmentPlan patientTreatmentPlan);

	/**
	 * To get the next follow up date.
	 *
	 * @param patientTrackId - patient track id
	 * @param frequencyName - frequency name
	 * @return Date - follow up date
	 * @author Jeyaharini T A
	 */
	Date getNextFollowUpDate(long patientTrackId, String frequencyName);

}
