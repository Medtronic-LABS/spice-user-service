package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import org.springframework.data.domain.Sort;

import com.mdtlabs.coreplatform.common.model.entity.spice.Diagnosis;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for dignosis module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface DiagnosisService extends GenericService<Diagnosis> {

    /**
     * Gets all Diagnosis
     * 
     * @param sort
     * @return List of Diagnosis entities
     */
    public List<Diagnosis> getDiagnosis(Sort sort);
    
}
