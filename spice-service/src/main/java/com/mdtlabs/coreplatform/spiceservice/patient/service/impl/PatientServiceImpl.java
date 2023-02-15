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
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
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
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComorbidity;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientComplication;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientCurrentMedication;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientNutritionLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientPregnancyDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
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
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.repository.PatientTreatmentPlanRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.repository.PatientVisitRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionHistoryRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionRepository;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.service.ScreeningLogService;

/**
 * This is the class that implements PatientService class and contains the
 * actual business logic for Patient Entity.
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
        PatientTracker existingPatientTracker = (!Objects.isNull(data.getPatientTrackerId()))
            ? patientTrackerService.getPatientTrackerById(data.getPatientTrackerId())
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
        PatientTracker patientTracker = setPatientTracker(data, existingPatientTracker, enrolledPatient, virtualId);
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
        Site site = adminApiInterface.getSiteById(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), enrolledPatient.getTenantId()).getBody();
        Organization organization = userApiInterface.getOrganizationByFormDataIdAndName(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), site.getCountryId(), Constants.COUNTRY).getBody();
        if(Objects.isNull(organization)){
           throw new DataNotFoundException(); 
        }
        SqlParameterSource in = new MapSqlParameterSource().addValue(Constants.INPUT_ID, enrolledPatient.getId())
                .addValue(Constants.INPUT_TENANT_ID, organization.getId());
        Long virtualId = jdbcCall.executeFunction(Long.class, in);
        Logger.logInfo("Virtual Id generated for the patient id " + enrolledPatient.getId() + " is " + virtualId);
        if (Objects.isNull(virtualId) || Constants.MINUS_ONE == virtualId) {
            enrolledPatient.setDeleted(Constants.BOOLEAN_TRUE);
            patientRepository.save(enrolledPatient);
        }
        return virtualId;
    }

    /**
     * To set risk level for patient tracker update during enrollment.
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
     * Sets values for the patient tracker update during enrollment.
     *
     * @param data - enrollment request data
     * @param existingPatientTracker - existing patient tracker details if exist.
     * @param enrolledPatient - enrolled patient details
     * @param virtualId - virtual Id
     * @return PatientTracker details
     */
    private PatientTracker setPatientTracker(EnrollmentRequestDTO data, PatientTracker existingPatientTracker,
        Patient enrolledPatient, Long virtualId) {
        PatientTracker patientTracker;
        if (!Objects.isNull(existingPatientTracker)) {
            patientTracker = patientMapper.setPatientTracker(enrolledPatient, data, existingPatientTracker);
            patientTracker.setIsScreening(!Objects.isNull(existingPatientTracker.getScreeningLogId()));
            patientTracker.setProgramId(virtualId);
        } else {
            patientTracker = patientMapper.setPatientTracker(enrolledPatient, data, new PatientTracker());
            patientTracker.setProgramId(virtualId);
            patientTracker = patientTrackerService.addOrUpdatePatientTracker(patientTracker);
        }
        return patientTracker;
    }

    /**
     * Constructs enrollment response data.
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
        response.setBpLog(new BpLogDTO(bpLog.getAvgSystolic(), bpLog.getAvgDiastolic(), bpLog.getBmi(),
            bpLog.getCvdRiskLevel(), bpLog.getCvdRiskScore()));
        response.setConfirmDiagnosis(patientTracker.getConfirmDiagnosis());
        response.setIsConfirmDiagnosis(patientTracker.getIsConfirmDiagnosis());
        response.setProvisionalDiagnosis(patientTracker.getProvisionalDiagnosis());
        response.setEnrollment(constructEnrollmentData(enrolledPatient, virtualId));
    }

    /**
     * This method adds the glucoselog value for a patient.
     *
     * @param data - Enrollment request Data
     * @param patientTracker - patient tracker details.
     */
    private GlucoseLog addGlucoseLog(EnrollmentRequestDTO data, PatientTracker patientTracker) {
        GlucoseLog glucoseLog = null;
        if (!Objects.isNull(data.getGlucoseLog())) {
            glucoseLog = patientMapper.setGlucoseLog(data);
            if (!Objects.isNull(glucoseLog)) {
                glucoseLog.setPatientTrackId(patientTracker.getId());
                glucoseLog = glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_FALSE);
            }
        }
        return glucoseLog;
    }

    /**
     * Adds BPLog data for a patient.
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
     * Sets HTN and diabetes diagnosis values for the patientTracker and patientDiagnosis.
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
            patientTracker.setIsHtnDiagnosis(data.getPatientStatus().getIsHtnDiagnosis());
            patientTracker.setIsDiabetesDiagnosis(data.getPatientStatus().getIsDiabetesDiagnosis());
            patientDiagnosis.setIsHtnDiagnosis(data.getPatientStatus().getIsHtnDiagnosis());
            patientDiagnosis.setIsDiabetesDiagnosis(data.getPatientStatus().getIsDiabetesDiagnosis());
        }
        return patientDiagnosis;
    }

    /**
     * To send notification to the enrolled patient.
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
     * Sets the mental health values in patient tracker and enrollment response.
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
     * To construct patient enrolled values for the enrollment response.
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
     * Adds assessment details to the patient details.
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
     * Add mental health details to the patient details. 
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
     * Checks if PatientTrack id exists and throws exception if not.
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
     * Updates the pregnancy details in patientTracker for pregnant patients.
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
     * Get patient prescribed details.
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
            UserDTO userDto = userApiInterface.getPrescriberDetails(CommonUtil.getAuthToken(),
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
     * This method is used to update PatientTracker details of a patient.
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
	public Patient removePatientDetails(PatientRequestDTO patient) {
		if (Objects.isNull(patient.getId()) || Objects.isNull(patient.getPatientTrackId())) {
			throw new DataNotAcceptableException(10010);
		}
		Patient existingPatient = patientRepository.findByIdAndIsDeletedAndTenantId(patient.getId(), false,
				UserSelectedTenantContextHolder.get());
		if (Objects.isNull(existingPatient)) {
			throw new DataNotFoundException(3004);
		}
		existingPatient.setDeleted(true);
		existingPatient.setActive(false);
		removePatientTracker(patient);
		mapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
		mapper.map(patient, existingPatient);
		return patientRepository.save(existingPatient);
	}

    /**
     * This method is used to remove PatientTracker details of a patient.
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
     * This method is used to remove Patient related details of a patient.
     *
     * @param trackerId - tracker id of a patient
     */
	private void removePatientDependentTables(Long trackerId) {
		// Bplog
		List<BpLog> existingBpLogsToUpdate = new ArrayList<>();
		List<BpLog> existingBpLogs = bpLogRepository.findBypatientTrackId(trackerId);
		for (BpLog bpLog : existingBpLogs) {
			bpLog.setActive(false);
			bpLog.setDeleted(true);
			existingBpLogsToUpdate.add(bpLog);
		}	
		bpLogRepository.saveAll(existingBpLogsToUpdate); 
		
		List<GlucoseLog> existingglucoseLogToUpdate = new ArrayList<>();
		List<GlucoseLog> existingglucoseLog = glucoseLogRepository.findBypatientTrackId(trackerId);
		for (GlucoseLog glucoseLog : existingglucoseLog) {
			glucoseLog.setActive(false);
			glucoseLog.setDeleted(true);
			existingglucoseLogToUpdate.add(glucoseLog);
		}
		glucoseLogRepository.saveAll(existingglucoseLogToUpdate);
		
		List<RedRiskNotification> existingRedRiskNotificationToUpdate = new ArrayList<>();
        List<RedRiskNotification> existingRedRiskNotification = redRiskNotificationRepository
            .findByPatientTrackId(trackerId);
		for (RedRiskNotification redRiskNotification : existingRedRiskNotification) {
			redRiskNotification.setActive(false);
			redRiskNotification.setDeleted(true);
			existingRedRiskNotificationToUpdate.add(redRiskNotification);
		}
		redRiskNotificationRepository.saveAll(existingRedRiskNotificationToUpdate);
		
		List<CustomizedModule> existingCustomizedModuleToUpdate = new ArrayList<>();
        List<CustomizedModule> existingCustomizedModule = customizedModuleRepository.findBypatientTrackId(trackerId);
		for (CustomizedModule customizedModule : existingCustomizedModule) {
			customizedModule.setActive(false);
			customizedModule.setDeleted(true);
			existingCustomizedModuleToUpdate.add(customizedModule);
		}
		customizedModuleRepository.saveAll(existingCustomizedModuleToUpdate);
		
		List<Prescription> existingPrescriptionToUpdate = new ArrayList<>();
        List<Prescription> existingPrescription = prescriptionRepository.findByPatientTrackIdAndIsDeleted(trackerId,
            false);
		for (Prescription prescription : existingPrescription) {
			prescription.setActive(false);
			prescription.setDeleted(true);
			existingPrescriptionToUpdate.add(prescription);
		}
		prescriptionRepository.saveAll(existingPrescriptionToUpdate);
		
		List<PrescriptionHistory> existingPrescriptionHistoryToUpdate = new ArrayList<>();
        List<PrescriptionHistory> existingPrescriptionHistory = prescriptionHistoryRepository
            .findByPatientTrackIdAndIsDeleted(trackerId, true);
		for (PrescriptionHistory prescriptionHistory : existingPrescriptionHistory) {
			prescriptionHistory.setActive(false);
			prescriptionHistory.setDeleted(true);
			existingPrescriptionHistoryToUpdate.add(prescriptionHistory);
		}
		prescriptionHistoryRepository.saveAll(existingPrescriptionHistoryToUpdate);
		
		List<PatientLabTest> existingPatientLabTestToUpdate = new ArrayList<>();
        List<PatientLabTest> existingPatientLabTest = patientLabTestRepository
            .findByPatientTrackIdAndIsDeleted(trackerId, true);
		for (PatientLabTest patientLabTest : existingPatientLabTest) {
			patientLabTest.setActive(false);
			patientLabTest.setDeleted(true);
			existingPatientLabTestToUpdate.add(patientLabTest);
		}
		patientLabTestRepository.saveAll(existingPatientLabTestToUpdate);
		
		List<PatientLabTestResult> existingPatientLabTestResultToUpdate = new ArrayList<>();
        List<PatientLabTestResult> existingPatientLabTestResult = patientLabTestResultRepository
            .findByPatientTrackIdAndIsDeleted(trackerId, true);
		for (PatientLabTestResult patientLabTestResult : existingPatientLabTestResult) {
			patientLabTestResult.setActive(false);
			patientLabTestResult.setDeleted(true);
			existingPatientLabTestResultToUpdate.add(patientLabTestResult);
		}
		patientLabTestResultRepository.saveAll(existingPatientLabTestResultToUpdate);
		
		List<PatientLifestyle> existingPatientLifeStyleToUpdate = new ArrayList<>();
        List<PatientLifestyle> existingPatientLifeStyle = patientLifeStyleRepository.findByPatientTrackId(trackerId);
		for (PatientLifestyle patientLifeStyle : existingPatientLifeStyle) {
			patientLifeStyle.setActive(false);
			patientLifeStyle.setDeleted(true);
			existingPatientLifeStyleToUpdate.add(patientLifeStyle);
		}
		patientLifeStyleRepository.saveAll(existingPatientLifeStyleToUpdate);
		
		List<PatientNutritionLifestyle> existingPatientNutritionLifestyleToUpdate = new ArrayList<>();
        List<PatientNutritionLifestyle> existingPatientNutritionLifestyle = patientNutritionLifestyleRepository
            .findByPatientTrackId(trackerId);
		for (PatientNutritionLifestyle patientNutritionLifestyle : existingPatientNutritionLifestyle) {
			patientNutritionLifestyle.setActive(false);
			patientNutritionLifestyle.setDeleted(true);
			existingPatientNutritionLifestyleToUpdate.add(patientNutritionLifestyle);
		}
		patientNutritionLifestyleRepository.saveAll(existingPatientNutritionLifestyleToUpdate);
		
		List<MentalHealth> existingMentalHealthToUpdate = new ArrayList<>();
        List<MentalHealth> existingMentalHealth = mentalHealthRepository.findByPatientTrackIdAndIsDeleted(trackerId,
            true);
		for (MentalHealth mentalHealth : existingMentalHealth) {
			mentalHealth.setActive(false);
			mentalHealth.setDeleted(true);
			existingMentalHealthToUpdate.add(mentalHealth);
		}
		mentalHealthRepository.saveAll(existingMentalHealthToUpdate);
		
		List<PatientVisit> existingPatientVisitToUpdate = new ArrayList<>();
        List<PatientVisit> existingPatientVisit = patientVisitRepository.findByPatientTrackIdAndIsDeleted(trackerId,
            true);
		for (PatientVisit patientVisit : existingPatientVisit) {
			patientVisit.setActive(false);
			patientVisit.setDeleted(true);
			existingPatientVisitToUpdate.add(patientVisit);
		}
		patientVisitRepository.saveAll(existingPatientVisitToUpdate);
		
		List<PatientComorbidity> existingpatientComorbidityToUpdate = new ArrayList<>();
        List<PatientComorbidity> existingpatientComorbidity = patientComorbidityRepository
            .findByPatientTrackIdAndIsDeleted(trackerId, true);
		for (PatientComorbidity patientComorbidity : existingpatientComorbidity) {
			patientComorbidity.setActive(false);
			patientComorbidity.setDeleted(true);
			existingpatientComorbidityToUpdate.add(patientComorbidity);
		}
		patientComorbidityRepository.saveAll(existingpatientComorbidityToUpdate);
		
		List<PatientComplication> existingPatientComplicationToUpdate = new ArrayList<>();
        List<PatientComplication> existingPatientComplication = patientComplicationRepository
            .findByPatientTrackIdAndIsDeleted(trackerId, true);
		for (PatientComplication patientComplication : existingPatientComplication) {
			patientComplication.setActive(false);
			patientComplication.setDeleted(true);
			existingPatientComplicationToUpdate.add(patientComplication);
		}
		patientComplicationRepository.saveAll(existingPatientComplicationToUpdate);
		
		List<PatientCurrentMedication> existingPatientCurrentMedicationToUpdate = new ArrayList<>();
        List<PatientCurrentMedication> existingPatientCurrentMedication = patientCurrentMedicationRepository
            .findByPatientTrackIdAndIsDeleted(trackerId, true);
		for (PatientCurrentMedication patientCurrentMedication : existingPatientCurrentMedication) {
			patientCurrentMedication.setActive(false);
			patientCurrentMedication.setDeleted(true);
			existingPatientCurrentMedicationToUpdate.add(patientCurrentMedication);
		}
		patientCurrentMedicationRepository.saveAll(existingPatientCurrentMedicationToUpdate);
		
		List<PatientDiagnosis> existingPatientDiagnosisToUpdate = new ArrayList<>();
        List<PatientDiagnosis> existingPatientDiagnosis = patientDiagnosisRepository
            .findByPatientTrackIdAndIsDeleted(trackerId, true);
		for (PatientDiagnosis patientDiagnosis : existingPatientDiagnosis) {
			patientDiagnosis.setActive(false);
			patientDiagnosis.setDeleted(true);
			existingPatientDiagnosisToUpdate.add(patientDiagnosis);
		}
		patientDiagnosisRepository.saveAll(existingPatientDiagnosisToUpdate);
		
		List<PatientMedicalCompliance> existingPatientMedicalComplianceToUpdate = new ArrayList<>();
		List<PatientMedicalCompliance> existingPatientMedicalCompliance= patientMedicalComplianceRepository.findByPatientTrackIdAndIsDeleted(trackerId, true);
		for (PatientMedicalCompliance patientMedicalCompliance : existingPatientMedicalCompliance) {
			patientMedicalCompliance.setActive(false);
			patientMedicalCompliance.setDeleted(true);
			existingPatientMedicalComplianceToUpdate.add(patientMedicalCompliance);
		}
		patientMedicalComplianceRepository.saveAll(existingPatientMedicalComplianceToUpdate);
		
		PatientPregnancyDetails existingPregnancyDetails = pregnancyDetailsRepository.findByPatientTrackIdAndIsDeleted(trackerId, true);
		existingPregnancyDetails.setActive(false);
		existingPregnancyDetails.setDeleted(true);
		pregnancyDetailsRepository.save(existingPregnancyDetails);
		
		List<PatientSymptom> existingPatientSymptomToUpdate = new ArrayList<>();
        List<PatientSymptom> existingPatientSymptom = patientSymptomRepository
            .findByPatientTrackerIdAndIsDeleted(trackerId, true);
        for (PatientSymptom PatientSymptom : existingPatientSymptom) {
			PatientSymptom.setActive(false);
			PatientSymptom.setDeleted(true);
			existingPatientSymptomToUpdate.add(PatientSymptom);
		}
		patientSymptomRepository.saveAll(existingPatientSymptomToUpdate);
		
        PatientTreatmentPlan existingPatientTreatmentPlan = patientTreatmentPlanRepository
            .findByPatientTrackId(trackerId).get(Constants.ZERO);
		existingPatientTreatmentPlan.setActive(false);
		existingPatientTreatmentPlan.setDeleted(true);
		patientTreatmentPlanRepository.save(existingPatientTreatmentPlan);
		
	}

}
