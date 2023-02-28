package com.mdtlabs.coreplatform.spiceservice.patienttracker.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;

import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.model.dto.spice.ConfirmDiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTrackerDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *  PatientTrackerControllerTest class used to test all possible positive
 *  and negative cases for all methods and conditions used in PatientTrackerController class.
 * </p>
 *
 * @author Jaganathan created on Jan 30, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PatientTrackerControllerTest {

    @Mock
    private PatientTrackerService patientTrackerService;
    @InjectMocks
    private PatientTrackerController patientTrackerController;
    //given
    private PatientTracker patientTracker = TestDataProvider.getPatientTracker();
    private ConfirmDiagnosisDTO diagnosisDTO = TestDataProvider.getConfirmDiagnosisDTO();
    //response
    private PatientTracker actualPatientTracker;
    private SuccessResponse<PatientTracker> response;
    private SuccessResponse<ConfirmDiagnosisDTO> diagnosisResponse;
    @Test
    @DisplayName("AddPatientTracker Test")
    void addPatientTracker() {
        //given
        PatientTrackerDTO patientTrackerDTO = TestDataProvider.getPatientTrackerDTO();
        //when
        when(patientTrackerService.addOrUpdatePatientTracker(patientTracker)).thenReturn(patientTracker);
        //then
        response = patientTrackerController.addPatientTracker(patientTrackerDTO);
        Assertions.assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Assertions.assertNotNull(patientTracker);
        actualPatientTracker = patientTrackerService.addOrUpdatePatientTracker(patientTracker);
        Assertions.assertEquals(patientTracker, actualPatientTracker);
        Assertions.assertEquals(patientTracker.getPatientId(), actualPatientTracker.getPatientId());
        Assertions.assertNotEquals(patientTracker,
                patientTrackerService.addOrUpdatePatientTracker(new PatientTracker()));

    }

    @Test
    @DisplayName("GetPatientTracker Test")
    void getPatientTracker() {
        //given
        Long id = 1l;
        //when
        when(patientTrackerService.getPatientTrackerById(id)).thenReturn(patientTracker);
        when(patientTrackerService.getPatientTrackerById(0)).thenReturn(null);
        //then
        response = patientTrackerController.getPatientTrackerById(id);
        actualPatientTracker = patientTrackerService.getPatientTrackerById(id);
        Assertions.assertEquals(null, patientTrackerService.getPatientTrackerById(0));
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertEquals(patientTracker, actualPatientTracker);
        Assertions.assertEquals(patientTracker.getId(), actualPatientTracker.getId());

    }

    @Test
    @DisplayName("UpdateConfirmDiagnosis Test")
    void updateConfirmDiagnosis() {
        //when
        when(patientTrackerService.updateConfirmDiagnosis(diagnosisDTO)).thenReturn(diagnosisDTO);
        //then
        diagnosisResponse = patientTrackerController.updateConfirmDiagnosis(diagnosisDTO);
        Assertions.assertEquals(HttpStatus.OK, diagnosisResponse.getStatusCode());
        Assertions.assertEquals(diagnosisDTO, patientTrackerService.updateConfirmDiagnosis(diagnosisDTO));
        Assertions.assertEquals(diagnosisDTO.getIsConfirmDiagnosis(),
                patientTrackerService.updateConfirmDiagnosis(diagnosisDTO).getIsConfirmDiagnosis());
    }
}
