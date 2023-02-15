package com.mdtlabs.coreplatform.spiceservice.common.mapper;

import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalReview;

/**
 * This is the mapper class to map the entity and POJO class.
 *
 * @author Jeyaharini T A created on Feb 06, 2023
 */
@Component
public class PatientMedicalReviewMapper {

    /**
     * Constructs PatientMedicalReview POJO from MedicalReviewDTO POJO
     *
     * @param medicalReviewDto
     * @return PatientMedicalReview
     */
    public PatientMedicalReview setMedicalReviewDto(MedicalReviewDTO medicalReviewDto) {
        PatientMedicalReview patientMedicalReview = new PatientMedicalReview();
        patientMedicalReview.setTenantId(medicalReviewDto.getTenantId());
        patientMedicalReview.setPatientTrackId(medicalReviewDto.getPatientTrackId());
        patientMedicalReview.setPatientVisitId(medicalReviewDto.getPatientVisitId());
        patientMedicalReview.setClinicalNote(medicalReviewDto.getContinuousMedicalReview().getClinicalNote());
        patientMedicalReview
                .setPhysicalExamComments(medicalReviewDto.getContinuousMedicalReview().getPhysicalExamComments());
        patientMedicalReview.setCompliantComments(medicalReviewDto.getContinuousMedicalReview().getComplaintComments());
        return patientMedicalReview;
    }

}
