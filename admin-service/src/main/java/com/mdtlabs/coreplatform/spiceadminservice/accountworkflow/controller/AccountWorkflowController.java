package com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.AccountWorkflowService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;

/**
 * <p>
 *   This controller class maintains CRUD operation for account workflow data.
 * </p>
 *
 * @author Jeyaharini T A created on Jun 30, 2022
 *
 */
@RestController
@RequestMapping("/clinical-workflow")
public class AccountWorkflowController {

    @Autowired
    private AccountWorkflowService accountWorkflowService;
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     *   This method is used to add an account workflow data.
     * </p>
     *
     * @param accountWorkflowDto {@link AccountWorkflow} AccountWorkflow entity
     * @return {@link SuccessResponse AccountWorkflow} AccountWorkflow entity
     */
    @UserTenantValidation
    @PostMapping("/create")
    public SuccessResponse<AccountWorkflow> addAccountWorkflow(@Valid @RequestBody AccountDetailsWorkflowDTO accountWorkflowDto) {
        return new SuccessResponse<>(SuccessCode.ACCOUNT_WORKFLOW_SAVE, HttpStatus.CREATED,
            accountWorkflowService.createAccountWorkflow(modelMapper.map(accountWorkflowDto, AccountWorkflow.class)).getName());
    }

    /**
     * <p>
     *   This method is used to retrieve account workflow details with the condition.
     * </p>
     *
     * @param searchRequestDto {@link SearchRequestDTO} Search request dto
     * @return {@link SuccessResponse AccountWorkflow} Account workflow entity
     */
    @PostMapping("/list")
    public SuccessResponse<AccountWorkflow> getAccountWorkflows(@RequestBody SearchRequestDTO searchRequestDto) {
        Map<String, Object> accountWorkFlowDetails = accountWorkflowService.getAccountWorkflows(searchRequestDto);
        List<AccountWorkflow> accountWorkflows = accountWorkFlowDetails.containsKey(Constants.DATA)
            ? (List<AccountWorkflow>) accountWorkFlowDetails.get(Constants.DATA) : new ArrayList<>();
        long totalAccountWorkflowCount = accountWorkFlowDetails.containsKey(Constants.COUNT)
            ? Long.parseLong(accountWorkFlowDetails.get(Constants.COUNT).toString()) : 0;
        return new SuccessResponse<AccountWorkflow>(SuccessCode.GET_ACCOUNT_WORKFLOW, accountWorkflows, 
        		totalAccountWorkflowCount, HttpStatus.OK);
    }

    /**
     * <p>
     *   Used to update an account workflow view screens.
     * </p>
     *
     * @param accountWorkflowDto {@link AccountWorkflow} Account workflow
     * @return {@link SuccessResponse AccountWorkflow} Account workflow Entity
     */
    @UserTenantValidation
    @PutMapping("/update")
    public SuccessResponse<AccountWorkflow> updateAccountWorkflow(@RequestBody AccountDetailsWorkflowDTO accountWorkflowDto) {
        return new SuccessResponse<>(SuccessCode.ACCOUNT_WORKFLOW_UPDATE, HttpStatus.OK,
            accountWorkflowService.updateAccountWorkflow(modelMapper.map(accountWorkflowDto, AccountWorkflow.class)).getName());
    }

    /**
     * <p>
     *    Gets workflow by ref id.
     * </p>
     *
     * @return {@link AccountWorkflow} AccountWorkflow entity
     */
    @GetMapping("/get-by-ref-id/{refId}")
	public AccountWorkflow getAccountWorkFlowByRefId(@PathVariable(Constants.REF_ID) String refId) {
		return accountWorkflowService.getAccountWorkFlowByRefId(refId);
	}
	
    /**
     * <p>
     *   Used to delete an account workflow by its id.
     * </p>
     *
     * @param id Workflow id
     * @return {@link SuccessResponse AccountWorkflow} AccountWorkflow entity
     */
    @UserTenantValidation
    @PutMapping("/remove")
    public SuccessResponse<AccountWorkflow> deleteAccountWorkflowById(@RequestBody CommonRequestDTO request) {
        accountWorkflowService.removeAccountWorkflowByIdAndTenantId(request.getId(), request.getTenantId());
        return new SuccessResponse<>(SuccessCode.ACCOUNT_WORKFLOW_DELETE, HttpStatus.OK);
    }

    /**
     * <p>
     *   Gets all workflows.
     * </p>
     *
     * @return {@link List} List of AccountWorkflows
     */
    @PostMapping("/get-all-workflows")
    public List<AccountWorkflow> getAllAccountWorkFlows() {
        return accountWorkflowService.getAllAccountWorkFlows();
    }
}
