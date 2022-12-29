package com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;

/**
 * This is an interface to perform any actions in PatientMedicalComplianc related entities.
 *
 * @author Karthick Murugesan
 *
 */
public interface PatientMedicalComplianceService {

    /**
     * This method is used to add patient medical compliance.
     *
     * @param patientMedicalCompliance - list of entity
     * @return List - list of entity
     */
    public List<PatientMedicalCompliance> addPatientMedicalCompliance(
    	List<PatientMedicalCompliance> patientMedicalCompliance);
    
}

