package com.mdtlabs.coreplatform.spiceadminservice.account.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.AuthenticationFilter;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceadminservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceadminservice.account.repository.AccountRepository;
import com.mdtlabs.coreplatform.spiceadminservice.account.service.AccountService;
import com.mdtlabs.coreplatform.spiceadminservice.accountworkflow.service.AccountWorkflowService;
import com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service.OperatingUnitService;
import com.mdtlabs.coreplatform.spiceadminservice.site.service.SiteService;

/**
 * This service class maintains the CRUD operations for the account.
 *
 * @author Jeyaharini T A
 *
 */
@Transactional
@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserApiInterface userApiInterface;

    @Autowired
    private OperatingUnitService operatingUnitService;

    @Autowired
    private SiteService siteService;

    @Autowired
    private AccountWorkflowService accountWorkflowService;

    private ModelMapper modelMapper = new ModelMapper();

    @Autowired
    private AuthenticationFilter authenticationFilter;

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Account addAccount(AccountWorkflowDTO accountDTO) {
        if (Objects.isNull(accountDTO)) {
            throw new BadRequestException(12006);
        }
        if (!Objects.isNull(accountDTO.getClinicalWorkflow())) {
            if (accountDTO.getClinicalWorkflow().isEmpty()) {
                throw new BadRequestException(26009);
            }
        }
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        Account account = modelMapper.map(accountDTO, Account.class);
        account.setCountry(new Country(accountDTO.getCountryId()));
        account.setClinicalWorkflows(getaccountWorkflows(accountDTO.getClinicalWorkflow()));
        if (!Objects.isNull(accountDTO.getCustomizedWorkflow())) {
            account.setCustomizedWorkflows(getaccountWorkflows(new ArrayList<>(accountDTO.getCustomizedWorkflow())));
        }
        return accountRepository.save(account);
    }

    /**
     * 
     * Gets list of account workflows based on workflow Ids.
     * 
     * @param workflowIds - List of workflow Ids.
     * @return List(AccountWorkflow) - List of AccountWorkflow entity
     * @author Niraimathi S
     */
    private List<AccountWorkflow> getaccountWorkflows(List<Long> workflowIds) {
        List<AccountWorkflow> workflows = accountWorkflowService.getAccountWorkflowsById(workflowIds);
        if (workflowIds.size() != workflows.size()) {
            throw new DataNotFoundException(26014);
        }
        return workflows;
    }

    /**
     * {@inheritDoc}
     */
    public Account updateAccount(AccountWorkflowDTO accountWorkflowDto) {
        if (Objects.isNull(accountWorkflowDto)) {
            throw new BadRequestException(12006);
        }

        Account existingAccount = accountRepository.findByIdAndIsDeleted(accountWorkflowDto.getId(), false);

        if (Objects.isNull(existingAccount)) {
            throw new DataNotFoundException(26008);
        }

        if (!Objects.isNull(accountWorkflowDto.getClinicalWorkflow())) {
            if (accountWorkflowDto.getClinicalWorkflow().isEmpty()) {
                throw new BadRequestException(26009);
            }
            boolean containsNullOrEmpty = accountWorkflowDto.getClinicalWorkflow().stream()
                .anyMatch(workflow -> (Objects.isNull(workflow)));
            if (containsNullOrEmpty) {
                throw new BadRequestException(26009);
            }
        }

        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(accountWorkflowDto, existingAccount);
        existingAccount.setCountry(new Country(accountWorkflowDto.getCountryId()));
        existingAccount.setClinicalWorkflows(getaccountWorkflows(accountWorkflowDto.getClinicalWorkflow()));
        existingAccount.setCustomizedWorkflows(getaccountWorkflows(new ArrayList<>(accountWorkflowDto.getCustomizedWorkflow())));
        Organization organization = new Organization();
        organization.setId(accountWorkflowDto.getTenantId());
        organization.setName(accountWorkflowDto.getName());
        userApiInterface.updateOrganization(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
            organization);
        return accountRepository.save(existingAccount);
    }

    /**
     * {@inheritDoc}
     */
    public Account getAccountById(long id) {

        Account account = accountRepository.findByIdAndIsActiveAndIsDeleted(id, true, false);
        if (Objects.isNull(account)) {
            throw new DataNotFoundException(26008);
        }
        return account;
    }

    /**
     * {@inheritDoc}
     */
    public AccountDetailsDTO getAccountDetails(CommonRequestDTO requestDTO) {
        if (Objects.isNull(requestDTO.getId()) || Objects.isNull(requestDTO.getTenantId())) {
            throw new DataNotAcceptableException(12012);
        }
        Account account = accountRepository.findByIdAndTenantIdAndIsActiveAndIsDeleted(requestDTO.getId(),
            requestDTO.getTenantId(), true, false);
        if (Objects.isNull(account)) {
            throw new DataNotFoundException(26008);
        }
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        AccountDetailsDTO accountDetailsDTO = modelMapper.map(account, AccountDetailsDTO.class);
        List<User> users = userApiInterface.getUsersByTenantIds(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
            List.of(account.getTenantId()));

        accountDetailsDTO.setUsers(modelMapper.map(users, new TypeToken<List<UserOrganizationDTO>>() {
        }.getType()));

        CountryDTO countryDTO = modelMapper.map(account.getCountry(), CountryDTO.class);
        accountDetailsDTO.setCountry(countryDTO);
        accountDetailsDTO.setCountryCode(countryDTO.getCountryCode());
        accountDetailsDTO.setClinicalWorkflow(account.getClinicalWorkflows());
        accountDetailsDTO.setCustomizedWorkflow(account.getCustomizedWorkflows());
        return accountDetailsDTO;
    }

    /**
     * {@inheritDoc}
     */
    public List<Account> getDeactivatedAccounts(SearchRequestDTO searchRequestDto) {

        String formattedSearchTerm = null;
        if (!Objects.isNull(searchRequestDto.getSearchTerm()) && 0 < searchRequestDto.getSearchTerm().length()) {
            formattedSearchTerm = searchRequestDto.getSearchTerm().replaceAll("[^a-zA-Z0-9]*", "");
        }

        if (!Objects.isNull(searchRequestDto.getIsPaginated()) && searchRequestDto.getIsPaginated()) {
            Pageable pageable = Pagination.setPagination(searchRequestDto.getSkip(), searchRequestDto.getLimit(),
                Constants.UPDATED_AT, false);
            Page<Account> accounts = accountRepository.getDeactivatedAccountsWithPagination(formattedSearchTerm,
                pageable);
            return accounts.stream().collect(Collectors.toList());
        }

        return accountRepository.getDeactivatedAccounts(formattedSearchTerm);
    }

    @Override
    public void clearApiPermissions() {
        authenticationFilter.apiPermissionMap.clear();
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getAccountList(RequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();
        int totalCount = 0;
        if (0 == requestDto.getSkip()) {
            totalCount = accountRepository.countByIsDeletedFalse();
        }
        Pageable pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit());

        if (!Objects.isNull(searchTerm) && 0 > searchTerm.length()) {
            searchTerm = searchTerm.replaceAll(Constants.SEARCH_TERM, "");
        }

        Organization organization = userApiInterface.getOrganizationById(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), requestDto.getTenantId()).getBody();
        List<AccountListDTO> accountListDtos = new ArrayList<>();
        if (!Objects.isNull(organization)) {
            List<Account> accounts = accountRepository
                .findAccountList(searchTerm, organization.getFormDataId(), pageable).stream()
                .collect(Collectors.toList());
            if (!accounts.isEmpty()) {
                for (Account account : accounts) {
                    AccountListDTO accountListDto = new AccountListDTO();
                    accountListDto.setId(account.getId());
                    accountListDto.setName(account.getName());
                    accountListDto.setTenantId(account.getTenantId());
                    accountListDto
                        .setOUCount(operatingUnitService.getCount(null, account.getId(), Constants.BOOLEAN_TRUE));
                    accountListDto
                        .setSiteCount(siteService.getCount(null, account.getId(), null, Constants.BOOLEAN_TRUE));
                    accountListDtos.add(accountListDto);
                }
            }

            if (0 == requestDto.getSkip() && requestDto.getSearchTerm().isBlank()) {
                totalCount = accountRepository.countByIsDeletedFalse();
            } else if ((0 == requestDto.getSkip() && !requestDto.getSearchTerm().isBlank())) {
                totalCount = accountRepository.getAccountsCount(searchTerm, organization.getFormDataId());
            }
        }
        Map<String, Object> response = Map.of(Constants.COUNT, totalCount, Constants.DATA, accountListDtos);
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public User addAccountAdmin(User user) {
        Role role = new Role();
        role.setName(Constants.ROLE_ACCOUNT_ADMIN);
        user.setRoles(Set.of(role));
        ResponseEntity<User> response = userApiInterface.addAdminUser(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), user);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    public User updateAccountAdmin(User user) {
        ResponseEntity<User> response = userApiInterface.updateAdminUser(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), user);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    public Boolean deleteAccountAdmin(CommonRequestDTO requestDto) {
        ResponseEntity<Boolean> response = userApiInterface.deleteAdminUser(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), requestDto);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getAllAccounts(SearchRequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();
        int totalCount = 0;
        Pageable pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit(), Constants.UPDATED_AT,
            Constants.BOOLEAN_FALSE);

        if (!Objects.isNull(searchTerm) && 0 > searchTerm.length()) {
            searchTerm = searchTerm.replaceAll(Constants.SEARCH_TERM, "");
        }
        List<Account> accounts = new ArrayList<>();

        Organization organization = userApiInterface.getOrganizationById(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), requestDto.getTenantId()).getBody();
        List<AccountDTO> accountDTOs = new ArrayList<>();
        if (!Objects.isNull(organization)) {
            accounts = accountRepository.getAllAccounts(searchTerm, organization.getFormDataId(), pageable);
            if (!Objects.isNull(accounts)) {
                accountDTOs = modelMapper.map(accounts, new TypeToken<List<AccountDTO>>() {}.getType());
            }
        }

        if (0 == requestDto.getSkip() && requestDto.getSearchTerm().isBlank()) {
            totalCount = accountRepository.getCountByCountryId(organization.getFormDataId());
        } else if ((0 == requestDto.getSkip() && !requestDto.getSearchTerm().isBlank())) {
            totalCount = accountRepository.getAccountsCount(searchTerm, organization.getFormDataId());
        }

        Map<String, Object> response = Map.of(Constants.COUNT, totalCount, Constants.DATA, accountDTOs);
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public int getCountByCountryId(Long countryId) {
        return accountRepository.getCountByCountryId(countryId);
    }

    /**
     * {@inheritDoc}
     */
    public List<Long> activateDeactivateAccounts(List<Long> tenantList, boolean isActive) {
        List<Account> accounts = accountRepository.findAccountByCountryIdAndIsActive(tenantList, !isActive);
        List<Long> tenantIds = new ArrayList<>();
        if (!accounts.isEmpty()) {
            accounts.stream().forEach(account -> {
                account.setActive(isActive);
                tenantIds.add(account.getTenantId());
            });
            accountRepository.saveAll(accounts);
        }
        return tenantIds;
    }

    /**
     * {@inheritDoc}
     */
    public Boolean activateOrDeactivateAccount(RequestDTO requestDTO) {
        Boolean isActive = requestDTO.getIsActive();
        Account account = accountRepository.findByTenantIdAndIsDeletedFalseAndIsActive(requestDTO.getTenantId(),
            !isActive);

        if (Objects.isNull(account)) {
            throw new DataNotFoundException(26008);
        }
        if (!Objects.isNull(requestDTO.getReason()) && !requestDTO.getReason().isBlank()) {
            account.setReason(requestDTO.getStatus());
            account.setStatus(requestDTO.getReason());
        }
        account.setActive(isActive);

        account = accountRepository.save(account);
        List<Long> tenantIdList = new ArrayList<>();
        tenantIdList.addAll(operatingUnitService.activateOrDeactivateOUs(null, account.getId(), isActive));
        tenantIdList.addAll(siteService.activateDeactivateSites(null, account.getId(), null, isActive));
        tenantIdList.add(requestDTO.getTenantId());
        userApiInterface.activateDeactivateOrg(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
            tenantIdList, isActive);

        userApiInterface.activateDeactivateUser(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
            tenantIdList, isActive);

        return !Objects.isNull(account);
    }
}
