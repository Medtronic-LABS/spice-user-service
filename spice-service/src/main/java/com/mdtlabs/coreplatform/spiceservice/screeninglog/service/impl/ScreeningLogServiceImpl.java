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

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioDataDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioMetricsDTO;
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
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.ConversionUtil;
import com.mdtlabs.coreplatform.spiceservice.ApiInterface;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.CustomizedModulesService;
import com.mdtlabs.coreplatform.spiceservice.devicedetails.repository.DeviceDetailsRepositary;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.repository.ScreeningLogRepository;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.service.ScreeningLogService;
//import com.nimbusds.jose.shaded.json.JSONObject;

/**
 * This class implements the ScreeningLogService interface and contains actual
 * business logic to perform operations on screeninglog entity.
 *
 * @author Karthick Murugesan
 */
@Service
public class ScreeningLogServiceImpl implements ScreeningLogService {

    @Autowired
    private ScreeningLogRepository screeningLogRepository;

    @Autowired
    private GlucoseLogService glucoseLogService;

    @Autowired
    private BpLogService bpLogService;

    @Autowired
    private CustomizedModulesService customizedModulesService;

    @Autowired
    private PatientTrackerService patientTrackerService;

    @Autowired
    private MentalHealthService mentalHealthService;

    private ModelMapper modelMapper = new ModelMapper();

    @Autowired
    private ApiInterface apiInterface;

    @Autowired
    private DeviceDetailsRepositary deviceDetailsRepositary;

    /**
     * {@inheritDoc}
     */
    public ScreeningLog addScreeningLog(ScreeningLogDTO screeningLogDto) {
        if (Objects.isNull(screeningLogDto)) {
            throw new BadRequestException(1000);
        } else {
            if (UnitConstants.IMPERIAL.equalsIgnoreCase(screeningLogDto.getUnitMeasurement())) {
                screeningLogDto.getBioMetrics().setHeight(ConversionUtil
                        .convertHeight(screeningLogDto.getBioMetrics().getHeight(), UnitConstants.METRIC));
                screeningLogDto.getBioMetrics().setWeight(ConversionUtil
                        .convertHeight(screeningLogDto.getBioMetrics().getWeight(), UnitConstants.METRIC));
            }
            Site site = validateScreeningLog(screeningLogDto);
            ScreeningLog screeningLogData = constructScreeningLogData(screeningLogDto, site);
            screeningLogData.setIsLatest(true);
            screeningLogDto.setSiteId(site.getId());
            screeningLogDto.setCountryId(site.getCountryId());

            PatientTracker patientTracker = createPatientTracker(screeningLogDto, site);
            ScreeningLog screeningLogResponse = screeningLogRepository.save(screeningLogData);
            patientTracker.setScreeningLogId(screeningLogResponse.getId());

            if (!Objects.isNull(patientTracker) && Objects.isNull(patientTracker.getId())
                    && !patientTracker.getPatientStatus().equals(Constants.ENROLLED)) {
                patientTracker = patientTrackerService.addOrUpdatePatientTracker(patientTracker);
            }

            BpLog bpLog = createBpLog(screeningLogDto, patientTracker);
            bpLog.setScreeningId(screeningLogResponse.getId());
            bpLogService.addBpLog(bpLog, Constants.BOOLEAN_FALSE);

            if (!Objects.isNull(screeningLogDto.getGlucoseLog())) {
                GlucoseLog glucoseLog = createGlucoseLog(screeningLogDto, patientTracker);
                glucoseLog.setScreeningId(screeningLogResponse.getId());
                glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_FALSE);
            }

            if (!Objects.isNull(screeningLogDto.getCustomizedWorkflows())
                    && !screeningLogDto.getCustomizedWorkflows().isEmpty()) {
                customizedModulesService.createCustomizedModules(screeningLogDto.getCustomizedWorkflows(),
                        Constants.WORKFLOW_SCREENING, patientTracker.getId());
            }

            return screeningLogResponse;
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
        ScreeningLog screeningLog = new ScreeningLog();

        if (!Objects.isNull(screeningLogDto.getBioMetrics())) {
            screeningLog.setGender(screeningLogDto.getBioMetrics().getGender());
            screeningLog.setWeight(screeningLogDto.getBioMetrics().getWeight());
            screeningLog.setPhysicallyActive(screeningLogDto.getBioMetrics().getIsphysicallyActive());
            screeningLog.setAge(screeningLogDto.getBioMetrics().getAge());
            screeningLog.setHeight(screeningLogDto.getBioMetrics().getHeight());
            screeningLog.setRegularSmoker(screeningLogDto.getBioMetrics().isRegularSmoker());
            screeningLog.setFamilyDiabetesHistory(screeningLogDto.getBioMetrics().isFamilyDiabetesHistory());
            screeningLog.setBmi(screeningLogDto.getBioMetrics().getBmi());
            screeningLog.setBeforeGestationalDiabetes(screeningLogDto.getBioMetrics().isBeforeGestationalDiabetes());
        }

        if (!Objects.isNull(screeningLogDto.getBioData())) {
            screeningLog.setNationalId(screeningLogDto.getBioData().getNationalId());
            screeningLog.setPhoneNumber(screeningLogDto.getBioData().getPhoneNumber());
            screeningLog.setLastName(screeningLogDto.getBioData().getLastName());
            screeningLog.setPhoneNumberCategory(screeningLogDto.getBioData().getPhoneNumberCategory());
            screeningLog.setMiddleName(screeningLogDto.getBioData().getMiddleName());
            screeningLog.setIdType(screeningLogDto.getBioData().getIdType());
            screeningLog.setMiddleName(screeningLogDto.getBioData().getMiddleName());
            screeningLog.setFirstName(screeningLogDto.getBioData().getFirstName());
            screeningLog.setLandmark(screeningLogDto.getBioData().getLandmark());
            screeningLog.setPreferredName(screeningLogDto.getBioData().getPreferredName());
            screeningLog.setOtherIdType(screeningLogDto.getBioData().getOtherIdType());
        }

        if (!Objects.isNull(screeningLogDto.getBpLog())) {
            screeningLog.setIsBeforeHtnDiagnosis(screeningLogDto.getBpLog().getIsBeforeHtnDiagnosis());
            screeningLog.setAvgDiastolic(screeningLogDto.getBpLog().getAvgDiastolic());
            screeningLog.setAvgSystolic(screeningLogDto.getBpLog().getAvgSystolic());
            screeningLog.setAvgPulse(screeningLogDto.getBpLog().getAvgPulse());
            screeningLog.setBpArm(screeningLogDto.getBpLog().getBpArm());
            screeningLog.setBpPosition(screeningLogDto.getBpLog().getBpPosition());
            screeningLog.setBpLogDetails(screeningLogDto.getBpLog().getBpLogDetails());
        }

        if (!Objects.isNull(screeningLogDto.getGlucoseLog())) {
            screeningLog.setIsBeforeDiabeticDiagnosis(screeningLogDto.getGlucoseLog().getIsBeforeDiabeticDiagnosis());
            screeningLog.setGlucoseDateTime(screeningLogDto.getGlucoseLog().getGlucoseDateTime());
            screeningLog.setLastMealTime(screeningLogDto.getGlucoseLog().getLastMealTime());
            screeningLog.setGlucoseType(screeningLogDto.getGlucoseLog().getGlucoseType());
            screeningLog.setGlucoseUnit(screeningLogDto.getGlucoseLog().getGlucoseUnit());
            screeningLog.setGlucoseValue(screeningLogDto.getGlucoseLog().getGlucoseValue());
        }
        screeningLog.setIsReferAssessment(screeningLogDto.getIsReferAssessment());
        screeningLog.setType(screeningLogDto.getType());
        screeningLog.setCvdRiskScore(screeningLogDto.getCvdRiskScore());
        screeningLog.setCvdRiskLevel(screeningLogDto.getCvdRiskLevel());
        screeningLog.setDateOfBirth(screeningLogDto.getDateOfBirth());
        screeningLog.setLatitude(screeningLogDto.getLatitude());
        screeningLog.setLongitude(screeningLogDto.getLongitude());
        // screeningLog.setCvdRiskScoreDisplay(screeningLogDTO.getCvdRiskScoreDisplay());
        screeningLog.setDeviceInfoId(screeningLogDto.getDeviceInfoId());
        screeningLog.setCategory(screeningLogDto.getCategory());
        screeningLog.setScreeningDateTime(screeningLogDto.getScreeningDateTime());
        // screeningLog.setUpdatedFromEnrollment(screeningLogDTO.isUpdatedFromEnrollment());
        if (!Objects.isNull(screeningLogDto.getPhq4())) {
            screeningLog.setPhq4score(screeningLogDto.getPhq4().getPhq4Score());
            screeningLog.setPhq4RiskLevel(screeningLogDto.getPhq4().getPhq4RiskLevel());
            screeningLog.setPhq4MentalHealth(screeningLogDto.getPhq4().getPhq4MentalHealth());
        }
        screeningLog.setSiteId(site.getId());
        screeningLog.setOperatingUnitId(site.getOperatingUnit().getId());
        screeningLog.setAccountId(site.getAccountId());
        screeningLog.setCountyId(site.getCountyId());
        screeningLog.setSubCountyId(site.getSubCountyId());
        screeningLog.setTenantId(site.getTenantId());
        return screeningLog;
    }

    /**
     * {@inheritDoc}
     */
    public BpLog createBpLog(ScreeningLogDTO screeningLogDto, PatientTracker patientTracker) {
        BpLog bpLog = screeningLogDto.getBpLog();
        bpLog.setRegularSmoker(screeningLogDto.getBioMetrics().isRegularSmoker());
        bpLog.setHeight(screeningLogDto.getBioMetrics().getHeight());
        bpLog.setWeight(screeningLogDto.getBioMetrics().getWeight());
        bpLog.setBmi(screeningLogDto.getBioMetrics().getBmi());
        bpLog.setCvdRiskScore(screeningLogDto.getCvdRiskScore());
        bpLog.setCvdRiskLevel(screeningLogDto.getCvdRiskLevel());
        bpLog.setType(Constants.SCREENING);
        bpLog.setPatientTrackId(patientTracker.getId());
        bpLog.setLatest(Constants.BOOLEAN_TRUE);
        return bpLog;
    }

    /**
     * {@inheritDoc}
     */
    public GlucoseLog createGlucoseLog(ScreeningLogDTO screeningLogDto, PatientTracker patientTracker) {
        GlucoseLog glucoseLog = screeningLogDto.getGlucoseLog();
        glucoseLog.setPatientTrackId(patientTracker.getId());
        glucoseLog.setType(Constants.SCREENING);
        glucoseLog.setLatest(Constants.BOOLEAN_TRUE);
        return glucoseLog;
    }

    public Site validateScreeningLog(ScreeningLogDTO screeningLog) {

        if (Objects.isNull(screeningLog.getBpLog().getBpLogDetails())
                || 2 > screeningLog.getBpLog().getBpLogDetails().size()) {
            throw new BadRequestException(1051);
        }
        Site site = apiInterface
                .getSiteById(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), screeningLog.getSiteId())
                .getBody();
        if (Objects.isNull(site)) {
            throw new DataNotAcceptableException(1006);
        }

        // TODO: device id verification

        return site;

    }

    /**
     * This method is used to create patient tracker.
     *
     * @param screeningLog - entity
     * @return PatientTracker - entity
     */
    public PatientTracker createPatientTracker(ScreeningLogDTO screeningLog, Site site) {
        PatientTracker patientTracker = null;

        String searchNationalId = screeningLog.getBioData().getNationalId();
        PatientTracker existingPatientTracker = patientTrackerService.getPatientTrackerByNationalId(searchNationalId);

        if (!Objects.isNull(existingPatientTracker)) {
            if (existingPatientTracker.getPatientStatus().equals(Constants.ENROLLED)) {
                existingPatientTracker.setTenantId(site.getTenantId());
                updateBpAndGlucoseValues(existingPatientTracker, screeningLog);
                patientTracker = existingPatientTracker;
            } else {
                patientTracker = constructPatientTracker(existingPatientTracker, screeningLog, site);
            }
            if (!Objects.isNull(existingPatientTracker.getScreeningLogId())) {
                screeningLogRepository.updateLatestStatus(existingPatientTracker.getScreeningLogId(), false);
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
        patientTracker.setNationalId(screeningLog.getBioData().getNationalId());
        patientTracker.setFirstName(screeningLog.getBioData().getFirstName());
        patientTracker.setLastName(screeningLog.getBioData().getLastName());
        patientTracker.setAge(screeningLog.getBioMetrics().getAge());
        patientTracker.setDateOfBirth(screeningLog.getDateOfBirth());
        patientTracker.setGender(screeningLog.getBioMetrics().getGender());
        patientTracker.setPhoneNumber(screeningLog.getBioData().getPhoneNumber());
        patientTracker.setRegularSmoker(screeningLog.getBioMetrics().isRegularSmoker());
        patientTracker.setPatientStatus(Constants.SCREENED);
        patientTracker.setCountryId(screeningLog.getCountryId());
        patientTracker.setHeight(screeningLog.getBioMetrics().getHeight());
        patientTracker.setWeight(screeningLog.getBioMetrics().getWeight());
        patientTracker.setBmi(screeningLog.getBioMetrics().getBmi());
        patientTracker.setSiteId(site.getId());
        patientTracker.setOperatingUnitId(site.getOperatingUnit().getId());
        patientTracker.setAccountId(site.getAccountId());
        patientTracker.setTenantId(site.getTenantId());
        patientTracker.setIsScreening(Constants.BOOLEAN_FALSE);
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
    }

    /**
     * {@inheritDoc}
     */
    public ScreeningLog getByPatientTrackIdAndIsLatest(long id, boolean isLatest) {
        return screeningLogRepository.findByIdAndIsDeletedAndIsLatest(id, Constants.BOOLEAN_FALSE, isLatest);
    }

    /**
     * {@inheritDoc}
     */
    public ScreeningLog getByIdAndIsLatest(long patientTrackId) {
        return screeningLogRepository.findByIdAndIsDeletedFalseAndIsLatestTrue(patientTrackId);
    }

    /**
     * {@inheritDoc}
     */
    public ScreeningResponseDTO getScreeningDetails(RequestDTO screeningRequestDto) {
        // ScreeningResponseDTO screeningResponse = new ScreeningResponseDTO();
        if (Objects.isNull(screeningRequestDto.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        }
        if (Objects.isNull(screeningRequestDto.getScreeningId())) {
            throw new DataNotAcceptableException(1551);
        }
        ScreeningLog screeningLog = screeningLogRepository
                .findByIdAndIsDeletedAndIsLatest(screeningRequestDto.getScreeningId(), false, true);
        ScreeningResponseDTO screeningResponse = modelMapper.map(screeningLog, new TypeToken<ScreeningResponseDTO>() {
        }.getType());
        GlucoseLog latestGlucoseLog = glucoseLogService
                .getGlucoseLogByPatientTrackId(screeningRequestDto.getPatientTrackId());
        BpLog latestBpLog = bpLogService.getBpLogByPatientTrackId(screeningRequestDto.getPatientTrackId());
        if (!Objects.isNull(latestBpLog)) {
            screeningResponse.setHeight(latestBpLog.getHeight());
            screeningResponse.setRegularSmoker(latestBpLog.isRegularSmoker());
            screeningResponse.setWeight(latestBpLog.getWeight());
            screeningResponse.setBpLogDetails(latestBpLog.getBpLogDetails());
            screeningResponse.setBpLogId(latestBpLog.getId());
        }
        if (!Objects.isNull(latestGlucoseLog)) {
            screeningResponse.setGlucoseLog(modelMapper.map(latestGlucoseLog, new TypeToken<GlucoseLogDTO>() {
            }.getType()));
            screeningResponse.getGlucoseLog().setGlucoseId(latestGlucoseLog.getId());
        }
        screeningResponse
                .setAge(ConversionUtil.calculatePatientAge(screeningLog.getAge(), screeningLog.getCreatedAt()));
        return screeningResponse;
    }

    public ScreeningLog addOldScreeningLog(OldScreeningLogDTO screeningLogDto) {
        if (Objects.isNull(screeningLogDto)) {
            throw new BadRequestException(1000);
        }
        ScreeningLogDTO screeningLogData = constructOldScreeningLogData(screeningLogDto);
        return addScreeningLog(screeningLogData);
    }

    private ScreeningLogDTO constructOldScreeningLogData(OldScreeningLogDTO screeningLogDto) {
        ScreeningLogDTO constructedScreeningLogDto = new ScreeningLogDTO();

        // Bio-data
        BioDataDTO bioData = new BioDataDTO();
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

        // Bp log
        BpLog bpLogData = new BpLog();
        JSONObject bpLogDataOld = new JSONObject(screeningLogDto.getBp_log());
        bpLogData.setAvgSystolic((int) Math.round(Double.valueOf(bpLogDataOld.get(Constants.AVG_SYSTOLIC).toString())));
        bpLogData.setAvgDiastolic(
                (int) Math.round(Double.valueOf(bpLogDataOld.get(Constants.AVG_DIASTOLIC).toString())));
        List<BpLogDetails> bpLogDetails = (List<BpLogDetails>) bpLogDataOld.get(Constants.BPLOG_DETAILS);
        bpLogData.setBpLogDetails(bpLogDetails);

        // Glucose log
        GlucoseLog glucoseLogData = new GlucoseLog();
        JSONObject glucoseLogDataOld = new JSONObject(screeningLogDto.getGlucose_log());
        if (null != glucoseLogDataOld.get(Constants.GLUCOSE_VALUE)) {
            glucoseLogData.setGlucoseValue(Float.parseFloat(glucoseLogDataOld.get(Constants.GLUCOSE_VALUE).toString()));
        }
        glucoseLogData.setGlucoseType(glucoseLogDataOld.get(Constants.GLUCOSE_TYPE).toString());

        DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        Date result;
        try {
            result = df.parse(glucoseLogDataOld.get(Constants.GLUCOSE_DATE_TIME).toString());
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
            glucoseLogData.setGlucoseDateTime(result);

        } catch (ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        glucoseLogData.setGlucoseUnit(glucoseLogDataOld.get(Constants.BLOOD_GLUCOSE_UNIT).toString());

        // Mental health
        if (null != screeningLogDto.getPhq4()) {
            MentalHealth phq4Data = new MentalHealth();
            OldPhq4DTO phq4DataOld = screeningLogDto.getPhq4();
            phq4Data.setPhq4RiskLevel(phq4DataOld.getPhq4_risk_level());
            phq4Data.setPhq4Score(phq4DataOld.getPhq4_score());
            List<OldMentalHealthDTO> oldMentalHealthDetails = phq4DataOld.getPhq4_mental_health();
            List<MentalHealthDetails> mentalHealthDetails = new ArrayList<MentalHealthDetails>();
            for (int mentalHealthDetail = 0; mentalHealthDetail < oldMentalHealthDetails.size(); mentalHealthDetail++) {
                MentalHealthDetails mentalHealth = new MentalHealthDetails();
                mentalHealth.setScore(oldMentalHealthDetails.get(mentalHealthDetail).getScore());
                mentalHealth.setDisplayOrder(
                        (Math.round(Float.valueOf(oldMentalHealthDetails.get(mentalHealthDetail).getDisplay_order()))));
                mentalHealthDetails.add(mentalHealth);
            }
            phq4Data.setPhq4MentalHealth(mentalHealthDetails);
            constructedScreeningLogDto.setPhq4(phq4Data);
        }

        // Bio metrics
        BioMetricsDTO bioMetrics = new BioMetricsDTO();
        JSONObject bioMetricsOld = new JSONObject(screeningLogDto.getBio_metrics());
        bioMetrics.setAge((int) Math.round(Double.valueOf(bioMetricsOld.get(Constants.AGE).toString())));

        bioMetrics.setRegularSmoker(Boolean.parseBoolean(bioMetricsOld.get(Constants.IS_REGULAR_SMOKER).toString()));
        bioMetrics.setGender(bioMetricsOld.get(Constants.GENDER).toString());
        if (null != bioMetricsOld.get(Constants.HEIGHT)) {
            bioMetrics.setHeight(Float.parseFloat(bioMetricsOld.get(Constants.HEIGHT).toString()));
        }
        if (null != bioMetricsOld.get(Constants.WEIGHT)) {
            bioMetrics.setWeight(Float.parseFloat(bioMetricsOld.get(Constants.WEIGHT).toString()));
        }
        bioMetrics.setBmi(Float.parseFloat(bioMetricsOld.get(Constants.BMI).toString()));

        // customized workflow
        if (null != screeningLogDto.getCustomized_workflows()) {
            List<Map<String, Object>> workFlow = new ArrayList<Map<String, Object>>();
            List<Map<String, Object>> workFlowOld = screeningLogDto.getCustomized_workflows();
            for (int i = 0; i < workFlowOld.size(); i++) {
                Map<String, Object> workFlowDetails;

                AccountWorkflow workflowData = apiInterface.getWorkflowByRefId(CommonUtil.getAuthToken(),
                        UserSelectedTenantContextHolder.get(), workFlowOld.get(i).get("_id").toString());
                workFlowDetails = workFlowOld.get(i);
                workFlowDetails.put("id", workflowData.getId());
                workFlow.add(workFlowDetails);
            }
            constructedScreeningLogDto.setCustomizedWorkflows(workFlow);
        }

        constructedScreeningLogDto.setBioData(bioData);
        constructedScreeningLogDto.setBpLog(bpLogData);
        constructedScreeningLogDto.setGlucoseLog(glucoseLogData);
        constructedScreeningLogDto.setBioMetrics(bioMetrics);
        constructedScreeningLogDto.setCategory(screeningLogDto.getCategory());
        constructedScreeningLogDto.setDateOfBirth(screeningLogDto.getDate_of_birth());
        constructedScreeningLogDto.setLongitude(screeningLogDto.getLongitude());
        constructedScreeningLogDto.setCvdRiskLevel(screeningLogDto.getCvd_risk_level());
        constructedScreeningLogDto.setIsReferAssessment(screeningLogDto.getRefer_assessment());
        constructedScreeningLogDto.setScreeningDateTime(screeningLogDto.getScreening_date_time());
        constructedScreeningLogDto.setLatitude(screeningLogDto.getLatitude());
        constructedScreeningLogDto.setUnitMeasurement(screeningLogDto.getUnit_measurement());
        constructedScreeningLogDto.setType(screeningLogDto.getType());
        constructedScreeningLogDto.setCvdRiskScore(screeningLogDto.getCvd_risk_score());
        constructedScreeningLogDto.setCvdRiskScoreDisplay(screeningLogDto.getCvd_risk_score_display());

        Site site = apiInterface.getSiteByRefId(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                screeningLogDto.getSite());

        DeviceDetails deviceDetails = deviceDetailsRepositary
                .findByRefId(screeningLogDto.getDevice_info_id().toString());
        constructedScreeningLogDto.setSiteId(site.getId());
        constructedScreeningLogDto.setDeviceInfoId(deviceDetails.getId());
        return constructedScreeningLogDto;

    }
}
