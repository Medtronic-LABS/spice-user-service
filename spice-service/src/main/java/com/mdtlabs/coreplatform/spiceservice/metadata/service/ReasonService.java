package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.Reason;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for Reason module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface ReasonService extends GenericService<Reason> {

    /**
     * Gets all reasons by cultureId
     * 
     * @param cultureId
     * @return List of reasons
     */
    public List<Reason> getReasons(Long cultureId);

    /**
     * Gets all reasons
     * 
     * @param cultureId
     * @return List of reasons
     */
    public List<Reason> getReasons();
    
}
