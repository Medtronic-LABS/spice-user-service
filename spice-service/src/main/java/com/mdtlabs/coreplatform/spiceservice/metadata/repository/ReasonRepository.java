package com.mdtlabs.coreplatform.spiceservice.metadata.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Reason;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * This interface is responsible for performing database operations between
 * server and reason entity.
 *
 * @author Niraimathi S
 *
 */
@Repository
public interface ReasonRepository extends GenericRepository<Reason> {

    /**
     * <p>
	 * Gets list of Reason entities based on isDefault and isDeleted.
     * </p>
	 *
	 * @return List of Reason entities
	 */
    public List<Reason> findByIsDeletedFalseAndIsActiveTrue();

}
