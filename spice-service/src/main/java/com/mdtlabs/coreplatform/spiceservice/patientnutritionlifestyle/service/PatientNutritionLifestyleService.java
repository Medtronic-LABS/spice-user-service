package com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.NutritionLifestyleResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientNutritionLifestyleRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;

/**
 * This is an interface to perform any actions in Patient Nutrition Lifestyle
 * related entities.
 *
 * @author Karthick Murugesan created on Feb 06, 2023
 *
 */
public interface PatientNutritionLifestyleService {

    /**
     * <p>
     * Create a new Patient Nutrition Lifestyle.
     * </p>
     * 
     * @param PatientNutritionLifestyleRequestDTO
     * @return PatientNutritionLifestyle entity
     */
    public PatientNutritionLifestyle addPatientNutritionLifestyle(
            PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO);

    /**
     * <p>
     * Update the Patient Nutrition Lifestyle.
     * </p>
     * 
     * @param patientNutritionLifestyleRequestDTO
     * @return List of PatientNutritionLifestyle entity
     */
    public List<PatientNutritionLifestyle> updatePatientNutritionLifestyle(
            PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO);

    /**
     * <p>
     * Get a patient nutrition lifestyle list.
     * </p>
     * 
     * @param request
     * @return NutritionLifestyleResponseDTO
     */
    public List<NutritionLifestyleResponseDTO> getPatientNutritionLifeStyleList(RequestDTO request);

    /**
     * <p>
     * Updates the PatientNutritionLifestyle view status.
     * </p>
     *
     * @param request
     * @return boolean
     */
    public boolean updatePatientNutritionLifestyleView(CommonRequestDTO request);

    /**
     * <p>
     * Remove the PatientNutritionLifestyle.
     * </p>
     * 
     * @param patientNutritionLifestyle
     * @return boolean
     */
    public boolean removePatientNutritionLifestyle(PatientNutritionLifestyle patientNutritionLifestyle);

    /**
     * <p>
     * Get the count of reviewed nutrition lifestyle.
     * </p>
     * 
     * @param patientTrackId
     * @return int - count
     */
    public int getNutritionLifestyleReviewedCount(Long patientTrackId);
}
