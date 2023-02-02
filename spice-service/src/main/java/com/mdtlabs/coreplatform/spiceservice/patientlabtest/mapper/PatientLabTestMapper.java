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

@Component
public class PatientLabTestMapper {
    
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
