package com.mdtlabs.coreplatform.spiceservice.patientvisit.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;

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
public interface PatientVisitRepository extends JpaRepository<PatientVisit, Long> {

    public static final String GET_PATIENT_VISIT_BY_TRACK_ID = "SELECT * from patient_visit "
        + " where patient_track_id=:patientTrackId and is_deleted=false and visit_date between"
        + " CAST(:startDate AS TIMESTAMP) and CAST(:endDate AS TIMESTAMP)";

    public static final String GET_PATIENT_VISIT_DATES = "SELECT visit from PatientVisit as visit "
        + " WHERE visit.patientTrackId =:patientTrackId"
        + " AND (:isInvestigation is null or visit.isInvestigation=:isInvestigation)"
        + " AND (:isMedicalReview is null or visit.isMedicalReview=:isMedicalReview) "
        + " AND (:isPrescription is null or visit.isPrescription=:isPrescription)"
        + " AND visit.isDeleted=false ORDER BY visit.visitDate";
    
    public static final String GET_ALL_PATIENT_VISIT_DATES = "SELECT visit from PatientVisit as visit "
        + " WHERE visit.patientTrackId =:patientTrackId AND visit.isDeleted=false"
        + " AND (visit.isInvestigation=true OR visit.isMedicalReview=true OR visit.isPrescription=true)"
        + " ORDER BY visit.visitDate";

    /**
     * <p>
     * This method is used get patient visit based on id and visit date range.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @param startDate - start date
     * @param endDate - end date
     * @return PatientVisit entity
     */
    @Query(value = GET_PATIENT_VISIT_BY_TRACK_ID, nativeQuery = true)
    public PatientVisit getPatientVisitByTrackId(@Param(Constants.PATIENT_TRACK_ID) Long patientTrackId,
        @Param(Constants.START_DATE) String startDate, @Param(Constants.END_DATE) String endDate);

    /**
     * <p>
     * Gets patientVisit dates based on fields like patient track id, investigation,
     * medical review, and prescription.
     * </p>
     *
     * @param patientTrackId  Patient tracker Id
     * @param isInvestigation - true or false
     * @param isMedicalReview - true or false
     * @param isPrescription - true or false
     * @return List of PatientVisit Entities.
     */
    @Query(value = GET_PATIENT_VISIT_DATES)
    List<PatientVisit> getPatientVisitDates(@Param(Constants.PATIENT_TRACK_ID) Long patientTrackId,
        @Param(Constants.IS_INVESTIGATION) Boolean isInvestigation, @Param(Constants.IS_MEDICAL_REVIEW) Boolean isMedicalReview,
        @Param(Constants.IS_PRESCRIPTION) Boolean isPrescription);

    /**
     * <p>
     * This method is used to get patient visit by id.
     * </p>
     *
     * @param id        - patient visit id
     * @param isDeleted - true or false
     * @return PatientVisit entity
     */
    public PatientVisit findByIdAndIsDeleted(Long id, boolean isDeleted);

    /**
     * <p>
     * This method is used to get patient visit by id and tenant id.
     * </p>
     *
     * @param id       - patient visit id
     * @param tenantId - tenant id
     * @return PatientVisit entity
     */
    public PatientVisit findByIdAndTenantId(Long id, Long tenantId);
    
    /**
     * <p>
     * This method is used to get patient visits.
     * </p>
     *
     * @param patientTrackId
     * @return List of PatientVisit entity.
     */
    @Query(value = GET_ALL_PATIENT_VISIT_DATES)
    public List<PatientVisit> getPatientVisitDates(@Param(Constants.PATIENT_TRACK_ID) Long patientTrackId);

    /**
     * <p>
     * This method is used to get patient visits by tracker id.
     * </p>
     *
     * @param patientTrackId
     * @return List of PatientVisit entity.
     */
    public List<PatientVisit> findBypatientTrackId(long patientTrackId);

    /**
     * <p>
     * This method is used to get patient visits by tracker id and isDeleted.
     * </p>
     *
     * @param patientTrackId
     * @return List of PatientVisit entity.
     */    
    public List<PatientVisit> findByPatientTrackIdAndIsDeleted(Long patientTrackId,
        	Boolean isDeleted);
}
