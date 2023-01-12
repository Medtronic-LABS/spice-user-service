package com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.repository.AccountWorkflowRepository;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.AccountWorkflowService;

/**
 * This is the service class which contains the business logic for manipulating
 * AccountWorkFlow entity.
 *
 * @author Jeyaharini T A
 */
@Service
public class AccountWorkflowServiceImpl implements AccountWorkflowService {

	@Autowired
	AccountWorkflowRepository accountWorkflowRepository;

	/**
	 * {@inheritDoc}
	 */
	public AccountWorkflow addAccountWorkflow(AccountWorkflow accountWorkflow) {
		if (Objects.isNull(accountWorkflow)) {
			throw new BadRequestException(12006);
		}
		boolean containsNullorEmpty = accountWorkflow.getViewScreens().stream()
				.anyMatch(screen -> (Objects.isNull(screen) || screen.isBlank()));
		if (containsNullorEmpty) {
			throw new BadRequestException(25007);
		}
        if (accountWorkflowRepository.existsByNameIgnoreCaseAndCountryId(accountWorkflow.getName(),
                accountWorkflow.getCountryId())) {
            throw new DataConflictException(25006);
        } 

		accountWorkflow.setWorkflow(accountWorkflow.getName().toLowerCase().replaceAll(" ", "_"));
		accountWorkflow.setModuleType(FieldConstants.CUSTOMIZED);

		return accountWorkflowRepository.save(accountWorkflow);
	}

	/**
	 * {@inheritDoc}
	 */
	public Map<String, Object> getAccountWorkflows(SearchRequestDTO searchRequestDto) {

        if (Objects.isNull(searchRequestDto.getCountryId()) || 0 == searchRequestDto.getCountryId()) {
            throw new DataNotAcceptableException(10001);
        }
		
        Map<String, Object> responseMap = new HashMap<>();
        Pageable pageable = Pagination.setPagination(searchRequestDto.getSkip(), searchRequestDto.getLimit(),
                "isDefault", false);

		String formattedSearchTerm = null;

		if (!Objects.isNull(searchRequestDto.getSearchTerm()) && 0 < searchRequestDto.getSearchTerm().length()) {
			formattedSearchTerm = searchRequestDto.getSearchTerm().replaceAll("[^a-zA-Z0-9]*", "");
		}
        Page<AccountWorkflow> accountWorkflows = accountWorkflowRepository
                .getAccountWorkflowsWithPagination(searchRequestDto.getCountryId(), formattedSearchTerm, pageable);
        int accounWorkflowCount = accountWorkflowRepository.getAccountWorkflowsCount(searchRequestDto.getCountryId(), formattedSearchTerm);
        responseMap.put(Constants.DATA, accountWorkflows.stream().collect(Collectors.toList()));
        responseMap.put(Constants.COUNT, accounWorkflowCount);
        return responseMap;
	}

	/**
	 * {@inheritDoc}
	 */
	public AccountWorkflow updateAccountWorkflow(AccountWorkflow accountWorkflow) {

		if (Objects.isNull(accountWorkflow)) {
			throw new BadRequestException(12006);
		}

		boolean containsNullorEmpty = accountWorkflow.getViewScreens().stream()
				.anyMatch(screen -> (Objects.isNull(screen) || screen.isBlank()));
		if (containsNullorEmpty) {
			throw new BadRequestException(25007);
		}

		AccountWorkflow existingAccountWorkflow = accountWorkflowRepository.findById(accountWorkflow.getId())
				.orElseThrow(() -> new DataNotFoundException(25008));
		existingAccountWorkflow.setViewScreens(accountWorkflow.getViewScreens());
		accountWorkflow = accountWorkflowRepository.save(existingAccountWorkflow);
		return accountWorkflow;
	}

	/**
	 * {@inheritDoc}
	 */
	public boolean removeAccountWorkflow(long id) {

		if (Objects.isNull(id)) {
			throw new DataNotAcceptableException(12006);
		}
		AccountWorkflow existingAccountWorkflow = accountWorkflowRepository.findById(id)
				.orElseThrow(() -> new DataNotFoundException(25008));
		existingAccountWorkflow.setDeleted(true);
		accountWorkflowRepository.save(existingAccountWorkflow);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	public List<AccountWorkflow> getAllAccountWorkFlows() {
		return accountWorkflowRepository.findByModuleType(Constants.CLINICAL);
	}

	/**
	 * {@inheritDoc}
	 */
	public List<AccountWorkflow> getAccountWorkflowsByIds(List<Long> workflowIds) {
		return accountWorkflowRepository.findByIdInAndIsDeletedFalse(workflowIds);
	}
	
	/**
	 * {@inheritDoc}
	 */
	public AccountWorkflow getAccountWorkFlowByRefId(String refId) {
		return accountWorkflowRepository.findByRefId(refId);
	}
}
