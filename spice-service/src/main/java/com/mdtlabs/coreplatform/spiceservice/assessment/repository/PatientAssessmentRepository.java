package com.mdtlabs.coreplatform.spiceservice.assessment.repository;

import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientAssessment;
import com.mdtlabs.coreplatform.common.repository.TenantableRepository;

/**
 * This repository interface has the needed customized functions for patient assessment.
 *
 * @author Jeyaharini T A
 *
 */
@Repository
public interface PatientAssessmentRepository extends TenantableRepository<PatientAssessment> {
    
}
