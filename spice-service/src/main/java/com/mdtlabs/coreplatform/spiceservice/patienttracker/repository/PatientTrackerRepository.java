package com.mdtlabs.coreplatform.spiceservice.patienttracker.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the user module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 */
@Repository
public interface PatientTrackerRepository extends JpaRepository<PatientTracker, Long> {
    
    public static final String FROM_PATIENT_TRACKER = "FROM PatientTracker as pTracker";
    
    public static final String GET_PATIENT_TRACKER = "from PatientTracker as tracker where tracker.id=:id and tracker.patientStatus=:status and tracker.tenantId=:tenantId and tracker.isDeleted=false";
    
    public static final String GET_MY_PATIENTS_LIST = FROM_PATIENT_TRACKER
        + "  WHERE (:nextMedicalReviewStartDate IS null OR pTracker.nextMedicalReviewDate >= CAST(:nextMedicalReviewStartDate AS date))"
        + "  AND (:nextMedicalReviewEndDate IS null OR pTracker.nextMedicalReviewDate <= CAST(:nextMedicalReviewEndDate AS date))"
        + "  AND (:lastAssessmentStartDate IS null OR pTracker.nextBpAssessmentDate >= CAST(:lastAssessmentStartDate AS date))"
        + "  AND (:lastAssessmentEndDate IS null OR pTracker.nextBpAssessmentDate <= CAST(:lastAssessmentEndDate AS date))"
        + "  AND (:isRedRiskPatient IS null OR pTracker.isRedRiskPatient = :isRedRiskPatient)"
        + "  AND ((:cvdRiskLevel) IS null OR pTracker.cvdRiskLevel in (:cvdRiskLevel))"
        + "  AND ((:screeningReferral IS null OR pTracker.screeningReferral = :screeningReferral)"
        + "  OR (:patientStatusNotScreened IS null OR pTracker.patientStatus != :patientStatusNotScreened) )"
        + "  AND (:isLabTestReferred IS null OR pTracker.isLabtestReferred = :isLabTestReferred)"
        + "  AND (:isMedicationPrescribed IS null OR pTracker.isMedicationPrescribed = :isMedicationPrescribed)"
        + "  AND (:patientStatusEnrolled IS null OR pTracker.patientStatus = :patientStatusEnrolled)"
        + "  AND (:patientStatusNotEnrolled IS null OR pTracker.patientStatus != :patientStatusNotEnrolled)"
        + " AND pTracker.isDeleted=false AND pTracker.tenantId=:tenantId";
       
    public static final String SEARCH_PATIENTS = FROM_PATIENT_TRACKER
        + " WHERE (:tenantId IS null OR pTracker.tenantId = :tenantId) "
        + " AND (:operatingUnitId IS null OR pTracker.operatingUnitId = :operatingUnitId)"
        + " AND (:nextMedicalReviewStartDate IS null OR pTracker.nextMedicalReviewDate >= CAST(:nextMedicalReviewStartDate AS date))"
        + " AND (:nextMedicalReviewEndDate IS null OR pTracker.nextMedicalReviewDate <= CAST(:nextMedicalReviewEndDate AS date))"
        + " AND (:lastAssessmentStartDate IS null OR pTracker.nextBpAssessmentDate >= CAST(:lastAssessmentStartDate AS date))"
        + " AND (:lastAssessmentEndDate IS null OR pTracker.nextBpAssessmentDate <= CAST(:lastAssessmentEndDate AS date))"
        + " AND (:isRedRiskPatient IS null OR pTracker.isRedRiskPatient = :isRedRiskPatient)"
        + " AND ((:cvdRiskLevel) IS null OR pTracker.cvdRiskLevel in (:cvdRiskLevel))"
        + " AND ((:screeningReferral IS null OR pTracker.screeningReferral = :screeningReferral)"
        + " OR (:patientStatusNotScreened IS null OR pTracker.patientStatus != :patientStatusNotScreened))"
        + " AND (:isLabTestReferred IS null OR pTracker.isLabtestReferred = :isLabTestReferred)"
        + " AND (:isMedicationPrescribed IS null OR pTracker.isMedicationPrescribed = :isMedicationPrescribed)"
        + " AND (:patientStatusEnrolled IS null OR pTracker.patientStatus = :patientStatusEnrolled)"
        + " AND (:patientStatusNotEnrolled IS null OR pTracker.patientStatus != :patientStatusNotEnrolled)  AND pTracker.isDeleted = false"
        + " AND ((:programId IS null AND lower(pTracker.nationalId) = :nationalId)"
        + " OR (:programId IS NOT null AND (pTracker.programId = :programId OR pTracker.nationalId = :nationalId)))";
    
    public static final String ADVANCE_SEARCH_PATIENTS = FROM_PATIENT_TRACKER
        + " WHERE (:firstName IS null OR lower(pTracker.firstName) LIKE CONCAT(lower(:firstName), '%'))"
        + " AND (:lastName IS null OR lower(pTracker.lastName) LIKE CONCAT(lower(:lastName), '%'))"
        + " AND (:phoneNumber IS null OR pTracker.phoneNumber = :phoneNumber)"
        + " AND (:nextMedicalReviewStartDate IS null "
        + " OR pTracker.nextMedicalReviewDate >= CAST(:nextMedicalReviewStartDate AS date))"
        + " AND (:nextMedicalReviewEndDate IS null "
        + " OR pTracker.nextMedicalReviewDate <= CAST(:nextMedicalReviewEndDate AS date))"
        + " AND (:lastAssessmentStartDate IS null"
        + " OR pTracker.nextBpAssessmentDate >= CAST(:lastAssessmentStartDate AS date))"
        + " AND (:lastAssessmentEndDate IS null "
        + " OR pTracker.nextBpAssessmentDate <= CAST(:lastAssessmentEndDate AS date))"
        + " AND (:isRedRiskPatient IS null OR pTracker.isRedRiskPatient = :isRedRiskPatient)"
        + " AND ((:cvdRiskLevel) IS null OR pTracker.cvdRiskLevel in (:cvdRiskLevel))"
        + " AND ((:screeningReferral IS null OR pTracker.screeningReferral = :screeningReferral)"
        + " OR (:patientStatusNotScreened IS null OR pTracker.patientStatus != :patientStatusNotScreened) )"
        + " AND (:patientStatusEnrolled IS null OR pTracker.patientStatus = :patientStatusEnrolled)"
        + " AND (:patientStatusNotEnrolled IS null OR pTracker.patientStatus != :patientStatusNotEnrolled)"
        + " AND (:isLabTestReferred IS null OR pTracker.isLabtestReferred = :isLabTestReferred)"
        + " AND (:isMedicationPrescribed IS null OR pTracker.isMedicationPrescribed = :isMedicationPrescribed)"
        + " AND (:countryId IS null OR pTracker.countryId = :countryId)"
        + " AND (:operatingUnitId IS null OR pTracker.operatingUnitId = :operatingUnitId)"
        + " AND (:tenantId IS null OR pTracker.tenantId = :tenantId)"
        + " AND pTracker.isDeleted = :isDeleted ";
        
    /**
     * <p>
     * This method finds a patient tracker entity by national Id.
     * </p>
     *
     * @param nationalId - national id
     * @return PatientTracker Entity
     */
    public PatientTracker findByNationalIdIgnoreCase(String nationalId);
    
    /**
     * <p>
     * This method is used to get the patient tracker by id and deleted status.
     * </p>
     *
     * @param id
     * @param isDeleted
     * @return PatientTracker entity.
     */
    public PatientTracker findByIdAndIsDeleted(long id, boolean isDeleted);
    
    /**
     * <p>
     * To get patient tracker by it's id, tenant id, and patient status.
     * </p>
     *
     * @param id
     * @param status
     * @param tenantId
     * @return PatientTracker Entity
     */
    @Query(value = GET_PATIENT_TRACKER)
    public PatientTracker getPatientTracker(@Param(Constants.ID) Long id, @Param(FieldConstants.STATUS) String status,
        @Param(Constants.TENANT_PARAMETER_NAME) Long tenantId);
    
    /**
     * <p>
     * To get the patients list based on filters like status, cvd risk etc.,
     * </p>
     *
     * @param medicalReviewStartDate
     * @param medicalReviewEndDate
     * @param assessmentStartDate
     * @param assessmentEndDate
     * @param isRedRiskPatient
     * @param cvdRiskLevel
     * @param screeningReferral
     * @param isLabTestReferred
     * @param isMedicationPrescribed
     * @param patientStatusNotScreened
     * @param patientStatusEnrolled
     * @param patientStatusNotEnrolled
     * @param pageable
     * @return Patient trackers with pagination
     */
    @Query(value = GET_MY_PATIENTS_LIST)
    public Page<PatientTracker> getPatientsListWithPagination(
        @Param(Constants.NEXT_MEDICAL_REVIEW_START_DATE) String medicalReviewStartDate,
        @Param(Constants.NEXT_MEDICAL_REVIEW_END_DATE) String medicalReviewEndDate,
        @Param(Constants.LAST_ASSESSMENT_START_DATE) String assessmentStartDate,
        @Param(Constants.LAST_ASSESSMENT_END_DATE) String assessmentEndDate,
        @Param(Constants.IS_RED_RISK_PATIENT) Boolean isRedRiskPatient,
        @Param(Constants.CVD_RISK_LEVEL) List<String> cvdRiskLevel,
        @Param(Constants.SCREENING_REFERRAL) Boolean screeningReferral,
        @Param(Constants.IS_LAB_TEST_REFERRED) Boolean isLabTestReferred,
        @Param(Constants.IS_MEDICATION_PRESCRIBED) Boolean isMedicationPrescribed,
        @Param(Constants.PATIENT_STATUS_NOT_SCREENED) String patientStatusNotScreened,
        @Param(Constants.PATIENT_STATUS_ENROLLED) String patientStatusEnrolled,
        @Param(Constants.PATIENT_STATUS_NOT_ENROLLED) String patientStatusNotEnrolled,
        @Param(Constants.TENANT_PARAMETER_NAME) Long tenantId, Pageable pageable);
    
    /**
     * <p>
     * To get the list of patients based on filters like national id, program id etc.,
     * </p>
     *
     * @param tenantId
     * @param operatingUnitId
     * @param medicalReviewStartDate
     * @param medicalReviewEndDate
     * @param assessmentStartDate
     * @param assessmentEndDate
     * @param isRedRiskPatient
     * @param cvdRiskLevel
     * @param screeningReferral
     * @param isLabTestReferred
     * @param isMedicationPrescribed
     * @param patientStatusNotScreened
     * @param patientStatusEnrolled
     * @param patientStatusNotEnrolled
     * @param nationalId
     * @param programId
     * @param pageable
     * @return PatientTracker's with pagination.
     */
    @Query(value = SEARCH_PATIENTS)
    public Page<PatientTracker> searchPatientsWithPagination(@Param(Constants.TENANT_PARAMETER_NAME) Long tenantId,
        @Param(Constants.OPERATING_UNIT_ID) Long operatingUnitId,
        @Param(Constants.NEXT_MEDICAL_REVIEW_START_DATE) String medicalReviewStartDate,
        @Param(Constants.NEXT_MEDICAL_REVIEW_END_DATE) String medicalReviewEndDate,
        @Param(Constants.LAST_ASSESSMENT_START_DATE) String assessmentStartDate,
        @Param(Constants.LAST_ASSESSMENT_END_DATE) String assessmentEndDate,
        @Param(Constants.IS_RED_RISK_PATIENT) Boolean isRedRiskPatient,
        @Param(Constants.CVD_RISK_LEVEL) List<String> cvdRiskLevel,
        @Param(Constants.SCREENING_REFERRAL) Boolean screeningReferral,
        @Param(Constants.IS_LAB_TEST_REFERRED) Boolean isLabTestReferred,
        @Param(Constants.IS_MEDICATION_PRESCRIBED) Boolean isMedicationPrescribed,
        @Param(Constants.PATIENT_STATUS_NOT_SCREENED) String patientStatusNotScreened,
        @Param(Constants.PATIENT_STATUS_ENROLLED) String patientStatusEnrolled,
        @Param(Constants.PATIENT_STATUS_NOT_ENROLLED) String patientStatusNotEnrolled,
        @Param(Constants.PARAM_NATIONAL_ID) String nationalId, @Param(Constants.PROGRAM_ID) Long programId, Pageable pageable);
    
    /**
     * <p>
     * To get the list of patients based on filters like country id, operating unit id etc.,
     * </p>
     *
     * @param firstName
     * @param lastName
     * @param phoneNumber
     * @param medicalReviewStartDate
     * @param medicalReviewEndDate
     * @param assessmentStartDate
     * @param assessmentEndDate
     * @param isRedRiskPatient
     * @param cvdRiskLevel
     * @param screeningReferral
     * @param patientStatusNotScreened
     * @param patientStatusEnrolled
     * @param patientStatusNotEnrolled
     * @param isLabTestReferred
     * @param isMedicationPrescribed
     * @param countryId
     * @param operatingUnitId
     * @param isDeleted
     * @param pageable
     * @return PatientTracker's with pagination.
     */
    @Query(value = ADVANCE_SEARCH_PATIENTS)
    public Page<PatientTracker> getPatientsWithAdvanceSearch(@Param(Constants.PARAM_FIRST_NAME) String firstName,
        @Param(Constants.PARAM_LAST_NAME) String lastName, @Param(Constants.PARAM_PHONE_NUMBER) String phoneNumber,
        @Param(Constants.NEXT_MEDICAL_REVIEW_START_DATE) String medicalReviewStartDate,
        @Param(Constants.NEXT_MEDICAL_REVIEW_END_DATE) String medicalReviewEndDate,
        @Param(Constants.LAST_ASSESSMENT_START_DATE) String assessmentStartDate,
        @Param(Constants.LAST_ASSESSMENT_END_DATE) String assessmentEndDate,
        @Param(Constants.IS_RED_RISK_PATIENT) Boolean isRedRiskPatient,
        @Param(Constants.CVD_RISK_LEVEL) List<String> cvdRiskLevel,
        @Param(Constants.SCREENING_REFERRAL) Boolean screeningReferral,
        @Param(Constants.PATIENT_STATUS_NOT_SCREENED) String patientStatusNotScreened,
        @Param(Constants.PATIENT_STATUS_ENROLLED) String patientStatusEnrolled,
        @Param(Constants.PATIENT_STATUS_NOT_ENROLLED) String patientStatusNotEnrolled,
        @Param(Constants.IS_LAB_TEST_REFERRED) Boolean isLabTestReferred,
        @Param(Constants.IS_MEDICATION_PRESCRIBED) Boolean isMedicationPrescribed,
        @Param(Constants.COUNTRY_ID) Long countryId, @Param(Constants.OPERATING_UNIT_ID) Long operatingUnitId,
        @Param(Constants.IS_DELETED) boolean isDeleted,@Param(Constants.TENANT_PARAMETER_NAME) Long tenantId, Pageable pageable);

}
