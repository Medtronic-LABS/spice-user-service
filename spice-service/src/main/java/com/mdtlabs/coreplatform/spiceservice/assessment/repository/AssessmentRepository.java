package com.mdtlabs.coreplatform.spiceservice.assessment.repository;

import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientAssessment;
import com.mdtlabs.coreplatform.common.repository.TenantableRepository;

/**
 * <p>
 * This repository interface has the needed customized functions for patient assessment.
 * </p>
 *
 * @author Jeyaharini T A created on Jun 30, 2022
 *
 */
@Repository
public interface AssessmentRepository extends TenantableRepository<PatientAssessment> {
    
}
