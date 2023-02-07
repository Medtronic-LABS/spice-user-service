package com.mdtlabs.coreplatform.spiceservice.medicalreview.service;

import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;

/**
 * This is an interface to perform any actions in medical review related
 * entities.
 *
 * @author Karthick Murugesan created on Feb 06, 2023
 */
public interface MedicalReviewService {

    /**
     * Create patient medical review data(Initial medical review and continuous
     * medical review).
     *
     * @param medicalReviewDto - medical review DTO
     * @return MedicalReviewDto - entity
     */
    public void addMedicalReview(MedicalReviewDTO medicalReviewDto);

    /**
     * Gets medical review summary history.
     *
     * @param medicalReviewLis - request DTO
     * @return MedicalReviewResponseDTO - medical review response DTO
     */
    public MedicalReviewResponseDTO getMedicalReviewSummaryHistory(RequestDTO medicalReviewLis);

    /**
     * Gets the medical review history.
     *
     * @param medicalReviewLis - requestDTO
     * @return MedicalReviewResponeDTO - medical review response DTO
     */
    public MedicalReviewResponseDTO getMedicalReviewHistory(RequestDTO medicalReviewLis);

    /**
     * Gets prescription and lab test count.
     *
     * @param request - request DTO
     * @return Map - count map
     */
    public Map<String, Integer> getPrescriptionAndLabtestCount(RequestDTO request);

}
