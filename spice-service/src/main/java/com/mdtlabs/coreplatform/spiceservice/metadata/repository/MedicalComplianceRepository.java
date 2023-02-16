package com.mdtlabs.coreplatform.spiceservice.metadata.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.MedicalCompliance;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * This interface is responsible for performing database operations between
 * server and MedicalCompliance entity.
 *
 * @author Niraimathi S
 *
 */
@Repository
public interface MedicalComplianceRepository extends GenericRepository<MedicalCompliance> {

    public static final String GET_MEDICAL_COMPLIANCE_BY_CULTURE = " select medicalCompliance from MedicalCompliance medicalCompliance where medicalCompliance.cultureId = :cultureId Order "
    + "by medicalCompliance.displayOrder ASC";

	/**
	 * <p>
	 * Gets list of MedicalCompliance entities based on culture id.
	 * </p>
	 *
	 * @return MedicalCompliance entities List
	 */
    @Query(value = GET_MEDICAL_COMPLIANCE_BY_CULTURE)
    List<MedicalCompliance> getMedicalComplianceByCulture(Long cultureId);

	/**
	 * <p>
	 * Gets list of MedicalCompliance entities.
	 * </p>
	 *
	 * @return MedicalCompliance entities List
	 */
    public List<MedicalCompliance> findByIsDeletedFalseAndIsActiveTrue();

}
