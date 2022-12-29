package com.mdtlabs.coreplatform.spiceservice.medicalreview.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.spiceservice.medicalreview.service.MedicalReviewService;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;

/**
 * This class is a controller class to perform operation on MedicalReview
 * entity.
 *
 * @author Karthick Murugesan
 */
@RestController
@RequestMapping(value = "/medical-review")
@Validated
public class MedicalReviewController {

	@Autowired
	private MedicalReviewService medicalReviewService;

	/**
	 * This method is used to add a medical review.
	 *
	 * @param medicalReviewDto - entity
	 * @return medicalReviewDTO Entity.
	 * @author Karthick Murugesan
	 */
	@RequestMapping(method = RequestMethod.POST)
	public SuccessResponse<MedicalReviewDTO> addMedicalReview(@RequestBody MedicalReviewDTO medicalReviewDto) {
		medicalReviewService.addMedicalReview(medicalReviewDto);
		return new SuccessResponse<>(SuccessCode.MEDICAL_REVIEW_SAVE, HttpStatus.CREATED);
	}

	/**
	 * This method is used to get medical review summary.
	 *
	 * @param request - request dto
	 * @return MedicalReviewResponseDto - success response
	 */
	@RequestMapping(value = "/summary", method = RequestMethod.POST)
	public SuccessResponse<MedicalReviewResponseDTO> getMedicalReviewSummary(@RequestBody RequestDTO request) {
		return new SuccessResponse<>(SuccessCode.GET_MEDICAL_REVIEW_SUMMARY,
			medicalReviewService.getMedicalReviewSummaryHistory(request), HttpStatus.OK);
	}

	/**
	 * Gets medical review list.
	 *
	 * @param medicalReviewList - request dto
	 * @return MedicalReviewResponseDTO - entity
	 */
	@RequestMapping(value = "/list", method = RequestMethod.POST)
	public SuccessResponse<MedicalReviewResponseDTO> getMedicalReviewList(
		@RequestBody RequestDTO medicalReviewList) {
		return new SuccessResponse<>(SuccessCode.GET_MEDICAL_REVIEW_LIST,
			medicalReviewService.getMedicalReviewHistory(medicalReviewList), HttpStatus.OK);
	}

	/**
	 * Gets medical review count.
	 *
	 * @param request - request dto
	 * @return SuccessResponse - response
	 */
	@RequestMapping(value = "/count", method = RequestMethod.POST)
	public SuccessResponse<Map<String, Integer>> getMedicalReviewCount(@RequestBody RequestDTO request) {
		return new SuccessResponse<>(SuccessCode.GET_MEDICAL_REVIEW_COUNT,
			medicalReviewService.getPrescriptionAndLabtestCount(request), HttpStatus.OK);
	}
}
