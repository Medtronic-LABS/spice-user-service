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
     * To get active physical examinations.
     *
     * @return list of PhysicalExamination
     */
    List<PhysicalExamination> findByIsDeletedFalseAndIsActiveTrue();

    /**
     * To get physical examinations by its id's.
     *
     * @param physicalExams Ids
     * @return Set of PhysicialExamination
     */
    Set<PhysicalExamination> getPhysicalExaminationByIds(Set<Long> physicalExams);

}
