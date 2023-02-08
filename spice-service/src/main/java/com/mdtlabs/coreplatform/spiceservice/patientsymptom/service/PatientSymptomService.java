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
     * Gets list of symptoms by patient tracker.
     *
     * @param patientTrackerId - patient tracker id
     * @return List - list of patient symptom
     */
    public List<PatientSymptom> getSymptomsByPatientTracker(long patientTrackerId);

    /**
     * This method is used to add patient symptoms.
     *
     * @param patientSymptoms - list of entities
     * @return List - list of entities
     */
    public List<PatientSymptom> addPatientSymptoms(List<PatientSymptom> patientSymptoms);
}
