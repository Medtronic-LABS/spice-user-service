package com.mdtlabs.coreplatform.spiceservice.patienttracker.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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

    public static final String UPDATE_PATIENTTRAKER_FOR_BP_LOG = "update PatientTracker as "
            + "pTracker set pTracker.height=:height , pTracker.weight=:weight, pTracker.bmi=:bmi ,"
            + " pTracker.avgSystolic=:avgSystolic , pTracker.avgDiastolic=:avgDiastolic , "
            + "pTracker.avgPulse=:avgPulse , pTracker.cvdRiskLevel=:cvdRiskLevel , "
            + "pTracker.cvdRiskScore=:cvdRiskScore, pTracker.nextBpAssessmentDate="
            + ":nextBpAssessmentDate where pTracker.id=:patientTrackerId";

    public static final String UPDATE_RED_RISK_STATUS = "UPDATE PatientTracker as "
            + "pTracker set pTracker.isRedRiskPatient=:status where pTracker.id=:patientTrackerId";

        public static final String GET_MY_PATIENTS_LIST = "FROM PatientTracker as pTracker"
        + "  WHERE (:nextMedicalReviewStartDate IS null OR pTracker.nextMedicalReviewDate >= CAST(:nextMedicalReviewStartDate AS date))"
        + "  AND (:nextMedicalReviewEndDate IS null OR pTracker.nextMedicalReviewDate <= CAST(:nextMedicalReviewEndDate AS date))"
        + "  AND (:lastAssessmentStartDate IS null OR pTracker.nextBpAssessmentDate >= CAST(:lastAssessmentStartDate AS date))"
        + "  AND (:lastAssessmentEndDate IS null OR pTracker.nextBpAssessmentDate <= CAST(:lastAssessmentEndDate AS date))"
        + "  AND (:isRedRiskPatient IS null OR pTracker.isRedRiskPatient = :isRedRiskPatient)"
        + "  AND (:cvdRiskLevel IS null OR pTracker.cvdRiskLevel in (:cvdRiskLevel))"
        + "  AND ((:screeningReferral IS null OR pTracker.screeningReferral = :screeningReferral)"
        + "  AND (:isLabTestReferred IS null OR pTracker.isLabtestReferred = :isLabTestReferred)"
        + "  AND (:isMedicationPrescribed IS null OR pTracker.isMedicationPrescribed = :isMedicationPrescribed)"
        + "  OR (:patientStatusNotScreened IS null OR pTracker.patientStatus != :patientStatusNotScreened) )"
        + "  AND (:patientStatusEnrolled IS null OR pTracker.patientStatus = :patientStatusEnrolled)"
        + "  AND (:patientStatusNotEnrolled IS null OR pTracker.patientStatus != :patientStatusNotEnrolled)";

        public static final String GET_MY_PATIENTS_LIST_COUNT = "select count(pTracker.id) FROM PatientTracker as pTracker"
        + "  WHERE (:nextMedicalReviewStartDate IS null OR pTracker.nextMedicalReviewDate >= CAST(:nextMedicalReviewStartDate AS date))"
        + "  AND (:nextMedicalReviewEndDate IS null OR pTracker.nextMedicalReviewDate <= CAST(:nextMedicalReviewEndDate AS date))"
        + "  AND (:lastAssessmentStartDate IS null OR pTracker.nextBpAssessmentDate >= CAST(:lastAssessmentStartDate AS date))"
        + "  AND (:lastAssessmentEndDate IS null OR pTracker.nextBpAssessmentDate <= CAST(:lastAssessmentEndDate AS date))"
        + "  AND (:isRedRiskPatient IS null OR pTracker.isRedRiskPatient = :isRedRiskPatient)"
        + "  AND (:cvdRiskLevel IS null OR pTracker.cvdRiskLevel in (:cvdRiskLevel))"
        + "  AND ((:screeningReferral IS null OR pTracker.screeningReferral = :screeningReferral)"
        + "  AND (:isLabTestReferred IS null OR pTracker.isLabtestReferred = :isLabTestReferred)" 
        + "  AND (:isMedicationPrescribed IS null OR pTracker.isMedicationPrescribed = :isMedicationPrescribed)"
        + "  OR (:patientStatusNotScreened IS null OR pTracker.patientStatus != :patientStatusNotScreened) )"
        + "  AND (:patientStatusEnrolled IS null OR pTracker.patientStatus = :patientStatusEnrolled)"
        + "  AND (:patientStatusNotEnrolled IS null OR pTracker.patientStatus != :patientStatusNotEnrolled)";

        public static final String SEARCH_PATIENTS = "FROM PatientTracker as pTracker"
        + " WHERE (:tenantId IS null OR pTracker.tenantId = :tenantId) "
        + " AND (:operatingUnitId IS null OR pTracker.operatingUnitId = :operatingUnitId)"
        + " AND (:nextMedicalReviewStartDate IS null OR pTracker.nextMedicalReviewDate >= CAST(:nextMedicalReviewStartDate AS date))"
        + " AND (:nextMedicalReviewEndDate IS null OR pTracker.nextMedicalReviewDate <= CAST(:nextMedicalReviewEndDate AS date))"
        + " AND (:lastAssessmentStartDate IS null OR pTracker.nextBpAssessmentDate >= CAST(:lastAssessmentStartDate AS date))"
        + " AND (:lastAssessmentEndDate IS null OR pTracker.nextBpAssessmentDate <= CAST(:lastAssessmentEndDate AS date))"
        + " AND (:isRedRiskPatient IS null OR pTracker.isRedRiskPatient = :isRedRiskPatient)"
        + " AND (:cvdRiskLevel IS null OR pTracker.cvdRiskLevel in :cvdRiskLevel)"
        + " AND ((:screeningReferral IS null OR pTracker.screeningReferral = :screeningReferral)"
        + " AND (:isLabTestReferred IS null OR pTracker.isLabtestReferred = :isLabTestReferred)"
        + " AND (:isMedicationPrescribed IS null OR pTracker.isMedicationPrescribed = :isMedicationPrescribed)"
        + " OR (:patientStatusNotScreened IS null OR pTracker.patientStatus != :patientStatusNotScreened) )"
        + " AND (:patientStatusEnrolled IS null OR pTracker.patientStatus = :patientStatusEnrolled)"
        + " AND (:patientStatusNotEnrolled IS null OR pTracker.patientStatus != :patientStatusNotEnrolled)  AND pTracker.isDeleted = false"
        + " AND (:programId IS null OR lower(pTracker.nationalId) = lower(:nationalId))"
        + " AND (:programId IS NOT null AND (pTracker.programId = :programId OR pTracker.nationalId = :nationalId))";

        // + " AND (CASE WHEN (:programId IS null) THEN (lower(pTracker.nationalId) = lower(:nationalId))"
        // + " ELSE (pTracker.programId = :programId OR pTracker.nationalId = :nationalId) END)";

    public static final String SEARCH_PATIENTS_COUNT = "SELECT count(pTracker.id) FROM PatientTracker as pTracker"
    + " WHERE (:tenantId IS null OR pTracker.tenantId = :tenantId) "
    + " AND (:operatingUnitId IS null OR pTracker.operatingUnitId = :operatingUnitId)"
    + " AND (:nextMedicalReviewStartDate IS null OR pTracker.nextMedicalReviewDate >= CAST(:nextMedicalReviewStartDate AS date))"
    + " AND (:nextMedicalReviewEndDate IS null OR pTracker.nextMedicalReviewDate <= CAST(:nextMedicalReviewEndDate AS date))"
    + " AND (:lastAssessmentStartDate IS null OR pTracker.nextBpAssessmentDate >= CAST(:lastAssessmentStartDate AS date))"
    + " AND (:lastAssessmentEndDate IS null OR pTracker.nextBpAssessmentDate <= CAST(:lastAssessmentEndDate AS date))"
    + " AND (:isRedRiskPatient IS null OR pTracker.isRedRiskPatient = :isRedRiskPatient)"
    + " AND (:cvdRiskLevel IS null OR pTracker.cvdRiskLevel in :cvdRiskLevel)"
    + " AND ((:screeningReferral IS null OR pTracker.screeningReferral = :screeningReferral)"
    + " AND (:isLabTestReferred IS null OR pTracker.isLabtestReferred = :isLabTestReferred)"
    + " AND (:isMedicationPrescribed IS null OR pTracker.isMedicationPrescribed = :isMedicationPrescribed)"
    + " OR (:patientStatusNotScreened IS null OR pTracker.patientStatus != :patientStatusNotScreened) )"
    + " AND (:patientStatusEnrolled IS null OR pTracker.patientStatus = :patientStatusEnrolled)"
    + " AND (:patientStatusNotEnrolled IS null OR pTracker.patientStatus != :patientStatusNotEnrolled)  AND pTracker.isDeleted = false"
    + " AND (:programId IS null OR lower(pTracker.nationalId) = lower(:nationalId))"
+ " AND (:programId IS NOT null and (pTracker.programId = :programId OR pTracker.nationalId = :nationalId))";

//     + " AND (CASE WHEN (:programId IS null) THEN (lower(pTracker.nationalId) = lower(:nationalId))"
//     + " ELSE (pTracker.programId = :programId OR pTracker.nationalId = :nationalId) END)";

    public static final String ADVANCE_SEARCH_PATIENTS = "FROM PatientTracker as pTracker"
            + " WHERE (:firstName IS null OR lower(pTracker.firstName) LIKE CONCAT(lower(:firstName), '%'))"
            + " AND (:lastName IS null OR lower(pTracker.lastName) LIKE CONCAT(lower(:lastName), '%'))"
            + " AND (:phoneNumber IS null OR pTracker.phoneNumber = :phoneNumber)"
            + " AND (:nextMedicalReviewStartDate IS null "
            + "OR pTracker.nextMedicalReviewDate >= CAST(:nextMedicalReviewStartDate AS date))"
            + " AND (:nextMedicalReviewEndDate IS null "
            + "OR pTracker.nextMedicalReviewDate <= CAST(:nextMedicalReviewEndDate AS date))"
            + " AND (:lastAssessmentStartDate IS null"
            + " OR pTracker.nextBpAssessmentDate >= CAST(:lastAssessmentStartDate AS date))"
            + " AND (:lastAssessmentEndDate IS null "
            + "OR pTracker.nextBpAssessmentDate <= CAST(:lastAssessmentEndDate AS date))"
            + " AND (:isRedRiskPatient IS null OR pTracker.isRedRiskPatient = :isRedRiskPatient)"
            + " AND (:cvdRiskLevel IS null OR pTracker.cvdRiskLevel in :cvdRiskLevel)"
            + " AND ((:screeningReferral IS null OR pTracker.screeningReferral = :screeningReferral)"
            + " OR (:patientStatusNotScreened IS null OR pTracker.patientStatus != :patientStatusNotScreened) )"
            + " AND (:patientStatusEnrolled IS null OR pTracker.patientStatus = :patientStatusEnrolled)"
            + " AND (:patientStatusNotEnrolled IS null OR pTracker.patientStatus != :patientStatusNotEnrolled)"
            + " AND (:isLabtestReferred IS null OR pTracker.isLabtestReferred = :isLabtestReferred)"
            + " AND (:isMedicationPrescribed IS null OR pTracker.isMedicationPrescribed = :isMedicationPrescribed)"
            + " AND (:countryId IS null OR pTracker.countryId = :countryId)"
            + " AND (:operatingUnitId IS null OR pTracker.operatingUnitId = :operatingUnitId)"
            + " AND pTracker.isDeleted = :isDeleted ";

    public static final String ADVANCE_SEARCH_PATIENTS_COUNT = "SELECT count(pTracker.id) FROM PatientTracker as pTracker"
    + " WHERE (:firstName IS null OR lower(pTracker.firstName) LIKE CONCAT(lower(:firstName), '%'))"
    + " AND (:lastName IS null OR lower(pTracker.lastName) LIKE CONCAT(lower(:lastName), '%'))"
    + " AND (:phoneNumber IS null OR pTracker.phoneNumber = :phoneNumber)"
    + " AND (:nextMedicalReviewStartDate IS null "
    + "OR pTracker.nextMedicalReviewDate >= CAST(:nextMedicalReviewStartDate AS date))"
    + " AND (:nextMedicalReviewEndDate IS null "
    + "OR pTracker.nextMedicalReviewDate <= CAST(:nextMedicalReviewEndDate AS date))"
    + " AND (:lastAssessmentStartDate IS null"
    + " OR pTracker.nextBpAssessmentDate >= CAST(:lastAssessmentStartDate AS date))"
    + " AND (:lastAssessmentEndDate IS null "
    + "OR pTracker.nextBpAssessmentDate <= CAST(:lastAssessmentEndDate AS date))"
    + " AND (:isRedRiskPatient IS null OR pTracker.isRedRiskPatient = :isRedRiskPatient)"
    + " AND (:cvdRiskLevel IS null OR pTracker.cvdRiskLevel in :cvdRiskLevel)"
    + " AND ((:screeningReferral IS null OR pTracker.screeningReferral = :screeningReferral)"
    + " OR (:patientStatusNotScreened IS null OR pTracker.patientStatus != :patientStatusNotScreened) )"
    + " AND (:patientStatusEnrolled IS null OR pTracker.patientStatus = :patientStatusEnrolled)"
    + " AND (:patientStatusNotEnrolled IS null OR pTracker.patientStatus != :patientStatusNotEnrolled)"
    + " AND (:isLabtestReferred IS null OR pTracker.isLabtestReferred = :isLabtestReferred)"
    + " AND (:isMedicationPrescribed IS null OR pTracker.isMedicationPrescribed = :isMedicationPrescribed)"
    + " AND (:countryId IS null OR pTracker.countryId = :countryId)"
    + " AND (:operatingUnitId IS null OR pTracker.operatingUnitId = :operatingUnitId)"
    + " AND pTracker.isDeleted = :isDeleted ";

    public static final String UPDATE_LATEST_REFERRAL = "UPDATE PatientTracker as tracker set "
            + "tracker.isLabtestReferred = :isLabTestReferred, "
            + "tracker.tenantId = :tenantId where tracker.id = :id ";

    public static final String UPDATE_MEDICATION_PRESCRIBED = "UPDATE PatientTracker as tracker set "
            + "tracker.isMedicationPrescribed = :isMedicationPrescribed where tracker.id = :id ";

    public PatientTracker findByNationalId(String nationalId);

    @Query(value = GET_MY_PATIENTS_LIST_COUNT)
    public int getPatientsListCount(@Param("nextMedicalReviewStartDate") String medicalReviewStartDate,
            @Param("nextMedicalReviewEndDate") String medicalReviewEndDate,
            @Param("lastAssessmentStartDate") String assessmentStartDate,
            @Param("lastAssessmentEndDate") String assessmentEndDate,
            @Param("isRedRiskPatient") Boolean isRedRiskPatient, @Param("cvdRiskLevel") List<String> cvdRiskLevel,
            @Param("screeningReferral") Boolean screeningReferral,
            @Param("isLabTestReferred") Boolean isLabTestReferred,
            @Param("isMedicationPrescribed") Boolean isMedicationPrescribed,
            @Param("patientStatusNotScreened") String patientStatusNotScreened,
            @Param("patientStatusEnrolled") String patientStatusEnrolled,
            @Param("patientStatusNotEnrolled") String patientStatusNotEnrolled);

    @Query(value = GET_MY_PATIENTS_LIST)
    public Page<PatientTracker> getPatientsListWithPagination(
            @Param("nextMedicalReviewStartDate") String medicalReviewStartDate,
            @Param("nextMedicalReviewEndDate") String medicalReviewEndDate,
            @Param("lastAssessmentStartDate") String assessmentStartDate,
            @Param("lastAssessmentEndDate") String assessmentEndDate,
            @Param("isRedRiskPatient") Boolean isRedRiskPatient, @Param("cvdRiskLevel") List<String> cvdRiskLevel,
            @Param("screeningReferral") Boolean screeningReferral,
            @Param("isLabTestReferred") Boolean isLabTestReferred,
            @Param("isMedicationPrescribed") Boolean isMedicationPrescribed,
            @Param("patientStatusNotScreened") String patientStatusNotScreened,
            @Param("patientStatusEnrolled") String patientStatusEnrolled,
            @Param("patientStatusNotEnrolled") String patientStatusNotEnrolled, Pageable pageable);

    public PatientTracker findByIdAndIsDeleted(long id, boolean isDeleted);

    @Query(value = SEARCH_PATIENTS)
    public Page<PatientTracker> searchPatientsWithPagination(@Param("tenantId") Long tenantId,
            @Param("operatingUnitId") Long operatingUnitId,
            @Param("nextMedicalReviewStartDate") String medicalReviewStartDate,
            @Param("nextMedicalReviewEndDate") String medicalReviewEndDate,
            @Param("lastAssessmentStartDate") String assessmentStartDate,
            @Param("lastAssessmentEndDate") String assessmentEndDate,
            @Param("isRedRiskPatient") Boolean isRedRiskPatient, @Param("cvdRiskLevel") List<String> cvdRiskLevel,
            @Param("screeningReferral") Boolean screeningReferral,
            @Param("isLabTestReferred") Boolean isLabTestReferred,
            @Param("isMedicationPrescribed") Boolean isMedicationPrescribed,
            @Param("patientStatusNotScreened") String patientStatusNotScreened,
            @Param("patientStatusEnrolled") String patientStatusEnrolled,
            @Param("patientStatusNotEnrolled") String patientStatusNotEnrolled, @Param("nationalId") String nationalId,
            @Param("programId") String programId, Pageable pageable);

    @Query(value = SEARCH_PATIENTS_COUNT)
    public int getSearchPatientsCount(@Param("tenantId") Long tenantId, @Param("operatingUnitId") Long operatingUnitId,
            @Param("nextMedicalReviewStartDate") String medicalReviewStartDate,
            @Param("nextMedicalReviewEndDate") String medicalReviewEndDate,
            @Param("lastAssessmentStartDate") String assessmentStartDate,
            @Param("lastAssessmentEndDate") String assessmentEndDate,
            @Param("isRedRiskPatient") Boolean isRedRiskPatient, @Param("cvdRiskLevel") List<String> cvdRiskLevel,
            @Param("screeningReferral") Boolean screeningReferral,
            @Param("isLabTestReferred") Boolean isLabTestReferred,
            @Param("isMedicationPrescribed") Boolean isMedicationPrescribed,
            @Param("patientStatusNotScreened") String patientStatusNotScreened,
            @Param("patientStatusEnrolled") String patientStatusEnrolled,
            @Param("patientStatusNotEnrolled") String patientStatusNotEnrolled, @Param("nationalId") String nationalId,
            @Param("programId") String programId);

    @Query(value = ADVANCE_SEARCH_PATIENTS)
    public Page<PatientTracker> getPatientsWithAdvanceSearch(@Param("firstName") String firstName,
            @Param("lastName") String lastName, @Param("phoneNumber") String phoneNumber,
            @Param("nextMedicalReviewStartDate") String medicalReviewStartDate,
            @Param("nextMedicalReviewEndDate") String medicalReviewEndDate,
            @Param("lastAssessmentStartDate") String assessmentStartDate,
            @Param("lastAssessmentEndDate") String assessmentEndDate,
            @Param("isRedRiskPatient") Boolean isRedRiskPatient, @Param("cvdRiskLevel") List<String> cvdRiskLevel,
            @Param("screeningReferral") Boolean screeningReferral,
            @Param("patientStatusNotScreened") String patientStatusNotScreened,
            @Param("patientStatusEnrolled") String patientStatusEnrolled,
            @Param("patientStatusNotEnrolled") String patientStatusNotEnrolled,
            @Param("isLabtestReferred") Boolean isLabtestReferred,
            @Param("isMedicationPrescribed") Boolean isMedicationPrescribed, @Param("countryId") Long countryId,
            @Param("operatingUnitId") Long operatingUnitId, @Param("isDeleted") boolean isDeleted, Pageable pageable);

    @Query(value = ADVANCE_SEARCH_PATIENTS_COUNT)
    public int getPatientsWithAdvanceSearchCount(@Param("firstName") String firstName,
            @Param("lastName") String lastName, @Param("phoneNumber") String phoneNumber,
            @Param("nextMedicalReviewStartDate") String medicalReviewStartDate,
            @Param("nextMedicalReviewEndDate") String medicalReviewEndDate,
            @Param("lastAssessmentStartDate") String assessmentStartDate,
            @Param("lastAssessmentEndDate") String assessmentEndDate,
            @Param("isRedRiskPatient") Boolean isRedRiskPatient, @Param("cvdRiskLevel") List<String> cvdRiskLevel,
            @Param("screeningReferral") Boolean screeningReferral,
            @Param("patientStatusNotScreened") String patientStatusNotScreened,
            @Param("patientStatusEnrolled") String patientStatusEnrolled,
            @Param("patientStatusNotEnrolled") String patientStatusNotEnrolled,
            @Param("isLabtestReferred") Boolean isLabtestReferred,
            @Param("isMedicationPrescribed") Boolean isMedicationPrescribed, @Param("countryId") Long countryId,
            @Param("operatingUnitId") Long operatingUnitId, @Param("isDeleted") boolean isDeleted);

    public static final String GET_PATIENT_TRACKER = "from PatientTracker as tracker where tracker.id=:id and tracker.patientStatus=:status and tracker.tenantId=:tenantId and tracker.isDeleted=false";


    /**
     * This method finds a patientTracker entity by national Id.
     *
     * @param nationalId - national id
     * @return PatientTracker Entity
     */
    public PatientTracker findByNationalIdIgnoreCase(String nationalId);

    /**
     * This method is used to update red risk patient status.
     *
     * @param patientTrackerId - patient tracker id
     * @param status           - status
     * @return int - updated status
     */
    @Transactional
    @Modifying
    @Query(value = UPDATE_RED_RISK_STATUS)
    public int updateRedRiskPatientStatus(@Param("patientTrackerId") long patientTrackerId,
            @Param("status") boolean status);

    /**
     * Updates isLabTestReferred and tenantId for a patientTrackerId.
     *
     * @param patientTrackId    - patient track id
     * @param tenantId          - tenant id
     * @param isLabTestReferred - true or false
     * @author Niraimathi S
     */
    @Transactional
    @Modifying
    @Query(value = UPDATE_LATEST_REFERRAL)
    void updatePatientTrackerLabtestReferral(@Param("id") long patientTrackId, @Param("tenantId") Long tenantId,
            @Param("isLabTestReferred") boolean isLabTestReferred);

    /**
     * This method is used to update fill prescription.
     *
     * @param id                     - patient tracker id
     * @param isMedicationPrescribed - true or false
     */
    @Transactional
    @Modifying
    @Query(value = UPDATE_MEDICATION_PRESCRIBED)
    void updateForFillPrescription(@Param("id") long id,
            @Param("isMedicationPrescribed") boolean isMedicationPrescribed);

    @Query(value = GET_PATIENT_TRACKER)
    PatientTracker getPatientTracker(@Param("id") Long id, @Param("status") String status,
            @Param("tenantId") Long tenantId);

}
