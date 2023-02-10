package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.Complication;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for complication module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface ComplicationService extends GenericService<Complication> {

	/**
	 * This service findBy IsDeletedFalse And IsActiveTrue.
	 *
	 * @return Complications List
	 */
	public List<Complication> findByIsDeletedFalseAndIsActiveTrue();

	/**
	 * <p>
	 * This service findBy IsDeletedFalse And IsActiveTrue and culture id.
	 * </p>
	 *
	 * @return Complications List
	 */
	public List<Complication> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId);

}
