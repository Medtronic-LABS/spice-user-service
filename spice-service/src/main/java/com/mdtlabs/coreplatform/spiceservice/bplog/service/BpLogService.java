package com.mdtlabs.coreplatform.spiceservice.bplog.service;

import com.mdtlabs.coreplatform.common.model.dto.spice.PatientBpLogsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;

/**
 * <p>
 * This is an interface to perform any actions in bplog related entities.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 *
 */
public interface BpLogService {

    /**
     * Creates new bp log information.
     *
     * @param bpLog                  - entity
     * @param isPatientTrackerUpdate - true or false
     * @return BpLog - entity
     */
    public BpLog addBpLog(BpLog bpLog, boolean isPatientTrackerUpdate);

    /**
     * Fetches the bp log value by patient track id.
     *
     * @param patientTrackId - patient track id
     * @return BpLog - entity
     */
    public BpLog getPatientTodayBpLog(long patientTrackId);

    /**
     * Gets bplog value based on patientTrackId and isLatest fields.
     *
     * @param patientTrackId - patient track id
     * @param isLatest       - true or false
     * @return BPLog - entity
     */
    public BpLog getBpLogByPatientTrackIdAndIsLatest(long patientTrackId, boolean isLatest);

    /**
     * Gets BPLog entity with symptoms.
     *
     * @param requestData - Request data
     * @return PatientBpLogsDTO - entity
     */
    public PatientBpLogsDTO getPatientBpLogsWithSymptoms(RequestDTO requestData);

    /**
     * Gets BpLog with patient track id and is deleted.
     *
     * @param patientTrackId - patient track id
     * @param booleanFalse   - is deleted boolean
     * @return BpLog - entity
     */
    public BpLog findFirstByPatientTrackIdAndIsDeletedOrderByBpTakenOnDesc(Long patientTrackId, Boolean booleanFalse);

}
