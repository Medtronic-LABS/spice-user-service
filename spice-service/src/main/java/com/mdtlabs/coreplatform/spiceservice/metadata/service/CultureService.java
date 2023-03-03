package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.dto.spice.CultureDTO;
import com.mdtlabs.coreplatform.common.model.entity.Culture;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for culture module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface CultureService extends GenericService<Culture> {
    
    /**
     * <p>
     * To get all active cultures.
     * </p>
     *
     * @return List of culture entities.
     */
    public List<CultureDTO> getAllCultures();
    
    /**
     * <p>
     * To get culture by name.
     * </p>
     *
     * @param name
     * @return Culture entity.
     */
    public Culture getCultureByName(String name);

}
