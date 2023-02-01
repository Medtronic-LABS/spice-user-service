package com.mdtlabs.coreplatform.spiceadminservice.account.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.spiceadminservice.account.service.AccountService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;

/**
 * <p>
 *   This controller class maintains CRUD operation for account data.
 * </p>
 *
 * @author Jeyaharini T A
 */
@RestController
@RequestMapping(value = "/account")
public class AccountController {

    @Autowired
    AccountService accountService;

    private static final List<String> noData = Arrays.asList(Constants.NO_DATA_FOUND);

    /**
     * <p>
     *   To add a new account.
     * </p>
     *
     * @param accountWorkflowDTO {@link AccountWorkflowDTO} Account data to save
     * @return {@link Account} Account entity
     * @author Jeyaharini T A
     */
    @PostMapping("/create")
    public Account addAccount(@Valid @RequestBody AccountWorkflowDTO accountWorkflowDTO) {
        return accountService.createAccount(accountWorkflowDTO);
    }

    /**
     * <p>
     *   To update the existing account by id.
     * </p>
     *
     * @param accountWorkflowDTO {@link AccountWorkflowDTO} Account data to update
     * @return {@link SuccessResponse<Account>} Account entity
     * @author Jeyaharini T A
     */
    @PutMapping("/update")
    public SuccessResponse<Account> updateAccount(@Valid @RequestBody AccountWorkflowDTO accountWorkflowDTO) {
        accountService.updateAccount(accountWorkflowDTO);
        return new SuccessResponse<Account>(SuccessCode.ACCOUNT_UPDATE, HttpStatus.OK, accountWorkflowDTO.getName());
    }

    /**
     * <p>
     *   To activate the account by its id.
     * </p>
     *
     * @param id Account id to activate deactivated account
     * @return {@link SuccessResponse}
     * @author Jeyaharini T A
     */
    @GetMapping("/activate/{id}")
    public SuccessResponse activateAccountById(@PathVariable("id") long id) {
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setIsActive(true);
        requestDTO.setTenantId(id);
        accountService.activateOrDeactivateAccount(requestDTO);
        return new SuccessResponse(SuccessCode.ACCOUNT_ACTIVATE, HttpStatus.OK);
    }

    /**
     * <p>
     *   To de-activate the account by its id.
     * </p>
     *
     * @param id Account id to deactivate an active account
     * @return {@link SuccessResponse}
     * @author Jeyaharini T A
     */
    @PostMapping("/deactivate/{id}")
    public SuccessResponse deactivateAccountById(@PathVariable("id") long id, @RequestBody RequestDTO requestDTO) {
        requestDTO.setIsActive(false);
        requestDTO.setTenantId(id);
        accountService.activateOrDeactivateAccount(requestDTO);
        return new SuccessResponse(SuccessCode.ACCOUNT_DEACTIVATE, HttpStatus.OK);
    }

    /**
     * <p>
     *   Gets all deactivated accounts.
     * </p>
     *
     * @param searchRequestDto {@link SearchRequestDTO} Request object containing search term and pagination
     *                                                  information to get accounts
     * @return {@link SuccessResponse<List<Account>>} List of Account entities
     * @author Jeyaharini T A
     */
    @PostMapping("/deactivate-list")
    public SuccessResponse<List<Account>> getDeactivatedAccounts(@RequestBody SearchRequestDTO searchRequestDto) {
        List<Account> deactivatedAccounts = accountService.getDeactivatedAccounts(searchRequestDto);
        if (!deactivatedAccounts.isEmpty()) {
            return new SuccessResponse(SuccessCode.GET_DEACTIVATED_ACCOUNT, deactivatedAccounts,
                    deactivatedAccounts.size(), HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_DEACTIVATED_ACCOUNT, new ArrayList<>(), 0, HttpStatus.OK);
    }

    /**
     * <p>
     *   To get an account by its Id.
     * </p>
     *
     * @param id Account id
     * @return {@link Account} Account entity
     */
    @GetMapping("/get-account/{id}")
    public Account getAccount(@PathVariable("id") long id) {
        return accountService.getAccountById(id);
    }

    /**
     * <p>
     *   This method is used to clear the api permission role map.
     * </p>
     *
     */
    @GetMapping(value = "/clear")
    public void clearApiPermissions() {
        accountService.clearApiPermissions();
    }

    /**
     * <p>
     *   To get List of account details with child organization counts.
     * </p>
     *
     * @param requestDTO {@link RequestDTO} Request data containing search term, pagination details, etc.
     * @return {@link SuccessResponse<Account>} List of account entities
     * @author Niraimathi S
     */
    @PostMapping("/list")
    public SuccessResponse<List<Account>> getAccountList(@RequestBody RequestDTO requestDTO) {
        Map<String, Object> responses = accountService.getAccountList(requestDTO);
        int totalCount = (Objects.isNull(responses.get(Constants.COUNT))) ? 0 :
                Integer.parseInt(responses.get(Constants.COUNT).toString());
        if (0 == totalCount) {
            return new SuccessResponse(SuccessCode.GET_ACCOUNT,
                    (List<Account>)responses.get(Constants.DATA), HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_ACCOUNT,
                (List<Account>)responses.get(Constants.DATA), totalCount, HttpStatus.OK);
    }

    /**
     * <p>
     *   To get list of accounts details.
     * </p>
     *
     * @param searchRequestDTO {@link SearchRequestDTO} request data
     * @return {@link SuccessResponse<Account>} List of Account entities
     * @author Niraimathi S
     */
    @PostMapping("account-list")
    public SuccessResponse<List<AccountDTO>> getAccounts(@RequestBody SearchRequestDTO searchRequestDTO) {
        Map<String, Object> responses = accountService.getAccounts(searchRequestDTO);
        int totalCount = (Objects.isNull(responses.get(Constants.COUNT))) ? 0
                : Integer.parseInt(responses.get(Constants.COUNT).toString());
        if (0 == totalCount) {
            return new SuccessResponse(SuccessCode.GET_ACCOUNT, (List<AccountDTO>)responses.get(Constants.DATA), HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_ACCOUNT, (List<AccountDTO>)responses.get(Constants.DATA), totalCount, HttpStatus.OK);
    }

    /**
     * <p>
     *   To add account admin user.
     * </p>
     *
     * @param user {@link User} Account admin user details
     * @return {@link SuccessResponse<User>} User entity
     * @author Niraimathi S
     */
    @PostMapping(value = "/add-user")
    public SuccessResponse<User> addAccountAdmin(@RequestBody @Valid User user) {
        accountService.createAccountAdmin(user);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_ADMIN_SAVE, HttpStatus.CREATED, user.getFirstName());
    }

    /**
     * <p>
     *   To update account admin user.
     * </p>
     *
     * @param user {@link User} Updated user details
     * @return {@link SuccessResponse<User>} User entity
     * @author Niraimathi S
     */
    @PutMapping(value = "/update-user")
    public SuccessResponse<User> updateAccountAdmin(@RequestBody @Valid User user) {
        accountService.updateAccountAdmin(user);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_ADMIN_UPDATE, HttpStatus.OK, user.getFirstName());
    }

    /**
     * <p>
     *   To delete account admin user.
     * </p>
     *
     * @param commonRequestDTO {@link CommonRequestDTO} Request data containing user id and tenantId
     * @return {@link SuccessResponse<User>} User entity
     * @author Niraimathi S
     */
    @DeleteMapping(value = "/remove-user")
    public SuccessResponse<User> deleteAccountAdmin(@RequestBody CommonRequestDTO commonRequestDTO) {
        accountService.deleteAccountAdmin(commonRequestDTO);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_ADMIN_DELETE, HttpStatus.OK);
    }
    
    /**
     * To get the account by its id.
     *
     * @param id Accoutn id to get account details.
     * @return Account entity
     * @author Jeyaharini T A
     */
    @PostMapping("/details")
    public SuccessResponse<AccountDetailsDTO> getAccountDetails(@RequestBody CommonRequestDTO requestDTO) {
        return new SuccessResponse<AccountDetailsDTO>(SuccessCode.GET_ACCOUNT,
                accountService.getAccountDetails(requestDTO), HttpStatus.OK);
    }
}
