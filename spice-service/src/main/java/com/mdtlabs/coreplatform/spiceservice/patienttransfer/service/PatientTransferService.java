package com.mdtlabs.coreplatform.spiceservice.patienttransfer.service;

import java.util.Map;

import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTransferRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTransferUpdateRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;

public interface PatientTransferService {

    /**
     * <p>
     * Creates patient transfer
     * </p>
     * 
     * @param CommonRequestDTO requestDTO
     * @return Success response
     */  
    public void createPatientTransfer(PatientTransferRequestDTO patientTransferDto);

    /**
     * <p>
     * Get count for notification 
     * </p>
     * 
     * @param RequestDTO requestDTO
     * @return success response
     */
    public Map<String, Long> getPatientTransferCount(RequestDTO requestDTO);

    /**
     * <p>
     * Get patient transfer list
     * </p>
     * 
     * @param RequestDTO requestDTO
     * @return patient list
     */
    public Map<String, Object> getPatientTransferList(RequestDTO requestDTO);

    /**
     * <p>
     * Validates patient transfer.
     * </p>
     * 
     * @param CommonRequestDTO requestDTO
     * @return Success response
     */
    public Map<String, String> validatePatientTransfer(RequestDTO requestDTO);

    /**
     * <p>
     * Updates patient transfer details
     * </p>
     * 
     * @param PatientTransferUpdateRequestDTO patientTransferDto
     * @return success response
     */
    public void updatePatientTransfer(PatientTransferUpdateRequestDTO patientTransferDto);
}
