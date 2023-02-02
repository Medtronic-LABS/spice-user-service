package com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.service;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.repository.AccountCustomizationRepository;
import com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.service.impl.AccountCustomizationServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class AccountCustomizationServiceTest {

    @InjectMocks
    private AccountCustomizationServiceImpl accountCustomizationService;

    @Mock
    private AccountCustomizationRepository accountCustomizationRepository;

    @Mock
    private ModelMapper modelMapper;

    @Test
    public void testCreateAccountCustomization() {
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();
        when(accountCustomizationRepository.save(accountCustomization)).thenReturn(accountCustomization);
        AccountCustomization actualAccountCustomization = accountCustomizationService.createAccountCustomization(accountCustomization);
        assertEquals(accountCustomization.getType(), actualAccountCustomization.getType());
    }

    @Test
    public void testGetCustomization() {
        CustomizationRequestDTO customizationRequestDTO = TestDataProvider.getCustomizationRequestDTO();
        customizationRequestDTO.setClinicalWorkflowId(2L);
        List<AccountCustomization> accountCustomizations = TestDataProvider.getAccountCustomizations();
        when(accountCustomizationRepository.getAccountCustomization(customizationRequestDTO.getCountryId(), customizationRequestDTO.getAccountId(),
                customizationRequestDTO.getCategory(), customizationRequestDTO.getType(),
                customizationRequestDTO.getClinicalWorkflowId(), Constants.BOOLEAN_FALSE)).thenReturn(accountCustomizations);
        AccountCustomization accountCustomization = accountCustomizationService.getCustomization(customizationRequestDTO);
        assertEquals(accountCustomization.getId(), accountCustomizations.get(0).getId());
    }

    @Test
    public void testUpdateCustomization() {
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();
        AccountCustomization existingAccountCustomization = TestDataProvider.getAccountCustomization();
        when(accountCustomizationRepository.findByIdAndIsDeleted(accountCustomization.getId(), Constants.BOOLEAN_FALSE)).thenReturn(existingAccountCustomization);
        when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        doNothing().when(modelMapper).map(accountCustomization, existingAccountCustomization);
        when(accountCustomizationRepository.save(existingAccountCustomization)).thenReturn(existingAccountCustomization);
        AccountCustomization actualAccountCustomization = accountCustomizationService.updateCustomization(accountCustomization);
        assertNotNull(actualAccountCustomization);
        assertEquals(existingAccountCustomization.getId(), actualAccountCustomization.getId());
    }

    @Test
    public void testRemoveCustomization() {
        Map<String, Object> requestData = Map.of("id", 1);
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();
        when(accountCustomizationRepository.findByIdAndIsDeleted(Long.parseLong(requestData.get("id").toString()), false)).thenReturn(accountCustomization);
        when(accountCustomizationRepository.save(accountCustomization)).thenReturn(accountCustomization);
        boolean isRemoved = accountCustomizationService.removeCustomization(requestData);
        assertTrue(isRemoved);
    }

    @Test
    public void testGetAccountCustomizations() {
        Map<String, Object> requestData = Map.of("countryId", 1, "screenTypes", List.of("types"), "category", List.of("categories"));
        Long countryId = Long.parseLong(requestData.get("countryId").toString());
        List<String> screenTypes = (List<String>) requestData.get("screenTypes");
        List<String> categories = (List<String>) requestData.get("category");
        when(accountCustomizationRepository.findByCountryIdAndCategoryInAndTypeIn(countryId, categories, screenTypes)).thenReturn(TestDataProvider.getAccountCustomizations());
        List<AccountCustomization> accountCustomizations = accountCustomizationService.getAccountCustomizations(requestData);
        assertEquals(2, accountCustomizations.size());
    }
}