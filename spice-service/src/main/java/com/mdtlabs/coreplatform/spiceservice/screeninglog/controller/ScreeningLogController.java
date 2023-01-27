package com.mdtlabs.coreplatform.spiceservice.screeninglog.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.model.dto.spice.OldScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;
import com.mdtlabs.coreplatform.common.util.spice.ScreeningInfo;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.service.ScreeningLogService;

/**
 * This class is a controller class to perform operation on PatientVisit entity.
 *
 * @author Karthick Murugesan
 */
@RestController
@RequestMapping(value = "/screeninglog")
@Validated
public class ScreeningLogController {

    @Autowired
    private ScreeningLogService screeningLogService;

    /**
     * This method is used to add a new screening log.
     *
     * @param screeningLog - entity
     * @return ScreeningLog Entity.
     * @author Karthick Murugesan
     */
    @PostMapping()
    public SuccessResponse<ScreeningLog> addScreeningLog(
            @Validated(ScreeningInfo.class) @RequestBody ScreeningLogDTO screeningLog) {
        screeningLogService.addScreeningLog(screeningLog);
        return new SuccessResponse<ScreeningLog>(SuccessCode.SCREENING_LOG_SAVE, HttpStatus.CREATED);
    }

    /**
     * This method is used to retrieve single screening log using glucoseLogId.
     *
     * @param requestDto - request dto
     * @return ScreeningLog Entity
     * @author Victor Jefferson
     */
    @PostMapping(value = "/details")
    public SuccessResponse<ScreeningLog> getScreeningLogById(@RequestBody RequestDTO requestDto) {
        return new SuccessResponse<ScreeningLog>(SuccessCode.GET_SCREENING_LOG,
                screeningLogService.getScreeningDetails(requestDto), HttpStatus.OK);
    }

    /**
     * This method is used to add a old screening log.
     *
     * @param screeningLog - entity
     * @return ScreeningLog Entity.
     * @author Yoheshwaran
     */
    @RequestMapping(value = "/old-data", method = RequestMethod.POST)
    public SuccessResponse<ScreeningLog> addOldScreeningLog(@RequestBody OldScreeningLogDTO screeningLog) {
        screeningLogService.addOldScreeningLog(screeningLog);
        return new SuccessResponse<ScreeningLog>(SuccessCode.SCREENING_LOG_SAVE, HttpStatus.CREATED);
    }
}
