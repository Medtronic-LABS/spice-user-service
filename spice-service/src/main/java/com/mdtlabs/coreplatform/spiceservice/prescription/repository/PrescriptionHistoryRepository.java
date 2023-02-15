package com.mdtlabs.coreplatform.spiceservice.prescription.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;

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
public interface PrescriptionHistoryRepository extends JpaRepository<PrescriptionHistory, Long> {

    public static final String GET_PRESCRIPTIONS = "select * from (select *, rank() over (partition by prescription_id order by created_at desc) from prescription_history where patient_visit_id=:patientVisitId) as a where a.rank = 1";

    public static final String GET_PRESCRIPTION_HISTORY = "SELECT * FROM (SELECT *, row_number() "
            + "OVER (PARTITION BY prescription_id,"
            + " patient_visit_id ORDER BY created_at DESC) AS row_number FROM prescription_history "
            + " WHERE (:prescriptionId IS null OR prescription_id = :prescriptionId )"
            + " AND (:patientVisitId IS null OR patient_visit_id = :patientVisitId)"
            + " AND (:patientTrackId IS null OR patient_track_id = :patientTrackId) ) prescriptionhistories"
            + " WHERE row_number = 1 ORDER BY created_at ASC";

    public static final String GET_FILL_PRESCRIPTION_HISTORY = "FROM PrescriptionHistory"
            + " WHERE patientTrackId = :patientTrackId AND patientVisitId = :patientVisitId"
            + " AND prescriptionFilledDays != :prescriptionFilledDays"
            + " AND lastRefillDate IS NOT null ORDER BY createdAt DESC ";
    
    /**
     * <p>
     * To get fill prescription history.
     * </p>
     *
     * @param patientTrackId
     * @param patientVisitId
     * @param prescriptionFilledDays
     * @return List of PrescriptionHistory entity
     */
    @Query(value = GET_FILL_PRESCRIPTION_HISTORY)
    public List<PrescriptionHistory> getFillPrescriptionHistory(@Param(Constants.PATIENT_TRACK_ID) Long patientTrackId,
            @Param(Constants.PATIENT_VISIT_ID) Long patientVisitId, @Param(Constants.PRESCRIPTION_FILLED_DAYS) int prescriptionFilledDays);
    
    /**
     * <p>
     * To get prescription history.
     * </p>
     *
     * @param prescriptionId
     * @param patientVisitId
     * @param patientTrackId
     * @return List of PrescriptionHistory entity
     */
    @Query(value = GET_PRESCRIPTION_HISTORY, nativeQuery = true)
    public List<PrescriptionHistory> getPrescriptionHistory(@Param(Constants.PRESCRIPTION_ID) Long prescriptionId,
            @Param(Constants.PATIENT_VISIT_ID) Long patientVisitId, @Param(Constants.PATIENT_TRACK_ID) Long patientTrackId);
    
    /**
     * <p>
     * To get latest prescription by patient visit id.
     * </p>
     *
     * @param patientVisitId
     * @return List of PrescriptionHistory entity.
     */
    @Query(value = GET_PRESCRIPTIONS, nativeQuery = true)
    public List<PrescriptionHistory> getPrescriptions(@Param(Constants.PATIENT_VISIT_ID) Long patientVisitId);
    
    /**
     * <p>
     * To get latest prescription by patient track id.
     * </p>
     *
     * @param patientTrackId
     * @param prescriptionFilledDays
     * @return PrescriptionHistory
     */
    public PrescriptionHistory findFirstByPatientTrackIdAndPrescriptionFilledDaysGreaterThanOrderByUpdatedAtDesc(
            long patientTrackId, int prescriptionFilledDays);

    /**
     * <p>
     * Get list of PrescriptionHistory by patientTracker.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return PrescriptionHistory entity
     */
    public List<PrescriptionHistory> findByPatientTrackIdAndIsDeleted(long patientTrackId, boolean isDeleted);

    /**
     * <p>
     * Get list of PrescriptionHistory by patientTracker.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return PrescriptionHistory entity
     */
    public List<PrescriptionHistory> findBypatientTrackId(long patientTrackId);
}
