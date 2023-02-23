package com.mdtlabs.coreplatform.spiceservice.frequency.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Frequency;

/**
 * This repository maintains connection between database and frequency entity.
 *
 * @since Jun 20, 2022
 * @author Niraimathi S
 */
@Repository
public interface FrequencyRepository extends JpaRepository<Frequency, Long> {
	
	/**
	 * Find list of Frequency by its deleted and active status.
	 *
	 * @return List of Frequency
	 */
	List<Frequency> findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc();

	/**
	 * <p>
	 * Find list of Frequency by its deleted and active status and culture id.
	 * </p>
	 *
	 * @return List of Frequency
	 */
	List<Frequency> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId);
}
