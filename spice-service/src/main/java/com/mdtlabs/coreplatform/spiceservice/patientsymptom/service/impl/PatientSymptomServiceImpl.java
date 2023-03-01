package com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.repository.PatientSymptomRepository;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;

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
	private PatientSymptomRepository patientSymptomRepository;
	
	/**
     * {@inheritDoc}
     */
	public List<PatientSymptom> getSymptomsByBpLogId(long patientTrackerId, long bpLogId) {
        return patientSymptomRepository
                .findByPatientTrackIdAndBpLogIdOrderByUpdatedAtDesc(patientTrackerId, bpLogId);
    }
	
    /**
     * {@inheritDoc}
     */
    public List<PatientSymptom> getSymptomsByGlucoseLogId(long patientTrackerId, long glucoseLogId) {
        return patientSymptomRepository
            .findByPatientTrackIdAndGlucoseLogIdOrderByUpdatedAtDesc(patientTrackerId, glucoseLogId);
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
