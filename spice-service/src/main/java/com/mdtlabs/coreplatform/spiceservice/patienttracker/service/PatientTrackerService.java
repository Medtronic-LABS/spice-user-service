package com.mdtlabs.coreplatform.spiceservice.patienttracker.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.model.dto.spice.ConfirmDiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MyPatientListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchPatientListDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;

/**
 * This is an interface to perform any actions in PatientTracker related
 * entities.
 *
 * @author Karthick Murugesan
 *
 */
public interface PatientTrackerService {

	/**
	 * This method adds a new patient tracker.
	 *
	 * @param patientTracker - entity
	 * @return PatientTracker Entity
	 * @author Victor Jefferson
	 */
	public PatientTracker addOrUpdatePatientTracker(PatientTracker patientTracker);

	/**
	 * This method fetches a patient tracker by id.
	 *
	 * @param patientTrackerId - patient tracker id
	 * @return PatientTracker Entity
	 * @author Victor Jefferson
	 */
	public PatientTracker getPatientTrackerById(long patientTrackerId);

	/**
	 * This method is used to update patient tracker for bp log.
	 *
	 * @param patientTrackerId - patient tracker id
	 * @param bpLog - entity
	 * @param nextBpAssessmentDate - next bp assessment date
	 */
	public void updatePatientTrackerForBpLog(long patientTrackerId, BpLog bpLog, 
		Date nextBpAssessmentDate);

	/**
	 * This method is used to update patient tracker for glucose log.
	 *
	 * @param patientTrackerId - patient tracker id
	 * @param glucoseLog - entity
	 * @param nextBgAssessmentDate - next bg assessment date
	 */
	public void updatePatientTrackerForGlucoseLog(long patientTrackerId, GlucoseLog glucoseLog,
		Date nextBgAssessmentDate);

	/**
	 * This method is used to get patient tracker by national id.
	 *
	 * @param nationalId - national id
	 * @return PatientTracker - entity
	 */
	public PatientTracker getPatientTrackerByNationalId(String nationalId);

	// public void setPHQ4Score(PatientTracker patientTracker, MentalHealthDTO
	// mentalHealth);

	/**
	 * This method is used to get patient tracker by national id.
	 *
	 * @param searchNationalId - national id
	 * @return PatientTracker - entity
	 */
	public PatientTracker findByNationalIdIgnoreCase(String searchNationalId);

	/**
	 * This method is used to list the patient details.
	 *
	 * @param patientRequestDto - entity
	 * @return Map - patient list map
	 * @author Jeyaharini T A
	 */
	public Map<String, Object> listMyPatients(PatientRequestDTO patientRequestDto);

	/**
	 * This method is used to search the patient with fields like national id,
	 * program id etc.
	 *
	 * @param patientRequestDto entity
	 * @return Map - patient map
	 * @author Jeyaharini T A
	 */
	public Map<String, Object> searchPatients(PatientRequestDTO patientRequestDto);

	/**
	 * This method is used to get the patients list with advance search.
	 *
	 * @param patientRequestDto - entity
	 * @return Map - patient map
	 * @author Jeyaharini T A
	 */
	public Map<String, Object> patientAdvanceSearch(PatientRequestDTO patientRequestDto);

	/**
	 * Updates isLabTestReferred based on labtests referred to a patient.
	 *
	 * @param patientTrackId    PatientTrackId
	 * @param tenantId          tenantId
	 * @param isLabTestReferred isLabTestReferred field
	 * @author Niraimathi S
	 */
	void updatePatientTrackerLabtestReferral(long patientTrackId, Long tenantId, 
		boolean isLabTestReferred);

	/**
	 * Update confirm diagnosis details to the patient.
	 *
	 * @param confirmDiagnosis - entity
	 * @return ConfirmDiagnosisDTO - entity
	 */
	public ConfirmDiagnosisDTO updateConfirmDiagnosis(ConfirmDiagnosisDTO confirmDiagnosis);

	/**
	 * This method is used to update fill prescription.
	 *
	 * @param id - fill prescription id
	 * @param isMedciationPrescribed - true or false
	 * @param lastAssessmentDate - last assessment date 
	 * @param nextMedicalReviewDate - next medical review date
	 */
	public void updateForFillPrescription(Long id, boolean isMedciationPrescribed, 
		Date lastAssessmentDate, Date nextMedicalReviewDate);

	/**
	 * Gets a patienttracker based on tenantid and status
	 * 
	 * @param id
	 * @param tenantId
	 * @param status
	 * @return patientTracker
	 */
	public PatientTracker getPatientTrackerByIdAndStatus(Long id, Long tenantId, String status);
}
