package com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RegionCustomizationDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.RegionCustomizationService;

/**
 * <p>
 *   This controller class maintains CRUD operation for region customization data.
 * </p>
 *
 * @author Niraimathi S created on Jun 30, 2022
 */
@RestController
@RequestMapping("/region-customization")
public class RegionCustomizationController {

    @Autowired
    private RegionCustomizationService regionCustomizationService;
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     *   This method is used to add a country customization form data.
     * </p>
     *
     * @param regionCustomizationDto {@link RegionCustomization} Region customization entity
     * @return {@link SuccessResponse RegionCustomization} RegionCustomization entity
     */
    @UserTenantValidation
    @PostMapping("/create")
    public SuccessResponse<RegionCustomization> addCustomization(@Valid @RequestBody 
    RegionCustomizationDTO regionCustomizationDto) {
        regionCustomizationService
                .createCustomization(modelMapper.map(regionCustomizationDto, RegionCustomization.class));
        return new SuccessResponse<>(SuccessCode.REGION_CUSTOMIZATION_SAVE, HttpStatus.OK);
    }

    /**
     * <p>
     *   Get the region customization data details such as screening, enrollment and
     *   consent forms based on region organization id.
     * </p>
     *
     * @param customizationRequestDto {@link CustomizationRequestDTO} Customization request dto
     * @return {@link SuccessResponse RegionCustomization} RegionCustomization entity
     */
    @UserTenantValidation
    @PostMapping("/details")
    public SuccessResponse<RegionCustomization> getCustomization(@Valid @RequestBody 
    	CustomizationRequestDTO customizationRequestDto) {
        return new SuccessResponse<>(SuccessCode.GET_REGION_CUSTOMIZATION,
                regionCustomizationService.getCustomization(customizationRequestDto), HttpStatus.OK);
    }

    /**
     * <p>
     *   Update region customization data like screening, enrollment forms and consent
     *   data based on region.
     * </p>
     *
     * @param regionCustomization {@link RegionCustomization}  Region customization entity
     * @return {@link SuccessResponse RegionCustomization} Region customization entity
     */
    @UserTenantValidation
    @PutMapping("/update")
    public SuccessResponse<RegionCustomization> updateCustomization(@Valid @RequestBody 
    RegionCustomizationDTO regionCustomizationDto) {
        regionCustomizationService
                .updateCustomization(modelMapper.map(regionCustomizationDto, RegionCustomization.class));
        return new SuccessResponse<>(SuccessCode.REGION_CUSTOMIZATION_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     *   Gets list of customizations.
     * </p>
     *
     * @param requestData {@link Map} Request data map
     * @return {@link List} List of RegionCustomizations
     */
    @PostMapping("/static-data/get-list/{cultureId}")
    public List<RegionCustomization> getRegionCustomizations(@PathVariable(Constants.CULTURE_ID) long cultureId) {
        return regionCustomizationService.getRegionCustomizations(cultureId);
    }
}
