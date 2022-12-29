package com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.dto.spice.PatientNutritionLifestyleRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;

/**
 * <p>
 * This an interface class for patient nutrition life style module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface PatientNutritionLifestyleService {

	/**
	 * Creates a new Patient Nutrition Lifestyle
	 *
	 * @param
	 * @return PatientNutritionLifestyle entity
	 */
	public PatientNutritionLifestyle addPatientNutritionLifestyle(
			PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO);

	public List<PatientNutritionLifestyle> updatePatientNutritionLifestyle(
			PatientNutritionLifestyleRequestDTO patientNutritionLifestyleRequestDTO);

    public List<PatientNutritionLifestyle> getPatientNutritionLifeStyleList(RequestDTO request);


	public boolean updatePatientNutritionLifestyleView(Long patientTrackId);

	public boolean removePatientNutritionLifestyle(PatientNutritionLifestyle patientNutritionLifestyle);
}
