package com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.service.impl.AccountCustomizationServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestConstants;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

/**
 * <p>
 *   This class has the test methods for Account customization controller.
 * </p>
 *
 * @author Divya S
 *
 */
@ExtendWith(MockitoExtension.class)
public class AccountCustomizationControllerTest {

    @InjectMocks
    private AccountCustomizationController accountCustomizationController;

    @Mock
    private AccountCustomizationServiceImpl accountCustomizationService;

    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @MethodSource("getAccountCustomization")
    public void validateAccountCustomization(String type, Long countryId, String category, String formInput,
                                           int violationSize) {
        validate();
        AccountCustomization accountCustomization = new AccountCustomization();
        accountCustomization.setType(type);
        accountCustomization.setCountryId(countryId);
        accountCustomization.setCategory(category);
        accountCustomization.setFormInput(formInput);
        Set<ConstraintViolation<AccountCustomization>> violations = validator.validate(accountCustomization);
        assertThat(violations).hasSize(violationSize);
    }

    @Test
    public void testAddCustomization() {
        //given
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();

        //when
        when(accountCustomizationService.createAccountCustomization(accountCustomization))
                .thenReturn(accountCustomization);

        //then
        SuccessResponse<AccountCustomization> actualAccountCustomization = accountCustomizationController
                .addCustomization(accountCustomization);
        assertNotNull(actualAccountCustomization);
        assertEquals(HttpStatus.CREATED, actualAccountCustomization.getStatusCode());
    }

    @Test
    public void testGetCustomization() {
        //given
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();
        CustomizationRequestDTO customizationRequestDTO = TestDataProvider.getCustomizationRequestDTO();

        //when
        when(accountCustomizationService.getCustomization(customizationRequestDTO)).thenReturn(accountCustomization);

        //then
        SuccessResponse<AccountCustomization> actualAccountCustomization = accountCustomizationController
                .getCustomization(customizationRequestDTO);
        assertNotNull(actualAccountCustomization);
        assertEquals(HttpStatus.OK, actualAccountCustomization.getStatusCode());
    }

    @Test
    public void testUpdateCustomization() {
        //given
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();

        //when
        when(accountCustomizationService.updateCustomization(accountCustomization)).thenReturn(accountCustomization);

        //then
        SuccessResponse<AccountCustomization> actualAccountCustomization = accountCustomizationController
                .updateCustomization(accountCustomization);
        assertNotNull(actualAccountCustomization);
        assertEquals(HttpStatus.OK, actualAccountCustomization.getStatusCode());
    }

    @Test
    public void testRemoveCustomization() {
        //given
        Map<String, Object> requestData = Map.of(Constants.ID, Constants.ONE);

        //when
        when(accountCustomizationService.removeCustomization(requestData)).thenReturn(true);

        //then
        SuccessResponse<Boolean> actualAccountCustomization = accountCustomizationController
                .removeCustomization(requestData);
        assertNotNull(actualAccountCustomization);
        assertEquals(HttpStatus.OK, actualAccountCustomization.getStatusCode());
    }

    @Test
    public void testGetAccountCustomizations() {
        //given
        List<AccountCustomization> accountCustomizations = List.of(TestDataProvider.getAccountCustomization());
        Map<String, Object> requestData = Map.of(Constants.COUNTRY_ID, Constants.ONE, TestConstants.SCREEN_TYPES,
                Constants.SCREENING);

        //when
        when(accountCustomizationService.getAccountCustomizations(requestData)).thenReturn(accountCustomizations);

        //then
        List<AccountCustomization> actualAccountCustomizations = accountCustomizationController
                .getAccountCustomizations(requestData);
        assertNotNull(actualAccountCustomizations);
        assertEquals(accountCustomizations.size(), actualAccountCustomizations.size());
    }

    private void validate() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private static Stream<Arguments> getAccountCustomization() {
        return Stream.of(
                Arguments.of(Constants.SCREENING, TestConstants.ONE, Constants.CONSENT_FORM, Constants.INPUT_FORM,
                        Constants.ZERO),
                Arguments.of(Constants.EMPTY, null, Constants.EMPTY, Constants.SPACE, Constants.FOUR),
                Arguments.of(Constants.SPACE, TestConstants.ONE, Constants.SPACE, Constants.EMPTY,
                        Constants.NUMBER_THREE),
                Arguments.of(Constants.SCREENING, null, Constants.CONSENT_FORM, null, Constants.TWO),
                Arguments.of(null, null, null, null, Constants.FOUR)
        );
    }
}
