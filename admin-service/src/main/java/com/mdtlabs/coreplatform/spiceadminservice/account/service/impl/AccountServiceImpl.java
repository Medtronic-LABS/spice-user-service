package com.mdtlabs.coreplatform.spiceadminservice.account.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.common.reflect.TypeToken;
import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.AuthenticationFilter;
import com.mdtlabs.coreplatform.common.Constants;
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
 * <p>
 * This service class maintains the CRUD operations for the account.
 * </p>
 *
 * @author Jeyaharini T A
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

    @Autowired
    private AuthenticationFilter authenticationFilter;

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Account createAccount(AccountWorkflowDTO accountDTO) {
        if (Objects.isNull(accountDTO)) {
            throw new BadRequestException(2003);
        }
        if (!Objects.isNull(accountDTO.getClinicalWorkflow())) {
            if (accountDTO.getClinicalWorkflow().isEmpty()) {
                throw new BadRequestException(2103, accountDTO.getName());
            }
        }
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        Account account = modelMapper.map(accountDTO, Account.class);
        account.setCountry(new Country(accountDTO.getCountryId()));
        account.setClinicalWorkflows(getAccountWorkflows(accountDTO.getClinicalWorkflow()));
        if (!Objects.isNull(accountDTO.getCustomizedWorkflow())) {
            account.setCustomizedWorkflows(getAccountWorkflows(new ArrayList<>(accountDTO.getCustomizedWorkflow())));
        }
        return accountRepository.save(account);
    }

    /**
     * <p>
     * Gets list of account workflows based on workflow Ids.
     * </p>
     *
     * @param workflowIds {@link List<Long>} List of workflow Ids
     * @return {@link List<AccountWorkflow>} List of AccountWorkflow entity
     * @author Niraimathi S
     */
    private List<AccountWorkflow> getAccountWorkflows(List<Long> workflowIds) {
        List<AccountWorkflow> workflows = accountWorkflowService.getAccountWorkflowsByIds(workflowIds);
        if (workflowIds.size() != workflows.size()) {
            throw new DataNotFoundException(2104);
        }
        return workflows;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Account updateAccount(AccountWorkflowDTO accountWorkflowDto) {
        if (Objects.isNull(accountWorkflowDto)) {
            throw new BadRequestException(2003);
        }
        Account existingAccount = accountRepository.findByIdAndIsDeleted(accountWorkflowDto.getId(), false);
        if (Objects.isNull(existingAccount)) {
            throw new DataNotFoundException(2102);
        }
        if (!Objects.isNull(accountWorkflowDto.getClinicalWorkflow())) {
            if (accountWorkflowDto.getClinicalWorkflow().isEmpty()) {
                throw new BadRequestException(2103, accountWorkflowDto.getName());
            }
            boolean isNullOrEmpty = accountWorkflowDto.getClinicalWorkflow().stream()
                    .anyMatch(workflow -> (Objects.isNull(workflow)));
            if (isNullOrEmpty) {
                throw new BadRequestException(2103, accountWorkflowDto.getName());
            }
        }
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(accountWorkflowDto, existingAccount);
        existingAccount.setCountry(new Country(accountWorkflowDto.getCountryId()));
        existingAccount.setClinicalWorkflows(getAccountWorkflows(accountWorkflowDto.getClinicalWorkflow()));
        existingAccount.setCustomizedWorkflows(
                getAccountWorkflows(new ArrayList<>(accountWorkflowDto.getCustomizedWorkflow())));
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
    @Override
    public Account getAccountById(long id) {
        Account account = accountRepository.findByIdAndIsActiveAndIsDeleted(id, true, false);
        if (Objects.isNull(account)) {
            throw new DataNotFoundException(2102);
        }
        return account;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AccountDetailsDTO getAccountDetails(CommonRequestDTO commonRequestDTO) {
        if (Objects.isNull(commonRequestDTO.getId()) || Objects.isNull(commonRequestDTO.getTenantId())) {
            throw new DataNotAcceptableException(2005);
        }
        Account account = accountRepository.findByIdAndTenantIdAndIsActiveAndIsDeleted(commonRequestDTO.getId(),
                commonRequestDTO.getTenantId(), true, false);
        if (Objects.isNull(account)) {
            throw new DataNotFoundException(2102);
        }
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        AccountDetailsDTO accountDetailsDTO = modelMapper.map(account, AccountDetailsDTO.class);
        List<User> users = userApiInterface.getUsersByTenantIds(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), List.of(account.getTenantId()));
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
    @Override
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

    /**
     * {@inheritDoc}
     */
    @Override
    public void clearApiPermissions() {
        authenticationFilter.apiPermissionMap.clear();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getAccountList(RequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();
        int totalCount = 0;
        Pageable pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit());
        searchTerm = (!Objects.isNull(searchTerm)) ? searchTerm.replaceAll(Constants.SEARCH_TERM, "") : "";
        Organization organization = userApiInterface.getOrganizationById(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), requestDto.getTenantId()).getBody();
        List<AccountListDTO> accountListDTOs = new ArrayList<>();

        if (!Objects.isNull(organization)) {
            Page<Account> pagedAccounts = accountRepository.findAccountList(searchTerm, organization.getFormDataId(),
                    pageable);
            List<Account> accounts = pagedAccounts.stream().toList();
            totalCount = (int) pagedAccounts.getTotalElements();
            if (!accounts.isEmpty()) {
                List<Map<String, Object>> noOfSites = siteService.getSiteCounts(null, null, Constants.BOOLEAN_TRUE);
                List<Map<String, Object>> noOfOUs = operatingUnitService.getOUCounts(null, Constants.BOOLEAN_TRUE);
                for (Account account : accounts) {
                    AccountListDTO accountListDTO = new AccountListDTO();
                    accountListDTO.setId(account.getId());
                    accountListDTO.setName(account.getName());
                    accountListDTO.setTenantId(account.getTenantId());
                    noOfOUs.forEach(OU -> {
                        if (account.getId() == OU.get(Constants.ACCOUNT_ID)) {
                            accountListDTO.setOUCount(((Long) OU.get(Constants.COUNT)).intValue());
                        }
                    });
                    noOfSites.forEach(site -> {
                        if (account.getId() == site.get(Constants.ACCOUNT_ID)) {
                            accountListDTO.setSiteCount(((Long) site.get(Constants.ACCOUNT_ID)).intValue());
                        }
                    });
                    accountListDTOs.add(accountListDTO);
                }
            }
        }
        return Map.of(Constants.COUNT, totalCount, Constants.DATA, accountListDTOs);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public User createAccountAdmin(User user) {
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
    @Override
    public User updateAccountAdmin(User user) {
        ResponseEntity<User> response = userApiInterface.updateAdminUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), user);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Boolean deleteAccountAdmin(CommonRequestDTO commonRequestDTO) {
        ResponseEntity<Boolean> response = userApiInterface.deleteAdminUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), commonRequestDTO);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getAccounts(SearchRequestDTO searchRequestDTO) {
        String searchTerm = searchRequestDTO.getSearchTerm();
        int totalCount = 0;
        Pageable pageable = Pagination.setPagination(searchRequestDTO.getSkip(), searchRequestDTO.getLimit(),
                Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);
        searchTerm = (!Objects.isNull(searchTerm)) ? searchTerm.replaceAll(Constants.SEARCH_TERM, "") : "";

        Organization organization = userApiInterface.getOrganizationById(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), searchRequestDTO.getTenantId()).getBody();
        List<AccountDTO> accountDTOs = new ArrayList<>();
        if (!Objects.isNull(organization)) {
            Page<Account> accounts = accountRepository.getAccounts(searchTerm, organization.getFormDataId(), pageable);
            totalCount = (int) accounts.getTotalElements();
            if (!accounts.stream().toList().isEmpty()) {
                accountDTOs = modelMapper.map(accounts.stream().toList(), new TypeToken<List<AccountDTO>>() {
                }.getType());
            }
        }
        return Map.of(Constants.COUNT, totalCount, Constants.DATA, accountDTOs);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getCountByCountryId(Long countryId) {
        return accountRepository.getCountByCountryId(countryId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Long> activateOrDeactivateAccounts(List<Long> countryIds, boolean isActive) {
        List<Account> accounts = accountRepository.findAccountByCountryIdAndIsActive(countryIds, !isActive);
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
    @Override
    public Boolean activateOrDeactivateAccount(RequestDTO requestDTO) {
        Boolean isActive = requestDTO.getIsActive();
        Account account = accountRepository.findByTenantIdAndIsDeletedFalseAndIsActive(requestDTO.getTenantId(),
                !isActive);
        if (Objects.isNull(account)) {
            throw new DataNotFoundException(2102);
        }
        if (!Objects.isNull(requestDTO.getReason()) && !requestDTO.getReason().isBlank()) {
            account.setReason(requestDTO.getStatus());
            account.setStatus(requestDTO.getReason());
        }
        account.setActive(isActive);
        account = accountRepository.save(account);
        List<Long> tenantIds = new ArrayList<>();
        tenantIds.addAll(operatingUnitService.activateOrDeactivateOUs(null, account.getId(), isActive));
        tenantIds.addAll(siteService.activateOrDeactivateSites(null, account.getId(), null, isActive));
        tenantIds.add(requestDTO.getTenantId());
        userApiInterface.activateOrDeactivateOrg(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                tenantIds, isActive);
        userApiInterface.activateOrDeactivateUser(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                tenantIds, isActive);
        return !Objects.isNull(account);
    }
}
