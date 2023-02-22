package com.mdtlabs.coreplatform.spiceservice.common.mapper;

import java.util.Objects;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.BioMetricsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OldScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ScreeningLogDTO;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.ScreeningLog;

/**
 * <p>
 * This class is for mapping the screening related information based on
 * the required condition check and set to entity.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 */
@Component
public class ScreeningMapper {
    
    private ModelMapper modelMapper = new ModelMapper();
    
    /**
     * Maps screening log values with respect to screening log dto.
     *
     * @param screeningLogDto - screening log dto
     * @param screeningLog - entity
     * @param site - entity
     * @return ScreeningLog - entity
     */
    public ScreeningLog mapScreeningLog(ScreeningLogDTO screeningLogDto, ScreeningLog screeningLog, Site site) {
        screeningLog.setIsReferAssessment(screeningLogDto.getIsReferAssessment());
        screeningLog.setType(screeningLogDto.getType());
        screeningLog.setCvdRiskScore(screeningLogDto.getCvdRiskScore());
        screeningLog.setCvdRiskLevel(screeningLogDto.getCvdRiskLevel());
        screeningLog.setDateOfBirth(screeningLogDto.getDateOfBirth());
        screeningLog.setLatitude(screeningLogDto.getLatitude());
        screeningLog.setLongitude(screeningLogDto.getLongitude());
        screeningLog.setDeviceInfoId(screeningLogDto.getDeviceInfoId());
        screeningLog.setCategory(screeningLogDto.getCategory());
        screeningLog.setScreeningDateTime(screeningLogDto.getScreeningDateTime());
        if (!Objects.isNull(screeningLogDto.getPhq4())) {
            screeningLog.setPhq4score(screeningLogDto.getPhq4().getPhq4Score());
            screeningLog.setPhq4RiskLevel(screeningLogDto.getPhq4().getPhq4RiskLevel());
            screeningLog.setPhq4MentalHealth(screeningLogDto.getPhq4().getPhq4MentalHealth());
        }
        screeningLog.setSiteId(site.getId());
        screeningLog.setOperatingUnitId(site.getOperatingUnit().getId());
        screeningLog.setCountryId(site.getCountryId());
        screeningLog.setAccountId(site.getAccountId());
        screeningLog.setCountyId(site.getCountyId());
        screeningLog.setSubCountyId(site.getSubCountyId());
        screeningLog.setTenantId(site.getTenantId());
        screeningLog.setIsBeforeDiabetesDiagnosis(screeningLogDto.getGlucoseLog().getIsBeforeDiabetesDiagnosis());
        return screeningLog;
    }
    
    /**
     * <p>
     * Maps the screening log value with respect to screening log dto.
     * </p>
     *
     * @param screeningLogDto - screening log dto
     * @param screeningLog - entity
     * @return ScreeningLog - entity
     */
    public ScreeningLog screeningLogMapper(ScreeningLogDTO screeningLogDto, ScreeningLog screeningLog) {
        screeningLog.setNationalId(screeningLogDto.getBioData().getNationalId());
        screeningLog.setPhoneNumber(screeningLogDto.getBioData().getPhoneNumber());
        screeningLog.setLastName(screeningLogDto.getBioData().getLastName());
        screeningLog.setPhoneNumberCategory(screeningLogDto.getBioData().getPhoneNumberCategory());
        screeningLog.setMiddleName(screeningLogDto.getBioData().getMiddleName());
        screeningLog.setMiddleName(screeningLogDto.getBioData().getMiddleName());
        screeningLog.setFirstName(screeningLogDto.getBioData().getFirstName());
        screeningLog.setLandmark(screeningLogDto.getBioData().getLandmark());
        screeningLog.setPreferredName(screeningLogDto.getBioData().getPreferredName());
        screeningLog.setIdType(screeningLogDto.getBioData().getIdType());
        screeningLog.setOtherIdType(screeningLogDto.getBioData().getOtherIdType());
        return screeningLog;
    }
    
    /**
     * Maps patient tracker with screening log and site values.
     *
     * @param patientTracker - entity
     * @param screeningLog - screening log dto
     * @param site - entity
     * @return PatientTracker - entity
     */
    public PatientTracker mapPatientTracker(PatientTracker patientTracker, ScreeningLogDTO screeningLog,
        Site site) {
        patientTracker.setNationalId(screeningLog.getBioData().getNationalId());
        patientTracker.setFirstName(screeningLog.getBioData().getFirstName());
        patientTracker.setLastName(screeningLog.getBioData().getLastName());
        patientTracker.setDateOfBirth(screeningLog.getDateOfBirth());
        patientTracker.setPhoneNumber(screeningLog.getBioData().getPhoneNumber());
        patientTracker.setPatientStatus(Constants.SCREENED);
        patientTracker.setCountryId(screeningLog.getCountryId());
        patientTracker.setSiteId(site.getId());
        patientTracker.setOperatingUnitId(site.getOperatingUnit().getId());
        patientTracker.setAccountId(site.getAccountId());
        patientTracker.setTenantId(site.getTenantId());
        patientTracker.setAge(screeningLog.getBioMetrics().getAge());
        patientTracker.setGender(screeningLog.getBioMetrics().getGender());
        patientTracker.setIsRegularSmoker(screeningLog.getBioMetrics().getIsRegularSmoker());
        patientTracker.setHeight(screeningLog.getBioMetrics().getHeight());
        patientTracker.setWeight(screeningLog.getBioMetrics().getWeight());
        patientTracker.setBmi(screeningLog.getBioMetrics().getBmi());
        patientTracker.setIsScreening(Constants.BOOLEAN_FALSE);
        return patientTracker;
    }
    
    /**
     * Constructs screening log dto with old screening log dto.
     *
     * @param screeningLogDto - old screening log dto
     * @param constructedScreeningLogDto - screening log dto
     */
    public void constructScreeningLogDto(OldScreeningLogDTO screeningLogDto,
        ScreeningLogDTO constructedScreeningLogDto) {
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
    }

    /**
     * <p>
     * Maps the screeninglog data from bio metrics.
     * </p>
     *
     * @param screeningLog screening log entity
     * @param biometrics  BioMetricsDTO
     */
    public void mapBiometricsData(ScreeningLog screeningLog, BioMetricsDTO biometrics) {
        screeningLog.setGender(biometrics.getGender());
        screeningLog.setWeight(biometrics.getWeight());
        screeningLog.setPhysicallyActive(biometrics.getIsphysicallyActive());
        screeningLog.setAge(biometrics.getAge());
        screeningLog.setHeight(biometrics.getHeight());
        screeningLog.setIsRegularSmoker(biometrics.getIsRegularSmoker());
        screeningLog.setIsFamilyDiabetesHistory(biometrics.isFamilyDiabetesHistory());
        screeningLog.setBmi(biometrics.getBmi());
        screeningLog.setBeforeGestationalDiabetes(biometrics.isBeforeGestationalDiabetes());
    }

    /**
     * <p>
     * Maps the screeninglog data from bplog.
     * </p>
     *
     * @param screeningLog screeninglog entity
     * @param bplog  bplog entity
     */
    public void mapBpLog(ScreeningLog screeningLog, BpLog bplog) {
        screeningLog.setIsBeforeHtnDiagnosis(bplog.getIsBeforeHtnDiagnosis());
        screeningLog.setAvgDiastolic(bplog.getAvgDiastolic());
        screeningLog.setAvgSystolic(bplog.getAvgSystolic());
        screeningLog.setAvgPulse(bplog.getAvgPulse());
        screeningLog.setBpArm(bplog.getBpArm());
        screeningLog.setBpPosition(bplog.getBpPosition());
        screeningLog.setBpLogDetails(bplog.getBpLogDetails());
    }

    /**
     * <p>
     * Maps the screeninglog data from glucoselog.
     * </p>
     *
     * @param screeningLog screeninglog entity
     * @param glucoseLog  glucoseLog entity
     */
    public void mapGlucoseLog(ScreeningLog screeningLog, GlucoseLog glucoseLog) {
        screeningLog.setIsBeforeDiabetesDiagnosis(glucoseLog.getIsBeforeDiabetesDiagnosis());
        screeningLog.setGlucoseDateTime(glucoseLog.getGlucoseDateTime());
        screeningLog.setLastMealTime(glucoseLog.getLastMealTime());
        screeningLog.setGlucoseType(glucoseLog.getGlucoseType());
        screeningLog.setGlucoseUnit(glucoseLog.getGlucoseUnit());
        screeningLog.setGlucoseValue(glucoseLog.getGlucoseValue());
    }
    
}
