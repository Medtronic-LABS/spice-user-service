package com.mdtlabs.coreplatform.spiceservice.glucoselog.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.repository.GlucoseLogRepository;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.impl.GlucoseLogServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class GlucoseLogServiceImplTest {

    @InjectMocks
    private GlucoseLogServiceImpl glucoseLogService;
    @Mock
    private GlucoseLogRepository glucoseLogRepository;
    @Mock
    private PatientSymptomService patientSymptomService;
    @Mock
    private PatientTrackerService patientTrackerService;
    @Mock
    private PatientTreatmentPlanService patientTreatmentPlanService;
    private GlucoseLog glucoseLog = TestDataProvider.getGlucoseLog();
    private GlucoseLog actualGlucoseLog;

    @Test
    @DisplayName("NullCheckForGlucoseLog")
    void nullCheck() {
        Assertions.assertThrows(BadRequestException.class, ()->
        {glucoseLogService.addGlucoseLog(null, false);});

    }

    @Test
    @DisplayName("UpdateGlucoseLogLatestStatusWithInvalidId Test")
    void updateGlucoseLogLatestStatusWithInvalidId() {
        //given
        List<GlucoseLog> glucoseLogs = null;
        //when
        when(glucoseLogRepository.getGlucoseLogLatestStatus(glucoseLog.getPatientTrackId()))
                .thenReturn(glucoseLogs);
        //then
        glucoseLogService.updateGlucoseLogLatestStatus(glucoseLog);
        verify(glucoseLogRepository, atLeastOnce()).getGlucoseLogLatestStatus(glucoseLog.getPatientTrackId());
    }

    @Test
    @DisplayName("UpdateGlucoseLogLatestStatusWithValidId Test")
    void updateGlucoseLogLatestStatusWithValidId() {
        //when
        when(glucoseLogRepository.getGlucoseLogLatestStatus(glucoseLog.getPatientTrackId()))
                .thenReturn(List.of(glucoseLog));
        when(glucoseLogRepository.saveAll(List.of(glucoseLog))).thenReturn(List.of(glucoseLog));

        //then
        glucoseLogService.updateGlucoseLogLatestStatus(glucoseLog);
        verify(glucoseLogRepository, atLeastOnce()).saveAll(List.of(glucoseLog));
    }

    @Test
    @DisplayName("GetGlucoseLogByInvalidId")
    void getGlucoseLogByInvalidId() {
        Optional<GlucoseLog> optionalGlucoseLog = Optional.empty();
        when(glucoseLogRepository.findById(0l)).thenReturn(optionalGlucoseLog);
        Assertions.assertThrows(DataNotFoundException.class, () ->{glucoseLogService.getGlucoseLogById(0l);});
    }
    @Test
    @DisplayName("GetGlucoseLogById Test")
    void getGlucoseLogById() {
        when(glucoseLogRepository.findById(glucoseLog.getGlucoseLogId())).thenReturn(Optional.ofNullable(glucoseLog));
        actualGlucoseLog = glucoseLogService.getGlucoseLogById(glucoseLog.getGlucoseLogId());
        Assertions.assertEquals(glucoseLog.getGlucoseLogId(), actualGlucoseLog.getGlucoseLogId());
        Assertions.assertEquals(glucoseLog, actualGlucoseLog);
        Assertions.assertNotEquals(0l,
                glucoseLogService.getGlucoseLogById(glucoseLog.getGlucoseLogId()).getGlucoseLogId());
    }
    @Test
    @DisplayName("GetByPatientTrackerByBgOnDescOder Test")
    void findFirstByPatientTrackerIdAndIsDeletedOrderByBgTakenOnDesc() {
        Long id = glucoseLog.getPatientTrackId();
        when(glucoseLogRepository.findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(id, false))
                .thenReturn(glucoseLog);
        actualGlucoseLog = glucoseLogService.findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(id,
                false);
        Assertions.assertEquals(glucoseLog, actualGlucoseLog);
        Assertions.assertEquals(glucoseLog.getPatientTrackId(), actualGlucoseLog.getPatientTrackId());
        Assertions.assertEquals(glucoseLog.getType(), glucoseLog.getType());
        Assertions.assertNotEquals(new GlucoseLog(), actualGlucoseLog);
    }

    @Test
    @DisplayName("GetLatestPatientTrackerGlucoseLog Test")
    void getGlucoseLogByPatientTrackerIdAndIsLatest() {
        Long id = glucoseLog.getPatientTrackId();
        when(glucoseLogRepository.findByPatientTrackIdAndIsDeletedAndIsLatest(id,  false,true))
                .thenReturn(glucoseLog);
        actualGlucoseLog = glucoseLogService.getGlucoseLogByPatientTrackIdAndIsLatest(id, true);
        Assertions.assertEquals(glucoseLog, actualGlucoseLog);
        Assertions.assertEquals(glucoseLog.getPatientTrackId(), actualGlucoseLog.getPatientTrackId());
        Assertions.assertEquals(glucoseLog.getType(), glucoseLog.getType());
        Assertions.assertNotEquals(new GlucoseLog(), actualGlucoseLog);

    }

    @Test
    @DisplayName("GetGlucoseLogWithSymptomsByInvalidId Test")
    void getGlucoseLogWithSymptomsByInvalidId() {
        //given
        RequestDTO requestDTO = new RequestDTO();
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> glucoseLogService.getPatientGlucoseLogsWithSymptoms(requestDTO));
    }

    //@Test
    @DisplayName("GetGlucoseLogsWithSymptoms Test")
    void getGlucoseLogsWithSymptoms() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        Pageable pageable = Pagination.setPagination(requestDTO.getSkip(), requestDTO.getLimit());
        List<GlucoseLog> glucoseLogs = List.of(glucoseLog);
        Page<GlucoseLog> glucoseLogPage = new PageImpl<>(glucoseLogs);
        //when
        when(glucoseLogRepository.getGlucoseLogs(requestDTO.getPatientTrackId(), pageable)).thenReturn(glucoseLogPage);
        //then
        Assertions.assertFalse(glucoseLogPage.isEmpty());


    }
}
