package com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;

/**
 * <p>
 *   This interface maintains the CRUD operation for AccountWorkflow Entity.
 * </p>
 *
 * @author Jeyaharini T A
 *
 */
public interface AccountWorkflowService {

	/**
	 * <p>
	 *   This method is used to add a new account workflow.
	 * </p>
	 *
	 * @param accountWorkflow {@link AccountWorkflow} Account workflow entity
	 * @return {@link AccountWorkflow} AccountWorkflow entity
	 * @author Jeyaharini T A
	 */
	public AccountWorkflow createAccountWorkflow(AccountWorkflow accountWorkflow);

	/**
	 * <p>
	 *   This method is used to get the account workflow details based on country id
	 *   and name.
	 * </p>
	 *
	 * @param searchRequestDto {@link SearchRequestDTO} Search request dto
	 * @return {@link Map<String, Object>} List of AccountWorkflow entity
	 * @author Jeyaharini T A
	 */
	Map<String, Object> getAccountWorkflows(SearchRequestDTO searchRequestDto);

	/**
	 * <p>
	 *   This method is used to update the account workflow such as view screen.
	 * </p>
	 *
	 * @param accountWorkflow {@link AccountWorkflow} Account workflow entity
	 * @return {@link AccountWorkflow} AccountWorkflow entity
	 * @author Jeyaharini T A
	 */
	public AccountWorkflow updateAccountWorkflow(AccountWorkflow accountWorkflow);

	/**
	 * <p>
	 *   This method is used to delete the account workflow by updating isDeleted
	 *   column status.
	 * </p>
	 *
	 * @param id Workflow id
	 * @return boolean True or false
	 * @author Jeyaharini T A
	 */
	public boolean removeAccountWorkflowById(long id);

	/**
	 * <p>
	 *   This method is used to get list of account work flows.
	 * </p>
	 *
	 * @return {@link List<AccountWorkflow>} Account workflow list
	 */
	public List<AccountWorkflow> getAllAccountWorkFlows();

    /**
     * <p>
     *   Gets list of account workflows based on workflow Ids.
     * </p>
	 *
	 * @param workflowIds {@link List<Long>} List of workflow Ids.
     * @return {@link List<AccountWorkflow>} List of AccountWorkflow entity
     * @author Niraimathi S
     */
	public List<AccountWorkflow> getAccountWorkflowsByIds(List<Long> workflowIds);
	
	/**
	 * Gets a clinical workflow by refId.
	 * 
	 * @param refId
	 * @return AccountWorkflow entity
	 */
	public AccountWorkflow getAccountWorkFlowByRefId(String refId);
}

