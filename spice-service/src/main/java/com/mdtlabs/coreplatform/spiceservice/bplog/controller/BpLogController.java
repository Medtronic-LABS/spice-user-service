package com.mdtlabs.coreplatform.spiceservice.bplog.controller;

import javax.validation.Valid;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.BpLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientBpLogsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;

/**
 * <p>
 * This class is a controller class to perform operation on BpLog entity.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 * 
 */
@RestController
@RequestMapping(value = "/bplog")
@Validated
public class BpLogController {

    @Autowired
    private BpLogService bpLogService;

    private Logger logger = LogManager.getLogger(BpLogController.class);

    /**
     * Creates new Bp log information
     *
     * @param bpLog - entity
     * @return BpLog Entity
     */
	@PostMapping("/create")
    public SuccessResponse<BpLogDTO> addBpLog(@Valid @RequestBody BpLog bpLog) {
        logger.debug("In BpLogController, creating bp log information");
        bpLog.setLatest(Constants.BOOLEAN_TRUE);
        bpLog.setType(Constants.MEDICAL_REVIEW);
        BpLog bpLogResponse = bpLogService.addBpLog(bpLog, Constants.BOOLEAN_TRUE);
        return new SuccessResponse<BpLogDTO>(SuccessCode.BP_LOG_SAVE,
                new BpLogDTO(bpLogResponse.getAvgSystolic(), bpLogResponse.getAvgDiastolic(), bpLogResponse.getBmi()),
                HttpStatus.CREATED);
    }

    /**
     * Gets bp log information by patient track id
     *
     * @param patientBpLogsRequestDto - request dto
     * @return PatientBpLogsDto - entity
     */
    @PostMapping("/list")
    public SuccessResponse<PatientBpLogsDTO> getBpLogsByPatientTrackId(
            @RequestBody RequestDTO patientBpLogsRequestDto) {
        logger.debug("In BpLogController, fetching bp logs by patient track id information");
        return new SuccessResponse<PatientBpLogsDTO>(SuccessCode.GET_BP_LOG_LIST,
                bpLogService.getPatientBpLogsWithSymptoms(patientBpLogsRequestDto), HttpStatus.OK);
    }
}
