package com.mdtlabs.coreplatform.spiceservice.metadata.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.annotations.DisableTenantFilter;
import com.mdtlabs.coreplatform.common.model.entity.spice.RiskAlgorithm;

/**
 * This interface is responsible for performing database operations between
 * server and RiksAlgorithm entity.
 *
 * @author Niraimathi S
 *
 */
@Repository
public interface RiskAlgorithmRepository extends JpaRepository<RiskAlgorithm, Long> {

	/**
	 * Gets lsit of RiksAlgorithm by country id.
	 *
	 * @return List of RiskAlgorithm entities
	 */
	List<RiskAlgorithm> findByIsDeletedFalseAndIsActiveTrue();
}
