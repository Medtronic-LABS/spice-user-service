package com.mdtlabs.coreplatform.spiceadminservice.account.controller;

import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.spiceadminservice.account.service.AccountService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import org.junit.Before;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class AccountControllerTest {

    @InjectMocks
    private AccountController accountController;

    @Mock
    private AccountService accountService;

    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Before
    public void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @ParameterizedTest
    @MethodSource("accountWorkflowData")
    public void validateAccountWorkflowDTO(String accountName, Long countryId,
                                    List<Long> clinicalWorkflows, int violationSize) {
        AccountWorkflowDTO accountWorkflowDTO = new AccountWorkflowDTO();
        accountWorkflowDTO.setName(accountName);
        accountWorkflowDTO.setCountryId(countryId);
        accountWorkflowDTO.setClinicalWorkflow(clinicalWorkflows);
        Set<ConstraintViolation<AccountWorkflowDTO>> violations = validator.validate(accountWorkflowDTO);
        assertThat(violations.size()).isEqualTo(violationSize);
    }

    public static Stream<Arguments> accountWorkflowData() {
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
}
