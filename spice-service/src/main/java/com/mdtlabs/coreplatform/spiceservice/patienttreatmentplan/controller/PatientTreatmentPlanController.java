package com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.controller;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.annotations.TenantValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTreatmentPlanDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;

/**
 * <p>
 * Patient treatment plan controller used to perform any action in the patient
 * treatment plan module like read and write.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@RestController
@RequestMapping("/patient-treatment-plan")
public class PatientTreatmentPlanController {
    
    @Autowired
    private PatientTreatmentPlanService treatmentPlanService;
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     * This method retrieves a patient treatment plan.
     * </p>
     *
     * @param request - request dto
     * @return PatientTreatmentPlan Entity
     */
	@PostMapping("/details")
	@TenantValidation
	public SuccessResponse<PatientTreatmentPlan> getPatientTreatmentPlan(@RequestBody RequestDTO request) {
	    Logger.logDebug("In PatientTreatmentPlanController, get patient treatment plan");
		return new SuccessResponse<>(SuccessCode.GET_TREATMENTPLAN,
				treatmentPlanService.getPatientTreatmentPlanDetails(request.getPatientTrackId()), HttpStatus.OK);
	}

    /**
    * <p>
    * Updates patient treatment plan data information.
	* </p>
	*
	* @param patientTreatmentPlan - entity
	* @return Boolean - true or false
	*/
	@PutMapping("/update")
	@TenantValidation
	public SuccessResponse<Boolean> updateTreatmentPlanData(@Valid @RequestBody
    PatientTreatmentPlanDTO patientTreatmentPlanDto) {
        Logger.logDebug("In PatientTreatmentPlanController, update patient treatment plan");
        treatmentPlanService
                .updateTreatmentPlanData(modelMapper.map(patientTreatmentPlanDto, PatientTreatmentPlan.class));
        return new SuccessResponse<>(SuccessCode.TREATMENTPLAN_UPDATE, HttpStatus.OK);
    }
}
