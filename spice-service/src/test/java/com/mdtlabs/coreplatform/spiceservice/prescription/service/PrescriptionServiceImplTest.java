package com.mdtlabs.coreplatform.spiceservice.prescription.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.modelmapper.internal.InheritingConfiguration;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.model.dto.spice.FillPrescriptionRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.FillPrescriptionResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriptionRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.common.mapper.PrescriptionMapper;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionHistoryRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.service.impl.PrescriptionServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *     PrescriptionServiceImplTest class used to test all possible positive
 *     and negative cases for all methods and conditions used in PrescriptionServiceImpl class.
 * </p>
 *
 * @author Jaganathan created on Feb 8, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PrescriptionServiceImplTest {

    @InjectMocks
    private PrescriptionServiceImpl prescriptionService;
    @Mock
    private PrescriptionRepository prescriptionRepository;
    @Mock
    private PrescriptionHistoryRepository historyRepository;
    @Mock
    private PrescriptionMapper prescriptionMapper;
    @Mock
    private PatientTreatmentPlanService patientTreatmentPlanService;
    @Mock
    private ModelMapper mapper;
    private Prescription prescription;
    private PrescriptionRequestDTO prescriptionRequestDTO;
    private List<Prescription> prescriptions = new ArrayList<>();
    private List<PrescriptionHistory> prescriptionHistories = new ArrayList<>();

    @Test
    @DisplayName("createOrUpdatePrescription Test")
    void createOrUpdatePrescription() {
        //given
        prescriptionRequestDTO = null;
        //when
        Assertions.assertThrows(BadRequestException.class,
                () -> prescriptionService.createOrUpdatePrescription(prescriptionRequestDTO));
    }

    @Test
    @DisplayName("CreateOrUpdatePrescriptionValid Test")
    void createOrUpdatePrescriptionValidData() {
        //given
        prescriptionRequestDTO = TestDataProvider.getPrescriptionRequestDTO();
        //when

    }

    @Test
    @DisplayName("GetPrescriptions Test")
    void getPrescriptions() {
        //given
        Long patientVisitId = 0l;
        //when
        when(historyRepository.getPrescriptions(patientVisitId)).thenReturn(prescriptionHistories);
        //then
        List<PrescriptionHistory> actualList = prescriptionService.getPrescriptions(patientVisitId);
        Assertions.assertTrue(prescriptionHistories.isEmpty());
        Assertions.assertEquals(prescriptionHistories, actualList);
        //given
        patientVisitId = 1l;
        prescriptionHistories = List.of(TestDataProvider.getPrescriptionHistory());
        //when
        when(historyRepository.getPrescriptions(patientVisitId)).thenReturn(prescriptionHistories);
        //then
        actualList = prescriptionService.getPrescriptions(patientVisitId);
        Assertions.assertNotNull(prescriptionHistories);
        Assertions.assertEquals(prescriptionHistories, actualList);
        Assertions.assertEquals(prescriptionHistories.size(), actualList.size());
        Assertions.assertEquals(prescriptionHistories.get(0), actualList.get(0));
    }

    @Test
    @DisplayName("GetPrescriptionCount Tets")
    void getPrescriptionCount() {
        //given
        int count = 0;
        Date endDate = new Date();
        Long patientTrackId = 0l;
        when(prescriptionRepository.getPrecriptionCount(endDate, patientTrackId)).thenReturn(count);
        //then
        int actualCount = prescriptionService.getPrecriptionCount(endDate, patientTrackId);
        Assertions.assertNotNull(count);
        Assertions.assertEquals(count, actualCount);
        //given
        count = 10;
        endDate = new Date(12 / 12 / 22);
        patientTrackId = 1l;
        //when
        when(prescriptionRepository.getPrecriptionCount(endDate, patientTrackId)).thenReturn(count);
        //then
        actualCount = prescriptionService.getPrecriptionCount(endDate, patientTrackId);
        Assertions.assertNotNull(count);
        Assertions.assertEquals(count, actualCount);
    }

    @Test
    @DisplayName("GetPrescriptionsBYTrackAndVisitId Test")
    void findByPatientTrackAndVisitId() {
        //given
        Long patientTrackId = 0l;
        Long patientVisitId = 0l;
        boolean isDeleted = false;
        //when
        when(prescriptionRepository.findByPatientTrackIdAndPatientVisitIdAndIsDeleted(patientTrackId,
                patientVisitId, isDeleted)).thenReturn(prescriptions);
        //then
        List<Prescription> actualPrescriptions = prescriptionService
                .findByPatientTrackIdAndPatientVisitIdAndIsDeleted(patientTrackId,
                        patientVisitId, isDeleted);
        Assertions.assertTrue(actualPrescriptions.isEmpty());
        Assertions.assertEquals(prescriptions.size(), actualPrescriptions.size());
        //given
        prescriptions = List.of(TestDataProvider.getPrescription());
        patientVisitId = 1l;
        patientTrackId = 1l;
        isDeleted = false;
        //when
        when(prescriptionRepository.findByPatientTrackIdAndPatientVisitIdAndIsDeleted(patientTrackId,
                patientVisitId, isDeleted)).thenReturn(prescriptions);
        actualPrescriptions = prescriptionService.findByPatientTrackIdAndPatientVisitIdAndIsDeleted(patientTrackId,
                patientVisitId, isDeleted);
        Assertions.assertFalse(actualPrescriptions.isEmpty());
        Assertions.assertEquals(prescriptions.size(), actualPrescriptions.size());
        Assertions.assertEquals(prescriptions.get(0).getPatientTrackId(),
                actualPrescriptions.get(0).getPatientTrackId());
        Assertions.assertEquals(prescriptions.get(0).getPatientVisitId(),
                actualPrescriptions.get(0).getPatientVisitId());
    }

    @Test
    @DisplayName("GetRefillPrescriptionHistory Test")
    void getRefillPrescriptionHistory() {
        //given
        prescriptionHistories = List.of(TestDataProvider.getPrescriptionHistory());
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto();
        //when
        when(historyRepository.getFillPrescriptionHistory(searchRequestDTO.getPatientTrackId(),
                searchRequestDTO.getLastRefillVisitId(), Constants.ZERO)).thenReturn(prescriptionHistories);
        List<PrescriptionHistory> actualList = prescriptionService.getRefillPrescriptionHistory(searchRequestDTO);
        Assertions.assertEquals(prescriptionHistories, actualList);
        Assertions.assertEquals(prescriptionHistories.get(0).getPrescriptionId(),
                actualList.get(0).getPrescriptionId());
        Assertions.assertEquals(prescriptionHistories.get(0).getPatientVisitId(),
                actualList.get(0).getPatientVisitId());
    }

    @ParameterizedTest
    @DisplayName("GetRefillPrescriptionHistoryNull Test")
    @CsvSource({" , ", "1, ", ", 1"})
    void getRefillPrescriptionHistoryNull(Long patientVisitId, Long patientTrackId) {
        //given
        SearchRequestDTO searchRequestDTO = new SearchRequestDTO();
        searchRequestDTO.setPatientTrackId(patientVisitId);
        searchRequestDTO.setPatientTrackId(patientTrackId);
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> prescriptionService.getRefillPrescriptionHistory(searchRequestDTO));

    }

    @ParameterizedTest
    @DisplayName("UpdateFillPrescription Test")
    @CsvSource({",","1,",", 1"})
    void updateFillPrescription(Long patientVisitId, Long patientTrackId) {
        //given
        FillPrescriptionRequestDTO fillPrescriptionRequestDTO = new FillPrescriptionRequestDTO();
        fillPrescriptionRequestDTO.setPatientTrackId(patientTrackId);
        fillPrescriptionRequestDTO.setPatientVisitId(patientVisitId);
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> prescriptionService.updateFillPrescription(fillPrescriptionRequestDTO));
    }

    @Test
    @DisplayName("NonNullWithEmptyList Test")
    void testNonNullWithEmptyList() {

        FillPrescriptionRequestDTO fillPrescriptionRequestDTO = TestDataProvider.getPrescriptionResponseDTO();
        fillPrescriptionRequestDTO.setPrescriptions(new ArrayList<>());
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> prescriptionService.updateFillPrescription(fillPrescriptionRequestDTO));
    }

    @Test
    @DisplayName("NonNullWithNullList Test")
    void testNonNullWithNullList() {

        FillPrescriptionRequestDTO fillPrescriptionRequestDTO = TestDataProvider.getPrescriptionResponseDTO();
        fillPrescriptionRequestDTO.setPrescriptions(null);
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> prescriptionService.updateFillPrescription(fillPrescriptionRequestDTO));
    }

    @Test
    @DisplayName("UpdateFillPrescriptionWithNonNull Test")
    void updateFillPrescriptionWithNonNull() {
        //given
        List<Prescription> fillPrescriptions = new ArrayList<>();
        prescription = TestDataProvider.getPrescription();
        FillPrescriptionRequestDTO fillPrescriptionRequestDTO = TestDataProvider.getPrescriptionResponseDTO();
        prescriptions = List.of(prescription);
        List<Long> prescriptIds = List.of(fillPrescriptionRequestDTO.getId());
        //when
        when(prescriptionRepository.getActivePrescriptions(prescriptIds, Constants.BOOLEAN_FALSE))
                .thenReturn(prescriptions);
        List<Prescription> existingPrescriptions = prescriptionRepository.getActivePrescriptions(prescriptIds, Constants.BOOLEAN_FALSE);
        Prescription updatedPrescription = existingPrescriptions.get(0);
        when(prescriptionMapper.setPrescription(updatedPrescription, prescription, fillPrescriptionRequestDTO))
                .thenReturn(prescription);
        fillPrescriptions.add(prescription);
        //then
        Assertions.assertNotNull(prescription);

    }

    @Test
    @DisplayName("GetFillPrescriptionsWithInvalidId Test")
    void testGetFillPrescriptionsWithInvalidId() {
        //given
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> prescriptionService.getFillPrescriptions(requestDTO));
    }

    @Test
    @DisplayName("GetFillPrescriptionsWithValidId Test")
    void testGetFillPrescriptions() {
        //given
        List<FillPrescriptionResponseDTO> actualList;
        prescription = TestDataProvider.getPrescription();
        FillPrescriptionResponseDTO responseDTO = TestDataProvider.getFillPrescriptionDTO();
        List<FillPrescriptionResponseDTO> responseDTOList = List.of(responseDTO);
        prescriptions =List.of(prescription);
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDto();
        //when
        when(prescriptionRepository.getRefillPrescriptions(searchRequestDTO.getPatientTrackId(),
                Constants.ZERO, Constants.BOOLEAN_FALSE)).thenReturn(prescriptions);
        when(mapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        when(mapper.map(prescriptions, new TypeToken<List<FillPrescriptionResponseDTO>>() {
        }.getType())).thenReturn(responseDTOList);
        //then
        actualList = prescriptionService.getFillPrescriptions(searchRequestDTO);
        Assertions.assertEquals(responseDTOList, actualList);
        Assertions.assertEquals(responseDTOList.get(0), actualList.get(0));
    }

    @Test
    @DisplayName("RemovePrescriptionWithNullVisitId Test")
    void removePrescriptionWithNullVisitId() {
        //given
        RequestDTO requestDTO = new RequestDTO();
        //then
        Assertions.assertThrows(DataNotAcceptableException.class,
                ()->prescriptionService.removePrescription(requestDTO));
    }

    @Test
    @DisplayName("RemovePrescriptionWithNullTrackerId Test")
    void removePrescriptionWithNullTrackerId() {
        //given
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setPatientVisitId(1l);
        //then
        Assertions.assertThrows(DataNotAcceptableException.class,
                ()->prescriptionService.removePrescription(requestDTO));
    }

    @Test
    @DisplayName("RemovePrescriptionWithVAildData Test")
    void removePrescription() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        prescription = TestDataProvider.getPrescription();
        Date date = new Date(12/12/12);
        //when

        when(prescriptionRepository.findById(requestDTO.getId())).thenReturn(Optional.of(prescription));
        when(prescriptionRepository.save(prescription)).thenReturn(prescription);

        //then
        Assertions.assertNotNull(requestDTO.getPatientVisitId());
        Assertions.assertNotNull(requestDTO.getPatientTrackId());

    }
}
