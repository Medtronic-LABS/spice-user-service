package com.mdtlabs.coreplatform.spiceservice.assessment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientAssessment;

/**
 * <p>
 * This repository interface has the needed customized functions for patient assessment.
 * </p>
 *
 * @author Jeyaharini T A created on Jun 30, 2022
 *
 */
@Repository
public interface PatientAssessmentRepository extends JpaRepository<PatientAssessment, Long> {

    /**
     * <p>
     * Get list of AssessmentRepository by patientTracker.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return AssessmentRepository entity
     */
    public List<PatientAssessment> findByPatientTrackId(long patientTrackId);
}
