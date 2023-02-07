package com.mdtlabs.coreplatform.spiceservice.prescription.service;

import java.util.Date;
import java.util.List;

import javax.validation.Valid;

import com.mdtlabs.coreplatform.common.model.dto.spice.FillPrescriptionRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.FillPrescriptionResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionHistoryResponse;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;

/**
 * <p>
 * This an interface class for user module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface PrescriptionService {

    /**
     * To create or update a prescription.
     *
     * @param prescriptionRequestDto - entity
     * @return List of prescription
     */
    public List<Prescription> createOrUpdatePrescription(@Valid PrescriptionRequestDTO prescriptionRequestDto);

    /**
     * To get the prescriptions.
     *
     * @param prescriptionListRequestDto - entity
     * @return PrescriptionDTO list
     */
    public List<PrescriptionDTO> getPrescriptions(RequestDTO prescriptionListRequestDto);

    /**
     * To list the prescription history data's.
     *
     * @param prescriptionListRequestDto - request dto
     * @return PrescriptionHistoryResponse entity
     */
    public PrescriptionHistoryResponse listPrescriptionHistoryData(RequestDTO prescriptionListRequestDto);

    /**
     * To remove the prescription.
     *
     * @param prescriptionListRequestDto - request dto
     * @return boolean value true
     */
    public boolean removePrescription(RequestDTO prescriptionListRequestDto);

    /**
     * To get fill prescriptions.
     *
     * @param searchRequestDto - search request dto
     * @return list of fill prescriptions
     */
    public List<FillPrescriptionResponseDTO> getFillPrescriptions(SearchRequestDTO searchRequestDto);

    /**
     * To update fill prescription.
     *
     * @param fillPrescriptionRequestDto - entity
     * @return list of fill prescription
     */
    public List<Prescription> updateFillPrescription(FillPrescriptionRequestDTO fillPrescriptionRequestDto);

    /**
     * To get the fill prescription histories.
     *
     * @param searchRequestDto - search request dto
     * @return list of fill prescription history
     */
    public List<PrescriptionHistory> getRefillPrescriptionHistory(SearchRequestDTO searchRequestDto);

    /**
     * To get prescriptions by its patient track id and visit id
     *
     * @param patientTrackId
     * @param patientVisitId
     * @param isDeleted
     * @return list of Prescription
     */
    List<Prescription> findByPatientTrackIdAndPatientVisitIdAndIsDeleted(Long patientTrackId, Long patientVisitId,
            boolean isDeleted);

    /**
     * To get the count of prescriptions
     *
     * @param endDate
     * @param patientTrackId
     * @return int - count of prescriptions
     */
    int getPrecriptionCount(Date endDate, Long patientTrackId);

    /**
     * To get prescriptions by patient visit id.
     *
     * @param patientVisitId
     * @return list of PrescriptionHistory
     */
    public List<PrescriptionHistory> getPrescriptions(Long patientVisitId);

}
