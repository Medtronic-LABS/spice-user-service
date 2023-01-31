package com.mdtlabs.coreplatform.spiceadminservice.account.service;

import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.spiceadminservice.account.repository.AccountRepository;
import com.mdtlabs.coreplatform.spiceadminservice.account.service.impl.AccountServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.AccountWorkflowService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.internal.InheritingConfiguration;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @InjectMocks
    private AccountServiceImpl accountService;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountWorkflowService accountWorkflowService;

    @Mock
    private ModelMapper modelMapper;

    @Test
    public void testCreateAccount() {
        //given
        AccountWorkflowDTO accountWorkflowDTO = getAccountworkFlowDto();
        List<AccountWorkflow> accountWorkflows = getAccountWorkFlows();
        Account account = getAccount();

        //when
        when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        when(modelMapper.map(accountWorkflowDTO, Account.class)).thenReturn(account);
        when(accountWorkflowService.getAccountWorkflowsByIds(accountWorkflowDTO.getClinicalWorkflow())).thenReturn(accountWorkflows);
        when(accountRepository.save(account)).thenReturn(account);

        //then
        Account actualAccount = accountService.createAccount(accountWorkflowDTO);

        assertNotNull(actualAccount);
        assertEquals(accountWorkflowDTO.getName(), actualAccount.getName());
    }

    private AccountWorkflowDTO getAccountworkFlowDto() {
        AccountWorkflowDTO accountWorkflowDTO = new AccountWorkflowDTO();
        accountWorkflowDTO.setName("testWorkFlow");
        accountWorkflowDTO.setClinicalWorkflow(List.of(1L));
        accountWorkflowDTO.setCountryId(3L);
        return accountWorkflowDTO;
    }

    private List<AccountWorkflow> getAccountWorkFlows() {
        AccountWorkflow accountWorkflow = new AccountWorkflow();
        accountWorkflow.setWorkflow("testWorkFlow");
        List<AccountWorkflow> accountWorkflows = new ArrayList<AccountWorkflow>();
        accountWorkflows.add(accountWorkflow);
        return accountWorkflows;
    }

    private Account getAccount() {
        Account account = new Account();
        account.setName("testWorkFlow");
        return account;
    }
}
