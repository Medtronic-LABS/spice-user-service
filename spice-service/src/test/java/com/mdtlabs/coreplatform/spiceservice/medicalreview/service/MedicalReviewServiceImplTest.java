package com.mdtlabs.coreplatform.spiceservice.medicalreview.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.model.dto.spice.ContinuousMedicalReviewDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MedicalReviewResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;
import com.mdtlabs.coreplatform.spiceservice.medicalreview.repository.MedicalReviewRepository;
import com.mdtlabs.coreplatform.spiceservice.medicalreview.service.impl.MedicalReviewServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.service.PatientLabTestService;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service.PatientNutritionLifestyleService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.prescription.service.PrescriptionService;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *     MedicalReviewServiceImplTest class used to test all possible positive
 *     and negative cases for all methods and conditions used in MedicalReviewServiceImpl class.
 * </p>
 *
 * @author Jaganathan created on Feb 8, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class MedicalReviewServiceImplTest {

    @InjectMocks
    private MedicalReviewServiceImpl medicalReviewService;
    @Mock
    private MedicalReviewRepository medicalReviewRepository;
    @Mock
    private PatientTrackerService patientTrackerService;
    @Mock
    private PrescriptionService prescriptionService;
    @Mock
    private PatientLabTestService patientLabTestService;
    @Mock
    private PatientNutritionLifestyleService nutritionLifestyleService;

    @Test
    @DisplayName("AddMedicalReviewWithNullCheck Test")
    void addMedicalReviewWithNullCheck() {
        MedicalReviewDTO medicalReviewDTO = new MedicalReviewDTO();
        Assertions.assertThrows(BadRequestException.class,
                () -> medicalReviewService.addMedicalReview(medicalReviewDTO));
    }

    @Test
    @DisplayName("AddMedicalReviewWithNullCheck Test")
    void addMedicalReviewWithNullContinuousMedicalReview() {
        MedicalReviewDTO medicalReviewDTO = new MedicalReviewDTO();
        medicalReviewDTO.setPatientTrackId(1l);
        Assertions.assertThrows(BadRequestException.class,
                () -> medicalReviewService.addMedicalReview(medicalReviewDTO));
    }

    @Test
    @DisplayName("AddMedicalReviewWithInvalidData Test")
    void addMedicalReviewWithInvalidData() {
        MedicalReviewDTO medicalReviewDTO = new MedicalReviewDTO();
        medicalReviewDTO.setPatientTrackId(1l);
        medicalReviewDTO.setContinuousMedicalReview(new ContinuousMedicalReviewDTO());
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        //when
        when(patientTrackerService.getPatientTrackerById(medicalReviewDTO.getPatientTrackId()))
                .thenReturn(patientTracker);
        //then
        Assertions.assertNotNull(patientTracker);
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> medicalReviewService.addMedicalReview(medicalReviewDTO));
    }

    @Test
    @DisplayName("AddMedicalReviewWithValidData Test")
    void addMedicalReviewWithValidData() {
        MedicalReviewDTO medicalReviewDTO = new MedicalReviewDTO();
        medicalReviewDTO.setPatientTrackId(1l);
        medicalReviewDTO.setContinuousMedicalReview(new ContinuousMedicalReviewDTO());
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        //when
        when(patientTrackerService.getPatientTrackerById(medicalReviewDTO.getPatientTrackId()))
                .thenReturn(patientTracker);
        //then
        Assertions.assertNotNull(patientTracker);
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> medicalReviewService.addMedicalReview(medicalReviewDTO));
    }

    @Test
    @DisplayName("NullCheckWithTrackerIdNull Test")
    void NullCheckWithTrackIdNull() {
        //given
        RequestDTO requestDTO = new RequestDTO();
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> medicalReviewService.getMedicalReviewHistory(requestDTO));
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> medicalReviewService.getMedicalReviewSummaryHistory(requestDTO));
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> medicalReviewService.getPrescriptionAndLabtestCount(requestDTO));
    }

    @Test
    @DisplayName("GetPrescriptionAndLabTestCount Test")
    void getPrescriptionAndLabTestCountTest() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        Map<String, Integer> response = Map.of("nutritionLifestyleReviewedCount", 10 , "nonReviewedTestCount", 10, "prescriptionDaysCompletedCount", 0);
        Date endDate = new Date(12/12/12);
        Long patientTrackId = 1l;
        int count = 10;

        //when
        when(prescriptionService.getPrecriptionCount(endDate, patientTrackId)).thenReturn(count);
        when(patientLabTestService.getLabtestCount(patientTrackId)).thenReturn(count);
        when(nutritionLifestyleService.getNutritionLifestyleReviewedCount(patientTrackId)).thenReturn(count);
        //then
        Map<String, Integer> actualResponse = medicalReviewService.getPrescriptionAndLabtestCount(requestDTO);
        Assertions.assertEquals(response, actualResponse);
    }

    @Test
    @DisplayName("GetMedicalReviewSummaryHistorywithInvalidVisitId Test")
    void getMedicalReviewSummaryHistoryWithInvalidVisitId() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        requestDTO.setPatientVisitId(null);
        List<Map<String, Object>> patientVisits = new ArrayList<>();
        PatientVisit latestPatientVisit = null;
        MedicalReviewResponseDTO medicalReviewResponse = new MedicalReviewResponseDTO();
        medicalReviewResponse.setMedicalReviews(new ArrayList<>());
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> medicalReviewService.getMedicalReviewSummaryHistory(requestDTO));
        //then
        Assertions.assertFalse(requestDTO.isLatestRequired());
        Assertions.assertNull(latestPatientVisit);
    }
}
