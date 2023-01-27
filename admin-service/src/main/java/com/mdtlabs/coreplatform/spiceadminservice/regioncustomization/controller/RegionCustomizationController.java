package com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.controller;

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
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.RegionCustomizationService;

/**
 * <p>
 *   This controller class maintains CRUD operation for region customization data.
 * </p>
 *
 * @author Niraimathi S
 */
@RestController
@RequestMapping(value = "/region-customization")
public class RegionCustomizationController {

    @Autowired
    RegionCustomizationService regionCustomizationService;

    /**
     * <p>
     *   This method is used to add a country customization form data.
     * </p>
     *
     * @param regionCustomization {@link RegionCustomization} Region customization entity
     * @return {@link SuccessResponse<RegionCustomization>} RegionCustomization entity
     * @author Niraimathi S
     */
    @PostMapping("/create")
    public SuccessResponse<RegionCustomization> addCustomization(@Valid @RequestBody RegionCustomization
                                                                         regionCustomization) {
        regionCustomizationService.createCustomization(regionCustomization);
        return new SuccessResponse<RegionCustomization>(SuccessCode.REGION_CUSTOMIZATION_SAVE, HttpStatus.OK);
    }

    /**
     * <p>
     *   Get the region customization data details such as screening, enrollment and
     *   consent forms based on region organization id.
     * </p>
     *
     * @param customizationRequestDto {@link CustomizationRequestDTO} Customization request dto
     * @return {@link SuccessResponse<RegionCustomization>} RegionCustomization entity
     * @author Niraimathi S
     */
    @PostMapping("/details")
    public SuccessResponse<RegionCustomization> getCustomization(@RequestBody CustomizationRequestDTO
                                                                         customizationRequestDto) {
        return new SuccessResponse<RegionCustomization>(SuccessCode.GET_REGION_CUSTOMIZATION,
                regionCustomizationService.getCustomization(customizationRequestDto), HttpStatus.OK);
    }

    /**
     * <p>
     *   Update region customization data like screening, enrollment forms and consent
     *   data based on region.
     * </p>
     *
     * @param regionCustomization {@link RegionCustomization}  Region customization entity
     * @return {@link SuccessResponse<RegionCustomization>} Region customization entity
     * @author Niraimathi S
     */
    @PutMapping("/update")
    public SuccessResponse<RegionCustomization> updateCustomization(@Valid @RequestBody RegionCustomization
                                                                            regionCustomization) {
        regionCustomizationService.updateCustomization(regionCustomization);
        return new SuccessResponse<RegionCustomization>(SuccessCode.REGION_CUSTOMIZATION_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     *   Gets list of customizations.
     * </p>
     *
     * @param requestData {@link Map<String, Object>} Request data map
     * @return {@link List<RegionCustomization>} List of RegionCustomizations
     */
    @PostMapping("/static-data/get-list")
    public List<RegionCustomization> getRegionCustomizations(@RequestBody Map<String, Object> requestData) {
        return regionCustomizationService.getRegionCustomizations(requestData);
    }
}
