package com.mdtlabs.coreplatform.spiceadminservice.account.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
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
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserDetailsDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.spiceadminservice.account.service.AccountService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;

/**
 * <p>
 *   Account Controller is used to perform any action in the account module like read and
 *   write.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 7, 2023
 */
@RestController
@RequestMapping(value = "/account")
public class AccountController {

    @Autowired
    private AccountService accountService;
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     *   To add a new account using the given details.
     * </p>
     *
     * @param accountWorkflowDto {@link AccountWorkflowDTO} Account data to save
     * @return {@link Account} Account entity
     */
    @UserTenantValidation
    @PostMapping("/create")
    public Account addAccount(@Valid @RequestBody AccountWorkflowDTO accountWorkflowDto) {
        Logger.logInfo("In Account controller, creating an account");
        return accountService.createAccount(accountWorkflowDto);
    }

    /**
     * <p>
     *   To update the existing account by its id.
     * </p>
     *
     * @param accountWorkflowDto {@link AccountWorkflowDTO} Account data to update
     * @return {@link SuccessResponse} Account entity
     */
    @UserTenantValidation
    @PutMapping("/update")
    public SuccessResponse<Account> updateAccount(@Valid @RequestBody AccountWorkflowDTO accountWorkflowDto) {
        Logger.logInfo("In Account controller, updating an account");
        return new SuccessResponse<>(SuccessCode.ACCOUNT_UPDATE, HttpStatus.OK,
            accountService.updateAccount(accountWorkflowDto).getName());
    }

    /**
     * <p>
     *   To get Account details along with account admin users.
     * </p>
     *
     * @param requestDto {@link CommonRequestDTO}
     * @return {@link AccountDetailsDTO} Account Details Dto
     */
    @UserTenantValidation
    @PostMapping("/details")
    public SuccessResponse<AccountDetailsDTO> getAccountDetails(@RequestBody CommonRequestDTO requestDto) {
        Logger.logInfo("In Account controller, getting an account details");
        return new SuccessResponse<>(SuccessCode.GET_ACCOUNT,
            accountService.getAccountDetails(requestDto), HttpStatus.OK);
    }
    
    /**
     * <p>
     *   To activate the account by its id.
     * </p>
     *
     * @param requestDTO - Account id to activate deactivated account
     * @return {@link SuccessResponse}
     */
    @UserTenantValidation
    @PutMapping("/activate")
    public SuccessResponse<String> activateAccountById(@RequestBody RequestDTO requestDTO) {
        Logger.logInfo("In Account controller, activating an account organization");
        RequestDTO requestDto = new RequestDTO();
        requestDto.setIsActive(true);
        requestDto.setTenantId(requestDTO.getTenantId());
        accountService.activateOrDeactivateAccount(requestDto);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_ACTIVATE, HttpStatus.OK);
    }

    /**
     * <p>
     *   To de-activate the account by its id.
     * </p>
     *
     * @param requestDto - Account id to deactivate an active account
     * @return {@link SuccessResponse}
     */
    @UserTenantValidation
    @PutMapping("/deactivate")
    public SuccessResponse<String> deactivateAccountById(@RequestBody RequestDTO requestDto) {
        Logger.logInfo("In Account controller, deactivating an account organization");
        requestDto.setIsActive(false);
        requestDto.setTenantId(requestDto.getTenantId());
        accountService.activateOrDeactivateAccount(requestDto);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_DEACTIVATE, HttpStatus.OK);
    }

    /**
     * <p>
     *   Gets all deactivated accounts.
     * </p>
     *
     * @param searchRequestDto {@link SearchRequestDTO} Request object containing search term and pagination
     *                                                  information to get accounts
     * @return {@link SuccessResponse} List of Account entities
     */
    @UserTenantValidation
    @PostMapping("/deactivate-list")
    public SuccessResponse<List<AccountDTO>> getDeactivatedAccounts(@RequestBody SearchRequestDTO searchRequestDto) {
        Logger.logInfo("In Account controller, getting deactivated account list");
        ResponseListDTO response = accountService.getDeactivatedAccounts(searchRequestDto);
        if ((Objects.isNull(response.getTotalCount()) || 0L == response.getTotalCount())) {
            return new SuccessResponse(SuccessCode.GET_DEACTIVATED_ACCOUNT, new ArrayList<>(), HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_DEACTIVATED_ACCOUNT, response.getData(),
            response.getTotalCount(), HttpStatus.OK);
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
    public Account getAccount(@PathVariable(Constants.ID) long id) {
        Logger.logInfo("In Account controller, getting account");
        return accountService.getAccountById(id);
    }

    /**
     * <p>
     *   This method is used to clear the api permission role map.
     * </p>
     *
     */
    @GetMapping("/clear")
    public void clearApiPermissions() {
        Logger.logInfo("In Account controller, clearing API permissions");
        accountService.clearApiPermissions();
    }

    /**
     * <p>
     *   To get List of account details with child organization counts.
     * </p>
     *
     * @param requestDto {@link RequestDTO} Request data containing search term, pagination details, etc.
     * @return {@link SuccessResponse} List of account entities
     */
    @UserTenantValidation
    @PostMapping("/list")
    public SuccessResponse<List<AccountListDTO>> getAccountList(@RequestBody RequestDTO requestDto) {
        Logger.logInfo("In Account controller, getting account list");
        ResponseListDTO response = accountService.getAccountList(requestDto);
        if ((Objects.isNull(response.getTotalCount()) || 0L == response.getTotalCount())) {
            return new SuccessResponse(SuccessCode.GET_ACCOUNTS, response.getData(),
                HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_ACCOUNTS, response.getData(),
            response.getTotalCount(), HttpStatus.OK);
    }

    /**
     * <p>
     *   To get list of accounts details.
     * </p>
     *
     * @param searchRequestDto {@link SearchRequestDTO} request data
     * @return {@link SuccessResponse} List of Account entities
     */
    @UserTenantValidation
    @PostMapping("/account-list")
    public SuccessResponse<List<AccountDTO>> getAccounts(@RequestBody SearchRequestDTO searchRequestDto) {
        Logger.logInfo("In Account controller, getting account list");
        ResponseListDTO response = accountService.getAccounts(searchRequestDto);
        if ((Objects.isNull(response.getTotalCount()) || 0L == response.getTotalCount())) {
            return new SuccessResponse(SuccessCode.GET_ACCOUNTS, response.getData(), HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_ACCOUNTS, response.getData(), response.getTotalCount(),
            HttpStatus.OK);
    }

    /**
     * <p>
     *   To add account admin user.
     * </p>
     *
     * @param userDto {@link UserDTO} Account admin user details
     * @return {@link SuccessResponse} User entity
     */
    @UserTenantValidation
    @PostMapping("/user-add")
    public SuccessResponse<User> addAccountAdmin(@RequestBody @Valid UserDetailsDTO userDto) {
        Logger.logInfo("In Account controller, creating an account admin");
        User user = accountService.createAccountAdmin(userDto);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_ADMIN_SAVE, HttpStatus.CREATED, user.getFirstName());
    }

    /**
     * <p>
     *   To update account admin user.
     * </p>
     *
     * @param userDto {@link UserDTO} Updated user details
     * @return {@link SuccessResponse} User entity
     */
    @UserTenantValidation
    @PutMapping("/user-update")
    public SuccessResponse<User> updateAccountAdmin(@RequestBody @Valid UserDetailsDTO userDto) {
        Logger.logInfo("In Account controller, updating an account admin");
        User user = accountService.updateAccountAdmin(modelMapper.map(userDto, User.class));
        return new SuccessResponse<>(SuccessCode.ACCOUNT_ADMIN_UPDATE, HttpStatus.OK, user.getFirstName());
    }

    /**
     * <p>
     *   To delete account admin user.
     * </p>
     *
     * @param commonRequestDto {@link CommonRequestDTO} Request data containing user id and tenantId
     * @return {@link SuccessResponse} User entity
     */
    @UserTenantValidation
    @DeleteMapping("/user-remove")
    public SuccessResponse<User> deleteAccountAdmin(@RequestBody CommonRequestDTO commonRequestDto) {
        Logger.logInfo("In Account controller, removing an account admin");
        accountService.deleteAccountAdmin(commonRequestDto);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_ADMIN_DELETE, HttpStatus.OK);
    }
}
