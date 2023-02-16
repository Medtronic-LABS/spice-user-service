package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.RiskAlgorithm;

/**
 * <p>
 * This an interface class for RiskAlgorithm module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface RiskAlgorithmService {

    /**
     * Gets all Risk Alogorithms
     * 
     * @return List of RiskAlgorithm entities
     */
    public List<RiskAlgorithm> getRiskAlogorithms();

    /**
     * Gets all Risk Alogorithms
     * 
     * @param countryId
     * @return List of RiskAlgorithm entities
     */
    public RiskAlgorithm getRiskAlogorithms(Long countryId);
    
    
}
