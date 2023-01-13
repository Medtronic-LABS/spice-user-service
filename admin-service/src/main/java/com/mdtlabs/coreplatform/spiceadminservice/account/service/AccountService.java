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
 * This service interface maintains the CRUD operations for the account.
 *
 * @author Jeyaharini T A
 *
 */
public interface AccountService {

	/**
	 * To add a new account.
	 *
	 * @param account - account entity
	 * @return Account entity
	 * @author Jeyaharini T A
	 */
	public Account addAccount(AccountWorkflowDTO accountWorkflowDto);

	/**
	 * To update the existing account details by it's id.
	 *
	 * @param account - account entity
	 * @return Account entity
	 * @author Jeyaharini T A
	 */
	public Account updateAccount(AccountWorkflowDTO accountWorkflowDto);

	/**
	 * To get account by it's id.
	 *
	 * @param id - account id
	 * @return Account entity
	 * @author Jeyaharini T A
	 */
	public Account getAccountById(long id);
	
	/**
	 * To get Account details along with account admin users.
	 * 
	 * @param id - account id
	 * @return Account entity
	 */
	public AccountDetailsDTO getAccountDetails(CommonRequestDTO requestDTO);

	/**
	 * To activate or deactivate account by updating isActive column.
	 *
	 * @param id - account id
	 * @param isActive - flag
	 * @return Boolean - true or false
	 * @author Jeyaharini T A
	 */
	public Boolean activateOrDeactivateAccount(RequestDTO requestDto);

	/**
	 * To get deactivated accounts.
	 *
	 * @param searchRequestDto - search request dto
	 * @return list of account entities
	 * @author Jeyaharini T A
	 */
	public List<Account> getDeactivatedAccounts(SearchRequestDTO searchRequestDto);
	
	/**
	 * This method is used to clear the api role permission map.
	 * 
	 */
	void clearApiPermissions();

	/**
	 * To get account list with child organization counts.
	 *
	 * @param requestDto - request data containing searchTerm, etc.,
	 * @return Map - map of account entities and account count.
	 * @author Niraimathi S
	 */
	public Map<String, Object> getAccountList(RequestDTO requestDto);

	/**
	 * To add account admin user.
	 *
	 * @param user - account admin user details
	 * @return User - User entity
	 * @author Niraimathi S
	 */
	public User addAccountAdmin(@Valid User user);

	/**
	 * To update account admin user.
	 *
	 * @param user - updated user details
	 * @return User - user entity
	 * @author Niraimathi S
	 */
	public User updateAccountAdmin(@Valid User user);

	/**
	 * To delete account admin user.
	 *
	 * @param requestDto - request data containing user id and tenantId.
	 * @return Boolean
	 * @author Niraimathi S
	 */
	public Boolean deleteAccountAdmin(CommonRequestDTO requestDto);

	/**
	 * To get list of accounts details.
	 *
	 * @param requestDto - request data 
	 * @return List(Account) - List of Account Entities
	 * @author Niraimathi S
	 */
	public Map<String, Object> getAllAccounts(SearchRequestDTO requestDto);

	/**
	 * To get count of account by its country Id
	 * 
	 * @param countryId - list country Id
	 * @return Integer - count of accounts
	 * @author Niraimathi S
	 */
    public int getCountByCountryId(Long countryId);

	/**
	 * To activate or deactivate list of accounts.
	 * 
	 * @param accounts - account list 
	 * @param isActive - isActive value
	 * @author Niraimathi S
	 */
	public List<Long> activateDeactivateAccounts(List<Long> accountIds, boolean isActive);
	
}
	