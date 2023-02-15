package com.mdtlabs.coreplatform.spiceadminservice.medication.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Medication;


/**
 * <p>
 * This is an interface to perform any actions in medication entities.
 * </p>
 *
 * @author Niraimathi created on Jun 30, 2022
 *
 */
public interface MedicationService {

	/**
	 * <p>
	 * This method is used to add a new medication.
	 * </p>
	 *
	 * @param medication entity
	 * @return Medication Entity
	 */
	public List<Medication> addMedication(List<Medication> medication);

	/**
	 * <p>
	 * This method is used to update a medication details like name.
	 * </p>
	 *
	 * @param medication - entity
	 * @return Medication Entity
	 */
	public Medication updateMedication(Medication medication);

	/**
	 * <p>
	 * This method retrieves a single medication's details.
	 * </p>
	 *
	 * @param requestDto - request dto
	 * @return Medication Entity
	 */
	public Medication getMedicationById(RequestDTO requestDto);

	/**
	 * <p>
	 * Retrieves all medication's details.
	 * </p>
	 *
	 * @param requestObject - request dto
	 * @return List of Medication Entity
	 */
	public  Map<String, Object> getAllMedications(RequestDTO requestObject);

	/**
	 * <p>
	 * This method is used to update the status of a medication which is soft
	 * deleted.
	 * </p>
	 *
	 * @param requestDto - request dto
	 * @return Boolean - true or false
	 */
	public Boolean deleteMedicationById(RequestDTO requestDto);

	/**
	 * <p>
	 * This method used to get medication based on country.
	 * </p>
	 *
	 * @param requestObject - request dto
	 * @return List of medication entities.
	 */
	public List<Medication> searchMedications(RequestDTO requestObject);

	/**
	 * <p>
	 * Used to validate medication details.
	 * </p>
	 *
	 * @param medication - entity
	 * @return boolean - true of false
	 */
	public Boolean validateMedication(Medication medication);

	/**
	 * <p>
	 * Used to get other medication details.
	 * </p>
	 *
	 * @param countryId - country id
	 * @return Medication entity
	 */
	public Medication getOtherMedication(long countryId);
}
