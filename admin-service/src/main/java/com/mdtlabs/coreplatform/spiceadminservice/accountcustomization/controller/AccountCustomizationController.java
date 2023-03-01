package com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountCustomizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.service.AccountCustomizationService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;


/**
 * <p>
 *   This controller class maintains CRUD operation for account customization
 *   data.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 08, 2023
 */
@RestController
@RequestMapping(value = "/account-customization")
public class AccountCustomizationController {

    @Autowired
    private AccountCustomizationService accountCustomizationService;
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     *   This method is used to add a account customization form data.
     * </p>
     *
     * @param accountCustomizationDto {@link AccountCustomization} Account customization entity
     * @return {@link SuccessResponse} Account customization entity
     */
    @UserTenantValidation
    @PostMapping("/create")
    public SuccessResponse<AccountCustomization> addCustomization(
            @Valid @RequestBody AccountCustomizationDTO accountCustomizationDto) {
        Logger.logInfo("In AccountCustomization controller, Adding an account customization");
        accountCustomizationService
                .createAccountCustomization(modelMapper.map(accountCustomizationDto, AccountCustomization.class));
        return new SuccessResponse<>(SuccessCode.ACCOUNT_CUSTOMIZATION_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     *   Get the account customization data details such as screening, enrollment and
     *   consent forms based on account id and country id.
     * </p>
     *
     * @param customizationRequestDto {@link CustomizationRequestDTO} Customization request dto
     * @return {@link SuccessResponse} AccountCustomization entity
     */
    @UserTenantValidation
    @PostMapping("/details")
    public SuccessResponse<AccountCustomization> getCustomization(
        @RequestBody CustomizationRequestDTO customizationRequestDto) {
        Logger.logInfo("In AccountCustomization controller, fetching an account customization");
        return new SuccessResponse<>(SuccessCode.GET_ACCOUNT_CUSTOMIZATION,
            accountCustomizationService.getCustomization(customizationRequestDto), HttpStatus.OK);
    }

    /**
     * <p>
     *   Update account customization data like screening, enrollment forms and
     *   consent data based on id.
     * </p>
     *
     * @param accountCustomizationDto {@link AccountCustomization} AccountCustomization entity
     * @return {@link SuccessResponse} AccountCustomization entity
     */
    @UserTenantValidation
    @PutMapping("/update")
    public SuccessResponse<AccountCustomization> updateCustomization(
            @Valid @RequestBody AccountCustomizationDTO accountCustomizationDto) {
        Logger.logInfo("In AccountCustomization controller, updating an account customization");
        accountCustomizationService
                .updateCustomization(modelMapper.map(accountCustomizationDto, AccountCustomization.class));
        return new SuccessResponse<>(SuccessCode.ACCOUNT_CUSTOMIZATION_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     *   To remove account customization by updating is_deleted column.
     * </p>
     *
     * @param requestData {@link Map} Requested data
     * @return {@link SuccessResponse} Boolean True or false
     */
    @PutMapping("/remove")
    public SuccessResponse<String> removeCustomization(@RequestBody Map<String, Object> requestData) {
        Logger.logInfo("In AccountCustomization controller, removing an account customization");
        accountCustomizationService.removeCustomization(requestData);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_CUSTOMIZATION_DELETE, HttpStatus.OK);
    }

    /**
     * <p>
     *   Get the list account customization data details such as screening, enrollment and
     *   consent forms based on category id, type and country id.
     * </p>
     *
     * @param requestData  {@link Map} Requested data
     * @return {@link List} List of AccountCustomization entity
     */
    @PostMapping("/static-data/get-list")
    public List<AccountCustomization> getAccountCustomizations(@RequestBody Map<String, Object> requestData) {
        Logger.logInfo("In AccountCustomization controller, fetching an account customization list");
        return accountCustomizationService.getAccountCustomizations(requestData);
    }
}
