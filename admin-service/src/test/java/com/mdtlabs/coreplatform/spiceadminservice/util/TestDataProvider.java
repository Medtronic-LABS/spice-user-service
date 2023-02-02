package com.mdtlabs.coreplatform.spiceadminservice.util;

import java.util.ArrayList;
import java.util.List;

import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;

public class TestDataProvider {

    public static Account getAccount(String name) {
        Account account = new Account();
        account.setName(name);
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

    public static User getUser(String userName) {
        User user = new User();
        user.setUsername(userName);
        return user;
    }

    public static List<Account> getAccounts() {
        Account account = getAccount( "account1");
        account.setId(1L);
        account.setTenantId(3L);
        account.setCountry(new Country(1L));
        Account secondAccount = getAccount("account2");
        secondAccount.setId(2L);
        secondAccount.setTenantId(4L);
        account.setCountry(new Country(2L));
        return List.of(account, secondAccount);
    }

    public static AccountWorkflowDTO getAccountworkFlowDto() {
        AccountWorkflowDTO accountWorkflowDTO = new AccountWorkflowDTO();
        accountWorkflowDTO.setName("testWorkFlow");
        accountWorkflowDTO.setClinicalWorkflow(List.of(1L));
        accountWorkflowDTO.setCountryId(3L);
        return accountWorkflowDTO;
    }
    public static List<AccountWorkflow> getAccountWorkFlows() {
        AccountWorkflow accountWorkflow = new AccountWorkflow();
        accountWorkflow.setWorkflow("testWorkFlow");
        accountWorkflow.setId(1L);
        AccountWorkflow secondAccountWorkflow = new AccountWorkflow();
        secondAccountWorkflow.setWorkflow("testWorkFlow2");
        secondAccountWorkflow.setId(2L);
        List<AccountWorkflow> accountWorkflows = new ArrayList<AccountWorkflow>();
        accountWorkflows.add(accountWorkflow);
        accountWorkflows.add(secondAccountWorkflow);
        return accountWorkflows;
    }

    public static CountryDTO getCountryDto() {
        CountryDTO countryDTO = new CountryDTO();
        countryDTO.setCountryCode("abc");
        return countryDTO;
    }

    public static RegionCustomization getRegionCustomization() {
        RegionCustomization regionCustomization = new RegionCustomization();
        regionCustomization.setCountryId(1L);
        regionCustomization.setFormInput("form input");
        regionCustomization.setType("type");
        regionCustomization.setCategory("category");
        regionCustomization.setTenantId(1L);
        return regionCustomization;
    }

    public static CustomizationRequestDTO getCustomizationRequestDTO() {
        CustomizationRequestDTO customizationRequestDTO = new CustomizationRequestDTO();
        customizationRequestDTO.setCountryId(1L);
        customizationRequestDTO.setType("type");
        customizationRequestDTO.setCategory("category");
        customizationRequestDTO.setAccountId(1L);
        return customizationRequestDTO;
    }

    public static Organization getOrganization() {
        Organization organization = new Organization();
        organization.setId(1L);
        organization.setParentOrganizationId(1L);
        organization.setFormDataId(1L);
        return organization;
    }

    public static AccountCustomization getAccountCustomization() {
        AccountCustomization accountCustomization = new AccountCustomization();
        accountCustomization.setId(1L);
        accountCustomization.setType("type");
        return accountCustomization;
    }

    public static List<AccountCustomization> getAccountCustomizations() {
        AccountCustomization accountCustomization = getAccountCustomization();
        accountCustomization.setId(1L);
        AccountCustomization secondAccountCustomization = getAccountCustomization();
        secondAccountCustomization.setId(2L);
        List<AccountCustomization> accountCustomizations = new ArrayList<>();
        accountCustomizations.add(accountCustomization);
        accountCustomizations.add(secondAccountCustomization);
        return accountCustomizations;
    }

    public static AccountWorkflow getAccountWorkflow() {
        AccountWorkflow accountWorkflow = new AccountWorkflow();
        accountWorkflow.setName("workflow");
        return accountWorkflow;
    }

    public static List<AccountWorkflow> getAccountWorkflows() {
        AccountWorkflow accountWorkflow = new AccountWorkflow();
        AccountWorkflow secondAccountWorkflow = new AccountWorkflow();
        accountWorkflow.setId(1L);
        secondAccountWorkflow.setId(2L);
        return List.of(accountWorkflow, secondAccountWorkflow);
    }
}
