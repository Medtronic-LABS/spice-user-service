package com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.controller;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.annotations.TenantValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientNutritionLifestyleDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientNutritionLifestyleRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service.PatientNutritionLifestyleService;

/**
 * This class is a controller class to perform operation on Patient Nutrition
 * Lifestyle entity.
 *
 * @author Victor Jefferson Created on Feb 08 2023
 *
 */
@RestController
@RequestMapping(value = "/patient-lifestyle")
@Validated
public class PatientNutritionLifestyleController {

	@Autowired
	private PatientNutritionLifestyleService patientNutritionLifestyleService;
	
	private ModelMapper modelMapper = new ModelMapper();

	/**
	 * <p>
	 * This method is used to add a new Patient Nutrition Lifestyle.
	 * </p>
	 * 
	 * @param patientNutritionLifestyleRequestDTO
	 * @return PatientNutritionLifestyle Entity.
	 */

	@PostMapping("/create")
	@TenantValidation
	public SuccessResponse<PatientNutritionLifestyle> addPatientNutritionLifestyle(
			@RequestBody PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO) {
		return new SuccessResponse<PatientNutritionLifestyle>(SuccessCode.PATIENT_NUTRITION_LIFESTYLE_SAVE,
				patientNutritionLifestyleService.addPatientNutritionLifestyle(patientNutritionLifestyleRequestDTO),
				HttpStatus.CREATED);
	}

    /**
     * <p>
     * This method is used to fetch Patient Nutrition Lifestyles using patient tracker id
     * </p>
     * 
     * @param request
     * @return PatientNutritionLifestyles Entity
     */
	@PostMapping("/list")
	@TenantValidation
    public SuccessResponse<List<PatientNutritionLifestyle>> getPatientNutritionLifeStyleList(@RequestBody RequestDTO request) {
        return new SuccessResponse(
                SuccessCode.PATIENT_NUTRITION_LIFESTYLE_LIST,
                patientNutritionLifestyleService.getPatientNutritionLifeStyleList(request),
                HttpStatus.OK
        );
    }


	/**
	 * <p>
	 * This method is used to update Patient Nutrition Lifestyles.
	 * </p>
	 * 
	 * @param patientNutritionLifestyleRequestDTO
	 * @return PatientNutritionLifestyle Entity.
	 */
	@PutMapping("/update")
	@TenantValidation
	public SuccessResponse<List<PatientNutritionLifestyle>> updatePatientNutritionLifestyle(
			@RequestBody PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO) {
		patientNutritionLifestyleService
				.updatePatientNutritionLifestyle(patientNutritionLifestyleRequestDTO);
		return new SuccessResponse<>(SuccessCode.PATIENT_NUTRITION_LIFESTYLE_UPDATE, HttpStatus.OK);
	}

	/**
	 * <p>
	 * Used to Update Patient Nutrition Lifestyle by its Patient Track id and
	 * Patient Visit id.
	 * </p>
	 * 
	 * @param request
	 * @return PatientNutritionLifestyle entity
	 */
	@PutMapping("/update-view-status")
	@TenantValidation
	public SuccessResponse<PatientNutritionLifestyle> updatePatientNutritionLifestyleView(
			@RequestBody CommonRequestDTO request) {
		return new SuccessResponse<PatientNutritionLifestyle>(SuccessCode.PATIENT_NUTRITION_LIFESTYLE_UPDATE_VIEW,
				patientNutritionLifestyleService.updatePatientNutritionLifestyleView(request), HttpStatus.OK);
	}

	/**
	 * <p>
	 * Used to delete a Patient Nutrition Lifestyle by its id.
	 * </p>
	 * 
	 * @param patientNutritionLifestyle
	 * @return PatientNutritionLifestyle entity
	 * @author Victor Jefferson
	 */
	@PostMapping("/remove")
	@TenantValidation
	public SuccessResponse<PatientNutritionLifestyle> deletePatientNutritionLifestyle(
            @RequestBody PatientNutritionLifestyleDTO patientNutritionLifestyleDto) {
        return new SuccessResponse<PatientNutritionLifestyle>(SuccessCode.PATIENT_NUTRITION_LIFESTYLE_DELETE,
                patientNutritionLifestyleService.removePatientNutritionLifestyle(
                        modelMapper.map(patientNutritionLifestyleDto, PatientNutritionLifestyle.class)),
                HttpStatus.OK);
    }
}
