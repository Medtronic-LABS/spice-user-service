package com.mdtlabs.coreplatform.spiceservice.glucoselog.repository;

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

import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the GlucoseLog module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author Karthick Murugesan
 */
@Repository
public interface GlucoseLogRepository extends JpaRepository<GlucoseLog, Long> {
    public static final String GET_GLUCOSE_LOG_BY_PATIENT_TRACK_ID =
        "select glucoselog from GlucoseLog as glucoselog where " 
        + "glucoselog.patientTrackId = :patientTrackId and isLatest=true and " 
        + "glucoselog.createdAt > :yesterday order by glucoselog.updatedAt desc";

    public static final String GET_GLUCOSE_LOG_BY_PATIENT_TRACK_ID_AND_ISLATEST =
        "select glucoselog from GlucoseLog as glucoselog where " 
        + "glucoselog.patientTrackId = :patientTrackId and isLatest=true";

    public static final String GET_GLUCOSE_LOGS = 
    	"Select glucoselog from GlucoseLog as glucoselog where glucoselog.patientTrackId = :patientTrackId and "
    	+ "isDeleted = false order by updated_at DESC";
    public static final String GET_GLUCOSE_LOG_COUNT = "Select count(*) from glucose_log where patient_track_id=:patientTrackId and " +
    		"is_deleted=false";

    /**
     * <p>
     * This method fetches a single Glucose log by patient track id.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return GlucoseLog Entity
     * @author Victor Jefferson
     */
    @Query(value = GET_GLUCOSE_LOG_BY_PATIENT_TRACK_ID)
    public List<GlucoseLog> findByPatientTrackIdAndIsCreatedToday(@Param("patientTrackId") long patientTrackId,
    	@Param("yesterday") Date date);

    /**
     * <p>
     * Finds the patient tracker by id.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @param isDeleted - true or false
     * @param isLatest - true or false
     * @return GlucoseLog entity
     */
    public GlucoseLog findByPatientTrackIdAndIsDeletedAndIsLatest(Long patientTrackId,
        boolean isDeleted, boolean isLatest);


    /**
     * <p>
     * Updates the GlucoseLog latest status.
     * </p>
     *
     * @param id - glucose log id
     * @return List - GlucoseLog lists
     */
    @Query(value = GET_GLUCOSE_LOG_BY_PATIENT_TRACK_ID_AND_ISLATEST)
    public List<GlucoseLog> getGlucoseLogLatestStatus(@Param("patientTrackId") long patientTrackId);

    /**
     * <p>
     * Gets glucose logs by id.
     * </p>
     *
     * @param id - glucose log id
     * @param pageable - object
     * @return Page(GlucoseLog) - page of entity
     */
    @Query(value = GET_GLUCOSE_LOGS)
    public Page<GlucoseLog> getGlucoseLogs(@Param("patientTrackId") Long patientTrackId, Pageable pageable);

	/**	
     * <p>
	 * Gets glucose log by patient track id.
     * </p>
	 *
	 * @param patientTrackId - patient track id
	 * @param booleanFalse - false
	 * @return GlucoseLog - entity
	 */
	public GlucoseLog findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(Long patientTrackId,
		Boolean booleanFalse);
	
	/**
     * <p>
	 * Gets glucoselog count based on glucoselogId
     * </p>
	 *
     * @param id PatientTrackId
	 */
	@Query(value = GET_GLUCOSE_LOG_COUNT, nativeQuery = true)
	public Integer totalGlucoseLogCount(@Param("patientTrackId") Long id);
		

  	/**
     * <p>
	 * Get list of GlucoseLog by patientTracker.
     * </p>
	 *
	 * @param patientTrackId - patient track id
	 * @return GlucoseLog entity
	 */
	public List<GlucoseLog> findBypatientTrackId(long patientTrackId);
}
