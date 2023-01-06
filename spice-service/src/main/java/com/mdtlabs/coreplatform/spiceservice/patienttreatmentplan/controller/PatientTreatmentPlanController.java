package com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.controller;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;

/**
 * <p>
 * Patient Treatment plan Controller used to perform any action in the patient treatment plan module like read and
 * write.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@RestController
@RequestMapping(value = "/patient-treatment-plan")
public class PatientTreatmentPlanController {

    @Autowired
    PatientTreatmentPlanService treatmentPlanService;

    /**
     * This method is used to add a new treatment plan for the patient.
     *
     * @param treatmentPlan - entity
     * @return PatientTreatmentPlan Entity.
     */
	@PostMapping()
    public SuccessResponse<PatientTreatmentPlan> addPatientTreatmentPlan(
        @RequestBody PatientTreatmentPlan treatmentPlan) {
        treatmentPlanService.addPatientTreatmentPlan(treatmentPlan);
        return new SuccessResponse<PatientTreatmentPlan>(SuccessCode.TREATMENTPLAN_SAVE, HttpStatus.CREATED);
    }

    /**
     * This method retrieves a patient treatment plan.
     *
     * @param request - request dto
     * @return PatientTreatmentPlan Entity
     */
	@PostMapping(value = "/details")
	public SuccessResponse<PatientTreatmentPlan> getPatientTreatmentPlan(@RequestBody RequestDTO request) {
		return new SuccessResponse<PatientTreatmentPlan>(SuccessCode.GET_TREATMENTPLAN,
				treatmentPlanService.getPatientTreatmentPlanDetails(request.getPatientTrackId()), HttpStatus.OK);
	}

    /**
	* Used to soft delete a labtest.
	*
	* @param patientTreatmentPlan - entity
	* @return Boolean - true or false
	* @author Karthick M
	*/
	@PutMapping(value = "/update")
	public SuccessResponse<Boolean> updateTreatmentPlanData(@Valid @RequestBody
		PatientTreatmentPlan patientTreatmentPlan) {
        treatmentPlanService.updateTreatmentPlanData(patientTreatmentPlan);
        return new SuccessResponse<Boolean>(SuccessCode.TREATMENTPLAN_UPDATE, HttpStatus.OK);
	}
}
