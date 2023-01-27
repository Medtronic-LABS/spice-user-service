package com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.RegionCustomization;

/**
 * <p>
 *   This Repository class contains the needed customized functions for region
 *   customization.
 * </p>
 *
 * @author Jeyaharini T A
 *
 */
@Repository
public interface RegionCustomizationRepository extends JpaRepository<RegionCustomization, Long> {

    public static final String GET_COUNTRY_CUSTOMIZATION_WITH_CONDITIONS = "SELECT regionCustomization "
            + " FROM RegionCustomization AS regionCustomization "
            + " WHERE (regionCustomization.countryId = :countryId) "
            + " AND (:category IS NULL OR regionCustomization.category = :category) "
            + " AND (:type IS NULL OR upper(regionCustomization.type) = upper(:type)) "
            + " AND regionCustomization.isDeleted= :isDeleted ";

    /**
     * <p>
     *   Gets a Region customization by Id.
     * </p>
     *
     * @param id {@link Long} Region customization id
     * @param isDeleted {@link Boolean} True or false
     * @return {@link RegionCustomization} RegionCustomization entity
     * @author Niraimathi S
     */
    public RegionCustomization findByIdAndIsDeleted(Long id, Boolean isDeleted);

    /**
     * <p>
     *   To get a Region customization details with conditions.
     * </p>
     *
     * @param countryId {@link Long} Country id
     * @param category {@link String} Category
     * @param type {@link String} Type
     * @param isDeleted True or false
     * @return {@link RegionCustomization} RegionCustomization entity
     * @author Jeyaharini T A
     */
    @Query(value = GET_COUNTRY_CUSTOMIZATION_WITH_CONDITIONS)
    public RegionCustomization findByCountryIdAndCategoryAndType(@Param("countryId") Long countryId,
                                                                 @Param("category") String category,
                                                                 @Param("type") String type,
                                                                 @Param("isDeleted") boolean isDeleted);

    /**
     * <p>
     *   Gets list of regionCustomization by category and list of types.
     * </p>
     *
     * @param category {@link String} Customization category
     * @param regionCustomizationTypes {@link List<String>} List of region customization types
     * @return {@link List<RegionCustomization>} List of RegionCustomization entity
     * @author Niraimathi S
     */
    public List<RegionCustomization> findByCategoryAndTypeIn(String category, List<String> regionCustomizationTypes);

    /**
     * <p>
     *   Gets list of regionCustomization by list of categories and list of types.
     * </p>
     *
     * @param regionConsentFormTypes {@link List<String>} List of customization categories
     * @param regionCustomizationTypes {@link List<String>} List of region customization types
     * @return {@link List<RegionCustomization>} List of RegionCustomization entity
     * @author Niraimathi S
     */
    public List<RegionCustomization> findByCategoryInAndTypeIn(List<String> regionConsentFormTypes,
                                                               List<String> regionCustomizationTypes);

    /**
     * <p>
     *   Gets list of RegionCustomization by isDefault.
     * </p>
     *
     * @return {@link List<RegionCustomization>} List of RegionCustomization entity
     * @author Niraimathi S
     */
    public List<RegionCustomization> findByIsDefaultTrue();

    /**
     * <p>
     *   Gets a Region customization by Id.
     * </p>
     *
     * @param id {@link Long} Region customization id
     * @return {@link RegionCustomization} RegionCustomization entity
     */
    public RegionCustomization findByIdAndIsDeletedFalse(Long id);
}
