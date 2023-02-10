package com.mdtlabs.coreplatform.spiceservice.common.mapper;

import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.common.model.dto.spice.FillPrescriptionRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;

/**
 * <p>
 * This is the mapper class to map the entity and POJO class.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 10, 2023
 */
@Component
public class PrescriptionMapper {
    
    /**
     * <p>
     * This method constructs prescription object data to update fill prescription.
     * </p>
     * 
     * @param existingPrescription
     * @param prescription
     * @param requestDto
     * @return Prescription entity
     */
    public Prescription setPrescription(Prescription existingPrescription, Prescription prescription,
            FillPrescriptionRequestDTO requestDto) {
        existingPrescription.setPrescriptionFilledDays(prescription.getPrescriptionFilledDays());
        existingPrescription.setRemainingPrescriptionDays(
                existingPrescription.getRemainingPrescriptionDays() - prescription.getPrescriptionFilledDays());
        existingPrescription.setPatientVisitId(requestDto.getPatientVisitId());
        existingPrescription.setTenantId(requestDto.getTenantId());
        existingPrescription.setPatientTrackId(requestDto.getPatientTrackId());
        return existingPrescription;
    }

}
