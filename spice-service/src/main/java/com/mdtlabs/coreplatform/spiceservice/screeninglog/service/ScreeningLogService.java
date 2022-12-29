package com.mdtlabs.coreplatform.spiceservice.screeninglog.service;

import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningResponseDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;

/**
 * <p>
 * This an interface class for user module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface ScreeningLogService {
    /**
     * This method adds a new screening log.
     *
     * @param screeningLog - entity
     * @return ScreeningLog Entity
     * @author Victor Jefferson
     */
    public ScreeningLog addScreeningLog(ScreeningLogDTO screeningLog);


    /**
     * Creates a BpLog object based on the screening log.
     *
     * @param screeningLog - entity
     * @param patientTracker - entity
     * @return BpLog entity
     */
    public BpLog createBpLog(ScreeningLogDTO screeningLog, PatientTracker patientTracker);

    /**
     * Creates a GlucoseLog object based on the screening log.
     *
     * @param screeningLog - entity
     * @param patientTracker - entity
     * @return GlucoseLog entity
     */
    public GlucoseLog createGlucoseLog(ScreeningLogDTO screeningLog, 
    	PatientTracker patientTracker);

    /**
     * This method is used to construct patient tracker.
     *
     * @param patientTracker - entity
     * @param screeningLogDto - entity
     * @return PatientTracker - entity
     */
    public PatientTracker constructPatientTracker(PatientTracker patientTracker, ScreeningLogDTO screeningLogDto);

    /**
     * Validates the ScreeningLog request data.
     *
     * @param screeningLog - entity
     */
    public void validateScreeninigLog(ScreeningLogDTO screeningLog);

    /**
     * This method is used to create patient tracker.
     *
     * @param screeningLog - entity
     * @return PatientTracker - entity
     */
    public PatientTracker createPatientTracker(ScreeningLogDTO screeningLog);

    /**
     * This method is used to get screening log by id.
     *
     * @param patientTrackId - patient track id
     * @return ScreeningLog - entity
     */
    public ScreeningLog getByIdAndIsLatest(long patientTrackId);
    
    /**
     * This method is used to get screening request details.
     *
     * @param screeningRequestDto - entity
     * @return ScreeningResponseDTO - entity
     */
    public ScreeningResponseDTO getScreeningDetails(RequestDTO screeningRequestDto);

    

}