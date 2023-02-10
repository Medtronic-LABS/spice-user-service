package com.mdtlabs.coreplatform.spiceadminservice.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountCustomizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ProgramRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RegionCustomizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Program;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResultRange;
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
        accountWorkflow.setViewScreens(List.of(Constants.SCREENING, Constants.ASSESSMENT, Constants.ENROLLMENT));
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

    public static ProgramRequestDTO getProgramRequestDTO() {
        ProgramRequestDTO programRequestDTO = new ProgramRequestDTO();
        programRequestDTO.setTenantId(TestConstants.ONE);
        programRequestDTO.setName(TestConstants.PROGRAM_NAME);
        return programRequestDTO;
    }
    public static Program getProgram() {
        Program program = new Program();
        program.setName(TestConstants.PROGRAM_NAME);
        return program;
    }

    public static List<Program> getPrograms() {
        Program program = getProgram();
        program.setSites(Set.of(new Site(TestConstants.ONE)));
        Program secondProgram = getProgram();
        secondProgram.setName(TestConstants.PROGRAM_NAME);
        program.setSites(Set.of(new Site(TestConstants.TWO)));
        return List.of(program, secondProgram);
    }

    public static Site getSite() {
        Site site = new Site();
        site.setCountyId(TestConstants.ONE);
        return site;
    }

    public static Set<Site> getSites() {
        Site site = new Site(TestConstants.ONE);
        site.setName(TestConstants.SITE_NAME);
        Site secondSite = new Site(TestConstants.TWO);
        secondSite.setName(TestConstants.SECOND_SITE_NAME);
        return Set.of(site, secondSite);
    }

    public static LabTest getLabTest() {
        LabTest labTest = new LabTest();
        labTest.setName(TestConstants.LAB_TEST_NAME);
        labTest.setCountryId(TestConstants.ONE);
        return labTest;
    }

    public static List<LabTest> getLabTests() {
        LabTest labTest = TestDataProvider.getLabTest();
        labTest.setId(TestConstants.ONE);
        LabTest secondLabTest = TestDataProvider.getLabTest();
        secondLabTest.setId(TestConstants.TWO);
        secondLabTest.setName(TestConstants.SECOND_LAB_TEST_NAME);
        return List.of(labTest, secondLabTest);
    }

    public static LabTestResult getLabTestResult() {
        LabTestResult labTestResult = new LabTestResult();
        labTestResult.setId(TestConstants.ONE);
        labTestResult.setLabTestId(TestConstants.ONE);
        return labTestResult;
    }

    public static Set<LabTestResult> getLabTestResults() {
        LabTestResult labTestResult = TestDataProvider.getLabTestResult();
        labTestResult.setId(TestConstants.ONE);
        labTestResult.setName(TestConstants.LAB_TEST_RESULT_NAME);
        LabTestResult secondLabTestResult = TestDataProvider.getLabTestResult();
        secondLabTestResult.setId(TestConstants.TWO);
        secondLabTestResult.setName(TestConstants.SECOND_LAB_TEST_RESULT_NAME);
        return Set.of(labTestResult, secondLabTestResult);
    }

    public static LabTestResultRangeRequestDTO getLabTestResultRangeRequestDto() {
        LabTestResultRangeRequestDTO labTestResultRangeRequestDTO = new LabTestResultRangeRequestDTO();
        labTestResultRangeRequestDTO.setLabTestResultId(TestConstants.ONE);
        labTestResultRangeRequestDTO.setTenantId(TestConstants.ONE);
        labTestResultRangeRequestDTO.setLabTestResultRanges(getLabTestResultRangeRequestDTOS());
        return  labTestResultRangeRequestDTO;
    }

    public static List<LabTestResultRangeDTO> getLabTestResultRangeRequestDTOS() {
        List<LabTestResultRangeDTO> labTestResultRangeRequestDTOS = new ArrayList<>();
        labTestResultRangeRequestDTOS.add(getLabTestResultRangeDTO());
        return labTestResultRangeRequestDTOS;
    }

    public static LabTestResultRangeDTO getLabTestResultRangeDTO() {
        LabTestResultRangeDTO labTestResultRangeDTO = new LabTestResultRangeDTO();
        labTestResultRangeDTO.setId(TestConstants.ONE);
        return labTestResultRangeDTO;
    }

    public static List<LabTestResultRange> getLabTestResultRanges() {
        LabTestResultRange labTestResultRange = new LabTestResultRange();
        labTestResultRange.setId(TestConstants.ONE);
        LabTestResultRange secondLabTestResultRange = new LabTestResultRange();
        secondLabTestResultRange.setId(TestConstants.TWO);
        return List.of(labTestResultRange, secondLabTestResultRange);
    }

    public static List<LabTestResultRangeRequestDTO> getLabTestResultRangeRequestDTOs() {
        LabTestResultRangeRequestDTO labTestResultRangeRequestDTO = TestDataProvider.getLabTestResultRangeRequestDto();
        labTestResultRangeRequestDTO.setId(TestConstants.ONE);
        LabTestResultRangeRequestDTO secondLabTestResultRangeRequestDTO = TestDataProvider.getLabTestResultRangeRequestDto();
        secondLabTestResultRangeRequestDTO.setId(TestConstants.TWO);
        return List.of(labTestResultRangeRequestDTO, secondLabTestResultRangeRequestDTO);
    }

    public static Operatingunit getOperatingUnit() {
        Operatingunit operatingunit = new Operatingunit();
        return operatingunit;
    }

    public static OperatingUnitDetailsDTO getOperatingUnitDetailsDTO() {
        OperatingUnitDetailsDTO operatingUnitDetailsDTO = new OperatingUnitDetailsDTO();
        return operatingUnitDetailsDTO;
    }
}
