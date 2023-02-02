package com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.repository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class AccountCustomizationRepositoryTest {
    @Mock
    AccountCustomizationRepository accountCustomizationRepository;

    @Test
    public void  testFindByIdAndIsDeleted() {
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();
        when(accountCustomizationRepository.findByIdAndIsDeleted(1L, Boolean.FALSE)).thenReturn(accountCustomization);
        AccountCustomization actualAccountCustomization = accountCustomizationRepository.findByIdAndIsDeleted(1L, Boolean.FALSE);
        assertEquals(accountCustomization.getId(), actualAccountCustomization.getId());
    }

    @Test
    public void testFindByCountryIdAndCategoryInAndTypeIn() {
        List<AccountCustomization> accountCustomizations = TestDataProvider.getAccountCustomizations();
        when(accountCustomizationRepository.findByCountryIdAndCategoryInAndTypeIn(1L, List.of("categories"), List.of("Types"))).thenReturn(accountCustomizations);
        List<AccountCustomization> actualAccountCustomizations = accountCustomizationRepository.findByCountryIdAndCategoryInAndTypeIn(1L, List.of("categories"),  List.of("Types"));
        assertEquals(accountCustomizations.size(), actualAccountCustomizations.size());
    }

    @Test
    public void testGetAccountCustomization() {
        List<AccountCustomization> accountCustomizations = TestDataProvider.getAccountCustomizations();
        when(accountCustomizationRepository.getAccountCustomization(1L, 1L, "categories", "Types", 3L, Constants.BOOLEAN_FALSE)).thenReturn(accountCustomizations);
        List<AccountCustomization> actualAccountCustomizations = accountCustomizationRepository.getAccountCustomization(1L, 1L, "categories", "Types", 3L, Constants.BOOLEAN_FALSE);
        assertEquals(accountCustomizations.size(), actualAccountCustomizations.size());
    }
}
