package com.mdtlabs.coreplatform.spiceadminservice.account.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.common.reflect.TypeToken;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.modelmapper.internal.InheritingConfiguration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.mdtlabs.coreplatform.AuthenticationFilter;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.spiceadminservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceadminservice.account.repository.AccountRepository;
import com.mdtlabs.coreplatform.spiceadminservice.account.service.impl.AccountServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.AccountWorkflowService;
import com.mdtlabs.coreplatform.spiceadminservice.common.TestCommonMethods;
import com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service.OperatingUnitService;
import com.mdtlabs.coreplatform.spiceadminservice.site.service.SiteService;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AccountServiceTest {

    @InjectMocks
    private AccountServiceImpl accountService;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private OperatingUnitService operatingUnitService;

    @Mock
    private AuthenticationFilter authenticationFilter;

    @Mock
    private SiteService siteService;

    @Mock
    private AccountWorkflowService accountWorkflowService;

    @Mock
    private UserApiInterface userApiInterface;

    @Mock
    private ModelMapper modelMapper;

    @Test
    public void testCreateAccount() {
        //given
        AccountWorkflowDTO accountWorkflowDTO = TestDataProvider.getAccountworkFlowDto();
        accountWorkflowDTO.setClinicalWorkflow(List.of(1L, 2L));
        accountWorkflowDTO.setCustomizedWorkflow(List.of(1L, 2L));
        List<AccountWorkflow> accountWorkflows = TestDataProvider.getAccountWorkFlows();
        Account account = TestDataProvider.getAccount("testWorkFlow");
        List<Long> workflowIds = List.of(1L, 2L);

        //when
        when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        when(modelMapper.map(accountWorkflowDTO, Account.class)).thenReturn(account);
        when(accountWorkflowService.getAccountWorkflowsByIds(workflowIds)).thenReturn(accountWorkflows);
        when(accountRepository.save(account)).thenReturn(account);

        //then
        Account actualAccount = accountService.createAccount(accountWorkflowDTO);

        assertNotNull(actualAccount);
        assertEquals(accountWorkflowDTO.getName(), actualAccount.getName());
    }

    @Test
    public void testUpdateAccount() {
        AccountWorkflowDTO accountWorkflowDTO = TestDataProvider.getAccountworkFlowDto();
        accountWorkflowDTO.setId(1L);
        accountWorkflowDTO.setTenantId(1L);
        accountWorkflowDTO.setClinicalWorkflow(List.of(1L, 2L));
        accountWorkflowDTO.setCustomizedWorkflow(List.of(1L, 2L));
        Account account = TestDataProvider.getAccount("test");

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(accountWorkflowDTO.getTenantId());
        organization.setName(accountWorkflowDTO.getName());
        List<AccountWorkflow> accountWorkflows = TestDataProvider.getAccountWorkFlows();
        List<Long> workflowIds = List.of(1L, 2L);

        TestCommonMethods.init();
        TestCommonMethods.getStaticMock();
        when(accountRepository.findByIdAndIsDeleted(accountWorkflowDTO.getId(), false)).thenReturn(account);
        when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        when(modelMapper.map(accountWorkflowDTO, Account.class)).thenReturn(account);
        when(accountWorkflowService.getAccountWorkflowsByIds(workflowIds)).thenReturn(accountWorkflows);
        when(userApiInterface.updateOrganization("BearerTest", 1L, organization)).thenReturn(organization);
        when(accountRepository.save(account)).thenReturn(account);

        Account actualAccount = accountService.updateAccount(accountWorkflowDTO);
        TestCommonMethods.cleanUp();
        assertEquals(account.getId(), actualAccount.getId());
    }

    @Test
    public void testGetAccountById() {
        Account account = TestDataProvider.getAccount("Test account");
        account.setId(1L);
        when(accountRepository.findByIdAndIsActiveAndIsDeleted(1L, true, false)).thenReturn(account);
        Account actualAccount = accountService.getAccountById(1L);
        assertEquals(account.getId(), actualAccount.getId());
    }
//    @Mock
//    AccountServiceImpl accountServiceImpl;
//    @Test
//    public void testClearApiPermissions() {
//        doNothing().when(accountServiceImpl).clearApiPermissions();
//    }

    @Mock
    public Map<String, Map<String, List<String>>> apiPermissionMap = new HashMap<>();
    public Map<String, Map<String, List<String>>> apiPermissionMap1 = Map.of("1", Map.of("1", List.of("1")));

//      @Test
//      public void testClearApiPermissions1() {
//         // System.out.println(apiPermissionMap.isEmpty());
//          when(authenticationFilter.apiPermissionMap).thenReturn(apiPermissionMap);
//         // doNothing().when(accountService).clearApiPermissions();
//          verify(accountService, atLeastOnce()).clearApiPermissions();
//    }

    @Test
    public void testGetAccountDetails() {
        List<User> users = List.of(TestDataProvider.getUser("test user"));
        List<AccountWorkflow> accountWorkflows = TestDataProvider.getAccountWorkFlows();
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO(1L, 1L);
        CountryDTO countryDTO = TestDataProvider.getCountryDto();
        Account account = TestDataProvider.getAccount("Test");
        account.setTenantId(1L);
        account.setCountry(modelMapper.map(countryDTO, Country.class));
        account.setClinicalWorkflows(accountWorkflows);
        account.setCustomizedWorkflows(accountWorkflows);

        TestCommonMethods.init();
        TestCommonMethods.getStaticMock();
        when(accountRepository.findByIdAndTenantIdAndIsActiveAndIsDeleted(commonRequestDTO.getId(),
                commonRequestDTO.getTenantId(), true, false)).thenReturn(account);
        when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        when(modelMapper.map(account, AccountDetailsDTO.class)).thenReturn(new AccountDetailsDTO());
        when(userApiInterface.getUsersByTenantIds("BearerTest", 1L, List.of(account.getTenantId())))
                .thenReturn(users);
        when(modelMapper.map(users, new TypeToken<List<UserOrganizationDTO>>() {
        }.getType()))
                .thenReturn(List.of(countryDTO));
        when(modelMapper.map(account.getCountry(), CountryDTO.class)).thenReturn(countryDTO);
        AccountDetailsDTO accountDetailsDTO = accountService.getAccountDetails(commonRequestDTO);
        TestCommonMethods.cleanUp();
        assertEquals(accountWorkflows, accountDetailsDTO.getCustomizedWorkflow());
    }

    @Test
    public void testGetDeactivatedAccounts() {
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto("a", 0, 10);
        searchRequestDTO.setIsPaginated(true);
        String formattedSearchTerm = searchRequestDTO.getSearchTerm().replaceAll("[^a-zA-Z0-9]*", "");
        Page<Account> pages = new PageImpl<>(TestDataProvider.getAccounts());
        Pageable pageable = PageRequest.of(0, 10,
                (Constants.BOOLEAN_FALSE ? Sort.by(Constants.UPDATED_AT).ascending() : Sort.by(Constants.UPDATED_AT)
                        .descending()));
        when(accountRepository.getDeactivatedAccountsWithPagination(formattedSearchTerm, pageable)).thenReturn(pages);
        List<Account> accounts = accountService.getDeactivatedAccounts(searchRequestDTO).stream().toList();
        assertEquals(2, accounts.size());
    }

    @Test
    public void testGetAccountList() {
        RequestDTO requestDTO = TestDataProvider.getRequestDtoForPagination("", 0, 10);
        requestDTO.setTenantId(1L);
        Organization organization = TestDataProvider.getOrganization();
        ResponseEntity<Organization> expectedOrganization = new ResponseEntity<>(organization, HttpStatus.OK);
        Page<Account> pages = new PageImpl<>(TestDataProvider.getAccounts());
        Pageable pageable = PageRequest.of(0, 10);
        TestCommonMethods.init();
        TestCommonMethods.getStaticMock();
        when(userApiInterface.getOrganizationById("BearerTest",
                1L, 1L)).thenReturn(expectedOrganization);
        when(accountRepository.findAccountList("", 1L, pageable)).thenReturn(pages);
        when(siteService.getSiteCounts(null, null, Constants.BOOLEAN_TRUE)).thenReturn(List.of(Map.of("1", 1, "2", 1)));
        when(operatingUnitService.getOUCounts(null, Constants.BOOLEAN_TRUE)).thenReturn((List.of(Map.of("1", 1, "2", 1))));
        Map<String, Object> accounts = accountService.getAccountList(requestDTO);
        TestCommonMethods.cleanUp();
        assertEquals(2, accounts.size());
    }

    @Test
    public void testCreateAccountAdmin() {
        User user = TestDataProvider.getUser("test user");
        user.setFirstName("test");
        user.setTenantId(1L);
        ResponseEntity<User> userResponseEntity = new ResponseEntity<>(user, HttpStatus.OK);
        TestCommonMethods.init();
        TestCommonMethods.getStaticMock();
        when(userApiInterface.addAdminUser("BearerTest", 1L, user)).thenReturn(userResponseEntity);
        User actualUser = accountService.createAccountAdmin(user);
        Role role = new Role();
        role.setName(Constants.ROLE_ACCOUNT_ADMIN);
        user.setRoles(Set.of(role));
        assertEquals(user.getRoles(), actualUser.getRoles());
        TestCommonMethods.cleanUp();
    }

    @Test
    public void testUpdateAccountAdmin() {
        User user = TestDataProvider.getUser("test user");
        user.setTenantId(1L);
        ResponseEntity<User> userResponseEntity = new ResponseEntity<>(user, HttpStatus.OK);
        TestCommonMethods.init();
        TestCommonMethods.getStaticMock();
        when(userApiInterface.updateAdminUser("BearerTest", 1L, user)).thenReturn(userResponseEntity);
        User actualUser = accountService.updateAccountAdmin(user);
        TestCommonMethods.cleanUp();
        assertEquals(user.getUsername(), actualUser.getUsername());
    }

    @Test
    public void testDeleteAccountAdmin() {
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO(1L, 1L);
        ResponseEntity<Boolean> booleanResponseEntity = new ResponseEntity<>(Boolean.TRUE, HttpStatus.OK);
        TestCommonMethods.init();
        TestCommonMethods.getStaticMock();
        when(userApiInterface.deleteAdminUser("BearerTest", 1L, commonRequestDTO)).thenReturn(booleanResponseEntity);
        Boolean isDeleted = accountService.deleteAccountAdmin(commonRequestDTO);
        TestCommonMethods.cleanUp();
        assertTrue(isDeleted);
    }

    @Test
    public void testGetAccounts() {
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto("a", 0, 10);
        searchRequestDTO.setTenantId(1L);
        Organization organization = TestDataProvider.getOrganization();
        ResponseEntity<Organization> expectedOrganization = new ResponseEntity<>(organization, HttpStatus.OK);
        Page<Account> pages = new PageImpl<>(TestDataProvider.getAccounts());
        List<AccountDTO> accountDTOs = pages.stream().map(page -> modelMapper.map(page, AccountDTO.class)).collect(Collectors.toList());
        Pageable pageable = PageRequest.of(0, 10,
                (Constants.BOOLEAN_FALSE ? Sort.by(Constants.UPDATED_AT).ascending() : Sort.by(Constants.UPDATED_AT)
                        .descending()));
        TestCommonMethods.init();
        TestCommonMethods.getStaticMock();
        when(userApiInterface.getOrganizationById("BearerTest", 1L, 1L)).thenReturn(expectedOrganization);
        when(accountRepository.getAccounts(searchRequestDTO.getSearchTerm(), 1L, pageable)).thenReturn(pages);
        when(modelMapper.map(pages.stream().toList(), new TypeToken<List<AccountDTO>>() {
        }.getType()))
                .thenReturn(List.of(accountDTOs));
        Map<String, Object> accounts = accountService.getAccounts(searchRequestDTO);
        TestCommonMethods.cleanUp();
        assertEquals(2, accounts.size());
    }

    @Test
    public void testGetCountByCountryId() {
        when(accountRepository.getCountByCountryId(1L)).thenReturn(1);
        int count = accountService.getCountByCountryId(1L);
        assertEquals(1L, count);
    }

    @Test
    public void testActivateOrDeactivateAccounts() {
        List<Long> countryIds = List.of(1L, 2L);
        boolean isActive = true;
        List<Account> accounts = TestDataProvider.getAccounts();
        when(accountRepository.findAccountByCountryIdAndIsActive(countryIds, !isActive)).thenReturn(accounts);
        when(accountRepository.saveAll(accounts)).thenReturn(accounts);
        List<Long> activatedOrDeactivatedAccounts = accountService.activateOrDeactivateAccounts(countryIds, isActive);
        assertTrue(activatedOrDeactivatedAccounts.contains(3L));
    }

    @Test
    public void testActivateOrDeactivateAccount() {
        Account account = TestDataProvider.getAccount("Test");
        account.setReason("Test Reason");
        account.setStatus("Test status");
        account.setId(1L);
        RequestDTO requestDTO = TestDataProvider.getRequestDto(true, 1);
        requestDTO.setReason("Test status");
        requestDTO.setStatus("Test Reason");
        ResponseEntity<Boolean> booleanResponseEntity = new ResponseEntity<>(Boolean.TRUE, HttpStatus.OK);
        TestCommonMethods.init();
        TestCommonMethods.getStaticMock();

        when(accountRepository.findByTenantIdAndIsDeletedFalseAndIsActive(requestDTO.getTenantId(),
                !requestDTO.getIsActive())).thenReturn(account);
        when(accountRepository.save(account)).thenReturn(account);
        when(operatingUnitService.activateOrDeactivateOUs(null, account.getId(), account.isActive()))
                .thenReturn(List.of(1L, 2L, 3L));
        when(siteService.activateOrDeactivateSites(null, account.getId(), null,
                account.isActive())).thenReturn(List.of(1L, 2L, 3L));
        when(userApiInterface.activateOrDeactivateOrg("BearerTest", 1L, List.of(1L, 2L, 3L),
                requestDTO.getIsActive())).thenReturn(true);
        when(userApiInterface.activateOrDeactivateUser("BearerTest", 1L, List.of(1L, 2L, 3L),
                requestDTO.getIsActive())).thenReturn(booleanResponseEntity);
        Boolean isActivatedOrDeactivated = accountService.activateOrDeactivateAccount(requestDTO);
        TestCommonMethods.cleanUp();
        assertEquals(true, isActivatedOrDeactivated);
    }

//    @Test
//    public void checkNull() {
//        AccountWorkflowDTO accountWorkflowDTO = null;
//        Exception exception = assertThrows(BadRequestException.class, () -> Objects.isNull(accountWorkflowDTO));
//        assertTrue(exception.getMessage().contentEquals("a"));
//    }
}
