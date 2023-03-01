package com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider.getUserDTO;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.NutritionLifestyleResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientNutritionLifestyleRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.NutritionLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;
import com.mdtlabs.coreplatform.spiceservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.NutritionLifestyleService;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.repository.PatientNutritionLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.service.impl.PatientNutritionLifestyleServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class PatientNutritionLifestyleServiceImplTest {

    @InjectMocks
    private PatientNutritionLifestyleServiceImpl patientNutritionLifestyleService;
    @Mock
    private PatientNutritionLifestyleRepository lifestyleRepository;
    @Mock
    private NutritionLifestyleService nutritionLifestyleService;
    @Mock
    private UserApiInterface userApiInterface;
    private PatientNutritionLifestyle patientNutritionLifestyle;

    @Test
    @DisplayName("AddPatientNutritionLifestyleWithInvalidId Test")
    void addPatientNutritionLifestyleWithInvalidId() {
        //given
        PatientNutritionLifestyleRequestDTO requestDTO = new PatientNutritionLifestyleRequestDTO();
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                ()->patientNutritionLifestyleService.addPatientNutritionLifestyle(requestDTO));
    }

    @Test
    @DisplayName("AddPatientNutritionLifestyleWithValidData Test")
    void addPatientNutritionLifestyleWithValidData() {
        //given
        PatientNutritionLifestyleRequestDTO requestDTO = TestDataProvider.getNutritionLifestyleRequestDto();
        PatientNutritionLifestyle nutritionLifestyle = TestDataProvider.getPatientNutritionLifeStyle();
        nutritionLifestyle.setReferredBy(1l);
        nutritionLifestyle.setLifestyles(null);
        requestDTO.setNutritionist(Constants.BOOLEAN_FALSE);
        TestDataProvider.init();
        //when
        TestDataProvider.getStaticMock();
        when(lifestyleRepository.save(nutritionLifestyle)).thenReturn(nutritionLifestyle);
        //then
        PatientNutritionLifestyle actualResult = patientNutritionLifestyleService
                .addPatientNutritionLifestyle(requestDTO);
        TestDataProvider.cleanUp();
        Assertions.assertEquals(nutritionLifestyle, actualResult);
        Assertions.assertEquals(nutritionLifestyle.getPatientTrackId(), actualResult.getPatientTrackId());

    }

    //@Test
    @DisplayName("AddPatientNutritionLifestyle Test")
    void addPatientNutritionLifestyle() {
        //given
        PatientNutritionLifestyleRequestDTO requestDTO = TestDataProvider.getNutritionLifestyleRequestDto();
        PatientNutritionLifestyle nutritionLifestyle = TestDataProvider.getPatientNutritionLifeStyle();
        nutritionLifestyle.setReferredBy(1l);
        nutritionLifestyle.setAssessedBy(1l);
        nutritionLifestyle.setAssessedDate(new Date());
        requestDTO.setNutritionist(Constants.BOOLEAN_TRUE);
        nutritionLifestyle.setLifestyleAssessment(Constants.ASSESSMENT);
        NutritionLifestyle lifestyle = TestDataProvider.getNutritionLifestyle();
        requestDTO.setLifestyle(Set.of(1l));
        TestDataProvider.init();
        //when
        TestDataProvider.getStaticMock();
        when(nutritionLifestyleService.getNutritionLifestyleByIds(requestDTO.getLifestyle()))
                .thenReturn(Set.of(lifestyle));
        when(lifestyleRepository.save(nutritionLifestyle)).thenReturn(nutritionLifestyle);
        //then
        PatientNutritionLifestyle actualResult = patientNutritionLifestyleService
                .addPatientNutritionLifestyle(requestDTO);
        TestDataProvider.cleanUp();
        Assertions.assertNotNull(requestDTO.getLifestyle());
        Assertions.assertTrue(requestDTO.isNutritionist());
        Assertions.assertEquals(nutritionLifestyle, actualResult);
        Assertions.assertEquals(nutritionLifestyle.getPatientTrackId(), actualResult.getPatientTrackId());

    }
    @Test
    @DisplayName("GetNutritionLifestyleListWithInvalidId Test")
    void getNutritionLifestyleListWithInvalidId() {
        //given
        RequestDTO requestDTO = new RequestDTO();
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                ()->patientNutritionLifestyleService.getPatientNutritionLifeStyleList(requestDTO));
    }

    //@Test
    @DisplayName("GetPatientNutritionWithTrackId Test")
    void getPatientNutritionWithTrackId() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
       requestDTO.setNutritionist(Constants.BOOLEAN_TRUE);
//        requestDTO.setNutritionHistoryRequired(Constants.BOOLEAN_TRUE);
        patientNutritionLifestyle = TestDataProvider.getPatientNutritionLifeStyle();
        List<PatientNutritionLifestyle> nutritionLifestyles = List.of(patientNutritionLifestyle);
        NutritionLifestyleResponseDTO lifestyleResponseDTO = TestDataProvider.getNutritionLifestyleResponseDTO();
        List<NutritionLifestyleResponseDTO> responseDTOS = List.of(lifestyleResponseDTO);
        TestDataProvider.init();
        Map<Long, UserDTO> userMap = new HashMap<>();
        userMap.put(1l, TestDataProvider.getUserDTO());
        //when
        when(lifestyleRepository.getPatientNutritionLifestyles(requestDTO.getPatientTrackId(),
                requestDTO.getTenantId(), null,
                Constants.BOOLEAN_TRUE, null)).thenReturn(nutritionLifestyles);
        TestDataProvider.getStaticMock();
        when(userApiInterface.getUsers(Constants.BEARER+1L,
                1L, Set.of(1l)).getBody()).thenReturn(userMap);
        //then
        List<NutritionLifestyleResponseDTO> actualResponse = patientNutritionLifestyleService
                .getPatientNutritionLifeStyleList(requestDTO);
        TestDataProvider.cleanUp();
        Assertions.assertEquals(responseDTOS, actualResponse);
    }

    @Test
    @DisplayName("UpdatePatientNutritionLifeStyleWithNull Test")
    void updatePatientNutritionLifeStyleWithNull() {
        //
        PatientNutritionLifestyleRequestDTO requestDTO = null;
        //when
        Assertions.assertThrows(SpiceValidation.class,
                ()->patientNutritionLifestyleService.updatePatientNutritionLifestyle(requestDTO));
    }

    @ParameterizedTest
    @DisplayName("UpdateLifeStyleWithInvalidPatientId Test")
    @CsvSource({", ", "1,", ",1",})
    void updateLifeStyleWithInvalidPatientId(Long patientTrackId, Long patientVisitId) {
        //given
        PatientNutritionLifestyleRequestDTO requestDTO = new PatientNutritionLifestyleRequestDTO();
        requestDTO.setPatientTrackId(patientTrackId);
        requestDTO.setPatientVisitId(patientVisitId);

        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                ()->patientNutritionLifestyleService.updatePatientNutritionLifestyle(requestDTO));
    }

    @Test
    @DisplayName("UpdatePatientNutritionLifestyleWithNull Test")
    void updatePatientNutritionLifestyleWithNull() {
        //given
        PatientNutritionLifestyleRequestDTO requestDTO = new PatientNutritionLifestyleRequestDTO();
        requestDTO.setPatientVisitId(1l);
        requestDTO.setPatientTrackId(1l);
        requestDTO.setLifestyles(List.of(new PatientNutritionLifestyle()));
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> patientNutritionLifestyleService.updatePatientNutritionLifestyle(requestDTO));
    }

    @Test
    @DisplayName("UpdatePatientNutritionLifestyleWithLifestyleAssessmentNull Test")
    void updatePatientNutritionLifestyleWithAssessmentNull() {
        //given
        PatientNutritionLifestyleRequestDTO requestDTO = new PatientNutritionLifestyleRequestDTO();
        requestDTO.setPatientVisitId(1l);
        requestDTO.setPatientTrackId(1l);
        PatientNutritionLifestyle lifestyle = new PatientNutritionLifestyle();
        lifestyle.setId(1l);
        requestDTO.setLifestyles(List.of(lifestyle));
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                () -> patientNutritionLifestyleService.updatePatientNutritionLifestyle(requestDTO));
    }

    @Test
    @DisplayName("UpdatePatientLifestyle Test")
    void updatePatientLifestyle() {
        //given
        patientNutritionLifestyle = TestDataProvider.getPatientNutritionLifeStyle();
        PatientNutritionLifestyleRequestDTO requestDTO = TestDataProvider.getNutritionLifestyleRequestDto();
        requestDTO.setLifestyles(List.of(patientNutritionLifestyle));
        requestDTO.setLifestyleAssessment(Constants.ASSESSMENT);
        patientNutritionLifestyle.setLifestyleAssessment(Constants.ASSESSMENT);
        List<PatientNutritionLifestyle> nutritionLifestyles = List.of(patientNutritionLifestyle);
        List<Long> ids = List.of(1l);
        TestDataProvider.init();
        //when
        when(lifestyleRepository.getPatientNutritionLifestyleByIds(ids,
                requestDTO.getPatientTrackId())).thenReturn(nutritionLifestyles);
        TestDataProvider.getStaticMock();
        when(lifestyleRepository.saveAll(nutritionLifestyles)).thenReturn(nutritionLifestyles);
        //then
        List<PatientNutritionLifestyle> actualList = patientNutritionLifestyleService
                .updatePatientNutritionLifestyle(requestDTO);
        TestDataProvider.cleanUp();
        Assertions.assertEquals(nutritionLifestyles, actualList);
    }

    @Test
    @DisplayName("UpdatePatientLifestyleViewWithNull Test")
    void updatePatientLifestyleViewWithNull() {
        //given
        CommonRequestDTO requestDTO = new CommonRequestDTO();
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                ()->patientNutritionLifestyleService.updatePatientNutritionLifestyleView(requestDTO));
    }

    @Test
    @DisplayName("UpdatePatientLifestyleView Test")
    void updatePatientLifestyleView()  {
        //given
        CommonRequestDTO requestDTO = TestDataProvider.getCommonRequestDTO();
        patientNutritionLifestyle = TestDataProvider.getPatientNutritionLifeStyle();
        List<PatientNutritionLifestyle> patientNutritionLifestyles = List.of(patientNutritionLifestyle);
        List<PatientNutritionLifestyle> lifestyles = new ArrayList<>();
        //when
        when(lifestyleRepository.getPatientNutritionLifestyles(requestDTO.getPatientTrackId(),
                requestDTO.getTenantId(), Constants.BOOLEAN_TRUE, null,
                Constants.BOOLEAN_FALSE)).thenReturn(patientNutritionLifestyles);
        when(lifestyleRepository.saveAll(lifestyles)).thenReturn(lifestyles);
        //then
        boolean actualResult = patientNutritionLifestyleService.updatePatientNutritionLifestyleView(requestDTO);
        Assertions.assertTrue(actualResult);
    }

    @Test
    @DisplayName("UpdatePatientLifestyleViewWithAssessmentDate Test")
    void updatePatientLifestyleViewWithDate()  {
        //given
        CommonRequestDTO requestDTO = TestDataProvider.getCommonRequestDTO();
        patientNutritionLifestyle = TestDataProvider.getPatientNutritionLifeStyle();
        patientNutritionLifestyle.setAssessedDate(new Date());
        patientNutritionLifestyle.setViewed(Constants.BOOLEAN_TRUE);
        List<PatientNutritionLifestyle> patientNutritionLifestyles = List.of(patientNutritionLifestyle);
        List<PatientNutritionLifestyle> lifestyles = new ArrayList<>();
        lifestyles.add(patientNutritionLifestyle);
        TestDataProvider.init();
        //when
        when(lifestyleRepository.getPatientNutritionLifestyles(requestDTO.getPatientTrackId(),
                requestDTO.getTenantId(), Constants.BOOLEAN_TRUE, null,
                Constants.BOOLEAN_FALSE)).thenReturn(patientNutritionLifestyles);
        TestDataProvider.getStaticMock();
        when(lifestyleRepository.saveAll(lifestyles)).thenReturn(lifestyles);
        //then
        boolean actualResult = patientNutritionLifestyleService.updatePatientNutritionLifestyleView(requestDTO);
        TestDataProvider.cleanUp();
        Assertions.assertTrue(actualResult);
    }

    @Test
    @DisplayName("RemovePatientNutritionLifestyleWithInvalidId Test")
    void removePatientNutritionLifestyleWithInvalidId() {
        //given
        patientNutritionLifestyle = new PatientNutritionLifestyle();
        //when
        Assertions.assertThrows(DataNotFoundException.class,
                ()->patientNutritionLifestyleService.removePatientNutritionLifestyle(patientNutritionLifestyle));
    }

    @ParameterizedTest
    @DisplayName("RemovePatientWithInvalidPatientId Test")
    @CsvSource({", ", "1, ", ", 1"})
    void removePatientWithInvalidPatientId(Long patientVisitId, Long patientTrackId) {
        //given
        patientNutritionLifestyle = new PatientNutritionLifestyle();
        patientNutritionLifestyle.setId(1l);
        patientNutritionLifestyle.setPatientVisitId(patientVisitId);
        patientNutritionLifestyle.setPatientTrackId(patientTrackId);
        //when
        Assertions.assertThrows(DataNotAcceptableException.class,
                ()->patientNutritionLifestyleService.removePatientNutritionLifestyle(patientNutritionLifestyle));
    }

    @Test
    @DisplayName("RemovePatientNutritionLifestyle Test")
    void removePatientNutritionLifestyle() {
        //given
        boolean status = true;
        patientNutritionLifestyle = TestDataProvider.getPatientNutritionLifeStyle();
        //when
        when(lifestyleRepository.findByIdAndPatientTrackId(patientNutritionLifestyle.getId(),
                patientNutritionLifestyle.getPatientTrackId())).thenReturn(patientNutritionLifestyle);
        when(lifestyleRepository.save(patientNutritionLifestyle)).thenReturn(patientNutritionLifestyle);
        //then
        boolean actualStatus = patientNutritionLifestyleService
                .removePatientNutritionLifestyle(patientNutritionLifestyle);
        Assertions.assertTrue(actualStatus);
        Assertions.assertEquals(status, actualStatus);

    }

    @Test
    @DisplayName("GetNutritionReviewedCount Test")
    void testGetNutritionReviewedCount() {
        //given
        Long patientTrackId = 1l;
        int count = 10;
        //when
        when(lifestyleRepository.getNutritionLifestyleReviewedCount(patientTrackId)).thenReturn(count);
        //then
        int actualCount = patientNutritionLifestyleService.getNutritionLifestyleReviewedCount(patientTrackId);
        Assertions.assertEquals(count, actualCount);
    }
}
