package com.mdtlabs.coreplatform.spiceservice.glucoselog.service;

import com.mdtlabs.coreplatform.common.model.dto.spice.PatientGlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;

/**
 * This is an interface to perform any actions in glucose log related entities.
 *
 * @since Jun 30, 2022
 * @author Karthick Murugesan
 */
public interface GlucoseLogService {

	/**
	 * This method adds a new Glucose log.
	 *
	 * @param glucoseLog             - entity
	 * @param isPatientTrackerUpdate - true or false
	 * @return GlucoseLog            - entity
	 */
	public GlucoseLog addGlucoseLog(GlucoseLog glucoseLog, boolean isPatientTrackerUpdate);

	/**
	 * This method fetches a single glucose log.
	 *
	 * @param glucoseLogId - glucose log id
	 * @return GlucoseLog  - entity
	 */
	public GlucoseLog getGlucoseLogById(long glucoseLogId);

	/**
	 * This method fetches a single glucose log by patient track id.
	 *
	 * @param patientTrackId - patient track id
	 * @return GlucoseLog    - entity
	 */
	public GlucoseLog getGlucoseLogByPatientTrackId(long patientTrackId);

	/**
	 * Gets glucose log by patient track id.
	 *
	 * @param patientTrackId - patient track id
	 * @param isLatest - true or false
	 * @return GlucoseLog entity
	 */
	public GlucoseLog getGlucoseLogByPatientTrackIdAndIsLatest(long patientTrackId, boolean isLatest);

	/**
	 * Gets patient glucose log dto with symptoms.
	 *
	 * @param requestData - request dto
	 * @return PatientGlucoseLogDto - patient glucose log dto
	 */
	public PatientGlucoseLogDTO getPatientGlucoseLogsWithSymptoms(RequestDTO requestData);

    /**
     * Gets the glucose log with patient track id and is deleted.
     *
     * @param patientTrackId - patient track id
     * @param booleanFalse - is deleted
     * @return GlucoseLog - entity
     */
    public GlucoseLog findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(Long patientTrackId,
            Boolean booleanFalse);

}
