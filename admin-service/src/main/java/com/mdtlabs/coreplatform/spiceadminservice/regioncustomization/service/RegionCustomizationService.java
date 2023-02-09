package com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;

/**
 * <p>
 *   This service class maintains the CRUD operations for region customization.
 * </p>
 *
 * @author Jeyaharini T A created on Jun 30, 2022
 */
public interface RegionCustomizationService {

    /**
     * <p>
     *   This method is used to add a country customization form data.
     * </p>
     *
     * @param regionCustomization {@link RegionCustomization} Region Customization entity
     * @return {@link RegionCustomization} RegionCustomization entity.
     */
    public RegionCustomization createCustomization(RegionCustomization regionCustomization);

    /**
     * <p>
     *   Get the region customization data details such as screening, enrollment and
     *   consent forms based on region customization id, type and category.
     * </p>
     *
     * @param customizationRequestDto {@link CustomizationRequestDTO} entity
     * @return {@link RegionCustomization} RegionCustomization entity
     */
    public RegionCustomization getCustomization(CustomizationRequestDTO customizationRequestDto);

    /**
     * <p>
     *   Update region customization data like screening, enrollment forms and consent
     *   data based on country id and region customization id.
     * </p>
     *
     * @param regionCustomization {@link RegionCustomization} Region customization entity
     * @return {@link RegionCustomization}  Region customization entity
     */
    public RegionCustomization updateCustomization(RegionCustomization regionCustomization);

    /**
     * <p>
     *   To get list of region customized data.
     * </p>
     *
     * @param requestData {@link Map<String, Object>} Request data containing country Id, tenantId, etc.,
     * @return {@link List<RegionCustomization>} List of RegionCustomization Entity.
     */
    public List<RegionCustomization> getRegionCustomizations(Map<String, Object> requestData);
}
