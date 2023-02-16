package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.SideMenu;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for SideMenu module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface SideMenuService extends GenericService<SideMenu>{

    /**
     * Gets side menus based on roles
     * 
     * @param userRoles
     * @return List of side menu entity
     */
    public List<SideMenu> getSideMenus(List<String> userRoles);

    /**
     * Gets all side menus
     * 
     * @return List of side menu entity
     */
    public List<SideMenu> getSideMenus();    
}
