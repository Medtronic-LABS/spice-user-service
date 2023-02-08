package com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.repository.PatientSymptomRepository;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;

import java.util.List;

/**
 * <p>
 * This class implements the PatientSymptomService interface and contains actual
 * business logic to perform operations on PatientSymptom entity.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 *
 */
@Service
public class PatientSymptomServiceImpl implements PatientSymptomService {

    @Autowired
    PatientSymptomRepository patientSymptomRepository;

    /**
     * {@inheritDoc}
     */
    public List<PatientSymptom> getSymptomsByPatientTracker(long patientTrackerId) {
        return patientSymptomRepository.findByPatientTrackerIdOrderByUpdatedAtDesc(patientTrackerId);
    }

    /**
     * {@inheritDoc}
     */
    public List<PatientSymptom> addPatientSymptoms(List<PatientSymptom> patientSymptoms) {
        if (patientSymptoms.isEmpty()) {
        	throw new DataNotAcceptableException(1401);
        } 
        return patientSymptomRepository.saveAll(patientSymptoms);
    }
}
