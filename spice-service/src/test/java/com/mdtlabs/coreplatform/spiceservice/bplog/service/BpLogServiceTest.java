package com.mdtlabs.coreplatform.spiceservice.bplog.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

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

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientBpLogsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceservice.bplog.repository.BpLogRepository;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.impl.BpLogServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *     BpLogServiceImplTest class used to test all possible positive
 *     and negative cases for all methods and conditions used in BpLogServiceImpl class.
 * </p>
 *
 * @author Jaganathan created on Feb 8, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class BpLogServiceTest {

    @InjectMocks
    private BpLogServiceImpl bpLogService;
    @Mock
    private BpLogRepository bpLogRepository;
    @Mock
    private PatientSymptomService patientSymptomService;
    @Mock
    private PatientTrackerService patientTrackerService;
    @Mock
    private PatientTreatmentPlanService patientTreatmentPlanService;
    @Mock
    private BpLogService bpLogServiceMock;
    private BpLog nullBpLog = new BpLog();;
    private  BpLog actualBpLog;
    private List<BpLog> actualList;
    private BpLog bpLog = TestDataProvider.getBpLog();
    @Test
    @DisplayName("NullBpLogSave Test")
    void addNullBpLog() {
        Assertions.assertThrows(BadRequestException.class, ()-> {bpLogService.addBpLog(null, true);});
    }

    @Test
    @DisplayName("AddBpLog Test")
    void addBpLog() {
        bpLog.setPatientTrackId(1l);
        List<BpLog> bpLogs = List.of(bpLog);
        boolean isPatientUpdate = true;
        PatientTreatmentPlan treatmentPlan = TestDataProvider.getPatientTreatmentPlan();
        Date nextBpDate = new Date(12/12/2023);
        Assertions.assertNotNull(bpLog);
        when(bpLogRepository.save(bpLog)).thenReturn(bpLog);
        when(bpLogRepository.save(nullBpLog)).thenReturn(null);
        when(bpLogRepository.findBypatientTrackId(bpLog.getPatientTrackId())).thenReturn(bpLogs);
        actualBpLog = bpLogService.addBpLog(bpLog, isPatientUpdate);
        BpLog existingBpLog = bpLogRepository.findBypatientTrackId(bpLog.getPatientTrackId()).get(Constants.ZERO);
        Assertions.assertEquals(bpLog, existingBpLog);
        Assertions.assertTrue(isPatientUpdate);
        when(patientTreatmentPlanService.getPatientTreatmentPlan(bpLog.getPatientTrackId())). thenReturn(treatmentPlan);
        PatientTreatmentPlan actualTreatmentPlan = patientTreatmentPlanService
                .getPatientTreatmentPlan(bpLog.getPatientTrackId());
        Assertions.assertNotNull(actualTreatmentPlan);
        Assertions.assertEquals(treatmentPlan, actualTreatmentPlan);
        when(patientTreatmentPlanService.getTreatmentPlanFollowupDate(treatmentPlan.getBgCheckFrequency(),
                Constants.DEFAULT)).thenReturn(nextBpDate);
        Date actualNextBpDate = patientTreatmentPlanService.getTreatmentPlanFollowupDate(treatmentPlan
                .getBgCheckFrequency(), Constants.DEFAULT);
        doNothing().when(patientTrackerService).updatePatientTrackerForBpLog(bpLog.getPatientTrackId(),
                bpLog, actualNextBpDate);
        Assertions.assertEquals(nextBpDate, actualNextBpDate);
        Assertions.assertNotNull(nextBpDate);

    }

    @Test
    @DisplayName("CheckPatientUpdate Test")
    void checkPatientUpdate() {
        boolean isPatientTrackerUpdate = false;
        when(bpLogRepository.save(bpLog)).thenReturn(bpLog);
        actualBpLog = bpLogService.addBpLog(bpLog, isPatientTrackerUpdate);
        Assertions.assertFalse(isPatientTrackerUpdate);
        Assertions.assertEquals(bpLog, actualBpLog);
    }

    @Test
    @DisplayName("CheckNullNextBpAssessmentDate")
    void nullNextBpAssessmentDate() {
        Date date = null;
        PatientTreatmentPlan plan = null;
        when(patientTreatmentPlanService.getPatientTreatmentPlan(nullBpLog.getPatientTrackId()))
                .thenReturn(plan);
        doNothing().when(patientTrackerService).updatePatientTrackerForBpLog(bpLog.getPatientTrackId(), bpLog, date);
        PatientTreatmentPlan actualPlan = patientTreatmentPlanService
                .getPatientTreatmentPlan(nullBpLog.getPatientTrackId());
        Assertions.assertEquals(plan, actualPlan);
    }

    @Test
    @DisplayName("ObjectNotNullIdNull Test")
    void idNullCheck() {
        bpLog.setId(null);
        when(bpLogRepository.findBypatientTrackId(0l)).thenReturn(List.of(bpLog));
        List<BpLog> actualBpLog = bpLogRepository.findBypatientTrackId(0l);
        Assertions.assertNull(bpLog.getId());
        Assertions.assertNull(bpLog.getBpTakenOn());
        Assertions.assertNull(bpLog.getUnitMeasurement());
        Assertions.assertEquals(bpLog.getId(), actualBpLog.get(0).getId());

    }
    @Test
    @DisplayName("GetBpLogByLatestPatientTracker Test")
    void getBpLogByPatientTrackerIdAndIsLatest() {
        bpLog.setPatientTrackId(1l);
        when(bpLogRepository.findByPatientTrackIdAndIsDeletedAndIsLatest(bpLog.getPatientTrackId(),
                false, true)).thenReturn(bpLog);
        actualBpLog = bpLogService.getBpLogByPatientTrackIdAndIsLatest(bpLog.getPatientTrackId(),
                 true);
        Assertions.assertEquals(bpLog, actualBpLog);
        Assertions.assertEquals(bpLog.getPatientTrackId(), actualBpLog.getPatientTrackId());
    }

    @Test
    @DisplayName("findPatientsByBpOnDescOrder Test")
    void findFirstByPatientTrackerIdAndIsDeletedOrderByBpTakenOnDesc() {
        bpLog.setPatientTrackId(1l);
        when(bpLogRepository.findFirstByPatientTrackIdAndIsDeletedOrderByBpTakenOnDesc(bpLog.getPatientTrackId(),
                false)).thenReturn(bpLog);
        actualBpLog = bpLogService.findFirstByPatientTrackIdAndIsDeletedOrderByBpTakenOnDesc(bpLog.getPatientTrackId(),
                false);
        Assertions.assertEquals(bpLog, actualBpLog);
        Assertions.assertEquals(bpLog.getPatientTrackId(), actualBpLog.getPatientTrackId());
        Assertions.assertEquals(bpLog.getBpLogDetails().size(), actualBpLog.getBpLogDetails().size());

    }

    @Test
    @DisplayName("GetTodayBpLog Test")
    void getPatientTodayBpLog() {

        List<BpLog> result = List.of(bpLog);
        Date date = new Date();
        Long patientTrackerId = 1l;
        when(bpLogRepository.findByPatientTrackIdAndIsCreatedToday(patientTrackerId, date))
                .thenReturn(result);
        actualList = bpLogRepository.findByPatientTrackIdAndIsCreatedToday(patientTrackerId, date);
        Assertions.assertEquals(patientTrackerId, actualList.get(0).getPatientTrackId());
        Assertions.assertEquals(result.size(), actualList.size());

    }

    @Test
    @DisplayName("EmptyTodayBpLog Test")
    void emptyBpLogTest() {
        Date date = new Date();
        List<BpLog> bpLogList = null;
        when(bpLogRepository.findByPatientTrackIdAndIsCreatedToday(0l, date)).thenReturn(bpLogList);
        actualList = bpLogRepository.findByPatientTrackIdAndIsCreatedToday(0l, date);
        actualBpLog = bpLogService.getPatientTodayBpLog(0l);
        Assertions.assertEquals(bpLogList, actualList);
        Assertions.assertNull(bpLogList);
        Assertions.assertNull(actualList);
    }

    @Test
    @DisplayName("GetPatientBpLogWithSymptoms Test")
    void getPatientBpLogWithSymptoms() {
        //given
        Long bpLogId = 1l;
        Page<BpLog> bpLogs = new PageImpl<>(List.of(TestDataProvider.getBpLog()));
        PatientBpLogsDTO bpLogsDTO = TestDataProvider.getPatientBpLogDTO();
        bpLogsDTO.setBpLogList(List.of(TestDataProvider.getBpLogDTO()));
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        List<PatientSymptom> patientSymptoms = List.of(TestDataProvider.getPatientSymptom());
        Pageable pagination = Pagination.setPagination(requestDTO.getSkip(), requestDTO.getLimit(),
                Constants.BP_TAKEN_ON, ((!StringUtils.isEmpty(requestDTO.getSortField())
                        && Constants.BP_TAKEN_ON.equalsIgnoreCase(requestDTO.getSortField())) ? true : false));
        //nullCheck
        Assertions.assertThrows(DataNotFoundException.class, () ->{
            bpLogService.getPatientBpLogsWithSymptoms(new RequestDTO());});
        //when
        when(bpLogRepository.findByPatientTrackIdAndIsDeletedFalse(requestDTO.getPatientTrackId(),
                pagination)).thenReturn(bpLogs);
        when(bpLogRepository.totalBpLogCount(requestDTO.getPatientTrackId())).thenReturn(bpLogsDTO.getTotal());
        when(patientSymptomService.getSymptomsByBpLogId(requestDTO.getPatientTrackId(), bpLogId))
                .thenReturn(patientSymptoms);
        //then
        List<PatientSymptom> actualPatientSymptoms = patientSymptomService
                .getSymptomsByBpLogId(requestDTO.getPatientTrackId(), bpLogId);
        PatientBpLogsDTO actualBpLogsDto = bpLogService.getPatientBpLogsWithSymptoms(requestDTO);
        int total = bpLogRepository.totalBpLogCount(requestDTO.getPatientTrackId());
        bpLogsDTO.setLimit(requestDTO.getLimit());
        bpLogsDTO.setSkip(requestDTO.getSkip());
        bpLogsDTO.setBpThreshold(Map.of(Constants.SYSTOLIC, Constants.BP_THRESHOLD_DIASTOLIC, Constants.DIASTOLIC,
                Constants.BP_THRESHOLD_DIASTOLIC));
        Assertions.assertNotNull(actualPatientSymptoms);
        Assertions.assertNotNull(actualBpLogsDto);
        Assertions.assertEquals(bpLogsDTO.getTotal(), total);
        Assertions.assertEquals(patientSymptoms.size(), actualPatientSymptoms.size());
        Assertions.assertNotEquals(bpLogsDTO, actualBpLogsDto);
        Assertions.assertNotEquals(bpLogsDTO.getBpLogList(), actualBpLogsDto.getBpLogList());

    }
}
