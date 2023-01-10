package com.mdtlabs.coreplatform.spiceservice.metadata.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.FormMetaUi;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;

/**
 * This interface is responsible for performing database operations between
 * server and DosageFrequency entity.
 *
 * @author Yoheshwaran
 *
 */
@Repository
public interface FormMetaRepository extends GenericRepository<FormMetaUi> {

	FormMetaUi findByFormNameAndIsDeletedFalse(String formName);

}
