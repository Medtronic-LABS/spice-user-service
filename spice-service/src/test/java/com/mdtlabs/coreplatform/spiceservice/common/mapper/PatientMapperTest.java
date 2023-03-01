package com.mdtlabs.coreplatform.spiceservice.common.mapper;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioDataDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.DiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *     PatientMapperTest class used to test all possible positive
 *     and negative cases for all methods and conditions used in PatientMapper class.
 * </p>
 *
 * @author Jaganathan created on Mar 2, 2023
 */
@ExtendWith(MockitoExtension.class)
public class PatientMapperTest {

    @InjectMocks
    private  PatientMapper patientMapper;

    @Test
    @DisplayName("SetPatient Test")
    void setPatient() {
        //given
        BioDataDTO bioDataDTO = null;
        EnrollmentRequestDTO enrollmentRequestDTO = TestDataProvider.getEnrollmentRequestDto();
        Patient patient = TestDataProvider.getPatient();
        //then
        Patient actualPatient = patientMapper.setPatient(bioDataDTO, enrollmentRequestDTO);
        Assertions.assertNull(bioDataDTO);
        Assertions.assertNull(actualPatient.getNationalId());
        Assertions.assertEquals(patient.getSiteId(), actualPatient.getSiteId());
        //given
        bioDataDTO = TestDataProvider.getBioData();
        //then
        actualPatient = patientMapper.setPatient(bioDataDTO, enrollmentRequestDTO);
        Assertions.assertNotNull(bioDataDTO);
        Assertions.assertEquals(patient.getSiteId(), actualPatient.getSiteId());
        Assertions.assertEquals(patient.getNationalId(), actualPatient.getNationalId());
    }

    @Test
    @DisplayName("SetPatientDaignosis Test")
    void setPatientDaignosis() {
        //given
        DiagnosisDTO diagnosisDTO = TestDataProvider.getDiagnosisDTO();
        PatientDiagnosis patientDiagnosis = TestDataProvider.getPatientDiagnosis();
        //then
        PatientDiagnosis actualDiagnosis = patientMapper.setPatientDiagnosis(diagnosisDTO);
        Assertions.assertEquals(patientDiagnosis.getHtnYearOfDiagnosis(), actualDiagnosis.getHtnYearOfDiagnosis());
        Assertions.assertEquals(patientDiagnosis.getHtnPatientType(), actualDiagnosis.getHtnPatientType());
        Assertions.assertEquals(patientDiagnosis.getIsHtnDiagnosis(), actualDiagnosis.getIsHtnDiagnosis());
        Assertions.assertEquals(patientDiagnosis.getIsDiabetesDiagnosis(), actualDiagnosis.getIsDiabetesDiagnosis());
    }

    @Test
    @DisplayName("SetBpLog Test")
    void setBpLog() {
        //given
        BpLog bpLog = TestDataProvider.getBpLog();
        EnrollmentRequestDTO enrollmentRequestDTO = TestDataProvider.getEnrollmentRequestDto();
        bpLog.setCvdRiskLevel(enrollmentRequestDTO.getCvdRiskLevel());
        bpLog.setCvdRiskScore(enrollmentRequestDTO.getCvdRiskScore());
        bpLog.setIsRegularSmoker(enrollmentRequestDTO.getIsRegularSmoker());
        bpLog.setType(Constants.ENROLLMENT);
        bpLog.setLatest(Constants.BOOLEAN_TRUE);
        //then
        BpLog actualBpLog = patientMapper.setBpLog(enrollmentRequestDTO);
        Assertions.assertEquals(bpLog, actualBpLog);
        //given
        enrollmentRequestDTO.getBpLog().setId(1l);
        bpLog.setId(bpLog.getId());
        bpLog.setUpdatedFromEnrollment(Constants.BOOLEAN_TRUE);
        //then
        actualBpLog = patientMapper.setBpLog(enrollmentRequestDTO);
        Assertions.assertEquals(bpLog, actualBpLog);
    }

    @Test
    @DisplayName("SetPatientDetailDTO Test")
    void setPatientDetailDTO() {
        //given
        PatientDetailDTO patientDetailDTO = TestDataProvider.getPatientDetailsDTO();
        Patient patient = TestDataProvider.getPatient();
        Long virtualId = 2l;
        patientDetailDTO.setPatientTrackId(null);
        patientDetailDTO.setSiteId(null);
        //then
        PatientDetailDTO actualPatientDetailDTO = patientMapper.setPatientDetailDto(patient, virtualId);
        Assertions.assertEquals(patientDetailDTO, actualPatientDetailDTO);
        Assertions.assertEquals(patientDetailDTO.getVirtualId(), actualPatientDetailDTO.getVirtualId());
    }

    @Test
    @DisplayName("SetGlucoseLog Test")
    void setGlucoseLog() {
        EnrollmentRequestDTO enrollmentRequestDTO = TestDataProvider.getEnrollmentRequestDto();
        GlucoseLog glucoseLog = enrollmentRequestDTO.getGlucoseLog();
        //then
        GlucoseLog actualGlucoseLog = patientMapper.setGlucoseLog(enrollmentRequestDTO);
        Assertions.assertEquals(glucoseLog, actualGlucoseLog);
        //given
        GlucoseLog otherGlucoseLog = TestDataProvider.getGlucoseLog();
        otherGlucoseLog.setGlucoseValue(22.0);
        otherGlucoseLog.setGlucoseLogId(1l);
        enrollmentRequestDTO.setGlucoseLog(otherGlucoseLog);
        otherGlucoseLog.setType(Constants.ENROLLMENT);
        otherGlucoseLog.setLatest(Constants.BOOLEAN_TRUE);
        //then
        actualGlucoseLog = patientMapper.setGlucoseLog(enrollmentRequestDTO);
        Assertions.assertEquals(otherGlucoseLog, actualGlucoseLog);
    }


    @Test
    @DisplayName("SetPatientTracker Test")
    void setPatientTracker() {
        //given
        EnrollmentRequestDTO enrollmentRequestDTO = TestDataProvider.getEnrollmentRequestDto();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        Site site = TestDataProvider.getSite();
        Patient patient = TestDataProvider.getPatient();
        //then
        PatientTracker actualPatientTracker = patientMapper.setPatientTracker(patient, enrollmentRequestDTO,
                patientTracker, site);
        Assertions.assertEquals(patientTracker, actualPatientTracker);
        //given
        enrollmentRequestDTO.setGlucoseLog(TestDataProvider.getGlucoseLog());
        enrollmentRequestDTO.setProvisionalDiagnosis(List.of(Constants.PROVISIONALDIAGNOSIS));
        //then
        actualPatientTracker = patientMapper.setPatientTracker(patient, enrollmentRequestDTO,
                patientTracker, site);
        Assertions.assertEquals(patientTracker, actualPatientTracker);
    }
}
