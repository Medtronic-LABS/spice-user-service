package com.mdtlabs.coreplatform.spiceservice.patient.service;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientAssessment;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalReview;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTransfer;
import com.mdtlabs.coreplatform.spiceservice.assessment.repository.PatientAssessmentRepository;
import com.mdtlabs.coreplatform.spiceservice.medicalreview.repository.MedicalReviewRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttransfer.repository.PatientTransferRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.modelmapper.internal.InheritingConfiguration;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.CustomizedModule;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComorbidity;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComplication;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientCurrentMedication;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientPregnancyDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;
import com.mdtlabs.coreplatform.common.model.entity.spice.RedRiskNotification;
import com.mdtlabs.coreplatform.spiceservice.bplog.repository.BpLogRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientComorbidityRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientComplicationRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientCurrentMedicationRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientDiagnosisRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.RedRiskNotificationRepository;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.repository.CustomizedModuleRepository;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.repository.GlucoseLogRepository;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.repository.MentalHealthRepository;
import com.mdtlabs.coreplatform.spiceservice.patient.repository.PatientPregnancyDetailsRepository;
import com.mdtlabs.coreplatform.spiceservice.patient.repository.PatientRepository;
import com.mdtlabs.coreplatform.spiceservice.patient.service.impl.PatientServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestRepository;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestResultRepository;
import com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.repository.PatientMedicalComplianceRepository;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.repository.PatientNutritionLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.repository.PatientSymptomRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.repository.PatientTreatmentPlanRepository;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.repository.PatientVisitRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionHistoryRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionRepository;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 * PatientServiceImplTest class used to test all possible positive
 * and negative cases for all methods and conditions used in PatientServiceImpl class.
 * </p>
 *
 * @author Jaganathan created on Feb 8, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PatientServiceImplTest {

    @InjectMocks
    private PatientServiceImpl patientService;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private PatientTrackerService patientTrackerService;
    @Mock
    private BpLogRepository bpLogRepository;
    @Mock
    private GlucoseLogRepository glucoseLogRepository;
    @Mock
    private RedRiskNotificationRepository redRiskNotificationRepository;
    @Mock
    private CustomizedModuleRepository customizedModuleRepository;
    @Mock
    private PrescriptionRepository prescriptionRepository;
    @Mock
    private PrescriptionHistoryRepository prescriptionHistoryRepository;
    @Mock
    private PatientLabTestRepository labTestRepository;
    @Mock
    private PatientLabTestResultRepository labTestResultRepository;
    @Mock
    private PatientLifestyleRepository patientLifestyleRepository;
    @Mock
    private PatientNutritionLifestyleRepository nutritionLifestyleRepository;
    @Mock
    private MentalHealthRepository mentalHealthRepository;
    @Mock
    private MedicalReviewRepository medicalReviewRepository;
    @Mock
    private PatientTransferRepository patientTransferRepository;
    @Mock
    private PatientAssessmentRepository patientAssessmentRepository;
    @Mock
    private PatientVisitRepository patientVisitRepository;
    @Mock
    private PatientComorbidityRepository comorbidityRepository;
    @Mock
    private PatientComplicationRepository complicationRepository;
    @Mock
    private PatientCurrentMedicationRepository medicationRepository;
    @Mock
    private PatientDiagnosisRepository diagnosisRepository;
    @Mock
    private PatientMedicalComplianceRepository medicalComplianceRepository;
    @Mock
    private PatientPregnancyDetailsRepository pregnancyRepository;
    @Mock
    private PatientSymptomRepository symptomRepository;
    @Mock
    private PatientTreatmentPlanRepository treatmentPlanRepository;
    @Mock
    private ModelMapper mapper;

    @Test
    @DisplayName("GetPatientBasicDetailsWithIdNUll Test")
    void getPatientBasicDetailsWithTrackIdNull() {
        //given
        CommonRequestDTO requestDTO = new CommonRequestDTO();
        //when
        Assertions.assertNull(requestDTO.getPatientTrackId());
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> patientService.getPatientBasicDetails(requestDTO));
    }

    @Test
    @DisplayName("GetPatientBasicDetailsWithValidId")
    void getPatientBasicDetailsWithValidId() {
        //given
        CommonRequestDTO requestDTO = TestDataProvider.getCommonRequestDTO();
        Patient patient = TestDataProvider.getPatient();
        PatientDetailDTO patientDetailDTO = TestDataProvider.getPatientDetailsDTO();
        //when
        when(patientRepository.findByIdAndIsDeleted(requestDTO.getId(),
                Constants.BOOLEAN_FALSE)).thenReturn(patient);
        when(mapper.map(patient, PatientDetailDTO.class)).thenReturn(patientDetailDTO);
        //then
        PatientDetailDTO actualDetails = patientService.getPatientBasicDetails(requestDTO);
        Assertions.assertEquals(patientDetailDTO, actualDetails);
        Assertions.assertEquals(patientDetailDTO.getPatientStatus(), actualDetails.getPatientStatus());
        Assertions.assertEquals(patientDetailDTO.getPatientTrackId(), actualDetails.getPatientTrackId());
    }

    @Test
    @DisplayName("ListMyPatients Test")
    void listMyPatients() {
        //given
        PatientRequestDTO requestDTO = new PatientRequestDTO();
        ResponseListDTO responseListDTO = new ResponseListDTO();
        //when
        when(patientTrackerService.listMyPatients(requestDTO)).thenReturn(responseListDTO);
        //then
        ResponseListDTO actualResponse = patientService.listMyPatients(requestDTO);
        Assertions.assertEquals(responseListDTO, actualResponse);
        //given
        requestDTO = TestDataProvider.getPatientRequestDTO();
        responseListDTO = TestDataProvider.getResponseListDTO();
        //when
        when(patientTrackerService.listMyPatients(requestDTO)).thenReturn(responseListDTO);
        //then
        actualResponse = patientService.listMyPatients(requestDTO);
        Assertions.assertEquals(responseListDTO, actualResponse);
        Assertions.assertEquals(responseListDTO.getTotalCount(), actualResponse.getTotalCount());
    }

    @Test
    @DisplayName("SearchPatients Test")
    void searchPatients() {
        //given
        PatientRequestDTO requestDTO = new PatientRequestDTO();
        ResponseListDTO responseListDTO = new ResponseListDTO();
        //when
        when(patientTrackerService.searchPatients(requestDTO)).thenReturn(responseListDTO);
        //then
        ResponseListDTO actualResponse = patientService.searchPatients(requestDTO);
        Assertions.assertEquals(responseListDTO, actualResponse);
        //given
        requestDTO = TestDataProvider.getPatientRequestDTO();
        responseListDTO = TestDataProvider.getResponseListDTO();
        //when
        when(patientTrackerService.searchPatients(requestDTO)).thenReturn(responseListDTO);
        //then
        actualResponse = patientService.searchPatients(requestDTO);
        Assertions.assertEquals(responseListDTO, actualResponse);
        Assertions.assertEquals(responseListDTO.getTotalCount(), actualResponse.getTotalCount());
    }

    @Test
    @DisplayName("PatientAdvanceSearch Test")
    void patientAdvanceSearch() {
        //given
        PatientRequestDTO requestDTO = new PatientRequestDTO();
        ResponseListDTO responseListDTO = new ResponseListDTO();
        //when
        when(patientTrackerService.patientAdvanceSearch(requestDTO)).thenReturn(responseListDTO);
        //then
        ResponseListDTO actualResponse = patientService.patientAdvanceSearch(requestDTO);
        Assertions.assertEquals(responseListDTO, actualResponse);
        //given
        requestDTO = TestDataProvider.getPatientRequestDTO();
        responseListDTO = TestDataProvider.getResponseListDTO();
        //when
        when(patientTrackerService.patientAdvanceSearch(requestDTO)).thenReturn(responseListDTO);
        //then
        actualResponse = patientService.patientAdvanceSearch(requestDTO);
        Assertions.assertEquals(responseListDTO, actualResponse);
        Assertions.assertEquals(responseListDTO.getTotalCount(), actualResponse.getTotalCount());
    }

    @ParameterizedTest
    @DisplayName("RemovePatientDetailsWithInvalidId Test")
    @CsvSource({", ", ", 1", "1,"})
    void removePatientDetailsWithInvalidId(Long id, Long patientTrackId) {
        //given
        PatientRequestDTO requestDTO = new PatientRequestDTO();
        requestDTO.setId(id);
        requestDTO.setPatientTrackId(patientTrackId);
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> patientService.removePatientDetails(requestDTO));
    }

    @Test
    @DisplayName("RemovePatientDetailsWithNull Test")
    void removePatientDetailsWithNull() {
        //given
        PatientRequestDTO requestDTO = TestDataProvider.getPatientRequestDTO();
        Patient patient = null;
        Long tenantId = null;
        //when
        when(patientRepository.findByIdAndIsDeletedAndTenantId(requestDTO.getId(),
                Constants.BOOLEAN_FALSE, tenantId)).thenReturn(patient);
        //then
        Assertions.assertThrows(DataNotFoundException.class,
                () -> patientService.removePatientDetails(requestDTO));
    }

    @Test
    @DisplayName("removePatientDetailsWithTrackerNull Test")
    void removePatientDetailsWithTrackerNull() {
        //given
        PatientRequestDTO requestDTO = TestDataProvider.getPatientRequestDTO();
        Patient patient = TestDataProvider.getPatient();
        Long tenantId = 4l;
        PatientTracker patientTracker = null;
        MockedStatic<UserSelectedTenantContextHolder>
                userSelectedTenantContextHolder = mockStatic(UserSelectedTenantContextHolder.class);
        //when
        userSelectedTenantContextHolder.when(UserSelectedTenantContextHolder::get).thenReturn(tenantId);
        when(patientRepository.findByIdAndIsDeletedAndTenantId(requestDTO.getId(),
                Constants.BOOLEAN_FALSE, tenantId)).thenReturn(patient);
        when(patientTrackerService.getPatientTrackerByIdAndStatus(requestDTO.getPatientTrackId(),
                tenantId, Constants.ENROLLED)).thenReturn(patientTracker);
        //then
        Assertions.assertThrows(DataNotFoundException.class,
                () -> patientService.removePatientDetails(requestDTO));
        userSelectedTenantContextHolder.close();
    }

    @Test
    @DisplayName("removePatientDetails Test")
    void removePatientDetails() {
        //given
        PatientRequestDTO requestDTO = TestDataProvider.getPatientRequestDTO();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        patientTracker.setDeleteReason("patient is dead");
        patientTracker.setDeleteOtherReason("Patient is Not Available");
        Long tenantId = 4l;
        Patient patient = TestDataProvider.getPatient();
        Patient exisitingPatient = patient;
        MockedStatic<UserSelectedTenantContextHolder>
                userSelectedTenantContextHolder = mockStatic(UserSelectedTenantContextHolder.class);
        List<BpLog> bpLogsList = List.of(TestDataProvider.getBpLog());
        List<GlucoseLog> glucoseLogs = List.of(TestDataProvider.getGlucoseLog());
        List<RedRiskNotification> redRiskNotifications = List.of(TestDataProvider.getRedRiskNotification());
        List<CustomizedModule> customizedModules = List.of(TestDataProvider.getCustomizedModule());
        List<Prescription> prescriptions = List.of(TestDataProvider.getPrescription());
        List<PrescriptionHistory> prescriptionHistories = List.of(TestDataProvider.getPrescriptionHistory());
        List<PatientLabTest> patientLabTests = List.of(TestDataProvider.getPatientLabTest());
        List<PatientLabTestResult> patientLabTestResults = List.of(TestDataProvider.getPatientLabTestResultData());
        List<PatientLifestyle> patientLifestyles = List.of(TestDataProvider.getPatientLifestyle());
        List<PatientNutritionLifestyle> lifestyles = List.of(TestDataProvider.getPatientNutritionLifeStyle());
        List<MentalHealth> mentalHealths = List.of(TestDataProvider.getMentalHealth());
        List<PatientMedicalReview> medicalReviews = List.of(TestDataProvider.getPatientMedicalReview());
        List<PatientTransfer> patientTransfers = List.of(TestDataProvider.getPatientTransfer());
        List<PatientAssessment> patientAssessments = List.of(TestDataProvider.getPatientAssessment());
        List<PatientVisit> patientVisits = List.of(TestDataProvider.getPatientVisit());
        List<PatientComorbidity> comorbidities = List.of(TestDataProvider.getPatientComorbidity());
        List<PatientComplication> complications = List.of(TestDataProvider.getPatientComplication());
        List<PatientCurrentMedication> currentMedications = List.of(TestDataProvider.getPatientCurrentMedication());
        List<PatientDiagnosis> patientDiagnoses = List.of(TestDataProvider.getPatientDiagnosis());
        List<PatientMedicalCompliance> medicalCompliances = List.of(TestDataProvider.getPatientMedicalCompliance());
        PatientPregnancyDetails pregnancyDetails = TestDataProvider.getPatientPregnancyDetails();
        List<PatientSymptom> patientSymptoms = List.of(TestDataProvider.getPatientSymptom());
        PatientTreatmentPlan treatmentPlan = TestDataProvider.getPatientTreatmentPlan();
        //when
        userSelectedTenantContextHolder.when(UserSelectedTenantContextHolder::get).thenReturn(tenantId);
        when(patientRepository.findByIdAndIsDeletedAndTenantId(requestDTO.getId(),
                Constants.BOOLEAN_FALSE, tenantId)).thenReturn(exisitingPatient);
        when(patientTrackerService.getPatientTrackerByIdAndStatus(requestDTO.getPatientTrackId(),
                tenantId, Constants.ENROLLED)).thenReturn(patientTracker);
        when(patientTrackerService.addOrUpdatePatientTracker(patientTracker)).thenReturn(patientTracker);

        when(bpLogRepository.findBypatientTrackId(requestDTO.getPatientTrackId())).thenReturn(bpLogsList);
        when(bpLogRepository.saveAll(bpLogsList)).thenReturn(bpLogsList);

        when(glucoseLogRepository.findBypatientTrackId(requestDTO.getPatientTrackId())).thenReturn(glucoseLogs);
        when(glucoseLogRepository.saveAll(glucoseLogs)).thenReturn(glucoseLogs);

        when(redRiskNotificationRepository.findByPatientTrackId(requestDTO.getPatientTrackId()))
                .thenReturn(redRiskNotifications);
        when(redRiskNotificationRepository.saveAll(redRiskNotifications)).thenReturn(redRiskNotifications);

        when(customizedModuleRepository.findBypatientTrackId(requestDTO.getPatientTrackId()))
                .thenReturn(customizedModules);
        when(customizedModuleRepository.saveAll(customizedModules)).thenReturn(customizedModules);

        when(prescriptionRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_FALSE)).thenReturn(prescriptions);
        when(prescriptionRepository.saveAll(prescriptions)).thenReturn(prescriptions);

        when(prescriptionHistoryRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(prescriptionHistories);
        when(prescriptionHistoryRepository.saveAll(prescriptionHistories)).thenReturn(prescriptionHistories);

        when(labTestRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(patientLabTests);
        when(labTestRepository.saveAll(patientLabTests)).thenReturn(patientLabTests);

        when(labTestResultRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(patientLabTestResults);
        when(labTestResultRepository.saveAll(patientLabTestResults)).thenReturn(patientLabTestResults);

        when(patientLifestyleRepository.findByPatientTrackId(requestDTO.getPatientTrackId()))
                .thenReturn(patientLifestyles);
        when(patientLifestyleRepository.saveAll(patientLifestyles)).thenReturn(patientLifestyles);

        when(nutritionLifestyleRepository.findByPatientTrackId(requestDTO.getPatientTrackId())).thenReturn(lifestyles);
        when(nutritionLifestyleRepository.saveAll(lifestyles)).thenReturn(lifestyles);

        when(mentalHealthRepository.findBypatientTrackId(requestDTO.getPatientTrackId())).thenReturn(mentalHealths);
        when(mentalHealthRepository.saveAll(mentalHealths)).thenReturn(mentalHealths);

        when(medicalReviewRepository.findByPatientTrackId(requestDTO.getPatientTrackId())).thenReturn(medicalReviews);
        when(medicalReviewRepository.saveAll(medicalReviews)).thenReturn(medicalReviews);

        when(patientTransferRepository.findByPatientTrackId(requestDTO.getPatientTrackId())).thenReturn(patientTransfers);
        when(patientTransferRepository.saveAll(patientTransfers)).thenReturn(patientTransfers);

        when(patientAssessmentRepository.findByPatientTrackId(requestDTO.getPatientTrackId())).thenReturn(patientAssessments);
        when(patientAssessmentRepository.saveAll(patientAssessments)).thenReturn(patientAssessments);

        when(patientVisitRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(patientVisits);
        when(patientVisitRepository.saveAll(patientVisits)).thenReturn(patientVisits);

        when(comorbidityRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(comorbidities);
        when(comorbidityRepository.saveAll(comorbidities)).thenReturn(comorbidities);

        when(complicationRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(complications);
        when(complicationRepository.saveAll(complications)).thenReturn(complications);

        when(medicationRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(currentMedications);
        when(medicationRepository.saveAll(currentMedications)).thenReturn(currentMedications);

        when(diagnosisRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(patientDiagnoses);
        when(diagnosisRepository.saveAll(patientDiagnoses)).thenReturn(patientDiagnoses);

        when(medicalComplianceRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(medicalCompliances);
        when(medicalComplianceRepository.saveAll(medicalCompliances)).thenReturn(medicalCompliances);

        when(pregnancyRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(null);
        when(pregnancyRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(pregnancyDetails);
        when(pregnancyRepository.save(pregnancyDetails)).thenReturn(pregnancyDetails);

        when(symptomRepository.findByPatientTrackIdAndIsDeleted(requestDTO.getPatientTrackId(),
                Constants.BOOLEAN_TRUE)).thenReturn(patientSymptoms);
        when(symptomRepository.saveAll(patientSymptoms)).thenReturn(patientSymptoms);

        when(treatmentPlanRepository.findByPatientTrackId(requestDTO.getPatientTrackId()))
                .thenReturn(List.of(treatmentPlan));
        when(treatmentPlanRepository.save(treatmentPlan)).thenReturn(treatmentPlan);

        when(mapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        when(patientRepository.save(exisitingPatient)).thenReturn(exisitingPatient);
        //then
        Patient actualPatient = patientService.removePatientDetails(requestDTO);
        userSelectedTenantContextHolder.close();
        Assertions.assertEquals(patient, actualPatient);
    }
}
