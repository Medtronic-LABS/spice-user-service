package com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.AccountWorkflowService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class AccountWorkflowControllerTest {

    @Mock
    private AccountWorkflowService accountWorkflowService;

    @InjectMocks
    private AccountWorkflowController accountWorkflowController;

    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private void validate() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @ParameterizedTest
    @MethodSource("getAccountWorkflowData")
    public void validateAccountWorkflow(String name, Long countryId, List<String> viewScreens, int violationSize) {
        validate();
        AccountWorkflow accountWorkflow = new AccountWorkflow();
        accountWorkflow.setName(name);
        accountWorkflow.setCountryId(countryId);
        accountWorkflow.setViewScreens(viewScreens);
        Set<ConstraintViolation<AccountWorkflow>> violations = validator.validate(accountWorkflow);
        assertThat(violations).hasSize(violationSize);
    }

    private static Stream<Arguments> getAccountWorkflowData() {
        return Stream.of(
                Arguments.of("test", 1L, List.of("screening", "assessment"), 0),
                Arguments.of("", null, List.of(""), 2),
                Arguments.of("  ", 1L, List.of("screening"), 1),
                Arguments.of("test", null, List.of("  "), 1),
                Arguments.of(null, null, null, 3)
        );
    }

    @Test
    public void testAddAccountWorkflow() {
        AccountWorkflow accountWorkflow = TestDataProvider.getAccountWorkflow();
        when(accountWorkflowService.createAccountWorkflow(accountWorkflow)).thenReturn(accountWorkflow);
        SuccessResponse<AccountWorkflow> actualAccountWorkflow = accountWorkflowController.addAccountWorkflow(accountWorkflow);
        assertNotNull(actualAccountWorkflow);
        assertEquals(HttpStatus.CREATED, actualAccountWorkflow.getStatusCode());
    }
    public AccountWorkflow getAccountWorkFlowByRefId(@PathVariable(Constants.REF_ID) String refId) {
        return accountWorkflowService.getAccountWorkFlowByRefId(refId);
    }
    @Test
    public void testGetAccountWorkFlowByRefId() {
        AccountWorkflow accountWorkflow = TestDataProvider.getAccountWorkflow();
        when(accountWorkflowService.getAccountWorkFlowByRefId("physician1")).thenReturn(accountWorkflow);
        AccountWorkflow actualAccountWorkflow = accountWorkflowController.getAccountWorkFlowByRefId("physician1");
        assertNotNull(actualAccountWorkflow);
        assertEquals(accountWorkflow.getName(), actualAccountWorkflow.getName());
    }

    @Test
    public void testUpdateAccountWorkflow() {
        AccountWorkflow accountWorkflow = TestDataProvider.getAccountWorkflow();
        when(accountWorkflowService.updateAccountWorkflow(accountWorkflow)).thenReturn(accountWorkflow);
        SuccessResponse<AccountWorkflow> actualAccountWorkflow = accountWorkflowController.updateAccountWorkflow(accountWorkflow);
        assertNotNull(actualAccountWorkflow);
        assertEquals(HttpStatus.OK, actualAccountWorkflow.getStatusCode());
    }

    @Test
    public void testRemoveAccountWorkflowById() {
        when(accountWorkflowService.removeAccountWorkflowById(1)).thenReturn(true);
        SuccessResponse<AccountWorkflow> actualAccountWorkflow = accountWorkflowController.deleteAccountWorkflowById(1);
        assertNotNull(actualAccountWorkflow);
        assertEquals(HttpStatus.OK, actualAccountWorkflow.getStatusCode());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testGetAccountWorkflows(String searchTerm, int skip, int limit, int httpCode) {
        List<AccountWorkflow> accountWorkflows = TestDataProvider.getAccountWorkflows();
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);
        Map<String, Object> workflows = Map.of(Constants.COUNT, 2, Constants.DATA, accountWorkflows);
        when(accountWorkflowService.getAccountWorkflows(searchRequestDTO)).thenReturn(workflows);
        SuccessResponse<AccountWorkflow> actualAccountWorkflows = accountWorkflowController.getAccountWorkflows(searchRequestDTO);
        assertNotNull(actualAccountWorkflows);
        assertEquals(httpCode, actualAccountWorkflows.getStatusCodeValue());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testEmptyAccountWorkflows(String searchTerm, int skip, int limit, int httpCode) {
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);
        when(accountWorkflowService.getAccountWorkflows(searchRequestDTO)).thenReturn(Collections.EMPTY_MAP);
        SuccessResponse<AccountWorkflow> actualAccountWorkflows = accountWorkflowController.getAccountWorkflows(searchRequestDTO);
        assertNotNull(actualAccountWorkflows);
        assertEquals(HttpStatus.OK, actualAccountWorkflows.getStatusCode());
    }

    public static Stream<Arguments> provideSearchRequestDTOs() {
        return Stream.of(
                Arguments.of("", 0, 10, 200),
                Arguments.of("", 0, 1, 200),
                Arguments.of(null, 0, 10, 200)
        );
    }

    @Test
    public void testGetAllAccountWorkFlows() {
        List<AccountWorkflow> accountWorkflows = TestDataProvider.getAccountWorkFlows();
        when(accountWorkflowService.getAllAccountWorkFlows()).thenReturn(accountWorkflows);
        List<AccountWorkflow> actualAccountWorkflows = accountWorkflowController.getAllAccountWorkFlows();
        assertEquals(accountWorkflows.size(), actualAccountWorkflows.size());
    }
}
