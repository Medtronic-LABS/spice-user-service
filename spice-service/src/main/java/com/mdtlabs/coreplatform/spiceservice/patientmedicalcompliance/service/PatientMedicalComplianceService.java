package com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;

/**
 * <p>
 * This is an interface to perform any actions in PatientMedicalComplianc related entities.
 * </p>
 *
 * @author Karthick Murugesan created on Feb 08, 2023
 *
 */
public interface PatientMedicalComplianceService {

    /**
     * <p>
     * This method is used to the add patient medical compliance.
     * </p>
     * 
     * @param patientMedicalCompliance - list of entity
     * @return List - list of entity
     */
    public List<PatientMedicalCompliance> addPatientMedicalCompliance(
    	List<PatientMedicalCompliance> patientMedicalCompliance);
    
}

