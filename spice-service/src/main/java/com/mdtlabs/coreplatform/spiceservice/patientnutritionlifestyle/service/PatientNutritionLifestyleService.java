package com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.NutritionLifestyleResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientNutritionLifestyleRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;

/**
 * This is an interface to perform any actions in PatientNutritionLifestyle
 * related entities.
 *
 * @author Karthick Murugesan created on Feb 06, 2023
 *
 */
public interface PatientNutritionLifestyleService {

    /**
     * Creates a new Patient Nutrition Lifestyle.
     *
     * @param
     * @return PatientNutritionLifestyle entity
     */
    public PatientNutritionLifestyle addPatientNutritionLifestyle(
            PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO);

    /**
     * Updates the PatientNutritionLifestyle.
     *
     * @param patientNutritionLifestyleRequestDTO
     * @return List of PatientNutritionLifestyle entity
     */
    public List<PatientNutritionLifestyle> updatePatientNutritionLifestyle(
            PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO);

    /**
     * Gets a patient nutrition lifestyle list.
     *
     * @param request
     * @return NutritionLifestyleResponseDTO
     */
    public List<NutritionLifestyleResponseDTO> getPatientNutritionLifeStyleList(RequestDTO request);

    /**
     * Updates the PatientNutritionLifestyle view status.
     *
     * @param request
     * @return boolean
     */
    public boolean updatePatientNutritionLifestyleView(CommonRequestDTO request);

    /**
     * Removes the PatientNutritionLifestyle.
     *
     * @param request
     * @return boolean
     */
    public boolean removePatientNutritionLifestyle(PatientNutritionLifestyle patientNutritionLifestyle);

    /**
     * Gets the count of reviewed nutrition lifestyle.
     * 
     * @param patientTrackId
     * @return
     */
    int getNutritionLifestyleReviewedCount(Long patientTrackId);
}
