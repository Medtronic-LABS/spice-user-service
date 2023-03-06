package com.mdtlabs.coreplatform.spiceservice.patientlabtest.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTestResult;

/**
 * <p>
 * This an interface class for user module you can implemented this class in any
 * class.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
public interface PatientLabTestService {
    
    /**
     * <p>
     * This method is to save a list of Patient lab test entities.
     * </p>
     *
     * @param patientLabTest - patient lab test request dto
     * @return List - list  of patient lab test entity
     */
    public List<PatientLabTest> createPatientLabTest(PatientLabTestRequestDTO patientLabTest);

    /**
     * <p>
     * Fetches the patient lab test information.
     * </p>
     *
     * @param requestData - get request dto
     * @return PatientLabTestResponseDTO - patient lab test response dto
     */
    public PatientLabTestResponseDTO getPatientLabTestList(GetRequestDTO requestData);

    /**
     * <p>
     * This method is used to remove the patientLabTest from the database.
     * </p>
     *
     * @param requestData - get request dto
     * @return Boolean - true or false
     */
    public boolean removePatientLabTest(GetRequestDTO requestData);

    /**
     * <p>
     * Reviews the patient lab test information.
     * </p>
     *
     * @param requestData - get request dto
     */
    public void reviewPatientLabTest(GetRequestDTO requestData);

    /**
     * <p>
     * Create patient lab test results information.
     * </p>
     *
     * @param requestData - patient lab test result request dto
     * @return List - list of patient lab test result
     */
    public List<PatientLabTestResult> createPatientLabTestResult(PatientLabTestResultRequestDTO requestData);

    /**
     * <p>
     * Get patient lab test details with result.
     * </p>
     *
     * @param requestData - patient lab test result request dto
     * @return PatientLabTestResultResponseDTO - patient lab test result response dto
     */
    public PatientLabTestResultResponseDTO getPatientLabTestResults(PatientLabTestResultRequestDTO requestData);

    /**
     * <p>
     * Get list of Patient lab test.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @param patinetVisitId - patient visit id
     * @return List - patient lab test list
     */
    public List<PatientLabTest> getPatientLabTest(Long patientTrackId, Long patinetVisitId);

    /**
     * <p>
     * Used to get lab test count.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @return int - count
     */
    public int getLabtestCount(Long patientTrackId);

    /**
     * <p>
     * Gets list of lab test information.
     * </p>
     *
     * @param requestData - request dto
     * @return List - list of lab test
     */
    public List<LabTest> getLabTest(RequestDTO requestData);

    /**
     * <p>
     * Gets list of lab test results information.
     * </p>
     * 
     * @param labTestId - lab test id
     * @return List - list of lab test result
     */
    public List<LabTestResultDTO> getLabtestResults(Long labTestId);
}
