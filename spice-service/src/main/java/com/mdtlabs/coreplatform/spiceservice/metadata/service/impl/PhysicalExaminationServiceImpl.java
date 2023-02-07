package com.mdtlabs.coreplatform.spiceservice.metadata.service.impl;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.model.entity.spice.PhysicalExamination;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PhysicalExaminationRepository;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.PhysicalExaminationService;

/**
 * <p>
 * This service class contain all the business logic for physical examination
 * module and perform all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class PhysicalExaminationServiceImpl implements PhysicalExaminationService {

    @Autowired
    PhysicalExaminationRepository physicalExaminationRepository;

    public List<PhysicalExamination> findByIsDeletedFalseAndIsActiveTrue() {
        return physicalExaminationRepository.findByIsDeletedFalseAndIsActiveTrue();
    }

    public Set<PhysicalExamination> getPhysicalExaminationByIds(Set<Long> physicalExaminationIds) {
        return physicalExaminationRepository.getPhysicalExaminationByIds(physicalExaminationIds);
    }

}
