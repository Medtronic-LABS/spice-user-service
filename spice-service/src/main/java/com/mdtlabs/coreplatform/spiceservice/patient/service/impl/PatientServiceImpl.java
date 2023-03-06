package com.mdtlabs.coreplatform.spiceservice.patient.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.sql.DataSource;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.BpLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.DiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LifestyleDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MentalHealthDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientGetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTrackerDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PregnancyDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriberDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RedRiskDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserListDTO;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.SMSTemplate;
import com.mdtlabs.coreplatform.common.model.entity.SMSTemplateValues;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.CustomizedModule;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.Lifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientAssessment;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComorbidity;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComplication;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientCurrentMedication;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalReview;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientPregnancyDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTransfer;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;
import com.mdtlabs.coreplatform.common.model.entity.spice.RedRiskNotification;
import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.ConversionUtil;
import com.mdtlabs.coreplatform.common.util.StringUtil;
import com.mdtlabs.coreplatform.common.util.spice.SpiceUtil;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.NotificationApiInterface;
import com.mdtlabs.coreplatform.spiceservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceservice.assessment.repository.PatientAssessmentRepository;
import com.mdtlabs.coreplatform.spiceservice.bplog.repository.BpLogRepository;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.common.RedRiskService;
import com.mdtlabs.coreplatform.spiceservice.common.mapper.PatientMapper;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientComorbidityRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientComplicationRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientCurrentMedicationRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientDiagnosisRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.common.repository.RedRiskNotificationRepository;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.repository.CustomizedModuleRepository;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.CustomizedModulesService;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.repository.GlucoseLogRepository;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.medicalreview.repository.MedicalReviewRepository;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.repository.MentalHealthRepository;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.metadata.service.LifestyleService;
import com.mdtlabs.coreplatform.spiceservice.patient.repository.PatientPregnancyDetailsRepository;
import com.mdtlabs.coreplatform.spiceservice.patient.repository.PatientRepository;
import com.mdtlabs.coreplatform.spiceservice.patient.service.PatientService;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestRepository;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestResultRepository;
import com.mdtlabs.coreplatform.spiceservice.patientmedicalcompliance.repository.PatientMedicalComplianceRepository;
import com.mdtlabs.coreplatform.spiceservice.patientnutritionlifestyle.repository.PatientNutritionLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.repository.PatientSymptomRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttransfer.repository.PatientTransferRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.repository.PatientTreatmentPlanRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.repository.PatientVisitRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionHistoryRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionRepository;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.service.ScreeningLogService;

/**
 * <p>
 * This is the class that implements PatientService class and contains the
 * actual business logic for Patient Entity.
 * </p>
 *
 * @author Niraimathi S created on Feb 7, 2023
 */
@Service
public class PatientServiceImpl extends GenericServiceImpl<Patient> implements PatientService {
    
    @Autowired
    private AdminApiInterface adminApiInterface;
    
    @Autowired
    private BpLogService bpLogService;

    @Autowired
	private BpLogRepository bpLogRepository;
    
    @Autowired
    private CustomizedModulesService customizedModulesService;

    @Autowired
	private CustomizedModuleRepository customizedModuleRepository;

    @Autowired
    private DataSource dataSource;
    
    @Autowired
    private GlucoseLogService glucoseLogService;

    @Autowired
	private GlucoseLogRepository glucoseLogRepository;
    
    @Autowired
    private LifestyleService lifeStyleService;
    
    @Autowired
    private MentalHealthService mentalHealthService;

    @Autowired
	private MentalHealthRepository mentalHealthRepository;

    @Autowired
    private MedicalReviewRepository medicalReviewRepository;

    @Autowired
    private PatientTransferRepository patientTransferRepository;
    
    @Autowired
    private NotificationApiInterface notificationApiInterface;
    
    @Autowired
    private PatientLifestyleRepository patientLifeStyleRepository;
    
    @Autowired
    private PatientMapper patientMapper;
    
    @Autowired
    private PatientPregnancyDetailsRepository pregnancyDetailsRepository;
    
    @Autowired
    private PatientRepository patientRepository;
    
    @Autowired
    private PatientTrackerService patientTrackerService;
    
    @Autowired
    private PatientTreatmentPlanService patientTreatmentPlanService;
    
    @Autowired
    private PrescriptionHistoryRepository prescriptionHistoryRepository;
    
    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
	private PatientLabTestRepository patientLabTestRepository;

	@Autowired
	private PatientLabTestResultRepository patientLabTestResultRepository;

	@Autowired
	private PatientNutritionLifestyleRepository patientNutritionLifestyleRepository;

	@Autowired
	private PatientVisitRepository patientVisitRepository;

	@Autowired
	private PatientAssessmentRepository patientAssessmentRepository;
    
	@Autowired
	private PatientComorbidityRepository patientComorbidityRepository;

	@Autowired
	private PatientComplicationRepository patientComplicationRepository;

	@Autowired
	private PatientCurrentMedicationRepository patientCurrentMedicationRepository;

	@Autowired
	private PatientDiagnosisRepository patientDiagnosisRepository;

	@Autowired
	private PatientMedicalComplianceRepository patientMedicalComplianceRepository;

	@Autowired
	private PatientSymptomRepository patientSymptomRepository;

	@Autowired
	private PatientTreatmentPlanRepository patientTreatmentPlanRepository;
    
    @Autowired
    private RedRiskService redRiskService;

    @Autowired
	private RedRiskNotificationRepository redRiskNotificationRepository;
    
    @Autowired
    private ScreeningLogService screeningLogService;
    
    @Autowired
    private UserApiInterface userApiInterface;

    private ModelMapper mapper = new ModelMapper();
    

    @Value("${app.send-enrollment-notification}")
    private boolean sendEnrollmentNotification;

    /**
     * {@inheritDoc}
     */
    @Transactional
    public EnrollmentResponseDTO createPatient(EnrollmentRequestDTO data) {
        Logger.logDebug(("Creating patient details. National Id: ").concat(data.getBioData().getNationalId()));
        PatientTracker existingPatientTracker = (!Objects.isNull(data.getPatientTrackId()))
            ? patientTrackerService.getPatientTrackerById(data.getPatientTrackId())
            : patientTrackerService.findByNationalIdIgnoreCase(data.getBioData().getNationalId());
        if (!Objects.isNull(existingPatientTracker)
            && existingPatientTracker.getPatientStatus().equals(Constants.ENROLLED)) {
            Logger.logError("Patient already Enrolled.");
            throw new DataConflictException(1202); // patient Already Enrolled
        }
        EnrollmentResponseDTO response = new EnrollmentResponseDTO();
        Patient patient = patientMapper.setPatient(data.getBioData(), data);
        // operating unit id and account id for patient tracker
        Patient enrolledPatient = patientRepository.save(patient);
        Long virtualId = updateVirtualId(enrolledPatient);
        Site site = adminApiInterface.getSiteById(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), enrolledPatient.getSiteId()).getBody();
        if (Objects.isNull(site)) {
            throw new DataNotAcceptableException(9006);
        }
        PatientTracker patientTracker = setPatientTracker(data, existingPatientTracker, enrolledPatient, 
            virtualId, site);
        setMentalHealthValues(data, patientTracker, response);
        PatientDiagnosis patientDiagnosis = setPatientDiagnosis(data, patientTracker);
        setRiskLevelForEnrollment(data, patientTracker, patientDiagnosis);
        patientTracker.setProgramId(virtualId);
        patientTracker = patientTrackerService.addOrUpdatePatientTracker(patientTracker);
        if (!Objects.isNull(data.getCustomizedWorkflows()) && !data.getCustomizedWorkflows().isEmpty()) {
            customizedModulesService.createCustomizedModules(data.getCustomizedWorkflows(),
                Constants.WORKFLOW_ENROLLMENT, patientTracker.getId());
        }
        if (sendEnrollmentNotification) {
            sendEnrollmentNotification(enrolledPatient);
        }
        constructEnrollmentResponse(data, response, enrolledPatient, virtualId, patientTracker);
        return response;
    }

    /**
     * Updates patient virtual Id.
     *
     * @param enrolledPatient - enrolled patient data.
     * @return Long - virtual Id
     */
    private Long updateVirtualId(Patient enrolledPatient) {
        Logger.logInfo("Updating virtual id for the patient id - " + enrolledPatient.getId());
        SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withFunctionName(Constants.UPDATE_VIRTUAL_ID);
        Organization organization = userApiInterface.getOrganizationByFormDataIdAndName(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), enrolledPatient.getCountryId(), Constants.COUNTRY).getBody();
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException();
        }
        SqlParameterSource in = new MapSqlParameterSource().addValue(Constants.INPUT_ID, enrolledPatient.getId())
            .addValue(Constants.INPUT_TENANT_ID, organization.getId());
        Long virtualId = jdbcCall.executeFunction(Long.class, in);
        Logger.logInfo("Virtual Id generated for the patient id " + enrolledPatient.getId() + " is " + virtualId);
        if (Constants.MINUS_ONE == virtualId) {
            enrolledPatient.setDeleted(Constants.BOOLEAN_TRUE);
            patientRepository.save(enrolledPatient);
        }
        return virtualId;
    }

    /**
     * <p>
     * To set risk level for patient tracker update during enrollment.
     * </p>
     * 
     * @param data - enrollment request data
     * @param patientTracker - patient Tracker object
     * @param patientDiagnosis - Patient Diagnosis details
     */
    private void setRiskLevelForEnrollment(EnrollmentRequestDTO data, PatientTracker patientTracker,
        PatientDiagnosis patientDiagnosis) {
        String riskLevel = null;
        if (patientTracker.isInitialReview()) {
            if (Constants.MG_DL.equals(data.getGlucoseLog().getGlucoseUnit())) {
                patientTracker
                    .setGlucoseValue(ConversionUtil.convertMgDlToMmol(data.getGlucoseLog().getGlucoseValue()));
            }
            riskLevel = redRiskService.getPatientRiskLevel(patientTracker, patientDiagnosis, new RedRiskDTO());
        }
        if (!Objects.isNull(riskLevel)) {
            patientTracker.setRiskLevel(riskLevel);
        }
    }

    /**
     * <p>
     * Sets values for the patient tracker update during enrollment.
     * </p>
     *
     * @param data - enrollment request data
     * @param existingPatientTracker - existing patient tracker details if exist.
     * @param enrolledPatient - enrolled patient details
     * @param virtualId - virtual Id
     * @return PatientTracker details
     */
    private PatientTracker setPatientTracker(EnrollmentRequestDTO data, PatientTracker existingPatientTracker,
        Patient enrolledPatient, Long virtualId, Site site) {
        PatientTracker patientTracker;
        if (!Objects.isNull(existingPatientTracker)) {
            patientTracker = patientMapper.setPatientTracker(enrolledPatient, data, existingPatientTracker, site);
            patientTracker.setIsScreening(!Objects.isNull(existingPatientTracker.getScreeningLogId()));
            patientTracker.setProgramId(virtualId);
        } else {
            patientTracker = patientMapper.setPatientTracker(enrolledPatient, data, new PatientTracker(), site);
            patientTracker.setProgramId(virtualId);
            patientTracker = patientTrackerService.addOrUpdatePatientTracker(patientTracker);
        }
        return patientTracker;
    }

    /**
     * <p>
     * Constructs enrollment response data.
     * </p>
     *
     * @param data - enrollment request data
     * @param response - enrollment response data
     * @param enrolledPatient - enrolled patient details
     * @param virtualId - patient virtual Id
     * @param patientTracker - patientTracker details
     * @param bpLog - BPLog details
     * @param glucoseLog - GlucoseLog details
     */
    private void constructEnrollmentResponse(EnrollmentRequestDTO data, EnrollmentResponseDTO response,
        Patient enrolledPatient, Long virtualId, PatientTracker patientTracker) {
        GlucoseLog glucoseLog = addGlucoseLog(data, patientTracker);
        List<Map<String, String>> treatmentPlanDurations = patientTreatmentPlanService
            .createProvisionalTreatmentPlan(patientTracker, data.getCvdRiskLevel(), enrolledPatient.getTenantId());
        response.setTreatmentPlan(treatmentPlanDurations);
        if (!Objects.isNull(glucoseLog)) {
            response.setGlucoseLog(new GlucoseLogDTO(glucoseLog.getGlucoseType(), glucoseLog.getGlucoseValue(),
                glucoseLog.getGlucoseUnit()));
        }
        BpLog bpLog = addBpLog(data, patientTracker);
        Long glucoseId = Objects.isNull(glucoseLog) ? null : glucoseLog.getId();
        patientAssessmentRepository.save(new PatientAssessment(bpLog.getId(),
            glucoseId, Constants.ENROLLMENT, data.getTenantId(), patientTracker.getId()));
        response.setBpLog(new BpLogDTO(bpLog.getAvgSystolic(), bpLog.getAvgDiastolic(), bpLog.getBmi(),
            bpLog.getCvdRiskLevel(), bpLog.getCvdRiskScore()));
        response.setConfirmDiagnosis(patientTracker.getConfirmDiagnosis());
        response.setIsConfirmDiagnosis(patientTracker.getIsConfirmDiagnosis());
        response.setProvisionalDiagnosis(patientTracker.getProvisionalDiagnosis());
        response.setEnrollment(constructEnrollmentData(enrolledPatient, virtualId));
    }

    /**
     * <p>
     * This method adds the glucoselog value for a patient.
     * </p>
     *
     * @param data - Enrollment request Data
     * @param patientTracker - patient tracker details.
     */
    private GlucoseLog addGlucoseLog(EnrollmentRequestDTO data, PatientTracker patientTracker) {
        GlucoseLog glucoseLog = null;
        if (!Objects.isNull(data.getGlucoseLog())
                && (!Objects.isNull(data.getGlucoseLog().getGlucoseValue())
                || !Objects.isNull(data.getGlucoseLog().getHba1c()))) {
            glucoseLog = patientMapper.setGlucoseLog(data);
            if (!Objects.isNull(glucoseLog)) {
                glucoseLog.setPatientTrackId(patientTracker.getId());
                glucoseLog = glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_FALSE);
            }
        }
        return glucoseLog;
    }

    /**
     * <p>
     * Adds BPLog data for a patient.
     * </p>
     *
     * @param data - enrollment request data
     * @param patientTracker - Patient tracker details
     * @return BpLog - BpLog entity
     */
    private BpLog addBpLog(EnrollmentRequestDTO data, PatientTracker patientTracker) {
        BpLog bpLog = patientMapper.setBpLog(data);
        if (!Objects.isNull(bpLog.getUnitMeasurement()) && bpLog.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
            bpLog = SpiceUtil.convertBpLogUnits(bpLog, UnitConstants.METRIC);
        }
        bpLog.setPatientTrackId(patientTracker.getId());
        return bpLogService.addBpLog(bpLog, Constants.BOOLEAN_FALSE);
    }

    /**
     * <p>
     * Sets HTN and diabetes diagnosis values for the patientTracker and patientDiagnosis.
     * </p>
     *
     * @param data - enrollment request data
     * @param patientTracker - patientTracker details
     * @return PatientDiagnosis - patientDiagnosis details
     */
    private PatientDiagnosis setPatientDiagnosis(EnrollmentRequestDTO data, PatientTracker patientTracker) {
        PatientDiagnosis patientDiagnosis = new PatientDiagnosis();
        if (!Objects.isNull(data.getPatientStatus())) {
            List<String> diagnosisList = getConfirmDiagnosisValues(patientTracker, data.getPatientStatus());
            patientTracker.setIsConfirmDiagnosis(Constants.BOOLEAN_FALSE);
            if (!diagnosisList.isEmpty()) {
                patientTracker.setIsConfirmDiagnosis(Constants.BOOLEAN_TRUE);
            }
            patientTracker.setConfirmDiagnosis(diagnosisList);
            patientTracker.setIsHtnDiagnosis(data.getPatientStatus().getIsHtnDiagnosis());
            patientTracker.setIsDiabetesDiagnosis(data.getPatientStatus().getIsDiabetesDiagnosis());
            
            patientDiagnosis = patientMapper.setPatientDiagnosis(data.getPatientStatus());
            patientDiagnosis.setPatientTrackId(patientTracker.getId());
            patientDiagnosis.setTenantId(UserSelectedTenantContextHolder.get());
            patientDiagnosis = patientDiagnosisRepository.save(patientDiagnosis);
        }
        return patientDiagnosis;
    }

    /**
     * <p>
     * To send notification to the enrolled patient.
     * </p>
     *
     * @param enrolledPatient - entity
     */
    private void sendEnrollmentNotification(Patient enrolledPatient) {
        String token = CommonUtil.getAuthToken();
        Country country = adminApiInterface.getCountryById(token, UserSelectedTenantContextHolder.get(),
            enrolledPatient.getCountryId());
        SMSTemplate smsTemplate = notificationApiInterface
            .getSmsTemplateValues(token, UserSelectedTenantContextHolder.get(), Constants.TEMPLATE_TYPE_ENROLL_PATIENT)
            .getBody();
        String body = smsTemplate.getBody();
        List<SMSTemplateValues> smsTemplateValues = smsTemplate.getSmsTemplateValues();
        Map<String, String> data = new HashMap<>();
        for (SMSTemplateValues smsTemplateValue : smsTemplateValues) {
            if (FieldConstants.NAME.equals(smsTemplateValue.getKey())) {
                data.put(FieldConstants.NAME,
                    enrolledPatient.getFirstName().concat(Constants.SPACE).concat(enrolledPatient.getLastName()));
            }
            if (FieldConstants.COUNTRY.equals(smsTemplateValue.getKey())) {
                data.put(FieldConstants.COUNTRY, country.getName());
            }
            if (FieldConstants.PATIENT_ID.equals(smsTemplateValue.getKey())) {
                data.put(FieldConstants.PATIENT_ID, enrolledPatient.getId().toString());
            }
        }

        body = StringUtil.parseEmailTemplate(body, data);
        SmsDTO smsDto = new SmsDTO(body, (country.getCountryCode() + enrolledPatient.getPhoneNumber()),
            enrolledPatient.getTenantId(), enrolledPatient.getId());
        notificationApiInterface.saveOutBoundSms(token, UserSelectedTenantContextHolder.get(), Arrays.asList(smsDto));
    }

    /**
     * <p>
     * Sets the mental health values in patient tracker and enrollment response.
     * </p>
     *
     * @param data - Enrollment request data
     * @param patientTracker - patient tracker details
     * @param response - enrollment response
     */
    private void setMentalHealthValues(EnrollmentRequestDTO data, PatientTracker patientTracker,
        EnrollmentResponseDTO response) {
        if (!Objects.isNull(data.getPhq4())) {
            MentalHealth mentalHealth = mapper.map(data.getPhq4(), MentalHealth.class);
            mentalHealthService.setPhq4Score(mentalHealth);
            mentalHealth.setPatientTrackId(patientTracker.getId());
            patientTracker.setPhq4RiskLevel(mentalHealth.getPhq4RiskLevel());
            patientTracker.setPhq4Score(mentalHealth.getPhq4Score());
            patientTracker.setPhq4FirstScore(mentalHealth.getPhq4FirstScore());
            patientTracker.setPhq4SecondScore(mentalHealth.getPhq4SecondScore());
            mentalHealth = mentalHealthService.createMentalHealth(mentalHealth, patientTracker, Constants.BOOLEAN_TRUE);
            response.setPhq4(new MentalHealthDTO(mentalHealth.getPhq4RiskLevel(), mentalHealth.getPhq4Score()));
        }
    }
    
    /**
     * <p>
     * To construct patient enrolled values for the enrollment response.
     * </p>
     *
     * @param patient - patient details
     * @param virtualId - patient virtual Id
     * @return PatientDetailDTO - construted enrollment details
     */
    private PatientDetailDTO constructEnrollmentData(Patient patient, Long virtualId) {
        PatientDetailDTO enrollment = patientMapper.setPatientDetailDto(patient, virtualId);
        Site site = adminApiInterface
            .getSiteById(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), patient.getSiteId())
            .getBody();
        if (!Objects.isNull(site)) {
            enrollment.setSiteName(site.getName());
        }
        return enrollment;
    }

    /**
     * {@inheritDoc}
     */
    public PatientTrackerDTO getPatientDetails(PatientGetRequestDTO requestData) {
        Logger.logDebug(("Get patient tracker details by id - ").concat(requestData.getId().toString()));
        PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(requestData.getId());
        if (Objects.isNull(patientTracker)) {
            Logger.logError(("Patient not found for this Id - ").concat(requestData.getId().toString()));
            throw new DataNotFoundException(1201);
        }
        PatientTrackerDTO patientTrackerDto = mapper.map(patientTracker, PatientTrackerDTO.class);
        String organizationUnit = UserContextHolder.getUserDto().getCountry().getUnitMeasurement();
        if (UnitConstants.IMPERIAL.equals(organizationUnit)) {
            Logger.logInfo("Convert the value to Imperial");
            patientTrackerDto.setHeight(!Objects.isNull(patientTrackerDto.getHeight())
                ? ConversionUtil.convertHeight(patientTrackerDto.getHeight(), organizationUnit)
                : patientTrackerDto.getHeight());
            patientTrackerDto.setWeight(!Objects.isNull(patientTrackerDto.getWeight())
                ? ConversionUtil.convertWeight(patientTrackerDto.getWeight(), organizationUnit)
                : patientTrackerDto.getWeight());
        }
        addMentalHealthDetails(patientTrackerDto);
        patientTrackerDto.setId(patientTracker.getId());
        if (requestData.isAssessmentDataRequired()) {
            addAssessmentDetails(requestData, patientTracker, patientTrackerDto);
        }
        if (requestData.isPrescriberRequired()) {
            patientTrackerDto.setPrescriberDetails(
                getPatientPrescribedDetails(patientTracker.getId(), patientTracker.getTenantId()));
        }
        if (requestData.isLifeStyleRequired() && patientTracker.isInitialReview()) {
            patientTrackerDto
                .setPatientLifestyles(getPatientLifeStyleDetails(new CommonRequestDTO(patientTracker.getId())));
        }
        Date date = !Objects.isNull(patientTrackerDto.getEnrollmentAt()) ? patientTrackerDto.getEnrollmentAt()
            : patientTracker.getCreatedAt();
        patientTrackerDto.setAge(ConversionUtil.calculatePatientAge(patientTrackerDto.getAge(), date));
        return patientTrackerDto;
    }

    /**
     * <p>
     * Adds assessment details to the patient details.
     * </p>
     *
     * @param requestData - Request data
     * @param patientTracker - patient Tracker data
     * @param patientTrackerDto - response Object containing patient details.
     */
    private void addAssessmentDetails(PatientGetRequestDTO requestData, PatientTracker patientTracker,
        PatientTrackerDTO patientTrackerDto) {
        BpLog bpLog = bpLogService.getBpLogByPatientTrackIdAndIsLatest(requestData.getId(), Constants.BOOLEAN_TRUE);
        if (!Objects.isNull(bpLog)) {
            patientTrackerDto.setBpLogDetails(bpLog.getBpLogDetails());
        }
        GlucoseLog glucoseLog = glucoseLogService.getGlucoseLogByPatientTrackIdAndIsLatest(requestData.getId(),
            Constants.BOOLEAN_TRUE);
        if (!Objects.isNull(glucoseLog)) {
            patientTrackerDto
                .setGlucoseLogDetails(new GlucoseLogDTO(glucoseLog.getGlucoseType(), glucoseLog.getGlucoseValue(),
                glucoseLog.getLastMealTime(), glucoseLog.getGlucoseDateTime(), glucoseLog.getGlucoseUnit()));
        }
        if (!Objects.isNull(patientTracker.getScreeningLogId())) {
            ScreeningLog screeningLog = screeningLogService.getByIdAndIsLatest(patientTracker.getScreeningLogId());
            if (!Objects.isNull(screeningLog)) {
                patientTrackerDto.setPhoneNumberCategory(screeningLog.getPhoneNumberCategory());
            }
        }
    }

    /**
     * <p>
     * Add mental health details to the patient details. 
     * </p>
     *
     * @param patientTrackerDto - patientTracker details
     */
    private void addMentalHealthDetails(PatientTrackerDTO patientTrackerDto) {
        patientTrackerDto.setIsPhq9(Constants.BOOLEAN_FALSE);
        patientTrackerDto.setIsGad7(Constants.BOOLEAN_FALSE);

        if (!Objects.isNull(patientTrackerDto.getPhq4FirstScore())
            && Constants.TWO <= patientTrackerDto.getPhq4FirstScore()) {
            patientTrackerDto.setIsGad7(Constants.BOOLEAN_TRUE);
        }
        if (!Objects.isNull(patientTrackerDto.getPhq4SecondScore())
            && Constants.TWO <= patientTrackerDto.getPhq4SecondScore()) {
            patientTrackerDto.setIsPhq9(Constants.BOOLEAN_TRUE);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public PregnancyDetailsDTO createPregnancyDetails(PregnancyDetailsDTO requestData) {
        Logger.logDebug(("To create pregnancy details for patient tracker id - ")
            .concat(requestData.getPatientTrackId().toString()));
        isPatientTrackIdExist(requestData.getPatientTrackId());
        PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(requestData.getPatientTrackId());
        PatientPregnancyDetails pregnancyDetails = mapper.map(requestData, PatientPregnancyDetails.class);
        pregnancyDetails.setPatientTrackId(patientTracker.getId());
        pregnancyDetails = pregnancyDetailsRepository.save(pregnancyDetails);
        Float temperature = requestData.getTemperature();
        if (requestData.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
            Logger.logInfo("Convert the values to Imperial");
            requestData
                .setTemperature(ConversionUtil.convertTemperature(requestData.getTemperature(), UnitConstants.METRIC));
        }
        pregnancyDetails.setTemperature(temperature);
        updatePatientTrackForPregnancyDetails(patientTracker, requestData);
        mapper.map(pregnancyDetails, requestData);
        return requestData;
    }

    /**
     * {@inheritDoc}
     */
    public PregnancyDetailsDTO getPregnancyDetails(GetRequestDTO requestData) {
        Logger.logDebug(
            ("To get pregnancy details for patient tracker id - ").concat(requestData.getPatientTrackId().toString()));
        isPatientTrackIdExist(requestData.getPatientTrackId());
        PatientPregnancyDetails pregnancyDetails = Objects.isNull(requestData.getPatientPregnancyId())
            ? pregnancyDetailsRepository.findByPatientTrackIdAndIsDeleted(requestData.getPatientTrackId(),
            Constants.BOOLEAN_FALSE)
            : pregnancyDetailsRepository.findByIdAndIsDeleted(requestData.getPatientPregnancyId(),
            Constants.BOOLEAN_FALSE);

        if (!Objects.isNull(pregnancyDetails)) {
            String organizationUnit = UserContextHolder.getUserDto().getCountry().getUnitMeasurement();
            if (UnitConstants.IMPERIAL.equals(organizationUnit)) {
                Logger.logInfo("Convert the values to Imperial");
                pregnancyDetails.setTemperature(
                    ConversionUtil.convertTemperature(pregnancyDetails.getTemperature(), UnitConstants.IMPERIAL));
            }
        }
        return !Objects.isNull(pregnancyDetails) ? mapper.map(pregnancyDetails, PregnancyDetailsDTO.class) : null;
    }

    /**
     * <p>
     * Checks if PatientTrack id exists and throws exception if not.
     * </p>
     *
     * @param patientTrackId PatientTrackId
     */
    private void isPatientTrackIdExist(Long patientTrackId) {
        if (Objects.isNull(patientTrackId)) {
            Logger.logError(ErrorConstants.PATIENT_TRACK_ID_NOT_NULL);
            throw new DataNotAcceptableException(1256);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public PatientPregnancyDetails updatePregnancyDetails(PregnancyDetailsDTO requestData) {
        Logger.logDebug(("To update pregnancy details for patient tracker id - ")
            .concat(requestData.getPatientTrackId().toString()));
        isPatientTrackIdExist(requestData.getPatientTrackId());
        if (requestData.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
            Logger.logInfo("Convert the values to Metric");
            requestData
                .setTemperature(ConversionUtil.convertTemperature(requestData.getTemperature(), UnitConstants.METRIC));
        }
        PatientPregnancyDetails existingPregnantDetails = pregnancyDetailsRepository
            .findByIdAndIsDeleted(requestData.getPatientPregnancyId(), Constants.BOOLEAN_FALSE);
        if (Objects.isNull(existingPregnantDetails)) {
            Logger.logError("Pregnancy details not found for this patient.");
            throw new DataNotFoundException(1203);
        }
        PatientPregnancyDetails pregnancyDetails = null;
        pregnancyDetails = mapper.map(requestData, PatientPregnancyDetails.class);
        pregnancyDetails.setId(requestData.getPatientPregnancyId());
        boolean isDiagnosis = pregnancyDetails.getDiagnosis().stream()
            .anyMatch(data -> data.equalsIgnoreCase(Constants.NONE));
        if (isDiagnosis) {
            pregnancyDetails.setIsOnTreatment(existingPregnantDetails.getIsOnTreatment());
            pregnancyDetails.setDiagnosisTime(existingPregnantDetails.getDiagnosisTime());
        }
        pregnancyDetails = pregnancyDetailsRepository.save(pregnancyDetails);
        PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(requestData.getPatientTrackId());
        updatePatientTrackForPregnancyDetails(patientTracker, requestData);
        pregnancyDetails.setTemperature(requestData.getTemperature());
        return pregnancyDetails;
    }
    

    /**
     * <p>
     * Updates the pregnancy details in patientTracker for pregnant patients.
     * </p>
     *
     * @param patientTracker patientTracker object to update.
     * @param requestData    Request data with pregnancy details
     */
    private void updatePatientTrackForPregnancyDetails(PatientTracker patientTracker, PregnancyDetailsDTO requestData) {
        patientTracker.setIsPregnant(Constants.BOOLEAN_TRUE);
        patientTracker.setEstimatedDeliveryDate(requestData.getEstimatedDeliveryDate());
        patientTracker.setLastMenstrualPeriodDate(requestData.getLastMenstrualPeriodDate());
        patientTracker.setTenantId(requestData.getTenantId());
        patientTrackerService.addOrUpdatePatientTracker(patientTracker);
    }

    /**
     * <p>
     * Get patient prescribed details.
     * </p>
     *
     * @param patientTrackId - patient track id
     * @param tenantId       - tenant id
     * @return PrescriberDTO - entity
     */
    private PrescriberDTO getPatientPrescribedDetails(long patientTrackId, long tenantId) {
        PrescriberDTO prescriberDto = new PrescriberDTO();
        Prescription prescription = prescriptionRepository
            .findFirstByPatientTrackIdAndTenantIdOrderByUpdatedByDesc(patientTrackId, tenantId);
        if (!Objects.isNull(prescription)) {
            UserListDTO userDto = userApiInterface.getPrescriberDetails(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), prescription.getUpdatedBy());
            PrescriptionHistory presHistory = prescriptionHistoryRepository
                .findFirstByPatientTrackIdAndPrescriptionFilledDaysGreaterThanOrderByUpdatedAtDesc(patientTrackId,
                Constants.ZERO);
            if (!Objects.isNull(presHistory)) {
                prescriberDto.setLastRefillDate(presHistory.getUpdatedAt());
                prescriberDto.setLastRefillVisitId(presHistory.getPatientVisitId());
            }
            prescriberDto.setFirstName(userDto.getFirstName());
            prescriberDto.setLastName(userDto.getLastName());
            prescriberDto.setCountryCode(userDto.getCountryCode());
            prescriberDto.setPhoneNumber(userDto.getPhoneNumber());
        }

        return prescriberDto;
    }

    /**
     * {@inheritDoc}
     */
    public List<String> getConfirmDiagnosisValues(PatientTracker patientTracker, DiagnosisDTO diagnosisDto) {
        List<String> diagnosisList = new ArrayList<>();
        List<String> overallDiagnosis = new ArrayList<>();
        overallDiagnosis.addAll(Constants.DIABETES_CONFIRM_DIAGNOSIS);
        overallDiagnosis.addAll(Constants.HTM_CONFIRM_DIAGNOSIS);
        List<String> previousOtherDiagnosis = new ArrayList<>();
        if (!Objects.isNull(patientTracker.getConfirmDiagnosis())) {
            previousOtherDiagnosis = patientTracker.getConfirmDiagnosis().stream()
                .filter(diagnosis -> !overallDiagnosis.contains(diagnosis)).toList();
        }
        if (!Objects.isNull(diagnosisDto.getDiabetesDiagnosis())) {
            diagnosisList.add(diagnosisDto.getDiabetesDiagnosis());
        } else if (!Objects.isNull(patientTracker.getConfirmDiagnosis())) {
            String previousDiabetesDiagnosis = patientTracker.getConfirmDiagnosis().stream()
                .filter(Constants.DIABETES_CONFIRM_DIAGNOSIS::contains).findFirst().orElse(Constants.EMPTY);
            diagnosisList.add(previousDiabetesDiagnosis);
        }
        
        if (!Objects.isNull(diagnosisDto.getHtnDiagnosis())) {
            diagnosisList.add(diagnosisDto.getHtnDiagnosis());
        } else if (!Objects.isNull(patientTracker.getConfirmDiagnosis())) {
            String previousHtnDiagnosis = patientTracker.getConfirmDiagnosis().stream()
                .filter(Constants.HTM_CONFIRM_DIAGNOSIS::contains).findFirst().orElse(Constants.EMPTY);
            diagnosisList.add(previousHtnDiagnosis);
        }
        diagnosisList.addAll(previousOtherDiagnosis);
        return diagnosisList;
    }

    /**
     * {@inheritDoc}
     */
    public PatientDetailDTO getPatientBasicDetails(CommonRequestDTO request) {
        isPatientTrackIdExist(request.getId());
        return mapper.map(patientRepository.findByIdAndIsDeleted(request.getId(), Constants.BOOLEAN_FALSE),
            PatientDetailDTO.class);
    }

    /**
     * {@inheritDoc}
     */
    public PatientDetailDTO updatePatientDetails(PatientDetailDTO patient) {
        Logger.logDebug(("To update patient details for patient tracker id - ").concat(patient.getId().toString()));
        if (Objects.isNull(patient.getId()) || Objects.isNull(patient.getPatientTrackId())) {
            Logger.logError("Patient Tracker Id Should not be Empty.");
            throw new DataNotAcceptableException(1256);
        }
        Patient existingPatient = patientRepository.findByIdAndIsDeletedAndTenantId(patient.getId(), false,
            UserSelectedTenantContextHolder.get());
        if (Objects.isNull(existingPatient)) {
            Logger.logError(("Patient not found for this Id - ").concat(patient.getId().toString()));
            throw new DataNotFoundException(1201);
        }
        updatePatientTracker(patient);
        mapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        mapper.map(patient, existingPatient);
        existingPatient = patientRepository.save(existingPatient);
        return mapper.map(existingPatient, PatientDetailDTO.class);
    }

    /**
     * <p>
     * This method is used to update PatientTracker details of a patient.
     * </p>
     *
     * @param patient - details to update
     */
    private void updatePatientTracker(PatientDetailDTO patient) {
        PatientTracker patientTracker = patientTrackerService.getPatientTrackerByIdAndStatus(
            patient.getPatientTrackId(), UserSelectedTenantContextHolder.get(), Constants.ENROLLED);
        if (Objects.isNull(patientTracker)) {
            Logger.logError("Patient not found for this Id.");
            throw new DataNotFoundException(1201);
        }
        patientTracker.setFirstName(
            !Objects.isNull(patient.getFirstName()) ? patient.getFirstName() : patientTracker.getFirstName());
        patientTracker
            .setLastName(!Objects.isNull(patient.getLastName()) ? patient.getLastName() : patientTracker.getLastName());
        patientTracker
            .setGender(!Objects.isNull(patient.getGender()) ? patient.getGender() : patientTracker.getGender());
        patientTracker.setPhoneNumber(
            !Objects.isNull(patient.getPhoneNumber()) ? patient.getPhoneNumber() : patientTracker.getPhoneNumber());
        patientTracker
            .setHeight(!Objects.isNull(patient.getHeight()) ? patient.getHeight() : patientTracker.getHeight());
        patientTracker
            .setWeight(!Objects.isNull(patient.getWeight()) ? patient.getWeight() : patientTracker.getWeight());
        patientTracker.setBmi(!Objects.isNull(patient.getBmi()) ? patient.getBmi() : patientTracker.getBmi());
        patientTrackerService.addOrUpdatePatientTracker(patientTracker);
    }

    /**
     * {@inheritDoc}
     */
    public List<LifestyleDTO> getPatientLifeStyleDetails(CommonRequestDTO request) {
        Logger.logDebug(
            ("Get patient lifestyle details for patient Track Id - ").concat(request.getPatientTrackId().toString())); 
        isPatientTrackIdExist(request.getPatientTrackId());
        List<PatientLifestyle> patientLifestyles = patientLifeStyleRepository
            .findByPatientTrackId(request.getPatientTrackId());
        List<LifestyleDTO> lifestyleResponse = new ArrayList<>();
        if (!Objects.isNull(patientLifestyles)) {
            List<Long> lifestyleIds = patientLifestyles.stream().map(PatientLifestyle::getLifestyleId).toList();
            List<Lifestyle> lifestyles = lifeStyleService.getLifestylesByIds(lifestyleIds);
            Map<Long, Lifestyle> lifestylesMap = new HashMap<>();
            for (Lifestyle lifestyle : lifestyles) {
                lifestylesMap.put(lifestyle.getId(), lifestyle);
            }
            for (PatientLifestyle patientLifestyle : patientLifestyles) {
                lifestyleResponse.add(new LifestyleDTO(patientLifestyle.getComments(),
                    lifestylesMap.get(patientLifestyle.getLifestyleId()).getName(),
                    lifestylesMap.get(patientLifestyle.getLifestyleId()).getType(), patientLifestyle.getAnswer()));
            }
        }
        return lifestyleResponse;
    }
    
    /**
     * {@inheritDoc}
     */
    public ResponseListDTO listMyPatients(PatientRequestDTO patientRequestDto) {
        return patientTrackerService.listMyPatients(patientRequestDto);
    }
    
    /**
     * {@inheritDoc}
     */
    public ResponseListDTO searchPatients(PatientRequestDTO patientRequestDto) {
        return patientTrackerService.searchPatients(patientRequestDto);
    }
    
    /**
     * {@inheritDoc}
     */
    public ResponseListDTO patientAdvanceSearch(PatientRequestDTO patientRequestDto) {
        return patientTrackerService.patientAdvanceSearch(patientRequestDto);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
	public Patient removePatientDetails(PatientRequestDTO patient) {
		if (Objects.isNull(patient.getId()) || Objects.isNull(patient.getPatientTrackId())) {
			throw new DataNotAcceptableException(1204);
		}
		Patient existingPatient = patientRepository.findByIdAndIsDeletedAndTenantId(patient.getId(), false,
			UserSelectedTenantContextHolder.get());
		if (Objects.isNull(existingPatient)) {
			throw new DataNotFoundException(1201);
		}
		existingPatient.setDeleted(true);
		existingPatient.setActive(false);
		removePatientTracker(patient);
		mapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
		mapper.map(patient, existingPatient);
		return patientRepository.save(existingPatient);
	}

	/**
	 * <p>
	 * This method is used to remove PatientTracker details of a patient.
	 * </p>
	 *
	 * @param patient - details to remove
	 */
	private void removePatientTracker(PatientRequestDTO patient) {
		PatientTracker patientTracker = patientTrackerService.getPatientTrackerByIdAndStatus(
			patient.getPatientTrackId(), UserSelectedTenantContextHolder.get(), Constants.ENROLLED);
		if (Objects.isNull(patientTracker)) {
			throw new DataNotFoundException(1201);
		}
		patientTracker.setActive(false);
		patientTracker.setDeleted(true);
		if (null != patient.getDeleteReason()) {
			patientTracker.setDeleteReason(patient.getDeleteReason());
		}
		if (null != patient.getDeleteOtherReason()) {
			patientTracker.setDeleteOtherReason(patient.getDeleteOtherReason());
		}
		patientTrackerService.addOrUpdatePatientTracker(patientTracker);
		removePatientDependentTables(patientTracker.getId());
	}

    /**
     * <p>
     * This method is used to remove Patient related details of a patient.
     * </p>
     *
     * @param trackerId - tracker id of a patient
     */
    private void removePatientDependentTables(Long trackerId) {
        removeBpLog(trackerId);
        removeGlucoseLog(trackerId);
        removeRedRiskNotification(trackerId);
        removeCustomizedModule(trackerId);
        removePrescription(trackerId);
        removeLabTest(trackerId);
        removePatientLifestyle(trackerId);
        removeMentalHealth(trackerId);
        removeMedicalReview(trackerId);
        removePatientTransfer(trackerId);
        removePatientAssessment(trackerId);
        removePatientVisit(trackerId);
        removeComorbidity(trackerId);
        removePatientComplication(trackerId);
        removePatientMedication(trackerId);
        removePatientDiagnosis(trackerId);
        removeMedicalCompliance(trackerId);
        removePatientPregnancyDetails(trackerId);
        removePatientSymptom(trackerId);
        removePatientTreatmentPlan(trackerId);
    }

    /**
     * <p>
     * To remove BpLog details based on tracker id.
     * </p>
     * 
     * @param trackerId
     */
    private void removeBpLog(long trackerId) {
        List<BpLog> bpLogs = bpLogRepository.findBypatientTrackId(trackerId);
        if (!Objects.isNull(bpLogs)) {
            bpLogs.stream().forEach(bpLog -> {
                bpLog.setActive(false);
                bpLog.setDeleted(true);
            });
            bpLogRepository.saveAll(bpLogs);
        }
    }

    /**
     * <p>
     * To remove GlucoseLog details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removeGlucoseLog(long trackerId) {
        List<GlucoseLog> glucoseLogs = glucoseLogRepository.findBypatientTrackId(trackerId);
        if (!Objects.isNull(glucoseLogs)) {
            glucoseLogs.stream().forEach(glucoseLog -> {
                glucoseLog.setActive(false);
                glucoseLog.setDeleted(true);
            });
            glucoseLogRepository.saveAll(glucoseLogs);
        }
    }

    /**
     * <p>
     * To remove red risk notification based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removeRedRiskNotification(long trackerId) {
        List<RedRiskNotification> redRiskNotifications = redRiskNotificationRepository.findByPatientTrackId(trackerId);
        if (!Objects.isNull(redRiskNotifications)) {
            redRiskNotifications.stream().forEach(redRiskNotification -> {
                redRiskNotification.setActive(false);
                redRiskNotification.setDeleted(true);
            });
            redRiskNotificationRepository.saveAll(redRiskNotifications);
        }
    }

    /**
     * <p>
     * To remove customized module details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removeCustomizedModule(long trackerId) {
        List<CustomizedModule> customizedModules = customizedModuleRepository.findBypatientTrackId(trackerId);
        if (!Objects.isNull(customizedModules)) {
            customizedModules.stream().forEach(customizedModule -> {
                customizedModule.setActive(false);
                customizedModule.setDeleted(true);
            });
            customizedModuleRepository.saveAll(customizedModules);
        }
    }

    /**
     * <p>
     * To remove prescription details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePrescription(long trackerId) {
        List<Prescription> prescriptions = prescriptionRepository.findByPatientTrackIdAndIsDeleted(trackerId, false);
        if (!Objects.isNull(prescriptions)) {
            prescriptions.stream().forEach(prescription -> {
                prescription.setActive(false);
                prescription.setDeleted(true);
            });
            prescriptionRepository.saveAll(prescriptions);
        }
        List<PrescriptionHistory> prescriptionHistories = prescriptionHistoryRepository
                .findByPatientTrackIdAndIsDeleted(trackerId, true);
        if (!Objects.isNull(prescriptionHistories)) {
            prescriptionHistories.stream().forEach(prescription -> {
                prescription.setActive(false);
                prescription.setDeleted(true);
            });
            prescriptionHistoryRepository.saveAll(prescriptionHistories);
        }
    }

    /**
     * <p>
     * To remove lab test details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removeLabTest(long trackerId) {
        List<PatientLabTest> patientLabTests = patientLabTestRepository.findByPatientTrackIdAndIsDeleted(trackerId,
                true);
        if (!Objects.isNull(patientLabTests)) {
            patientLabTests.stream().forEach(labTest -> {
                labTest.setActive(false);
                labTest.setDeleted(true);
            });
            patientLabTestRepository.saveAll(patientLabTests);
        }

        List<PatientLabTestResult> labTestResults = patientLabTestResultRepository
                .findByPatientTrackIdAndIsDeleted(trackerId, true);
        if (!Objects.isNull(labTestResults)) {
            labTestResults.stream().forEach(labTestResult -> {
                labTestResult.setActive(false);
                labTestResult.setDeleted(true);
            });
            patientLabTestResultRepository.saveAll(labTestResults);
        }
    }

    /**
     * <p>
     * To remove lifestyle details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientLifestyle(long trackerId) {
        List<PatientLifestyle> patientLifeStyles = patientLifeStyleRepository.findByPatientTrackId(trackerId);
        if (!Objects.isNull(patientLifeStyles)) {
            patientLifeStyles.stream().forEach(lifeStyle -> {
                lifeStyle.setActive(false);
                lifeStyle.setDeleted(true);
            });
            patientLifeStyleRepository.saveAll(patientLifeStyles);
        }

        List<PatientNutritionLifestyle> patientNutritionLifeStyles = patientNutritionLifestyleRepository
                .findByPatientTrackId(trackerId);
        if (!Objects.isNull(patientNutritionLifeStyles)) {
            patientNutritionLifeStyles.stream().forEach(lifeStyle -> {
                lifeStyle.setActive(false);
                lifeStyle.setDeleted(true);
            });
            patientNutritionLifestyleRepository.saveAll(patientNutritionLifeStyles);
        }
    }

    /**
     * <p>
     * To remove mental health details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removeMentalHealth(long trackerId) {
        List<MentalHealth> mentalHealths = mentalHealthRepository.findByPatientTrackIdAndIsDeleted(trackerId, true);
        if (!Objects.isNull(mentalHealths)) {
            mentalHealths.stream().forEach(mentalHealth -> {
                mentalHealth.setActive(false);
                mentalHealth.setDeleted(true);
            });
            mentalHealthRepository.saveAll(mentalHealths);
        }
    }

    /**
     * <p>
     * To remove medical review details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removeMedicalReview(long trackerId) {
        List<PatientMedicalReview> medicalReviews = medicalReviewRepository.findByPatientTrackId(trackerId);
        if (!Objects.isNull(medicalReviews)) {
            medicalReviews.stream().forEach(medicalReview -> {
                medicalReview.setActive(false);
                medicalReview.setDeleted(true);
            });
            medicalReviewRepository.saveAll(medicalReviews);
        }
    }

    /**
     * <p>
     * To remove patient transfer details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientTransfer(long trackerId) {
        List<PatientTransfer> patientTransfers = patientTransferRepository.findByPatientTrackId(trackerId);
        if (!Objects.isNull(patientTransfers)) {
            patientTransfers.stream().forEach(patientTransfer -> {
                patientTransfer.setActive(false);
                patientTransfer.setDeleted(true);
            });
            patientTransferRepository.saveAll(patientTransfers);
        }
    }

    /**
     * <p>
     * To remove patient transfer details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientAssessment(long trackerId) {
        List<PatientAssessment> patientAssessments = patientAssessmentRepository.findByPatientTrackId(trackerId);
        if (!Objects.isNull(patientAssessments)) {
            patientAssessments.stream().forEach(patientAssessment -> {
                patientAssessment.setActive(false);
                patientAssessment.setDeleted(true);
            });
            patientAssessmentRepository.saveAll(patientAssessments);
        }
    }

    /**
     * <p>
     * To remove patient visit details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientVisit(long trackerId) {
        List<PatientVisit> patientVisits = patientVisitRepository.findByPatientTrackIdAndIsDeleted(trackerId, true);
        if (!Objects.isNull(patientVisits)) {
            patientVisits.stream().forEach(patientVisit -> {
                patientVisit.setActive(false);
                patientVisit.setDeleted(true);
            });
            patientVisitRepository.saveAll(patientVisits);
        }
    }

    /**
     * <p>
     * To remove comorbidity details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removeComorbidity(long trackerId) {
        List<PatientComorbidity> patientComorbidities = patientComorbidityRepository
                .findByPatientTrackIdAndIsDeleted(trackerId, true);
        if (!Objects.isNull(patientComorbidities)) {
            patientComorbidities.stream().forEach(patientComorbidity -> {
                patientComorbidity.setActive(false);
                patientComorbidity.setDeleted(true);
            });
            patientComorbidityRepository.saveAll(patientComorbidities);
        }
    }

    /**
     * <p>
     * To remove patient complication details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientComplication(long trackerId) {
        List<PatientComplication> patientComplications = patientComplicationRepository
                .findByPatientTrackIdAndIsDeleted(trackerId, true);
        if (!Objects.isNull(patientComplications)) {
            patientComplications.stream().forEach(patientComplication -> {
                patientComplication.setActive(false);
                patientComplication.setDeleted(true);
            });
            patientComplicationRepository.saveAll(patientComplications);
        }
    }

    /**
     * <p>
     * To remove medication details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientMedication(long trackerId) {
        List<PatientCurrentMedication> patientCurrentMedications = patientCurrentMedicationRepository
                .findByPatientTrackIdAndIsDeleted(trackerId, true);
        if (!Objects.isNull(patientCurrentMedications)) {
            patientCurrentMedications.stream().forEach(patientCurrentMedication -> {
                patientCurrentMedication.setActive(false);
                patientCurrentMedication.setDeleted(true);
            });
            patientCurrentMedicationRepository.saveAll(patientCurrentMedications);
        }
    }

    /**
     * <p>
     * To remove diagnosis details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientDiagnosis(long trackerId) {
        List<PatientDiagnosis> patientDiagnosis = patientDiagnosisRepository.findByPatientTrackIdAndIsDeleted(trackerId,
                true);
        if (!Objects.isNull(patientDiagnosis)) {
            patientDiagnosis.stream().forEach(diagnosis -> {
                diagnosis.setActive(false);
                diagnosis.setDeleted(true);
            });
            patientDiagnosisRepository.saveAll(patientDiagnosis);
        }
    }

    /**
     * <p>
     * To remove medical compliance details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removeMedicalCompliance(long trackerId) {
        List<PatientMedicalCompliance> patientMedicalCompliance = patientMedicalComplianceRepository
                .findByPatientTrackIdAndIsDeleted(trackerId, true);
        if (!Objects.isNull(patientMedicalCompliance)) {
            patientMedicalCompliance.stream().forEach(compliance -> {
                compliance.setActive(false);
                compliance.setDeleted(true);
            });
            patientMedicalComplianceRepository.saveAll(patientMedicalCompliance);
        }
    }

    /**
     * <p>
     * To remove pregnancy details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientPregnancyDetails(long trackerId) {
        List<PatientPregnancyDetails> existingPregnancyDetails = pregnancyDetailsRepository
                .findBypatientTrackId(trackerId);
        if (!Objects.isNull(existingPregnancyDetails)) {
            existingPregnancyDetails.stream().forEach(existingPregnancyDetail -> {
                existingPregnancyDetail.setActive(false);
                existingPregnancyDetail.setDeleted(true);
            });
            pregnancyDetailsRepository.saveAll(existingPregnancyDetails);
        }
    }

    /**
     * <p>
     * To remove symptom details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientSymptom(long trackerId) {
        List<PatientSymptom> patientSymptoms = patientSymptomRepository.findBypatientTrackId(trackerId);
        if (!Objects.isNull(patientSymptoms)) {
            patientSymptoms.stream().forEach(symptom -> {
                symptom.setActive(false);
                symptom.setDeleted(true);
            });
            patientSymptomRepository.saveAll(patientSymptoms);
        }
    }

    /**
     * <p>
     * To remove patient treatment plan details based on tracker id.
     * </p>
     *
     * @param trackerId
     */
    private void removePatientTreatmentPlan(long trackerId) {
        List<PatientTreatmentPlan> existingPatientTreatmentPlan = patientTreatmentPlanRepository
                .findByPatientTrackId(trackerId);
        if (!Objects.isNull(existingPatientTreatmentPlan)) {
            existingPatientTreatmentPlan.stream().forEach(treatmentPlan -> {
                treatmentPlan.setActive(false);
                treatmentPlan.setDeleted(true);
            });
            patientTreatmentPlanRepository.saveAll(existingPatientTreatmentPlan);
        }
    }

}