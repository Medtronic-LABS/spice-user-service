package com.mdtlabs.coreplatform.spiceservice.medicalreview.service;

import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;

/**
 * This is an interface to perform any actions in medical review related
 * entities.
 *
 * @author Karthick Murugesan
 *
 */
public interface MedicalReviewService {

	/**
	 * Create patient medical review data(Initail medical review and continuous
	 * medical review)Creates a new medical review.
	 *
	 * @param medicalReviewDto - medical review dto
	 * @return MedicalReviewDto - entity
	 */
	public MedicalReviewDTO addMedicalReview(MedicalReviewDTO medicalReviewDto);

	/**
	 * Gets medical review response dto.
	 *
	 * @param medicalReviewLis - request dto
	 * @return MedicalReviewResponseDTO - medicalreview response dto
	 */
	public MedicalReviewResponseDTO getMedicalReviewSummaryHistory(RequestDTO medicalReviewLis);

	/**
	 * Gets the medicalreview history.
	 *
	 * @param medicalReviewLis - request dto
	 * @return MedicalReviewResponeDTO - medical review response dto
	 */
	public MedicalReviewResponseDTO getMedicalReviewHistory(RequestDTO medicalReviewLis);

	/**
	 * Gets prescription and lab test count.
	 *
	 * @param request - request dto
	 * @return Map - count map
	 */
	public Map<String, Integer> getPrescriptionAndLabtestCount(RequestDTO request);

}
