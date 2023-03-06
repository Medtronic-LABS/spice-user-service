package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.List;

import com.mdtlabs.coreplatform.common.Constants;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.model.dto.spice.CultureDTO;
import com.mdtlabs.coreplatform.common.model.entity.Culture;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.metadata.repository.CultureRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.CultureService;

/**
 * <p>
 * This service class contain all the business logic for culture module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class CultureServiceImpl extends GenericServiceImpl<Culture> implements CultureService {
    
    @Autowired
    private CultureRepository cultureRepository;
    
    /**
     * {@inheritDoc}
     */
    public List<CultureDTO> getAllCultures(){
        List<Culture> cultures = cultureRepository.findByIsDeletedFalseAndIsActiveTrue();
        ModelMapper modelMapper = new ModelMapper();
        List<CultureDTO> cultureList = modelMapper.map(cultures.stream().toList(),  new TypeToken<List<CultureDTO>>() {
        }.getType()) ;
        Constants.CULTURE_LIST = cultureList;
        return Constants.CULTURE_LIST;
    }
    
    /**
     * {@inheritDoc}
     */
    public Culture getCultureByName(String name) {
        return cultureRepository.findByNameIgnoreCase(name);
    }

}
