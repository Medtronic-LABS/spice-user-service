package com.mdtlabs.coreplatform.spiceservice.patient.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioDataDTO;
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
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientTrackerDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PregnancyRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PrescriberDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RedRiskDTO;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.SMSTemplate;
import com.mdtlabs.coreplatform.common.model.entity.SMSTemplateValues;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.Lifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientPregnancyDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;
import com.mdtlabs.coreplatform.common.model.entity.spice.PrescriptionHistory;
import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;
import com.mdtlabs.coreplatform.common.service.Impl.GenericServiceImpl;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.ConversionUtil;
import com.mdtlabs.coreplatform.common.util.StringUtil;
import com.mdtlabs.coreplatform.spiceservice.AdminApiInterface;
import com.mdtlabs.coreplatform.spiceservice.NotificationApiInterface;
import com.mdtlabs.coreplatform.spiceservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.common.RedRiskService;
import com.mdtlabs.coreplatform.spiceservice.common.repository.PatientLifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.customizedmodules.service.CustomizedModulesService;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.mentalhealth.service.MentalHealthService;
import com.mdtlabs.coreplatform.spiceservice.metadata.repository.LifestyleRepository;
import com.mdtlabs.coreplatform.spiceservice.patient.repository.PatientPregnancyDetailsRepository;
import com.mdtlabs.coreplatform.spiceservice.patient.repository.PatientRepository;
import com.mdtlabs.coreplatform.spiceservice.patient.service.PatientService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionHistoryRepository;
import com.mdtlabs.coreplatform.spiceservice.prescription.repository.PrescriptionRepository;
import com.mdtlabs.coreplatform.spiceservice.screeninglog.service.ScreeningLogService;

/**
 * This is the class that implements PatientService class and contains the
 * actual business logic for Patient Entity.
 *
 * @author Niraimathi S
 */
@Service
public class PatientServiceImpl extends GenericServiceImpl<Patient> implements PatientService {
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private PatientTrackerService patientTrackerService;
    @Autowired
    private PatientTreatmentPlanService patientTreatmentPlanService;
    @Autowired
    private BpLogService bpLogService;
    @Autowired
    private GlucoseLogService glucoseLogService;
    @Autowired
    private ScreeningLogService screeningLogService;
    @Autowired
    private PatientPregnancyDetailsRepository pregnancyDetailsRepository;
    @Autowired
    private CustomizedModulesService customizedModulesService;
    @Autowired
    private MentalHealthService mentalHealthService;
    @Autowired
    private PrescriptionRepository prescriptionRepository;
    @Autowired
    private PrescriptionHistoryRepository prescriptionHistoryRepository;
    @Autowired
    private PatientLifestyleRepository patientLifeStyleRepository;
    @Autowired
    private LifestyleRepository lifeStyleRepository;
    @Autowired
    private NotificationApiInterface notificationApiInterface;
    @Autowired
    private UserApiInterface userApiInterface;
    @Autowired
    private AdminApiInterface adminApiInterface;

    private ModelMapper mapper = new ModelMapper();
    
    @Autowired
    private RedRiskService redRiskService;

    @Autowired
    DataSource dataSource;

    @Value("${app.send-enrollment-notification}")
    private boolean sendEnrollmentNotification;

    /**
     * {@inheritDoc}
     */
    public EnrollmentResponseDTO createPatient(EnrollmentRequestDTO data) {

        EnrollmentResponseDTO response = new EnrollmentResponseDTO();

        String searchNationalId = data.getBioData().getNationalId();
        PatientTracker existingPatientTracker = (!Objects.isNull(data.getPatientTrackerId()))
                ? patientTrackerService.getPatientTrackerById(data.getPatientTrackerId())
                : patientTrackerService.findByNationalIdIgnoreCase(searchNationalId);

        if (!Objects.isNull(existingPatientTracker)
                && existingPatientTracker.getPatientStatus().equals(Constants.ENROLLED)) {
            throw new DataConflictException(1202); // patient Already Enrolled
        }

        Patient patient = constructPatientData(data.getBioData(), data);
        // operating unit id and account id for patient tracker
        Patient enrolledPatient = patientRepository.save(patient);

        SimpleJdbcCall jdbcCall = new SimpleJdbcCall(dataSource).withFunctionName(Constants.UPDATE_VIRTUAL_ID);

        SqlParameterSource in = new MapSqlParameterSource().addValue(Constants.INPUT_ID, enrolledPatient.getId())
                .addValue(Constants.INPUT_TENANT_ID, enrolledPatient.getTenantId());
        Long virtualId = jdbcCall.executeFunction(Long.class, in);
        if (Objects.isNull(virtualId) || virtualId == -1) {
            patient.setDeleted(Constants.BOOLEAN_TRUE);
            patientRepository.save(patient);
        }
        PatientTracker patientTracker = null;
        String riskLevel = null;
        if (!Objects.isNull(existingPatientTracker)) {
            patientTracker = constructPatientTracker(enrolledPatient, data, existingPatientTracker);
            patientTracker.setIsScreening(!Objects.isNull(existingPatientTracker.getScreeningLogId()));
            patientTracker.setProgramId(virtualId);
        } else {
            patientTracker = constructPatientTracker(enrolledPatient, data, new PatientTracker());
            patientTracker.setProgramId(virtualId);
            patientTracker = patientTrackerService.addOrUpdatePatientTracker(patientTracker);
        }

        if (!Objects.isNull(data.getPhq4())) {
            MentalHealth mentalHealth = mapper.map(data.getPhq4(), new TypeToken<MentalHealth>() {
            }.getType());
            mentalHealthService.setPhq4Score(mentalHealth);
            mentalHealth.setPatientTrackId(patientTracker.getId());
            patientTracker.setPhq4RiskLevel(mentalHealth.getPhq4RiskLevel());
            patientTracker.setPhq4Score(mentalHealth.getPhq4Score());
            patientTracker.setPhq4FirstScore(mentalHealth.getPhq4FirstScore());
            patientTracker.setPhq4SecondScore(mentalHealth.getPhq4SecondScore());
            mentalHealth = mentalHealthService.createMentalHealth(mentalHealth, patientTracker);
            response.setPhq4(new MentalHealthDTO(mentalHealth.getPhq4RiskLevel(), mentalHealth.getPhq4Score()));
        }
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

        if (!Objects.isNull(patientTracker) && patientTracker.isInitialReview()) {
            RedRiskDTO redRiskDto = new RedRiskDTO();

            if (Constants.MG_DL.equals(data.getGlucoseLog().getGlucoseUnit())) {
                patientTracker
                        .setGlucoseValue(ConversionUtil.convertMgDlToMmol(data.getGlucoseLog().getGlucoseValue()));
            }
            riskLevel = redRiskService.getPatientRiskLevel(patientTracker, patientDiagnosis, redRiskDto);
        }

        if (!Objects.isNull(riskLevel)) {
            patientTracker.setRiskLevel(riskLevel);
        }
        patientTracker.setProgramId(virtualId);
        patientTracker = patientTrackerService.addOrUpdatePatientTracker(patientTracker);

        BpLog bpLog = constructBpLogData(data);
        bpLog.setPatientTrackId(patientTracker.getId());
        bpLog = bpLogService.addBpLog(bpLog, Constants.BOOLEAN_FALSE);
        GlucoseLog glucoseLog = null;
        if (!Objects.isNull(data.getGlucoseLog())) {
            glucoseLog = constructGlucoseLogData(data);
            glucoseLog.setPatientTrackId(patientTracker.getId());
            glucoseLog = glucoseLogService.addGlucoseLog(glucoseLog, Constants.BOOLEAN_FALSE);
        }

        if (!Objects.isNull(data.getCustomizedWorkflows()) && !data.getCustomizedWorkflows().isEmpty()) {
            customizedModulesService.createCustomizedModules(data.getCustomizedWorkflows(),
                    Constants.WORKFLOW_ENROLLMENT, patientTracker.getId());
        }

        if (sendEnrollmentNotification) {
            sendEnrollmentNotification(enrolledPatient);
        }

        PatientDetailDTO enrollment = new PatientDetailDTO();
        enrollment.setFirstName(patient.getFirstName());
        enrollment.setMiddleName(patient.getMiddleName());
        enrollment.setId(patient.getId());
        enrollment.setGender(patient.getGender());
        enrollment.setAge(patient.getAge());
        enrollment.setLastName(patient.getLastName());
        enrollment.setNationalId(patient.getNationalId());
        enrollment.setEnrollmentDate(patient.getCreatedAt());
        enrollment.setProgramId(patient.getProgramId());
        enrollment.setVirutualId(virtualId);

        Site site = adminApiInterface
                .getSiteById(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), patient.getSiteId())
                .getBody();
        enrollment.setSiteName(site.getName());
        response.setEnrollment(enrollment);
        response.setBpLog(new BpLogDTO(bpLog.getAvgSystolic(), bpLog.getAvgDiastolic(), bpLog.getBmi(),
                bpLog.getCvdRiskLevel(), bpLog.getCvdRiskScore()));
        if (!Objects.isNull(glucoseLog)) {
            response.setGlucoseLog(new GlucoseLogDTO(glucoseLog.getGlucoseType(), glucoseLog.getGlucoseValue(),
                    glucoseLog.getGlucoseUnit()));
        }
        List<Map<String, String>> treatmentPlanDurations = patientTreatmentPlanService
                .createProvisionalTreatmentPlan(patientTracker, data.getCvdRiskLevel(), patient.getTenantId());
        response.setTreatmentPlan(treatmentPlanDurations);
        response.setConfirmDiagnosis(patientTracker.getConfirmDiagnosis());
        response.setIsConfirmDiagnosis(patientTracker.getIsConfirmDiagnosis());
        response.setProvisionalDiagnosis(patientTracker.getProvisionalDiagnosis());
        return response;
    }

    /**
     * To send notification to the enrolled patient.
     *
     * @param enrolledPatient - entity
     */
    private void sendEnrollmentNotification(Patient enrolledPatient) {
        SmsDTO smsDto = new SmsDTO();
        smsDto.setFormDataId(enrolledPatient.getId());
        String token = CommonUtil.getAuthToken();
        Country country = adminApiInterface.getCountryById(token, UserSelectedTenantContextHolder.get(),
                enrolledPatient.getCountryId());
        SMSTemplate smsTemplate = notificationApiInterface.getSmsTemplateValues(token,
                UserSelectedTenantContextHolder.get(), Constants.TEMPLATE_TYPE_ENROLL_PATIENT).getBody();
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
        smsDto.setToPhoneNo(country.getCountryCode() + enrolledPatient.getPhoneNumber());
        smsDto.setTenantId(enrolledPatient.getTenantId());
        smsDto.setBody(body);
        notificationApiInterface.saveOutBoundSms(token, UserSelectedTenantContextHolder.get(), Arrays.asList(smsDto));

    }

    /**
     * Validates enrollment request data.
     *
     * @param requestData Request data
     * @author Niraimathi S
     */
    private void validateRequestData(EnrollmentRequestDTO requestData) {
        if (!Objects.isNull(requestData.getBpLog()) && (2 > requestData.getBpLog().getBpLogDetails().size())) {
            throw new BadRequestException(1051);
        }
    }

    /**
     * This method constructs Patient object data to enroll a new patient.
     *
     * @param bioData BioData DTO with patient bio data info
     * @param data    Request data with necessary data
     * @return Patient entity
     * @author Niraimathi S
     */
    private Patient constructPatientData(BioDataDTO bioData, EnrollmentRequestDTO data) {
        Patient patient = new Patient();
        if (!Objects.isNull(bioData)) {
            patient.setNationalId(bioData.getNationalId());
            patient.setFirstName(bioData.getFirstName());
            patient.setMiddleName(bioData.getMiddleName());
            patient.setLastName(bioData.getLastName());
            patient.setGender(data.getGender());
            patient.setPhoneNumber(bioData.getPhoneNumber());
            patient.setPhoneNumberCategory(bioData.getPhoneNumberCategory());
            patient.setCountryId(bioData.getCountry());
            patient.setCountyId(bioData.getCounty());
            patient.setSubCountyId(bioData.getSubCounty());
            patient.setLandmark(bioData.getLandmark());
            patient.setOccupation(bioData.getOccupation());
            patient.setLevelOfEducation(bioData.getLevelOfEducation());
            patient.setInsuranceStatus(bioData.getInsuranceStatus());
            patient.setInsuranceType(bioData.getInsuranceType());
            patient.setInsuranceId(bioData.getInsuranceId());
            patient.setProgramId(bioData.getProgramId());
            patient.setInitial(bioData.getInitial());
            patient.setSiteId(data.getSiteId());
            patient.setTenantId(data.getTenantId());
            patient.setRegularSmoker(data.getIsRegularSmoker());
            patient.setDateOfBirth(data.getDateOfBirth());
            patient.setAge(data.getAge());
            patient.setIsPregnant(data.getIsPregnant());
        }
        patient.setSiteId(data.getSiteId());
        patient.setTenantId(data.getTenantId());
        patient.setRegularSmoker(data.getIsRegularSmoker());
        patient.setDateOfBirth(data.getDateOfBirth());
        patient.setAge(data.getAge());
        patient.setIsPregnant(data.getIsPregnant());
        return patient;
    }

    /**
     * Construct a new GlucoseLog data.
     *
     * @param data Request data with glucose values
     * @return GlucoseLog Entity
     * @author Niraimathi S
     */
    private GlucoseLog constructGlucoseLogData(EnrollmentRequestDTO data) {
        GlucoseLog glucoseLog = data.getGlucoseLog();
        if (!Objects.isNull(glucoseLog)
                && (!Objects.isNull(glucoseLog.getGlucoseValue()) || !Objects.isNull(glucoseLog.getHba1c()))) {
            if (!Objects.isNull(glucoseLog.getGlucoseLogId())) {
                glucoseLog.setId(glucoseLog.getGlucoseLogId());
                glucoseLog.setUpdatedFromEnrollment(Constants.BOOLEAN_TRUE);
            }
            glucoseLog.setTenantId(data.getTenantId());
            glucoseLog.setType(Constants.ENROLLMENT);
            glucoseLog.setLatest(Constants.BOOLEAN_TRUE);
        }
        return glucoseLog;
    }

    /**
     * Constructs a new BPLog data from request data.
     *
     * @param data request data with BpLog data
     * @return BpLog Entity
     * @author Niraimathi S
     */
    private BpLog constructBpLogData(EnrollmentRequestDTO data) {
        BpLog bpLog = data.getBpLog();
        if (!Objects.isNull(bpLog)) {
            if (!Objects.isNull(bpLog.getUnitMeasurement())
                    && bpLog.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
                bpLog = bpLogService.convertBpLogUnits(bpLog, UnitConstants.METRIC);
            }
            if (!Objects.isNull(bpLog.getId())) {
                bpLog.setId(bpLog.getId());
                bpLog.setUpdatedFromEnrollment(Constants.BOOLEAN_TRUE);
            }
            bpLog.setCvdRiskLevel(data.getCvdRiskLevel());
            bpLog.setCvdRiskScore(data.getCvdRiskScore());
            // bpLog.setIsLatest();
            bpLog.setRegularSmoker(data.getIsRegularSmoker());
            bpLog.setType(Constants.ENROLLMENT);
            bpLog.setLatest(Constants.BOOLEAN_TRUE);
        }
        return bpLog;
    }

    /**
     * Construct a patientTracker object and add or update it.
     *
     * @param enrolledPatient patient data
     * @param requestData     request data containing necessary fields
     * @return PatientTracker Entity
     * @author Niraimathi S
     */
    public PatientTracker constructPatientTracker(Patient enrolledPatient, EnrollmentRequestDTO requestData,
            PatientTracker patientTracker) {
        patientTracker.setNationalId(enrolledPatient.getNationalId());
        patientTracker.setFirstName(enrolledPatient.getFirstName());
        patientTracker.setLastName(enrolledPatient.getLastName());
        patientTracker.setAge(enrolledPatient.getAge());
        patientTracker.setGender(enrolledPatient.getGender());
        patientTracker.setRegularSmoker(enrolledPatient.isRegularSmoker());
        patientTracker.setPhoneNumber(enrolledPatient.getPhoneNumber());
        patientTracker.setPatientId(enrolledPatient.getId());
        patientTracker.setPatientStatus(Constants.ENROLLED);
        patientTracker.setProgramId(enrolledPatient.getProgramId());
        patientTracker.setCountryId(enrolledPatient.getCountryId());
        patientTracker.setSiteId(enrolledPatient.getSiteId());
        patientTracker.setTenantId(enrolledPatient.getTenantId());
        patientTracker.setEnrollmentAt(new Date());
        patientTracker.setIsPregnant(enrolledPatient.getIsPregnant());
        patientTracker.setDateOfBirth(enrolledPatient.getDateOfBirth());
        if (!Objects.isNull(requestData.getBpLog())) {
            patientTracker.setHeight(requestData.getBpLog().getHeight());
            patientTracker.setWeight(requestData.getBpLog().getHeight());
            patientTracker.setAvgSystolic(requestData.getBpLog().getAvgSystolic());
            patientTracker.setAvgDiastolic(requestData.getBpLog().getAvgDiastolic());
            patientTracker.setAvgPulse(requestData.getBpLog().getAvgPulse());
            patientTracker.setBmi(requestData.getBpLog().getBmi());
            patientTracker.setCvdRiskLevel(requestData.getCvdRiskLevel());
            patientTracker.setCvdRiskScore(requestData.getCvdRiskScore());
        }
        patientTracker.setIsScreening(!Objects.isNull(patientTracker.getScreeningLogId()));
        if (!Objects.isNull(requestData.getGlucoseLog())) {
            patientTracker.setGlucoseValue(requestData.getGlucoseLog().getGlucoseValue());
            patientTracker.setGlucoseUnit(requestData.getGlucoseLog().getGlucoseUnit());
            patientTracker.setGlucoseType(requestData.getGlucoseLog().getGlucoseType());
        }
        if (!Objects.isNull(requestData.getProvisionalDiagnosis())
                && !requestData.getProvisionalDiagnosis().isEmpty()) {
            patientTracker.setProvisionalDiagnosis(requestData.getProvisionalDiagnosis());

        }
        return patientTracker;
    }

    /**
     * {@inheritDoc}
     */
    public PatientTrackerDTO getPatientDetails(PatientGetRequestDTO requestData) {

        PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(requestData.getId());
        if (Objects.isNull(patientTracker)) {
            throw new DataNotFoundException(1201);
        }

//        TODO: find organizationUnit using data from params and unit conversion of that data.

        PatientTrackerDTO patientTrackerDTO = mapper.map(patientTracker, PatientTrackerDTO.class);
        String organizationUnit = UserContextHolder.getUserDto().getCountry().getUnitMeasurement();
        if (UnitConstants.IMPERIAL.equals(organizationUnit)) {
            patientTrackerDTO.setHeight(!Objects.isNull(patientTrackerDTO.getHeight())
                    ? ConversionUtil.convertHeight(patientTrackerDTO.getHeight(), organizationUnit)
                    : patientTrackerDTO.getHeight());
            patientTrackerDTO.setWeight(!Objects.isNull(patientTrackerDTO.getWeight())
                    ? ConversionUtil.convertWeight(patientTrackerDTO.getWeight(), organizationUnit)
                    : patientTrackerDTO.getWeight());

        }
        patientTrackerDTO.setIsPhq9(Constants.BOOLEAN_FALSE);
        patientTrackerDTO.setIsGad7(Constants.BOOLEAN_FALSE);

        if (!Objects.isNull(patientTrackerDTO.getPhq4FirstScore())
                && Constants.TWO <= patientTrackerDTO.getPhq4FirstScore()) {
            patientTrackerDTO.setIsGad7(Constants.BOOLEAN_TRUE);
        }
        if (!Objects.isNull(patientTrackerDTO.getPhq4SecondScore())
                && Constants.TWO <= patientTrackerDTO.getPhq4SecondScore()) {
            patientTrackerDTO.setIsPhq9(Constants.BOOLEAN_TRUE);
        }
        patientTrackerDTO.setId(patientTracker.getId());
        if (requestData.isAssessmentDataRequired()) {
            BpLog bpLog = bpLogService.getBpLogByPatientTrackIdAndIsLatest(requestData.getId(), Constants.BOOLEAN_TRUE);
            if (!Objects.isNull(bpLog)) {
                patientTrackerDTO.setBpLogDetails(bpLog.getBpLogDetails());
            }
            GlucoseLog glucoseLog = glucoseLogService.getGlucoseLogByPatientTrackIdAndIsLatest(requestData.getId(),
                    Constants.BOOLEAN_TRUE);
            if (!Objects.isNull(glucoseLog)) {
                patientTrackerDTO.setGlucoseLogDetails(new GlucoseLogDTO(glucoseLog.getGlucoseType(),
                        glucoseLog.getGlucoseValue(), glucoseLog.getLastMealTime(), glucoseLog.getGlucoseDateTime(),
                        glucoseLog.getGlucoseUnit()));
            }
            ScreeningLog screeningLog = screeningLogService.getByIdAndIsLatest(patientTracker.getScreeningLogId());
            if (!Objects.isNull(screeningLog)) {
                patientTrackerDTO.setPhoneNumberCategory(screeningLog.getPhoneNumberCategory());
            }
        }
        if (requestData.isPrescriberRequired()) {
            patientTrackerDTO.setPrescriberDTO(
                    getPatientPrescribedDetails(patientTracker.getId(), patientTracker.getTenantId()));
        }

        if (requestData.isLifeStyleRequired() && patientTracker.isInitialReview()) {
            patientTrackerDTO
                    .setPatientLifestyles(getPatientLifeStyleDetails(new CommonRequestDTO(patientTracker.getId())));
        }

        Date date = null;
        if (!Objects.isNull(patientTrackerDTO.getEnrollmentAt())) {
            date = patientTrackerDTO.getEnrollmentAt();
        } else {
            date = patientTracker.getCreatedAt();
        }

        patientTrackerDTO.setAge(ConversionUtil.calculatePatientAge(patientTrackerDTO.getAge(), date));

        return patientTrackerDTO;
    }

    /**
     * {@inheritDoc}
     */
    public PatientPregnancyDetails createPregnancyDetails(PregnancyRequestDTO requestData) {
        isPatientTrackIdExist(requestData.getPatientTrackId());
        if (requestData.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
            requestData.setTemperature(
                    ConversionUtil.convertTemperature(requestData.getTemperature(), UnitConstants.METRIC));
        }
        PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(requestData.getPatientTrackId());
        PatientPregnancyDetails pregnancyDetails = constructPregnancyData(requestData);
        pregnancyDetails.setPatientTrackId(patientTracker.getId());
        pregnancyDetails = pregnancyDetailsRepository.save(pregnancyDetails);
        updatePatientTrackForPregnancyDetails(patientTracker, requestData);
        pregnancyDetails.setTemperature(requestData.getTemperature());
        return pregnancyDetails;
    }

    /**
     * Constructs PatientPregnancyDetails Object.
     *
     * @param requestData Request data with pregnancy details.
     * @return Constructed pregnancy data.
     * @author Niraimathi S
     */
    private PatientPregnancyDetails constructPregnancyData(PregnancyRequestDTO requestData) {
        PatientPregnancyDetails pregnancyDetails = mapper.map(requestData, PatientPregnancyDetails.class);
        return pregnancyDetails;
    }

    /**
     * {@inheritDoc}
     */
    public PatientPregnancyDetails getPregnancyDetails(GetRequestDTO requestData) {
        isPatientTrackIdExist(requestData.getPatientTrackId());
        PatientPregnancyDetails pregnancyDetails = null;
        if (Objects.isNull(requestData.getPatientPregnancyId())) {
            pregnancyDetails = pregnancyDetailsRepository
                    .findByPatientTrackIdAndIsDeleted(requestData.getPatientTrackId(), Constants.BOOLEAN_FALSE);
        } else {
            pregnancyDetails = pregnancyDetailsRepository.findByIdAndIsDeleted(requestData.getPatientPregnancyId(),
                    Constants.BOOLEAN_FALSE);
        }
        if (!Objects.isNull(pregnancyDetails)) {
            String organizationUnit = UserContextHolder.getUserDto().getCountry().getUnitMeasurement();
            if (UnitConstants.IMPERIAL.equals(organizationUnit)) {
                pregnancyDetails.setTemperature(
                        ConversionUtil.convertTemperature(pregnancyDetails.getTemperature(), UnitConstants.IMPERIAL));
            }
        }
        return pregnancyDetails;
    }

    /**
     * Checks if PatientTrack id exists and throws exception if not.
     *
     * @param patientTrackId PatientTrackId
     * @author Niraimathi S
     */
    private void isPatientTrackIdExist(Long patientTrackId) {
        if (Objects.isNull(patientTrackId)) {
            throw new DataNotAcceptableException(1256);
        }
    }

    /**
     * {@inheritDoc}
     */
    public PatientPregnancyDetails updatePregnancyDetails(PregnancyRequestDTO requestData) {
        PatientPregnancyDetails pregnancyDetails = null;
        isPatientTrackIdExist(requestData.getPatientTrackId());
        if (requestData.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
            requestData.setTemperature(
                    ConversionUtil.convertTemperature(requestData.getTemperature(), UnitConstants.METRIC));
        }
        PatientPregnancyDetails existingPregnantDetails = pregnancyDetailsRepository
                .findByIdAndIsDeleted(requestData.getPatientPregnancyId(), Constants.BOOLEAN_FALSE);
        if (Objects.isNull(existingPregnantDetails)) {
            throw new DataNotFoundException(1203);
        }
        pregnancyDetails = constructPregnancyData(requestData);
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
     * @author Niraimathi S
     */
    private void updatePatientTrackForPregnancyDetails(PatientTracker patientTracker, PregnancyRequestDTO requestData) {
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
            UserDTO userDTO = userApiInterface.getPrescriberDetails(CommonUtil.getAuthToken(),
                    UserSelectedTenantContextHolder.get(), prescription.getUpdatedBy());
            PrescriptionHistory presHistory = prescriptionHistoryRepository
                    .findFirstByPatientTrackIdAndPrescriptionFilledDaysGreaterThanOrderByUpdatedAtDesc(patientTrackId,
                            Constants.ZERO);
            prescriberDto.setFirstName(userDTO.getFirstName());
            prescriberDto.setLastName(userDTO.getLastName());
            prescriberDto.setCountryCode(userDTO.getCountryCode());
            prescriberDto.setPhoneNumber(userDTO.getPhoneNumber());
            if (!Objects.isNull(presHistory)) {
                prescriberDto.setLastRefillDate(presHistory.getUpdatedAt());
                prescriberDto.setLastRefillVisitId(presHistory.getPatientVisitId());
            }
        }

        return prescriberDto;
    }

    /**
     * {@inheritDoc}
     */
    public List<String> getConfirmDiagnosisValues(PatientTracker patientTracker, DiagnosisDTO diagnosisDTO) {
        List<String> diagnosisList = new ArrayList<>();
        List<String> overallDiagnosis = new ArrayList<>();
        overallDiagnosis.addAll(Constants.DIABETES_CONFIRM_DIAGNOSIS);
        overallDiagnosis.addAll(Constants.HTM_CONFIRM_DIAGNOSIS);
        List<String> previousOtherDiagnosis = new ArrayList<>();
        if (!Objects.isNull(patientTracker.getConfirmDiagnosis())) {
            previousOtherDiagnosis = patientTracker.getConfirmDiagnosis().stream()
                    .filter(diagnosis -> !overallDiagnosis.contains(diagnosis)).collect(Collectors.toList());
        }

        if (!Objects.isNull(diagnosisDTO.getDiabetesDiagnosis())) {
            diagnosisList.add(diagnosisDTO.getDiabetesDiagnosis());
        } else {
            if (!Objects.isNull(patientTracker.getConfirmDiagnosis())) {
                String previousDiabetesDiagnosis = patientTracker.getConfirmDiagnosis().stream()
                        .filter(diagnosis -> Constants.DIABETES_CONFIRM_DIAGNOSIS.contains(diagnosis)).findFirst()
                        .orElse(Constants.EMPTY);
                diagnosisList.add(previousDiabetesDiagnosis);
            }
        }
        if (!Objects.isNull(diagnosisDTO.getHtnDiagnosis())) {
            diagnosisList.add(diagnosisDTO.getHtnDiagnosis());
        } else {
            if (!Objects.isNull(patientTracker.getConfirmDiagnosis())) {
                String previousHTNDiagnosis = patientTracker.getConfirmDiagnosis().stream()
                        .filter(diagnosis -> Constants.HTM_CONFIRM_DIAGNOSIS.contains(diagnosis)).findFirst()
                        .orElse(Constants.EMPTY);
                diagnosisList.add(previousHTNDiagnosis);
            }
        }
        diagnosisList.addAll(previousOtherDiagnosis);
        return diagnosisList;
    }

    /**
     * {@inheritDoc}
     */
    public Patient getPatientBasicDetails(CommonRequestDTO request) {
        if (Objects.isNull(request.getId())) {
            throw new DataNotAcceptableException(1256);
        }
        Patient patient = patientRepository.findByIdAndIsDeleted(request.getId(), Constants.BOOLEAN_FALSE);
        return patient;
    }

    public Patient updatePatientDetails(PatientDetailDTO patient) {
        ModelMapper mapper = new ModelMapper();
        if (Objects.isNull(patient.getId()) || Objects.isNull(patient.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        }
        Patient existingPatient = patientRepository.findByIdAndIsDeletedAndTenantId(patient.getId(), false,
                UserSelectedTenantContextHolder.get());
        if (Objects.isNull(existingPatient)) {
            throw new DataNotFoundException(1201);
        }
        updatePatientTracker(patient);
        mapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        mapper.map(patient, existingPatient);
        return patientRepository.save(existingPatient);
    }

    private void updatePatientTracker(PatientDetailDTO patient) {
        PatientTracker patientTracker = patientTrackerService.getPatientTrackerByIdAndStatus(
                patient.getPatientTrackId(), UserSelectedTenantContextHolder.get(), Constants.ENROLLED);
        if (Objects.isNull(patientTracker)) {
            throw new DataNotFoundException(1201);
        }
        patientTracker.setFirstName(
                !Objects.isNull(patient.getFirstName()) ? patient.getFirstName() : patientTracker.getFirstName());
        patientTracker.setLastName(
                !Objects.isNull(patient.getLastName()) ? patient.getLastName() : patientTracker.getLastName());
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

    public List<LifestyleDTO> getPatientLifeStyleDetails(CommonRequestDTO request) {
        if (Objects.isNull(request.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        }
        List<PatientLifestyle> patientLifestyles = patientLifeStyleRepository
                .findByPatientTrackId(request.getPatientTrackId());
        List<LifestyleDTO> lifestyleResponse = new ArrayList<>();
        if (!Objects.isNull(patientLifestyles)) {
            List<Long> lifestyleIds = patientLifestyles.stream().map(lifestyle -> lifestyle.getLifestyleId())
                    .collect(Collectors.toList());
            List<Lifestyle> lifestyles = lifeStyleRepository.findByIdIn(lifestyleIds);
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

}
