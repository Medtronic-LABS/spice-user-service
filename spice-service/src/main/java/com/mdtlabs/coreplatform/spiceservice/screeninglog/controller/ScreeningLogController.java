package com.mdtlabs.coreplatform.spiceservice.screeninglog.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.annotations.TenantValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.OldScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningResponseDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;
import com.mdtlabs.coreplatform.common.util.spice.ScreeningInfo;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.service.ScreeningLogService;

/**
 * <p>
 * Screening log Controller used to perform the screening log information like
 * read and write.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 20, 2022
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
     */
    @PostMapping("/create")
    public SuccessResponse<ScreeningLog> addScreeningLog(
        @Validated(ScreeningInfo.class) @RequestBody ScreeningLogDTO screeningLog) {
        Logger.logInfo("In ScreeningLogController, adding screening information");
        screeningLogService.addScreeningLog(screeningLog);
        return new SuccessResponse<>(SuccessCode.SCREENING_LOG_SAVE, HttpStatus.CREATED);
    }

    /**
     * This method is used to retrieve single screening log using screeingId and
     * patientTrackId.
     *
     * @param requestDto - request dto
     * @return ScreeningLog Entity
     */
    @PostMapping("/details")
    @TenantValidation
    public SuccessResponse<ScreeningResponseDTO> getScreeningLogById(@RequestBody RequestDTO requestDto) {
        Logger.logInfo("In ScreeningLogController, fetching screening information");
        return new SuccessResponse<>(SuccessCode.GET_SCREENING_LOG,
                screeningLogService.getScreeningDetails(requestDto), HttpStatus.OK);
    }

    /**
     * This method is used to add a old screening log information.
     *
     * @param OldScreeningLog - entity
     * @return ScreeningLog Entity.
     */
    @PostMapping("/old-data")
    public SuccessResponse<ScreeningLog> addOldScreeningLog(@RequestBody OldScreeningLogDTO screeningLog) {
        Logger.logInfo("In ScreeningLogController, adding old screening information");
        screeningLogService.addOldScreeningLog(screeningLog);
        return new SuccessResponse<>(SuccessCode.SCREENING_LOG_SAVE, HttpStatus.CREATED);
    }
}
