package com.mdtlabs.coreplatform.spiceservice.metadata.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Unit;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * This interface is responsible for performing database operations between
 * server and Unit entity.
 *
 * @author Niraimathi S created on Jun 30, 2022
 *
 */
@Repository
public interface UnitRepository extends GenericRepository<Unit> {

	/**
	 * Gets list of Units using Name.
	 *
	 * @param   name  unit name
	 * @return  List      List of Unit entities
	 */
	List<Unit> findByNameNotLike(String name);

}
