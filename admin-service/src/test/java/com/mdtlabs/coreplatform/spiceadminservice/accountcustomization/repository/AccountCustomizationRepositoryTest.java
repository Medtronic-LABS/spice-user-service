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
import com.mdtlabs.coreplatform.spiceadminservice.util.TestConstants;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

/**
 * <p>
 *   This class has the test methods for Account customization repository.
 * </p>
 *
 * @author Divya S
 *
 */
@ExtendWith(MockitoExtension.class)
public class AccountCustomizationRepositoryTest {
    @Mock
    AccountCustomizationRepository accountCustomizationRepository;

    @Test
    public void  testFindByIdAndIsDeleted() {
        //given
        AccountCustomization accountCustomization = TestDataProvider.getAccountCustomization();

        //when
        when(accountCustomizationRepository.findByIdAndIsDeleted(TestConstants.ONE, Boolean.FALSE)).thenReturn(accountCustomization);

        //then
        AccountCustomization actualAccountCustomization = accountCustomizationRepository.findByIdAndIsDeleted(TestConstants.ONE, Boolean.FALSE);
        assertEquals(accountCustomization.getId(), actualAccountCustomization.getId());
    }

    @Test
    public void testFindByCountryIdAndCategoryInAndTypeIn() {
        //given
        List<AccountCustomization> accountCustomizations = TestDataProvider.getAccountCustomizations();

        //when
        when(accountCustomizationRepository.findByCountryIdAndCategoryInAndTypeIn(TestConstants.ONE, List.of(Constants.CONSENT_FORM), List.of(Constants.SCREENING))).thenReturn(accountCustomizations);

        //then
        List<AccountCustomization> actualAccountCustomizations = accountCustomizationRepository.findByCountryIdAndCategoryInAndTypeIn(TestConstants.ONE, List.of(Constants.CONSENT_FORM),  List.of(Constants.SCREENING));
        assertEquals(accountCustomizations.size(), actualAccountCustomizations.size());
    }

    @Test
    public void testGetAccountCustomization() {
        //given
        List<AccountCustomization> accountCustomizations = TestDataProvider.getAccountCustomizations();

        //when
        when(accountCustomizationRepository.getAccountCustomization(TestConstants.ONE, TestConstants.ONE, Constants.CONSENT_FORM, Constants.SCREENING, Constants.THREE, Constants.BOOLEAN_FALSE, TestConstants.ONE)).thenReturn(accountCustomizations);

        //then
        List<AccountCustomization> actualAccountCustomizations = accountCustomizationRepository.getAccountCustomization(TestConstants.ONE, TestConstants.ONE, Constants.CONSENT_FORM, Constants.SCREENING, Constants.THREE, Constants.BOOLEAN_FALSE, TestConstants.ONE);
        assertEquals(accountCustomizations.size(), actualAccountCustomizations.size());
    }
}
