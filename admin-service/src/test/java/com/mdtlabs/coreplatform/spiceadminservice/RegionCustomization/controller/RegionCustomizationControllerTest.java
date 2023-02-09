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
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.controller.RegionCustomizationController;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.impl.RegionCustomizationServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestConstants;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

/**
 * <p>
 *   This class has the test methods for Region customization controller.
 * </p>
 *
 * @author Divya S
 */
@ExtendWith(MockitoExtension.class)
public class RegionCustomizationControllerTest {

    @InjectMocks
    private RegionCustomizationController regionCustomizationController;

    @Mock
    private RegionCustomizationServiceImpl regionCustomizationService;

    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @MethodSource("getRegionCustomizationData")
    public void validateRegionCustomizationData(String category, Long countryId, String formInput, String type,
                                                int violationSize) {
        validate();
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        regionCustomization.setCountryId(countryId);
        regionCustomization.setType(type);
        regionCustomization.setFormInput(formInput);
        regionCustomization.setCategory(category);
        Set<ConstraintViolation<RegionCustomization>> violations = validator.validate(regionCustomization);
        assertEquals(violations.size(), violationSize);
    }

    @Test
    public void testAddCustomization() {
        //given
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();

        //when
        when(regionCustomizationService.createCustomization(regionCustomization)).thenReturn(regionCustomization);

        //then
        SuccessResponse<RegionCustomization> actualRegionCustomization = regionCustomizationController
                .addCustomization(regionCustomization);
        assertNotNull(actualRegionCustomization);
        assertEquals(HttpStatus.OK, actualRegionCustomization.getStatusCode());
    }

    @Test
    public void testGetCustomization() {
        //given
        CustomizationRequestDTO customizationRequestDTO = TestDataProvider.getCustomizationRequestDTO();
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();

        //when
        when(regionCustomizationService.getCustomization(customizationRequestDTO)).thenReturn(regionCustomization);

        //then
        SuccessResponse<RegionCustomization> actualRegionCustomization = regionCustomizationController
                .getCustomization(customizationRequestDTO);
        assertNotNull(actualRegionCustomization);
        assertEquals(HttpStatus.OK, actualRegionCustomization.getStatusCode());
    }

    @Test
    public void testUpdateCustomization() {
        //given
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();

        //when
        when(regionCustomizationService.updateCustomization(regionCustomization)).thenReturn(regionCustomization);

        //then
        SuccessResponse<RegionCustomization> actualRegionCustomization = regionCustomizationController
                .updateCustomization(regionCustomization);
        assertNotNull(actualRegionCustomization);
        assertEquals(HttpStatus.OK, actualRegionCustomization.getStatusCode());
    }

    @Test
    public void testGetRegionCustomizations() {
        //given
        RegionCustomization regionCustomization = TestDataProvider.getRegionCustomization();
        RegionCustomization secondRegionCustomization = TestDataProvider.getRegionCustomization();
        List<RegionCustomization> regionCustomizations = List.of(regionCustomization, secondRegionCustomization);
        Map<String, Object> requestData = Map.of(Constants.REGION_CUSTOMIZATION_TYPES, Constants.SCREENING,
                Constants.REGION_CONSENT_FORM_TYPES, TestConstants.SCREENING_FORM);

        //when
        when(regionCustomizationService.getRegionCustomizations(requestData)).thenReturn(regionCustomizations);

        //then
        List<RegionCustomization> actualRegionCustomizations = regionCustomizationController
                .getRegionCustomizations(requestData);
        assertNotNull(actualRegionCustomizations);
        assertEquals(regionCustomizations.size(), actualRegionCustomizations.size());
        assertEquals(regionCustomizations.contains(regionCustomization), actualRegionCustomizations.contains(regionCustomization));
    }

    private void validate() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private static Stream<Arguments> getRegionCustomizationData() {
        return Stream.of(
                Arguments.of(Constants.CONSENT_FORM, TestConstants.ONE, TestConstants.FORM_INPUT,
                        Constants.SCREENING, Constants.ZERO),
                Arguments.of(Constants.CONSENT_FORM, null, null, Constants.ASSESSMENT,
                        Constants.TWO),
                Arguments.of(null, null, Constants.EMPTY, Constants.SPACE, Constants.FOUR),
                Arguments.of(Constants.SPACE, null, TestConstants.FORM_INPUT, Constants.ENROLLMENT,
                        Constants.TWO),
                Arguments.of(Constants.EMPTY, TestConstants.ONE, Constants.SPACE, Constants.EMPTY,
                        Constants.NUMBER_THREE),
                Arguments.of(null, null, null, null, Constants.FOUR)
        );
    }
}
