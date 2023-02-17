package com.mdtlabs.coreplatform.spiceservice.patientvisit.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.dto.TimezoneDTO;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;
import com.mdtlabs.coreplatform.common.util.DateUtil;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.repository.PatientVisitRepository;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.service.impl.PatientVisitServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class PatientVisitServiceImplTest {

    @InjectMocks
    private PatientVisitServiceImpl patientVisitService;
    @Mock
    private PatientVisitRepository patientVisitRepository;
    private CommonRequestDTO patientVisitRequest = TestDataProvider.getCommonRequestDTO();
    private PatientVisit patientVisit;

   // @Test
    @DisplayName("addPatientVisitWithExitingData Test")
    void addPatientVisitWithInvalidData() {
        //given
        Map<String, Long> addedPatientVisit = null;
        Timezone timeZone = new Timezone();
        timeZone.setOffset("");
        String startDate = "";
        String endDate = "";
        UserDTO userDTO = TestDataProvider.getUserDTO();
        TimezoneDTO timeDTO = userDTO.getTimezone();
        //when
        MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);
        userContextHolder.when(UserContextHolder::getUserDto).thenReturn(userDTO);
        MockedStatic<DateUtil> dateUtil = mockStatic(DateUtil.class);
        dateUtil.when(()->DateUtil.getStartOfDay(timeZone.getOffset())).thenReturn(startDate);
        dateUtil.when(()->DateUtil.getEndOfDay(timeZone.getOffset())).thenReturn(endDate);
        when(patientVisitRepository.getPatientVisitByTrackId(patientVisitRequest.getPatientTrackId(),
                startDate, endDate)).thenReturn(patientVisit);
       //then
        userContextHolder.close();
        dateUtil.close();
        addedPatientVisit = patientVisitService.addPatientVisit(patientVisitRequest);
        Assertions.assertNull(addedPatientVisit);
    }

    @Test
    @DisplayName("GetPatientVisitDatesNull Test")
    void getPatientVisitDatesNull() {
        //given
        List<PatientVisit> visitDates = new ArrayList<>();
        //when
        when(patientVisitRepository.getPatientVisitDates(patientVisitRequest.getPatientTrackId()))
                .thenReturn(visitDates);
        //then
        List<PatientVisit> actualList = patientVisitService
                .getPatientVisitDates(patientVisitRequest.getPatientTrackId());
        Assertions.assertNotNull(visitDates);
        Assertions.assertEquals(visitDates, actualList);
    }

}
