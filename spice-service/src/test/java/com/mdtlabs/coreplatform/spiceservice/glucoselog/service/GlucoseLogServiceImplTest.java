package com.mdtlabs.coreplatform.spiceservice.glucoselog.service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.GlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientGlucoseLogDTO;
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
@MockitoSettings(strictness = Strictness.LENIENT)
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
        //given
        Optional<GlucoseLog> optionalGlucoseLog = Optional.empty();
        //when
        when(glucoseLogRepository.findById(0l)).thenReturn(optionalGlucoseLog);
        //then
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
        PatientGlucoseLogDTO glucoseLogDTO = TestDataProvider.getPatientGlucoseLogDTO();
        glucoseLogDTO.setGlucoseLogList(List.of(new GlucoseLogDTO()));
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        Pageable pageable = Pagination.setPagination(requestDTO.getSkip(), requestDTO.getLimit(),
                Constants.BG_TAKEN_ON, ((!StringUtils.isEmpty(requestDTO.getSortField())
                        && Constants.BG_TAKEN_ON.equalsIgnoreCase(requestDTO.getSortField())) ? true : false));
        List<GlucoseLog> glucoseLogs = List.of(glucoseLog);
        Page<GlucoseLog> glucoseLogPage = new PageImpl<>(glucoseLogs);
        //when
        when(glucoseLogRepository.getGlucoseLogs(requestDTO.getPatientTrackId(), pageable)).thenReturn(glucoseLogPage);
        //then
        Assertions.assertFalse(glucoseLogPage.isEmpty());
        PatientGlucoseLogDTO actualGlucoseLog = glucoseLogService.getPatientGlucoseLogsWithSymptoms(requestDTO);
        Assertions.assertEquals(glucoseLogDTO, actualGlucoseLog);

    }

    @Test
    @DisplayName("GetGlucoseLogByTrackIdWithNull Test")
    void getGlucoseLogByTrackIdWithNull() {
        //given
        Long patientTrackId = 0l;
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, Constants.MINUS_ONE);
        Date yesterday = cal.getTime();
        //when
        when(glucoseLogRepository.findByPatientTrackIdAndIsCreatedToday(0l,
                yesterday)).thenReturn(null);
        //then
        actualGlucoseLog = glucoseLogService.getGlucoseLogByPatientTrackId(0l);
        Assertions.assertEquals(null, actualGlucoseLog);
        //given
        //when
        when(glucoseLogRepository.findByPatientTrackIdAndIsCreatedToday(2l,
                yesterday)).thenReturn(new ArrayList<>());
        //then
        actualGlucoseLog = glucoseLogService.getGlucoseLogByPatientTrackId(2l);
       // Assertions.assertTrue(glucoseLogs.isEmpty());
        Assertions.assertEquals(null, actualGlucoseLog);
        //given
        patientTrackId = 1l;
        List<GlucoseLog> glucoseLogs = List.of(glucoseLog);
        when(glucoseLogRepository.findByPatientTrackIdAndIsCreatedToday(1l,
                yesterday)).thenReturn(glucoseLogs);
        //then
        actualGlucoseLog = glucoseLogService.getGlucoseLogByPatientTrackId(1l);
        Assertions.assertFalse(glucoseLogs.isEmpty());

    }
}
