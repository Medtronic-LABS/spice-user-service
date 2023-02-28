package com.mdtlabs.coreplatform.spiceadminservice.util;

import java.util.ArrayList;
import java.util.List;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountCustomizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RegionCustomizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;

public class TestDataProvider {

    public static Account getAccount() {
        Account account = new Account();
        account.setName(TestConstants.ACCOUNT_NAME);
        return account;
    }

    public static RequestDTO getRequestDto(boolean isActive, long tenantId) {
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setIsActive(isActive);
        requestDTO.setTenantId(tenantId);
        return requestDTO;
    }

    public static RequestDTO getRequestDtoForPagination(String searchTerm, int skip, int limit) {
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setLimit(limit);
        requestDTO.setSkip(skip);
        requestDTO.setSearchTerm(searchTerm);
        return requestDTO;
    }

    public static SearchRequestDTO getSearchRequestDto(String searchTerm, int skip, int limit) {
        SearchRequestDTO searchRequestDTO = new SearchRequestDTO();
        searchRequestDTO.setSearchTerm(searchTerm);
        searchRequestDTO.setSkip(skip);
        searchRequestDTO.setLimit(limit);
        return searchRequestDTO;
    }

    public static CommonRequestDTO getCommonRequestDTO(Long id, Long tenantId) {
        CommonRequestDTO commonRequestDTO = new CommonRequestDTO();
        commonRequestDTO.setId(id);
        commonRequestDTO.setTenantId(tenantId);
        return commonRequestDTO;
    }

    public static ResponseListDTO getResponseListDTO() {
        ResponseListDTO responseListDTO = new ResponseListDTO();
        return responseListDTO;
    }

    public static AccountListDTO getAccountListDTO(long id, String name, long tenantId) {
        AccountListDTO accountListDTO = new AccountListDTO(id, name, tenantId);
        return accountListDTO;
    }

    public static User getUser() {
        User user = new User();
        user.setUsername(TestConstants.USER_NAME);
        return user;
    }

    public static UserDTO getUserDto() {
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername(TestConstants.USER_NAME);
        return userDTO;
    }

    public static List<Account> getAccounts() {
        Account account = getAccount();
        account.setId(TestConstants.ONE);
        account.setTenantId(Constants.THREE);
        account.setCountry(new Country(TestConstants.ONE));
        Account secondAccount = getAccount();
        secondAccount.setName(TestConstants.SECOND_ACCOUNT_NAME);
        secondAccount.setId(TestConstants.TWO);
        secondAccount.setTenantId(TestConstants.FOUR);
        account.setCountry(new Country(TestConstants.TWO));
        return List.of(account, secondAccount);
    }

    public static AccountWorkflowDTO getAccountworkFlowDto() {
        AccountWorkflowDTO accountWorkflowDTO = new AccountWorkflowDTO();
        accountWorkflowDTO.setName(TestConstants.ACCOUNT_NAME);
        accountWorkflowDTO.setClinicalWorkflow(List.of(TestConstants.ONE));
        accountWorkflowDTO.setCountryId(Constants.THREE);
        return accountWorkflowDTO;
    }

    public static List<AccountWorkflow> getAccountWorkFlows() {
        AccountWorkflow accountWorkflow = new AccountWorkflow();
        accountWorkflow.setWorkflow(Constants.HYPERTENSION);
        accountWorkflow.setId(TestConstants.ONE);
        AccountWorkflow secondAccountWorkflow = new AccountWorkflow();
        secondAccountWorkflow.setWorkflow(Constants.DIABETES);
        secondAccountWorkflow.setId(TestConstants.TWO);
        List<AccountWorkflow> accountWorkflows = new ArrayList<AccountWorkflow>();
        accountWorkflows.add(accountWorkflow);
        accountWorkflows.add(secondAccountWorkflow);
        return accountWorkflows;
    }

    public static CountryDTO getCountryDto() {
        CountryDTO countryDTO = new CountryDTO();
        countryDTO.setCountryCode(TestConstants.COUNTRY_CODE_VALUE);
        return countryDTO;
    }

    public static RegionCustomization getRegionCustomization() {
        RegionCustomization regionCustomization = new RegionCustomization();
        regionCustomization.setCountryId(TestConstants.ONE);
        regionCustomization.setFormInput(TestConstants.FORM_INPUT);
        regionCustomization.setType(Constants.SCREENING);
        regionCustomization.setCategory(Constants.CONSENT_FORM);
        regionCustomization.setTenantId(TestConstants.ONE);
        return regionCustomization;
    }

    public static RegionCustomizationDTO getRegionCustomizationDTO() {
        RegionCustomizationDTO regionCustomizationDTO = new RegionCustomizationDTO();
        regionCustomizationDTO.setCountryId(TestConstants.ONE);
        regionCustomizationDTO.setFormInput(TestConstants.FORM_INPUT);
        regionCustomizationDTO.setType(Constants.SCREENING);
        regionCustomizationDTO.setCategory(Constants.CONSENT_FORM);
        regionCustomizationDTO.setTenantId(TestConstants.ONE);
        return regionCustomizationDTO;
    }

    public static CustomizationRequestDTO getCustomizationRequestDTO() {
        CustomizationRequestDTO customizationRequestDTO = new CustomizationRequestDTO();
        customizationRequestDTO.setCountryId(TestConstants.ONE);
        customizationRequestDTO.setType(Constants.SCREENING);
        customizationRequestDTO.setCategory(Constants.CONSENT_FORM);
        customizationRequestDTO.setAccountId(TestConstants.ONE);
        customizationRequestDTO.setTenantId(TestConstants.ONE);
        return customizationRequestDTO;
    }

    public static Organization getOrganization() {
        Organization organization = new Organization();
        organization.setId(TestConstants.ONE);
        organization.setParentOrganizationId(TestConstants.ONE);
        organization.setFormDataId(TestConstants.ONE);
        return organization;
    }

    public static AccountCustomization getAccountCustomization() {
        AccountCustomization accountCustomization = new AccountCustomization();
        accountCustomization.setId(TestConstants.ONE);
        accountCustomization.setType(Constants.TYPE);
        return accountCustomization;
    }

    public static AccountCustomizationDTO getAccountCustomizationDto() {
        AccountCustomizationDTO accountCustomizationDTO = new AccountCustomizationDTO();
        accountCustomizationDTO.setId(TestConstants.ONE);
        accountCustomizationDTO.setType(Constants.TYPE);
        return accountCustomizationDTO;
    }

    public static List<AccountCustomization> getAccountCustomizations() {
        AccountCustomization accountCustomization = getAccountCustomization();
        accountCustomization.setId(TestConstants.ONE);
        accountCustomization.setClinicalWorkflowId(TestConstants.TWO);
        AccountCustomization secondAccountCustomization = getAccountCustomization();
        secondAccountCustomization.setId(TestConstants.TWO);
        secondAccountCustomization.setClinicalWorkflowId(TestConstants.TWO);
        List<AccountCustomization> accountCustomizations = new ArrayList<>();
        accountCustomizations.add(accountCustomization);
        accountCustomizations.add(secondAccountCustomization);
        return accountCustomizations;
    }

    public static AccountWorkflow getAccountWorkflow() {
        AccountWorkflow accountWorkflow = new AccountWorkflow();
        accountWorkflow.setName(Constants.HYPERTENSION);
        return accountWorkflow;
    }

    public static AccountWorkflowDTO getAccountWorkflowDTO() {
        AccountWorkflowDTO accountWorkflowDTO = new AccountWorkflowDTO();
        accountWorkflowDTO.setName(Constants.HYPERTENSION);
        return accountWorkflowDTO;
    }

    public static List<AccountWorkflow> getAccountWorkflows() {
        AccountWorkflow accountWorkflow = new AccountWorkflow();
        AccountWorkflow secondAccountWorkflow = new AccountWorkflow();
        accountWorkflow.setId(TestConstants.ONE);
        secondAccountWorkflow.setId(TestConstants.TWO);
        return List.of(accountWorkflow, secondAccountWorkflow);
    }

    public static AccountDetailsDTO getAccountDetailsDTO() {
        AccountDetailsDTO accountDetailsDTO = new AccountDetailsDTO();
        accountDetailsDTO.setCountryCode(TestConstants.COUNTRY_CODE_VALUE);
        return accountDetailsDTO;
    }
}
