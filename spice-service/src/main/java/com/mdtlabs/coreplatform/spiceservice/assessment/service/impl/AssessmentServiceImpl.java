package com.mdtlabs.coreplatform.spiceservice.assessment.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.mdtlabs.coreplatform.AuthenticationFilter;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.BpLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ComplianceDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RiskAlgorithmDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SymptomDTO;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.User;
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
import com.mdtlabs.coreplatform.spiceservice.ApiInterface;
import com.mdtlabs.coreplatform.spiceservice.NotificationApiInterface;
import com.mdtlabs.coreplatform.spiceservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceservice.assessment.repository.PatientAssessmentRepository;
import com.mdtlabs.coreplatform.spiceservice.assessment.service.AssessmentService;
import com.mdtlabs.coreplatform.spiceservice.bplog.repository.BpLogRepository;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.common.RedRiskService;
import com.mdtlabs.coreplatform.spiceservice.common.RiskAlgorithm;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.CustomizedModulesService;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.repository.GlucoseLogRepository;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.service.PatientMedicalComplianceService;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;

/**
 * This class implements the AssessmentService interface and contains actual
 * business logic to perform operations on assessment entity.
 *
 * @author Karthick Murugesan
 */
@Service
@Validated
public class AssessmentServiceImpl implements AssessmentService {

    @Autowired
    private BpLogService bpLogService;

    @Autowired
    private GlucoseLogService glucoseLogService;

    @Autowired
    private PatientTrackerService patientTrackerService;

    @Autowired
    private PatientSymptomService patientSymptomService;

    @Autowired
    private PatientMedicalComplianceService patientMedicalComplianceService;

    @Autowired
    private PatientTreatmentPlanService patientTreatmentPlanService;

    @Autowired
    private MentalHealthService mentalHealthService;

    @Autowired
    private CustomizedModulesService customizedModulesService;

    @Autowired
    private PatientAssessmentRepository patientAssessmentRepository;

    @Autowired
    private BpLogRepository bpLogRepository;

    @Autowired
    private GlucoseLogRepository glucoseLogRepository;

    @Autowired
    private NotificationApiInterface apiInterface;

    @Autowired
    private UserApiInterface userApiInterface;

    @Autowired
    private ApiInterface adminApiInterface;

    @Autowired
    private AuthenticationFilter authenticationFilter;

    private ModelMapper mapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    public AssessmentResponseDTO createAssessment(AssessmentDTO assessmentDto) {
        AssessmentResponseDTO response = new AssessmentResponseDTO();
        if (Objects.isNull(assessmentDto)) {
            throw new BadRequestException(1000);
        } else {
            if (UnitConstants.IMPERIAL == assessmentDto.getUnitMeasurement()) {
                bpLogService.convertBpLogUnits(assessmentDto.getBpLog(), UnitConstants.METRIC);
            }
            PatientTracker patientTracker = new PatientTracker();
            if (Objects.isNull(assessmentDto.getPatientTrackId())) {
                patientTracker = constructPatientTracker(patientTracker, assessmentDto);
                patientTracker = patientTrackerService.addOrUpdatePatientTracker(patientTracker);
            } else {
                patientTracker = patientTrackerService.getPatientTrackerById(assessmentDto.getPatientTrackId());
            }

            Site site = adminApiInterface.getSiteById(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                    patientTracker.getSiteId());

            String riskLevel = "";
            String riskMessage = "";

            if (!Objects.isNull(patientTracker.getPatientStatus())
                    && patientTracker.getPatientStatus().equals(Constants.ENROLLED) && patientTracker.isInitialReview()
                    && !patientTracker.isRedRiskPatient()) {
                patientTracker.setRedRiskPatient(Constants.BOOLEAN_FALSE);
                riskLevel = calculateRiskLevel(assessmentDto, patientTracker);
                riskLevel = RedRiskService.convertRiskLevelToBpRiskLevel(riskLevel);
                riskMessage = RedRiskService.calculateRiskMessage(riskLevel);
            }
            patientTracker.setRiskLevel(riskLevel);

            BpLog bpLog = constructBpLog(assessmentDto, riskLevel);
            bpLog = bpLogService.addBpLog(bpLog, Constants.BOOLEAN_FALSE);
            response.setBpLog(new BpLogDTO(bpLog.getAvgSystolic(), bpLog.getAvgDiastolic(), bpLog.getBmi(),
                    bpLog.getCvdRiskLevel(), bpLog.getCvdRiskScore()));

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

            Long assessmentLogId = patientAssessmentRepository.save(new PatientAssessment(bpLog.getId(), glucoseId,
                    assessmentDto.getTenantId(), assessmentDto.getPatientTrackId())).getId();

            if (Constants.HIGH.equals(riskLevel)) {
                addRedRiskNotification(patientTracker, assessmentDto.getBpLog().getId(), glucoseId, assessmentLogId);
            }

            if (!Objects.isNull(assessmentDto.getPhq4())) {
                MentalHealth mentalHealth = mapper.map(assessmentDto.getPhq4(), new TypeToken<MentalHealth>() {
                }.getType());
                mentalHealthService.setPhq4Score(mentalHealth);
                mentalHealth.setPatientTrackId(assessmentDto.getPatientTrackId());
                patientTracker.setPhq4RiskLevel(mentalHealth.getPhq4RiskLevel());
                patientTracker.setPhq4Score(mentalHealth.getPhq4Score());
                patientTracker.setPhq4FirstScore(mentalHealth.getPhq4FirstScore());
                patientTracker.setPhq4SecondScore(mentalHealth.getPhq4SecondScore());
                mentalHealth = mentalHealthService.createMentalHealth(mentalHealth, patientTracker);
                response.setPhq4(new MentalHealthDTO(mentalHealth.getPhq4RiskLevel(), mentalHealth.getPhq4Score()));
            }

            if (!Objects.isNull(assessmentDto.getSymptoms()) && !assessmentDto.getSymptoms().isEmpty()) {
                List<PatientSymptom> patientSymptoms = createPatientSymptoms(assessmentDto.getSymptoms(), bpLog.getId(),
                        glucoseId, assessmentDto.getPatientTrackId(), assessmentLogId);
                response.setSymptoms(patientSymptoms);

            }
            if (!Objects.isNull(assessmentDto.getCompliances()) && !assessmentDto.getCompliances().isEmpty()) {
                List<PatientMedicalCompliance> patientMedicalCompliances = createPatientCompliances(
                        assessmentDto.getCompliances(), bpLog.getId(), assessmentDto.getPatientTrackId(),
                        assessmentLogId);
                response.setMedicalCompliance(patientMedicalCompliances);
            }

            PatientDetailDTO patientDetails = new PatientDetailDTO();
            patientDetails.setFirstName(patientTracker.getFirstName());
            patientDetails.setId(patientTracker.getId());
            patientDetails.setGender(patientTracker.getGender());
            patientDetails.setAge(patientTracker.getAge());
            patientDetails.setLastName(patientTracker.getLastName());
            patientDetails.setNationalId(patientTracker.getNationalId());
            patientDetails.setPatientStatus(patientTracker.getPatientStatus());
            patientDetails.setProgramId(patientTracker.getProgramId());
            patientDetails.setSiteName(site.getName());
            response.setRiskLevel(riskLevel);
            response.setRiskMessage(riskMessage);
            response.setPatientDetails(patientDetails);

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
                patientTracker = updateTreatmentPlan(patientTracker, assessmentDto, patientTreatmentPlan);
            }
            if (!Objects.isNull(assessmentDto.getCustomizedWorkflows())
                    && !assessmentDto.getCustomizedWorkflows().isEmpty()) {
                customizedModulesService.createCustomizedModules(assessmentDto.getCustomizedWorkflows(),
                        Constants.WORKFLOW_ASSESSMENT, patientTracker.getId());
            }
            patientTrackerService.addOrUpdatePatientTracker(patientTracker);
            response.setConfirmDiagnosis(patientTracker.getConfirmDiagnosis());
        }

        return response;

    }

    /**
     * Updates the treatment plan for patient
     * 
     * @param patientTracker
     * @param assessmentDto
     * @param patientTreatmentPlan
     * @return patientTracker entity
     */
    private PatientTracker updateTreatmentPlan(PatientTracker patientTracker, AssessmentDTO assessmentDto,
            PatientTreatmentPlan patientTreatmentPlan) {
        Date nextBPAssessmentDate = patientTreatmentPlanService
                .getTreatmentPlanFollowupDate(patientTreatmentPlan.getBpCheckFrequency(), Constants.DEFAULT);
        patientTracker.setNextBpAssessmentDate(nextBPAssessmentDate);
        if (!Objects.isNull(assessmentDto.getGlucoseLog())) {
            Date nextBGAssessmentDate = patientTreatmentPlanService
                    .getTreatmentPlanFollowupDate(patientTreatmentPlan.getBgCheckFrequency(), Constants.DEFAULT);
            // Note: There is no next bg assessment date for frequency name -
            // pysician
            // approval pending status
            if (!Objects.isNull(nextBGAssessmentDate)) {
                patientTracker.setNextBgAssessmentDate(nextBGAssessmentDate);
            }

        }
        return patientTracker;
    }

    /**
     * To construct the Bp and glucose valuse in patient tracker
     *
     * @param patientTracker PatientTracker entity
     * @param assessmentDto  AssessmentDTO Entity
     */
    public PatientTracker constructPatientTracker(PatientTracker patientTracker, AssessmentDTO assessmentDto) {
        if (!Objects.isNull(assessmentDto.getBpLog())) {
            BpLog bpLog = assessmentDto.getBpLog();
            if (!Objects.isNull(bpLog.getUnitMeasurement())
                    && bpLog.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
                bpLog = bpLogService.convertBpLogUnits(bpLog, UnitConstants.METRIC);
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
     * Caluculate the risk level of the patient
     *
     * @param assessment     AssessmentDTO DTO
     * @param patientTracker PatientTracker entity
     * @return String risklevel
     */
    public String calculateRiskLevel(AssessmentDTO assessment, PatientTracker patientTracker) {
        RiskAlgorithmDTO riskAlgorithm = new RiskAlgorithmDTO();
        riskAlgorithm.setPatientTrackId(assessment.getPatientTrackId());
        if (!Objects.isNull(assessment.getGlucoseLog())) {
            riskAlgorithm.setGlucoseType(assessment.getGlucoseLog().getGlucoseType());
            riskAlgorithm.setGlucoseValue(assessment.getGlucoseLog().getGlucoseValue());
        }
        if (!Objects.isNull(assessment.getBpLog())) {
            riskAlgorithm.setAvgDiastolic(assessment.getBpLog().getAvgDiastolic());
            riskAlgorithm.setAvgSystolic(assessment.getBpLog().getAvgSystolic());
        }
        riskAlgorithm.setIsPregnant(patientTracker.getIsPregnant());
        riskAlgorithm.setRiskLevel(patientTracker.getRiskLevel());
        if (!Objects.isNull(assessment.getSymptoms())) {
            riskAlgorithm.setSymptoms(assessment.getSymptoms().stream().map(symptom -> symptom.getSymptomId())
                    .collect(Collectors.toSet()));
        }
        return RiskAlgorithm.getRiskLevelInAssessmentDbm(riskAlgorithm);
        // riskLevel = RedRiskService.convertRiskLevelToBPRiskLevel(riskLevel);
        // riskMessage = RedRiskService.calculateRiskMessage(riskLevel);
    }

    /**
     * Constructs a BpLog from assessmentDTO
     * 
     * @param assessmentDto AssessmentDTO
     * @param riskLevel     string
     * @return BpLog
     */
    public BpLog constructBpLog(AssessmentDTO assessmentDTO, String riskLevel) {
        BpLog bpLog = assessmentDTO.getBpLog();
        bpLog.setCvdRiskScore(assessmentDTO.getCvdRiskScore());
        bpLog.setCvdRiskLevel(assessmentDTO.getCvdRiskLevel());
        bpLog.setRegularSmoker(assessmentDTO.getIsRegularSmoker());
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
     * Constructs Glucose log from assessmentDTO
     * 
     * @param assessmentDto AssessmentDTO
     * @return GlucoseLog a GlucoseLog entity
     */
    public GlucoseLog constructGlucoseLog(AssessmentDTO assessmentDto) {
        GlucoseLog glucoseLog = assessmentDto.getGlucoseLog();
        glucoseLog.setPatientTrackId(assessmentDto.getPatientTrackId());
        glucoseLog.setType(Constants.ASSESSMENT);
        glucoseLog.setLatest(Constants.BOOLEAN_TRUE);
        return glucoseLog;
    }

    /**
     * Creates a red risk notification for a patient
     *
     * @param patientTracker PatientTracker entity
     * @param bpLogId        bpLog id
     * @param glucoseLogId   glucoseLog id
     * @return
     */
    public RedRiskNotification createRedRiskNotification(PatientTracker patientTracker, Long bpLogId, Long glucoseLogId,
            Long assessmentLogId) {
        RedRiskNotification redRiskNotification = new RedRiskNotification();
        redRiskNotification.setPatientTrackId(patientTracker.getId());
        redRiskNotification.setBpLogId(bpLogId);
        redRiskNotification.setGlucoseLogId(glucoseLogId);
        redRiskNotification.setTenantId(patientTracker.getTenantId());
        redRiskNotification.setAssessmentLogId(assessmentLogId);
        redRiskNotification.setStatus(Constants.NEW);
        return RedRiskService.createRedRiskNotification(redRiskNotification);

    }

    /**
     * Create a patient symptoms
     *
     * @param symptomDtos      set of SymptomDTO
     * @param bpLogId          bpLog id
     * @param glucoseLogId     glucoseLog id
     * @param patientTrackerId patientTracker id
     */
    public List<PatientSymptom> createPatientSymptoms(Set<SymptomDTO> symptomDtos, Long bpLogId, Long glucoseLogId,
            Long patientTrackerId, Long assessmentLogId) {
        List<PatientSymptom> patientSymptomList = new ArrayList<>();

        for (SymptomDTO symptom : symptomDtos) {
            PatientSymptom patientSymptom = new PatientSymptom();
            if (Constants.HYPERTENSION.equals(symptom.getType())) {
                patientSymptom.setBpLogId(bpLogId);
            }
            if (Constants.DIABETES.equals(symptom.getType()) && !Objects.isNull(glucoseLogId)) {
                patientSymptom.setGlucoseLogId(glucoseLogId);
            }
            if (Constants.OTHER.equals(symptom.getType())) {
                patientSymptom.setBpLogId(bpLogId);
                if (!Objects.isNull(glucoseLogId)) {
                    patientSymptom.setGlucoseLogId(glucoseLogId);
                }
            }
            patientSymptom.setType(symptom.getType());
            patientSymptom.setName(symptom.getName());
            patientSymptom.setSymptomId(symptom.getSymptomId());
            patientSymptom.setPatientTrackerId(patientTrackerId);
            patientSymptom.setAssessmentLogId(assessmentLogId);
            patientSymptomList.add(patientSymptom);
        }
        return patientSymptomService.addPatientSymptoms(patientSymptomList);
    }

    /**
     * Creates the patient compliances
     *
     * @param compliances
     * @param bpLogId
     * @param patientTrackId
     */
    public List<PatientMedicalCompliance> createPatientCompliances(Set<ComplianceDTO> compliances, Long bpLogId,
            Long patientTrackId, Long assessmentLogId) {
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
    public BpLog createAssessmentBpLog(BpLog bpLog) {

        if (Objects.isNull(bpLog)) {
            throw new BadRequestException(1000);
        }

        if (Objects.isNull(bpLog.getAvgDiastolic()) || Objects.isNull(bpLog.getAvgSystolic())
                || Objects.isNull(bpLog.isRegularSmoker())) {
            throw new DataNotAcceptableException(8002);
        }

        if (Objects.isNull(bpLog.getPatientTrackId())) {
            throw new DataNotFoundException(4004);
        }

        BpLog existingBpLog = bpLogRepository.findFirstByPatientTrackIdAndIsDeletedOrderByBpTakenOnDesc(
                bpLog.getPatientTrackId(), Constants.BOOLEAN_FALSE);
        
        bpLog.setType(Constants.ASSESSMENT);
        if (!Objects.isNull(bpLog.getBpTakenOn()) && bpLog.getBpTakenOn().before(new Date())) {
            bpLog.setOldRecord(Constants.BOOLEAN_TRUE);
        }
        if (!Objects.isNull(existingBpLog) && !Objects.isNull(existingBpLog.getBpTakenOn())
                && !Objects.isNull(bpLog.getBpTakenOn()) && bpLog.getBpTakenOn().before(existingBpLog.getBpTakenOn())) {
            bpLog.setLatest(Constants.BOOLEAN_FALSE);
            bpLogService.addBpLog(bpLog, Constants.BOOLEAN_FALSE);
        } else {
            PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(bpLog.getPatientTrackId());
            String riskLevel = "";
            if (Constants.ENROLLED.equals(patientTracker.getPatientStatus()) && patientTracker.isInitialReview()
                    && !patientTracker.isRedRiskPatient()) {
                AssessmentDTO assessmentDTO = new AssessmentDTO();
                assessmentDTO.setPatientTrackId(bpLog.getPatientTrackId());
                assessmentDTO.setBpLog(bpLog);
                riskLevel = calculateRiskLevel(assessmentDTO, patientTracker);
                bpLog.setLatest(Constants.BOOLEAN_TRUE);
            }
            bpLog.setRiskLevel(RedRiskService.convertRiskLevelToBpRiskLevel(riskLevel));
            bpLog = bpLogService.addBpLog(bpLog, Constants.BOOLEAN_TRUE);
            if (Constants.HIGH.equals(riskLevel)) {
                addRedRiskNotification(patientTracker, existingBpLog.getId(), null, null);
            }
        }
        return bpLog;
    }

    /**
     * To add red risk notification
     * 
     * @param patientTracker
     * @param bpLogId
     * @param glucoseId
     * @param assessmentLogId
     */
    public void addRedRiskNotification(PatientTracker patientTracker, Long bpLogId, Long glucoseId,
            Long assessmentLogId) {
        patientTracker.setRedRiskPatient(Constants.BOOLEAN_TRUE);

        RedRiskNotification notification = createRedRiskNotification(patientTracker, bpLogId, glucoseId,
                assessmentLogId);
        List<UserDTO> users = userApiInterface.getUsersByRoleName(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), Constants.ROLE_RED_RISK_USER).getBody();
        List<SmsDTO> smsDtos = new ArrayList<>();
        for (UserDTO user : users) {

            smsDtos.add(new SmsDTO(user.getCountryCode() + user.getPhonenumber(), user.getUsername(), notification.getTenantId(), patientTracker.getPatientId(), notification.getId()));
        }

        apiInterface.saveOutBoundSms(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), smsDtos);
    }

    /**
     * {@inheritDoc}
     */
    public GlucoseLog createAssessmentGlucoseLog(GlucoseLog glucoseLog) {
        if (Objects.isNull(glucoseLog)) {
            throw new DataNotFoundException(1000);
        }

        GlucoseLog existingGlucoseLog = glucoseLogRepository.findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(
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
        } else {
            PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(glucoseLog.getPatientTrackId());
            String riskLevel = "";
            if (Constants.ENROLLED.equals(patientTracker.getPatientStatus()) && patientTracker.isInitialReview()
                    && !patientTracker.isRedRiskPatient()) {
                AssessmentDTO assessmentDTO = new AssessmentDTO();
                assessmentDTO.setPatientTrackId(glucoseLog.getPatientTrackId());
                assessmentDTO.setGlucoseLog(glucoseLog);
                riskLevel = calculateRiskLevel(assessmentDTO, patientTracker);
            }
            glucoseLog.setRiskLevel(RedRiskService.convertRiskLevelToBpRiskLevel(riskLevel));
//          glucoseLog.setRedRiskPatient(Constants.BOOLEAN_TRUE);
            glucoseLog = glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_TRUE);
            if (riskLevel.equals(Constants.HIGH)) {
                addRedRiskNotification(patientTracker, null, glucoseLog.getId(), null);
            }
        }
        return glucoseLog;
    }

    @Override
    public void clearApiPermissions() {
        authenticationFilter.apiPermissionMap.clear();
    }
}
