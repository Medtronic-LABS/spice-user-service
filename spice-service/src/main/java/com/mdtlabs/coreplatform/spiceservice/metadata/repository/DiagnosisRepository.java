package com.mdtlabs.coreplatform.spiceservice.metadata.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.Diagnosis;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * <p>
 * This interface is responsible for performing database operations between
 * server and Diagnosis entity.
 * </p>
 *
 * @author Niraimathi S
 *
 */
@Repository
public interface DiagnosisRepository extends GenericRepository<Diagnosis> {

    /**
	 * <p>
	 * This method is used to get list of Diagnosis entites.
	 * </p>
	 * 
	 * @return List of Diagnosis
	 */
    public List<Diagnosis> findByIsDeletedFalseAndIsActiveTrue();

}
