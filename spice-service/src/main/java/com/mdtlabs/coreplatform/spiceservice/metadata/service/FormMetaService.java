package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.FormMetaUi;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for FormMetaUi module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface FormMetaService extends GenericService<FormMetaUi> {

    /**
     * Gets a all meta forms 
     * 
     * @return list of metaforms
     */
    public List<FormMetaUi> getMetaForms();

    /**
     * Gets a meta forms by formname
     * 
     * @param formName
     * @return list of metaforms
     */
    public FormMetaUi getMetaForms(String formName);
    
}
