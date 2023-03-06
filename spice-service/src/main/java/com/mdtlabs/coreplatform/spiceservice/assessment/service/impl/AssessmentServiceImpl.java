package com.mdtlabs.coreplatform.spiceservice.assessment.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.AuthenticationFilter;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.BpLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ComplianceDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RiskAlgorithmDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SymptomDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserResponseDTO;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientAssessment;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.common.model.entity.spice.RedRiskNotification;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.spice.SpiceUtil;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.NotificationApiInterface;
import com.mdtlabs.coreplatform.spiceservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceservice.assessment.repository.PatientAssessmentRepository;
import com.mdtlabs.coreplatform.spiceservice.assessment.service.AssessmentService;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.common.RiskAlgorithm;
import com.mdtlabs.coreplatform.spiceservice.common.repository.RedRiskNotificationRepository;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.CustomizedModulesService;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.service.PatientMedicalComplianceService;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;

/**
 * <p>
 * This class implements the AssessmentService interface and contains actual
 * business logic to perform operations on assessment entity.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 */
@Service
public class AssessmentServiceImpl implements AssessmentService {

    @Autowired
    private AdminApiInterface adminApiInterface;

    @Autowired
    private AuthenticationFilter authenticationFilter;

    @Autowired
    private PatientAssessmentRepository patientAssessmentRepository;

    @Autowired
    private BpLogService bpLogService;

    @Autowired
    private CustomizedModulesService customizedModulesService;

    @Autowired
    private GlucoseLogService glucoseLogService;
    
    private ModelMapper mapper = new ModelMapper();

    @Autowired
    private MentalHealthService mentalHealthService;

    @Autowired
    private NotificationApiInterface notificationApiInterface;

    @Autowired
    private PatientTrackerService patientTrackerService;

    @Autowired
    private PatientSymptomService patientSymptomService;

    @Autowired
    private PatientMedicalComplianceService patientMedicalComplianceService;

    @Autowired
    private PatientTreatmentPlanService patientTreatmentPlanService;
    
    @Autowired
    private RedRiskNotificationRepository redRiskNotificationRepository;
    
    @Autowired
    private RiskAlgorithm riskAlgorithm;

    @Autowired
    private UserApiInterface userApiInterface;

    private static final List<String> RED_RISK_LEVEL_LIST = Arrays.asList(Constants.HIGHER_MODERATE,
        Constants.BOTH_MODERATE, Constants.GLUCOSE_MODERATE, Constants.BOTH_HIGHER_MODERATE);

    /**
     * {@inheritDoc}
     */
    @Transactional
    public AssessmentResponseDTO createAssessment(AssessmentDTO assessmentDto) {
        Logger.logInfo("In AssessmentServiceImpl, creating assessment information");
        if (Objects.isNull(assessmentDto)) {
            throw new BadRequestException(1000);
        }
        PatientTracker patientTracker = setPatientTracker(assessmentDto);

        String riskLevel = Constants.EMPTY;
        String riskMessage = Constants.EMPTY;

        if (!Objects.isNull(patientTracker.getPatientStatus())
            && patientTracker.getPatientStatus().equals(Constants.ENROLLED) && patientTracker.isInitialReview()
            && !patientTracker.isRedRiskPatient()) {
            patientTracker.setRedRiskPatient(Constants.BOOLEAN_FALSE);
            riskLevel = calculateRiskLevel(assessmentDto, patientTracker);
            riskLevel = RED_RISK_LEVEL_LIST.contains(riskLevel) ? Constants.MODERATE : riskLevel;
            riskMessage = setRiskMessage(riskLevel);
        }
        patientTracker.setRiskLevel(riskLevel);
        AssessmentResponseDTO response = new AssessmentResponseDTO();
        BpLog bpLog = constructBpLog(assessmentDto, response, riskLevel);
        Long glucoseId = constructGlucoseLog(assessmentDto, response);
        Long assessmentLogId = patientAssessmentRepository.save(new PatientAssessment(bpLog.getId(), glucoseId,
                Constants.ASSESSMENT, assessmentDto.getTenantId(), assessmentDto.getPatientTrackId())).getId();
        if (Constants.HIGH.equals(riskLevel)) {
            addRedRiskNotification(patientTracker, assessmentDto.getBpLog().getId(), glucoseId, assessmentLogId);
        }
        constructPatientResponse(assessmentDto, response, patientTracker, bpLog, glucoseId, assessmentLogId);
        Site site = adminApiInterface
            .getSiteById(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), assessmentDto.getSiteId())
            .getBody();
        constructPatientDetails(response, patientTracker, Objects.nonNull(site) ? site.getName() : null, riskLevel,
                riskMessage);

        setPatientTracker(assessmentDto, patientTracker);
        patientTrackerService.addOrUpdatePatientTracker(patientTracker);
        response.setConfirmDiagnosis(patientTracker.getConfirmDiagnosis());
        return response;
    }

    /**
     * Sets patient tracker information with assessment details.
     *
     * @param assessmentDto - assessment dto
     * @return PatientTracker - entity
     */
    private PatientTracker setPatientTracker(AssessmentDTO assessmentDto) {
        Logger.logInfo("In AssessmentServiceImpl, set patient tracker information");
        if (StringUtils.equals(UnitConstants.IMPERIAL, assessmentDto.getUnitMeasurement())) {
            SpiceUtil.convertBpLogUnits(assessmentDto.getBpLog(), UnitConstants.METRIC);
        }
        PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(assessmentDto.getPatientTrackId());
        if (Objects.isNull(patientTracker)) {
            throw new DataNotFoundException(1252);
        }
        constructPatientTracker(patientTracker, assessmentDto);
        return patientTracker;
    }

    /**
     * Sets risk message bases on the risk level.
     *
     * @param riskLevel - risk level
     * @return String - risk message
     */
    private String setRiskMessage(String riskLevel) {
        Logger.logInfo("In AssessmentServiceImpl, set risk message");
        Map<String, String> riskMessageMap = new HashMap<>();
        riskMessageMap.put(Constants.GLUCOSE_MODERATE, Constants.DBM_GLUCOSE_MODERATE);
        riskMessageMap.put(Constants.BOTH_MODERATE, Constants.DBM_BOTH_MODERATE);
        riskMessageMap.put(Constants.BOTH_HIGHER_MODERATE, Constants.DBM_BOTH_MODERATE);
        riskMessageMap.put(Constants.HIGHER_MODERATE, Constants.DBM_HIGHER_MODERATE);
        riskMessageMap.put(Constants.HIGH, Constants.DBM_HIGH);
        riskMessageMap.put(Constants.LOW, Constants.DBM_LOW);
        return StringUtils.isEmpty(riskMessageMap.get(riskLevel)) ? Constants.DBM_MODERATE
                : riskMessageMap.get(riskLevel);
    }

    /**
     * Sets patient tracker information for assessment.
     *
     * @param assessmentDto  - assessment dto
     * @param patientTracker - entity
     * @return PatientTracker - entity
     */
    private PatientTracker setPatientTracker(AssessmentDTO assessmentDto, PatientTracker patientTracker) {
        Logger.logInfo("In AssessmentServiceImpl, set patient tracker information");
        if (Constants.SCREENED.equals(patientTracker.getPatientStatus())) {
            patientTracker.setPatientStatus(Constants.NONE);
        }
        patientTracker.setLastAssessmentDate(new Date());
        if (!Objects.isNull(assessmentDto.getProvisionalDiagnosis())
            && !assessmentDto.getProvisionalDiagnosis().isEmpty()) {
            patientTracker.setProvisionalDiagnosis(assessmentDto.getProvisionalDiagnosis());
        }
        patientTracker.setLastAssessmentDate(new Date());
        if (Constants.ENROLLED.equals(patientTracker.getPatientStatus())) {
            patientTracker.setTenantId(UserSelectedTenantContextHolder.get());
        }
        PatientTreatmentPlan patientTreatmentPlan = patientTreatmentPlanService
            .getPatientTreatmentPlan(patientTracker.getId());
        if (!Objects.isNull(patientTreatmentPlan)) {
            updateTreatmentPlan(patientTracker, assessmentDto, patientTreatmentPlan);
        }
        if (!Objects.isNull(assessmentDto.getCustomizedWorkflows())
            && !assessmentDto.getCustomizedWorkflows().isEmpty()) {
            customizedModulesService.createCustomizedModules(assessmentDto.getCustomizedWorkflows(),
                Constants.WORKFLOW_ASSESSMENT, patientTracker.getId());
        }
        return patientTracker;
    }

    /**
     * Constructs patient details information for assessment.
     *
     * @param response       - AssessmentResponseDto
     * @param patientTracker - entity
     * @param site           - entity
     * @param riskLevel      - risk level
     * @param riskMessage    - risk message
     */
    private void constructPatientDetails(AssessmentResponseDTO response, PatientTracker patientTracker, String siteName,
            String riskLevel, String riskMessage) {
        Logger.logInfo("In AssessmentServiceImpl, construct patient details");
        PatientDetailDTO patientDetails = new PatientDetailDTO();
        patientDetails.setFirstName(patientTracker.getFirstName());
        patientDetails.setId(patientTracker.getId());
        patientDetails.setGender(patientTracker.getGender());
        patientDetails.setAge(patientTracker.getAge());
        patientDetails.setLastName(patientTracker.getLastName());
        patientDetails.setNationalId(patientTracker.getNationalId());
        patientDetails.setPatientStatus(patientTracker.getPatientStatus());
        patientDetails.setProgramId(patientTracker.getProgramId());
        patientDetails.setSiteName(siteName);
        response.setRiskLevel(riskLevel);
        response.setRiskMessage(riskMessage);
        response.setPatientDetails(patientDetails);
    }

    /**
     * Constructs Patient response information.
     *
     * @param assessmentDto   - assessment dto
     * @param response        - assessment response dto
     * @param patientTracker  - entity
     * @param bpLog           - entity
     * @param glucoseId       - glucose id
     * @param assessmentLogId - assessment log id
     */
    private void constructPatientResponse(AssessmentDTO assessmentDto, AssessmentResponseDTO response,
        PatientTracker patientTracker, BpLog bpLog, Long glucoseId, Long assessmentLogId) {
        Logger.logInfo("In AssessmentServiceImpl, constructing patient response");
        if (!Objects.isNull(assessmentDto.getPhq4())) {
            MentalHealth mentalHealth = mapper.map(assessmentDto.getPhq4(), new TypeToken<MentalHealth>() {
            }.getType());
            mentalHealthService.setPhq4Score(mentalHealth);
            mentalHealth.setPatientTrackId(assessmentDto.getPatientTrackId());
            patientTracker.setPhq4RiskLevel(mentalHealth.getPhq4RiskLevel());
            patientTracker.setPhq4Score(mentalHealth.getPhq4Score());
            patientTracker.setPhq4FirstScore(mentalHealth.getPhq4FirstScore());
            patientTracker.setPhq4SecondScore(mentalHealth.getPhq4SecondScore());
            mentalHealth = mentalHealthService.createMentalHealth(mentalHealth, patientTracker, Constants.BOOLEAN_TRUE);
            response.setPhq4(new MentalHealthDTO(mentalHealth.getPhq4RiskLevel(), mentalHealth.getPhq4Score()));
        }

        if (!Objects.isNull(assessmentDto.getSymptoms()) && !assessmentDto.getSymptoms().isEmpty()) {
            List<PatientSymptom> patientSymptoms = createPatientSymptoms(assessmentDto.getSymptoms(), bpLog.getId(),
                glucoseId, assessmentDto.getPatientTrackId(), assessmentLogId);
            response.setSymptoms(patientSymptoms);

        }
        if (!Objects.isNull(assessmentDto.getCompliances()) && !assessmentDto.getCompliances().isEmpty()) {
            List<PatientMedicalCompliance> patientMedicalCompliances = createPatientCompliances(
                assessmentDto.getCompliances(), bpLog.getId(), assessmentDto.getPatientTrackId(), assessmentLogId);
            response.setMedicalCompliance(patientMedicalCompliances);
        }
    }

    /**
     * Generates glucose log information on patient.
     *
     * @param assessmentDto - assessment dto
     * @param response      - assessment response dto
     * @return glucoseId - glucose id
     */
    private Long constructGlucoseLog(AssessmentDTO assessmentDto, AssessmentResponseDTO response) {
        Logger.logInfo("In AssessmentServiceImpl, constrctig glucose log information");
        Long glucoseId = null;
        if (!Objects.isNull(assessmentDto.getGlucoseLog())
            && (!Objects.isNull(assessmentDto.getGlucoseLog().getGlucoseValue())
            || !Objects.isNull(assessmentDto.getGlucoseLog().getHba1c()))) {
            GlucoseLog glucoseLog = constructGlucoseLog(assessmentDto);
            glucoseLog = glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_FALSE);
            response.setGlucoseLog(new GlucoseLogDTO(glucoseLog.getGlucoseType(), glucoseLog.getGlucoseValue(),
                glucoseLog.getGlucoseUnit()));
            glucoseId = glucoseLog.getId();
        }
        return glucoseId;
    }

    /**
     * Constructs bp log information for the patient.
     *
     * @param assessmentDto - assessment dto
     * @param response      - assessment response dto
     * @param riskLevel     - risk level
     * @return BpLog - entity
     */
    private BpLog constructBpLog(AssessmentDTO assessmentDto, AssessmentResponseDTO response, String riskLevel) {
        Logger.logInfo("In AssessmentServiceImpl, constructing bp log information");
        BpLog bpLog = constructBpLog(assessmentDto, riskLevel);
        bpLog = bpLogService.addBpLog(bpLog, Constants.BOOLEAN_FALSE);
        response.setBpLog(new BpLogDTO(bpLog.getAvgSystolic(), bpLog.getAvgDiastolic(), bpLog.getBmi(),
            bpLog.getCvdRiskLevel(), bpLog.getCvdRiskScore()));
        return bpLog;
    }

    /**
     * Updates the treatment plan for patient.
     *
     * @param patientTracker       - entity
     * @param assessmentDto        - assessment dto
     * @param patientTreatmentPlan - entity
     * @return patientTracker - entity
     */
    private PatientTracker updateTreatmentPlan(PatientTracker patientTracker, AssessmentDTO assessmentDto,
        PatientTreatmentPlan patientTreatmentPlan) {
        Logger.logInfo("In AssessmentServiceImpl, updating treatment plan information");
        Date nextBPAssessmentDate = patientTreatmentPlanService
            .getTreatmentPlanFollowupDate(patientTreatmentPlan.getBpCheckFrequency(), Constants.DEFAULT);
        patientTracker.setNextBpAssessmentDate(nextBPAssessmentDate);
        if (!Objects.isNull(assessmentDto.getGlucoseLog())) {
            Date nextBGAssessmentDate = patientTreatmentPlanService
                .getTreatmentPlanFollowupDate(patientTreatmentPlan.getBgCheckFrequency(), Constants.DEFAULT);
            if (!Objects.isNull(nextBGAssessmentDate)) {
                patientTracker.setNextBgAssessmentDate(nextBGAssessmentDate);
            }

        }
        return patientTracker;
    }

    /**
     * To construct the Bp and glucose valuse in patient tracker.
     *
     * @param patientTracker - entity
     * @param assessmentDto  - AssessmentDTO
     */
    public PatientTracker constructPatientTracker(PatientTracker patientTracker, AssessmentDTO assessmentDto) {
        if (!Objects.isNull(assessmentDto.getBpLog())) {
            Logger.logInfo("In AssessmentServiceImpl, construting patient tracker information");
            BpLog bpLog = assessmentDto.getBpLog();
            if (!Objects.isNull(bpLog.getUnitMeasurement())
                && bpLog.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
                bpLog = SpiceUtil.convertBpLogUnits(bpLog, UnitConstants.METRIC);
            }
            patientTracker.setAvgDiastolic(bpLog.getAvgDiastolic());
            patientTracker.setAvgSystolic(bpLog.getAvgSystolic());
            patientTracker.setAvgPulse(bpLog.getAvgPulse());
            patientTracker.setHeight(bpLog.getHeight());
            patientTracker.setWeight(bpLog.getWeight());
            patientTracker.setBmi(bpLog.getBmi());
        }
        patientTracker.setCvdRiskScore(assessmentDto.getCvdRiskScore());
        patientTracker.setCvdRiskLevel(assessmentDto.getCvdRiskLevel());
        if (!Objects.isNull(assessmentDto.getGlucoseLog())) {
            patientTracker.setGlucoseValue(assessmentDto.getGlucoseLog().getGlucoseValue());
            patientTracker.setGlucoseUnit(assessmentDto.getGlucoseLog().getGlucoseUnit());
            patientTracker.setGlucoseType(assessmentDto.getGlucoseLog().getGlucoseType());
        }

        if (!Objects.isNull(assessmentDto.getPhq4())) {
            patientTracker.setPhq4Score(assessmentDto.getPhq4().getPhq4Score());
            patientTracker.setPhq4RiskLevel(assessmentDto.getPhq4().getPhq4RiskLevel());
        }
        return patientTracker;
    }

    /**
     * Calculate the risk level of the patient.
     *
     * @param assessment     - assessment dto
     * @param patientTracker - entity
     * @return String risklevel
     */
    public String calculateRiskLevel(AssessmentDTO assessment, PatientTracker patientTracker) {
        Logger.logInfo("In AssessmentServiceImpl, calculate risk level");
        RiskAlgorithmDTO riskAlgorithmDto = new RiskAlgorithmDTO();
        riskAlgorithmDto.setPatientTrackId(assessment.getPatientTrackId());
        if (!Objects.isNull(assessment.getGlucoseLog())) {
            riskAlgorithmDto.setGlucoseType(assessment.getGlucoseLog().getGlucoseType());
            riskAlgorithmDto.setGlucoseValue(assessment.getGlucoseLog().getGlucoseValue());
        }
        if (!Objects.isNull(assessment.getBpLog())) {
            riskAlgorithmDto.setAvgDiastolic(assessment.getBpLog().getAvgDiastolic());
            riskAlgorithmDto.setAvgSystolic(assessment.getBpLog().getAvgSystolic());
        }
        riskAlgorithmDto.setIsPregnant(patientTracker.getIsPregnant());
        riskAlgorithmDto.setRiskLevel(patientTracker.getRiskLevel());
        if (!Objects.isNull(assessment.getSymptoms())) {
            riskAlgorithmDto.setSymptoms(
                assessment.getSymptoms().stream().map(SymptomDTO::getSymptomId).collect(Collectors.toSet()));
        }
        return riskAlgorithm.getRiskLevelInAssessmentDbm(riskAlgorithmDto);
    }

    /**
     * Constructs a BpLog from assessmentDTO.
     *
     * @param assessmentDTO - AssessmentDTO
     * @param riskLevel     - risk level
     * @return BpLog - entity
     */
    public BpLog constructBpLog(AssessmentDTO assessmentDTO, String riskLevel) {
        Logger.logInfo("In AssessmentServiceImpl, constructing bp log information");
        BpLog bpLog = assessmentDTO.getBpLog();
        bpLog.setCvdRiskScore(assessmentDTO.getCvdRiskScore());
        bpLog.setCvdRiskLevel(assessmentDTO.getCvdRiskLevel());
        bpLog.setIsRegularSmoker(assessmentDTO.getIsRegularSmoker());
        bpLog.setType(Constants.ASSESSMENT);
        bpLog.setPatientTrackId(assessmentDTO.getPatientTrackId());
        bpLog.setRiskLevel(riskLevel);
        bpLog.setLatest(Constants.BOOLEAN_TRUE);
        bpLog.setBpTakenOn(Objects.isNull(bpLog.getBpTakenOn()) ? new Date() : bpLog.getBpTakenOn());
        if (!Objects.isNull(assessmentDTO.getUnitMeasurement())) {
            bpLog.setUnitMeasurement(assessmentDTO.getUnitMeasurement());
        }
        return bpLog;
    }

    /**
     * Constructs Glucose log from assessmentDTO.
     *
     * @param assessmentDto - AssessmentDTO
     * @return GlucoseLog - entity
     */
    public GlucoseLog constructGlucoseLog(AssessmentDTO assessmentDto) {
        Logger.logInfo("In AssessmentServiceImpl, creating glucose log information");
        GlucoseLog glucoseLog = assessmentDto.getGlucoseLog();
        glucoseLog.setPatientTrackId(assessmentDto.getPatientTrackId());
        glucoseLog.setType(Constants.ASSESSMENT);
        glucoseLog.setLatest(Constants.BOOLEAN_TRUE);
        return glucoseLog;
    }

    /**
     * Creates a red risk notification for a patient.
     *
     * @param patientTracker - entity
     * @param bpLogId        - bpLog id
     * @param glucoseLogId   - glucoseLog id
     * @return RedRiskNotification - entity
     */
    public RedRiskNotification createRedRiskNotification(PatientTracker patientTracker, Long bpLogId, Long glucoseLogId,
        Long assessmentLogId) {
        Logger.logInfo("In AssessmentServiceImpl, creating red risk notification information");
        RedRiskNotification redRiskNotification = new RedRiskNotification();
        redRiskNotification.setPatientTrackId(patientTracker.getId());
        redRiskNotification.setBpLogId(bpLogId);
        redRiskNotification.setGlucoseLogId(glucoseLogId);
        redRiskNotification.setTenantId(patientTracker.getTenantId());
        redRiskNotification.setAssessmentLogId(assessmentLogId);
        redRiskNotification.setStatus(Constants.NEW);
        return redRiskNotificationRepository.save(redRiskNotification);

    }

    /**
     * Create a patient symptoms.
     *
     * @param symptomDtos      - set of SymptomDTO
     * @param bpLogId          - bpLog id
     * @param glucoseLogId     - glucoseLog id
     * @param patientTrackerId - patientTracker id
     */
    public List<PatientSymptom> createPatientSymptoms(List<SymptomDTO> symptomDtos, Long bpLogId, Long glucoseLogId,
        Long patientTrackerId, Long assessmentLogId) {
        Logger.logInfo("In AssessmentServiceImpl, creating patient symptoms information");
        List<PatientSymptom> patientSymptomList = new ArrayList<>();

        for (SymptomDTO symptom : symptomDtos) {
            PatientSymptom patientSymptom = new PatientSymptom();
            if (Constants.HYPERTENSION.equals(symptom.getType())) {
                patientSymptom.setBpLogId(bpLogId);
            }
            if (Constants.DIABETES.equals(symptom.getType()) && !Objects.isNull(glucoseLogId)) {
                patientSymptom.setGlucoseLogId(glucoseLogId);
            }
            if (Constants.OTHER.equals(symptom.getName())) {
                patientSymptom.setBpLogId(bpLogId);
                if (!Objects.isNull(glucoseLogId)) {
                    patientSymptom.setGlucoseLogId(glucoseLogId);
                }
            }
            patientSymptom.setType(symptom.getType());
            patientSymptom.setName(symptom.getName());
            patientSymptom.setSymptomId(symptom.getSymptomId());
            patientSymptom.setOtherSymptom(symptom.getOtherSymptom());
            patientSymptom.setPatientTrackId(patientTrackerId);
            patientSymptom.setAssessmentLogId(assessmentLogId);
            patientSymptomList.add(patientSymptom);
        }
        return patientSymptomService.addPatientSymptoms(patientSymptomList);
    }

    /**
     * Creates the patient compliances.
     *
     * @param compliances     - set of complainces dto
     * @param bpLogId         - bp log id
     * @param patientTrackId  - patient track id
     * @param assessmentLogId - assessment log id
     */
    public List<PatientMedicalCompliance> createPatientCompliances(List<ComplianceDTO> compliances, Long bpLogId,
        Long patientTrackId, Long assessmentLogId) {
        Logger.logInfo("In AssessmentServiceImpl, creating patient complainces information");
        List<PatientMedicalCompliance> patientMedicalCompliances = new ArrayList<>();
        for (ComplianceDTO compliance : compliances) {
            PatientMedicalCompliance patientMedicalCompliance = new PatientMedicalCompliance();
            patientMedicalCompliance.setBpLogId(bpLogId);
            patientMedicalCompliance.setComplianceId(compliance.getComplianceId());
            patientMedicalCompliance.setPatientTrackId(patientTrackId);
            patientMedicalCompliance.setName(compliance.getName());
            patientMedicalCompliance.setAssessmentLogId(assessmentLogId);
            patientMedicalCompliance.setOtherCompliance(compliance.getOtherCompliance());
            patientMedicalCompliances.add(patientMedicalCompliance);
        }
        return patientMedicalComplianceService.addPatientMedicalCompliance(patientMedicalCompliances);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public BpLog createAssessmentBpLog(BpLog bpLog) {
        Logger.logInfo("In AssessmentServiceImpl, creating assessment bp log information");
        validateBpLog(bpLog);
        BpLog existingBpLog = bpLogService.findFirstByPatientTrackIdAndIsDeletedOrderByBpTakenOnDesc(
            bpLog.getPatientTrackId(), Constants.BOOLEAN_FALSE);

        bpLog.setType(Constants.ASSESSMENT);
        if (!Objects.isNull(bpLog.getBpTakenOn()) && bpLog.getBpTakenOn().before(new Date())) {
            bpLog.setOldRecord(Constants.BOOLEAN_TRUE);
        }
        if (!Objects.isNull(existingBpLog) && !Objects.isNull(existingBpLog.getBpTakenOn())
            && !Objects.isNull(bpLog.getBpTakenOn()) && bpLog.getBpTakenOn().before(existingBpLog.getBpTakenOn())) {
            bpLog.setLatest(Constants.BOOLEAN_FALSE);
            bpLogService.addBpLog(bpLog, Constants.BOOLEAN_FALSE);
            patientAssessmentRepository.save(new PatientAssessment(bpLog.getId(), null, Constants.MEDICAL_REVIEW,
                    bpLog.getTenantId(), bpLog.getPatientTrackId()));
        } else {
            PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(bpLog.getPatientTrackId());
            String riskLevel = Constants.EMPTY;
            if (Constants.ENROLLED.equals(patientTracker.getPatientStatus()) && patientTracker.isInitialReview()
                && !patientTracker.isRedRiskPatient()) {
                AssessmentDTO assessmentDto = new AssessmentDTO();
                assessmentDto.setPatientTrackId(bpLog.getPatientTrackId());
                assessmentDto.setBpLog(bpLog);
                riskLevel = calculateRiskLevel(assessmentDto, patientTracker);
                bpLog.setLatest(Constants.BOOLEAN_TRUE);
            }

            bpLog.setRiskLevel(RED_RISK_LEVEL_LIST.contains(riskLevel) ? Constants.MODERATE : riskLevel);
            bpLog = bpLogService.addBpLog(bpLog, Constants.BOOLEAN_TRUE);
            if (Constants.HIGH.equals(riskLevel)) {
                addRedRiskNotification(patientTracker, Objects.nonNull(existingBpLog) ? existingBpLog.getId() : null,
                        null, null);
            }
        }
        return bpLog;
    }

    /**
     * Validates BpLog information.
     *
     * @param bpLog - entity
     */
    private void validateBpLog(BpLog bpLog) {
        Logger.logInfo("In AssessmentServiceImpl, validating bp log information");
        if (Objects.isNull(bpLog)) {
            throw new BadRequestException(1000);
        }

        if (Objects.isNull(bpLog.getAvgDiastolic()) || Objects.isNull(bpLog.getAvgSystolic())
            || Objects.isNull(bpLog.getIsRegularSmoker())) {
            throw new DataNotAcceptableException(8002);
        }

        if (Objects.isNull(bpLog.getPatientTrackId())) {
            throw new DataNotFoundException(1252);
        }
    }

    /**
     * To add red risk notification.
     *
     * @param patientTracker  - entity
     * @param bpLogId         - bp log id
     * @param glucoseId       - glucose id
     * @param assessmentLogId - assessment log id
     */
    public void addRedRiskNotification(PatientTracker patientTracker, Long bpLogId, Long glucoseId,
        Long assessmentLogId) {
        Logger.logInfo("In AssessmentServiceImpl, adding red risk notification information");
        patientTracker.setRedRiskPatient(Constants.BOOLEAN_TRUE);

        RedRiskNotification notification = createRedRiskNotification(patientTracker, bpLogId, glucoseId,
            assessmentLogId);
        List<UserResponseDTO> users = userApiInterface.getUsersByRoleName(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), Constants.ROLE_RED_RISK_USER).getBody();
        List<SmsDTO> smsDtos = new ArrayList<>();
        if(Objects.nonNull(users) &&  users.isEmpty()) {
            users.stream().forEach(user->{
                if(user.getTenantId() == UserSelectedTenantContextHolder.get()) {
                    smsDtos.add(new SmsDTO(user.getCountryCode() + user.getPhoneNumber(), user.getUsername(),
                            notification.getTenantId(), patientTracker.getPatientId(), notification.getId()));
                }
            });
        }
        notificationApiInterface.saveOutBoundSms(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
            smsDtos);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public GlucoseLog createAssessmentGlucoseLog(GlucoseLog glucoseLog) {
        Logger.logInfo("In AssessmentServiceImpl, creating assessment glucose log information");
        if (Objects.isNull(glucoseLog)) {
            throw new DataNotFoundException(1000);
        }
        GlucoseLog existingGlucoseLog = glucoseLogService.findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(
            glucoseLog.getPatientTrackId(), Constants.BOOLEAN_FALSE);

        glucoseLog.setType(Constants.ASSESSMENT);
        if (!Objects.isNull(glucoseLog.getBgTakenOn()) && glucoseLog.getBgTakenOn().before(new Date())) {
            glucoseLog.setOldRecord(Constants.BOOLEAN_TRUE);
        }
        if (!Objects.isNull(existingGlucoseLog) && !Objects.isNull(glucoseLog.getBgTakenOn())
            && !Objects.isNull(existingGlucoseLog.getBgTakenOn())
            && glucoseLog.getBgTakenOn().after(existingGlucoseLog.getBgTakenOn())) {
            glucoseLog.setType(Constants.ASSESSMENT);
            glucoseLog = glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_FALSE);
            patientAssessmentRepository.save(new PatientAssessment(null, glucoseLog.getId(), Constants.MEDICAL_REVIEW,
                    glucoseLog.getTenantId(), glucoseLog.getPatientTrackId()));
        } else {
            PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(glucoseLog.getPatientTrackId());
            String riskLevel = Constants.EMPTY;
            if (Constants.ENROLLED.equals(patientTracker.getPatientStatus()) && patientTracker.isInitialReview()
                && !patientTracker.isRedRiskPatient()) {
                AssessmentDTO assessmentDto = new AssessmentDTO();
                assessmentDto.setPatientTrackId(glucoseLog.getPatientTrackId());
                assessmentDto.setGlucoseLog(glucoseLog);
                riskLevel = calculateRiskLevel(assessmentDto, patientTracker);
            }
            glucoseLog = glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_TRUE);
            if (riskLevel.equals(Constants.HIGH)) {
                addRedRiskNotification(patientTracker, null, glucoseLog.getId(), null);
            }
        }
        return glucoseLog;
    }

    @Override
    public void clearApiPermissions() {
        Logger.logInfo("In AssessmentServiceImpl, clearing api permission");
        authenticationFilter.apiPermissionMap.clear();
    }
}
