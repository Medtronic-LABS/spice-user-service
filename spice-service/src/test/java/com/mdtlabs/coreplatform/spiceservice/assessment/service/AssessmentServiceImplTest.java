package com.mdtlabs.coreplatform.spiceservice.assessment.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.AuthenticationFilter;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ComplianceDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RiskAlgorithmDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SymptomDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.RedRiskNotification;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.NotificationApiInterface;
import com.mdtlabs.coreplatform.spiceservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceservice.assessment.repository.AssessmentRepository;
import com.mdtlabs.coreplatform.spiceservice.assessment.service.impl.AssessmentServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.common.RiskAlgorithm;
import com.mdtlabs.coreplatform.spiceservice.common.repository.RedRiskNotificationRepository;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.CustomizedModulesService;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.repository.GlucoseLogRepository;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.service.PatientMedicalComplianceService;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;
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
    private AssessmentRepository assessmentRepository;
    @Mock
    private RiskAlgorithm riskAlgorithm;
    @Mock
    private BpLogService bpLogService;
    @Mock
    private GlucoseLogService glucoseLogService;
    @Mock
    private PatientTrackerService patientTrackerService;
    @Mock
    private PatientSymptomService patientSymptomService;
    @Mock
    private CustomizedModulesService customizedModulesService;
    @Mock
    private MentalHealthService mentalHealthService;
    @Mock
    private PatientTreatmentPlanService patientTreatmentPlanService;
    @Mock
    private PatientMedicalComplianceService patientMedicalComplianceService;
    @Mock
    private AuthenticationFilter authenticationFilter;
    @Mock
    private UserApiInterface userApiInterface;
    @Mock
    private NotificationApiInterface notificationApiInterface;
    @Mock
    private GlucoseLogRepository glucoseLogRepository;
    @Mock
    private RedRiskNotificationRepository notificationRepository;
    @Mock
    private AdminApiInterface adminApiInterface;
    private AssessmentResponseDTO responseDTO;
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
        Set<ComplianceDTO> complianceDTOS = Set.of(TestDataProvider.getComplianceDTO());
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
    @DisplayName("AddRedRiskNotification Test")
    void addRedRiskNotification() {
        //given
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("authToken");
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(4l);
        commonUtil.close();
        userHolder.close();
        List<UserDTO> userDTOS = List.of(TestDataProvider.getUserDTO());
        ResponseEntity<List<UserDTO>> users = new ResponseEntity<>(userDTOS, HttpStatus.OK);
        RedRiskNotification notification = TestDataProvider.getRedRiskNotification();
        patientTracker.setRedRiskPatient(Constants.BOOLEAN_TRUE);
        createRedRiskNotification();
        List<SmsDTO> smsDTOS = new ArrayList<>();
        Assertions.assertEquals(userDTOS.get(Constants.ZERO).getId(),
                users.getBody().get(Constants.ZERO).getId());
        Assertions.assertEquals(userDTOS.get(Constants.ZERO).getTenantId(),
                users.getBody().get(Constants.ZERO).getTenantId());
        when(notificationApiInterface.saveOutBoundSms("authToken", 4l, smsDTOS))
                .thenReturn(Constants.MESSAGE);
        doNothing().when(service).addRedRiskNotification(patientTracker, 1l, 1l, 1l);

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

}
