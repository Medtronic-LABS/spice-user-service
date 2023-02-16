package com.mdtlabs.coreplatform.spiceservice.prescription.service;

import java.io.IOException;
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
     * <p>
     * To create or update a prescription.
     * </p>
     *
     * @param prescriptionRequestDto - entity
     */
    public void createOrUpdatePrescription(@Valid PrescriptionRequestDTO prescriptionRequestDto) throws IOException;

    /**
     * <p>
     * To get the prescriptions.
     * </p>
     *
     * @param prescriptionListRequestDto - entity
     * @return PrescriptionDTO list
     */
    public List<PrescriptionDTO> getPrescriptions(RequestDTO prescriptionListRequestDto);

    /**
     * <p>
     * To list the prescription history data's.
     * </p>
     *
     * @param prescriptionListRequestDto - request dto
     * @return PrescriptionHistoryResponse entity
     */
    public PrescriptionHistoryResponse listPrescriptionHistoryData(RequestDTO prescriptionListRequestDto);

    /**
     * <p>
     * To remove the prescription.
     * </p>
     *
     * @param prescriptionListRequestDto - request dto
     */
    public void removePrescription(RequestDTO prescriptionListRequestDto);

    /**
     * <p>
     * To get fill prescriptions.
     * </p>
     *
     * @param searchRequestDto - search request dto
     * @return list of fill prescriptions
     */
    public List<FillPrescriptionResponseDTO> getFillPrescriptions(SearchRequestDTO searchRequestDto);

    /**
     * <p>
     * To update fill prescription.
     * </p>
     *
     * @param fillPrescriptionRequestDto - entity
     * @return list of fill prescription
     */
    public List<Prescription> updateFillPrescription(FillPrescriptionRequestDTO fillPrescriptionRequestDto);

    /**
     * <p>
     * To get the fill prescription histories.
     * </p>
     *
     * @param searchRequestDto - search request dto
     * @return list of fill prescription history
     */
    public List<PrescriptionHistory> getRefillPrescriptionHistory(SearchRequestDTO searchRequestDto);

    /**
     * <p>
     * To get prescriptions by its patient track id and visit id.
     * </p>
     *
     * @param patientTrackId
     * @param patientVisitId
     * @param isDeleted
     * @return list of Prescription
     */
    public List<Prescription> findByPatientTrackIdAndPatientVisitIdAndIsDeleted(Long patientTrackId, Long patientVisitId,
            boolean isDeleted);

    /**
     * <p>
     * To get the count of prescriptions.
     * </p>
     * @param endDate
     * @param patientTrackId
     * @return int - count of prescriptions
     */
    public int getPrecriptionCount(Date endDate, Long patientTrackId);

    /**
     * <p>
     * To get prescriptions by patient visit id.
     * </p>
     *
     * @param patientVisitId
     * @return list of PrescriptionHistory
     */
    public List<PrescriptionHistory> getPrescriptions(Long patientVisitId);

}
