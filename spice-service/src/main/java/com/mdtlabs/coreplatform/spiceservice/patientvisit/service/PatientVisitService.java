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
     * <p>
     * This method is used to add patient visit.
     * </p>
     *
     * @param patientVisitDto - common request dto
     * @return Map - patient visit map
     */
    public Map<String, Long> addPatientVisit(CommonRequestDTO patientVisitDto);

    /**
     * <p>
     * This method is used to get patient visit by id.
     * </p>
     *
     * @param id - patient visit id
     * @return PatientVisit - entity
     */
    public PatientVisit getPatientVisitById(Long id);

    /**
     * <p>
     * Retrieves the patientVisit to calculate patient visit dates based on the
     * fields like patient track id, investigation, medical review, and
     * prescription.
     * </p>
     *
     * @param patientTrackId  - patient track id
     * @param isInvestigation - true or false
     * @param isMedicalReview - true or false
     * @param isPrescription  - true or false
     * @return List of PatientVisit Entities
     */
    public List<PatientVisit> getPatientVisitDates(Long patientTrackId, Boolean isInvestigation,
            Boolean isMedicalReview, Boolean isPrescription);

    /**
     * <p>
     * This method is used to get patient visit.
     * </p>
     *
     * @param id       - patient visit id
     * @param tenantId - tenant id
     * @return PatientVisit - entity
     */
    public PatientVisit getPatientVisit(Long id, Long tenantId);

    /**
     * <p>
     * This method updates the patient visit details such as investigation and
     * tenant id based on visit id.
     * </p>
     *
     * @param patientVisit - entity
     * @return Number of rows affected.
     */
    public PatientVisit updatePatientVisit(PatientVisit patientVisit);

    /**
     * <p>
     * This method used to get patient visit dates.
     * </p>
     *
     * @param patientTrackId
     * @return List of PatientVisit entity.
     */
    public List<PatientVisit> getPatientVisitDates(Long patientTrackId);

}
