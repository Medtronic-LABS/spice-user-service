package com.mdtlabs.coreplatform.spiceservice.mentalhealth.controller;

import java.util.Objects;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.model.dto.spice.MentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningResponseDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;

/**
 * This class is a controller class to perform operation on MentalHealth entity.
 *
 * @author Karthick Murugesan
 * 
 */
@RestController
@RequestMapping(value = "/mentalhealth")
@Validated
public class MentalHealthController {

	@Autowired
	private MentalHealthService mentalHealthService;

	private ModelMapper mapper = new ModelMapper();

	/**
	 * This method is used to add a new mentalhealth for a patient.
	 *
	 * @param mentalHealth - entity
	 * @return MentalHealth Entity.
	 * @author Karthick Murugesan
	 */
	@RequestMapping(method = RequestMethod.POST, value="/create")
	public SuccessResponse<MentalHealthDTO> createMentalHealth(@RequestBody MentalHealth mentalHealth) {
		mentalHealth = mentalHealthService.createOrUpdateMentalHealth(mentalHealth);
		MentalHealthDTO mentalHealthResponse = null;
		if (!Objects.isNull(mentalHealth)) {
			mentalHealthResponse = mapper.map(mentalHealth, new TypeToken<MentalHealthDTO>() {
			}.getType());
		}
		return new SuccessResponse<MentalHealthDTO>(SuccessCode.MENTAL_HEALTH_SAVE, mentalHealthResponse,
				HttpStatus.CREATED);
	}
	
	/**
	 * This method is used to add a new mentalhealth for a patient.
	 *
	 * @param mentalHealth
	 * @return MentalHealth Entity.
	 * @author Karthick Murugesan
	 */
	@RequestMapping(method = RequestMethod.POST, value="/update")
	public SuccessResponse<MentalHealthDTO> updateMentalHealth(@RequestBody MentalHealth mentalHealth) {
		mentalHealth = mentalHealthService.createOrUpdateMentalHealth(mentalHealth);
		MentalHealthDTO mentalHealthResponse = null;
		if (!Objects.isNull(mentalHealth)) {
			mentalHealthResponse = mapper.map(mentalHealth, new TypeToken<MentalHealthDTO>() {
			}.getType());
		}
		return new SuccessResponse<MentalHealthDTO>(SuccessCode.MENTAL_HEALTH_SAVE, mentalHealthResponse,
				HttpStatus.CREATED);
	}

	/**
	 * This method is used to get a mental health details of a patient.
	 *
	 * @param requestData - request dto
	 * @return MentalHealth Entity.
	 * @author Karthick Murugesan
	 */
	@RequestMapping(method = RequestMethod.POST, value="/details")
	public SuccessResponse<MentalHealthDTO> getMentalHealthDetails(@RequestBody RequestDTO requestData) {
		return new SuccessResponse<MentalHealthDTO>(SuccessCode.MENTAL_HEALTH_DETAILS,
				mentalHealthService.getMentalHealthDetails(requestData), HttpStatus.OK);
	}
}
