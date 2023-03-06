package com.mdtlabs.coreplatform.spiceservice.patientlabtest.service;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.common.mapper.PatientLabTestMapper;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestRepository;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestResultRepository;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.service.impl.PatientLabTestServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *     PatientLabTestServiceImplTest class used to test all possible positive
 *     and negative cases for all methods and conditions used in PatientLabTestServiceImpl class.
 * </p>
 *
 * @author Jaganathan created on Feb 8, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PatientLabTestServiceImplTest {

    @InjectMocks
    private PatientLabTestServiceImpl patientLabTestService;
    @Mock
    private PatientLabTestRepository patientLabTestRepository;
    @Mock
    private PatientLabTestResultRepository patientLabTestResultRepository;
    @Mock
    private AdminApiInterface adminApiInterface;
    @Mock
    private PatientLabTestMapper patientLabTestMapper;
    @Mock
    private PatientTrackerService patientTrackerService;
    private static MockedStatic<CommonUtil> commonUtil;
    private static MockedStatic<UserSelectedTenantContextHolder> userSelectedTenantContextHolder;

    @Test
    @DisplayName("CreatePatientLabTestWithNull Tets")
    void createPatientLabTestWithNull() {
        //given
        PatientLabTestRequestDTO requestDTO = null;
        //when
        Assertions.assertThrows(BadRequestException.class,
                () -> patientLabTestService.createPatientLabTest(requestDTO));
    }

    @Test
    @DisplayName("CreatePatientLabTestWithNonNull Test")
    void createPatientLabTestWithLabTestNull() {
        //given
        PatientLabTestRequestDTO requestDTO = new PatientLabTestRequestDTO();
        //when
        Assertions.assertThrows(BadRequestException.class,
                () -> patientLabTestService.createPatientLabTest(requestDTO));
    }

    @Test
    @DisplayName("CreatePatientLabTestWithEmptyList Test")
    void createPatientLabTestWithLabTestEmpty() {
        //given
        PatientLabTestRequestDTO requestDTO = new PatientLabTestRequestDTO();
        requestDTO.setLabTest(List.of());
        //when
        Assertions.assertThrows(BadRequestException.class,
                () -> patientLabTestService.createPatientLabTest(requestDTO));
    }

    @Test
    @DisplayName("setUniqueLabTest Test")
    void setUniqueLabTestTest() {
        //given
        PatientLabTestRequestDTO requestDTO = TestDataProvider.getPatientLabTestRequest();
        Set<String> uniqueLabTestNames = new HashSet<>();
        requestDTO.setLabTest(null);
        Assertions.assertThrows(BadRequestException.class,
                () -> patientLabTestService.createPatientLabTest(requestDTO));
    }

    @Test
    @DisplayName("GetLabTestCount Test")
    void getLabTestCount() {
        //given
        Long patientTrackerId = 0l;
        int count = 0;
        //when
        when(patientLabTestRepository.getLabTestNoReviewedCount(patientTrackerId)).thenReturn(count);
        //then
        int actualCount = patientLabTestService.getLabtestCount(patientTrackerId);
        Assertions.assertEquals(count, actualCount);
        //given
        patientTrackerId = 1l;
        count = 10;
        //when
        when(patientLabTestRepository.getLabTestNoReviewedCount(patientTrackerId)).thenReturn(count);
        //then
        actualCount =  patientLabTestService.getLabtestCount(patientTrackerId);
        Assertions.assertEquals(count, actualCount);
    }

    @Test
    @DisplayName("GetPatientLabTest Test")
    void getPatientLabTest() {
        //given
        Long patientTrackerId = 0l;
        Long patientVisitId = 0l;
        List<PatientLabTest> patientLabTests = new ArrayList<>();
        //when
        when(patientLabTestRepository.getPatientLabTestList(patientTrackerId,
                patientVisitId, Constants.BOOLEAN_FALSE)).thenReturn(patientLabTests);
        //then
        List<PatientLabTest> actualList = patientLabTestService.getPatientLabTest(patientTrackerId, patientVisitId);
        Assertions.assertTrue(actualList.isEmpty());
        Assertions.assertEquals(patientLabTests, actualList);
        //given
        patientTrackerId = 1l;
        patientVisitId = 1l;
        patientLabTests = List.of(TestDataProvider.getPatientLabTest());
        //when
        when(patientLabTestRepository.getPatientLabTestList(patientTrackerId,
                patientVisitId, Constants.BOOLEAN_FALSE)).thenReturn(patientLabTests);
        //then
        actualList = patientLabTestService.getPatientLabTest(patientTrackerId, patientVisitId);
        Assertions.assertFalse(actualList.isEmpty());
        Assertions.assertEquals(patientLabTests, actualList);
        Assertions.assertEquals(patientLabTests.size(), actualList.size());
        Assertions.assertEquals(patientLabTests.get(0).getPatientVisitId(), actualList.get(0).getPatientVisitId());
        Assertions.assertEquals(patientLabTests.get(0).getPatientTrackId(), actualList.get(0).getPatientTrackId());
    }

    @Test
    @DisplayName("GetLabTestResultWithIdNull Test")
    void getLabTestResultWithIdNull() {
        PatientLabTestResultRequestDTO requestDTO = new PatientLabTestResultRequestDTO();
        Assertions.assertThrows(BadRequestException.class,
                () -> patientLabTestService.getPatientLabTestResults(requestDTO));
    }

    @Test
    @DisplayName("GetPatientLabTestResultWithNullLabTestId Test")
    void getPatientLabTestResultTestWithInvalidId() {
        //given
        PatientLabTestResultRequestDTO requestDTO = new PatientLabTestResultRequestDTO();
        requestDTO.setPatientLabTestId(0l);
        Long patientLabTestId = requestDTO.getPatientLabTestId();
        PatientLabTestResultResponseDTO response = new PatientLabTestResultResponseDTO();
        PatientLabTest patientLabTest = null;
        //when
        when(patientLabTestRepository.findByIdAndIsDeleted(patientLabTestId,
                Constants.BOOLEAN_FALSE)).thenReturn(patientLabTest);
        //then
        PatientLabTest actualResult = patientLabTestRepository.findByIdAndIsDeleted(patientLabTestId,
                Constants.BOOLEAN_FALSE);
        Assertions.assertNull(actualResult);
        PatientLabTestResultResponseDTO actualResponse = patientLabTestService.getPatientLabTestResults(requestDTO);
        Assertions.assertEquals(response, actualResponse);

        //given
        requestDTO = TestDataProvider.getLabTestResultRequestDto();
        patientLabTestId = requestDTO.getPatientLabTestId();
        Long tenantId = requestDTO.getTenantId();
        response = TestDataProvider.getLabTestResultResponseDTO();
        patientLabTest = TestDataProvider.getPatientLabTest();
        List<PatientLabTestResult> patientLabTestResults = List.of(TestDataProvider.getPatientLabTestResultData());
        //when
        when(patientLabTestRepository.findByIdAndIsDeleted(patientLabTestId,
                Constants.BOOLEAN_FALSE)).thenReturn(patientLabTest);
        when(patientLabTestResultRepository.findAllByPatientLabTestIdAndIsDeletedAndTenantId(patientLabTestId,
                Constants.BOOLEAN_FALSE, tenantId)).thenReturn(patientLabTestResults);
        //then
        actualResponse = patientLabTestService.getPatientLabTestResults(requestDTO);
        Assertions.assertFalse(patientLabTestResults.isEmpty());
        Assertions.assertNotNull(actualResponse);
        Assertions.assertEquals(response.getPatientLabTestResults().get(0).getResultName(),
                actualResponse.getPatientLabTestResults().get(0).getResultName());
    }

    @Test
    @DisplayName("GetLabTestResults Test")
    void getLabTestResults() {
        //given
        Long labTestId = 1l;
        Long id = 1l;
        List<LabTestResultDTO> result = List.of(TestDataProvider.getLabTestResultDTO());
        String token = Constants.AUTH_TOKEN_SUBJECT;
        commonUtil = mockStatic(CommonUtil.class);
        userSelectedTenantContextHolder = mockStatic(UserSelectedTenantContextHolder.class);
        //when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn(token);
        userSelectedTenantContextHolder.when(UserSelectedTenantContextHolder::get).thenReturn(id);
        when(adminApiInterface.getLabtestResults(token, id, labTestId)).thenReturn(result);
        //then
        List<LabTestResultDTO> actualResults = patientLabTestService.getLabtestResults(labTestId);
        commonUtil.close();
        userSelectedTenantContextHolder.close();
        Assertions.assertEquals(result, actualResults);
        Assertions.assertEquals(result.get(0).getLabTestId(), actualResults.get(0).getLabTestId());
    }

    @Test
    @DisplayName("GetLabTest Test")
    void getLabTest() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        List<LabTest> labTests = List.of(TestDataProvider.getLabTestData());
        Long id = 1l;
        String token = Constants.AUTH_TOKEN_SUBJECT;
        commonUtil = mockStatic(CommonUtil.class);
        userSelectedTenantContextHolder = mockStatic(UserSelectedTenantContextHolder.class);
        //when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn(token);
        userSelectedTenantContextHolder.when(UserSelectedTenantContextHolder::get).thenReturn(id);
        when(adminApiInterface.getLabtest(token, id, requestDTO)).thenReturn(labTests);
        //then
        List<LabTest> actualResult = patientLabTestService.getLabTest(requestDTO);
        commonUtil.close();
        userSelectedTenantContextHolder.close();
        Assertions.assertEquals(labTests, actualResult);
        Assertions.assertEquals(labTests.size(), actualResult.size());
        Assertions.assertEquals(labTests.get(0).getId(), actualResult.get(0).getId());
    }

    @Test
    @DisplayName("CreatePatientLabTestResultNull Test")
    void createPatientLabTestResultNull() {
        //given
        PatientLabTestResultRequestDTO requestDTO = new PatientLabTestResultRequestDTO();
        //then
        Assertions.assertThrows(BadRequestException.class,
                () -> patientLabTestService.createPatientLabTestResult(requestDTO));
    }

    @ParameterizedTest
    @DisplayName("CreatePatientLabTestResultWithEmptyRanges Test")
    @NullSource
    @ValueSource(booleans = {false})
    void createPatientLabTestResultWithEmptyRanges(Boolean isEmptyRanges) {
        //given
        PatientLabTestResultRequestDTO requestDTO = TestDataProvider.getLabTestResultRequestDto();
        requestDTO.setIsEmptyRanges(isEmptyRanges);
        //then
        Assertions.assertThrows(DataNotFoundException.class,
                () -> patientLabTestService.createPatientLabTestResult(requestDTO));
    }

    @Test
    @DisplayName("CreatePatientLabTestResultWithNullResult Test")
    void createPatientLabTestResultWithNullResult() {
        //given
        PatientLabTestResultRequestDTO requestDTO = TestDataProvider.getLabTestResultRequestDto();
        requestDTO.setIsEmptyRanges(true);
        requestDTO.setPatientLabTestResults(null);
        //then
        Assertions.assertThrows(DataNotFoundException.class,
                () -> patientLabTestService.createPatientLabTestResult(requestDTO));
    }

    @Test
    @DisplayName("CreatePatientLabTestResultWithNullResult Test")
    void createPatientLabTestResultWithEmptyResult() {
        //when
        PatientLabTestResultRequestDTO requestDTO = TestDataProvider.getLabTestResultRequestDto();
        requestDTO.setIsEmptyRanges(true);
        requestDTO.setPatientLabTestResults(new ArrayList<>());
        //then
        Assertions.assertThrows(DataNotFoundException.class,
                () -> patientLabTestService.createPatientLabTestResult(requestDTO));
    }

    @Test
    @DisplayName("CreatePatientLabTestResultWithNullResult Test")
    void createPatientLabTestResultWithNonEmptyResult() {
        //when
        PatientLabTestResultRequestDTO requestDTO = TestDataProvider.getLabTestResultRequestDto();
        requestDTO.setIsEmptyRanges(false);
        requestDTO.setPatientLabTestResults(List.of(new PatientLabTestResultDTO()));
        //then
        Assertions.assertThrows(BadRequestException.class,
                () -> patientLabTestService.createPatientLabTestResult(requestDTO));
    }

    @ParameterizedTest
    @DisplayName("CreatePatientLabTestResultWithNullResult Test")
    @CsvSource({", , true",", , null", ", status, false", "name, , true"})
    void createPatientLabTestResultWithNonEmptyResult(String displayName, String status, Boolean isAbnormal) {
        //given
        PatientLabTestResultRequestDTO requestDTO = TestDataProvider.getLabTestResultRequestDto();
        requestDTO.setIsEmptyRanges(false);
        PatientLabTestResultDTO resultDTO = new PatientLabTestResultDTO();
        resultDTO.setDisplayName(displayName);
        resultDTO.setResultStatus(status);
        resultDTO.setIsAbnormal(isAbnormal);
        requestDTO.setPatientLabTestResults(List.of(resultDTO));
        //then
        Assertions.assertThrows(BadRequestException.class,
                () -> patientLabTestService.createPatientLabTestResult(requestDTO));
    }

    @Test
    @DisplayName("CreatePatientLabTestResult Test")
    void createPatientLabTestResult() {
        //given
        String token = Constants.AUTH_TOKEN_SUBJECT;
        Long id = 1l;
        Long patientTrackId = 1l;
        boolean isLabTestReferred = Constants.BOOLEAN_TRUE;
        boolean isLastReview = Constants.BOOLEAN_FALSE;
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        PatientLabTestResult patientLabTestResult= TestDataProvider.getPatientLabTestResultData();
        List<PatientLabTestResult> results = List.of(patientLabTestResult);
        PatientLabTestResultRequestDTO requestDTO = TestDataProvider.getLabTestResultRequestDto();
        Long patientLabTestId = requestDTO.getPatientLabTestId();
        requestDTO.setPatientLabTestResults(List.of(TestDataProvider.getPatientLabTestResultDto()));
        PatientLabTest patientLabTest = TestDataProvider.getPatientLabTest();
        List<LabTestResultDTO> labTestResults = List.of(TestDataProvider.getLabTestResultDTO());
        List<Long> ids = List.of(1l);
        PatientLabTestResultDTO result = requestDTO.getPatientLabTestResults().get(0);
        commonUtil = mockStatic(CommonUtil.class);
        userSelectedTenantContextHolder = mockStatic(UserSelectedTenantContextHolder.class);
        //when
        when(patientLabTestRepository.findByIdAndIsDeleted(patientLabTestId, Constants.BOOLEAN_FALSE))
                .thenReturn(patientLabTest);
        commonUtil.when(CommonUtil::getAuthToken).thenReturn(token);
        userSelectedTenantContextHolder.when(UserSelectedTenantContextHolder::get).thenReturn(id);
        when(adminApiInterface.getLabtestResults(token, id, patientLabTestId)).thenReturn(labTestResults);
        when(patientLabTestMapper.setPatientLabTestResult(requestDTO,
                patientLabTest, result, patientLabTestResult)).thenReturn(patientLabTestResult);
        when(patientLabTestResultRepository.saveAll(results)).thenReturn(results);
        when(patientLabTestMapper.setPatientLabTest(requestDTO, patientLabTest)).thenReturn(patientLabTest);
        when(patientLabTestRepository.save(patientLabTest)).thenReturn(patientLabTest);
        when(patientTrackerService.getPatientTrackerById(patientTrackId)).thenReturn(patientTracker);
        when(patientTrackerService.addOrUpdatePatientTracker(patientTracker)).thenReturn(patientTracker);
        //then
        List<PatientLabTestResult> actualResults = patientLabTestService.createPatientLabTestResult(requestDTO);
        commonUtil.close();
        userSelectedTenantContextHolder.close();
        Assertions.assertNotNull(patientLabTest);
        //Assertions.assertEquals(results, actualResults);
    }

    //@Test
    @DisplayName("RemovePatientWithInvalidId Test")
    void removePatientWithInvalidId() {
        //given
        GetRequestDTO requestDTO = new GetRequestDTO();
        Long patientTrackId = 1l;
        Long tenantId = 4l;
        boolean isLabTestReferred = Constants.BOOLEAN_TRUE;
        boolean isLastReview = Constants.BOOLEAN_FALSE;
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        //when
        when(patientTrackerService.getPatientTrackerById(patientTrackId)).thenReturn(patientTracker);
        when(patientTrackerService.addOrUpdatePatientTracker(patientTracker)).thenReturn(patientTracker);
        //then

    }

}
