package com.mdtlabs.coreplatform.spiceadminservice.account.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import static com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider.getAccounts;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.spiceadminservice.account.service.AccountService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AccountControllerTest {

    @InjectMocks
    private AccountController accountController;

    @Mock
    private AccountService accountService;

    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private void validate() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @ParameterizedTest
    @MethodSource("getAccountWorkflowData")
    public void validateAccountWorkflowDTO(String accountName, Long countryId,
                                    List<Long> clinicalWorkflows, int violationSize) {
        validate();
        AccountWorkflowDTO accountWorkflowDTO = new AccountWorkflowDTO();
        accountWorkflowDTO.setName(accountName);
        accountWorkflowDTO.setCountryId(countryId);
        accountWorkflowDTO.setClinicalWorkflow(clinicalWorkflows);
        Set<ConstraintViolation<AccountWorkflowDTO>> violations = validator.validate(accountWorkflowDTO);
        assertThat(violations).hasSize(violationSize);
    }

    private static Stream<Arguments> getAccountWorkflowData() {
        return Stream.of(
                Arguments.of("testAccount", 1L, List.of(1L, 2L), 0),
                Arguments.of("testAccount", null, null, 2),
                Arguments.of(null, 1L, List.of(1L, 2L), 1),
                Arguments.of(null, null, null, 3),
                Arguments.of(null, 1L, null, 2),
                Arguments.of(null, 1L, List.of(""), 1)
        );
    }

    @Test
    public void testCreateAccount() {
        Account account = new Account();
        account.setName("testAccount");
        AccountWorkflowDTO accountWorkflowDTO = new AccountWorkflowDTO();
        accountWorkflowDTO.setName("testAccount");
        when(accountService.createAccount(accountWorkflowDTO)).thenReturn(account);
        Account actualAccount = accountController.addAccount(accountWorkflowDTO);
        assertNotNull(actualAccount);
        assertEquals(account, actualAccount);
    }

    @Test
    public void testUpdateAccount() {
        Account account = new Account();
        account.setName("testAccount");
        AccountWorkflowDTO accountWorkflowDTO = new AccountWorkflowDTO();
        accountWorkflowDTO.setName("testAccount");
        when(accountService.updateAccount(accountWorkflowDTO)).thenReturn(account);
        SuccessResponse<Account> actualAccount = accountController.updateAccount(accountWorkflowDTO);
        assertNotNull(actualAccount);
        assertEquals(HttpStatus.OK, actualAccount.getStatusCode());
    }

    @Test
    public void testActivateAccountById() {
        RequestDTO requestDTO = TestDataProvider.getRequestDto(true, 1L);
        when(accountService.activateOrDeactivateAccount(requestDTO)).thenReturn(true);
        SuccessResponse account = accountController.activateAccountById(1);
        assertEquals(accountService.activateOrDeactivateAccount(requestDTO).booleanValue(),true);
        assertNotNull(account);
        assertEquals(HttpStatus.OK, account.getStatusCode());
    }

    @Test
    public void testDeactivateAccountById() {
        RequestDTO requestDTO = TestDataProvider.getRequestDto(false, 1L);
        when(accountService.activateOrDeactivateAccount(requestDTO)).thenReturn(true);
        SuccessResponse account = accountController.deactivateAccountById(1L, requestDTO);
        assertNotNull(account);
        assertEquals(HttpStatus.OK, account.getStatusCode());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testGetDeactivatedAccounts(String searchTerm, int skip, int limit, int httpCode) {
        List<Account> accounts = getAccounts();
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);
        when(accountService.getDeactivatedAccounts(searchRequestDTO)).thenReturn(accounts);
        SuccessResponse successResponse = accountController.getDeactivatedAccounts(searchRequestDTO);
        assertNotNull(successResponse);
        assertEquals(httpCode, successResponse.getStatusCodeValue());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testEmptyAccounts(String searchTerm, int skip, int limit, int httpCode) {
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);
        RequestDTO requestDTO = TestDataProvider.getRequestDtoForPagination(searchTerm, skip, limit);
        when(accountService.getDeactivatedAccounts(searchRequestDTO)).thenReturn(Collections.emptyList());
        when(accountService.getAccounts(searchRequestDTO)).thenReturn(Map.of(Constants.DATA, Collections.emptyList()));
        when(accountService.getAccountList(requestDTO)).thenReturn(Map.of(Constants.DATA, Collections.emptyList()));
        SuccessResponse<List<Account>> actualAccounts = accountController.getDeactivatedAccounts(searchRequestDTO);
        SuccessResponse<List<AccountDTO>> actualAccountDTOs = accountController.getAccounts(searchRequestDTO);
        SuccessResponse<List<Account>> actualAccountsList = accountController.getAccountList(requestDTO);
        assertNotNull(actualAccountDTOs);
        assertNotNull(actualAccounts);
        assertNotNull(actualAccountsList);
        assertEquals(httpCode, actualAccounts.getStatusCodeValue());
        assertEquals(httpCode, actualAccountDTOs.getStatusCodeValue());
        assertEquals(httpCode, actualAccountsList.getStatusCodeValue());
    }

    @Test
    public void testGetAccount() {
        Account account = TestDataProvider.getAccount( "account1");
        account.setId(1L);
        when(accountService.getAccountById(1L)).thenReturn(account);
        Account actualAccount = accountController.getAccount(1L);
        assertEquals(1L, actualAccount.getId());
    }

    @Test
    public void testClearApiPermissions() {
        doNothing().when(accountService).clearApiPermissions();

    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testGetAccountList(String searchTerm, int skip, int limit, int httpCode) {
        RequestDTO requestDTO = TestDataProvider.getRequestDtoForPagination(searchTerm, skip, limit);
        when(accountService.getAccountList(requestDTO)).thenReturn(Map.of(Constants.COUNT, 2, Constants.DATA, getAccounts()));
        SuccessResponse<List<Account>> successResponse = accountController.getAccountList(requestDTO);
        assertNotNull(successResponse);
        assertEquals(httpCode, successResponse.getStatusCodeValue());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testGetAccounts(String searchTerm, int skip, int limit, int httpCode) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);
        when(accountService.getAccounts(searchRequestDTO)).thenReturn(Map.of(Constants.COUNT, 2, Constants.DATA, TestDataProvider.getAccounts()));
        SuccessResponse<List<AccountDTO>> successResponse = accountController.getAccounts(searchRequestDTO);
        assertNotNull(successResponse);
        assertEquals(httpCode, successResponse.getStatusCodeValue());
    }

    public static Stream<Arguments> provideSearchRequestDTOs() {
        return Stream.of(
                Arguments.of("", 0, 10, 200),
                Arguments.of("", 0, 1, 200),
                Arguments.of(null, 0, 10, 200)
        );
    }

    @ParameterizedTest
    @MethodSource("userData")
    public void validateUser(String firstName, String lastName, String phoneNumber, String username,
                             Timezone timeZone, int violationSize) {
        validate();
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhoneNumber(phoneNumber);
        user.setUsername(username);
        user.setTimezone(timeZone);
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertThat(violations.size()).isEqualTo(violationSize);
    }

    private static Stream<Arguments> userData() {
        Timezone timezone = new Timezone();
        timezone.setId(1L);
        return Stream.of(
                Arguments.of("user first name", "user last name", "987654321", "user@gmail.com",
                        timezone, 0),
                Arguments.of("user first name", "", "987654321", null, timezone, 2),
                Arguments.of(null, null, "987654321", "", new Timezone(), 3),
                Arguments.of("", "", "", "", timezone, 4),
                Arguments.of(null, null, null, null, new Timezone(), 4)
        );
    }

    @Test
    public void testAddAccountAdmin() {
        User user = TestDataProvider.getUser("test user");
        when(accountService.createAccountAdmin(user)).thenReturn(user);
        SuccessResponse<User> createdUser = accountController.addAccountAdmin(user);
        assertNotNull(createdUser);
        assertEquals(HttpStatus.CREATED, createdUser.getStatusCode());
    }

    @Test
    public void testUpdateAccountAdmin() {
        User user = TestDataProvider.getUser("test user");
        user.setPhoneNumber("987654322");
        when(accountService.updateAccountAdmin(user)).thenReturn(user);
        SuccessResponse<User> successResponse = accountController.updateAccountAdmin(user);
        assertNotNull(successResponse);
        assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    public void testDeleteAccountAdmin() {
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO(1L, 1L);
        when(accountService.deleteAccountAdmin(commonRequestDTO)).thenReturn(true);
        SuccessResponse<User> successResponse = accountController.deleteAccountAdmin(commonRequestDTO);
        assertNotNull(successResponse);
        assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    public void testGetAccountDetails() {
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO(1L, 1L);
        AccountDetailsDTO accountDetailsDTO = new AccountDetailsDTO();
        accountDetailsDTO.setCountryCode("country code");
        when(accountService.getAccountDetails(commonRequestDTO)).thenReturn(accountDetailsDTO);
        SuccessResponse<AccountDetailsDTO> successResponse =  accountController.getAccountDetails(commonRequestDTO);
        assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }
}
