package com.mdtlabs.coreplatform.spiceservice.patientsymptom.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;

/**
 * <p>
 * This is an interface to perform any actions in PatientSymptom related entities.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 *
 */
public interface PatientSymptomService {

	/**
	 * <p>
	 * This method is used to add patient symptoms.
	 * </p>
	 *
	 * @param patientSymptoms - list of entities
	 * @return List - list of entities
	 */
	public List<PatientSymptom> addPatientSymptoms(List<PatientSymptom> patientSymptoms);
	
	/**
	 * <p>
     * Gets list of symptoms by patient tracker and BpLog ID.
     * </p>
	 *
	 * @param bpLogId - BpLog ID
	 * @param patientTrackerId - patient Tracker ID
	 * @return List -list of Patient Symptom
	 */
	public List<PatientSymptom> getSymptomsByBpLogId(long patientTrackerId, long bpLogId);
    
    /**
     * <p>
     * Gets list of symptoms by patient tracker and BpLog ID.
     * </p>
     *
     * @param glucoseLogId - GlucoseLog ID
     * @param patientTrackerId - patient Tracker ID
     * @return List -list of Patient Symptom
     */
    public List<PatientSymptom> getSymptomsByGlucoseLogId(long patientTrackerId, long glucoseLogId);

}
