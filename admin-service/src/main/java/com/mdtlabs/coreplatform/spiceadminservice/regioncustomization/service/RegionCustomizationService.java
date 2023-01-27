package com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.CustomizationRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;

/**
 * <p>
 *   This service class maintains the CRUD operations for region customization.
 * </p>
 *
 * @author Jeyaharini T A
 *
 */
public interface RegionCustomizationService {

    /**
     * <p>
     *   This method is used to add a country customization form data.
     * </p>
     *
     * @param regionCustomization {@link RegionCustomization} Region Customization entity
     * @return {@link RegionCustomization} RegionCustomization entity.
     * @author Niraimathi S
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
     * @author Niraimathi S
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
     * @author Niraimathi S
     */
    public RegionCustomization updateCustomization(RegionCustomization regionCustomization);

    /**
     * <p>
     *   To get list of region customized data.
     * </p>
     *
     * @param requestData {@link Map<String, Object>} Request data containing country Id, tenantId, etc.,
     * @return {@link List<RegionCustomization>} List of RegionCustomization Entity.
     * @author Niraimathi S
     */
    public List<RegionCustomization> getRegionCustomizations(Map<String, Object> requestData);

    /**
     * <p>
     *   Get default customized JSON and add to newly created region.
     * </p>
     *
     * @param organization {@link Organization} organization details
     * @author Niraimathi S
     */
    public void createRegionCustomizedJSON(Organization organization);
}
