package com.mdtlabs.coreplatform.spiceservice.patientlabtest.mapper;

import java.util.Objects;

import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTestResult;

/**
 * <p>
 * This class is for mapping the patient lab test related information based on
 * the required condition check and set to entity.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 */
@Component
public class PatientLabTestMapper {
    
    /**
     * Sets patient lab test dto by patient lab test.
     *
     * @param test - entity
     * @param labTestResponse - patient lab test dto
     * @return PatientLabTestDTO - patient lab test dto
     */
    public PatientLabTestDTO setPatientLabTestDto(PatientLabTest test, PatientLabTestDTO labTestResponse){
        labTestResponse.setId(test.getId());
        labTestResponse.setReferredDate(test.getCreatedAt());
        labTestResponse.setIsAbnormal(test.getIsAbnormal());
        labTestResponse.setIsReviewed(test.getIsReviewed());
        labTestResponse.setResultComments(test.getComment());
        labTestResponse.setLabTestId(test.getLabTestId());
        labTestResponse.setLabTestName(test.getLabTestName());
        labTestResponse.setPatientVisitId(test.getPatientVisitId());
        labTestResponse.setResultDate(test.getResultDate());
        return labTestResponse;
    }
    
    /**
     * Sets patient lab test results by patient lab test result dto.
     *
     * @param requestData - patient lab test result request dto
     * @param patientLabTest - entity
     * @param result - patient lab test result dto
     * @param patientLabTestResult - entity
     * @return PatientLabTestResult - entity
     */
    public PatientLabTestResult setPatientLabTestResult(PatientLabTestResultRequestDTO requestData,
            PatientLabTest patientLabTest, PatientLabTestResultDTO result, PatientLabTestResult patientLabTestResult) {
        patientLabTestResult = new PatientLabTestResult();
        patientLabTestResult.setPatientLabTestId(requestData.getPatientLabTestId());
        patientLabTestResult.setLabTestId(patientLabTest.getLabTestId());
        patientLabTestResult.setPatientVisitId(patientLabTest.getPatientVisitId());
        patientLabTestResult.setPatientTrackId(patientLabTest.getPatientTrackId());
        patientLabTestResult.setDisplayName(result.getDisplayName());
        patientLabTestResult.setResultName(result.getName());
        patientLabTestResult.setUnit(result.getUnit());
        patientLabTestResult.setTenantId(requestData.getTenantId());
        patientLabTestResult.setIsAbnormal(
                Objects.isNull(result.getIsAbnormal()) ? Constants.BOOLEAN_FALSE : result.getIsAbnormal());
        patientLabTestResult.setPatientLabTestId(requestData.getPatientLabTestId());
        patientLabTestResult.setLabTestResultId(Long.parseLong(result.getId()));
        patientLabTestResult.setDisplayOrder(result.getDisplayOrder());
        patientLabTestResult.setResultStatus(result.getResultStatus());
        patientLabTestResult.setResultValue(result.getResultValue());
        return patientLabTestResult;
    }
    
    /**
     * Sets patient lab test values by patient lab test result request dto.
     *
     * @param requestData - patient lab test resutl request dto
     * @param patientLabTest - entity
     * @return PatientLabTest - entity
     */
    public PatientLabTest setPatientLabTest(PatientLabTestResultRequestDTO requestData, PatientLabTest patientLabTest){
        patientLabTest.setResultDate(requestData.getTestedOn());
        patientLabTest.setIsReviewed(requestData.getIsReviewed());
        patientLabTest.setComment(requestData.getComment());
        patientLabTest.setTenantId(requestData.getTenantId());
        patientLabTest.setResultUpdateBy(UserContextHolder.getUserDto().getId());
        patientLabTest.setIsAbnormal(requestData.getIsAbnormal());
        return patientLabTest;
    }

}
