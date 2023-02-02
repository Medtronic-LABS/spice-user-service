package com.mdtlabs.coreplatform.spiceadminservice.RegionCustomization.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.internal.InheritingConfiguration;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.repository.RegionCustomizationRepository;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.impl.RegionCustomizationServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class RegionCustomizationServiceTest {

    @InjectMocks
    private RegionCustomizationServiceImpl regionCustomizationService;

    @Mock
    private RegionCustomizationRepository regionCustomizationRepository;

    @Mock
    private ModelMapper modelMapper;

    @Test
    public void testCreateCustomization() {
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        when(regionCustomizationRepository.save(regionCustomization)).thenReturn(regionCustomization);
        RegionCustomization actualRegionCustomization = regionCustomizationService.createCustomization(regionCustomization);
        assertEquals(regionCustomization.getCountryId(), actualRegionCustomization.getCountryId());
    }

    @Test
    public void checkNull() {
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        CustomizationRequestDTO customizationRequestDto = TestDataProvider.getCustomizationRequestDTO();
        customizationRequestDto.setCountryId(null);
        regionCustomization.setCountryId(null);
        assertThrows(BadRequestException.class, () -> regionCustomizationService.updateCustomization(null));
        assertThrows(BadRequestException.class, () -> regionCustomizationService.createCustomization(null));
        assertThrows(DataNotAcceptableException.class, () -> regionCustomizationService.getCustomization(null));
        assertThrows(DataNotAcceptableException.class, () -> regionCustomizationService.getCustomization(customizationRequestDto));
    }

    @Test
    public void throwDataNotFoundException() {
        CustomizationRequestDTO customizationRequestDto = TestDataProvider.getCustomizationRequestDTO();
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        when(regionCustomizationRepository.findByCountryIdAndCategoryAndType(customizationRequestDto.getCountryId(), customizationRequestDto.getCategory(),
                customizationRequestDto.getType(), Constants.BOOLEAN_FALSE)).thenReturn(null);
        when(regionCustomizationRepository.findByIdAndIsDeletedFalse(regionCustomization.getId())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> regionCustomizationService.getCustomization(customizationRequestDto));
        assertThrows(DataNotFoundException.class, () -> regionCustomizationService.updateCustomization(regionCustomization));
    }
    
    @Test
    public void testGetCustomization() {
        CustomizationRequestDTO customizationRequestDto = TestDataProvider.getCustomizationRequestDTO();
        customizationRequestDto.setCategory("category");
        customizationRequestDto.setType("type");
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        when(regionCustomizationRepository.findByCountryIdAndCategoryAndType(customizationRequestDto.getCountryId(), customizationRequestDto.getCategory(),
                customizationRequestDto.getType(), Constants.BOOLEAN_FALSE)).thenReturn(regionCustomization);
        RegionCustomization actualRegionCustomization = regionCustomizationService.getCustomization(customizationRequestDto);
        assertEquals(regionCustomization.getCountryId(), actualRegionCustomization.getCountryId());
    }

    @Test
    public void testUpdateCustomization() {
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        regionCustomization.setId(1L);
        RegionCustomization existingRegionCustomization = TestDataProvider.getRegionCustomization();
        existingRegionCustomization.setId(1L);
        when(regionCustomizationRepository.findByIdAndIsDeletedFalse(regionCustomization.getId())).thenReturn(existingRegionCustomization);
        when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        doNothing().when(modelMapper).map(regionCustomization, existingRegionCustomization);
        when(regionCustomizationRepository.save(existingRegionCustomization)).thenReturn(existingRegionCustomization);
        RegionCustomization actualRegionCustomization = regionCustomizationService.updateCustomization(regionCustomization);
        assertEquals(regionCustomization.getCountryId(), actualRegionCustomization.getCountryId());
    }

    @Test
    public void testGetRegionCustomizations() {
        Map<String, Object> requestData = Map.of("regionCustomizationTypes", List.of("test region customization type"), "regionConsentFormTypes", List.of("test region consent form type"));
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        RegionCustomization secondRegionCustomization = TestDataProvider.getRegionCustomization();
        List<RegionCustomization> regionCustomizations = List.of(regionCustomization, secondRegionCustomization);
        when(regionCustomizationRepository.findByCategoryInAndTypeIn(List.of("test region consent form type"), List.of("test region customization type"))).thenReturn(regionCustomizations);
        List<RegionCustomization> actualRegionCustomizations = regionCustomizationService.getRegionCustomizations(requestData);
        assertEquals(regionCustomizations.size(), actualRegionCustomizations.size());
    }


//    @Test
//    public void testCreateRegionCustomizedJSON() {
//        Organization organization = TestDataProvider.getOrganization();
//        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
//        List<RegionCustomization> defaultCustomizations = new ArrayList<>();
//        defaultCustomizations.add(regionCustomization);
//        when(regionCustomizationRepository.findByIsDefaultTrue()).thenReturn(defaultCustomizations);
//        doNothing().when(regionCustomizationRepository).saveAll(defaultCustomizations);
//        doNothing().when(regionCustomizationService).createRegionCustomizedJSON(organization);
//        verify(regionCustomizationRepository, times(1)).findByIsDefaultTrue();
//    }
}