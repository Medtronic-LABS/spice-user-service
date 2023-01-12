package com.mdtlabs.coreplatform.spiceadminservice.account.service;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * <p>
 *   This service interface maintains the CRUD operations for the account.
 * </p>
 *
 * @author Jeyaharini T A
 */
public interface AccountService {

	/**
	 * <p>
	 *   To add a new account.
	 * </p>
	 *
	 * @param accountWorkflowDto {@link AccountWorkflowDTO} Account entity
	 * @return {@link Account} Account entity
	 * @author Jeyaharini T A
	 */
	public Account createAccount(AccountWorkflowDTO accountWorkflowDto);

	/**
	 * <p>
	 *   To update the existing account details by it's id.
	 * </p>
	 *
	 * @param accountWorkflowDto {@link AccountWorkflowDTO} Account entity
	 * @return {@link Account} Account entity
	 * @author Jeyaharini T A
	 */
	public Account updateAccount(AccountWorkflowDTO accountWorkflowDto);

	/**
	 * <p>
	 *   To get account by its id.
	 * </p>
	 *
	 * @param id Account id
	 * @return {@link Account} Account entity
	 * @author Jeyaharini T A
	 */
	public Account getAccountById(long id);

	/**
	 * <p>
	 *   To get Account details along with account admin users.
	 * </p>
	 *
	 * @param commonRequestDTO {@link CommonRequestDTO}
	 * @return {@link AccountDetailsDTO} Account Details Dto
	 */
	public AccountDetailsDTO getAccountDetails(CommonRequestDTO commonRequestDTO);

	/**
	 * <p>
	 *   To activate or deactivate account by updating isActive column.
	 * </p>
	 *
	 * @param requestDto {@link RequestDTO}
	 * @return {@link Boolean} True or false
	 * @author Jeyaharini T A
	 */
	public Boolean activateOrDeactivateAccount(RequestDTO requestDto);

    /**
     * <p>
     *   To get deactivated accounts.
     * </p>
     *
     * @param searchRequestDto {@link SearchRequestDTO} Search request dto
     * @return {@link List<Account>} list of account entities
     * @author Jeyaharini T A
     */
	public List<Account> getDeactivatedAccounts(SearchRequestDTO searchRequestDto);

    /**
     * <p>
     *   This method is used to clear the api role permission map.
     * </p>
     *
     */
	void clearApiPermissions();

    /**
     * <p>
     *   To get account list with child organization counts.
     * </p>
     *
     * @param requestDto {@link RequestDTO} Request data containing searchTerm, etc.,
     * @return {@link Map<String, Object>} Map of account entities and account count
     * @author Niraimathi S
     */
	public Map<String, Object> getAccountList(RequestDTO requestDto);

    /**
     * <p>
     *   To add account admin user.
     * </p>
     *
     * @param user {@link User} Account admin user details
     * @return User {@link User} User entity
     * @author Niraimathi S
     */
	public User createAccountAdmin(@Valid User user);

    /**
     * <p>
     *   To update account admin user.
     * </p>
     *
     * @param user {@link User} Updated user details
     * @return {@link User} User entity
     * @author Niraimathi S
     */
	public User updateAccountAdmin(@Valid User user);

    /**
     * <p>
     *   To delete account admin user.
     * </p>
     *
     * @param commonRequestDTO {@link CommonRequestDTO} Request data containing user id and tenant id
     * @return {@link Boolean} True or false
     * @author Niraimathi S
     */
	public Boolean deleteAccountAdmin(CommonRequestDTO commonRequestDTO);

	/**
	 * <p>
	 *   To get list of accounts details.
	 *
	 * @param searchRequestDTO {@link SearchRequestDTO} search request data
	 * @return {@link Map<String, Object>} Map of accounts
	 * @author Niraimathi S
	 */
	public Map<String, Object> getAccounts(SearchRequestDTO searchRequestDTO);

	/**
	 * <p>
	 *   To get count of account by its country Id.
	 * </p>
	 *
	 * @param countryId {@link Long} list country Id
	 * @return int Count of accounts
	 * @author Niraimathi S
	 */
	public int getCountByCountryId(Long countryId);

	/**
	 * <p>
	 *   To activate or deactivate list of accounts.
	 * </p>
	 *
	 * @param accountIds {@link List<Long>} List of account ids
	 * @param isActive True or false
	 * @return  {@link List<Long>}
	 * @author Niraimathi S
	 */
	public List<Long> activateOrDeactivateAccounts(List<Long> accountIds, boolean isActive);
}
	