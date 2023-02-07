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
     * To get active complains.
     *
     * @return List of Complaints
     */
    List<Complaints> findByIsDeletedFalseAndIsActiveTrue();

    /**
     * To get complains by its id's.
     *
     * @param complaints
     * @return Set of Complaints
     */
    Set<Complaints> getComplaintsByIds(Set<Long> complaints);

}
