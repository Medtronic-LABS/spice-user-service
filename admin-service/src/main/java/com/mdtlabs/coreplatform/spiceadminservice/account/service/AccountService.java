package com.mdtlabs.coreplatform.spiceadminservice.account.service;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * <p>
 * This service interface maintains the CRUD operations for the account.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 7, 2023
 */
public interface AccountService {

    /**
     * <p>
     * To add a new account using the given details.
     * </p>
     *
     * @param accountWorkflowDto {@link AccountWorkflowDTO} Account entity
     * @return {@link Account} Account entity
     */
    public Account createAccount(AccountWorkflowDTO accountWorkflowDto);

    /**
     * <p>
     * To update the existing account details by it's id.
     * </p>
     *
     * @param accountWorkflowDto {@link AccountWorkflowDTO} Account entity
     * @return {@link Account} Account entity
     */
    public Account updateAccount(AccountWorkflowDTO accountWorkflowDto);

    /**
     * <p>
     * To get account by its id.
     * </p>
     *
     * @param id Account id
     * @return {@link Account} Account entity
     */
    public Account getAccountById(Long id);

    /**
     * <p>
     * To get Account details along with account admin users.
     * </p>
     *
     * @param commonRequestDto {@link CommonRequestDTO}
     * @return {@link AccountDetailsDTO} Account Details Dto
     */
    public AccountDetailsDTO getAccountDetails(CommonRequestDTO commonRequestDto);

    /**
     * <p>
     * To activate or deactivate account by updating isActive column.
     * </p>
     *
     * @param requestDto {@link RequestDTO}
     * @return {@link Boolean} True or false
     */
    public Boolean activateOrDeactivateAccount(RequestDTO requestDto);

    /**
     * <p>
     * To get deactivated accounts.
     * </p>
     *
     * @param searchRequestDto {@link SearchRequestDTO} Search request dto
     * @return {@link ResponseListDTO} list of account entities
     */
    public ResponseListDTO getDeactivatedAccounts(SearchRequestDTO searchRequestDto);

    /**
     * <p>
     * This method is used to clear the api role permission map.
     * </p>
     *
     */
    public void clearApiPermissions();

    /**
     * <p>
     * To get account list with child organization counts.
     * </p>
     *
     * @param requestDto {@link RequestDTO} Request data containing searchTerm,
     *                   etc.,
     * @return {@link ResponseListDTO} Object containing account entities and account count
     */
    public ResponseListDTO getAccountList(RequestDTO requestDto);

    /**
     * <p>
     * To add account admin user.
     * </p>
     *
     * @param user {@link User} Account admin user details
     * @return User {@link User} User entity
     */
    public User createAccountAdmin(@Valid User user);

    /**
     * <p>
     * To update account admin user.
     * </p>
     *
     * @param user {@link User} Updated user details
     * @return {@link User} User entity
     */
    public User updateAccountAdmin(@Valid User user);

    /**
     * <p>
     * To delete account admin user.
     * </p>
     *
     * @param commonRequestDto {@link commonRequestDTO} Request data containing user
     *                         id and tenant id
     * @return {@link Boolean} True or false
     */
    public Boolean deleteAccountAdmin(CommonRequestDTO commonRequestDto);

    /**
     * <p>
     * To get list of accounts details.
     * </p>
     *
     * @param searchRequestDto {@link searchRequestDto} search request data
     * @return {@link ResponseListDTO} Map of accounts
     */
    public ResponseListDTO getAccounts(SearchRequestDTO searchRequestDto);

    /**
     * <p>
     * To get count of account by its country Id.
     * </p>
     *
     * @param countryId {@link Long} list country Id
     * @return int Count of accounts
     */
    public int getCountByCountryId(Long countryId);

    /**
     * <p>
     * To activate or deactivate list of accounts.
     * </p>
     *
     * @param accountIds {@link List} List of account ids
     * @param isActive   True or false
     * @return {@link List}
     */
    public List<Long> activateOrDeactivateAccounts(List<Long> accountIds, boolean isActive);

    /**
     * <p>
     * Gets Account count by country ids and is active.
     * </p>
     *
     * @param list - account list
     * @param booleanTrue - is active
     * @return List - list of account entity
     */
    public List<Map<String, Object>> getAccountCountByCountryIds(List<Long> list, Boolean booleanTrue);
}
