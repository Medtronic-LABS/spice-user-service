package com.mdtlabs.coreplatform.spiceservice.screeninglog.service.impl;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;

import org.json.simple.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioDataDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioMetricsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OldMentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OldPhq4DTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OldScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningResponseDTO;
import com.mdtlabs.coreplatform.common.model.entity.DeviceDetails;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLogDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealthDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.common.mapper.ScreeningMapper;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientDiagnosisRepository;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.CustomizedModulesService;
import com.mdtlabs.coreplatform.spiceservice.devicedetails.service.DeviceDetailsService;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.repository.PatientSymptomRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.repository.ScreeningLogRepository;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;
import com.nimbusds.jose.shaded.json.parser.ParseException;

/**
 * <p>
 * ScreeningLogServiceImplTest class used to test all possible positive
 * and negative cases for all methods and conditions used in
 * ScreeningLogServiceImpl class.
 * </p>
 *
 * @author Nandhakumar Karthikeyan created on Feb 10, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ScreeningLogServiceImplTest {

    @InjectMocks
    ScreeningLogServiceImpl screeningLogServiceImpl;

    @Mock
    AdminApiInterface apiInterface;
    @Mock
    BpLogService bpLogService;
    @Mock
    CustomizedModulesService customizedModulesService;
    @Mock
    DeviceDetailsService deviceDetailsService;
    @Mock
    GlucoseLogService glucoseLogService;
    @Mock
    MentalHealthService mentalHealthService;
    @Mock
    PatientTrackerService patientTrackerService;
    @Mock
    ScreeningLogRepository screeningLogRepository;
    @Mock
    ScreeningMapper screeningMapper;
    @Mock
    PatientDiagnosisRepository patientDiagnosisRepository;
    @Mock
    ModelMapper modelMapper;

    @Test
    @DisplayName("addScreeningLog screeningLogDTO Data Null Test")
    void addScreeningLogNullTest() {
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        Assertions.assertThrows(BadRequestException.class, () -> {
            screeningLogServiceImpl.addScreeningLog(screeningLogDTO);
        });
    }

    @Test
    @DisplayName("addScreeningLog BpLogDetails Null Test")
    void addScreeningLogNullTestNull() {
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        screeningLogDTO.getBpLog().setBpLogDetails(null);
        Assertions.assertThrows(BadRequestException.class, () -> {
            screeningLogServiceImpl.addScreeningLog(screeningLogDTO);
        });
    }

    @Test
    @DisplayName("addScreeningLog screeningLogDTO Null Test")
    void addScreeningLogEmpty() {
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        screeningLogDTO.getBpLog().setBpLogDetails(null);
        Assertions.assertThrows(BadRequestException.class, () -> {
            screeningLogServiceImpl.addScreeningLog(null);
        });
    }

    @Test
    @DisplayName("addScreeningLog Test Positive Cases")
    void addScreeningLog() {
        // given
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        // screeningLogDTO.setUnitMeasurement("imperial");
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLogDTO.getBpLog().setBpLogDetails(TestDataProvider.getBpLogDetails());
        Site site = TestDataProvider.getSiteObject();
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        ScreeningLog screeningLogWithId = TestDataProvider.getScreeningLog();
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        ScreeningLog newScreeningLog = new ScreeningLog();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        Map<String, Object> customizationModule = new HashMap<String, Object>();

        // Test Cases Values
        screeningLogDTO.setCustomizedWorkflows(List.of(customizationModule));
        screeningLogDTO.setGlucoseLog(null);
        screeningLogWithId.setId(1l);
        screeningLogWithOutId.setIsLatest(true);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1l2l345l")).thenReturn(patientTracker);
        when(screeningMapper.mapScreeningLog(screeningLogDTO, newScreeningLog, site)).thenReturn(screeningLog);
        when(screeningMapper.mapPatientTracker(patientTracker, screeningLogDTO, site)).thenReturn(patientTracker);
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLogWithId);

        // then
        ScreeningLog response = screeningLogServiceImpl.addScreeningLog(screeningLogDTO);
        Assertions.assertNotNull(siteDetails.getBody());
        Assertions.assertNotNull(response);
        Assertions.assertNotNull(response.getId());
        Assertions.assertEquals(site.getId(), response.getSiteId());
        Assertions.assertEquals(site.getCountryId(), response.getCountryId());
        commonUtil.close();
        userHolder.close();
    }

    @Test
    @DisplayName("addScreeningLog site Null Test")
    void addScreeningLogSiteNullTest() {
        // given
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        screeningLogDTO.getBpLog().setBpLogDetails(TestDataProvider.getBpLogDetails());
        ScreeningLog screeningLogWithId = TestDataProvider.getScreeningLog();
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        screeningLogWithId.setId(1l);
        screeningLogWithOutId.setIsLatest(true);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(null, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);

        // then
        Assertions.assertThrows(DataNotAcceptableException.class, () -> {
            screeningLogServiceImpl.addScreeningLog(screeningLogDTO);
        });
        commonUtil.close();
        userHolder.close();
    }

    //@Test
    @DisplayName("addScreeningLogWithNewPatientTracker Test")
    void addScreeningLogWithNewPatientTracker() {
        // given
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLogDTO.getBpLog().setBpLogDetails(TestDataProvider.getBpLogDetails());
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        ScreeningLog screeningLogWithId = TestDataProvider.getScreeningLog();
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        ScreeningLog newScreeningLog = new ScreeningLog();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        Site site = TestDataProvider.getSiteObject();

        // setTest Data
        screeningLogWithId.setId(1l);
        screeningLogWithOutId.setIsLatest(true);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1l2l345l")).thenReturn(null);
        when(screeningMapper.mapScreeningLog(screeningLogDTO, newScreeningLog, site)).thenReturn(screeningLog);
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLogWithId);
        when(screeningMapper.mapPatientTracker(new PatientTracker(), screeningLogDTO, site)).thenReturn(patientTracker);

        // then
        ScreeningLog response = screeningLogServiceImpl.addScreeningLog(screeningLogDTO);
        Assertions.assertNotNull(siteDetails.getBody());
        Assertions.assertNotNull(response);
        Assertions.assertNotNull(response.getId());
        Assertions.assertEquals(site.getId(), response.getSiteId());
        Assertions.assertEquals(site.getCountryId(), response.getCountryId());
        commonUtil.close();
        userHolder.close();
    }

    //@Test
    @DisplayName("addScreeningLogWithNewPatientTracker Test")
    void addScreeningLogWithNewPatientTrackerNullMental() {
        // given
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLogDTO.getBpLog().setBpLogDetails(TestDataProvider.getBpLogDetails());
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        ScreeningLog screeningLogWithId = TestDataProvider.getScreeningLog();
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        ScreeningLog newScreeningLog = new ScreeningLog();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        Site site = TestDataProvider.getSiteObject();

        // setTest Data
        screeningLogWithId.setId(1l);
        screeningLogWithOutId.setIsLatest(true);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1l2l345l")).thenReturn(null);
        when(screeningMapper.mapScreeningLog(screeningLogDTO, newScreeningLog, site)).thenReturn(screeningLog);
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLogWithId);
        screeningLogDTO.setPhq4(null);
        when(screeningMapper.mapPatientTracker(new PatientTracker(), screeningLogDTO, site)).thenReturn(patientTracker);

        // then
        ScreeningLog response = screeningLogServiceImpl.addScreeningLog(screeningLogDTO);
        Assertions.assertNotNull(siteDetails.getBody());
        Assertions.assertNotNull(response);
        Assertions.assertNotNull(response.getId());
        commonUtil.close();
        userHolder.close();
    }

    //@Test
    @DisplayName("addScreeningLogWithNewPatientTracker Test")
    void addScreeningLogWithNewPatientTrackerStatusTest() {
        // given
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLogDTO.getBpLog().setBpLogDetails(TestDataProvider.getBpLogDetails());
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        ScreeningLog screeningLogWithId = TestDataProvider.getScreeningLog();
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        ScreeningLog newScreeningLog = new ScreeningLog();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        Site site = TestDataProvider.getSiteObject();
        screeningLogWithId.setId(1l);
        screeningLogWithOutId.setIsLatest(true);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1l2l345l")).thenReturn(null);
        when(screeningMapper.mapScreeningLog(screeningLogDTO, newScreeningLog, site)).thenReturn(screeningLog);
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLogWithId);

        // test data
        screeningLogDTO.setPhq4(null);
        patientTracker.setPatientStatus("Other");
        patientTracker.setId(null);
        when(screeningMapper.mapPatientTracker(new PatientTracker(), screeningLogDTO, site)).thenReturn(patientTracker);
        when(patientTrackerService.addOrUpdatePatientTracker(patientTracker)).thenReturn(patientTracker);

        // then
        ScreeningLog response = screeningLogServiceImpl.addScreeningLog(screeningLogDTO);
        Assertions.assertNotNull(siteDetails.getBody());
        Assertions.assertNotNull(response);
        Assertions.assertNotNull(response.getId());
        commonUtil.close();
        userHolder.close();
    }

    @Test
    @DisplayName("addScreeningLog Test Positive Cases")
    void addScreeningLogTest() {
        // given
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        // screeningLogDTO.setUnitMeasurement("imperial");
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLogDTO.getBpLog().setBpLogDetails(TestDataProvider.getBpLogDetails());
        Site site = TestDataProvider.getSiteObject();
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        ScreeningLog screeningLogWithId = TestDataProvider.getScreeningLog();
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        ScreeningLog newScreeningLog = new ScreeningLog();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        screeningLogWithId.setId(1l);
        screeningLogWithOutId.setIsLatest(true);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        patientTracker.setPatientStatus("Other");
        patientTracker.setScreeningLogId(1l);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1l2l345l")).thenReturn(patientTracker);
        when(screeningMapper.mapScreeningLog(screeningLogDTO, newScreeningLog, site)).thenReturn(screeningLog);
        when(screeningMapper.mapPatientTracker(patientTracker, screeningLogDTO, site)).thenReturn(patientTracker);
        when(screeningLogRepository.findById(1l)).thenReturn(Optional.ofNullable(screeningLog));
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLogWithId);
        screeningLogDTO.setCustomizedWorkflows(List.of());
        screeningLogDTO.setGlucoseLog(null);

        // then
        ScreeningLog response = screeningLogServiceImpl.addScreeningLog(screeningLogDTO);
        Assertions.assertNotNull(siteDetails.getBody());
        Assertions.assertNotNull(response);
        Assertions.assertNotNull(response.getId());
        Assertions.assertEquals(site.getId(), response.getSiteId());
        Assertions.assertEquals(site.getCountryId(), response.getCountryId());
        commonUtil.close();
        userHolder.close();
    }

    @Test
    @DisplayName("addScreeningLog Test Positive Cases")
    void addScreeningLogNullBioData() {
        // given
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTO();
        screeningLogDTO.setBioMetrics(null);
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLogDTO.getBpLog().setBpLogDetails(TestDataProvider.getBpLogDetails());
        Site site = TestDataProvider.getSiteObject();
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        ScreeningLog screeningLogWithId = TestDataProvider.getScreeningLog();
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        ScreeningLog newScreeningLog = new ScreeningLog();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        Map<String, Object> customizationModule = new HashMap<String, Object>();
        screeningLogDTO.setCustomizedWorkflows(List.of(customizationModule));
        screeningLogDTO.setGlucoseLog(null);
        screeningLogWithId.setId(1l);
        screeningLogWithOutId.setIsLatest(true);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1l2l345l")).thenReturn(patientTracker);
        when(screeningMapper.mapScreeningLog(screeningLogDTO, newScreeningLog, site)).thenReturn(screeningLog);
        when(screeningMapper.mapPatientTracker(patientTracker, screeningLogDTO, site)).thenReturn(patientTracker);
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLogWithId);

        ScreeningLog response = screeningLogServiceImpl.addScreeningLog(screeningLogDTO);

        Assertions.assertNotNull(siteDetails.getBody());
        Assertions.assertNotNull(response);
        Assertions.assertNotNull(response.getId());
        Assertions.assertEquals(site.getId(), response.getSiteId());
        Assertions.assertEquals(site.getCountryId(), response.getCountryId());

        commonUtil.close();
        userHolder.close();
    }

    @Test
    @DisplayName("getByPatientTrackIdAndIsLatest  Test")
    void getByPatientTrackIdAndIsLatest() {
        // given
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLog.setIsLatest(true);

        // when
        when(screeningLogRepository.findByIdAndIsDeletedAndIsLatest(1l, false, true)).thenReturn(screeningLog);

        // then
        ScreeningLog response = screeningLogServiceImpl.getByPatientTrackIdAndIsLatest(1l, true);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(screeningLog.getId(), response.getId());
        Assertions.assertTrue(response.getIsLatest());
    }

    @Test
    @DisplayName("getByIdAndIsLatest Test")
    void getByIdAndIsLatest() {
        // given
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLog.setIsLatest(true);

        // when
        when(screeningLogRepository.findByIdAndIsDeletedFalseAndIsLatestTrue(1l)).thenReturn(screeningLog);

        // then
        ScreeningLog response = screeningLogServiceImpl.getByIdAndIsLatest(1l);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(screeningLog.getId(), response.getId());
        Assertions.assertTrue(response.getIsLatest());
    }

    @Test
    @DisplayName("getByIdAndIsLatest Test PatientTrackId Null")
    void getScreeningDetailsPatientTrackIdNull() {
        // given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        requestDTO.setPatientTrackId(null);

        // then
        Assertions.assertThrows(DataNotAcceptableException.class, () -> {
            screeningLogServiceImpl.getScreeningDetails(requestDTO);
        });
    }

    @Test
    @DisplayName("getByIdAndIsLatest Test PatientTrackId Null")
    void getScreeningDetailsScreeningIdNull() {
        // given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        requestDTO.setScreeningId(null);

        // then
        Assertions.assertThrows(DataNotAcceptableException.class, () -> {
            screeningLogServiceImpl.getScreeningDetails(requestDTO);
        });
    }

    @Test
    @DisplayName("getByIdAndIsLatest Test")
    void getScreeningDetails() {
        // given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        requestDTO.setScreeningId(1l);
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLog.setCreatedAt(new Date());
        GlucoseLog glucoseLog = TestDataProvider.getGlucoseLog();
        GlucoseLogDTO glucoseLogDTO = TestDataProvider.getGlucoseLogDTO();
        BpLog bpLog = TestDataProvider.getBpLog(80, 70, null, 0);
        ScreeningResponseDTO screeningLogResponseDTO = TestDataProvider.getScreeningResponseDTO();
        screeningLogResponseDTO.setGlucoseLog(glucoseLogDTO);
        bpLog.setHeight(10.15d);
        bpLog.setIsRegularSmoker(false);
        bpLog.setWeight(150.44d);
        PatientDiagnosis patientDiagnosis = TestDataProvider.getPatientDiagnosis();

        // Test Data
        List<BpLogDetails> bpLogDetails = new ArrayList<BpLogDetails>();
        BpLogDetails bpLogDetailsFirst = new BpLogDetails();
        bpLogDetailsFirst.setSystolic(80);
        bpLogDetailsFirst.setDiastolic(90);
        BpLogDetails bpLogDetailsSecond = new BpLogDetails();
        bpLogDetailsSecond.setSystolic(80);
        bpLogDetailsSecond.setDiastolic(90);
        bpLogDetails.add(bpLogDetailsSecond);
        bpLogDetails.add(bpLogDetailsFirst);
        bpLog.setBpLogDetails(bpLogDetails);
        bpLog.setId(1l);

        // when
        when(screeningLogRepository.findByIdAndIsDeletedAndIsLatest(1l, false, true)).thenReturn(screeningLog);
        when(modelMapper.map(screeningLog, new TypeToken<ScreeningResponseDTO>() {
        }.getType())).thenReturn(screeningLogResponseDTO);
        when(modelMapper.map(glucoseLog, new TypeToken<GlucoseLogDTO>() {
        }.getType())).thenReturn(glucoseLogDTO);

        when(modelMapper.map(screeningLog, new TypeToken<ScreeningResponseDTO>() {
        }.getType())).thenReturn(screeningLogResponseDTO);
        when(modelMapper.map(screeningLog, ScreeningResponseDTO.class)).thenReturn(screeningLogResponseDTO);

        when(patientDiagnosisRepository.findByPatientTrackIdAndIsActiveAndIsDeleted(
                1l, Boolean.TRUE, Boolean.FALSE)).thenReturn(patientDiagnosis);
        when(glucoseLogService.getGlucoseLogByPatientTrackId(1l)).thenReturn(glucoseLog);
        when(bpLogService.getPatientTodayBpLog(1l)).thenReturn(bpLog);

        // then
        ScreeningResponseDTO response = screeningLogServiceImpl.getScreeningDetails(requestDTO);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(screeningLog.getAge(), response.getAge());
        Assertions.assertEquals(bpLog.getHeight(), response.getHeight());
        Assertions.assertEquals(bpLog.getWeight(), response.getWeight());
        Assertions.assertEquals(bpLog.getBpLogDetails().size(), response.getBpLogDetails().size());
    }

    @Test
    @DisplayName("getScreeningDetailsNullGlucose Test")
    void getScreeningDetailsNullGlucose() {
        // given
        RequestDTO requestDTO = TestDataProvider.getRequestDto();
        requestDTO.setScreeningId(1l);
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        screeningLog.setCreatedAt(new Date());
        GlucoseLog glucoseLog = TestDataProvider.getGlucoseLog();
        GlucoseLogDTO glucoseLogDTO = TestDataProvider.getGlucoseLogDTO();
        ScreeningResponseDTO screeningLogResponseDTO = TestDataProvider.getScreeningResponseDTO();
        PatientDiagnosis patientDiagnosis = TestDataProvider.getPatientDiagnosis();
        // when
        when(screeningLogRepository.findByIdAndIsDeletedAndIsLatest(1l, false, true)).thenReturn(screeningLog);
        when(modelMapper.map(screeningLog, ScreeningResponseDTO.class)).thenReturn(screeningLogResponseDTO);
        when(modelMapper.map(screeningLog, new TypeToken<ScreeningResponseDTO>() {
        }.getType())).thenReturn(screeningLogResponseDTO);
        when(patientDiagnosisRepository.findByPatientTrackIdAndIsActiveAndIsDeleted(
                1l, Boolean.TRUE, Boolean.FALSE)).thenReturn(patientDiagnosis);
        when(modelMapper.map(glucoseLog, new TypeToken<GlucoseLogDTO>() {
        }.getType())).thenReturn(glucoseLogDTO);
        when(glucoseLogService.getGlucoseLogByPatientTrackId(1l)).thenReturn(null);
        when(bpLogService.getPatientTodayBpLog(1l)).thenReturn(null);

        // then
        ScreeningResponseDTO response = screeningLogServiceImpl.getScreeningDetails(requestDTO);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(screeningLog.getAge(), response.getAge());
    }

    @Test
    @DisplayName("addOldScreeningLog Null Test")
    void addOldScreeningLogNullTest() {
        Assertions.assertThrows(BadRequestException.class, () -> {
            screeningLogServiceImpl.addOldScreeningLog(null);
        });
    }

    @Test
    @DisplayName("addOldScreeningLog Test")
    void addOldScreeningLog() throws java.text.ParseException {
        // given
        OldScreeningLogDTO oldScreeningLogDTO = TestDataProvider.getOldScreeningLogDto();
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTOForOldLogConstruct();
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        oldScreeningLogDTO.setDevice_info_id("ref");
        oldScreeningLogDTO.setSite("ref");
        JSONObject bioData = TestDataProvider.getBioDataJson();
        JSONObject bioMetrics = TestDataProvider.getBioMetricsJson();
        JSONObject bpLog = TestDataProvider.getBpLogJson();
        JSONObject glucoseLog = TestDataProvider.getGlucoseLogJson();
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        Site site = TestDataProvider.getSiteObject();
        DeviceDetails deviceDetails = TestDataProvider.getDeviceDetails();

        // Test Values
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        screeningLogWithOutId.setIsLatest(true);
        oldScreeningLogDTO.setBio_data(bioData);
        oldScreeningLogDTO.setBio_metrics(bioMetrics);
        oldScreeningLogDTO.setBp_log(bpLog);
        oldScreeningLogDTO.setGlucose_log(glucoseLog);
        screeningLog.setId(1l);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteByRefId("BearerTest", 1l, "ref")).thenReturn(site);
        when(deviceDetailsService.findByRefId("ref")).thenReturn(deviceDetails);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1")).thenReturn(TestDataProvider.getPatientTracker());
        when(screeningMapper.mapPatientTracker(patientTracker, screeningLogDTO, site)).thenReturn(patientTracker);
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLog);

        // then
        ScreeningLog response = screeningLogServiceImpl.addOldScreeningLog(oldScreeningLogDTO);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(screeningLogDTO.getCountryId(), response.getCountryId());
        Assertions.assertEquals(patientTracker.getNationalId(), response.getNationalId());
        commonUtil.close();
        userHolder.close();
    }

    @Test
    @DisplayName("addOldScreeningLog without optional value Test")
    void addOldScreeningLogWithoutOptional() {
        // given
        OldScreeningLogDTO oldScreeningLogDTO = TestDataProvider.getOldScreeningLogDto();
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTOForOldLogConstruct();
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        oldScreeningLogDTO.setDevice_info_id("ref");
        oldScreeningLogDTO.setSite("ref");
        JSONObject bioData = TestDataProvider.getBioDataJson();
        JSONObject bioMetrics = TestDataProvider.getBioMetricsJson();
        JSONObject bpLog = TestDataProvider.getBpLogJson();
        JSONObject glucoseLog = TestDataProvider.getGlucoseLogJson();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);

        // set Null for Test else condition
        bioData.put("middle_name", null);
        bioData.put("landmark", null);
        glucoseLog.put("glucose_value", null);
        bioMetrics.put("height", null);
        bioMetrics.put("weight", null);
        glucoseLog.put("glucose_date_time", "22/11/2023");
        screeningLogDTO.getBioData().setMiddleName(null);
        screeningLogDTO.getBioData().setLandmark(null);
        screeningLogDTO.getGlucoseLog().setGlucoseValue(null);
        screeningLogDTO.getGlucoseLog().setGlucoseDateTime(null);
        screeningLogDTO.getBioMetrics().setHeight(null);
        screeningLogDTO.getBioMetrics().setWeight(null);

        // Test Values
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        screeningLogWithOutId.setIsLatest(true);
        oldScreeningLogDTO.setBio_data(bioData);
        oldScreeningLogDTO.setBio_metrics(bioMetrics);
        oldScreeningLogDTO.setBp_log(bpLog);
        oldScreeningLogDTO.setGlucose_log(glucoseLog);
        Site site = TestDataProvider.getSiteObject();
        DeviceDetails deviceDetails = TestDataProvider.getDeviceDetails();
        screeningLog.setId(1l);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteByRefId("BearerTest", 1l, "ref")).thenReturn(site);
        when(deviceDetailsService.findByRefId("ref")).thenReturn(deviceDetails);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1")).thenReturn(TestDataProvider.getPatientTracker());
        when(screeningMapper.mapPatientTracker(patientTracker, screeningLogDTO, site)).thenReturn(patientTracker);
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLog);

        // then
        ScreeningLog response = screeningLogServiceImpl.addOldScreeningLog(oldScreeningLogDTO);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(screeningLogDTO.getCountryId(), response.getCountryId());
        Assertions.assertEquals(patientTracker.getNationalId(), response.getNationalId());
        commonUtil.close();
        userHolder.close();
    }

    @Test
    @DisplayName("addOldScreeningLog without optional value Test")
    void addOldScreeningLogWithCustomizedWFTest() {
        // given
        OldScreeningLogDTO oldScreeningLogDTO = TestDataProvider.getOldScreeningLogDto();
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTOForOldLogConstruct();
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        oldScreeningLogDTO.setDevice_info_id("ref");
        oldScreeningLogDTO.setSite("ref");
        JSONObject bioData = TestDataProvider.getBioDataJson();
        JSONObject bioMetrics = TestDataProvider.getBioMetricsJson();
        JSONObject bpLog = TestDataProvider.getBpLogJson();
        JSONObject glucoseLog = TestDataProvider.getGlucoseLogJson();
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        List<Map<String, Object>> workFlowOld = new ArrayList<>();
        Map<String, Object> customizationModule = new HashMap<String, Object>();
        Map<String, String> oldWorkFlow = new HashMap<String, String>();
        oldWorkFlow.put("id", "1l");
        customizationModule.put("_id", "1l");
        workFlowOld.add(customizationModule);
        screeningLogDTO.setCustomizedWorkflows(List.of(customizationModule));

        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        screeningLogWithOutId.setIsLatest(true);
        oldScreeningLogDTO.setBio_data(bioData);
        oldScreeningLogDTO.setBio_metrics(bioMetrics);
        oldScreeningLogDTO.setBp_log(bpLog);
        oldScreeningLogDTO.setGlucose_log(glucoseLog);
        oldScreeningLogDTO.setCustomized_workflows(workFlowOld);
        Site site = TestDataProvider.getSiteObject();
        DeviceDetails deviceDetails = TestDataProvider.getDeviceDetails();
        screeningLog.setId(1l);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteByRefId("BearerTest", 1l, "ref")).thenReturn(site);
        when(deviceDetailsService.findByRefId("ref")).thenReturn(deviceDetails);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1")).thenReturn(TestDataProvider.getPatientTracker());
        when(screeningMapper.mapPatientTracker(patientTracker, screeningLogDTO, site)).thenReturn(patientTracker);
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLog);
        when(apiInterface.getWorkflowByRefId("BearerTest", 1l, "1l")).thenReturn(TestDataProvider.getAccountWorkflow());

        // then
        ScreeningLog response = screeningLogServiceImpl.addOldScreeningLog(oldScreeningLogDTO);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(screeningLogDTO.getCountryId(), response.getCountryId());
        Assertions.assertEquals(patientTracker.getNationalId(), response.getNationalId());
        commonUtil.close();
        userHolder.close();
    }

    @Test
    @DisplayName("addOldScreeningLog With Mental health")
    void addOldScreeningLogWithMentalHealth() {
        // given
        OldScreeningLogDTO oldScreeningLogDTO = TestDataProvider.getOldScreeningLogDto();
        ScreeningLog screeningLog = TestDataProvider.getScreeningLog();
        ScreeningLogDTO screeningLogDTO = TestDataProvider.getScreeningLogDTOForOldLogConstruct();
        oldScreeningLogDTO.setDevice_info_id("ref");
        oldScreeningLogDTO.setSite("ref");
        JSONObject bioData = TestDataProvider.getBioDataJson();
        JSONObject bioMetrics = TestDataProvider.getBioMetricsJson();
        JSONObject bpLog = TestDataProvider.getBpLogJson();
        JSONObject glucoseLog = TestDataProvider.getGlucoseLogJson();
        MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
        MockedStatic<UserSelectedTenantContextHolder> userHolder = mockStatic(UserSelectedTenantContextHolder.class);
        PatientTracker patientTracker = TestDataProvider.getPatientTracker();
        List<Map<String, Object>> workFlowOld = new ArrayList<>();
        Map<String, Object> customizationModule = new HashMap<String, Object>();
        Map<String, String> oldWorkFlow = new HashMap<String, String>();

        // setup Old Test values
        oldWorkFlow.put("id", "1l");
        customizationModule.put("_id", "1l");
        workFlowOld.add(customizationModule);
        screeningLogDTO.setCustomizedWorkflows(List.of(customizationModule));
        ScreeningLog screeningLogWithOutId = new ScreeningLog();
        screeningLogWithOutId.setIsLatest(true);
        oldScreeningLogDTO.setBio_data(bioData);
        oldScreeningLogDTO.setBio_metrics(bioMetrics);
        oldScreeningLogDTO.setBp_log(bpLog);
        oldScreeningLogDTO.setGlucose_log(glucoseLog);
        oldScreeningLogDTO.setCustomized_workflows(workFlowOld);
        OldPhq4DTO oldPhq4DTO = new OldPhq4DTO();
        oldPhq4DTO.setPhq4_risk_level("medium");
        oldPhq4DTO.setPhq4_score(5);
        OldMentalHealthDTO oldMentalHealthDTO = new OldMentalHealthDTO();
        oldMentalHealthDTO.setDisplay_order("1");
        oldMentalHealthDTO.setScore(5);
        List<OldMentalHealthDTO> oldMentalHealthDetails = new ArrayList<OldMentalHealthDTO>();
        oldMentalHealthDetails.add(oldMentalHealthDTO);
        oldPhq4DTO.setPhq4_mental_health(oldMentalHealthDetails);

        MentalHealth mentalHealth = new MentalHealth();
        mentalHealth.setPhq4RiskLevel("medium");
        mentalHealth.setPhq4Score(5);
        MentalHealthDetails mental = new MentalHealthDetails();
        mental.setDisplayOrder(1);
        mental.setScore(5);
        List<MentalHealthDetails> mentalHealthDetails = new ArrayList<MentalHealthDetails>();
        mentalHealthDetails.add(mental);
        mentalHealth.setPhq4MentalHealth(mentalHealthDetails);
        oldScreeningLogDTO.setPhq4(oldPhq4DTO);
        screeningLogDTO.setPhq4(mentalHealth);
        Site site = TestDataProvider.getSiteObject();
        DeviceDetails deviceDetails = TestDataProvider.getDeviceDetails();
        screeningLog.setId(1l);
        ResponseEntity<Site> siteDetails = new ResponseEntity<>(site, HttpStatus.OK);

        // when
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1l);
        when(apiInterface.getSiteByRefId("BearerTest", 1l, "ref")).thenReturn(site);
        when(deviceDetailsService.findByRefId("ref")).thenReturn(deviceDetails);
        when(apiInterface.getSiteById("BearerTest", 1l, 1L)).thenReturn(siteDetails);
        when(patientTrackerService.findByNationalIdIgnoreCase("1")).thenReturn(TestDataProvider.getPatientTracker());
        when(screeningLogRepository.save(screeningLogWithOutId)).thenReturn(screeningLog);
        when(screeningMapper.mapPatientTracker(patientTracker, screeningLogDTO, site)).thenReturn(patientTracker);
        when(apiInterface.getWorkflowByRefId("BearerTest", 1l, "1l")).thenReturn(TestDataProvider.getAccountWorkflow());

        // then
        ScreeningLog response = screeningLogServiceImpl.addOldScreeningLog(oldScreeningLogDTO);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(screeningLogDTO.getCountryId(), response.getCountryId());
        Assertions.assertEquals(patientTracker.getNationalId(), response.getNationalId());
        commonUtil.close();
        userHolder.close();
    }

}
