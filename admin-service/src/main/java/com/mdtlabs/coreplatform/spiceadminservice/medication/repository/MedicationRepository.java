package com.mdtlabs.coreplatform.spiceadminservice.medication.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.spice.Medication;

/**
 * <p>
 * This class is a repository class to establish communication between database
 * and server side.
 * </p>
 *
 * @author Niraimathi S created on Jun 30, 2022
 *
 */
@Repository
public interface MedicationRepository extends JpaRepository<Medication, Long> {

	public static final String GET_ALL_MEDICATIONS = "select * from medication_country_detail "
		+ "as medication where (:countryId is null or medication.country_id=:countryId) "
		+ "and medication.tenant_id=:tenantId and medication.is_deleted=false AND medication.is_active=true "
		+ "and (:searchTerm is null or lower(medication.medication_name) LIKE "
		+ "CONCAT('%',lower(:searchTerm),'%'))";

	public static final String GET_MEDICATION_BY_MEDICATION_NAME = "select medication from Medication "
		+ "as medication where lower(medication.medicationName) LIKE CONCAT('%',lower(:searchTerm),'%') "
		+ " AND medication.countryId=:countryId AND medication.isDeleted=false AND medication.isActive=true"
		+ " ORDER BY medication.medicationName ASC,medication.updatedAt DESC";

	public static final String GET_MEDICATION_BY_MANDATORY_FIELDS = "select medication from Medication "
		+ "as medication where (:countryId is null or medication.countryId=:countryId)"
		+ " AND (:medicationName is null or medication.medicationName=:medicationName) "
		+ " AND (:classificationId is null or medication.classificationId=:classificationId)"
		+ " AND (:brandId is null or medication.brandId=:brandId) AND (:dosageFormId is null or "
        + " medication.dosageFormId=:dosageFormId) AND medication.isDeleted=false AND medication.isActive=true"
        + " AND medication.tenantId=:tenantId";
	
    public static final String GET_OTHER_MEDICATION = "select * from medication_country_detail as medication "
        + "where medication.country_id = :countryId AND medication.brand_name = :brandName AND"
        + " medication.medication_name = :medicationName AND medication.classification_name = :classificationName "
        + " AND medication.dosage_form_name = :dosageFormName AND medication.is_deleted=false AND "
        + "medication.is_active=true limit 1";

	/**
	 * <p>
	 * This method is used to get all medications details.
	 * </p>
	 *
	 * @param countryId - country id
	 * @param pageable  - pageable
	 * @return List of Medication Entities
	 */
	@Query(value = GET_ALL_MEDICATIONS, nativeQuery = true)
	public Page<Medication> getAllMedications(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
		@Param(Constants.COUNTRY_ID) Long countryId, 
		@Param(Constants.TENANT_PARAMETER_NAME) Long tenantId, Pageable pageable);

	/**
	 * <p>
	 * This method retrives a single Medicaiton details using mandatory fields.
	 * </p>
	 *
	 * @param classification - classification
	 * @param brand          - brand
	 * @param dosageForm     - dosage form
	 * @param country        - country form
	 * @param name           - medication name
	 * @return Medication Entity
	 */
	@Query(value = GET_MEDICATION_BY_MANDATORY_FIELDS)
	public Medication getMedicationByFieldsAndTenantId(@Param("classificationId") long classification,
		@Param("brandId") long brand, @Param("dosageFormId") long dosageForm, 
		@Param(Constants.COUNTRY_ID) long country,
		@Param("medicationName") String name, @Param("tenantId") Long tenantId);

	/**
	 * <p>
	 * Searches a medication based on the given condition.
	 * </p>
	 *
	 * @param searchTerm - search term
	 * @param countryId  - country id
	 * @return List of medication entities
	 */
	@Query(value = GET_MEDICATION_BY_MEDICATION_NAME)
    public List<Medication> searchMedications(@Param(Constants.SEARCH_TERM_FIELD) String searchTerm,
		@Param(Constants.COUNTRY_ID) Long countryId);

	/**
	 * <p>
	 * This method retrives a single Medicaiton details using medicationId.
	 * </p>
	 *
	 * @param id        - medication id
	 * @param isDeleted - true or false
	 * @return Medication entity.
	 */
    public Medication getMedicationByIdAndIsDeletedAndTenantIdAndIsActiveTrue(Long id, boolean isDeleted,
        Long tenantId);

	/**
	 * <p>
	 * To get other medication details.
	 * </p>
	 *
	 * @param countryId          - country id
	 * @param medicationName     - medication name
	 * @param brandName          - brand name
	 * @param classificationName - classification name
	 * @param dosageFormName     - dosage form name
	 * @return Medication entity
	 */
	@Query(value = GET_OTHER_MEDICATION, nativeQuery = true)
	public Medication getOtherMedication(@Param(Constants.COUNTRY_ID) long countryId,
		@Param("medicationName") String medicationName, @Param("brandName") String brandName,
		@Param("classificationName") String classificationName, @Param("dosageFormName") String dosageFormName);

	/**
	 * <p>
	 * Gets a medication based on its id and tenantId.
	 * </p>
	 *
	 * @param id       medication id
	 * @param tenantId tenant id
	 * @return Medication Entity
	 */
	public Medication findByIdAndIsDeletedFalseAndTenantId(Long id, Long tenantId);
}
