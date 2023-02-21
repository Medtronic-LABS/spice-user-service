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

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.AccountWorkflowService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestConstants;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

/**
 * <p>
 *   This class has the test methods for Account workflow controller.
 * </p>
 *
 * @author Divya S
 */
@ExtendWith(MockitoExtension.class)
public class AccountWorkflowControllerTest {

    @InjectMocks
    private AccountWorkflowController accountWorkflowController;

    @Mock
    private AccountWorkflowService accountWorkflowService;

    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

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

    @Test
    public void testAddAccountWorkflow() {
        //given
        AccountWorkflow accountWorkflow = TestDataProvider.getAccountWorkflow();

        //when
        when(accountWorkflowService.createAccountWorkflow(accountWorkflow)).thenReturn(accountWorkflow);

        //then
        SuccessResponse<AccountWorkflow> actualAccountWorkflow = accountWorkflowController
                .addAccountWorkflow(accountWorkflow);
        assertNotNull(actualAccountWorkflow);
        assertEquals(HttpStatus.CREATED, actualAccountWorkflow.getStatusCode());
    }

    @Test
    public void testGetAccountWorkFlowByRefId() {
        //given
        AccountWorkflow accountWorkflow = TestDataProvider.getAccountWorkflow();

        //when
        when(accountWorkflowService.getAccountWorkFlowByRefId(TestConstants.PHYSICIAN_1)).thenReturn(accountWorkflow);

        //then
        AccountWorkflow actualAccountWorkflow = accountWorkflowController
                .getAccountWorkFlowByRefId(TestConstants.PHYSICIAN_1);
        assertNotNull(actualAccountWorkflow);
        assertEquals(accountWorkflow.getName(), actualAccountWorkflow.getName());
    }

    @Test
    public void testUpdateAccountWorkflow() {
        //given
        AccountWorkflow accountWorkflow = TestDataProvider.getAccountWorkflow();

        //when
        when(accountWorkflowService.updateAccountWorkflow(accountWorkflow)).thenReturn(accountWorkflow);

        //then
        SuccessResponse<AccountWorkflow> actualAccountWorkflow = accountWorkflowController
                .updateAccountWorkflow(accountWorkflow);
        assertNotNull(actualAccountWorkflow);
        assertEquals(HttpStatus.OK, actualAccountWorkflow.getStatusCode());
    }

    @Test
    public void testRemoveAccountWorkflowById() {
        //when
        when(accountWorkflowService.removeAccountWorkflowById(1l)).thenReturn(true);
        CommonRequestDTO request = TestDataProvider.getCommonRequestDTO(1l, 1l);
        //then
        SuccessResponse<AccountWorkflow> actualAccountWorkflow = accountWorkflowController.deleteAccountWorkflowById(request);
        assertNotNull(actualAccountWorkflow);
        assertEquals(HttpStatus.OK, actualAccountWorkflow.getStatusCode());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testGetAccountWorkflows(String searchTerm, int skip, int limit, HttpStatus httpStatus) {
        //given
        List<AccountWorkflow> accountWorkflows = TestDataProvider.getAccountWorkflows();
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);
        Map<String, Object> workflows = Map.of(Constants.COUNT, Constants.TWO, Constants.DATA, accountWorkflows);

        //when
        when(accountWorkflowService.getAccountWorkflows(searchRequestDTO)).thenReturn(workflows);

        //then
        SuccessResponse<AccountWorkflow> actualAccountWorkflows = accountWorkflowController
                .getAccountWorkflows(searchRequestDTO);
        assertNotNull(actualAccountWorkflows);
        assertEquals(httpStatus, actualAccountWorkflows.getStatusCode());
    }

    @Test
    public void testGetAllAccountWorkFlows() {
        //given
        List<AccountWorkflow> accountWorkflows = TestDataProvider.getAccountWorkFlows();

        //when
        when(accountWorkflowService.getAllAccountWorkFlows()).thenReturn(accountWorkflows);

        //then
        List<AccountWorkflow> actualAccountWorkflows = accountWorkflowController.getAllAccountWorkFlows();
        assertEquals(accountWorkflows.size(), actualAccountWorkflows.size());
    }

    @ParameterizedTest
    @MethodSource("provideSearchRequestDTOs")
    public void testEmptyAccountWorkflows(String searchTerm, int skip, int limit, HttpStatus httpStatus) {
        //given
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto(searchTerm, skip, limit);

        //when
        when(accountWorkflowService.getAccountWorkflows(searchRequestDTO)).thenReturn(Collections.EMPTY_MAP);

        //then
        SuccessResponse<AccountWorkflow> actualAccountWorkflows = accountWorkflowController
                .getAccountWorkflows(searchRequestDTO);
        assertNotNull(actualAccountWorkflows);
        assertEquals(httpStatus, actualAccountWorkflows.getStatusCode());
    }

    private void validate() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private static Stream<Arguments> getAccountWorkflowData() {
        return Stream.of(
                Arguments.of(Constants.HYPERTENSION, TestConstants.ONE, List.of(Constants.SCREENING, Constants.ASSESSMENT), Constants.ZERO),
                Arguments.of(Constants.EMPTY, null, List.of(Constants.EMPTY), Constants.TWO),
                Arguments.of(Constants.SPACE, TestConstants.ONE, List.of(Constants.SCREENING), Constants.ONE),
                Arguments.of(Constants.DIABETES, null, List.of(Constants.SPACE), Constants.ONE),
                Arguments.of(null, null, null, Constants.NUMBER_THREE)
        );
    }

    public static Stream<Arguments> provideSearchRequestDTOs() {
        return Stream.of(
                Arguments.of(Constants.EMPTY, Constants.ZERO, TestConstants.TEN, HttpStatus.OK),
                Arguments.of(Constants.EMPTY, Constants.ZERO, Constants.ONE, HttpStatus.OK),
                Arguments.of(null, Constants.ZERO, TestConstants.TEN, HttpStatus.OK)
        );
    }
}
