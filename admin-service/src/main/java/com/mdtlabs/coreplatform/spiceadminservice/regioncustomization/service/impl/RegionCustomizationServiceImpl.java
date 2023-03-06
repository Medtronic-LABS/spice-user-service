package com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.mdtlabs.coreplatform.common.model.dto.spice.CultureDTO;
import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.repository.RegionCustomizationRepository;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.RegionCustomizationService;

/**
 * <p>
 *   This service class maintains the CRUD operations for region customization.
 * </p>
 *
 * @author Jeyaharini T A created on Jun30, 2022
 *
 */
@Service
public class RegionCustomizationServiceImpl implements RegionCustomizationService {
	
    @Autowired
    private RegionCustomizationRepository regionCustomizationRepository;

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    public RegionCustomization createCustomization(RegionCustomization regionCustomization) {
        return regionCustomizationRepository.save(regionCustomization);
    }

    /**
     * {@inheritDoc}
     */
    public RegionCustomization getCustomization(CustomizationRequestDTO customizationRequestDto) {
        List<RegionCustomization> regionCustomization = regionCustomizationRepository.findByCountryIdAndCategoryAndTypeAndTenantId(
            customizationRequestDto.getCountryId(), customizationRequestDto.getCategory(),
            customizationRequestDto.getType(), Constants.BOOLEAN_FALSE, customizationRequestDto.getTenantId());
        if (Objects.isNull(regionCustomization) || regionCustomization.isEmpty()) {
            throw new DataNotFoundException(2251);
        }
        return regionCustomization.get(Constants.ZERO);
    }

    /**
     * {@inheritDoc}
     */
    public RegionCustomization updateCustomization(RegionCustomization regionCustomization) {
        RegionCustomization existingRegionCustomization = regionCustomizationRepository
            .findByIdAndTenantIdAndIsDeletedFalse(regionCustomization.getId(), regionCustomization.getTenantId());
        if (Objects.isNull(existingRegionCustomization)) {
            throw new DataNotFoundException(2151);
        }
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(regionCustomization, existingRegionCustomization);
        return regionCustomizationRepository.save(existingRegionCustomization);
    }

    /**
     * {@inheritDoc}
     */
    public List<RegionCustomization> getRegionCustomizations() {
        Long countryId = UserContextHolder.getUserDto().getCountry().getId();
        Long cultureId = UserContextHolder.getUserDto().getCultureId();
        if(null == cultureId) {
            CultureDTO culture = Constants.CULTURE_LIST.stream().filter(dto -> dto.getName().equalsIgnoreCase(Constants.DEFAULT_CULTURE_VALUE)).findFirst().orElseThrow();
             cultureId = culture.getId();
        }
        return regionCustomizationRepository.findByCountryIdAndCultureId(countryId,cultureId);
    }
}