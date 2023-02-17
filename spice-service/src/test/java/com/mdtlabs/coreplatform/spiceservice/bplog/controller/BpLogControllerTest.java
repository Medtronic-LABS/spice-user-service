package com.mdtlabs.coreplatform.spiceservice.bplog.controller;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.model.dto.spice.BpLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientBpLogsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.spiceservice.CommonTest;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *  BpLogControllerTest class used to test all possible positive
 *  and negative cases for all methods and conditions used in BpLogController class.
 * </p>
 *
 * @author Jaganathan created on Jan 30, 2023
 */
@ExtendWith(MockitoExtension.class)
public class BpLogControllerTest {

    @InjectMocks()
    private BpLogController bpLogController;
    @Mock()
    private BpLogService bpLogService;
    private BpLog bpLog = TestDataProvider.getBpLog(80, 50, List.of(), 0);
    private RequestDTO requestDTO = TestDataProvider.getRequestDto();
    private PatientBpLogsDTO patientBpLogsDTO = TestDataProvider.getPatientBpLogDTO();
    private SuccessResponse<PatientBpLogsDTO> patientBpLogsDTOSuccessResponse;
    private SuccessResponse<BpLogDTO> bpLogDTOSuccessResponse;

    @Test
    @DisplayName("BpLogSave Test")
    void addBpLog() {
        //given
        bpLog.setType("medical review");
        //when
        when(bpLogService.addBpLog(bpLog, true)).thenReturn(bpLog);
        //then
        bpLogDTOSuccessResponse = bpLogController.addBpLog(bpLog);
        Assertions.assertEquals(bpLogDTOSuccessResponse.getStatusCode(), HttpStatus.CREATED);
        Assertions.assertEquals( bpLog.getType(),bpLogService.addBpLog(bpLog, true).getType());
        Assertions.assertEquals(bpLog.getAvgSystolic(),
                bpLogService.addBpLog(bpLog, true).getAvgSystolic());
        Assertions.assertEquals(bpLog.getAvgDiastolic(),
                bpLogService.addBpLog(bpLog, true).getAvgDiastolic());
    }

    @Test
    @DisplayName("GetBpLogByPatientTrackerId")
    void getBpLogsByPatientTrackerId() {
        //when
        when(bpLogService.getPatientBpLogsWithSymptoms(requestDTO)).thenReturn(patientBpLogsDTO);
        //then
        patientBpLogsDTOSuccessResponse = bpLogController.getBpLogsByPatientTrackId(requestDTO);
        Assertions.assertEquals(patientBpLogsDTOSuccessResponse.getStatusCode(), HttpStatus.OK);
        Assertions.assertEquals(patientBpLogsDTO.getLatestBpLog().getPatientTrackId(),
                bpLogService.getPatientBpLogsWithSymptoms(requestDTO).getLatestBpLog().getPatientTrackId());
        Assertions.assertEquals(patientBpLogsDTO, bpLogService.getPatientBpLogsWithSymptoms(requestDTO));

    }

}
