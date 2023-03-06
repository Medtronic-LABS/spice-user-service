package com.mdtlabs.coreplatform.spiceservice.common.mapper;

import java.util.Date;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioDataDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.DiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.EnrollmentRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientDetailDTO;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.Patient;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientDiagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;

/**
 * This class is an mapper to map Entity and POJO used for Patient level
 * operations.
 *
 * @author Niraimathi S created on Feb 07, 2023
 *
 */
@Component
public class PatientMapper {

    /**
     * This method constructs Patient object data to enroll a new patient.
     *
     * @param bioData BioData DTO with patient bio data info
     * @param data    Request data with necessary data
     * @return Patient entity
     */
    public Patient setPatient(BioDataDTO bioData, EnrollmentRequestDTO data) {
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
            patient.setOtherInsurance(bioData.getOtherInsurance());
            patient.setProgramId(bioData.getProgramId());
            patient.setInitial(bioData.getInitial());
        }
        patient.setSiteId(data.getSiteId());
        patient.setTenantId(data.getTenantId());
        patient.setIsRegularSmoker(data.getIsRegularSmoker());
        patient.setDateOfBirth(data.getDateOfBirth());
        patient.setAge(data.getAge());
        patient.setIsPregnant(data.getIsPregnant());
        return patient;
    }

    /**
     * Sets the BpLog values from enrollment data.
     *
     * @param data - enrollment request Data
     * @return BpLog - BpLog entity
     */
    public BpLog setBpLog(EnrollmentRequestDTO data) {
        BpLog bpLog = data.getBpLog();
        if (!Objects.isNull(bpLog.getId())) {
            bpLog.setId(bpLog.getId());
            bpLog.setUpdatedFromEnrollment(Constants.BOOLEAN_TRUE);
        }
        bpLog.setCvdRiskLevel(data.getCvdRiskLevel());
        bpLog.setCvdRiskScore(data.getCvdRiskScore());
        bpLog.setIsRegularSmoker(data.getIsRegularSmoker());
        bpLog.setType(Constants.ENROLLMENT);
        bpLog.setLatest(Constants.BOOLEAN_TRUE);
        return bpLog;
    }

    /**
     * This method maps the patientTracker object from enrolled patient Data.
     *
     * @param enrolledPatient - Enrolled Patient Details
     * @param requestData     - Enrollment request details
     * @param patientTracker  - patient tracker details
     * @return PatientTracker - PatientTracker Entity
     */
    public PatientTracker setPatientTracker(Patient enrolledPatient, EnrollmentRequestDTO requestData,
        PatientTracker patientTracker, Site site) {
        patientTracker.setNationalId(enrolledPatient.getNationalId());
        patientTracker.setFirstName(enrolledPatient.getFirstName());
        patientTracker.setLastName(enrolledPatient.getLastName());
        patientTracker.setAge(enrolledPatient.getAge());
        patientTracker.setGender(enrolledPatient.getGender());
        patientTracker.setIsRegularSmoker(enrolledPatient.getIsRegularSmoker());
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
        patientTracker.setHeight(requestData.getBpLog().getHeight());
        patientTracker.setWeight(requestData.getBpLog().getWeight());
        patientTracker.setAvgSystolic(requestData.getBpLog().getAvgSystolic());
        patientTracker.setAvgDiastolic(requestData.getBpLog().getAvgDiastolic());
        patientTracker.setAvgPulse(requestData.getBpLog().getAvgPulse());
        patientTracker.setBmi(requestData.getBpLog().getBmi());
        patientTracker.setCvdRiskLevel(requestData.getCvdRiskLevel());
        patientTracker.setCvdRiskScore(requestData.getCvdRiskScore());
        patientTracker.setIsScreening(!Objects.isNull(patientTracker.getScreeningLogId()));
        patientTracker.setAccountId(site.getAccountId());
        patientTracker.setOperatingUnitId(site.getOperatingUnit().getId());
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
     * Sets glucoseLog values for the patient enrollment response.
     *
     * @param data - Enrollment request data
     * @return GlucoseLog - GlucoseLog entity
     */
    public GlucoseLog setGlucoseLog(EnrollmentRequestDTO data) {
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
     * Maps the patientDetailDTO from patient object.
     *
     * @param patient   - Patient details
     * @param virtualId - virtual Id
     * @return PatientDetailDTO - PatientDetailDTO details
     */
    public PatientDetailDTO setPatientDetailDto(Patient patient, Long virtualId) {
        PatientDetailDTO patientDetailDto = new PatientDetailDTO();
        patientDetailDto.setFirstName(patient.getFirstName());
        patientDetailDto.setMiddleName(patient.getMiddleName());
        patientDetailDto.setId(patient.getId());
        patientDetailDto.setGender(patient.getGender());
        patientDetailDto.setAge(patient.getAge());
        patientDetailDto.setLastName(patient.getLastName());
        patientDetailDto.setNationalId(patient.getNationalId());
        patientDetailDto.setEnrollmentDate(patient.getCreatedAt());
        patientDetailDto.setProgramId(patient.getProgramId());
        patientDetailDto.setVirtualId(virtualId);
        return patientDetailDto;
    }
    
    /**
     * <p>
     * Maps the Patient Diagnosis from diagnosis DTO.
     * </p>
     *
     * @param diagnosisDto
     * @return PatientDiagnosis
     */
    public PatientDiagnosis setPatientDiagnosis(DiagnosisDTO diagnosisDto) {
        PatientDiagnosis patientDiagnosis = new PatientDiagnosis();
        patientDiagnosis.setDiabetesDiagControlledType(diagnosisDto.getDiabetesDiagControlledType());
        patientDiagnosis.setDiabetesDiagnosis(diagnosisDto.getDiabetesDiagnosis());
        patientDiagnosis.setDiabetesPatientType(diagnosisDto.getDiabetesPatientType());
        patientDiagnosis.setDiabetesYearOfDiagnosis(diagnosisDto.getDiabetesYearOfDiagnosis());
        patientDiagnosis.setHtnPatientType(diagnosisDto.getHtnPatientType());
        patientDiagnosis.setHtnYearOfDiagnosis(diagnosisDto.getHtnYearOfDiagnosis());
        patientDiagnosis.setIsDiabetesDiagnosis(diagnosisDto.getIsDiabetesDiagnosis());
        patientDiagnosis.setIsHtnDiagnosis(diagnosisDto.getIsHtnDiagnosis());
        return patientDiagnosis;
    }
}
