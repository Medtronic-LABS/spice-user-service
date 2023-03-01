package com.mdtlabs.coreplatform.spiceservice.assessment.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.AuthenticationFilter;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ComplianceDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RiskAlgorithmDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SymptomDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserResponseDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.RedRiskNotification;
import com.mdtlabs.coreplatform.spiceservice.NotificationApiInterface;
import com.mdtlabs.coreplatform.spiceservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceservice.assessment.service.impl.AssessmentServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.common.RiskAlgorithm;
import com.mdtlabs.coreplatform.spiceservice.common.repository.RedRiskNotificationRepository;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.service.PatientMedicalComplianceService;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *     AssessmentServiceImplTest class used to test all possible positive
 *     and negative cases for all methods and conditions used in AssessmentServiceImpl class.
 * </p>
 *
 * @author Jaganathan created on Feb 8, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AssessmentServiceImplTest {

    @InjectMocks()
    private AssessmentServiceImpl assessmentService;
    @Mock
    private AssessmentServiceImpl service;
    @Mock
    private RiskAlgorithm riskAlgorithm;
    @Mock
    private PatientTrackerService patientTrackerService;
    @Mock
    private GlucoseLogService glucoseLogService;
    @Mock
    private AuthenticationFilter authenticationFilter;
    @Mock
    private PatientSymptomService patientSymptomService;
    @Mock
    private PatientMedicalComplianceService patientMedicalComplianceService;
    @Mock
    private NotificationApiInterface notificationApiInterface;
    @Mock
    private RedRiskNotificationRepository notificationRepository;
    @Mock
    private UserApiInterface userApiInterface;
    private AssessmentDTO assessmentDTO = TestDataProvider.getAssessmentDto();
    private PatientTracker patientTracker = TestDataProvider.getPatientTracker();

    @Test
    @DisplayName("AssessmentDTO NullTest")
    void assessmentDTONullCheck() {
        AssessmentDTO assessment = null;
        assertThrows(BadRequestException.class, () -> assessmentService.createAssessment(null));
        Assertions.assertNull(assessment);
        Assertions.assertNotNull(assessmentDTO);

    }

    @Test
    @DisplayName("AssessmentNotNull Test")
    void testAssessmentNotNull() {
        //given
        AssessmentDTO assessment = new AssessmentDTO();
        PatientTracker tracker = new PatientTracker();

        Assertions.assertNotNull(assessmentDTO);
        Assertions.assertEquals(UnitConstants.METRIC, assessmentDTO.getUnitMeasurement());
        Assertions.assertNotNull(assessmentDTO.getPatientTrackId());
        when(patientTrackerService.getPatientTrackerById(assessmentDTO.getPatientTrackId())).thenReturn(patientTracker);
        PatientTracker response = patientTrackerService.getPatientTrackerById(assessmentDTO.getPatientTrackId());
        Assertions.assertEquals(response.getPatientId(), patientTracker.getPatientId());
        Assertions.assertEquals(response.getId(), patientTracker.getId());
        Assertions.assertNull(assessment.getPatientTrackId());
        Assertions.assertNull(assessment.getBpLog());
        //given
        Assertions.assertNotNull(tracker);
        tracker.setCvdRiskLevel(assessmentDTO.getCvdRiskLevel());
        tracker.setCvdRiskScore(assessmentDTO.getCvdRiskScore());
        Assertions.assertNull(assessment.getGlucoseLog());
        Assertions.assertNull(assessment.getPhq4());
        when(patientTrackerService.addOrUpdatePatientTracker(tracker)).thenReturn(patientTracker);
        PatientTracker trackerResponse = patientTrackerService.addOrUpdatePatientTracker(tracker);
        Assertions.assertEquals(tracker.getCvdRiskLevel(), patientTracker.getCvdRiskLevel());
        Assertions.assertEquals(tracker.getCvdRiskScore(), trackerResponse.getCvdRiskScore());
    }

    @Test
    @DisplayName("CreateRedRiskNotification Test")
    void createRedRiskNotification() {
        RedRiskNotification notification = TestDataProvider.getRedRiskNotification();
        when(notificationRepository.save(notification)).thenReturn(notification);
        RedRiskNotification redRiskResponse = assessmentService.createRedRiskNotification(patientTracker,
                notification.getBpLogId(), notification.getGlucoseLogId(), notification.getAssessmentLogId());
        Assertions.assertEquals(notification, redRiskResponse);
        Assertions.assertEquals(notification.getStatus(), redRiskResponse.getStatus());
    }

    @Test
    @DisplayName("CreatePatientCompliances Test")
    void createCompliances() {
        List<ComplianceDTO> complianceDTOS = List.of(TestDataProvider.getComplianceDTO());
        List<PatientMedicalCompliance> patientMedicalCompliances = new ArrayList<>();
        when(patientMedicalComplianceService.addPatientMedicalCompliance(patientMedicalCompliances))
                .thenReturn(patientMedicalCompliances);
        List<PatientMedicalCompliance> medicalCompliances = patientMedicalComplianceService
                .addPatientMedicalCompliance(patientMedicalCompliances);
        List<PatientMedicalCompliance> response = assessmentService.createPatientCompliances(complianceDTOS,1l, 1l, 1l);
        Assertions.assertEquals(medicalCompliances.size(), patientMedicalCompliances.size());
        Assertions.assertEquals(response, medicalCompliances);

    }

    @Test
    @DisplayName("ConstructGlucoseLog Test")
    void constructGlucoseLog() {
        Assertions.assertNotNull(assessmentDTO);
        GlucoseLog glucoseLog = assessmentDTO.getGlucoseLog();
        GlucoseLog glucoseLogResponse = assessmentService.constructGlucoseLog(assessmentDTO);
        Assertions.assertEquals(glucoseLog, glucoseLogResponse);

    }

    @Test
    @DisplayName("ConstructBpLog Test")
    void constructBpLog() {
        Assertions.assertNotNull(assessmentDTO);
        BpLog bpLog = assessmentDTO.getBpLog();
        Assertions.assertNotNull(assessmentDTO.getUnitMeasurement());
        BpLog response = assessmentService.constructBpLog(assessmentDTO, assessmentDTO.getCvdRiskLevel());
        Assertions.assertEquals(bpLog, response);
        Assertions.assertEquals(bpLog.getUnitMeasurement(), assessmentDTO.getUnitMeasurement());
        Assertions.assertEquals(bpLog.getCvdRiskLevel(), assessmentDTO.getCvdRiskLevel());
        assessmentDTO.setUnitMeasurement(null);
        Assertions.assertNull(assessmentDTO.getUnitMeasurement());
        assessmentDTO.setUnitMeasurement(UnitConstants.METRIC);
        Assertions.assertEquals(bpLog.getUnitMeasurement(), assessmentDTO.getUnitMeasurement());
        Assertions.assertNotNull(bpLog.getBpTakenOn());
        bpLog.setBpTakenOn(null);
        Assertions.assertNull(bpLog.getBpTakenOn());
        bpLog.setBpTakenOn(new Date());
    }

    @Test
    @DisplayName("CalculateRiskLevel Test")
    void calculateRiskLevel() {
        String response = "No RiskLevel in Assessment";
        RiskAlgorithmDTO algorithmDTO = TestDataProvider.getRiskAlgorithmDto();
        algorithmDTO.setPatientTrackId(assessmentDTO.getPatientTrackId());
        Assertions.assertNotNull(assessmentDTO.getGlucoseLog());
        algorithmDTO.setGlucoseType(assessmentDTO.getGlucoseLog().getGlucoseType());
        algorithmDTO.setGlucoseValue(assessmentDTO.getGlucoseLog().getGlucoseValue());
        Assertions.assertNotNull(assessmentDTO.getBpLog());
        algorithmDTO.setAvgDiastolic(assessmentDTO.getBpLog().getAvgDiastolic());
        algorithmDTO.setAvgSystolic(assessmentDTO.getBpLog().getAvgSystolic());
        algorithmDTO.setIsPregnant(patientTracker.getIsPregnant());
        algorithmDTO.setRiskLevel(patientTracker.getRiskLevel());
        Assertions.assertNotNull(assessmentDTO.getSymptoms());
        algorithmDTO.setSymptoms(assessmentDTO.getSymptoms()
               .stream().map(SymptomDTO::getSymptomId).collect(Collectors.toSet()));
        when(riskAlgorithm.getRiskLevelInAssessmentDbm(algorithmDTO)).thenReturn(response);
        String riskMessage = assessmentService.calculateRiskLevel(assessmentDTO, patientTracker);
        String actualResponse = riskAlgorithm.getRiskLevelInAssessmentDbm(algorithmDTO);
        Assertions.assertEquals(riskMessage,actualResponse);

    }

    @Test
    @DisplayName("CalculateRiskLevelWithNull Test")
    void calculateRiskLevelWithNullParam() {
        AssessmentDTO assessment = new AssessmentDTO();
        RiskAlgorithmDTO algorithmDTO = new RiskAlgorithmDTO();
        Assertions.assertNull(assessment.getGlucoseLog());
        Assertions.assertNotNull(patientTracker);
        algorithmDTO.setPatientTrackId(assessment.getPatientTrackId());
        when(riskAlgorithm.getRiskLevelInAssessmentDbm(algorithmDTO)).thenReturn("");
        String response = riskAlgorithm.getRiskLevelInAssessmentDbm(algorithmDTO);
        Assertions.assertEquals("", response);

    }

    @Test
    @DisplayName("CreateAssessmentGlucoseLogWithNull Test")
    void createAssessmentGlucoseLogWithNull() {
        //given
        GlucoseLog glucoseLog = null;
        //when
        Assertions.assertThrows(DataNotFoundException.class,
                ()-> assessmentService.createAssessmentGlucoseLog(glucoseLog));

    }

    @Test
    @DisplayName("CreateAssessmentGlucoseLog Test")
    void createAssessmentGlucoseLogTest() {

        //given
        GlucoseLog glucoseLog = TestDataProvider.getGlucoseLog();
        glucoseLog.setType(Constants.ASSESSMENT);
        GlucoseLog exisitingGlucoseLog = glucoseLog;
        //when
        when(glucoseLogService.findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(glucoseLog.getPatientTrackId(),
                Constants.BOOLEAN_FALSE)).thenReturn(exisitingGlucoseLog);
        when(patientTrackerService.getPatientTrackerById(glucoseLog.getPatientTrackId())).thenReturn(patientTracker);
        when(glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_TRUE)).thenReturn(glucoseLog);
        //then
        GlucoseLog actualGlucoseLog = assessmentService.createAssessmentGlucoseLog(glucoseLog);
        Assertions.assertEquals(glucoseLog, actualGlucoseLog);
        Assertions.assertEquals(glucoseLog.getGlucoseLogId(), actualGlucoseLog.getGlucoseLogId());
        //given
        glucoseLog.setBgTakenOn(new Date(28/02/23));
        exisitingGlucoseLog.setBgTakenOn(new Date());
        glucoseLog.setOldRecord(Constants.BOOLEAN_TRUE);
        //when
        when(glucoseLogService.findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(glucoseLog.getPatientTrackId(),
                Constants.BOOLEAN_FALSE)).thenReturn(exisitingGlucoseLog);
        when(glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_TRUE)).thenReturn(glucoseLog);
        when(glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_FALSE)).thenReturn(glucoseLog);
        //then
        actualGlucoseLog = assessmentService.createAssessmentGlucoseLog(glucoseLog);
        Assertions.assertEquals(glucoseLog, actualGlucoseLog);
        Assertions.assertEquals(glucoseLog.getGlucoseLogId(), actualGlucoseLog.getGlucoseLogId());
    }

    @Test
    @DisplayName("AddRedRiskNotification Test")
    void addRedRiskNotification() {
        //given
        List<SmsDTO> smsDTOS = List.of(TestDataProvider.getSmsDTO());
        List<UserResponseDTO> users = List.of(TestDataProvider.getUserResponseDTO());
        Long bpLogId = 1l;
        Long assessmentId = 1l;
        Long glucoseId = 1l;
        ResponseEntity<List<UserResponseDTO>> responseEntity = new ResponseEntity<>(users, HttpStatus.OK);
        TestDataProvider.init();
        patientTracker.setRedRiskPatient(Constants.BOOLEAN_TRUE);
        RedRiskNotification redRiskNotification = TestDataProvider.getRedRiskNotification();
        //when
        when(notificationRepository.save(redRiskNotification)).thenReturn(redRiskNotification);
        TestDataProvider.getStaticMock();
        when(userApiInterface.getUsersByRoleName(Constants.AUTH_TOKEN_SUBJECT,
                1l, Constants.ROLE_RED_RISK_USER)).thenReturn(responseEntity);
        when(notificationApiInterface.saveOutBoundSms(Constants.AUTH_TOKEN_SUBJECT,
                1l, smsDTOS)).thenReturn("");
        assessmentService.addRedRiskNotification(patientTracker, bpLogId, glucoseId, assessmentId);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("CreatePatientSymptoms Test")
    void createPatientSymptoms() {
        //given
        List<PatientSymptom> patientSymptomList = List.of(TestDataProvider.getPatientSymptom());
        SymptomDTO symptomDTO = TestDataProvider.getSymptomDTO();
        List<SymptomDTO> symptomDTOS = List.of(symptomDTO);
        Long bpLogId = 1l;
        Long glucoseLogId = 1l;
        Long assessmentId = 1l;
        Long patientTrackId = 1l;
        //when
        when(patientSymptomService.addPatientSymptoms(patientSymptomList)).thenReturn(patientSymptomList);
        //then
        List<PatientSymptom> actualList = assessmentService.createPatientSymptoms(symptomDTOS,
                bpLogId, glucoseLogId, patientTrackId, assessmentId);
        Assertions.assertEquals(patientSymptomList, actualList);
        //given
        symptomDTO.setType(Constants.HYPERTENSION);
        patientSymptomList.get(0).setType(Constants.HYPERTENSION);
        patientSymptomList.get(0).setBpLogId(1l);
        patientSymptomList.get(0).setGlucoseLogId(null);
        //when
        when(patientSymptomService.addPatientSymptoms(patientSymptomList)).thenReturn(patientSymptomList);
        //then
        actualList = assessmentService.createPatientSymptoms(symptomDTOS,
                bpLogId, glucoseLogId, patientTrackId, assessmentId);
        Assertions.assertEquals(patientSymptomList, actualList);
        //given
        symptomDTO.setType(Constants.OTHER);
        patientSymptomList.get(0).setType(Constants.OTHER);
        patientSymptomList.get(0).setBpLogId(null);
        patientSymptomList.get(0).setGlucoseLogId(null);
        //when
        when(patientSymptomService.addPatientSymptoms(patientSymptomList)).thenReturn(patientSymptomList);
        //then
        actualList = assessmentService.createPatientSymptoms(symptomDTOS,
                bpLogId, glucoseLogId, patientTrackId, assessmentId);
        Assertions.assertEquals(patientSymptomList, actualList);

    }

    @Test
    @DisplayName("ConstructPatientTracker Test")
    void constructPatientTrackerTest() {
        //given
        //then
        PatientTracker actualTracker = assessmentService.constructPatientTracker(patientTracker, assessmentDTO);
        Assertions.assertEquals(patientTracker, actualTracker);
        //given
        assessmentDTO.setPhq4(TestDataProvider.getMentalHealth());
        //then
        actualTracker = assessmentService.constructPatientTracker(patientTracker, assessmentDTO);
        Assertions.assertEquals(patientTracker, actualTracker);
        //given
        assessmentDTO.setBpLog(null);
        assessmentDTO.setGlucoseLog(null);
        assessmentDTO.setPhq4(null);
        patientTracker.setCvdRiskScore(assessmentDTO.getCvdRiskScore());
        patientTracker.setCvdRiskLevel(assessmentDTO.getCvdRiskLevel());
        //then
        actualTracker = assessmentService.constructPatientTracker(patientTracker, assessmentDTO);
        Assertions.assertEquals(patientTracker, actualTracker);

    }

    @Test
    @DisplayName("CreateAssessmentBpLogNullCheck Test")
    void createAssessmentBpLogTest() {
        //given
        BpLog bpLog = null;
        //when
        Assertions.assertThrows(BadRequestException.class,
                () -> assessmentService.createAssessmentBpLog(bpLog));
    }

    @Test
    @DisplayName("CreateAssessmentWithBpLogTrackIdNull Test")
    void createAssessmentWithBpLogTrackIdNull() {
        //given
        BpLog bpLog = TestDataProvider.getBpLog();
        bpLog.setPatientTrackId(null);
        //when
        Assertions.assertThrows(DataNotFoundException.class,
                () -> assessmentService.createAssessmentBpLog(bpLog));
    }

    @ParameterizedTest
    @DisplayName("CreateAssessmentWithBpLogVales Test")
    @CsvSource({",  ,  ", ",  , false", ",  , true", "1,  ,  ", ", 1, ", "1,  , true",", 1, true", "1, 1, "})
    void createAssessmentWithBpLogVales(Integer avgDiastolic, Integer avgSystolic, Boolean isRegularSomker) {
        //given
        BpLog bpLog = new BpLog();
        bpLog.setAvgDiastolic(avgDiastolic);
        bpLog.setAvgSystolic(avgSystolic);
        bpLog.setIsRegularSmoker(isRegularSomker);
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> assessmentService.createAssessmentBpLog(bpLog));
    }
    @Test
    @DisplayName("CreateAssessmentBpLog Test")
    void createAssessmentBpLog() {

    }





}
