package com.mdtlabs.coreplatform.spiceservice.symptom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.model.entity.spice.Symptom;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.symptom.service.SymptomService;

/**
 * <p>
 * Symptom Controller used to perform any action in the symptom module like read and
 * write.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@RestController
@RequestMapping(value = "/symptom")
@Validated
public class SymptomController {

	@Autowired
	SymptomService symptomService;

	/**
	 * Gets all symptoms.
	 *
	 * @return List of Symptom entity
	 * @author Victor Jefferson
	 */
	@GetMapping(value = "/list")
	public SuccessResponse<List<Symptom>> getAllSymptoms() {
		List<Symptom> symptomList = symptomService.getAllSymptoms();
		return new SuccessResponse<List<Symptom>>(SuccessCode.GET_SYMPTOMS, symptomList, HttpStatus.OK);
	}

	/**
	 * This method is used to add a new Symptom.
	 *
	 * @param symptom - entity
	 * @return Symptom Entity.
	 * @author Victor Jefferson
	 */
	@PostMapping()
	public SuccessResponse<Symptom> addSymptom(@RequestBody Symptom symptom) {
		return new SuccessResponse<Symptom>(SuccessCode.SYMPTOM_SAVE, symptomService.addSymptom(symptom),
			HttpStatus.CREATED);
	}
}