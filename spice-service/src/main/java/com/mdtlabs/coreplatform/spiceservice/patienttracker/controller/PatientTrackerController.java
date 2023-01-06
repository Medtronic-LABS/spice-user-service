package com.mdtlabs.coreplatform.spiceservice.patienttracker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.model.dto.spice.ConfirmDiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;

/**
 * This class is a controller class to perform operation on PatientTracker
 * entity.
 *
 * @author Karthick Murugesan
 */
@RestController
@RequestMapping(value = "/patient")
@Validated
public class PatientTrackerController {

    @Autowired
    PatientTrackerService patientTrackerService;

    /**
     * This method is used to add a new patient tracker.
     *
     * @param patientTracker - entity
     * @return PatientTracker Entity.
     * @author Victor Jefferson
     */
    @PostMapping()
    public SuccessResponse<PatientTracker> addPatientTracker(@RequestBody PatientTracker patientTracker) {
        patientTrackerService.addOrUpdatePatientTracker(patientTracker);
        return new SuccessResponse<PatientTracker>(SuccessCode.PATIENT_TRACKER_SAVE, HttpStatus.CREATED);
    }

    /**
     * This method is used to retrieve single patient tracker using
     * patientTrackerId.
     *
     * @param patientTrackerId - patient tracker id
     * @return PatientTracker Entity
     * @author Victor Jefferson
     */
    @GetMapping(value = "/{id}")
    public SuccessResponse<PatientTracker> getPatientTrackerById(
            @PathVariable(value = FieldConstants.ID) long patientTrackerId) {
        return new SuccessResponse<PatientTracker>(SuccessCode.GET_PATIENT_TRACKER,
                patientTrackerService.getPatientTrackerById(patientTrackerId), HttpStatus.OK);
    }

    /**
     * This method is used to Update confirm diagnosis details to the patient.
     *
     * @param confirmDiagnosis - entity
     * @return ConfirmDiagnosisDTO - entity
     * @author Karthick Murugesan
     */
    @PatchMapping(value = "/confirm-diagnosis/update")
    public SuccessResponse<ConfirmDiagnosisDTO> updateConfirmDiagnosis(
            @RequestBody ConfirmDiagnosisDTO confirmDiagnosis) {
        return new SuccessResponse<ConfirmDiagnosisDTO>(SuccessCode.CONFIRM_DIAGNOSIS_UPDATE,
                patientTrackerService.updateConfirmDiagnosis(confirmDiagnosis), HttpStatus.OK);
    }

}
