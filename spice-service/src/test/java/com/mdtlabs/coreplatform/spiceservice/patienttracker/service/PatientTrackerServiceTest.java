package com.mdtlabs.coreplatform.spiceservice.patienttracker.service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.ConfirmDiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientFilterDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientSortDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.spiceservice.common.mapper.PatientTrackerMapper;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.repository.PatientTrackerRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.impl.PatientTrackerServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <p>
 * Patient Tracker Service Test is used to test each method by providing
 * fake value as input and verify the output value, which is
 * expected.
 * </p>
 *
 * @author JohnKennedy created on Feb 24, 2023
 */
@ExtendWith(MockitoExtension.class)
class PatientTrackerServiceTest {

    @InjectMocks
    private PatientTrackerServiceImpl patientTrackerService;

    @Mock
    private PatientTrackerRepository patientTrackerRepository;

    @Mock
    private PatientTrackerMapper patientTrackerMapper;

    @Test
    void addOrUpdatePatientTracker() {
        //given
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();

        //when
        when(patientTrackerRepository.save(patientTracker)).thenReturn(patientTracker);

        //then
        PatientTracker patientTrackerResponse = patientTrackerService.addOrUpdatePatientTracker(patientTracker);
        Assertions.assertEquals(patientTracker.getFirstName(), patientTrackerResponse.getFirstName());
    }

    @Test
    void BadRequestException() {
        //then
        assertThrows(BadRequestException.class, () -> {
            patientTrackerService.addOrUpdatePatientTracker(null);
        });
    }

    @Test
    void getPatientTrackerById() {
        //given
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();

        //when
        when(patientTrackerRepository.findByIdAndIsDeleted(1L, Boolean.FALSE)).thenReturn(patientTracker);

        //then
        PatientTracker patientTrackerResponse = patientTrackerService.getPatientTrackerById(1L);
        Assertions.assertEquals(patientTracker.getPatientId(), patientTrackerResponse.getPatientId());
    }

    @Test
    void DataNotFoundException() {
        //when
        when(patientTrackerRepository.findByIdAndIsDeleted(1L, Boolean.FALSE)).thenReturn(null);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            patientTrackerService.getPatientTrackerById(1L);
        });
    }

    @Test
    void updatePatientTrackerLabtestReferral() {
        //given
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();

        //when
        when(patientTrackerRepository.findById(1L)).thenReturn(Optional.of(patientTracker));
        when(patientTrackerRepository.save(patientTracker)).thenReturn(patientTracker);

        //then
        patientTrackerService.updatePatientTrackerLabtestReferral(1L, 1L, Boolean.TRUE);
        verify(patientTrackerRepository, atLeastOnce()).save(patientTracker);
    }

    @Test
    void updatePatientTrackerForBpLog() {
        //given
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        BpLog bpLog = TestDataProvider.getBpLog();

        //when
        when(patientTrackerRepository.findById(1L)).thenReturn(Optional.of(patientTracker));
        when(patientTrackerMapper.setPatientTrackerFromBpLog(bpLog, new Date(2021-11-11),
                patientTracker)).thenReturn(patientTracker);
        when(patientTrackerRepository.save(patientTracker)).thenReturn(patientTracker);

        //then
        patientTrackerService.updatePatientTrackerForBpLog(1L, bpLog, new Date(2021-11-11));
        verify(patientTrackerRepository, atLeastOnce()).save(patientTracker);
    }

    @Test
    void updatePatientTrackerForGlucoseLog() {
        //given
        GlucoseLog glucoseLog = TestDataProvider.getGlucoseLog();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();

        //when
        when(patientTrackerRepository.save(patientTracker)).thenReturn(patientTracker);
        when(patientTrackerRepository.findById(1L)).thenReturn(Optional.of(patientTracker));
        when(patientTrackerMapper.setPatientTrackerFromGlucose(glucoseLog, patientTracker,
                new Date(2021-11-11))).thenReturn(patientTracker);

        //then
        patientTrackerService.updatePatientTrackerForGlucoseLog(1L, glucoseLog, new Date(2021-11-11));
        verify(patientTrackerRepository, atLeastOnce()).save(patientTracker);
    }

    @Test
    void findByNationalIdIgnoreCase() {
        //given
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();

        //when
        when(patientTrackerRepository.findByNationalIdIgnoreCase("testNationalId")).thenReturn(patientTracker);

        //then
        PatientTracker patientTrackerResponse = patientTrackerService.findByNationalIdIgnoreCase("testNationalId");
        Assertions.assertEquals(patientTracker.getPatientId(), patientTrackerResponse.getPatientId());
    }

    @Test
    void updateRedRiskPatientStatus() {
        //given
        GlucoseLog glucoseLog = TestDataProvider.getGlucoseLog();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();

        //when
        when(patientTrackerRepository.findById(1L)).thenReturn(Optional.of(patientTracker));
        when(patientTrackerRepository.save(patientTracker)).thenReturn(patientTracker);

        //then
        patientTrackerService.updateRedRiskPatientStatus(1L, Boolean.TRUE);
        verify(patientTrackerRepository, atLeastOnce()).save(patientTracker);
    }

    @Test
    void updateConfirmDiagnosis() {
        //given
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        ConfirmDiagnosisDTO confirmDiagnosisDTO = TestDataProvider.getConfirmDiagnosisDTO();

        //when
        when(patientTrackerRepository.findByIdAndIsDeleted(1L, Boolean.FALSE)).thenReturn(patientTracker);
        when(patientTrackerRepository.save(patientTracker)).thenReturn(patientTracker);

        //then
        ConfirmDiagnosisDTO confirmDiagnosisDTOResponse = patientTrackerService
                .updateConfirmDiagnosis(confirmDiagnosisDTO);
        Assertions.assertEquals(confirmDiagnosisDTO.getId(), confirmDiagnosisDTOResponse.getId());
    }

    @Test
    void updateForFillPrescription() {
        //given
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();

        //when
        when(patientTrackerRepository.findById(1L)).thenReturn(Optional.of(patientTracker));
        when(patientTrackerRepository.save(patientTracker)).thenReturn(patientTracker);

        //then
        patientTrackerService.updateForFillPrescription(1L, Boolean.TRUE, new Date(2022-11-11),
                new Date(2022-11-11));
        verify(patientTrackerRepository, atLeastOnce()).save(patientTracker);
    }

    @Test
    void getPatientTrackerByIdAndStatus() {
        //given
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();

        //when
        when(patientTrackerRepository.getPatientTracker(1L, "testStatus", 1L))
                .thenReturn(patientTracker);

        //then
        PatientTracker patientTrackerResponse = patientTrackerService.getPatientTrackerByIdAndStatus(1L,
                1L, "testStatus");
        Assertions.assertEquals(patientTracker.getPatientId(), patientTrackerResponse.getPatientId());
    }
}