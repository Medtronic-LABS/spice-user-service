package com.mdtlabs.coreplatform.spiceservice.glucoselog.controller;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.annotations.TenantValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.GlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientGlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;

/**
 * This class is a controller class to perform operation on GlucoseLog entity.
 *
 * @since Jun 30, 2022
 * @author Karthick Murugesan 
 */
@RestController
@RequestMapping(value = "/glucoselog")
@Validated
public class GlucoseLogController {

    @Autowired
    private GlucoseLogService glucoseLogService;
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * This method is used to add a new Glucose log.
     *
     * @param glucoseLog  - entity
     * @return GlucoseLog - entity.
     */
    @PostMapping("/create")
    @TenantValidation
    public SuccessResponse<GlucoseLog> addGlucoseLog(@RequestBody GlucoseLogDTO glucoseLogDto) {
        GlucoseLog glucoseLog = modelMapper.map(glucoseLogDto, GlucoseLog.class);
    	glucoseLog.setLatest(Constants.BOOLEAN_TRUE);
    	glucoseLog.setType(Constants.MEDICAL_REVIEW);
        glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_TRUE);
        return new SuccessResponse<>(SuccessCode.GLUCOSE_LOG_SAVE, HttpStatus.CREATED);
    }

    /**
     * This method is used to retrieve single Glucose log using
     * glucoseLogId.
     *
     * @param glucoseLogId - glucose log id
     * @return GlucoseLog  - entity
     */
    @GetMapping("/{id}")
    public SuccessResponse<GlucoseLog> getGlucoseLogById(@PathVariable(value = FieldConstants.ID) long glucoseLogId) {
        return new SuccessResponse<>(
                SuccessCode.GET_GLUCOSE_LOG_LIST,
                glucoseLogService.getGlucoseLogById(glucoseLogId),
                HttpStatus.OK
        );
    }

    /**
     * This method is used to fetch bp logs using patient tracker id.
     *
     * @param patientBpLogsRequestDto - entity
     * @return PatientBpLogsDto       - entity
     */
    @PostMapping("/list")
    @TenantValidation
    public SuccessResponse<PatientGlucoseLogDTO> getBpLogsByPatientTrackId(@RequestBody RequestDTO 
    	patientBpLogsRequestDto) {
        return new SuccessResponse<>(
                SuccessCode.GET_GLUCOSE_LOG_LIST,
                glucoseLogService.getPatientGlucoseLogsWithSymptoms(patientBpLogsRequestDto),
                HttpStatus.OK
        );
    }
}
