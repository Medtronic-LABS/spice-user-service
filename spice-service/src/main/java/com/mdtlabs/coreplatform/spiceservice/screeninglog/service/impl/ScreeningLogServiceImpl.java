package com.mdtlabs.coreplatform.spiceservice.screeninglog.service.impl;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TimeZone;

import org.json.simple.JSONObject;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioDataDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioMetricsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.DiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OldMentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OldPhq4DTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OldScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningResponseDTO;
import com.mdtlabs.coreplatform.common.model.entity.DeviceDetails;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLogDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealthDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientAssessment;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.ConversionUtil;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.assessment.repository.PatientAssessmentRepository;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.common.mapper.ScreeningMapper;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientDiagnosisRepository;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.CustomizedModulesService;
import com.mdtlabs.coreplatform.spiceservice.devicedetails.service.DeviceDetailsService;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.repository.ScreeningLogRepository;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.service.ScreeningLogService;

/**
 * <p>
 * This class implements the screening log service interface and contains actual
 * business logic to perform operations on screening log entity.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 */
@Service
public class ScreeningLogServiceImpl implements ScreeningLogService {

    @Autowired
    private AdminApiInterface apiInterface;

    @Autowired
    private BpLogService bpLogService;

    @Autowired
    private CustomizedModulesService customizedModulesService;

    @Autowired
    private DeviceDetailsService deviceDetailsService;

    @Autowired
    private GlucoseLogService glucoseLogService;

    @Autowired
    private MentalHealthService mentalHealthService;

    private ModelMapper modelMapper = new ModelMapper();
    
    @Autowired
    private PatientDiagnosisRepository patientDiagnosisRepository;
    
    @Autowired
    private PatientTrackerService patientTrackerService;

    @Autowired
    private ScreeningLogRepository screeningLogRepository;
    
    @Autowired
    private ScreeningMapper screeningMapper;

    @Autowired
    private PatientAssessmentRepository patientAssessmentRepository;

    /**
     * {@inheritDoc}
     */
    @Transactional
    public ScreeningLog addScreeningLog(ScreeningLogDTO screeningLogDto) {
        Logger.logInfo("Creating new screening information");
        validateScreeningLogDto(screeningLogDto);
        Site site = validateScreeningLog(screeningLogDto);
        ScreeningLog screeningLogData = constructScreeningLogData(screeningLogDto, site);
        screeningLogData.setIsLatest(Constants.BOOLEAN_TRUE);
        screeningLogDto.setSiteId(site.getId());
        screeningLogDto.setCountryId(site.getCountryId());
        PatientTracker patientTracker = createPatientTracker(screeningLogDto, site);
        ScreeningLog screeningLogResponse = screeningLogRepository.save(screeningLogData);
        patientTracker.setScreeningLogId(screeningLogResponse.getId());
        if (Objects.isNull(patientTracker.getId()) && !patientTracker.getPatientStatus().equals(Constants.ENROLLED)) {
            patientTracker = patientTrackerService.addOrUpdatePatientTracker(patientTracker);
        }
        BpLog bpLog = createBpLog(screeningLogDto, patientTracker);
        bpLog.setScreeningId(screeningLogResponse.getId());
        bpLogService.addBpLog(bpLog, Constants.BOOLEAN_FALSE);
        GlucoseLog glucoseLog = addGlucoseLog(screeningLogDto, patientTracker, screeningLogResponse);
        Long glucoseId = Objects.isNull(glucoseLog) ? null : glucoseLog.getId();
        patientAssessmentRepository.save(new PatientAssessment(bpLog.getId(), glucoseId, Constants.SCREENING,
            screeningLogData.getTenantId(), patientTracker.getId()));
        checkScreeningLogDto(screeningLogDto, patientTracker, screeningLogResponse);
        return screeningLogResponse;
    }

    /**
     * Checks screening log dot values and sets glucose log and creates customized
     * modules.
     *
     * @param screeningLogDto      - screening log dto
     * @param patientTracker       - entity
     * @param screeningLogResponse - entity
     */
    private void checkScreeningLogDto(ScreeningLogDTO screeningLogDto, PatientTracker patientTracker,
            ScreeningLog screeningLogResponse) {
        if (!Objects.isNull(screeningLogDto.getCustomizedWorkflows())
                && !screeningLogDto.getCustomizedWorkflows().isEmpty()) {
            customizedModulesService.createCustomizedModules(screeningLogDto.getCustomizedWorkflows(),
                    Constants.WORKFLOW_SCREENING, patientTracker.getId());
        }
    }

    /**
     * This method adds the glucoselog value for a patient.
     *
     * @param screeningLogDto      - screening log dto
     * @param patientTracker       - entity
     * @param screeningLogResponse - entity
     */
    private GlucoseLog addGlucoseLog(ScreeningLogDTO screeningLogDto, PatientTracker patientTracker,
            ScreeningLog screeningLogResponse) {
        GlucoseLog glucoseLog = null;
        if (!Objects.isNull(screeningLogDto.getGlucoseLog())
                && (!Objects.isNull(screeningLogDto.getGlucoseLog().getGlucoseValue())
                        || !Objects.isNull(screeningLogDto.getGlucoseLog().getHba1c()))) {
            glucoseLog = createGlucoseLog(screeningLogDto, patientTracker);
            glucoseLog.setScreeningId(screeningLogResponse.getId());
            glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_FALSE);
        }
        return glucoseLog;
    }

    /**
     * Validate screening log dto values.
     *
     * @param screeningLogDto - screening log dto
     */
    private void validateScreeningLogDto(ScreeningLogDTO screeningLogDto) {
        if (Objects.isNull(screeningLogDto)) {
            Logger.logError("Request should not be empty");
            throw new BadRequestException(1000);
        }
        if (UnitConstants.IMPERIAL.equalsIgnoreCase(screeningLogDto.getUnitMeasurement())) {
            screeningLogDto.getBioMetrics().setHeight(
                    ConversionUtil.convertHeight(screeningLogDto.getBioMetrics().getHeight(), UnitConstants.METRIC));
            screeningLogDto.getBioMetrics().setWeight(
                    ConversionUtil.convertHeight(screeningLogDto.getBioMetrics().getWeight(), UnitConstants.METRIC));
        }
    }

    /**
     * This method is used to construct patient tracker.
     *
     * @param site            - entity
     * @param screeningLogDto - entity
     * @return PatientTracker - entity
     */
    private ScreeningLog constructScreeningLogData(ScreeningLogDTO screeningLogDto, Site site) {
        Logger.logInfo("Constructing screening log information");
        ScreeningLog screeningLog = new ScreeningLog();
        setScreeningLog(screeningLogDto, screeningLog);
        screeningMapper.mapScreeningLog(screeningLogDto, screeningLog, site);
        return screeningLog;
    }

    /**
     * This method is used to set screening log details.
     *
     * @param screeningLogDto - screening log dto
     * @param screeningLog    - screening log
     */
    private void setScreeningLog(ScreeningLogDTO screeningLogDto, ScreeningLog screeningLog) {
        Logger.logInfo("Adding screening log information");
        if (!Objects.isNull(screeningLogDto.getBioMetrics())) {
            screeningMapper.mapBiometricsData(screeningLog, screeningLogDto.getBioMetrics());
        }
        if (!Objects.isNull(screeningLogDto.getBioData())) {
            screeningMapper.screeningLogMapper(screeningLogDto, screeningLog);
        }
        if (!Objects.isNull(screeningLogDto.getBpLog())) {
            screeningMapper.mapBpLog(screeningLog, screeningLogDto.getBpLog());
        }
        if (!Objects.isNull(screeningLogDto.getGlucoseLog())) {
            screeningMapper.mapGlucoseLog(screeningLog, screeningLogDto.getGlucoseLog());
        }
    }

    /**
     * {@inheritDoc}
     */
    public BpLog createBpLog(ScreeningLogDTO screeningLogDto, PatientTracker patientTracker) {
        Logger.logInfo("Creating BP log information");
        BpLog bpLog = screeningLogDto.getBpLog();
        modelMapper.map(screeningLogDto.getBioMetrics(), bpLog);
        bpLog.setType(Constants.SCREENING);
        bpLog.setPatientTrackId(patientTracker.getId());
        bpLog.setLatest(Constants.BOOLEAN_TRUE);
        return bpLog;
    }

    /**
     * {@inheritDoc}
     */
    public GlucoseLog createGlucoseLog(ScreeningLogDTO screeningLogDto, PatientTracker patientTracker) {
        Logger.logInfo("Creating glucose log information");
        GlucoseLog glucoseLog = screeningLogDto.getGlucoseLog();
        glucoseLog.setPatientTrackId(patientTracker.getId());
        glucoseLog.setType(Constants.SCREENING);
        glucoseLog.setLatest(Constants.BOOLEAN_TRUE);
        return glucoseLog;
    }

    /**
     * This method is used to validate screening log.
     *
     * @param screeningLog - screening log dto
     * @return Site - entity
     */
    private Site validateScreeningLog(ScreeningLogDTO screeningLog) {
        Logger.logInfo("Validating screening log information");

        if (Objects.isNull(screeningLog.getBpLog().getBpLogDetails())
                || Constants.TWO > screeningLog.getBpLog().getBpLogDetails().size()) {
            Logger.logError("Should have minimum two BpLog details");
            throw new BadRequestException(8001);
        }
        Site site = apiInterface
                .getSiteById(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), screeningLog.getSiteId())
                .getBody();
        if (Objects.isNull(site)) {
            Logger.logError("Site is invalid");
            throw new DataNotAcceptableException(9006);
        }
        return site;

    }

    /**
     * This method is used to create patient tracker.
     *
     * @param screeningLog - entity
     * @return PatientTracker - entity
     */
    public PatientTracker createPatientTracker(ScreeningLogDTO screeningLog, Site site) {
        Logger.logInfo("Creating new patient tracker information");
        PatientTracker patientTracker = null;
        PatientTracker existingPatientTracker = patientTrackerService
            .findByNationalIdIgnoreCase(screeningLog.getBioData().getNationalId());
        if (!Objects.isNull(existingPatientTracker)) {
            if (existingPatientTracker.getPatientStatus().equals(Constants.ENROLLED)) {
                existingPatientTracker.setTenantId(site.getTenantId());
                updateBpAndGlucoseValues(existingPatientTracker, screeningLog);
                patientTracker = existingPatientTracker;
            } else {
                patientTracker = constructPatientTracker(existingPatientTracker, screeningLog, site);
            }
            if (!Objects.isNull(existingPatientTracker.getScreeningLogId())) {
                ScreeningLog screeningInfo = screeningLogRepository.findById(existingPatientTracker.getScreeningLogId())
                        .orElseThrow(() -> new DataNotFoundException(9007));
                screeningInfo.setIsLatest(Constants.BOOLEAN_FALSE);
                screeningLogRepository.save(screeningInfo);
            }
        } else {
            patientTracker = constructPatientTracker(new PatientTracker(), screeningLog, site);
        }
        return patientTracker;
    }

    /**
     * {@inheritDoc}
     */
    public PatientTracker constructPatientTracker(PatientTracker patientTracker, ScreeningLogDTO screeningLog,
            Site site) {
        Logger.logInfo("Constructing patient tracker information");
        screeningMapper.mapPatientTracker(patientTracker, screeningLog, site);
        updateBpAndGlucoseValues(patientTracker, screeningLog);
        patientTracker.setScreeningReferral(screeningLog.getIsReferAssessment());
        if (!Objects.isNull(screeningLog.getPhq4())) {
            MentalHealth phq4 = screeningLog.getPhq4();
            mentalHealthService.setPhq4Score(phq4);
            patientTracker.setPhq4FirstScore(phq4.getPhq4FirstScore());
            patientTracker.setPhq4SecondScore(phq4.getPhq4SecondScore());
            patientTracker.setPhq4RiskLevel(screeningLog.getPhq4().getPhq4RiskLevel());
            patientTracker.setPhq4Score(screeningLog.getPhq4().getPhq4Score());
        }
        return patientTracker;
    }

    /**
     * {@inheritDoc}
     */
    public void updateBpAndGlucoseValues(PatientTracker patientTracker, ScreeningLogDTO screeningLog) {
        Logger.logInfo("Updating BP and glucose values");
        patientTracker.setAvgDiastolic(screeningLog.getBpLog().getAvgDiastolic());
        patientTracker.setAvgSystolic(screeningLog.getBpLog().getAvgSystolic());
        patientTracker.setAvgPulse(screeningLog.getBpLog().getAvgPulse());

        patientTracker.setCvdRiskScore(screeningLog.getCvdRiskScore());
        patientTracker.setCvdRiskLevel(screeningLog.getCvdRiskLevel());
        if (!Objects.isNull(screeningLog.getGlucoseLog())) {
            patientTracker.setGlucoseValue(screeningLog.getGlucoseLog().getGlucoseValue());
            patientTracker.setGlucoseUnit(screeningLog.getGlucoseLog().getGlucoseUnit());
            patientTracker.setGlucoseType(screeningLog.getGlucoseLog().getGlucoseType());
        }
        patientTracker.setLastAssessmentDate(new Date());
    }

    /**
     * {@inheritDoc}
     */
    public ScreeningLog getByPatientTrackIdAndIsLatest(long id, boolean isLatest) {
        Logger.logInfo("Fetching screening log information with patient track id and is latest flag");
        return screeningLogRepository.findByIdAndIsDeletedAndIsLatest(id, Constants.BOOLEAN_FALSE, isLatest);
    }

    /**
     * {@inheritDoc}
     */
    public ScreeningLog getByIdAndIsLatest(long screeningId) {
        Logger.logInfo("Fetching screening log information");
        return screeningLogRepository.findByIdAndIsDeletedFalseAndIsLatestTrue(screeningId);
    }

    /**
     * {@inheritDoc}
     */
    public ScreeningResponseDTO getScreeningDetails(RequestDTO screeningRequestDto) {
        Logger.logInfo("Fetching screening log information");
        if (Objects.isNull(screeningRequestDto.getPatientTrackId())) {
            Logger.logError("Patient Tracker Id is Empty");
            throw new DataNotAcceptableException(1256);
        }
        if (Objects.isNull(screeningRequestDto.getScreeningId())) {
            Logger.logError("Screening id is empty");
            throw new DataNotAcceptableException(9005);
        }
        ScreeningLog screeningLog = screeningLogRepository
            .findByIdAndIsDeletedAndIsLatest(screeningRequestDto.getScreeningId(), false, true);
        ScreeningResponseDTO screeningResponse = modelMapper.map(screeningLog, ScreeningResponseDTO.class);
        setBpLogAndGlucoseLog(screeningResponse,
            glucoseLogService.getGlucoseLogByPatientTrackId(screeningRequestDto.getPatientTrackId()),
            bpLogService.getPatientTodayBpLog(screeningRequestDto.getPatientTrackId()));
        screeningResponse
                .setAge(ConversionUtil.calculatePatientAge(screeningLog.getAge(), screeningLog.getCreatedAt()));
        PatientDiagnosis patientDiagnosis = patientDiagnosisRepository.findByPatientTrackIdAndIsActiveAndIsDeleted(
            screeningRequestDto.getPatientTrackId(), Boolean.TRUE, Boolean.FALSE);
        if (!Objects.isNull(patientDiagnosis)) {
            screeningResponse.setDiagnosis(modelMapper.map(patientDiagnosis, DiagnosisDTO.class));
        }
        PatientTracker patientTracker = patientTrackerService
            .getPatientTrackerById(screeningRequestDto.getPatientTrackId());
        if (!Objects.isNull(patientTracker) && !Objects.isNull(patientTracker.getConfirmDiagnosis())) {
            screeningResponse.getDiagnosis().getConfirmDiagnosis()
                .addAll(patientTracker.getConfirmDiagnosis());
            screeningResponse.getDiagnosis().setDiagnosisDiabetes(patientTracker.getConfirmDiagnosis().stream()
                .filter(Constants.COMMON_DIABETES_CONFIRM_DIAGNOSIS::contains).findFirst().orElse(Constants.EMPTY));
            screeningResponse.getDiagnosis().setDiagnosisHypertension(patientTracker.getConfirmDiagnosis().stream()
                .filter(Constants.HTM_CONFIRM_DIAGNOSIS::contains).findFirst().orElse(Constants.EMPTY));
        }
        return screeningResponse;
    }

    /**
     * This method is used to set bp log and glucose log.
     *
     * @param screeningResponse - entity
     * @param latestGlucoseLog  - entity
     * @param latestBpLog       - entity
     */
    private void setBpLogAndGlucoseLog(ScreeningResponseDTO screeningResponse, GlucoseLog latestGlucoseLog,
        BpLog latestBpLog) {
        Logger.logInfo("Constructing bp log and glucose log information");
        if (!Objects.isNull(latestBpLog)) {
            screeningResponse.setHeight(latestBpLog.getHeight());
            screeningResponse.setIsRegularSmoker(latestBpLog.getIsRegularSmoker());
            screeningResponse.setWeight(latestBpLog.getWeight());
            screeningResponse.setBpLogDetails(latestBpLog.getBpLogDetails());
            screeningResponse.setBpLogId(latestBpLog.getId());
        }
        if (!Objects.isNull(latestGlucoseLog)) {
            screeningResponse.setGlucoseLog(modelMapper.map(latestGlucoseLog, new TypeToken<GlucoseLogDTO>() {
            }.getType()));
            screeningResponse.getGlucoseLog().setGlucoseId(latestGlucoseLog.getId());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public ScreeningLog addOldScreeningLog(OldScreeningLogDTO screeningLogDto) {
        Logger.logInfo("Adding old screening log information");
        if (Objects.isNull(screeningLogDto)) {
            Logger.logError("Old screening log dto is empty");
            throw new BadRequestException(1000);
        }
        return addScreeningLog(constructOldScreeningLogData(screeningLogDto));
    }

    /**
     * This method is used to construct old screening log data.
     *
     * @param screeningLogDto - old screening log dto
     * @return ScreeningLogDTO - screening log dto
     */
    private ScreeningLogDTO constructOldScreeningLogData(OldScreeningLogDTO screeningLogDto) {
        Logger.logInfo("Constructing old screening log information");
        BioDataDTO bioData = new BioDataDTO();
        setBioDataOld(screeningLogDto, bioData);
        GlucoseLog glucoseLogData = new GlucoseLog();
        JSONObject glucoseLogDataOld = new JSONObject(screeningLogDto.getGlucose_log());
        if (null != glucoseLogDataOld.get(FieldConstants.GLUCOSE_VALUE)) {
            glucoseLogData.setGlucoseValue(Double.parseDouble(glucoseLogDataOld.get(FieldConstants.GLUCOSE_VALUE).toString()));
        }
        glucoseLogData.setGlucoseType(glucoseLogDataOld.get(Constants.GLUCOSE_TYPE).toString());
        DateFormat df = new SimpleDateFormat(Constants.DATE_FORMAT_OLD_SCREENING_LOG);
        Date result;
        try {
            result = df.parse(glucoseLogDataOld.get(Constants.GLUCOSE_DATE_TIME).toString());
            SimpleDateFormat sdf = new SimpleDateFormat(Constants.JSON_DATE_FORMAT);
            sdf.setTimeZone(TimeZone.getTimeZone(Constants.GMT));
            glucoseLogData.setGlucoseDateTime(result);
        } catch (ParseException e) {
            Logger.logError(e);
        }
        glucoseLogData.setGlucoseUnit(glucoseLogDataOld.get(Constants.BLOOD_GLUCOSE_UNIT).toString());
        ScreeningLogDTO constructedScreeningLogDto = new ScreeningLogDTO();
        constructScreeningLogDto(screeningLogDto, constructedScreeningLogDto, bioData, setBpLogData(screeningLogDto), glucoseLogData);
        Site site = apiInterface.getSiteByRefId(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                screeningLogDto.getSite());

        DeviceDetails deviceDetails = deviceDetailsService.findByRefId(screeningLogDto.getDevice_info_id());
        constructedScreeningLogDto.setSiteId(site.getId());
        constructedScreeningLogDto.setDeviceInfoId(deviceDetails.getId());
        return constructedScreeningLogDto;

    }

    /**
     * This method is used to set bp log data.
     *
     * @param screeningLogDto - entity
     * @return BpLog - entity
     */
    private BpLog setBpLogData(OldScreeningLogDTO screeningLogDto) {
        Logger.logInfo("Constructing bp log information");
        BpLog bpLogData = new BpLog();
        JSONObject bpLogDataOld = new JSONObject(screeningLogDto.getBp_log());
        bpLogData.setAvgSystolic((int) Math.round(Double.valueOf(bpLogDataOld.get(FieldConstants.AVG_SYSTOLIC).toString())));
        bpLogData.setAvgDiastolic(
                (int) Math.round(Double.valueOf(bpLogDataOld.get(Constants.AVG_DIASTOLIC).toString())));
        List<BpLogDetails> bpLogDetails = (List<BpLogDetails>) bpLogDataOld.get(Constants.BPLOG_DETAILS);
        bpLogData.setBpLogDetails(bpLogDetails);
        return bpLogData;
    }

    /**
     * This method is used to set bio data.
     *
     * @param screeningLogDto - entity
     * @param bioData         - entity
     */
    private void setBioDataOld(OldScreeningLogDTO screeningLogDto, BioDataDTO bioData) {
        Logger.logInfo("Constructing old bio data information");
        JSONObject bioDataOld = screeningLogDto.getBio_data();
        bioData.setNationalId(bioDataOld.get(Constants.NATIONAL_ID).toString());
        bioData.setPhoneNumberCategory(bioDataOld.get(Constants.PHONE_NUMBER_CATEGORY).toString());
        bioData.setLastName(bioDataOld.get(Constants.LAST_NAME).toString());
        bioData.setPhoneNumber(bioDataOld.get(Constants.PHONE_NUMBER).toString());
        if (null != bioDataOld.get(Constants.MIDDLE_NAME)) {
            bioData.setMiddleName(bioDataOld.get(Constants.MIDDLE_NAME).toString());
        }
        if (null != bioDataOld.get(Constants.LANDMARK)) {
            bioData.setLandmark(bioDataOld.get(Constants.LANDMARK).toString());
        }
        bioData.setFirstName(bioDataOld.get(Constants.FIRST_NAME).toString());
    }

    /**
     * This method is used to set screening log dto.
     *
     * @param screeningLogDto            - old screening log dto
     * @param constructedScreeningLogDto - screening log dto
     * @param bioData                    - entity
     * @param bpLogData                  - entity
     * @param glucoseLogData             - entity
     */
    private void constructScreeningLogDto(OldScreeningLogDTO screeningLogDto,
            ScreeningLogDTO constructedScreeningLogDto, BioDataDTO bioData, BpLog bpLogData,
            GlucoseLog glucoseLogData) {
        Logger.logInfo("Constructing screening log dto information");
        constructPhq4Data(screeningLogDto, constructedScreeningLogDto);
        BioMetricsDTO bioMetrics = new BioMetricsDTO();
        JSONObject bioMetricsOld = new JSONObject(screeningLogDto.getBio_metrics());
        bioMetrics.setAge((int) Math.round(Double.valueOf(bioMetricsOld.get(Constants.AGE).toString())));

        bioMetrics.setIsRegularSmoker(Boolean.parseBoolean(bioMetricsOld.get(Constants.IS_REGULAR_SMOKER).toString()));
        bioMetrics.setGender(bioMetricsOld.get(Constants.GENDER).toString());
        if (null != bioMetricsOld.get(Constants.HEIGHT)) {
            bioMetrics.setHeight(Double.parseDouble(bioMetricsOld.get(Constants.HEIGHT).toString()));
        }
        if (null != bioMetricsOld.get(Constants.WEIGHT)) {
            bioMetrics.setWeight(Double.parseDouble(bioMetricsOld.get(Constants.WEIGHT).toString()));
        }
        bioMetrics.setBmi(Double.parseDouble(bioMetricsOld.get(Constants.BMI).toString()));
        constructCustomizedWorkflow(screeningLogDto, constructedScreeningLogDto);
        constructedScreeningLogDto.setBioData(bioData);
        constructedScreeningLogDto.setBpLog(bpLogData);
        constructedScreeningLogDto.setGlucoseLog(glucoseLogData);
        constructedScreeningLogDto.setBioMetrics(bioMetrics);
        screeningMapper.constructScreeningLogDto(screeningLogDto, constructedScreeningLogDto);
    }

    /**
     * This method is used to construct customized workflow data.
     *
     * @param screeningLogDto            - entity
     * @param constructedScreeningLogDto - entity
     */
    private void constructCustomizedWorkflow(OldScreeningLogDTO screeningLogDto,
            ScreeningLogDTO constructedScreeningLogDto) {
        Logger.logInfo("Constructing customized workflow information");
        if (null != screeningLogDto.getCustomized_workflows()) {
            List<Map<String, Object>> workFlow = new ArrayList<>();
            List<Map<String, Object>> workFlowOld = screeningLogDto.getCustomized_workflows();
            for (int oldWorkFlow = Constants.ZERO; oldWorkFlow < workFlowOld.size(); oldWorkFlow++) {
                Map<String, Object> workFlowDetails;
                AccountWorkflow workflowData = apiInterface.getWorkflowByRefId(CommonUtil.getAuthToken(),
                        UserSelectedTenantContextHolder.get(), workFlowOld.get(oldWorkFlow).get("_id").toString());
                workFlowDetails = workFlowOld.get(oldWorkFlow);
                workFlowDetails.put(Constants.ID, workflowData.getId());
                workFlow.add(workFlowDetails);
            }
            constructedScreeningLogDto.setCustomizedWorkflows(workFlow);
        }
    }

    /**
     * This method is used to construct phq4 data.
     *
     * @param screeningLogDto            - entity
     * @param constructedScreeningLogDto - entity
     */
    private void constructPhq4Data(OldScreeningLogDTO screeningLogDto, ScreeningLogDTO constructedScreeningLogDto) {
        Logger.logInfo("Constructing phq4 information");
        if (null != screeningLogDto.getPhq4()) {
            MentalHealth phq4Data = new MentalHealth();
            OldPhq4DTO phq4DataOld = screeningLogDto.getPhq4();
            phq4Data.setPhq4RiskLevel(phq4DataOld.getPhq4_risk_level());
            phq4Data.setPhq4Score(phq4DataOld.getPhq4_score());
            List<OldMentalHealthDTO> oldMentalHealthDetails = phq4DataOld.getPhq4_mental_health();
            List<MentalHealthDetails> mentalHealthDetails = new ArrayList<>();
            for (int mentalHealthDetail = Constants.ZERO; mentalHealthDetail < oldMentalHealthDetails
                    .size(); mentalHealthDetail++) {
                MentalHealthDetails mentalHealth = new MentalHealthDetails();
                mentalHealth.setScore(oldMentalHealthDetails.get(mentalHealthDetail).getScore());
                mentalHealth.setDisplayOrder(
                        (Math.round(Float.valueOf(oldMentalHealthDetails.get(mentalHealthDetail).getDisplay_order()))));
                mentalHealthDetails.add(mentalHealth);
            }
            phq4Data.setPhq4MentalHealth(mentalHealthDetails);
            constructedScreeningLogDto.setPhq4(phq4Data);
        }
    }
}
