package com.mdtlabs.coreplatform.spiceadminservice.RegionCustomization.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.controller.RegionCustomizationController;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.impl.RegionCustomizationServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class RegionCustomizationControllerTest {

    @Mock
    private RegionCustomizationServiceImpl regionCustomizationService;

    @InjectMocks
    private RegionCustomizationController regionCustomizationController;

    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private void validate() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @ParameterizedTest
    @MethodSource("getRegionCustomizationData")
    public void validateRegionCustomizationData(String category, Long countryId, String formInput, String type, int violationSize) {
        validate();
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        regionCustomization.setCountryId(countryId);
        regionCustomization.setType(type);
        regionCustomization.setFormInput(formInput);
        regionCustomization.setCategory(category);
        Set<ConstraintViolation<RegionCustomization>> violations = validator.validate(regionCustomization);
        assertEquals(violations.size(), violationSize);
    }

    private static Stream<Arguments> getRegionCustomizationData() {
        return Stream.of(
                Arguments.of("test region", 1L, "test form", "type", 0),
                Arguments.of("testAccount", null, null, "type", 2),
                Arguments.of(null, null, "", "   ", 4),
                Arguments.of("   ", null, "test form", "type", 2),
                Arguments.of("", 1L, "  ", "", 3),
                Arguments.of(null, null, null, null, 4)
        );
    }

    @Test
    public void testAddCustomization() {
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        when(regionCustomizationService.createCustomization(regionCustomization)).thenReturn(regionCustomization);
        SuccessResponse<RegionCustomization> actualRegionCustomization = regionCustomizationController.addCustomization(regionCustomization);
        assertEquals(HttpStatus.OK, actualRegionCustomization.getStatusCode());
    }

    @Test
    public void testGetCustomization() {
        CustomizationRequestDTO customizationRequestDTO = TestDataProvider.getCustomizationRequestDTO();
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        when(regionCustomizationService.getCustomization(customizationRequestDTO)).thenReturn(regionCustomization);
        SuccessResponse<RegionCustomization> actualRegionCustomization = regionCustomizationController.getCustomization(customizationRequestDTO);
        assertEquals(HttpStatus.OK, actualRegionCustomization.getStatusCode());
    }

    @Test
    public void testUpdateCustomization() {
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        when(regionCustomizationService.updateCustomization(regionCustomization)).thenReturn(regionCustomization);
        SuccessResponse<RegionCustomization> actualRegionCustomization = regionCustomizationController.updateCustomization(regionCustomization);
        assertEquals(HttpStatus.OK, actualRegionCustomization.getStatusCode());
    }

    @Test
    public void testGetRegionCustomizations() {
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        RegionCustomization secondRegionCustomization = TestDataProvider.getRegionCustomization();
        List<RegionCustomization> regionCustomizations = List.of(regionCustomization, secondRegionCustomization);
        Map<String, Object> requestData = Map.of("regionCustomizationTypes", "test region customization type", "regionConsentFormTypes", "test region consent form type");
        when(regionCustomizationService.getRegionCustomizations(requestData)).thenReturn(regionCustomizations);
        List<RegionCustomization> actualRegionCustomizations = regionCustomizationController.getRegionCustomizations(requestData);
        assertEquals(regionCustomizations.size(), actualRegionCustomizations.size());
    }
}
