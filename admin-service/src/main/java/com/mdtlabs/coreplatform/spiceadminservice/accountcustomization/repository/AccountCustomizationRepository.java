package com.mdtlabs.coreplatform.spiceadminservice.accountcustomization.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.AccountCustomization;

/**
 * <p>
 *   This repository interface has the needed customized functions for account
 *   customization.
 * </p>
 *
 * @author Jeyaharini T A
 *
 */
@Repository
public interface AccountCustomizationRepository extends JpaRepository<AccountCustomization, Long> {

    public static final String GET_ACCOUNT_CUSTOMIZATION_WITH_CONDITIONS =
            "SELECT accountcustomization FROM AccountCustomization as accountcustomization "
                    + " WHERE (accountcustomization.countryId = :countryId) "
                    + " AND (:accountId IS NULL OR accountcustomization.accountId = :accountId) "
                    + " AND (:category IS NULL OR accountcustomization.category = :category)"
                    + " AND (:type IS NULL OR upper(accountcustomization.type) = upper(:type))"
                    + " AND (:clinicalWorkflowId IS NULL OR clinical_workflow_id = :clinicalWorkflowId) "
                    + " AND accountcustomization.isDeleted= :isDeleted";

    /**
     * <p>
     *   Gets a Account customization by Id And Is Deleted.
     * </p>
     *
     * @param id {@link Long} Account customization id
     * @param isDeleted {@link Boolean} True or False
     * @return {@link AccountCustomization}  AccountCustomization entity
     * @author Jeyaharini T A
     */
    public AccountCustomization findByIdAndIsDeleted(Long id, Boolean isDeleted);

    /**
     * <p>
     *   To get a Account customization details with conditions.
     * </p>
     *
     * @param countryId {@link Long} Country id
     * @param accountId {@link Long} Account id
     * @param category {@link String} Category
     * @param type {@link String} Type
     * @param clinicalWorkflowId {@link Long} Clinical workflow id
     * @param isDeleted True or false
     * @return {@link AccountCustomization} AccountCustomization entity
     * @author Jeyaharini T A
     */
    @Query(value = GET_ACCOUNT_CUSTOMIZATION_WITH_CONDITIONS)
    public List<AccountCustomization> getAccountCustomization(@Param("countryId") Long countryId,
                                                              @Param("accountId") Long accountId,
                                                              @Param("category") String category,
                                                              @Param("type") String type,
                                                              @Param("clinicalWorkflowId") Long clinicalWorkflowId,
                                                              @Param("isDeleted") boolean isDeleted);

	/**
     * <p>
     *   Gets list by countryID, category list and type list.
     * </p>
     *
     * @param countryId  {@link Long} Country id
     * @param categories {@link List<String>} List of categories
     * @param screenTypes {@link List<String>} List of types
     * @return {@link List<AccountCustomization>} List of AccountCustomization entities
     */
    public List<AccountCustomization> findByCountryIdAndCategoryInAndTypeIn(Long countryId, List<String> categories,
                                                                            List<String> screenTypes);
}
