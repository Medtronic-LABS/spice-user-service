package com.mdtlabs.coreplatform.spiceservice.patientvisit.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;

/**
 * <p>
 * This an interface class for patient visit module you can implemented this
 * class in any class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface PatientVisitService {

    /**
     * This method is used to add patient visit.
     *
     * @param patientVisitDto - common request dto
     * @return Map - patient visit map
     */
    public Map<String, Long> addPatientVisit(CommonRequestDTO patientVisitDto);

    /**
     * This method is used to get patient visit by id.
     *
     * @param id - patient visit id
     * @return PatientVisit - entity
     */
    public PatientVisit getPatientVisitById(Long id);

    /**
     * Retrieves the patientVisit to calculate patient visit dates based on the
     * fields like patientTrackId, isInvestigation, isMedicalReview and
     * isPrescription.
     *
     * @param patientTrackId  - patient track id
     * @param isInvestigation - true or false
     * @param isMedicalReview - true or false
     * @param isPrescription  - true or false
     * @return List of PatientVisit Entities
     * @author Niraimathi S
     */
    public List<PatientVisit> getPatientVisitDates(Long patientTrackId, Boolean isInvestigation,
            Boolean isMedicalReview, Boolean isPrescription);

    /**
     * This method is used to get patient visit.
     *
     * @param id       - patient visit id
     * @param tenantId - tenant id
     * @return PatientVisit - entity
     */
    public PatientVisit getPatientVisit(Long id, Long tenantId);

    /**
     * This method updates the PatientVisit details such as isInvestigation and
     * tenantId based on visitId.
     *
     * @param patientVisit - entity
     * @return Number of rows affected.
     * @author Niraimathi S
     */
    public PatientVisit updatePatientVisit(PatientVisit patientVisit);

    /**
     * This method used to get patient visit dates.
     *
     * @param patientTrackId
     * @return
     */
    public List<PatientVisit> getPatientVisitDates(Long patientTrackId);

}
