package com.mdtlabs.coreplatform.spiceservice.patienttracker.service;

import java.util.Date;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.ConfirmDiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;

/**
 * <p>
 * This is an interface to perform any actions in patient tracker related
 * entities.
 * </p>
 *
 * @author Karthick Murugesan created on Feb 06, 2023
 *
 */
public interface PatientTrackerService {

    /**
     * <p>
     * This method adds or update a patient tracker.
     * </p>
     *
     * @param patientTracker - entity
     * @return PatientTracker Entity
     */
    public PatientTracker addOrUpdatePatientTracker(PatientTracker patientTracker);

    /**
     * <p>
     * This method fetches a patient tracker by id.
     * </p>
     *
     * @param patientTrackerId - patient tracker id
     * @return PatientTracker Entity
     */
    public PatientTracker getPatientTrackerById(long patientTrackerId);

    /**
     * <p>
     * This method is used to update patient tracker for bp log.
     * </p>
     *
     * @param patientTrackerId     - patient tracker id
     * @param bpLog                - entity
     * @param nextBpAssessmentDate - next bp assessment date
     */
    public void updatePatientTrackerForBpLog(long patientTrackerId, BpLog bpLog, Date nextBpAssessmentDate);

    /**
     * <p>
     * This method is used to update patient tracker for glucose log.
     * </p>
     *
     * @param patientTrackerId     - patient tracker id
     * @param glucoseLog           - entity
     * @param nextBgAssessmentDate - next bg assessment date
     */
    public void updatePatientTrackerForGlucoseLog(long patientTrackerId, GlucoseLog glucoseLog,
        Date nextBgAssessmentDate);

    /**
     * <p>
     * This method is used to get patient tracker by national id.
     * </p>
     *
     * @param searchNationalId - national id
     * @return PatientTracker - entity
     */
    public PatientTracker findByNationalIdIgnoreCase(String searchNationalId);

    /**
     * <p>
     * This method is used to list the patient details.
     * </p>
     *
     * @param patientRequestDto - entity
     * @return Map - patient list map
     */
    public ResponseListDTO listMyPatients(PatientRequestDTO patientRequestDto);

    /**
     * <p>
     * This method is used to search the patient with fields like national id,
     * program id etc.
     * </p>
     *
     * @param patientRequestDto entity
     * @return Map - patient map
     */
    public ResponseListDTO searchPatients(PatientRequestDTO patientRequestDto);

    /**
     * <p>
     * This method is used to get the patients list with advance search.
     * </p>
     *
     * @param patientRequestDto - entity
     * @return Map - patient map
     */
    public ResponseListDTO patientAdvanceSearch(PatientRequestDTO patientRequestDto);

    /**
     * <p>
     * Updates isLabTestReferred based on lab tests referred to a patient.
     * </p>
     *
     * @param patientTrackId    PatientTrackId
     * @param tenantId          tenantId
     * @param isLabTestReferred isLabTestReferred field
     */
    void updatePatientTrackerLabtestReferral(long patientTrackId, Long tenantId, boolean isLabTestReferred);

    /**
     * <p>
     * Update confirm diagnosis details to the patient.
     * </p>
     *
     * @param confirmDiagnosis - entity
     * @return ConfirmDiagnosisDTO - entity
     */
    public ConfirmDiagnosisDTO updateConfirmDiagnosis(ConfirmDiagnosisDTO confirmDiagnosis);

    /**
     * <p>
     * This method is used to update fill prescription.
     * </p>
     *
     * @param id                     - fill prescription id
     * @param isMedciationPrescribed - true or false
     * @param lastAssessmentDate     - last assessment date
     * @param nextMedicalReviewDate  - next medical review date
     */
    public void updateForFillPrescription(Long id, boolean isMedciationPrescribed, Date lastAssessmentDate,
        Date nextMedicalReviewDate);

    /**
     * <p>
     * Gets a patient tracker based on tenant id and status.
     * </p>
     *
     * @param id              - patient tracker id
     * @param tenantId        - tenant id
     * @param status          - patient status
     * @return PatientTracker - patient tracker entity 
     */
    public PatientTracker getPatientTrackerByIdAndStatus(Long id, Long tenantId, String status);
}
