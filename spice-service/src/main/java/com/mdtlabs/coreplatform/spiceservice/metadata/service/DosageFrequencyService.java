package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import org.springframework.data.domain.Sort;

import com.mdtlabs.coreplatform.common.model.entity.spice.DosageFrequency;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for DosageFrequency module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface DosageFrequencyService extends GenericService<DosageFrequency> {

    /**
     * Gets all DosageFrequency
     * 
     * @param sort
     * @return List of DosageFrequency entities
     */
    public List<DosageFrequency> getDosageFrequency(Sort sort);
    
}
