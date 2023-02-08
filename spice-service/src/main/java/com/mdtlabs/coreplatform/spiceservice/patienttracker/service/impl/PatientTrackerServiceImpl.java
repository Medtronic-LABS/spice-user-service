package com.mdtlabs.coreplatform.spiceservice.patienttracker.service.impl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.ConfirmDiagnosisDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.MyPatientListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientFilterDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientSortDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchPatientListDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.ConversionUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.repository.PatientTrackerRepository;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;

@Service
public class PatientTrackerServiceImpl implements PatientTrackerService {
    ModelMapper modelMapper = new ModelMapper();

    @Autowired
    private PatientTrackerRepository patientTrackerRepository;

    /**
     * {@inheritDoc}
     */
    public PatientTracker addOrUpdatePatientTracker(PatientTracker patientTracker) {
        if (Objects.isNull(patientTracker)) {
            throw new BadRequestException(1000);
        }
        if (!Objects.isNull(patientTracker.getPhoneNumber())
                && !CommonUtil.validatePhoneNumber(patientTracker.getPhoneNumber())) {
            throw new SpiceValidation(1254);
        }
        return patientTrackerRepository.save(patientTracker);
    }

    /**
     * {@inheritDoc}
     */
    public PatientTracker getPatientTrackerByNationalId(String nationalId) {
        return patientTrackerRepository.findByNationalIdIgnoreCase(nationalId);
    }

    /**
     * {@inheritDoc}
     */
    public PatientTracker getPatientTrackerById(long patientTrackerId) {
        PatientTracker patientTracker = patientTrackerRepository.findByIdAndIsDeleted(patientTrackerId,
                Constants.BOOLEAN_FALSE);
        if (Objects.isNull(patientTracker)) {
            throw new DataNotFoundException(1252);
        }
        return patientTracker;
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> listMyPatients(PatientRequestDTO patientRequestDTO) {

        Map<String, Object> responseMap = new HashMap<>();

        List<MyPatientListDTO> patientListDTO = new ArrayList<>();

        Pageable pageable = getSortingForPatients(patientRequestDTO);

        HashMap<String, String> filterMap = new HashMap<>();

        if (!Objects.isNull(patientRequestDTO.getPatientFilter())) {
            filterMap = getFiltersForPatients(patientRequestDTO);
        }

        Integer totalCount = null;

        if (patientRequestDTO.getSkip() == 0) {
            totalCount = patientTrackerRepository.getPatientsListCount(filterMap.get("medicalReviewStartDate"),
                    filterMap.get("medicalReviewEndDate"), filterMap.get("assessmentStartDate"),
                    filterMap.get("assessmentEndDate"),
                    (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getIsRedRiskPatient() : null),
                    (!filterMap.isEmpty() && !Objects.isNull(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                            ? Constants.CVD_RISK.get(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                            : null),
                    (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getScreeningReferral() : null),
                    patientRequestDTO.getIsLabtestReferred(), patientRequestDTO.getIsMedicationPrescribed(),
                    filterMap.get("patientStatusNotScreened"), filterMap.get("patientStatusEnrolled"),
                    filterMap.get("patientStatusNotEnrolled"));
        }

        Page<PatientTracker> patientTrackerList = patientTrackerRepository.getPatientsListWithPagination(
                filterMap.get("medicalReviewStartDate"), filterMap.get("medicalReviewEndDate"),
                filterMap.get("assessmentStartDate"), filterMap.get("assessmentEndDate"),
                (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getIsRedRiskPatient() : null),
                (!filterMap.isEmpty() && !Objects.isNull(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                        ? Constants.CVD_RISK.get(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                        : null),
                (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getScreeningReferral() : null),
                patientRequestDTO.getIsLabtestReferred(), patientRequestDTO.getIsMedicationPrescribed(),
                filterMap.get("patientStatusNotScreened"), filterMap.get("patientStatusEnrolled"),
                filterMap.get("patientStatusNotEnrolled"), pageable);
        List<PatientTracker> patientList = patientTrackerList.stream().collect(Collectors.toList());
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        MyPatientListDTO patientDTO = null;
        for (PatientTracker patientTracker : patientList) {
            patientDTO = new MyPatientListDTO();
            modelMapper.map(patientTracker, patientDTO);
            if (!Objects.isNull(patientTracker.getEnrollmentAt())) {
                patientDTO.setAge(
                        ConversionUtil.calculatePatientAge(patientDTO.getAge(), patientTracker.getEnrollmentAt()));
            } else if (!Objects.isNull(patientTracker.getCreatedAt())) {
                patientDTO
                        .setAge(ConversionUtil.calculatePatientAge(patientDTO.getAge(), patientTracker.getCreatedAt()));
            }
            patientListDTO.add(patientDTO);
        }
        responseMap.put(Constants.PATIENT_LIST, patientListDTO);
        responseMap.put(Constants.TOTAL_COUNT, totalCount);
        return responseMap;

    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> searchPatients(PatientRequestDTO patientRequestDTO) {

        Map<String, Object> responseMap = new HashMap<>();

        List<SearchPatientListDTO> patientListDTO = new ArrayList<>();
        if (Objects.isNull(patientRequestDTO.getSearchId()) || StringUtils.isEmpty(patientRequestDTO.getSearchId())) {
            throw new DataNotAcceptableException(1005);
        }

        if (CommonUtil.validatePatientSearchData(Arrays.asList(patientRequestDTO.getSearchId()))) {
            return responseMap;
        }

        String nationalId = patientRequestDTO.getSearchId();
        String programId = patientRequestDTO.getSearchId().matches("[0-9]+")
                ? patientRequestDTO.getSearchId().toLowerCase()
                : null;
        if (Objects.isNull(programId)) {
            nationalId = patientRequestDTO.getSearchId().toLowerCase();
        }
        Long tenantId = (!Objects.isNull(patientRequestDTO.getIsSearchUserOrgPatient())
                && patientRequestDTO.getIsSearchUserOrgPatient()) ? patientRequestDTO.getTenantId() : null;

        Pageable pageable = getSortingForPatients(patientRequestDTO);

        HashMap<String, String> filterMap = new HashMap<>();

        if (!Objects.isNull(patientRequestDTO.getPatientFilter())) {
            filterMap = getFiltersForPatients(patientRequestDTO);
        }

        Integer totalCount = null;

        if (patientRequestDTO.getSkip() == 0) {
            totalCount = patientTrackerRepository.getSearchPatientsCount(tenantId,
                    patientRequestDTO.getOperatingUnitId(), filterMap.get("medicalReviewStartDate"),
                    filterMap.get("medicalReviewEndDate"), filterMap.get("assessmentStartDate"),
                    filterMap.get("assessmentEndDate"),
                    (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getIsRedRiskPatient() : null),
                    (!filterMap.isEmpty() && !Objects.isNull(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                            ? Constants.CVD_RISK.get(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                            : null),
                    (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getScreeningReferral() : null),
                    patientRequestDTO.getIsLabtestReferred(), patientRequestDTO.getIsMedicationPrescribed(),
                    filterMap.get("patientStatusNotScreened"), filterMap.get("patientStatusEnrolled"),
                    filterMap.get("patientStatusNotEnrolled"), nationalId, programId);

        }

        Page<PatientTracker> patientTrackerList = patientTrackerRepository.searchPatientsWithPagination(tenantId,
                patientRequestDTO.getOperatingUnitId(), filterMap.get("medicalReviewStartDate"),
                filterMap.get("medicalReviewEndDate"), filterMap.get("assessmentStartDate"),
                filterMap.get("assessmentEndDate"),
                (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getIsRedRiskPatient() : null),
                (!filterMap.isEmpty() && !Objects.isNull(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                        ? Constants.CVD_RISK.get(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                        : null),
                (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getScreeningReferral() : null),
                patientRequestDTO.getIsLabtestReferred(), patientRequestDTO.getIsMedicationPrescribed(),
                filterMap.get("patientStatusNotScreened"), filterMap.get("patientStatusEnrolled"),
                filterMap.get("patientStatusNotEnrolled"), nationalId, programId, pageable);
        List<PatientTracker> patientList = patientTrackerList.stream().collect(Collectors.toList());
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        SearchPatientListDTO patientDTO = null;
        for (PatientTracker patientTracker : patientList) {
            patientDTO = new SearchPatientListDTO();
            modelMapper.map(patientTracker, patientDTO);
            if (!Objects.isNull(patientTracker.getEnrollmentAt())) {
                patientDTO.setAge(
                        ConversionUtil.calculatePatientAge(patientDTO.getAge(), patientTracker.getEnrollmentAt()));
            } else if (!Objects.isNull(patientTracker.getCreatedAt())) {
                patientDTO
                        .setAge(ConversionUtil.calculatePatientAge(patientDTO.getAge(), patientTracker.getCreatedAt()));
            }
            patientListDTO.add(patientDTO);
        }
        responseMap.put(Constants.PATIENT_LIST, patientListDTO);
        responseMap.put(Constants.TOTAL_COUNT, totalCount);
        return responseMap;

    }

    /**
     * Sorting conditions for patient list
     * 
     * @param patientRequestDTO
     * @return Pageable
     */
    public Pageable getSortingForPatients(PatientRequestDTO patientRequestDTO) {

        PatientSortDTO patientSortDTO = patientRequestDTO.getPatientSort();
        Pageable pageable = null;
        List<Sort.Order> sorts = new ArrayList<>();
        if (!Objects.isNull(patientSortDTO)) {

            if (!Objects.isNull(patientSortDTO.getIsRedRisk())) {
                if (patientSortDTO.getIsRedRisk()) {
                    sorts.add(new Sort.Order(Sort.Direction.DESC, FieldConstants.IS_RED_RISK_PATIENT));
                } else {
                    sorts.add(new Sort.Order(Sort.Direction.ASC, FieldConstants.IS_RED_RISK_PATIENT));
                }
            }

            if (!Objects.isNull(patientSortDTO.getIsLatestAssessment())) {
                if (patientSortDTO.getIsLatestAssessment()) {
                    sorts.add(new Sort.Order(Sort.Direction.DESC, FieldConstants.LAST_ASSESSMENT_DATE));
                } else {
                    sorts.add(new Sort.Order(Sort.Direction.ASC, FieldConstants.LAST_ASSESSMENT_DATE));
                }
            }

            if (!Objects.isNull(patientSortDTO.getIsMedicalReviewDueDate())) {
                if (patientSortDTO.getIsMedicalReviewDueDate()) {
                    sorts.add(new Sort.Order(Sort.Direction.DESC, FieldConstants.NEXT_MEDICAL_REVIEW_DATE));
                } else {
                    sorts.add(new Sort.Order(Sort.Direction.ASC, FieldConstants.NEXT_MEDICAL_REVIEW_DATE));
                }
            }

            if (!Objects.isNull(patientSortDTO.getIsHighLowBp())) {
                if (patientSortDTO.getIsHighLowBp()) {
                    sorts.add(new Sort.Order(Sort.Direction.DESC, FieldConstants.AVG_SYSTOLIC));
                } else {
                    sorts.add(new Sort.Order(Sort.Direction.ASC, FieldConstants.AVG_SYSTOLIC));
                }
            }

            if (!Objects.isNull(patientSortDTO.getIsHighLowBg())) {
                if (patientSortDTO.getIsHighLowBg()) {
                    sorts.add(new Sort.Order(Sort.Direction.DESC, FieldConstants.GLUCOSE_VALUE));
                } else {
                    sorts.add(new Sort.Order(Sort.Direction.ASC, FieldConstants.GLUCOSE_VALUE));
                }
            }

            if (!Objects.isNull(patientSortDTO.getIsAssessmentDueDate())) {
                if (patientSortDTO.getIsAssessmentDueDate()) {
                    sorts.add(new Sort.Order(Sort.Direction.DESC, FieldConstants.NEXT_BP_ASSESSMENT_DATE));
                } else {
                    sorts.add(new Sort.Order(Sort.Direction.ASC, FieldConstants.NEXT_BP_ASSESSMENT_DATE));
                }
            }

            if (!Objects.isNull(patientSortDTO.getIsUpdated())) {
                if (patientSortDTO.getIsUpdated()) {
                    sorts.add(new Sort.Order(Sort.Direction.DESC, FieldConstants.UPDATED_AT));
                } else {
                    sorts.add(new Sort.Order(Sort.Direction.ASC, FieldConstants.UPDATED_AT));
                }
            }

            if (!Objects.isNull(patientSortDTO.getIsCvdRisk())) {
                if (patientSortDTO.getIsCvdRisk()) {
                    sorts.add(new Sort.Order(Sort.Direction.DESC, FieldConstants.CVD_RISK_SCORE));
                } else {
                    sorts.add(new Sort.Order(Sort.Direction.ASC, FieldConstants.CVD_RISK_SCORE));
                }
            }

            if (sorts.isEmpty()) {
                sorts.add(new Sort.Order(Sort.Direction.DESC, FieldConstants.UPDATED_AT));
            }
        }

        pageable = Pagination.setPagination(patientRequestDTO.getSkip(), patientRequestDTO.getLimit(), sorts);
        return pageable;

    }

    /**
     * Filter conditions for patients
     * 
     * @param patientRequestDTO
     * @return HashMap
     */
    public HashMap<String, String> getFiltersForPatients(PatientRequestDTO patientRequestDTO) {

        HashMap<String, String> map = new HashMap<>();

        PatientFilterDTO patientFilterDTO = patientRequestDTO.getPatientFilter();

        if (!Objects.isNull(patientFilterDTO)) {

            HashMap<String, String> datesMap = getTodayAndTomorrowDate();

            if (!Objects.isNull(patientFilterDTO.getScreeningReferral()) && patientFilterDTO.getScreeningReferral()) {
                map.put("patientStatusNotScreened", Constants.SCREENED);
            }

            if (!Objects.isNull(patientFilterDTO.getPatientStatus())
                    && !patientFilterDTO.getPatientStatus().isBlank()) {
                if (patientFilterDTO.getPatientStatus().equalsIgnoreCase("enrolled")) {
                    map.put("patientStatusEnrolled", "ENROLLED");
                } else {
                    map.put("patientStatusNotEnrolled", "ENROLLED");
                }
            }

            if (!Objects.isNull(patientFilterDTO.getMedicalReviewDate())) {
                if (patientFilterDTO.getMedicalReviewDate().equalsIgnoreCase("today")) {
                    map.put("medicalReviewStartDate", datesMap.get("todayStartDate"));
                    map.put("medicalReviewEndDate", datesMap.get("todayEndDate"));
                }
                if (patientFilterDTO.getMedicalReviewDate().equalsIgnoreCase("tomorrow")) {
                    map.put("medicalReviewStartDate", datesMap.get("tomorrowStartDate"));
                    map.put("medicalReviewEndDate", datesMap.get("tomorrowEndDate"));
                }
            }

            if (!Objects.isNull(patientFilterDTO.getAssessmentDate())) {
                if (patientFilterDTO.getAssessmentDate().equalsIgnoreCase("today")) {
                    map.put("assessmentStartDate", datesMap.get("todayStartDate"));
                    map.put("assessmentEndDate", datesMap.get("todayEndDate"));
                }
                if (patientFilterDTO.getAssessmentDate().equalsIgnoreCase("tomorrow")) {
                    map.put("assessmentStartDate", datesMap.get("tomorrowStartDate"));
                    map.put("assessmentEndDate", datesMap.get("tomorrowEndDate"));
                }
            }

        }

        return map;
    }

    /**
     * Get today and tomorrow date in UTC time zone
     * 
     * @return HashMap
     */
    public HashMap<String, String> getTodayAndTomorrowDate() {

        HashMap<String, String> datesMap = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSxxx");
        // Today date
        LocalDate today = LocalDate.now();

        // Start date time of today
        ZonedDateTime zonedDateTime = today.atStartOfDay(ZoneId.systemDefault());
        ZonedDateTime zonedDateTimeUTC = zonedDateTime.withZoneSameInstant(ZoneId.of(Constants.TIMEZONE_UTC));
        datesMap.put("todayStartDate", zonedDateTimeUTC.format(formatter));

        // End date time of today
        zonedDateTime = zonedDateTime.plusDays(1).minusSeconds(1);
        zonedDateTimeUTC = zonedDateTime.withZoneSameInstant(ZoneId.of(Constants.TIMEZONE_UTC));
        datesMap.put("todayEndDate", zonedDateTimeUTC.format(formatter));

        // Tomorrow date
        LocalDate tomorrow = today.plusDays(1);
        Logger.logInfo("tomorrowDate: " + tomorrow);

        // Start date time of tomorrow
        zonedDateTime = tomorrow.atStartOfDay(ZoneId.systemDefault());
        zonedDateTimeUTC = zonedDateTime.withZoneSameInstant(ZoneId.of(Constants.TIMEZONE_UTC));
        datesMap.put("tomorrowStartDate", zonedDateTimeUTC.format(formatter));

        // End date time of tomorrow
        zonedDateTime = zonedDateTime.plusDays(1).minusSeconds(1);
        zonedDateTimeUTC = zonedDateTime.withZoneSameInstant(ZoneId.of(Constants.TIMEZONE_UTC));
        datesMap.put("tomorrowEndDate", zonedDateTimeUTC.format(formatter));
        Logger.logInfo("dates json: " + datesMap);

        return datesMap;
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> patientAdvanceSearch(PatientRequestDTO patientRequestDTO) {

        Map<String, Object> responseMap = new HashMap<>();

        List<MyPatientListDTO> patientListDTO = new ArrayList<>();

//		if (Objects.isNull(patientRequestDTO.getFirstName()) && Objects.isNull(patientRequestDTO.getLastName())
//				&& Objects.isNull(patientRequestDTO.getPhoneNumber())) {
//			throw new DataNotAcceptableException(4006);
//		}

        boolean isInvalidData = CommonUtil.validatePatientSearchData(Arrays.asList(patientRequestDTO.getFirstName(),
                patientRequestDTO.getLastName(), patientRequestDTO.getPhoneNumber()));

        if (isInvalidData) {
            throw new DataNotAcceptableException(1255);
        }

        Pageable pageable = getSortingForPatients(patientRequestDTO);

        HashMap<String, String> filterMap = new HashMap<>();

        if (!Objects.isNull(patientRequestDTO.getPatientFilter())) {
            filterMap = getFiltersForPatients(patientRequestDTO);
        }

        Integer totalCount = null;
        Long countryId = null;
        if (patientRequestDTO.isGlobally()) {
            countryId = UserContextHolder.getUserDto().getCountry().getId();
        }

        if (patientRequestDTO.getSkip() == 0) {
            totalCount = patientTrackerRepository.getPatientsWithAdvanceSearchCount(patientRequestDTO.getFirstName(),
                    patientRequestDTO.getLastName(), patientRequestDTO.getPhoneNumber(),
                    filterMap.get("medicalReviewStartDate"), filterMap.get("medicalReviewEndDate"),
                    filterMap.get("assessmentStartDate"), filterMap.get("assessmentEndDate"),
                    (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getIsRedRiskPatient() : null),
                    (!filterMap.isEmpty() && !Objects.isNull(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                            ? Constants.CVD_RISK.get(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                            : null),
                    (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getScreeningReferral() : null),
                    filterMap.get("patientStatusNotScreened"), filterMap.get("patientStatusEnrolled"),
                    filterMap.get("patientStatusNotEnrolled"), patientRequestDTO.getIsLabtestReferred(),
                    patientRequestDTO.getIsMedicationPrescribed(), countryId, patientRequestDTO.getOperatingUnitId(),
                    Constants.BOOLEAN_FALSE);
        }

        // TODO:: isGlobally condition

        Page<PatientTracker> patientTrackerList = patientTrackerRepository.getPatientsWithAdvanceSearch(
                patientRequestDTO.getFirstName(), patientRequestDTO.getLastName(), patientRequestDTO.getPhoneNumber(),
                filterMap.get("medicalReviewStartDate"), filterMap.get("medicalReviewEndDate"),
                filterMap.get("assessmentStartDate"), filterMap.get("assessmentEndDate"),
                (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getIsRedRiskPatient() : null),
                (!filterMap.isEmpty() && !Objects.isNull(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                        ? Constants.CVD_RISK.get(patientRequestDTO.getPatientFilter().getCvdRiskLevel())
                        : null),
                (!filterMap.isEmpty() ? patientRequestDTO.getPatientFilter().getScreeningReferral() : null),
                filterMap.get("patientStatusNotScreened"), filterMap.get("patientStatusEnrolled"),
                filterMap.get("patientStatusNotEnrolled"), patientRequestDTO.getIsLabtestReferred(),
                patientRequestDTO.getIsMedicationPrescribed(), countryId, patientRequestDTO.getOperatingUnitId(),
                Constants.BOOLEAN_FALSE, pageable);

        List<PatientTracker> patientList = patientTrackerList.stream().collect(Collectors.toList());
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        MyPatientListDTO patientDTO = null;
        for (PatientTracker patientTracker : patientList) {
            patientDTO = new MyPatientListDTO();
            modelMapper.map(patientTracker, patientDTO);
            if (!Objects.isNull(patientTracker.getEnrollmentAt())) {
                patientDTO.setAge(
                        ConversionUtil.calculatePatientAge(patientDTO.getAge(), patientTracker.getEnrollmentAt()));
            } else if (!Objects.isNull(patientTracker.getCreatedAt())) {
                patientDTO
                        .setAge(ConversionUtil.calculatePatientAge(patientDTO.getAge(), patientTracker.getCreatedAt()));
            }
            patientListDTO.add(patientDTO);
        }

        responseMap.put(Constants.PATIENT_LIST, patientListDTO);
        responseMap.put(Constants.TOTAL_COUNT, totalCount);

        return responseMap;

    }

    /**
     * {@inheritDoc}
     */
    public void updatePatientTrackerLabtestReferral(long patientTrackId, Long tenantId, boolean isLabTestReferred) {
        patientTrackerRepository.updatePatientTrackerLabtestReferral(patientTrackId, tenantId, isLabTestReferred);
    }

    // public void setPHQ4Score(PatientTracker patientTracker, MentalHealthDTO
    // mentalHealth) {
    // patientTracker.setPhq4FirstScore(Constants.ZERO);
    // patientTracker.setPhq4SecondScore(Constants.ZERO);
    // if (!Objects.isNull(mentalHealth)) {
    // for (MentalHealthDetails mentalHealthDetails :
    // mentalHealth.getPhq4MentalHealth()) {
    // if (mentalHealthDetails.getDisplayOrder() == Constants.ONE
    // || mentalHealthDetails.getDisplayOrder() == Constants.TWO) {
    // patientTracker
    // .setPhq4FirstScore(patientTracker.getPhq4FirstScore() +
    // mentalHealthDetails.getScore());
    // } else if (mentalHealthDetails.getDisplayOrder() == Constants.THREE
    // || mentalHealthDetails.getDisplayOrder() == Constants.FOUR) {
    // patientTracker
    // .setPhq4SecondScore(patientTracker.getPhq4SecondScore() +
    // mentalHealthDetails.getScore());
    // }
    // }
    // }
    // }

    // public MentalHealth createMentalHealth(MentalHealth mentalHealth,
    // PatientTracker patientTracker) {
    // updateLatestMentalHealth(patientTracker);
    // // mentalHealth.setPatientTracker(patientTracker);
    // mentalHealth.setIsLatest(true);
    // return mentalHealthRepository.save(mentalHealth);
    // }

    // private void updateLatestMentalHealth(PatientTracker patientTracker) {
    // // MentalHealth mentalHealth =
    // mentalHealthRepository.findByPatientTrackerAndIsLatest(patientTracker,
    // true);
    // // if (!Objects.isNull(mentalHealth)) {
    // // mentalHealth.setIsLatest(false);
    // // mentalHealthRepository.save(mentalHealth);
    // // }
    // }

    @Override
    public void updatePatientTrackerForBpLog(long patientTrackerId, BpLog bpLog, Date nextBpAssessmentDate) {
        PatientTracker patientTracker = patientTrackerRepository.findById(patientTrackerId).get();
        validateBpLogData(bpLog, patientTracker);
        if (!Objects.isNull(nextBpAssessmentDate)) {
            patientTracker.setNextBpAssessmentDate(nextBpAssessmentDate);
        }
        patientTracker.setLastAssessmentDate(new Date());
        if (!Objects.isNull(bpLog.getRiskLevel()) && !bpLog.getRiskLevel().isBlank()) {
            patientTracker.setRiskLevel(bpLog.getRiskLevel());
        }
        patientTracker.setTenantId(bpLog.getTenantId());
        patientTracker.setRedRiskPatient(bpLog.isRedRiskPatient());
        patientTracker.setRegularSmoker(bpLog.isRegularSmoker());
        patientTrackerRepository.save(patientTracker);
    }

    /**
     * Validates bp log data and update patientTracker.
     *
     * @param bpLog - entity
     * @param patientTracker - entity
     */
    private void validateBpLogData(BpLog bpLog, PatientTracker patientTracker) {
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
        if (!Objects.isNull(bpLog.getCvdRiskLevel())) {
            patientTracker.setCvdRiskLevel(bpLog.getCvdRiskLevel());
        }
        if (!Objects.isNull(bpLog.getCvdRiskScore())) {
            patientTracker.setCvdRiskScore(bpLog.getCvdRiskScore());
        }
    }

    @Override
    public void updatePatientTrackerForGlucoseLog(long patientTrackerId, GlucoseLog glucoseLog,
            Date nextBgAssessmentDate) {
        PatientTracker patientTracker = patientTrackerRepository.findById(patientTrackerId).get();
        if (!Objects.isNull(glucoseLog.getGlucoseValue())) {
            patientTracker.setGlucoseValue(glucoseLog.getGlucoseValue());
        }
        if (!Objects.isNull(glucoseLog.getGlucoseType())) {
            patientTracker.setGlucoseType(glucoseLog.getGlucoseType());
        }
        if (!Objects.isNull(glucoseLog.getGlucoseUnit())) {
            patientTracker.setGlucoseUnit(glucoseLog.getGlucoseUnit());
        }
        if (!Objects.isNull(nextBgAssessmentDate)) {
            patientTracker.setNextBgAssessmentDate(nextBgAssessmentDate);
        }

        patientTrackerRepository.save(patientTracker);

    }

    /**
     * {@inheritDoc}
     */
    public PatientTracker findByNationalIdIgnoreCase(String nationalId) {
        return patientTrackerRepository.findByNationalIdIgnoreCase(nationalId);
    }

    public void updateRedRiskPatientStatus(long patientTrackerId, boolean status) {
        patientTrackerRepository.updateRedRiskPatientStatus(patientTrackerId, status);
    }

    /**
     * {@inheritDoc}
     */
    public ConfirmDiagnosisDTO updateConfirmDiagnosis(ConfirmDiagnosisDTO confirmDiagnosis) {
        PatientTracker patientTracker = getPatientTrackerById(confirmDiagnosis.getPatientTrackId());
        patientTracker.setConfirmDiagnosis(confirmDiagnosis.getConfirmDiagnosis());
        patientTracker.setDiagnosisComments(confirmDiagnosis.getDiagnosisComments());
        patientTracker.setIsConfirmDiagnosis(Constants.BOOLEAN_TRUE);
        patientTracker.setTenantId(UserSelectedTenantContextHolder.get());
        patientTrackerRepository.save(patientTracker);
        confirmDiagnosis.setIsConfirmDiagnosis(Constants.BOOLEAN_TRUE);
        return confirmDiagnosis;
    }

    /**
     * Update fill prescription details in patienttracker
     *
     * @param id                     PatientTrackId
     * @param isMedicationPrescribed isMedicationPrescribed field
     * @author Niraimathi S
     */
    public void updateForFillPrescription(Long id, boolean isMedicationPrescribed, Date lastAssessmentDate,
            Date nextMedicalReviewDate) {

        PatientTracker patientTracker = patientTrackerRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException(1252));
        patientTracker.setMedicationPrescribed(isMedicationPrescribed);
        if (!Objects.isNull(lastAssessmentDate)) {
            patientTracker.setLastAssessmentDate(lastAssessmentDate);
        }
        if (!Objects.isNull(nextMedicalReviewDate)) {
            patientTracker.setNextMedicalReviewDate(nextMedicalReviewDate);
        }
        if (isMedicationPrescribed) {
            patientTracker.setLastMedicationPrescribedDate(new Date());
        }
//		patientTrackerRepository.updateForFillPrescription(id, isMedicationPrescribed);
        patientTrackerRepository.save(patientTracker);
    }

    /**
     * {@inheritDoc}
     */
    public PatientTracker getPatientTrackerByIdAndStatus(Long id, Long tenantId, String status) {
        return patientTrackerRepository.getPatientTracker(id, status, tenantId);
    }
}
