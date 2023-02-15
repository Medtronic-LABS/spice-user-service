package com.mdtlabs.coreplatform.spiceservice.metadata.service;

import java.util.List;
import java.util.Set;

import com.mdtlabs.coreplatform.common.model.entity.spice.Complaints;
import com.mdtlabs.coreplatform.common.service.GenericService;

/**
 * <p>
 * This an interface class for complaints module you can implemented this class
 * in any class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface ComplaintsService extends GenericService<Complaints> {
	
	/**
	 * This service findBy IsDeletedFalse And IsActiveTrue.
	 *
	 * @return Complaints List
	 */
	public List<Complaints> findByIsDeletedFalseAndIsActiveTrue();
	
	/**
	 * This service retrieves complaints by Id.
	 *
	 * @param ids - set of complaint ids
	 * @return Complaints Set
	 */
	public Set<Complaints> getComplaintsByIds(Set<Long> ids);

    /**
     * <p>
	 * This service retrieves complaints by culture id.
     * </p>
	 *
	 * @param cultureId
	 * @return Complaints List
	 */
    List<Complaints> findByCultureIdAndIsDeletedFalseAndIsActiveTrue(Long cultureId);

}
