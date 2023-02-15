package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;
import java.util.Set;

import com.mdtlabs.coreplatform.common.model.entity.spice.PhysicalExamination;

/**
 * <p>
 * This an interface class for physical examination module you can implemented
 * this class in any class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface PhysicalExaminationService {

	/**
	 * This service retrieves Physical Examination by is delete false and is active true.
	 *
	 * @return Physical Examination List
	 */
	public List<PhysicalExamination> findByIsDeletedFalseAndIsActiveTrue();
	
	/**
	 * This service retrieves Physical Examination by Id.
	 *
	 * @param ids - set of Physical Examination ids
	 * @return Physical Examination Set
	 */
	public Set<PhysicalExamination> getPhysicalExaminationByIds(Set<Long> ids);

    /**
     * <p>
     * This service retrieves Physical Examination by culture.
     * </p>
     *
     * @param cultureId - 
     * @return Physical Examination List
     */
	List<PhysicalExamination> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId);
}
