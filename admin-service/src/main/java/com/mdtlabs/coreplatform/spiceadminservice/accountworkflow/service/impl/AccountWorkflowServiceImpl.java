package com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.common.repository.DataRepository;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.repository.AccountWorkflowRepository;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.AccountWorkflowService;

/**
 * <p>
 *   This is the service class which contains the business logic for manipulating
 *   AccountWorkFlow entity.
 * </p>
 *
 * @author Jeyaharini T A created on Jun 30, 2022
 */
@Service
public class AccountWorkflowServiceImpl implements AccountWorkflowService {

    @Autowired
    private AccountWorkflowRepository accountWorkflowRepository;

    @Autowired
    private DataRepository dataRepository;

    
    /**
     * {@inheritDoc}
     */
    public AccountWorkflow createAccountWorkflow(AccountWorkflow accountWorkflow) {
        boolean isNullOrEmpty = accountWorkflow.getViewScreens().stream()
            .anyMatch(screen -> (Objects.isNull(screen) || screen.isBlank()));
        if (isNullOrEmpty) {
            throw new BadRequestException(2202, accountWorkflow.getName());
        }
        if (accountWorkflowRepository.existsByNameIgnoreCaseAndCountryIdAndIsDeletedFalseAndTenantId(accountWorkflow.getName(),
            accountWorkflow.getCountryId(), accountWorkflow.getTenantId())) {
            throw new DataConflictException(2201, accountWorkflow.getName());
        }
        accountWorkflow
            .setWorkflow(accountWorkflow.getName().toLowerCase().replaceAll(Constants.SPACE, Constants.UNDER_SCORE));
        accountWorkflow.setModuleType(FieldConstants.CUSTOMIZED);
        return accountWorkflowRepository.save(accountWorkflow);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getAccountWorkflows(SearchRequestDTO searchRequestDto) {
        if (Objects.isNull(searchRequestDto.getCountryId()) || 0 == searchRequestDto.getCountryId()) {
            throw new DataNotAcceptableException(1001);
        }
        Map<String, Object> responses = new HashMap<>();
        Pageable pageable = Pagination.setPagination(searchRequestDto.getSkip(), searchRequestDto.getLimit(),
            Constants.IS_DEFAULT, false);
        String searchTerm = searchRequestDto.getSearchTerm();
        if (!CommonUtil.isValidSearchData(searchTerm, Constants.REGEX_SEARCH_PATTERN)) {
            return Map.of(Constants.COUNT, Constants.ZERO, Constants.DATA, new ArrayList<>());
        }
        Page<AccountWorkflow> accountWorkflows = accountWorkflowRepository
            .getAccountWorkflowsWithPagination(searchRequestDto.getCountryId(), searchTerm, pageable);
        int accountWorkflowCount = (int) accountWorkflows.getTotalElements();
        responses.put(Constants.DATA, accountWorkflows.stream().toList());
        responses.put(Constants.COUNT, accountWorkflowCount);
        return responses;
    }

    /**
     * {@inheritDoc}
     */
    public AccountWorkflow updateAccountWorkflow(AccountWorkflow accountWorkflow) {
        if (Objects.isNull(accountWorkflow)) {
            throw new BadRequestException(1003);
        }
        boolean isNullOrEmpty = accountWorkflow.getViewScreens().stream()
            .anyMatch(screen -> (Objects.isNull(screen) || screen.isBlank()));
        if (isNullOrEmpty) {
            throw new BadRequestException(2202, accountWorkflow.getName());
        }
        AccountWorkflow existingAccountWorkflow = accountWorkflowRepository
            .findByIdAndIsDeletedFalseAndTenantId(accountWorkflow.getId(), accountWorkflow.getTenantId());
        if (Objects.isNull(existingAccountWorkflow)) {
            throw new DataNotFoundException(2203);
        }
        existingAccountWorkflow.setViewScreens(accountWorkflow.getViewScreens());
        accountWorkflow = accountWorkflowRepository.save(existingAccountWorkflow);
        return accountWorkflow;
    }

    /**
     * {@inheritDoc}
     */
    public boolean removeAccountWorkflowByIdAndTenantId(long id, Long tenantId) {
        if (Constants.ZERO == id) {
            throw new DataNotAcceptableException(1003);
        }
        List<Account> accounts = dataRepository.getAccountByCustomizedWorkflowIds(id);
        if (!Objects.isNull(accounts) && !accounts.isEmpty()) {
            throw new BadRequestException(2204);
        }
        
        AccountWorkflow existingAccountWorkflow = accountWorkflowRepository.findByIdAndIsDeletedFalseAndTenantId(id, tenantId);
        if (Objects.isNull(existingAccountWorkflow)) {
            throw new DataNotFoundException(2203);
        }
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
