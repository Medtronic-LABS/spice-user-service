package com.mdtlabs.coreplatform.spiceservice.patienttransfer.controller;

import java.util.Map;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.annotations.TenantValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTransferRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTransferUpdateRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTransfer;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.patienttransfer.service.PatientTransferService;

@RestController
@RequestMapping(value = "/patient-transfer")
@Validated
public class PatientTransferController {

    @Autowired
    private PatientTransferService patientTransferService;

    /**
     * <p>
     * Creates patient transfer
     * </p>
     * 
     * @param CommonRequestDTO requestDTO
     * @return Success response
     */  
    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public SuccessResponse<PatientTransfer> createPatientTransfer(
        @Valid @RequestBody PatientTransferRequestDTO patientTransferDto) {
        patientTransferService.createPatientTransfer(patientTransferDto);
        return new SuccessResponse<PatientTransfer>(SuccessCode.PATIENT_TRANSFER_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Validates patient transfer.
     * </p>
     * 
     * @param CommonRequestDTO requestDTO
     * @return Success response
     */
    @RequestMapping(value = "/validate", method = RequestMethod.POST)
    @TenantValidation
    public SuccessResponse<Map<String, String>> validatePatientTransfer(
        @RequestBody RequestDTO requestDTO) {
        return new SuccessResponse<Map<String, String>>(SuccessCode.PATIENT_TRANSFER_VALIDATE,
            patientTransferService.validatePatientTransfer(requestDTO), HttpStatus.OK);
    }

    /**
     * <p>
     * Get patient transfer list
     * </p>
     * 
     * @param RequestDTO requestDTO
     * @return patient list
     */
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    @TenantValidation
    public SuccessResponse<Map<String, Object>> getPatientTransferList(
        @RequestBody RequestDTO requestDTO) {
        return new SuccessResponse<Map<String, Object>>(SuccessCode.PATIENT_TRANSFER_LIST,
            patientTransferService.getPatientTransferList(requestDTO), HttpStatus.OK);
    }

    /**
     * <p>
     * Updates patient transfer details
     * </p>
     * 
     * @param PatientTransferUpdateRequestDTO patientTransferDto
     * @return success response
     */
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public SuccessResponse<PatientTransfer> updatePatientTransfer(
        @Valid @RequestBody PatientTransferUpdateRequestDTO patientTransferDto) {
        patientTransferService.updatePatientTransfer(patientTransferDto);
        return new SuccessResponse<>(SuccessCode.PATIENT_TRANSFER_UPDATE, HttpStatus.OK, patientTransferDto.getTransferStatus().toString().toLowerCase());
    }

    /**
     * <p>
     * Get count for notification 
     * </p>
     * 
     * @param RequestDTO requestDTO
     * @return success response
     */
    @RequestMapping(value = "/notification-count", method = RequestMethod.POST)
    @TenantValidation
    public SuccessResponse<PatientTransfer> getPatientTransferCount(
        @RequestBody RequestDTO requestDTO) {
        return new SuccessResponse<PatientTransfer>(SuccessCode.PATIENT_TRANSFER_COUNT,
            patientTransferService.getPatientTransferCount(requestDTO), HttpStatus.OK);
    }
}
