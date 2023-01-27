package com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.repository.AccountCustomizationRepository;
import com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.service.AccountCustomizationService;

/**
 * <p>
 *   This service maintains the CRUD operations for account customization.
 * </p>
 *
 * @author Jeyaharini T A
 */
@Service
public class AccountCustomizationServiceImpl implements AccountCustomizationService {

    @Autowired
    AccountCustomizationRepository accountCustomizationRepository;

    ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    @Override
    public AccountCustomization createAccountCustomization(AccountCustomization accountCustomization) {
        if (Objects.isNull(accountCustomization)) {
            throw new BadRequestException(2003);
        }
        return accountCustomizationRepository.save(accountCustomization);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AccountCustomization getCustomization(CustomizationRequestDTO customizationRequestDto) {
        if (Objects.isNull(customizationRequestDto)) {
            throw new DataNotAcceptableException(2003);
        }
        if (Objects.isNull(customizationRequestDto.getCountryId())) {
            throw new DataNotAcceptableException(2001);
        }
        List<AccountCustomization> accountCustomizations = accountCustomizationRepository.getAccountCustomization(
                customizationRequestDto.getCountryId(), customizationRequestDto.getAccountId(),
                customizationRequestDto.getCategory(), customizationRequestDto.getType(),
                customizationRequestDto.getClinicalWorkflowId(), Constants.BOOLEAN_FALSE);
        if (0 == accountCustomizations.size()) {
            throw new DataNotFoundException(2151);
        }
        return accountCustomizations.get(0);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AccountCustomization updateCustomization(AccountCustomization accountCustomization) {
        if (Objects.isNull(accountCustomization)) {
            throw new BadRequestException(2003);
        }
        AccountCustomization existingAccountCustomization = accountCustomizationRepository
                .findByIdAndIsDeleted(accountCustomization.getId(), Constants.BOOLEAN_FALSE);
        if (Objects.isNull(existingAccountCustomization)) {
            throw new DataNotFoundException(2151);
        }
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(accountCustomization, existingAccountCustomization);
        return accountCustomizationRepository.save(existingAccountCustomization);
    }

    /**
     * {@inheritDoc}
     */
    @Override

    public boolean removeCustomization(Map<String, Object> requestData) {
        Long id = requestData.containsKey("id") ? Long.parseLong(requestData.get("id").toString()) : null;
        if (Objects.isNull(id)) {
            throw new BadRequestException(2003);
        }
        AccountCustomization accountCustomization = accountCustomizationRepository.findByIdAndIsDeleted(id, false);
        if (Objects.isNull(accountCustomization)) {
            throw new DataNotFoundException(2151);
        }
        accountCustomization.setDeleted(true);
        accountCustomizationRepository.save(accountCustomization);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<AccountCustomization> getAccountCustomizations(Map<String, Object> requestData) {
        Long countryId = Long.parseLong(requestData.get("countryId").toString());
        List<String> screenTypes = (List<String>) requestData.get("screenTypes");
        List<String> categories = (List<String>) requestData.get("category");
        return accountCustomizationRepository
                .findByCountryIdAndCategoryInAndTypeIn(countryId, categories, screenTypes);
    }
}
