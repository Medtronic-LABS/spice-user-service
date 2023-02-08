package com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.entity.spice.CustomizedModule;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.repository.CustomizedModuleRepository;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.CustomizedModulesService;

/**
 * This class contains business logic for CustomizedModules entity.
 *
 * @since Jun 30, 2022
 * @author Niraimathi S
 */
@Service
public class CustomizedModulesServiceImpl implements CustomizedModulesService {

    @Autowired
    private CustomizedModuleRepository customizedModuleRepository;

    /**
     * {@inheritDoc}
     */
    public void createCustomizedModules(List<Map<String, Object>> modules, String type, Long patientTrackId) {
        List<CustomizedModule> updatedModules = modules.stream().map(module -> {
            CustomizedModule customizedModule = new CustomizedModule();
            customizedModule.setModuleValue(module);
            customizedModule.setScreenType(type);
            customizedModule.setPatientTrackId(patientTrackId);
            customizedModule.setClinicalworkflowId((Long.parseLong(module.get(Constants.ID).toString())));
            return customizedModule;
        }).filter(obj -> Constants.BOOLEAN_TRUE).toList();
        Logger.logInfo("Saving the customized modules");
        customizedModuleRepository.saveAll(updatedModules);
    }
}
