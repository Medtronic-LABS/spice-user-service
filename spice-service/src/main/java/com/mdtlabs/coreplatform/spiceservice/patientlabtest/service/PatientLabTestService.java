package com.mdtlabs.coreplatform.spiceservice.patientlabtest.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultResponseDTO;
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
     * This method is to save a list of PatientLabTest Entities.
     *
     * @param patientLabTest PatientLabTest data
     * @return List of patientLabTestEntity
     * @author Niraimathi S
     */
    List<PatientLabTest> createPatientLabTest(PatientLabTestRequestDTO patientLabTest);

    /**
     * This method is for retrieving a list of patientLabTest Entities.
     *
     * @param requestData Request Data
     * @return PatientLabTestResponseDTO Response containing list of PatientLabTest
     * @author Niraimathi S
     */
    PatientLabTestResponseDTO getPatientLabTestList(GetRequestDTO requestData);

    /**
     * This method is used to remove the patientLabTest from the database.
     *
     * @param requestData request date object containing, patientLabTest id and tenant id
     * @return Boolean
     * @author Niraimathi S
     */
    boolean removePatientLabTest(GetRequestDTO requestData);

    /**
     * Updates isReviewed and comments if given based on id and tenantId.
     *
     * @param requestData Request data containing patientLabTestId, patientTrackId, tenantId and review comments.
     * @return No of affected rows
     * @author Niraimathi S
     */
    void reviewPatientLabTest(GetRequestDTO requestData);

    /**
     * Create patient labtest results.
     *
     * @param requestData Request Data
     * @return Created PatientLabTestResults
     * @author Niraimathi S
     */
    List<PatientLabTestResult> createPatientLabTestResult(PatientLabTestResultRequestDTO requestData);

    /**
     * Get patient lab test details with result.
     *
     * @param requestData Request Data
     * @return Response containing the list of patientLabTestResult.
     * @author Niraimathi S
     */
    PatientLabTestResultResponseDTO getPatientLabTestResults(PatientLabTestResultRequestDTO requestData);

    /**
     * Get list of Patient lab test.
     *
     * @param patientTrackId - patient track id
     * @param patinetVisitId - patient visit id
     * @return List - patient lab test list
     */
    List<PatientLabTest> getPatientLabTest(Long patientTrackId, Long patinetVisitId);

    /**
     * Used to get lab test count.
     *
     * @param patientTrackId - patient track id
     * @return int - count
     */
    int getLabtestCount(Long patientTrackId);
}
