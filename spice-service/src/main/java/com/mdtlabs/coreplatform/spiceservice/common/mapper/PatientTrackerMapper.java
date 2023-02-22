package com.mdtlabs.coreplatform.spiceservice.common.mapper;

import java.util.Date;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;

/**
 * <p>
 * This is the mapper class to map the entity and POJO class.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 06, 2023
 */
@Component
public class PatientTrackerMapper {

    /**
     * <p>
     * Constructs PatientTracker POJO from BpLog POJO
     * </p>
     *
     * @param bpLog
     * @param nextBpAssessmentDate
     * @param patientTracker
     * @return PatientTracker entity
     */
    public PatientTracker setPatientTrackerFromBpLog(BpLog bpLog, Date nextBpAssessmentDate,
            PatientTracker patientTracker) {
        if (!Objects.isNull(bpLog.getHeight())) {
            patientTracker.setHeight(bpLog.getHeight());
        }
        if (!Objects.isNull(bpLog.getWeight())) {
            patientTracker.setWeight(bpLog.getWeight());
        }
        if (!Objects.isNull(bpLog.getBmi())) {
            patientTracker.setBmi(bpLog.getBmi());
        }
        if (!Objects.isNull(bpLog.getAvgSystolic())) {
            patientTracker.setAvgSystolic(bpLog.getAvgSystolic());
        }
        if (!Objects.isNull(bpLog.getAvgDiastolic())) {
            patientTracker.setAvgDiastolic(bpLog.getAvgDiastolic());
        }
        if (!Objects.isNull(bpLog.getAvgPulse())) {
            patientTracker.setAvgPulse(bpLog.getAvgPulse());
        }
        if (!StringUtils.isEmpty(bpLog.getCvdRiskLevel())) {
            patientTracker.setCvdRiskLevel(bpLog.getCvdRiskLevel());
        }
        if (!Objects.isNull(bpLog.getCvdRiskScore())) {
            patientTracker.setCvdRiskScore(bpLog.getCvdRiskScore());
        }
        if (!Objects.isNull(nextBpAssessmentDate)) {
            patientTracker.setNextBpAssessmentDate(nextBpAssessmentDate);
        }
        patientTracker.setLastAssessmentDate(new Date());

        if (!StringUtils.isBlank(bpLog.getRiskLevel())) {
            patientTracker.setRiskLevel(bpLog.getRiskLevel());
        }
        patientTracker.setTenantId(bpLog.getTenantId());
        patientTracker.setRedRiskPatient(bpLog.isRedRiskPatient());
        patientTracker.setIsRegularSmoker(bpLog.getIsRegularSmoker());

        return patientTracker;
    }
    
    /**
     * <p>
     * Constructs PatientTracker POJO from GlucoseLog POJO
     * </p>
     *
     * @param glucoseLog
     * @param patientTracker
     * @param nextBgAssessmentDate
     * @return PatientTracker entity
     */
    public PatientTracker setPatientTrackerFromGlucose(GlucoseLog glucoseLog, PatientTracker patientTracker,
            Date nextBgAssessmentDate) {
        if (!Objects.isNull(glucoseLog.getGlucoseValue())) {
            patientTracker.setGlucoseValue(glucoseLog.getGlucoseValue());
        }
        if (!StringUtils.isEmpty(glucoseLog.getGlucoseType())) {
            patientTracker.setGlucoseType(glucoseLog.getGlucoseType());
        }
        if (!StringUtils.isEmpty(glucoseLog.getGlucoseUnit())) {
            patientTracker.setGlucoseUnit(glucoseLog.getGlucoseUnit());
        }
        if (!Objects.isNull(nextBgAssessmentDate)) {
            patientTracker.setNextBgAssessmentDate(nextBgAssessmentDate);
        }
        return patientTracker;
    }

}
