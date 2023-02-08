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
	 * <p>
	 * Gets a patient treatment plan based on patient track id.
	 * </p>
	 *
	 * @param patientTrackId - patient track id
	 * @return PatientTreatmentPlan - entity
	 */
	public PatientTreatmentPlan getPatientTreatmentPlan(Long patientTrackId);

	/**
	 * <p>
	 * This method is used to get patient treatment plan details.
	 * </p>
	 *
	 * @param id - id
	 * @return PatientTreatmentPlan - entity
	 */
	public PatientTreatmentPlan getPatientTreatmentPlanDetails(Long id);

	/**
	 * <p>
	 * This method is used to get patient treatment plan details.
	 * </p>
	 *
	 * @param id - id
	 * @param cvdRiskLevel - cvd risk level
	 * @param tenantId - tenant id
	 * @return PatientTreatmentPlan - entity
	 */
	public PatientTreatmentPlan getPatientTreatmentPlanDetails(Long id, String cvdRiskLevel, Long tenantId);

	/**
	 * <p>
	 * Creates a provisional treatment plan for a patient.
	 * </p>
	 *
	 * @param patientTracker - entity
	 * @param cvdRiskLevel - cvd risk level
	 * @param tenantId - tenant id
	 * @return treatment plan response
	 */
	public List<Map<String, String>> createProvisionalTreatmentPlan(PatientTracker patientTracker,
		String cvdRiskLevel, Long tenantId);

	/**
	 * <p>
	 * This method is used to get treatment plan follow up date.
	 * </p>
	 *
	 * @param frequencyName - frequency name
	 * @param frequencyType - frequency type
	 * @return Date - follow up date
	 */
	public Date getTreatmentPlanFollowupDate(String frequencyName, String frequencyType);

	/**
	 * <p>
	 * Updates the patient treatment plan data.
	 * </p>
	 *
	 * @param patientTreatmentPlan - entity
	 * @return boolean - true or false
	 */
	public boolean updateTreatmentPlanData(PatientTreatmentPlan patientTreatmentPlan);

	/**
	 * <p>
	 * To get the next follow up date.
	 * </p>
	 *
	 * @param patientTrackId - patient track id
	 * @param frequencyName - frequency name
	 * @return Date - follow up date
	 */
	public Date getNextFollowUpDate(long patientTrackId, String frequencyName);

}
