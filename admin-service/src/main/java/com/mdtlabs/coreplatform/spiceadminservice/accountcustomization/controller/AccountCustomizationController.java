package com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
 * @author Jeyaharini T A
 */
@RestController
@RequestMapping(value = "/account-customization")
public class AccountCustomizationController {

    @Autowired
    AccountCustomizationService accountCustomizationService;

    /**
     * <p>
     *   This method is used to add a account customization form data.
     * </p>
     *
     * @param accountCustomization {@link AccountCustomization} Account customization entity
     * @return {@link SuccessResponse<AccountCustomization>} Account customization entity
     * @author Jeyaharini T A
     */
    @PostMapping("/create")
        public SuccessResponse<AccountCustomization> addCustomization(@Valid @RequestBody AccountCustomization
                                                                                  accountCustomization) {
        accountCustomizationService.createAccountCustomization(accountCustomization);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_CUSTOMIZATION_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     *   Get the account customization data details such as screening, enrollment and
     *   consent forms based on account id and country id.
     * </p>
     *
     * @param customizationRequestDto {@link CustomizationRequestDTO} Customization request dto
     * @return {@link SuccessResponse<AccountCustomization>} AccountCustomization entity
     * @author Jeyaharini T A
     */
    @PostMapping("/details")
    public SuccessResponse<AccountCustomization> getCustomization(@RequestBody CustomizationRequestDTO
                                                                              customizationRequestDto) {
        return new SuccessResponse<AccountCustomization>(SuccessCode.GET_ACCOUNT_CUSTOMIZATION,
                accountCustomizationService.getCustomization(customizationRequestDto), HttpStatus.OK);
    }

    /**
     * <p>
     *   Update account customization data like screening, enrollment forms and
     *   consent data based on id.
     * </p>
     *
     * @param accountCustomization {@link AccountCustomization} AccountCustomization entity
     * @return {@link SuccessResponse<AccountCustomization>} AccountCustomization entity
     * @author Jeyaharini T A
     */
    @PutMapping("/update")
    public SuccessResponse<AccountCustomization> updateCustomization(@Valid @RequestBody AccountCustomization
                                                                                 accountCustomization) {
        accountCustomizationService.updateCustomization(accountCustomization);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_CUSTOMIZATION_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     *   To remove account customization by updating is_deleted column.
     * </p>
     *
     * @param requestData {@link Map<String, Object>} Requested data
     * @return {@link SuccessResponse<Boolean>} Boolean True or false
     * @author Jeyaharini T A
     */
    @PutMapping("/remove")
    public SuccessResponse<Boolean> removeCustomization(@RequestBody Map<String, Object> requestData) {
        accountCustomizationService.removeCustomization(requestData);
        return new SuccessResponse<>(SuccessCode.ACCOUNT_CUSTOMIZATION_DELETE, HttpStatus.OK);
    }

    /**
     * <p>
     *   Get the list account customization data details such as screening, enrollment and
     *   consent forms based on category id, type and country id.
     * </p>
     *
     * @param requestData  {@link Map<String, Object>} Requested data
     * @return {@link List<AccountCustomization>} List of AccountCustomization entity
     */
    @PostMapping("/static-data/get-list")
    public List<AccountCustomization> getAccountCustomizations(@RequestBody Map<String, Object> requestData) {
        return accountCustomizationService.getAccountCustomizations(requestData);
    }
}
