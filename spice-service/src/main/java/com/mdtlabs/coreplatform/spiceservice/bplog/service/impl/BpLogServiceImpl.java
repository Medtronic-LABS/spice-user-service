package com.mdtlabs.coreplatform.spiceservice.bplog.service.impl;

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

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.BpLogDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientBpLogsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.common.util.ConversionUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceservice.bplog.repository.BpLogRepository;
import com.mdtlabs.coreplatform.spiceservice.bplog.service.BpLogService;
import com.mdtlabs.coreplatform.spiceservice.patientsymptom.service.PatientSymptomService;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;

/**
 * This class implements the BpLogService interface and contains actual business
 * logic to perform operations on BpLog entity.
 *
 * @author Karthick Murugesan
 */
@Service
public class BpLogServiceImpl implements BpLogService {

    @Autowired
    private BpLogRepository bpLogRepository;

    @Autowired
    private PatientSymptomService patientSymptomService;

    @Autowired
    private PatientTrackerService patientTrackerService;

    @Autowired
    private PatientTreatmentPlanService patientTreatmentPlanService;

    /**
     * {@inheritDoc}
     */
    public BpLog addBpLog(BpLog bpLog, boolean isPatientTrackerUpdate) {
        if (Objects.isNull(bpLog)) {
            throw new BadRequestException(1000);
        } else {
            Long userTenantId = UserSelectedTenantContextHolder.get();
            if (Objects.isNull(bpLog.getId()) && bpLog.isLatest()) {
                updateBpLogLatestStatus(bpLog);
            }
            if (!Objects.isNull(bpLog.getUnitMeasurement())
                    && bpLog.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
                bpLog = convertBpLogUnits(bpLog, UnitConstants.METRIC);
            }
            if (Objects.isNull(bpLog.getBpTakenOn())) {
                bpLog.setBpTakenOn(new Date());
            }
            bpLog.setAssessmentTenantId(userTenantId);
            BpLog bpLogResponce = bpLogRepository.save(bpLog);
            if (isPatientTrackerUpdate) {
                PatientTreatmentPlan patientTreatmentPlan = patientTreatmentPlanService
                        .getPatientTreatmentPlan(bpLog.getPatientTrackId());
                Date nextBpAssessmentDate = null;
                if (!Objects.isNull(patientTreatmentPlan)) {
                    nextBpAssessmentDate = patientTreatmentPlanService.getTreatmentPlanFollowupDate(
                            patientTreatmentPlan.getBpCheckFrequency(), Constants.DEFAULT);
                }
                patientTrackerService.updatePatientTrackerForBpLog(bpLog.getPatientTrackId(), bpLog,
                        nextBpAssessmentDate);
            }
            return bpLogResponce;
        }
    }

    /**
     * {@inheritDoc}
     */
    public BpLog convertBpLogUnits(BpLog bpLog, String unit) {
        if (!Objects.isNull(bpLog.getHeight())) {
            bpLog.setHeight(ConversionUtil.convertHeight(bpLog.getHeight(), unit));
        }
        if (!Objects.isNull(bpLog.getWeight())) {
            bpLog.setWeight(ConversionUtil.convertWeight(bpLog.getWeight(), unit));
        }
        if (!Objects.isNull(bpLog.getTemperature())) {
            bpLog.setTemperature(ConversionUtil.convertTemperature(bpLog.getTemperature(), unit));
        }
        return bpLog;
    }

    /**
     * {@inheritDoc}
     */
    public void updateBpLogLatestStatus(BpLog bpLog) {
        bpLogRepository.updateBpLogLatestStatus(bpLog.getPatientTrackId(), false);
    }

    /**
     * {@inheritDoc}
     */
    public BpLog getBpLogByPatientTrackId(long patientTrackId) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, Constants.MINUS_ONE);
        Date yesterday = cal.getTime();
        List<BpLog> bpLogs = bpLogRepository.findByPatientTrackIdAndIsCreatedToday(patientTrackId, yesterday);
        if(Objects.isNull(bpLogs) || bpLogs.isEmpty()) {
        	return null;
        }
        return (Objects.isNull(bpLogs) || bpLogs.isEmpty()) ? null : bpLogs.get(Constants.ZERO);
    }

    /**
     * {@inheritDoc}
     */
    public BpLog getBpLogByPatientTrackIdAndIsLatest(long patientTrackId, boolean isLatest) {
        return bpLogRepository.findBypatientTrackIdAndIsDeletedAndIsLatest(patientTrackId, Constants.BOOLEAN_FALSE,
                isLatest);

    }

    /**
     * {@inheritDoc}
     */
    public PatientBpLogsDTO getPatientBpLogsWithSymptoms(RequestDTO requestData) {
        PatientBpLogsDTO bpLogsDTO = new PatientBpLogsDTO();
        if (Objects.isNull(requestData.getPatientTrackId())) {
            throw new DataNotFoundException(1252);
        }
        Pageable pageable = Pagination.setPagination(requestData.getSkip(), requestData.getLimit());
        Page<BpLog> bplogs = bpLogRepository.getBpLogs(requestData.getPatientTrackId(), pageable);

        if (!bplogs.isEmpty() && requestData.isLatestRequired() && requestData.getSkip() == 0) {
            BpLog latestBpLog = bplogs.toList().get(0);
            bpLogsDTO.setTotal(bpLogRepository.totalBpLogCount(requestData.getPatientTrackId()));
            bpLogsDTO.setLatestBpLog(new BpLogDTO(latestBpLog.getId(), latestBpLog.getAvgSystolic(),
                    latestBpLog.getAvgDiastolic(), latestBpLog.getAvgPulse(), latestBpLog.getCreatedAt()));
            List<PatientSymptom> patientSymptoms = patientSymptomService
                    .getSymptomsByPatientTracker(requestData.getPatientTrackId());
            List<String> names = patientSymptoms.stream()
                    .map(symptom -> !Objects.isNull(symptom.getOtherSymptom()) ? symptom.getOtherSymptom()
                            : symptom.getName())
                    .collect(Collectors.toList());
            bpLogsDTO.getLatestBpLog().setSymptomList(names);
        }
        if (!Objects.isNull(requestData.getSortField())) {
            if (requestData.getSortField().equalsIgnoreCase(FieldConstants.BP_TAKEN_ON)) {
                // Sort by patient bplog data to ascending order
                List<BpLog> bplogList = bplogs.stream()
                        .sorted((bplogOne, bplogTwo) -> bplogOne.getBpTakenOn().compareTo(bplogTwo.getBpTakenOn()))
                        .collect(Collectors.toList());
                bpLogsDTO.setBpLogList(bplogList
                        .stream().map(bplog -> new BpLogDTO(bplog.getId(), bplog.getAvgSystolic(),
                                bplog.getAvgDiastolic(), bplog.getAvgPulse(), bplog.getCreatedAt()))
                        .collect(Collectors.toList()));
            }
        } else {
            bpLogsDTO.setBpLogList(bplogs
                    .toList().stream().map(bplog -> new BpLogDTO(bplog.getId(), bplog.getAvgSystolic(),
                            bplog.getAvgDiastolic(), bplog.getAvgPulse(), bplog.getCreatedAt()))
                    .collect(Collectors.toList()));
        }
        bpLogsDTO.setLimit(requestData.getLimit());
        bpLogsDTO.setSkip(requestData.getSkip());
        bpLogsDTO.setBpThreshold(Map.of(Constants.SYSTOLIC, Constants.BP_THRESHOLD_SYSTOLIC, Constants.DIASTOLIC,
                Constants.BP_THRESHOLD_DIASTOLIC));
        return bpLogsDTO;
    }

    @Override
    public BpLog findFirstByPatientTrackIdAndIsDeletedOrderByBpTakenOnDesc(Long patientTrackId, Boolean booleanFalse) {
        return bpLogRepository.findFirstByPatientTrackIdAndIsDeletedOrderByBpTakenOnDesc(patientTrackId, booleanFalse);
    }
}
