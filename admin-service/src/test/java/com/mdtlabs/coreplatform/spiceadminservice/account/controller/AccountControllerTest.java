package com.mdtlabs.coreplatform.spiceadminservice.account.controller;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.spiceadminservice.account.service.AccountService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestConstants;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <p>
 *   This class has the test methods for Account controller.
 * </p>
 *
 * @author Divya S
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AccountControllerTest {

    @InjectMocks
    private AccountController accountController;

    @Mock
    private AccountService accountService;

    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @MethodSource("getAccountWorkflowData")
    public void validateAccountWorkflowDTO(String accountName, Long countryId, List<Long> clinicalWorkflows,
                                           List<Long> customizedWorkflows, int violationSize) {
        validate();
        AccountWorkflowDTO accountWorkflowDTO = new AccountWorkflowDTO();
        accountWorkflowDTO.setName(accountName);
        accountWorkflowDTO.setCountryId(countryId);
        accountWorkflowDTO.setClinicalWorkflow(clinicalWorkflows);
        accountWorkflowDTO.setCustomizedWorkflow(customizedWorkflows);
        Set<ConstraintViolation<AccountWorkflowDTO>> violations = validator.validate(accountWorkflowDTO);
        assertThat(violations).hasSize(violationSize);
    }

    @Test
    public void testCreateAccount() {
        //given
        Account account = TestDataProvider.getAccount();
        AccountWorkflowDTO accountWorkflowDTO = TestDataProvider.getAccountworkFlowDto();

        //when
        when(accountService.createAccount(accountWorkflowDTO)).thenReturn(account);

        //then
        Account actualAccount = accountController.addAccount(accountWorkflowDTO);
        assertNotNull(actualAccount);
        assertEquals(account, actualAccount);
        assertEquals(TestConstants.ACCOUNT_NAME, actualAccount.getName());
    }

    @Test
    public void testUpdateAccount() {
        //given
        Account account = TestDataProvider.getAccount();
        AccountWorkflowDTO accountWorkflowDTO = TestDataProvider.getAccountworkFlowDto();

        //when
        when(accountService.updateAccount(accountWorkflowDTO)).thenReturn(account);

        //then
        SuccessResponse<Account> actualAccount = accountController.updateAccount(accountWorkflowDTO);
        assertNotNull(actualAccount);
        assertEquals(HttpStatus.OK, actualAccount.getStatusCode());
    }

    @Test
    public void testActivateAccountById() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto(true, 1L);

        //when
        when(accountService.activateOrDeactivateAccount(requestDTO)).thenReturn(true);

        //then
        
        requestDTO.setTenantId(1L);
        SuccessResponse account = accountController.activateAccountById(requestDTO);
        assertTrue(accountService.activateOrDeactivateAccount(requestDTO).booleanValue());
        assertNotNull(account);
        assertEquals(HttpStatus.OK, account.getStatusCode());
    }

    @Test
    public void testDeactivateAccountById() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto(false, 1L);

        //when
        when(accountService.activateOrDeactivateAccount(requestDTO)).thenReturn(true);

        //then
        requestDTO.setTenantId(1L);
        SuccessResponse account = accountController.deactivateAccountById(requestDTO);
        assertNotNull(account);
        assertEquals(HttpStatus.OK, account.getStatusCode());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testGetDeactivatedAccounts(String searchTerm, int skip, int limit, int httpCode) {
        //given
        ResponseListDTO responseListDTO = TestDataProvider.getResponseListDTO();
        responseListDTO.setData(TestDataProvider.getAccounts());
        responseListDTO.setTotalCount(TestConstants.TWO);
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);

        //when
        when(accountService.getDeactivatedAccounts(searchRequestDTO)).thenReturn(responseListDTO);

        //then
        SuccessResponse successResponse = accountController.getDeactivatedAccounts(searchRequestDTO);
        assertNotNull(successResponse);
        assertEquals(httpCode, successResponse.getStatusCodeValue());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testEmptyAccounts(String searchTerm, int skip, int limit, int httpCode) {
        //given
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);
        RequestDTO requestDTO = TestDataProvider.getRequestDtoForPagination(searchTerm, skip, limit);
        ResponseListDTO responseListDTO = TestDataProvider.getResponseListDTO();
        responseListDTO.setTotalCount(TestConstants.TWO);
        responseListDTO.setData(Collections.emptyList());

        //when
        when(accountService.getDeactivatedAccounts(searchRequestDTO)).thenReturn(responseListDTO);
        when(accountService.getAccounts(searchRequestDTO)).thenReturn(responseListDTO);
        when(accountService.getAccountList(requestDTO)).thenReturn(responseListDTO);

        //then
        SuccessResponse<List<AccountDTO>> actualAccounts = accountController.getDeactivatedAccounts(searchRequestDTO);
        SuccessResponse<List<AccountDTO>> actualAccountDTOs = accountController.getAccounts(searchRequestDTO);
        SuccessResponse<List<AccountListDTO>> actualAccountsList = accountController.getAccountList(requestDTO);
        assertNotNull(actualAccountDTOs);
        assertNotNull(actualAccounts);
        assertNotNull(actualAccountsList);
        assertEquals(httpCode, actualAccounts.getStatusCodeValue());
        assertEquals(httpCode, actualAccountDTOs.getStatusCodeValue());
        assertEquals(httpCode, actualAccountsList.getStatusCodeValue());
    }

    @Test
    public void testGetAccount() {
        //given
        Account account = TestDataProvider.getAccount();
        account.setId(TestConstants.ONE);

        //when
        when(accountService.getAccountById(TestConstants.ONE)).thenReturn(account);

        //then
        Account actualAccount = accountController.getAccount(TestConstants.ONE);
        assertNotNull(actualAccount);
        assertEquals(1L, actualAccount.getId());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testGetAccountList(String searchTerm, int skip, int limit, int httpCode) {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDtoForPagination(searchTerm, skip, limit);
        ResponseListDTO responseListDTO = TestDataProvider.getResponseListDTO();
        responseListDTO.setData(TestDataProvider.getAccounts());
        responseListDTO.setTotalCount(TestConstants.TWO);

        //when
        when(accountService.getAccountList(requestDTO)).thenReturn(responseListDTO);

        //then
        SuccessResponse<List<AccountListDTO>> successResponse = accountController.getAccountList(requestDTO);
        assertNotNull(successResponse);
        assertEquals(httpCode, successResponse.getStatusCodeValue());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L})
    public void testGetAccountsWithTotalCountNull(Long totalCount) {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDtoForPagination(Constants.EMPTY, Constants.ZERO, TestConstants.TEN);
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(Constants.EMPTY, Constants.ZERO, TestConstants.TEN);
        ResponseListDTO responseListDTO = TestDataProvider.getResponseListDTO();
        responseListDTO.setData(TestDataProvider.getAccounts());
        responseListDTO.setTotalCount(totalCount);

        //when
        when(accountService.getAccountList(requestDTO)).thenReturn(responseListDTO);
        when(accountService.getAccounts(searchRequestDTO)).thenReturn(responseListDTO);
        when(accountService.getDeactivatedAccounts(searchRequestDTO)).thenReturn(responseListDTO);

        //then
        SuccessResponse<List<AccountListDTO>> accountList = accountController.getAccountList(requestDTO);
        SuccessResponse<List<AccountDTO>> accounts = accountController.getAccounts(searchRequestDTO);
        SuccessResponse<List<AccountDTO>> deactivatedAccounts = accountController.getDeactivatedAccounts(searchRequestDTO);

        assertNotNull(deactivatedAccounts);
        assertEquals(HttpStatus.OK, deactivatedAccounts.getStatusCode());
        assertNotNull(accountList);
        assertEquals(HttpStatus.OK, accountList.getStatusCode());
        assertNotNull(accounts);
        assertEquals(HttpStatus.OK, accounts.getStatusCode());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testGetAccounts(String searchTerm, int skip, int limit, int httpCode) {
        //given
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);
        ResponseListDTO responseListDTO = TestDataProvider.getResponseListDTO();
        responseListDTO.setData(TestDataProvider.getAccounts());
        responseListDTO.setTotalCount(TestConstants.TWO);

        //when
        when(accountService.getAccounts(searchRequestDTO)).thenReturn(responseListDTO);

        //then
        SuccessResponse<List<AccountDTO>> successResponse = accountController.getAccounts(searchRequestDTO);
        assertNotNull(successResponse);
        assertEquals(httpCode, successResponse.getStatusCodeValue());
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

    @Test
    public void testAddAccountAdmin() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(accountService.createAccountAdmin(user)).thenReturn(user);

        //then
        SuccessResponse<User> createdUser = accountController.addAccountAdmin(user);
        assertNotNull(createdUser);
        assertEquals(HttpStatus.CREATED, createdUser.getStatusCode());
    }

    @Test
    public void testUpdateAccountAdmin() {
        //given
        User user = TestDataProvider.getUser();
        user.setPhoneNumber(TestConstants.PHONE_NUMBER);

        //when
        when(accountService.updateAccountAdmin(user)).thenReturn(user);

        //then
        SuccessResponse<User> successResponse = accountController.updateAccountAdmin(user);
        assertNotNull(successResponse);
        assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    public void testDeleteAccountAdmin() {
        //given
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO(TestConstants.ONE, TestConstants.ONE);

        //when
        when(accountService.deleteAccountAdmin(commonRequestDTO)).thenReturn(Boolean.TRUE);

        //then
        SuccessResponse<User> successResponse = accountController.deleteAccountAdmin(commonRequestDTO);
        assertNotNull(successResponse);
        assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    public void testGetAccountDetails() {
        //given
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO(TestConstants.ONE, TestConstants.ONE);
        AccountDetailsDTO accountDetailsDTO = TestDataProvider.getAccountDetailsDTO();

        //when
        when(accountService.getAccountDetails(commonRequestDTO)).thenReturn(accountDetailsDTO);

        //then
        SuccessResponse<AccountDetailsDTO> successResponse =  accountController.getAccountDetails(commonRequestDTO);
        assertNotNull(successResponse);
        assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    public void testClearApiPermissions() {
        doNothing().when(accountService).clearApiPermissions();
        accountController.clearApiPermissions();
        verify(accountService, atLeastOnce()).clearApiPermissions();
    }

    private void validate() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private static Stream<Arguments> getAccountWorkflowData() {
        return Stream.of(
                Arguments.of(TestConstants.ACCOUNT_NAME, TestConstants.ONE, List.of(TestConstants.ONE,
                        TestConstants.TWO), List.of(Constants.THREE, TestConstants.FOUR), 0),
                Arguments.of(TestConstants.ACCOUNT_NAME, null, null, null, 3),
                Arguments.of(null, TestConstants.ONE, List.of(TestConstants.ONE, TestConstants.TWO),
                        List.of(Constants.THREE, TestConstants.FOUR), Constants.ONE),
                Arguments.of(null, null, null, null, Constants.FOUR),
                Arguments.of(Constants.EMPTY, TestConstants.ONE, null, null, Constants.NUMBER_THREE),
                Arguments.of(Constants.SPACE, TestConstants.ONE,
                        List.of(Constants.EMPTY), null, Constants.TWO)
        );
    }

    private static Stream<Arguments> userData() {
        Timezone timezone = new Timezone();
        timezone.setId(TestConstants.ONE);
        return Stream.of(
                Arguments.of(TestConstants.USER_FIRST_NAME, TestConstants.USER_LAST_NAME,
                        TestConstants.PHONE_NUMBER, TestConstants.USER_NAME, timezone, Constants.ZERO),
                Arguments.of(TestConstants.USER_FIRST_NAME, Constants.EMPTY,
                        TestConstants.PHONE_NUMBER, null, timezone, Constants.TWO),
                Arguments.of(null, null, TestConstants.PHONE_NUMBER, Constants.EMPTY,
                        new Timezone(), Constants.NUMBER_THREE),
                Arguments.of(Constants.EMPTY, Constants.EMPTY,
                        Constants.EMPTY, Constants.EMPTY, timezone, Constants.FOUR),
                Arguments.of(null, null, null, null, new Timezone(), Constants.FOUR)
        );
    }

    public static Stream<Arguments> provideSearchRequestDTOs() {
        return Stream.of(
                Arguments.of(Constants.EMPTY, 0, 10, 200),
                Arguments.of(Constants.EMPTY, 0, 1, 200),
                Arguments.of(null, 0, 10, 200)
        );
    }
}
