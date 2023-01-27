package com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.repository.RegionCustomizationRepository;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.RegionCustomizationService;


/**
 * <p>
 *   This service class maintains the CRUD operations for region customization.
 * </p>
 *
 * @author Jeyaharini T A
 *
 */
@Service
public class RegionCustomizationServiceImpl implements RegionCustomizationService {
    @Autowired
    RegionCustomizationRepository regionCustomizationRepository;

    ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    public RegionCustomization createCustomization(RegionCustomization regionCustomization) {
        if (Objects.isNull(regionCustomization)) {
            throw new BadRequestException(2251);
        }
        return regionCustomizationRepository.save(regionCustomization);
    }

    /**
     * {@inheritDoc}
     */
    public RegionCustomization getCustomization(CustomizationRequestDTO customizationRequestDto) {
        RegionCustomization regionCustomization;
        if (Objects.isNull(customizationRequestDto)) {
            throw new DataNotAcceptableException(2251);
        }
        if (Objects.isNull(customizationRequestDto.getCountryId())) {
            throw new DataNotAcceptableException(2001);
        }
        regionCustomization = regionCustomizationRepository.findByCountryIdAndCategoryAndType(
                customizationRequestDto.getCountryId(), customizationRequestDto.getCategory(),
                customizationRequestDto.getType(), Constants.BOOLEAN_FALSE);
        if (Objects.isNull(regionCustomization)) {
            throw new DataNotFoundException(2251);
        }
        return regionCustomization;
    }

    /**
     * {@inheritDoc}
     */
    public RegionCustomization updateCustomization(RegionCustomization regionCustomization) {
        if (Objects.isNull(regionCustomization)) {
            throw new BadRequestException(2251);
        }
        RegionCustomization existingRegionCustomization = regionCustomizationRepository
                .findByIdAndIsDeletedFalse(regionCustomization.getId());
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
    public List<RegionCustomization> getRegionCustomizations(Map<String, Object> requestData) {
        List<String> regionCustomizationTypes = (List<String>) requestData.get("regionCustomizationTypes");
        List<String> regionConsentFormTypes = (List<String>) requestData.get("regionConsentFormTypes");
        return regionCustomizationRepository.findByCategoryInAndTypeIn(regionConsentFormTypes,
                regionCustomizationTypes);
    }

    /**
     * {@inheritDoc}
     */
    public void createRegionCustomizedJSON(Organization organization) {
        List<RegionCustomization> regionCustomizations = new ArrayList<>();
        List<RegionCustomization> defaultCustomizations = regionCustomizationRepository.findByIsDefaultTrue();
        if (!Objects.isNull(defaultCustomizations) && !defaultCustomizations.isEmpty()) {
            regionCustomizations = defaultCustomizations.stream().map(data -> {
                RegionCustomization regionCustomization = new RegionCustomization();
                regionCustomization.setCountryId(organization.getFormDataId());
                regionCustomization.setType(data.getType());
                regionCustomization.setCategory(data.getCategory());
                regionCustomization.setFormInput(data.getFormInput());
                regionCustomization.setTenantId(organization.getTenantId());
                return regionCustomization;
            }).collect(Collectors.toList());
        }
        if (!Objects.isNull(regionCustomizations) && !regionCustomizations.isEmpty()) {
            regionCustomizationRepository.saveAll(regionCustomizations);
        }
    }
}