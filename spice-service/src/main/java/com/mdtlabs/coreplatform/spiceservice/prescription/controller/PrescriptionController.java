package com.mdtlabs.coreplatform.spiceservice.prescription.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.annotations.TenantValidation;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.FillPrescriptionRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.FillPrescriptionResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionHistoryResponse;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.prescription.service.PrescriptionService;

/**
 * <p>
 * This class is a controller class to perform operation on prescription
 * entities.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 10, 2023
 */
@RestController
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    /**
     * <p>
     * To create or update the prescription details.
     * </p>
     *
     * @param prescriptionRequest - prescription request
     * @param signatureFile       - signature file
     * @return Success Message
     */
    @PostMapping("/prescription/update")
    public SuccessResponse<String> addPrescription(
            @RequestParam(Constants.PRESCRIPTION_REQUEST) String prescriptionRequest,
            @RequestParam(Constants.SIGNATURE_FILE) MultipartFile signatureFile) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            PrescriptionRequestDTO prescriptionRequestDto = mapper.readValue(prescriptionRequest,
                    PrescriptionRequestDTO.class);
            prescriptionRequestDto.setSignatureFile(signatureFile);
            try {
                prescriptionService.createOrUpdatePrescription(prescriptionRequestDto);
            } catch (IOException iOException) {
                Logger.logError(iOException);
                throw new SpiceValidation(1513, iOException.getMessage());
            }
        } catch (JsonMappingException mappingException) {
            Logger.logError(mappingException);
            throw new SpiceValidation(1513, mappingException.getMessage());
        } catch (JsonProcessingException processingException) {
            throw new SpiceValidation(1513, processingException.getMessage());
        }
        return new SuccessResponse<>(SuccessCode.PRESCRIPTION_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * To list the prescriptions based on the conditions like prescription id,
     * patient visit id and patient track id etc.,
     * </p>
     *
     * @param prescriptionListRequestDto - entity
     * @return list of prescriptions - list of prescription dto
     */
    @PostMapping("/prescription/list")
    @TenantValidation
    public SuccessResponse<List<PrescriptionDTO>> listPrescription(@RequestBody RequestDTO prescriptionListRequestDto) {
        List<PrescriptionDTO> prescriptionList = prescriptionService.getPrescriptions(prescriptionListRequestDto);
        return new SuccessResponse(SuccessCode.PRESCRIPTION_GET, prescriptionList, prescriptionList.size(),
                HttpStatus.OK);
    }

    /**
     * <p>
     * To list the prescription history details.
     * </p>
     *
     * @param prescriptionListRequestDto - request dto
     * @return list of prescription history
     */
    @PostMapping("/prescription-history/list")
    @TenantValidation
    public SuccessResponse<PrescriptionHistoryResponse> listPrescriptionHistoryData(
            @RequestBody RequestDTO prescriptionListRequestDto) {
        PrescriptionHistoryResponse prescriptionList = prescriptionService
                .listPrescriptionHistoryData(prescriptionListRequestDto);
        return new SuccessResponse<>(SuccessCode.PRESCRIPTION_HISTORY_GET,
                prescriptionList, HttpStatus.OK);
    }

    /**
     * <p>
     * To remove the prescription by updating its is_deleted field.
     * </p>
     *
     * @param prescriptionListRequestDto - request dto
     * @return String - success response
     */
    @PutMapping("/prescription/remove")
    @TenantValidation
    public SuccessResponse<String> removePrescription(@RequestBody RequestDTO prescriptionListRequestDto) {
        prescriptionService.removePrescription(prescriptionListRequestDto);
        return new SuccessResponse<>(SuccessCode.PRESCRIPTION_DELETE, HttpStatus.OK);
    }

    /**
     * <p>
     * To list the fill-prescription details.
     * </p>
     *
     * @param searchRequestDto - search request dto
     * @return List of fill-prescription data's
     */
    @PostMapping("/fill-prescription/list")
    @TenantValidation
    public SuccessResponse<List<FillPrescriptionResponseDTO>> listFillPrescription(
            @RequestBody SearchRequestDTO searchRequestDto) {
        List<FillPrescriptionResponseDTO> prescriptionList = prescriptionService.getFillPrescriptions(searchRequestDto);
        if (!prescriptionList.isEmpty()) {
            return new SuccessResponse(SuccessCode.FILL_PRESCRIPTION_GET, prescriptionList, prescriptionList.size(),
                    HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.FILL_PRESCRIPTION_GET, Constants.NO_DATA_LIST, Constants.ZERO, HttpStatus.OK);
    }

    /**
     * <p>
     * To update the fill-prescription data along with its associated tables like
     * fill-prescription history, prescription and prescription history.
     * </p>
     *
     * @param fillPrescriptionRequestDto
     * @return Success Message
     */
    @PostMapping("/fill-prescription/update")
    @TenantValidation
    public SuccessResponse<String> updateFillPrescription(
            @RequestBody FillPrescriptionRequestDTO fillPrescriptionRequestDto) {
        prescriptionService.updateFillPrescription(fillPrescriptionRequestDto);
        return new SuccessResponse<>(SuccessCode.FILL_PRESCRIPTION_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * To list the last filled prescription history for the patient.
     * </p>
     *
     * @param searchRequestDto - search request dto
     * @return List of latest fill prescription history
     */
    @PostMapping(path = "/prescription/refill-history")
    @TenantValidation
    public SuccessResponse<List<PrescriptionHistory>> getReFillPrescriptionHistory(
            @RequestBody SearchRequestDTO searchRequestDto) {
        List<PrescriptionHistory> prescriptionList = prescriptionService.getRefillPrescriptionHistory(searchRequestDto);
        if (!prescriptionList.isEmpty()) {
            return new SuccessResponse(SuccessCode.REFILL_PRESCRIPTION_GET, prescriptionList, prescriptionList.size(),
                    HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.REFILL_PRESCRIPTION_GET, Constants.NO_DATA_LIST, Constants.ZERO, HttpStatus.OK);
    }

}
