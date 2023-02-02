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

import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.service.impl.AccountCustomizationServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class AccountCustomizationControllerTest {

    @Mock
    private AccountCustomizationServiceImpl accountCustomizationService;

    @InjectMocks
    private AccountCustomizationController accountCustomizationController;

    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private void validate() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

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

    private static Stream<Arguments> getAccountCustomization() {
        return Stream.of(
                Arguments.of("type", 1L, "category", "form input", 0),
                Arguments.of("", null, "", " ", 4),
                Arguments.of("  ", 1L, "   ", "", 3),
                Arguments.of("type", null, "category", null, 2),
                Arguments.of(null, null, null, null, 4)
        );
    }
    @Test
    public void testAddCustomization() {
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();
        when(accountCustomizationService.createAccountCustomization(accountCustomization)).thenReturn(accountCustomization);
        SuccessResponse<AccountCustomization> actualAccountCustomization = accountCustomizationController.addCustomization(accountCustomization);
        assertNotNull(actualAccountCustomization);
        assertEquals(HttpStatus.CREATED, actualAccountCustomization.getStatusCode());
    }

    @Test
    public void testGetCustomization() {
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();
        CustomizationRequestDTO customizationRequestDTO = TestDataProvider.getCustomizationRequestDTO();
        when(accountCustomizationService.getCustomization(customizationRequestDTO)).thenReturn(accountCustomization);
        SuccessResponse<AccountCustomization> actualAccountCustomization = accountCustomizationController.getCustomization(customizationRequestDTO);
        assertNotNull(actualAccountCustomization);
        assertEquals(HttpStatus.OK, actualAccountCustomization.getStatusCode());
    }

    @Test
    public void testUpdateCustomization() {
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();
        when(accountCustomizationService.updateCustomization(accountCustomization)).thenReturn(accountCustomization);
        SuccessResponse<AccountCustomization> actualAccountCustomization = accountCustomizationController.updateCustomization(accountCustomization);
        assertNotNull(actualAccountCustomization);
        assertEquals(HttpStatus.OK, actualAccountCustomization.getStatusCode());
    }

    @Test
    public void testRemoveCustomization() {
        Map<String, Object> requestData = Map.of("id", 1);
        when(accountCustomizationService.removeCustomization(requestData)).thenReturn(true);
        SuccessResponse<Boolean> actualAccountCustomization = accountCustomizationController.removeCustomization(requestData);
        assertNotNull(actualAccountCustomization);
        assertEquals(HttpStatus.OK, actualAccountCustomization.getStatusCode());
    }

    @Test
    public void testGetAccountCustomizations() {
        List<AccountCustomization> accountCustomizations = List.of(TestDataProvider.getAccountCustomization());
        Map<String, Object> requestData = Map.of("countryId", 1, "screenTypes", "screen types");
        when(accountCustomizationService.getAccountCustomizations(requestData)).thenReturn(accountCustomizations);
        List<AccountCustomization> actualAccountCustomizations = accountCustomizationController.getAccountCustomizations(requestData);
        assertNotNull(actualAccountCustomizations);
        assertEquals(accountCustomizations.size(), actualAccountCustomizations.size());
    }
}
