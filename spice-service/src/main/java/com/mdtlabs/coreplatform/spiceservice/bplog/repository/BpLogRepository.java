package com.mdtlabs.coreplatform.spiceservice.bplog.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the BpLog module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 */
@Repository
public interface BpLogRepository extends JpaRepository<BpLog, Long> {

    public static final String GET_BP_LOG_BY_PATIENT_TRACK_ID = "select bplog from BpLog as bplog where "
            + "bplog.patientTrackId = :patientTrackId and isLatest=true and "
            + "bplog.createdAt > :today order by bplog.updatedAt";

    public static final String GET_BP_LOGS_COUNT = "Select count(id) from bp_log where patient_track_id=:patientTrackId and "
            + "is_deleted=false";

    /**
     * Find Bplog by patientTracker and isDeleted and isLatest.
     *
     * @param patientTrackId - patient track id
     * @param isDeleted      - true or false
     * @param isLatest       - true or false
     * @return BpLog entity
     */
    public BpLog findByPatientTrackIdAndIsDeletedAndIsLatest(long patientTrackId, boolean isDeleted, boolean isLatest);

    /**
     * Find list of Bplog by patientTrackId and isCreated within 24 hours.
     *
     * @param patientTrackId - patient track id
     * @param date           - date
     * @return BpLog entity
     */
    @Query(value = GET_BP_LOG_BY_PATIENT_TRACK_ID)
    public List<BpLog> findByPatientTrackIdAndIsCreatedToday(@Param("patientTrackId") long patientTrackId,
            @Param("today") Date date);

    /**
     * Get list of Bplogs by patient track id.
     *
     * @param patientTrackId - patient track id
     * @return BpLog - entity
     */
    public List<BpLog> findBypatientTrackId(long patientTrackId);

    /**
     * Gets BpLogs based on patientTrackId.
     *
     * @param id       - PatientTrackId
     * @param pageable - Pageable object
     * @return Pagable - BpLog entity.
     */
    public Page<BpLog> findByPatientTrackIdAndIsDeletedFalseOrderByUpdatedAtDesc(Long patientTrackId, Pageable pageable);

    /**
     * Gets BpLog based on id and patient track id.
     *
     * @param id             - id
     * @param isDeleted      - true or false
     * @param patientTrackId - patient track id
     * @return BpLog - entity
     */
    public BpLog findByIdAndIsDeletedAndPatientTrackId(Long id, Boolean isDeleted, Long patientTrackId);

    /**
     * Gets BpLog based on patient track id.
     *
     * @param patientTrackId - patient track id
     * @param booleanFalse   - false
     * @return BpLog - entity
     */
    public BpLog findFirstByPatientTrackIdAndIsDeletedOrderByBpTakenOnDesc(long patientTrackId, Boolean booleanFalse);

    /**
     * Gets Bplog count based on patient track id.
     *
     * @param id - PatientTrackId
     */
    @Query(value = GET_BP_LOGS_COUNT, nativeQuery = true)
    public Integer totalBpLogCount(@Param("patientTrackId") Long id);
    
	public BpLog findBypatientTrackIdAndIsLatestTrueAndIsDeletedFalse(Long patientTrackId);
	
	/**
	 * <p>
	 * Gets Bplog by patient track id.
	 * </p>
	 *
	 * @param patientTrackId
	 * @param pagination
	 * @return BpLog entities with pagination
	 */
    public Page<BpLog> findByPatientTrackIdAndIsDeletedFalse(Long patientTrackId, Pageable pagination);
	
    
}
