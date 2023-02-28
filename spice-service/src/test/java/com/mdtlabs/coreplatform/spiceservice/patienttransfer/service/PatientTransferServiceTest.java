package com.mdtlabs.coreplatform.spiceservice.patienttransfer.service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTransferRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTransferUpdateRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.User;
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
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTransfer;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;
import com.mdtlabs.coreplatform.common.model.entity.spice.RedRiskNotification;
import com.mdtlabs.coreplatform.common.model.enumeration.spice.PatientTransferStatus;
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
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestRepository;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestResultRepository;
import com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.repository.PatientMedicalComplianceRepository;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.repository.PatientNutritionLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.repository.PatientSymptomRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.repository.PatientTrackerRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttransfer.repository.PatientTransferRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttransfer.service.impl.PatientTransferServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.repository.PatientTreatmentPlanRepository;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.repository.PatientVisitRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionHistoryRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionRepository;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.jdbc.support.JdbcUtils;

import javax.sql.DataSource;
import javax.xml.bind.annotation.W3CDomHandler;
import java.sql.JDBCType;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <p>
 * Patient Transfer Service Test is used to test each method by providing
 * fake value as input and verify the output value, which is
 * expected.
 * </p>
 *
 * @author JohnKennedy created on Feb 23, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PatientTransferServiceTest {

    @InjectMocks
    private PatientTransferServiceImpl patientTransferService;

    @Mock
    private PatientTransferRepository patientTransferRepository;

    @Mock
    private PatientTrackerRepository patientTrackerRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private GlucoseLogRepository glucoseLogRepository;

    @Mock
    private BpLogRepository bpLogRepository;

    @Mock
    private RedRiskNotificationRepository redRiskNotificationRepository;

    @Mock
    private CustomizedModuleRepository customizedModuleRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private PrescriptionHistoryRepository prescriptionHistoryRepository;

    @Mock
    private PatientLabTestRepository patientLabTestRepository;

    @Mock
    private PatientLabTestResultRepository patientLabTestResultRepository;

    @Mock
    private PatientLifestyleRepository patientLifestyleRepository;

    @Mock
    private PatientNutritionLifestyleRepository patientNutritionLifestyleRepository;

    @Mock
    private MentalHealthRepository mentalHealthRepository;

    @Mock
    private PatientVisitRepository patientVisitRepository;

    @Mock
    private PatientComorbidityRepository patientComorbidityRepository;

    @Mock
    private PatientComplicationRepository patientComplicationRepository;

    @Mock
    private PatientCurrentMedicationRepository patientCurrentMedicationRepository ;

    @Mock
    private PatientDiagnosisRepository patientDiagnosisRepository;

    @Mock
    private PatientMedicalComplianceRepository patientMedicalComplianceRepository;

    @Mock
    private PatientPregnancyDetailsRepository patientPregnancyDetailsRepository;

    @Mock
    private PatientSymptomRepository patientSymptomRepository;

    @Mock
    private PatientTreatmentPlanRepository patientTreatmentPlanRepository;

    @Mock
    private DataSource dataSource;
    @Mock
    SimpleJdbcCall simpleJdbcCall;

    @Test
    void createPatientTransfer() {
        //given
        PatientTransferRequestDTO patientTransferDto = TestDataProvider.getPatientTransferRequestDTO();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        PatientTransfer patientTransfer = new PatientTransfer();
        patientTransfer.setPatientTracker(new PatientTracker(1L));
        patientTransfer.setTransferSite(new Site(patientTransferDto.getTransferSite()));
        patientTransfer.setOldSite(new Site(patientTransferDto.getOldSite()));
        patientTransfer.setTransferTo(new User(patientTransferDto.getTransferTo()));
        patientTransfer.setTransferBy(new User(1L));
        patientTransfer.setTransferReason(patientTransferDto.getTransferReason());
        patientTransfer.setTransferStatus(PatientTransferStatus.PENDING);
        patientTransfer.setTenantId(1L);
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(patientTrackerRepository.findByIdAndIsDeleted(1L, Boolean.FALSE)).thenReturn(patientTracker);
        when(patientTransferRepository.findByPatientTrackIdAndTransferStatus(1L,
                PatientTransferStatus.PENDING)).thenReturn(null);
        when(patientTransferRepository.save(patientTransfer)).thenReturn(patientTransfer);

        //then
        patientTransferService.createPatientTransfer(patientTransferDto);
        verify(patientTransferRepository, atLeastOnce()).save(patientTransfer);
        TestDataProvider.cleanUp();
    }

    @Test
    void toVerifyCreatePatientTransfer() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        patientTracker.setPatientStatus(Constants.SCREENED);

        //when
        when(patientTrackerRepository.findByIdAndIsDeleted(1L, Boolean.FALSE)).thenReturn(patientTracker);

        //then
        assertThrows(DataNotAcceptableException.class, () -> {
            patientTransferService.validatePatientTransfer(requestDTO);
        });
    }

    @Test
    void DataNotAcceptableException() {
        //given
        RequestDTO requestDto = new RequestDTO();
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        PatientTracker patient = null;
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        patientTracker.setPatientStatus(Constants.SCREENED);
        PatientTracker tracker = TestDataProvider.getPatientTracker();
        PatientTransfer patientTransfer = TestDataProvider.getPatientTransfer();

        //when
        when(patientTrackerRepository.findByIdAndIsDeleted(1L, Boolean.FALSE)).thenReturn(patient);
        when(patientTrackerRepository.findByIdAndIsDeleted(2L, Boolean.FALSE)).thenReturn(patientTracker);
        when(patientTrackerRepository.findByIdAndIsDeleted(3L, Boolean.FALSE)).thenReturn(tracker);
        when(patientTransferRepository.findByPatientTrackIdAndTransferStatus(1L,
                PatientTransferStatus.PENDING)).thenReturn(patientTransfer);

        //then
        assertThrows(DataNotAcceptableException.class, () -> {
            patientTransferService.validatePatientTransfer(requestDto);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            patientTransferService.validatePatientTransfer(requestDTO);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            patientTransferService.validatePatientTransfer(requestDTO);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            patientTransferService.validatePatientTransfer(requestDTO);
        });
    }

    @Test
    void toVerifyValidatePatientTransfer() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();

        //when
        when(patientTrackerRepository.findByIdAndIsDeleted(2L, Boolean.FALSE)).thenReturn(null);

        //then
        assertThrows(DataNotAcceptableException.class, () -> {
            patientTransferService.validatePatientTransfer(requestDTO);
        });
    }

    @Test
    void toVerifyValidatePatientTransferWithNull() {
        //given
        PatientTransfer patientTransfer = TestDataProvider.getPatientTransfer();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        RequestDTO requestDTO = TestDataProvider.getRequestDto();

        //when
        when(patientTrackerRepository.findByIdAndIsDeleted(1L, Boolean.FALSE)).thenReturn(patientTracker);
        when(patientTransferRepository.findByPatientTrackIdAndTransferStatus(1L,
                PatientTransferStatus.PENDING)).thenReturn(patientTransfer);

        //then
        assertThrows(DataNotAcceptableException.class, () -> {
            patientTransferService.validatePatientTransfer(requestDTO);
        });
    }

    @Test
    void getPatientTransferCount() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(patientTransferRepository.getPatientTransferCount(1L, 1L)).thenReturn(1L);

        //then
        Map<String, Long> patientTransferCount = patientTransferService.getPatientTransferCount(requestDTO);
        TestDataProvider.cleanUp();
        Assertions.assertNotNull(patientTransferCount);
    }

    @Test
    void toVerifyGetPatientTransferCount() {
        //given
        RequestDTO requestDTO = new RequestDTO();

        //then
        assertThrows(DataNotAcceptableException.class, () -> {
            patientTransferService.getPatientTransferCount(requestDTO);
        });
    }

    @Test
    void getPatientTransferList() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        TestDataProvider.init();
        List<PatientTransfer> incomingList = List.of(TestDataProvider.getPatientTransfer());
        List<PatientTransfer> outgoingList = List.of(TestDataProvider.getPatientTransfer());

        //when
        TestDataProvider.getStaticMock();
        when(patientTransferRepository.getIncomingList(1L, 1L, PatientTransferStatus.PENDING))
                .thenReturn(incomingList);
        when(patientTransferRepository.getOutgoingList(1L, 1L)).thenReturn(outgoingList);

        //then
        Map<String, Object> patientTransferList = patientTransferService.getPatientTransferList(requestDTO);
        TestDataProvider.cleanUp();
        Assertions.assertNotNull(patientTransferList);
    }

    @Test
    void toVerifyGetPatientTransferList() {
        //given
        RequestDTO requestDTO = new RequestDTO();

        //then
        assertThrows(DataNotAcceptableException.class, () -> {
            patientTransferService.getPatientTransferList(requestDTO);
        });
    }

    @Test
    void updatePatientTransferRemoved() {
        //given
        PatientTransferUpdateRequestDTO patientTransferDto = TestDataProvider.getPatientTransferUpdateRequestDTO();
        patientTransferDto.setTransferStatus(PatientTransferStatus.REMOVED);
        PatientTransfer patientTransfer = TestDataProvider.getPatientTransfer();
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(patientTransferRepository.findByIdAndIsDeleted(patientTransferDto.getId(), Boolean.FALSE))
                .thenReturn(patientTransfer);
        when(patientTransferRepository.save(patientTransfer)).thenReturn(patientTransfer);

        //then
        patientTransferService.updatePatientTransfer(patientTransferDto);
        verify(patientTransferRepository, atLeastOnce()).findByIdAndIsDeleted(patientTransferDto.getId(),
                Boolean.FALSE);
        verify(patientTransferRepository, atLeastOnce()).save(patientTransfer);
        TestDataProvider.cleanUp();
    }

    @Test
    void updatePatientTransferRejected() {
        //given
        PatientTransferUpdateRequestDTO patientTransferDto = TestDataProvider.getPatientTransferUpdateRequestDTO();
        patientTransferDto.setTransferStatus(PatientTransferStatus.REJECTED);
        patientTransferDto.setRejectReason("rejected");
        PatientTransfer patientTransfer = TestDataProvider.getPatientTransfer();
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(patientTransferRepository.findByIdAndIsDeleted(patientTransferDto.getId(), Boolean.FALSE))
                .thenReturn(patientTransfer);
        when(patientTransferRepository.save(patientTransfer)).thenReturn(patientTransfer);

        //then
        patientTransferService.updatePatientTransfer(patientTransferDto);
        verify(patientTransferRepository, atLeastOnce()).findByIdAndIsDeleted(patientTransferDto.getId(),
                Boolean.FALSE);
        verify(patientTransferRepository, atLeastOnce()).save(patientTransfer);
        TestDataProvider.cleanUp();
    }

    @Test
    void updatePatientTransferCanceled() {
        //given
        PatientTransferUpdateRequestDTO patientTransferDto = TestDataProvider.getPatientTransferUpdateRequestDTO();
        patientTransferDto.setTransferStatus(PatientTransferStatus.CANCELED);
        PatientTransfer patientTransfer = TestDataProvider.getPatientTransfer();
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(patientTransferRepository.findByIdAndIsDeleted(patientTransferDto.getId(), Boolean.FALSE))
                .thenReturn(patientTransfer);
        when(patientTransferRepository.save(patientTransfer)).thenReturn(patientTransfer);

        //then
        patientTransferService.updatePatientTransfer(patientTransferDto);
        verify(patientTransferRepository, atLeastOnce()).findByIdAndIsDeleted(patientTransferDto.getId(),
                Boolean.FALSE);
        verify(patientTransferRepository, atLeastOnce()).save(patientTransfer);
        TestDataProvider.cleanUp();
    }

    @Test
    void toVerifyUpdatePatientTransfer() {
        //given
        PatientTransferUpdateRequestDTO patientTransferDto = TestDataProvider.getPatientTransferUpdateRequestDTO();
        PatientTransfer patientTransfer = null;

        //when
        when(patientTransferRepository.findByIdAndIsDeleted(patientTransferDto.getId(), Boolean.FALSE))
                .thenReturn(patientTransfer);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            patientTransferService.updatePatientTransfer(patientTransferDto);
        });
    }

    @Test
    void DataNotFoundException() {
        //given
        PatientTransferUpdateRequestDTO patientTransferDto = TestDataProvider.getPatientTransferUpdateRequestDTO();
        Site site = new Site();
        site.setId(1L);
        site.setDeleted(Boolean.TRUE);
        PatientTransfer patientTransfer = new PatientTransfer();
        patientTransfer.setId(1L);
        patientTransfer.setTransferSite(site);

        //when
        when(patientTransferRepository.findByIdAndIsDeleted(1L, Boolean.FALSE)).thenReturn(patientTransfer);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            patientTransferService.updatePatientTransfer(patientTransferDto);
        });
    }
}