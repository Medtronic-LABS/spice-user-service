package com.mdtlabs.coreplatform.spiceservice.patientlabtest.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.annotations.TenantValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTestResult;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.service.PatientLabTestService;

/**
 * <p>
 * This class is the controller for the Patient Lab Test Entity. This class is responsible for receiving the api request
 * and for sending the request to the corresponding methods.
 * </p>
 *
 * @author Niraimathi S created on Feb 7, 2023
 */
@Validated
@RequestMapping(value = "/patient-labtest")
@RestController
public class PatientLabTestController {
    
    @Autowired
    private PatientLabTestService patientLabTestService;

    /**
     * <p>
     * This method creates new patient lab test information.
     * </p>
     *
     * @param requestData - patient lab test request dto
     * @return PatientLabTest - entity
     */
    @PostMapping("/create")
    @TenantValidation
    public SuccessResponse<PatientLabTest> createPatientLabTest(@Valid 
    	@RequestBody PatientLabTestRequestDTO requestData) {
        Logger.logDebug("In PatientLabTestController, create patient lab test");
        patientLabTestService.createPatientLabTest(requestData);
        return new SuccessResponse<>(SuccessCode.PATIENT_LABTEST_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * This method gets the list of patient lab test values.
     * </p>
     *
     * @param requestData - get request dto
     * @return PatientLabTestResponseDTO - patient lab test response dto
     */
    @PostMapping(value = "/list")
    @TenantValidation
    public SuccessResponse<PatientLabTestResponseDTO> getPatientLabTestList(@RequestBody GetRequestDTO requestData) {
        Logger.logDebug("In PatientLabTestController, get patient lab test");
        return new SuccessResponse<>(SuccessCode.GET_PATIENT_LABTEST_LIST,
            patientLabTestService.getPatientLabTestList(requestData), HttpStatus.OK);
    }

    /**
     * <p>
     * Removes the patient lab test based on id.
     * </p>
     *
     * @param requestData - get request dto
     * @return String - success response
     */
    @PostMapping(value = "/remove")
    @TenantValidation
    public SuccessResponse<String> removePatientLabTest(@RequestBody GetRequestDTO requestData) {
        Logger.logDebug("In PatientLabTestController, remove patient lab test");
        patientLabTestService.removePatientLabTest(requestData);
        return new SuccessResponse<>(SuccessCode.PATIENT_LABTEST_DELETE, HttpStatus.OK);
    }

    /**
     * <p>
     * Review patient lab test details.
     * </p>
     *
     * @param requestData - get request dto
     * @return String - success response
     */
    @PostMapping("/review")
    @TenantValidation
    public SuccessResponse<String> reviewPatientLabTest(@RequestBody GetRequestDTO requestData) {
        Logger.logDebug("In PatientLabTestController, review patient lab test");
        patientLabTestService.reviewPatientLabTest(requestData);
        return new SuccessResponse<>(SuccessCode.REVIEW_PATIENT_LABTEST, HttpStatus.OK);
    }

    /**
     * <p>
     * Create a new patient lab test result.
     * </p>
     *
     * @param requestData - patient lab test result request dto
     * @return SuccessResponse - containing success message
     */
    @PostMapping("/result/create")
    @TenantValidation
    public SuccessResponse<List<PatientLabTestResult>> createPatientLabTestResult(
        @Valid @RequestBody PatientLabTestResultRequestDTO requestData) {
        Logger.logDebug("In PatientLabTestController, create patient lab test result");
        patientLabTestService.createPatientLabTestResult(requestData);
        return new SuccessResponse<>(SuccessCode.PATIENT_LABTEST_RESULT_SAVE,
        	HttpStatus.CREATED);
    }

    /**
     * <p>
     * Gets patient lab test result.
     * </p>
     *
     * @param requestData - Request data
     * @return SuccessResponse containing success message
     */
    @PostMapping("/result/details")
    @TenantValidation
    public SuccessResponse<String> getPatientLabTestResults(@RequestBody PatientLabTestResultRequestDTO requestData) {
        Logger.logDebug("In PatientLabTestController, get patient lab test results");
        return new SuccessResponse<>(SuccessCode.GOT_PATIENT_LABTEST_RESULTS,
        	patientLabTestService.getPatientLabTestResults(requestData), HttpStatus.OK);
    }

    /**
     * <p>
     * Gets patient lab test result List.
     * </p>
     *
     * @param requestData - Request data
     * @return SuccessResponse - containing success message
     */
    @PostMapping("/search")
    @TenantValidation
    public SuccessResponse<List<Map>> getPatientLabTest(@RequestBody RequestDTO requestData) {
        Logger.logDebug("In PatientLabTestController, search patient lab test");
        return new SuccessResponse(SuccessCode.GOT_PATIENT_LABTEST_RESULTS,
                patientLabTestService.getLabTest(requestData), HttpStatus.OK);
    }

    /**
     * <p>
     * Gets patient lab test result List.
     * </p>
     *
     * @param labTestId - lab test id
     * @return SuccessResponse - containing success message
     */
    @GetMapping("/result/list/{id}")
    public SuccessResponse<List<LabTestResultDTO>> getPatientLabTestResults(@PathVariable("id") Long labTestId) {
        Logger.logDebug("In PatientLabTestController, get patient lab test by id");
        return new SuccessResponse(SuccessCode.GOT_PATIENT_LABTEST_RESULTS,
                patientLabTestService.getLabtestResults(labTestId), HttpStatus.OK);
    }
}