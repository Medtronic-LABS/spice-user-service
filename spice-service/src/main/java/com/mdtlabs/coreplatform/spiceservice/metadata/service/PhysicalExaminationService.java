package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.PhysicalExamination;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for physical examination module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface PhysicalExaminationService {

	List<PhysicalExamination> findByIsDeletedFalseAndIsActiveTrue();

}
