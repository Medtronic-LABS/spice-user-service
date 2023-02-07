package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.model.entity.spice.Complaints;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.common.repository.ComplaintsRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.ComplaintsService;

/**
 * <p>
 * This service class contain all the business logic for complaints module and
 * perform all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class ComplaintsServiceImpl extends GenericServiceImpl<Complaints> implements ComplaintsService {
    @Autowired
    ComplaintsRepository complaintsRepository;

    public List<Complaints> findByIsDeletedFalseAndIsActiveTrue() {
        return complaintsRepository.findByIsDeletedFalseAndIsActiveTrue();
    }

    public Set<Complaints> getComplaintsByIds(Set<Long> complaintIds) {
        return complaintsRepository.getComplaintsByIds(complaintIds);
    }

}
