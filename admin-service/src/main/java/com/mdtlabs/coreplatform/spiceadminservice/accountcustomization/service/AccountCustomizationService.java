package com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;

/**
 * <p>
 *   This interface maintains the CRUD operations for account customization.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 08, 2023
 *
 */
public interface AccountCustomizationService {

    /**
	 * <p>
	 *   To add a new account customization data.
	 * </p>
	 *
	 * @param accountCustomization {@link AccountCustomization} AccountCustomization Entity
	 * @return {@link AccountCustomization} AccountCustomization Entity
	 */
    public AccountCustomization createAccountCustomization(AccountCustomization accountCustomization);

    /**
     * <p>
     * To get account customization data like screening, enrollment forms and
     * consent data based on conditions such as account id, country id etc.
     * </p>
     *
     * @param customizationRequestDto {@link CustomizationRequestDTO} Customization
     *                                request dto
     * @return {@link AccountCustomization} AccountCustomization entity
     */
    public AccountCustomization getCustomization(CustomizationRequestDTO customizationRequestDto);

    /**
     * <p>
     * Update account customization data like screening, enrollment forms and
     * consent data based on account id and region customization id.
     * </p>
     *
     * @param accountCustomization {@link AccountCustomization} Account
     *                             customization entity
     * @return {@link AccountCustomization} AccountCustomization entity
     */
    public AccountCustomization updateCustomization(AccountCustomization accountCustomization);

    /**
     * <p>
     * To remove the account customization by updating is_deleted field based on id.
     * </p>
     *
     * @param requestData {@link Map} Requested data map
     * @return boolean True or False
     */
    public boolean removeCustomization(Map<String, Object> requestData);

    /**
     * <p>
     * To get account customization list.
     * </p>
     *
     * @param requestData {@link Map} Request data
     * @return {@link List} List of AccountCustomization
     */
    public List<AccountCustomization> getAccountCustomizations(Map<String, Object> requestData);
}
