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
 * @author Karthick Murugesan
 */
@Repository
public interface BpLogRepository extends JpaRepository<BpLog, Long> {

	static final String GET_BP_LOG_BY_PATIENT_TRACK_ID = "select bplog from BpLog as bplog where "
		+ "bplog.patientTrackId = :patientTrackId and isLatest=true and " + "bplog.createdAt > :yesterday order by bplog.updatedAt";

	public static final String UPDATE_BP_LOG_LATEST_STATUS = "update BpLog as bplog set bplog.isLatest=:isLatest"
		+ " where bplog.patientTrackId=:patientTrackId";

	static final String GET_BP_LOGS = "Select * from bp_log where patient_track_id=:patientTrackId and "
			+ "is_deleted=false order by updated_at DESC";

	static final String GET_BP_LOGS_COUNT = "Select count(*) from bp_log where patient_track_id=:patientTrackId and "
	+ "is_deleted=false";  

	/**
	 * Find Bplog by patientTracker and isDeleted and isLatest.
	 *
	 * @param patientTrackId - patient track id
	 * @param isDeleted - true or false
	 * @param isLatest - true or false
	 * @return BpLog entity
	 */
	public BpLog findBypatientTrackIdAndIsDeletedAndIsLatest(long patientTrackId, boolean isDeleted, 
		boolean isLatest);

	/**
	 * Find Bplog by patientTracker and isCreated within 24 hours.
	 *
	 * @param patientTrackId  - patient track id
	 * @param date - date
	 * @return BpLog entity
	 */
	@Query(value = GET_BP_LOG_BY_PATIENT_TRACK_ID)
	List<BpLog> findByPatientTrackIdAndIsCreatedToday(@Param("patientTrackId") long patientTrackId,
		@Param("yesterday") Date date);

	/**
	 * Get list of Bplogs by patientTracker.
	 *
	 * @param patientTrackId - patient track id
	 * @return BpLog entity
	 */

	public List<BpLog> findBypatientTrackId(long patientTrackId);

	/**
	 * Updates the BpLog latest status.
	 *
	 * @param id - bp log id
	 * @param isLatest - true or false
	 * @return int number of changed rows
	 */
	@Transactional
	@Modifying
	@Query(value = UPDATE_BP_LOG_LATEST_STATUS)
	public int updateBpLogLatestStatus(@Param("patientTrackId") long id, @Param("isLatest") boolean isLatest);

	/**
	 * Gets BpLogs based on patientTrackId.
	 *
	 * @param id       PatientTrackId
	 * @param pageable Pageable object
	 * @return Pagable BpLog entity.
	 */
	@Query(value = GET_BP_LOGS, nativeQuery = true)
	Page<BpLog> getBpLogs(@Param("patientTrackId") Long id, Pageable pageable);

	/**
	 * Gets BpLog based on id and patient track id.
	 *
	 * @param id - id
	 * @param isDeleted - true or false
	 * @param patientTrackId - patient track id
	 * @return BpLog - entity
	 */
	public BpLog findByIdAndIsDeletedAndPatientTrackId(Long id, Boolean isDeleted, Long patientTrackId);

	/**
	 * Gets BpLog based on patient track id.
	 *
	 * @param patientTrackId - patient track id
	 * @param booleanFalse - false
	 * @return BpLog - entity
	 */
	public BpLog findFirstByPatientTrackIdAndIsDeletedOrderByBpTakenOnDesc(
		long patientTrackId, Boolean booleanFalse);

	/**
	 * Gets Bplog count based on bplogId
	 *
	 * @param id       PatientTrackId
	 */
	@Query(value = GET_BP_LOGS_COUNT, nativeQuery = true)
	public Integer totalBpLogCount(@Param("patientTrackId") Long id);
}
