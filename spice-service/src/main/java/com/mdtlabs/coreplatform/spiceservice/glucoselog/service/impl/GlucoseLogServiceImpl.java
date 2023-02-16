package com.mdtlabs.coreplatform.spiceservice.glucoselog.service.impl;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.GlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientGlucoseLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.repository.GlucoseLogRepository;
import com.mdtlabs.coreplatform.spiceservice.glucoselog.service.GlucoseLogService;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;

/**
 * This class implements the GlucoseLogService interface and contains actual
 * business logic to perform operations on GlucoseLog entity.
 *
 * @since  Jun 30, 2022
 * @author Karthick Murugesan
 */
@Service
public class GlucoseLogServiceImpl implements GlucoseLogService {

    @Autowired
    private GlucoseLogRepository glucoseLogRepository;

    @Autowired
    private PatientSymptomService patientSymptomService;
    
    @Autowired
    private PatientTrackerService patientTrackerService;
    
    @Autowired
    private PatientTreatmentPlanService patientTreatmentPlanService; 

    /**
     * {@inheritDoc}
     */
    @Transactional
	public GlucoseLog addGlucoseLog(GlucoseLog glucoseLog, boolean isPatientTrackerUpdate) {

		if (Objects.isNull(glucoseLog)) {
			throw new BadRequestException(1000);
		}
		if (!Objects.isNull(glucoseLog.getGlucoseValue()) || !Objects.isNull(glucoseLog.getGlucoseType())
				|| !Objects.isNull(glucoseLog.getGlucoseDateTime()) || !Objects.isNull(glucoseLog.getLastMealTime())) {
			validateGlucoseLog(glucoseLog);
		}
		if (Objects.isNull(glucoseLog.getId()) && glucoseLog.isLatest()) {
			updateGlucoseLogLatestStatus(glucoseLog);
		}

		if (Objects.isNull(glucoseLog.getBgTakenOn())) {
			glucoseLog.setBgTakenOn(new Date());
		}
		glucoseLog.setAssessmentTenantId(UserSelectedTenantContextHolder.get());
		GlucoseLog glucoseLogResponse = glucoseLogRepository.save(glucoseLog);

		if (isPatientTrackerUpdate) {
			PatientTreatmentPlan patientTreatmentPlan = patientTreatmentPlanService
				.getPatientTreatmentPlan(glucoseLog.getPatientTrackId());
			Date nextBgAssessmentDate = null;
			if (!Objects.isNull(patientTreatmentPlan)) {
				nextBgAssessmentDate = patientTreatmentPlanService
					.getTreatmentPlanFollowupDate(patientTreatmentPlan.getBgCheckFrequency(), 
				    Constants.DEFAULT);
			}
			patientTrackerService.updatePatientTrackerForGlucoseLog(glucoseLog.getPatientTrackId(), 
				glucoseLog,
				nextBgAssessmentDate);
		}
		return glucoseLogResponse;
	}
	
    /**
     * {@inheritDoc}
     */
    public void validateGlucoseLog(GlucoseLog glucoseLog) {
        if (Objects.isNull(glucoseLog.getGlucoseValue()) || Objects.isNull(glucoseLog.getGlucoseType())
            || Objects.isNull(glucoseLog.getGlucoseDateTime()) || Objects.isNull(glucoseLog.getGlucoseUnit())) {
            throw new BadRequestException(7005);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void updateGlucoseLogLatestStatus(GlucoseLog glucoseLog) {
        List<GlucoseLog> glucoseLogs = glucoseLogRepository.getGlucoseLogLatestStatus(glucoseLog.getPatientTrackId());
        if (!Objects.isNull(glucoseLogs)) {
            glucoseLogs.stream().forEach(log -> log.setLatest(false));
            glucoseLogRepository.saveAll(glucoseLogs);
        }
    }

    /**
     * {@inheritDoc}
     */
    public GlucoseLog getGlucoseLogById(long glucoseLogId) {
        GlucoseLog glucoseLog = glucoseLogRepository.findById(glucoseLogId)
                .orElseThrow(() -> new DataNotFoundException(7004));
        if (Objects.isNull(glucoseLog)) {
            throw new DataNotFoundException(7004);
        }
        return glucoseLog;
    }

    /**
     * {@inheritDoc}
     */
    public GlucoseLog getGlucoseLogByPatientTrackId(long patientTrackId) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, Constants.MINUS_ONE);
        Date yesterday = cal.getTime();
        List<GlucoseLog> glucoseLogs = glucoseLogRepository.findByPatientTrackIdAndIsCreatedToday(patientTrackId, yesterday);
        return (null == glucoseLogs || glucoseLogs.isEmpty()) ? null : glucoseLogs.get(Constants.ZERO);
    }

    /**
     * {@inheritDoc}
     */
    public GlucoseLog getGlucoseLogByPatientTrackIdAndIsLatest(long patientTrackId, boolean isLatest) {
        return glucoseLogRepository.findByPatientTrackIdAndIsDeletedAndIsLatest(patientTrackId, Constants.BOOLEAN_FALSE,
                isLatest);
    }

    /**
     * {@inheritDoc}
     */
    public PatientGlucoseLogDTO getPatientGlucoseLogsWithSymptoms(RequestDTO requestData) {
        PatientGlucoseLogDTO glucoseLogsDto = new PatientGlucoseLogDTO();
        if (Objects.isNull(requestData.getPatientTrackId())) {
            throw new DataNotAcceptableException(1256);
        }
        Pageable pageable = Pagination.setPagination(requestData.getSkip(), requestData.getLimit());
        Page<GlucoseLog> glucoseLogs = glucoseLogRepository.getGlucoseLogs(requestData.getPatientTrackId(), pageable);

        if (!glucoseLogs.isEmpty() && requestData.isLatestRequired() && requestData.getSkip() == 0) {
            GlucoseLog latestGlucoseLog = glucoseLogs.toList().get(0);
            glucoseLogsDto.setTotal(glucoseLogRepository.totalGlucoseLogCount(requestData.getPatientTrackId()));
            glucoseLogsDto.setLatestGlucoseLog(new GlucoseLogDTO(latestGlucoseLog.getId(), latestGlucoseLog.getHba1c(),
                latestGlucoseLog.getHba1cUnit(), latestGlucoseLog.getGlucoseType(),
                latestGlucoseLog.getGlucoseValue(), latestGlucoseLog.getGlucoseDateTime(),
                latestGlucoseLog.getGlucoseUnit(), latestGlucoseLog.getCreatedAt()));
            List<PatientSymptom> patientSymptoms = patientSymptomService
                .getSymptomsByPatientTracker(requestData.getPatientTrackId());
            List<String> names = patientSymptoms.stream()
                .map(symptom -> !Objects.isNull(symptom.getOtherSymptom()) ? symptom.getOtherSymptom()
                : symptom.getName()).toList();
            glucoseLogsDto.getLatestGlucoseLog().setSymptomList(names);
        }
        setGlucoseLogList(requestData, glucoseLogs, glucoseLogsDto);
        glucoseLogsDto.setLimit(requestData.getLimit());
        glucoseLogsDto.setSkip(requestData.getSkip());
        List<Map<String, Object>> thresholds = new ArrayList<>();
        thresholds.add(Map.of(Constants.FBS, Constants.FBS_MMOL_L, Constants.RBS, Constants.RBS_MMOL_L, Constants.UNIT,
            Constants.GLUCOSE_UNIT_MMOL_L));
        thresholds.add(Map.of(Constants.FBS, Constants.FBS_MG_DL, Constants.RBS, Constants.RBS_MG_DL, Constants.UNIT,
            Constants.GLUCOSE_UNIT_MG_DL));

        glucoseLogsDto.setGlucoseThreshold(thresholds);

        return glucoseLogsDto;
    }
    
    /**
     * This method sets glucose log list.
     */
    private PatientGlucoseLogDTO setGlucoseLogList(RequestDTO requestData, Page<GlucoseLog> glucoseLogs, 
    	PatientGlucoseLogDTO glucoseLogsDto) {
    	if (!Objects.isNull(requestData.getSortField()) 
            && requestData.getSortField().equalsIgnoreCase(FieldConstants.BG_TAKEN_ON)) {
            List<GlucoseLog> glucoseLogList = glucoseLogs.stream().sorted((glucoselogOne,
                glucoselogTwo) -> glucoselogOne.getBgTakenOn().compareTo(glucoselogTwo.getBgTakenOn()))
                .collect(Collectors.toList());
            glucoseLogsDto.setGlucoseLogList(glucoseLogList.stream()
                .map(glucoselog -> new GlucoseLogDTO(glucoselog.getId(), glucoselog.getHba1c(),
                glucoselog.getHba1cUnit(), glucoselog.getGlucoseType(), glucoselog.getGlucoseValue(),
                glucoselog.getGlucoseDateTime(), glucoselog.getGlucoseUnit(),
                glucoselog.getCreatedAt()))
                .collect(Collectors.toList()));
        } else {
            glucoseLogsDto.setGlucoseLogList(glucoseLogs.toList().stream()
                .map(glucoselog -> new GlucoseLogDTO(glucoselog.getId(), glucoselog.getHba1c(),
                glucoselog.getHba1cUnit(), glucoselog.getGlucoseType(), glucoselog.getGlucoseValue(),
                glucoselog.getGlucoseDateTime(), glucoselog.getGlucoseUnit(), glucoselog.getCreatedAt()))
                .collect(Collectors.toList()));
        }
		return glucoseLogsDto;
    }

    @Override
    public GlucoseLog findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(Long patientTrackId,
            Boolean booleanFalse) {
        return glucoseLogRepository.findFirstByPatientTrackIdAndIsDeletedOrderByBgTakenOnDesc(patientTrackId,
                booleanFalse);
    }
}
