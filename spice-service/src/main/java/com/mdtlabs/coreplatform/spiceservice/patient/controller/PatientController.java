package com.mdtlabs.coreplatform.spiceservice.patient.controller;

import java.util.List;
import java.util.Objects;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.annotations.TenantValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LifestyleDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MyPatientListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientGetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTrackerDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PregnancyDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchPatientListDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientPregnancyDetails;
import com.mdtlabs.coreplatform.common.util.spice.EnrollmentInfo;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.patient.service.PatientService;

/**
 * This is the conntroller class for the patient entity. It maintains the
 * request and response for the Patient Entity.
 *
 * @author Niraimathi S created on Feb 7, 2023
 */
@RestController
@RequestMapping(value = "/patient")
public class PatientController {
    
    @Autowired
    private PatientService patientService;

    private ModelMapper mapper = new ModelMapper();

    /**
     * This method is used to add a patient.
     *
     * @param patient - entity
     * @return Patient Entity
     * @throws InterruptedException - exception
     */
    @PostMapping("/enrollment")
    @TenantValidation
    public SuccessResponse<EnrollmentResponseDTO> createPatient(
        @Validated(EnrollmentInfo.class) @RequestBody EnrollmentRequestDTO patient) {
        Logger.logInfo("In Patient controller, creating a new patient");
        return new SuccessResponse<>(SuccessCode.PATIENT_SAVE, patientService.createPatient(patient),
            HttpStatus.CREATED);
    }

    /**
     * Gets Patient details.
     *
     * @param requestData Request data containing fields like patientTrackId,
     *                    tenantId to get patient details.
     * @return Patient Entity
     */
    @PostMapping("/details")
    public SuccessResponse<PatientTrackerDTO> getPatientDetails(@RequestBody PatientGetRequestDTO requestData) {
        Logger.logInfo("In Patient controller, getting a patient details");
        return new SuccessResponse<>(SuccessCode.GET_PATIENT, patientService.getPatientDetails(requestData),
            HttpStatus.OK);
    }

    /**
     * Create pregnancy details to the patient.
     *
     * @param requestData Request data containing pregnancy details
     * @return PatientPregnancyDetails Entity.
     */
    @PostMapping("/pregnancy-details/create")
    @TenantValidation
    public SuccessResponse<PregnancyDetailsDTO> createPregnancyDetails(@RequestBody PregnancyDetailsDTO requestData) {
        Logger.logInfo("In Patient controller, creating a patient's pregnancy details");
        return new SuccessResponse<>(SuccessCode.PATIENT_PREGNANCY_SAVE,
            patientService.createPregnancyDetails(requestData), HttpStatus.CREATED);
    }

    /**
     * Gets Pregnancy details of a patient.
     *
     * @param requestData Request data with patientTrackId and PatientPregnancy Id
     * @return PatientPregnancyDetails entity.
     */
    @PostMapping("/pregnancy-details/info")
    @TenantValidation
    public SuccessResponse<PregnancyDetailsDTO> getPregnancyDetails(@RequestBody GetRequestDTO requestData) {
        Logger.logInfo("In Patient controller, getting a patient's pregnancy details");
        return new SuccessResponse<>(SuccessCode.GET_PATIENT_PREGNANCY, patientService.getPregnancyDetails(requestData),
            HttpStatus.OK);
    }

    /**
     * Updates a patient's pregnancy details.
     *
     * @param requestData Request data containing updated pregnancy details.
     * @return Updated PatientPregnancyDetails Entity.
     */
    @PostMapping("/pregnancy-details/update")
    @TenantValidation
    public SuccessResponse<PatientPregnancyDetails> updatePregnancyDetails(
        @RequestBody PregnancyDetailsDTO requestData) {
        Logger.logInfo("In Patient controller, updating a patient's pregnancy details");
        return new SuccessResponse<>(SuccessCode.UPDATE_PATIENT_PREGNANCY,
            patientService.updatePregnancyDetails(requestData), HttpStatus.OK);
    }

    /**
     * This method is used to retrieve patient details with filters like firstname,
     * lastname, medical review date etc.,
     *
     * @param patientRequestDto - entity
     * @return List of patient tracker entity
     */
    @PostMapping("/list")
    @TenantValidation
    public SuccessResponse<List<MyPatientListDTO>> getMyPatientsList(@RequestBody PatientRequestDTO patientRequestDto) {
        Logger.logInfo("In Patient controller, getting patient list");
        ResponseListDTO response = patientService.listMyPatients(patientRequestDto);
        return !Objects.isNull(response.getTotalCount()) 
            ? new SuccessResponse(SuccessCode.SEARCH_PATIENTS, response.getData(), response.getTotalCount(), HttpStatus.OK)
            : new SuccessResponse(SuccessCode.SEARCH_PATIENTS, response.getData(), HttpStatus.OK);
    }

    /**
     * This method is used to retrieve patient details with filters like firstname,
     * lastname, medical review date etc.,
     *
     * @param patientRequestDto - entity
     * @return List of patient tracker entity
     */
    @PostMapping("/search")
    @TenantValidation
    public SuccessResponse<List<SearchPatientListDTO>> searchPatients(
        @RequestBody PatientRequestDTO patientRequestDto) {
        Logger.logInfo("In Patient controller, searching a patient");
        ResponseListDTO response = patientService.searchPatients(patientRequestDto);
        return !Objects.isNull(response.getTotalCount()) 
            ? new SuccessResponse(SuccessCode.SEARCH_PATIENTS, response.getData(), response.getTotalCount(), HttpStatus.OK)
            : new SuccessResponse(SuccessCode.SEARCH_PATIENTS, response.getData(), HttpStatus.OK);
    }

    /**
     * This method is used to get list of patients in country wise.
     *
     * @param patientRequestDto - entity
     * @return List - list of patient request dto
     */
    @PostMapping("/advance-search/country")
    @TenantValidation
    public SuccessResponse<List<SearchPatientListDTO>> getCountryWisePatientsWithAdvanceSearch(
        @RequestBody PatientRequestDTO patientRequestDto) {
        Logger.logInfo("In Patient controller, searching patients globally");
        if (Objects.isNull(patientRequestDto.getOperatingUnitId())) {
            patientRequestDto.setGlobally(Constants.BOOLEAN_TRUE);
        }
        ResponseListDTO response = patientService.patientAdvanceSearch(patientRequestDto);
        return !Objects.isNull(response.getTotalCount()) 
            ? new SuccessResponse(SuccessCode.SEARCH_PATIENTS, response.getData(), response.getTotalCount(), HttpStatus.OK)
            : new SuccessResponse(SuccessCode.SEARCH_PATIENTS, response.getData(), HttpStatus.OK);    }

    /**
     * This method is used to get list of patient list.
     *
     * @param patientRequestDto - patient request dto
     * @return List - list of patients list dto
     */
    @PostMapping("/advance-search/site")
    @TenantValidation
    public SuccessResponse<List<SearchPatientListDTO>> getPatientsWithAdvanceSearch(
        @RequestBody PatientRequestDTO patientRequestDto) {
        Logger.logInfo("In Patient controller, searching patient site wise");
        ResponseListDTO response = patientService.patientAdvanceSearch(patientRequestDto);
        return !Objects.isNull(response.getTotalCount()) 
            ? new SuccessResponse(SuccessCode.SEARCH_PATIENTS, response.getData(), response.getTotalCount(), HttpStatus.OK)
            : new SuccessResponse(SuccessCode.SEARCH_PATIENTS, response.getData(), HttpStatus.OK);    
    }

    /**
     * This method is used to get Patient Basic information.
     *
     * @param request -Dto
     * @return PatientDetailsDto
     */
    @PostMapping("/basic-details")
    @TenantValidation
    public SuccessResponse<PatientDetailDTO> getPatientBasicDetails(@RequestBody CommonRequestDTO request) {
        Logger.logInfo("In Patient controller, getting a patient's basic details");
        return new SuccessResponse<>(SuccessCode.PATIENT_BASIC_DETAILS, patientService.getPatientBasicDetails(request),
            HttpStatus.OK);
    }

    /**
     * This method is used to update the patient details.
     *
     * @param request - request data
     * @return PatientDetailsDto
     */
    @PutMapping("/update")
    public SuccessResponse<PatientDetailDTO> updatePatient(@RequestBody PatientDetailDTO request) {
        Logger.logInfo("In Patient controller, updating a patient details");
        return new SuccessResponse<>(SuccessCode.PATIENT_UPDATE, patientService.updatePatientDetails(request),
            HttpStatus.OK);
    }

    /**
     * This method is used to get patient lifeStyle details.
     *
     * @param request - Dto
     * @return List - list of lifeStyleDto
     */
    @PostMapping("/lifestyle/details")
    @TenantValidation
    public SuccessResponse<List<LifestyleDTO>> getPatientLifeStyleDetails(@RequestBody CommonRequestDTO request) {
        Logger.logInfo("In Patient controller, getting patient lifestyle details");
        return new SuccessResponse(SuccessCode.PATIENT_LIFESTYLE_DETAILS,
            patientService.getPatientLifeStyleDetails(request), HttpStatus.OK);
    }
       
    /**
     * <p>
     * This method is used to remove patient.
     * </p>
     *
     * @param request - Dto
     * @return PatientDetailsDto
     */
    @PostMapping("/remove")
    @TenantValidation
    public SuccessResponse<PatientDetailDTO> removePatient(@RequestBody PatientRequestDTO request) {
        Patient patient = patientService.removePatientDetails(request);
        PatientDetailDTO removedPatient = mapper.map(patient, PatientDetailDTO.class);
        return new SuccessResponse<PatientDetailDTO>(SuccessCode.PATIENT_REMOVE, removedPatient, HttpStatus.OK);
    }

}
