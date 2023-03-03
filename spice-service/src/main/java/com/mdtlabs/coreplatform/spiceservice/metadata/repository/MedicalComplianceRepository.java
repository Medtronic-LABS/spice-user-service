package com.mdtlabs.coreplatform.spiceservice.metadata.repository;

import java.util.List;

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

	/**
	 * <p>
	 * Gets list of MedicalCompliance entities.
	 * </p>
	 *
	 * @return MedicalCompliance entities List
	 */
    public List<MedicalCompliance> findByIsDeletedFalseAndIsActiveTrue();

}
