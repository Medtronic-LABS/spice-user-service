package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.MedicalCompliance;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for MedicalCompliance module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface MedicalComplianceService extends GenericService<MedicalCompliance>  {

    /**
     * Gets a medicalCompliance by cultureid.
     * 
     * @param cultureId
     * @return List of MedicalCompliance entities
     */
    public List<MedicalCompliance> getMedicalCompliances(Long cultureId);

    /**
     * Gets a medicalCompliance.
     * 
     * @param cultureId
     * @return List of MedicalCompliance entities
     */
    public List<MedicalCompliance> getMedicalCompliances();

    
}
