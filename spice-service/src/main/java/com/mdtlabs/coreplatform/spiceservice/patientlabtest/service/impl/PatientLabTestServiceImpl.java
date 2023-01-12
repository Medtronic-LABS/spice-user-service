package com.mdtlabs.coreplatform.spiceservice.patientlabtest.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.GetRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PatientLabTestResultResponseDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ReviewerDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTreatmentPlan;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientVisit;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.spiceservice.ApiInterface;
import com.mdtlabs.coreplatform.spiceservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceservice.patienttracker.service.PatientTrackerService;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestRepository;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.repository.PatientLabTestResultRepository;
import com.mdtlabs.coreplatform.spiceservice.patientlabtest.service.PatientLabTestService;
import com.mdtlabs.coreplatform.spiceservice.patienttreatmentplan.service.PatientTreatmentPlanService;
import com.mdtlabs.coreplatform.spiceservice.patientvisit.service.PatientVisitService;

/**
 * This class implements the PatientLabTestService class and contains business
 * logic for the operations of PatientLabTest Entity.
 *
 * @author Niraimathi S
 */
@Service
public class PatientLabTestServiceImpl implements PatientLabTestService {

    @Autowired
    private PatientLabTestRepository patientLabTestRepository;

    @Autowired
    private PatientVisitService patientVisitService;

    @Autowired
    private PatientLabTestResultRepository patientLabTestResultRepository;

    @Autowired
    private PatientTrackerService patientTrackerService;

    @Autowired
    private ApiInterface apiInterface;

    @Autowired
    private UserApiInterface userApiInterface;

    @Autowired
    private PatientTreatmentPlanService patientTreatmentPlanService;

    private ModelMapper mapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    public List<PatientLabTest> createPatientLabTest(PatientLabTestRequestDTO requestData) {
        validateRequestData(requestData);
        boolean isOtherLabTest;
        isOtherLabTest = requestData.getLabTest().stream()
                .anyMatch(data -> -1 == data.getLabTestId());

        if (isOtherLabTest) {
            Long otherLabTestId = getOtherLabTest(requestData);
            requestData.getLabTest().forEach(entry -> {
                if (-1 == entry.getLabTestId()) {
                    entry.setLabTestId(otherLabTestId);
                }
            });
        }
        Set<String> uniqueLabTestNames = new HashSet<>();
        Set<Long> uniqueLabTestIds = new HashSet<>();
        if (!Objects.isNull(requestData.getLabTest())) {
            for (PatientLabTest test : requestData.getLabTest()) {
                test.setTenantId(requestData.getTenantId());
                test.setPatientTrackId(requestData.getPatientTrackId());
                test.setPatientVisitId(requestData.getPatientVisitId());
                test.setIsReviewed(test.getIsReviewed());
                uniqueLabTestNames.add(test.getLabTestName());
                uniqueLabTestIds.add(test.getLabTestId());
            }
        }
        if (uniqueLabTestNames.size() != requestData.getLabTest().size()) {
            throw new BadRequestException(10006);
        }
        List<LabTest> labtests = getLabTestsByIds(uniqueLabTestIds);

        if (uniqueLabTestIds.size() != labtests.size()) {
            throw new DataNotFoundException(10007);
        }
        List<PatientLabTest> patientLabTests = patientLabTestRepository.saveAll(requestData.getLabTest());
        PatientVisit patientVisit = patientVisitService.getPatientVisit(requestData.getPatientVisitId(),
                requestData.getTenantId());
        patientVisit.setInvestigation(Constants.BOOLEAN_TRUE);
        patientVisitService.updatePatientVisit(patientVisit);
        updatePatientTracker(requestData.getPatientTrackId(), requestData.getTenantId(),
                Constants.BOOLEAN_TRUE, Constants.BOOLEAN_TRUE);
        return patientLabTests;
    }

    /**
     * {@inheritDoc}
     */
    public PatientLabTestResponseDTO getPatientLabTestList(GetRequestDTO requestData) {
        if (Objects.isNull(requestData.getPatientTrackId())) {
            throw new DataNotAcceptableException(10010);
        }
        Long patientVisitId = requestData.getPatientVisitId();
        PatientLabTestResponseDTO response = new PatientLabTestResponseDTO();
        List<PatientVisit> patientVisitList = new ArrayList<>();
        List<PatientLabTest> labTests;

        if (requestData.isLatestRequired() && Objects.isNull(requestData.getPatientVisitId())) {
            patientVisitList = patientVisitService.getPatientVisitDates(requestData.getPatientTrackId(),
                    Constants.BOOLEAN_TRUE, null, null);

            patientVisitId = 0 != patientVisitList.size() ? patientVisitList.get(patientVisitList.size() - 1).getId()
                    : null;
            response.setPatientLabtestDates(
                    patientVisitList.stream()
                            .map(visit -> Map.of(FieldConstants.ID, visit.getId(), "visitDate", visit.getVisitDate()))
                            .collect(Collectors.toList()));
            System.out.println(response.getPatientLabtestDates());
        }
        if (!Objects.isNull(requestData.getRoleName())
                && requestData.getRoleName().equals(Constants.ROLE_LAB_TECHNICIAN)) {
            labTests = patientLabTestRepository.getPatientLabTestListWithCondition(requestData.getPatientTrackId(),
                    patientVisitId, Constants.BOOLEAN_FALSE);
        } else {
            labTests = patientLabTestRepository.getPatientLabTestList(requestData.getPatientTrackId(), patientVisitId,
                    Constants.BOOLEAN_FALSE);
        }
        Set<Long> userIds = new HashSet<>();
        labTests.stream().forEach(
                labtest -> Collections.addAll(userIds, labtest.getResultUpdateBy(), labtest.getReferredBy()));
        if (userIds.contains(null)) {
            userIds.remove(null);
        }
        List<UserDTO> users = userApiInterface.getUsers(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), userIds).getBody();
        Map<Long, UserDTO> userMap = new HashMap<>();
        users.stream().forEach(
                user -> userMap.put(user.getId(), user));
        List<PatientLabTestDTO> labTestDTOs = new ArrayList<>();
        for (PatientLabTest test : labTests) {
            PatientLabTestDTO labTestResponse = new PatientLabTestDTO();
            labTestResponse.setId(test.getId());
            labTestResponse.setReferredDate(test.getCreatedAt());
            labTestResponse.setIsAbnormal(test.getIsAbnormal());
            labTestResponse.setIsReviewed(test.getIsReviewed());
            labTestResponse.setResultComments(test.getComment());
            labTestResponse.setLabTestId(test.getLabTestId());
            labTestResponse.setLabTestName(test.getLabTestName());
            labTestResponse.setPatientVisitId(test.getPatientVisitId());
            labTestResponse.setResultDate(test.getResultDate());
            UserDTO referredBy = userMap.get(test.getReferredBy());
            labTestResponse.setReferredBy(new ReviewerDetailsDTO(referredBy.getFirstName(), referredBy.getLastName()));
            if (!Objects.isNull(test.getResultUpdateBy())) {
                UserDTO resultUpdatedBy = userMap.get(test.getResultUpdateBy());
                labTestResponse.setResultUpdateBy(
                        new ReviewerDetailsDTO(resultUpdatedBy.getFirstName(), resultUpdatedBy.getLastName()));
            }
            labTestDTOs.add(labTestResponse);
        }
        response.setPatientLabTest(labTestDTOs);
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public boolean removePatientLabTest(GetRequestDTO requestData) {
        PatientLabTest patientLabTest = null;
        if (!Objects.isNull(requestData.getId())) {
            patientLabTest = patientLabTestRepository.findByIdAndIsDeleted(requestData.getId(),
                    Constants.BOOLEAN_FALSE);
            if (Objects.isNull(patientLabTest)) {
                throw new DataNotFoundException(11004);
            }

            if (!Objects.isNull(patientLabTest.getResultDate())) {
                throw new DataNotAcceptableException(10011);
            }
            patientLabTest.setDeleted(Constants.BOOLEAN_TRUE);
            patientLabTest = patientLabTestRepository.save(patientLabTest);
            List<PatientLabTest> patientLabTests = patientLabTestRepository
                    .findAllByPatientVisitIdAndIsDeleted(patientLabTest.getPatientVisitId(), Constants.BOOLEAN_FALSE);

            if (0 == patientLabTests.size()) {
                PatientVisit patientVisit = patientVisitService.getPatientVisit(patientLabTest.getPatientVisitId(),
                        requestData.getTenantId());
                patientVisit.setInvestigation(false);
                patientVisitService.updatePatientVisit(patientVisit);

            }
            updatePatientTracker(patientLabTest.getPatientTrackId(), requestData.getTenantId(),
                    Constants.BOOLEAN_FALSE, Constants.BOOLEAN_TRUE);
        }
        return Constants.BOOLEAN_TRUE;
    }

    /**
     * {@inheritDoc}
     */
    public void reviewPatientLabTest(GetRequestDTO requestData) {
        int noOfRowsAffected = 0;
        if (Objects.isNull(requestData.getPatientTrackId())) {
            throw new DataNotAcceptableException(10010);
        }
        PatientLabTest patientLabTest = patientLabTestRepository.findByIdAndTenantId(requestData.getId(),
                requestData.getTenantId());
        if (Objects.isNull(patientLabTest)) {
            throw new DataNotFoundException(11004);
        }
        patientLabTest.setIsReviewed(Constants.BOOLEAN_TRUE);
        patientLabTest.setComment(!Objects.isNull(requestData.getComment()) ? requestData.getComment() : "");
        patientLabTestRepository.save(patientLabTest);
    }

    /**
     * Gets other Labtest from the database based on countryId.
     *
     * @param data request data
     * @return LabTest Entity
     * @author Niraimathi S
     */
    private Long getOtherLabTest(PatientLabTestRequestDTO data) {
        Long countryId = UserContextHolder.getUserDto().getCountry().getId();
        Long labTest = getLabTestbyName(Constants.OTHER, countryId); // country id obtained from user information.
        if (Objects.isNull(labTest)) {
            throw new DataNotFoundException(10005);
        }
        return labTest;
    }

    /**
     * Retrieves a LabTest entity based on its name and countryId from Admin service
     * through an API call.
     *
     * @param searchTerm LabTest name
     * @param countryId  Country id
     * @return LabTest Entity.
     * @author Niraimathi S
     */
    private Long getLabTestbyName(String searchTerm, long countryId) {
        SearchRequestDTO requestEntity = new SearchRequestDTO();
        requestEntity.setCountryId(countryId);
        requestEntity.setSearchTerm(searchTerm);
        Long labTestId = apiInterface.getLabTestByName(
                CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), requestEntity);
        return labTestId;
    }

    /**
     * Retrieves a list of LabTest entities based on a list of labTestIds from Admin
     * service through an API call.
     *
     * @param labTestIds
     * @return List of LabTest Entities
     * @author Niraimathi S
     */
    private List<LabTest> getLabTestsByIds(Set<Long> labTestIds) {
        ResponseEntity<List<LabTest>> list = apiInterface.getLabTestsByIds(
                Constants.BEARER + UserContextHolder.getUserDto().getAuthorization(),
                UserSelectedTenantContextHolder.get(), labTestIds);
        return list.getBody();
    }

    /**
     * Validates the request date to check null.
     *
     * @param requestData Request Data
     * @author Niraimathi S
     */
    private void validateRequestData(PatientLabTestRequestDTO requestData) {
        if (Objects.isNull(requestData)) {
            throw new BadRequestException(10008);
        }
        if (Objects.isNull(requestData.getLabTest()) && 1 > requestData.getLabTest().size()) {
            throw new BadRequestException(10009);
        }
    }

    /**
     * {@inheritDoc}
     */
    public List<PatientLabTestResult> createPatientLabTestResult(PatientLabTestResultRequestDTO requestData) {
        if (Objects.isNull(requestData.getPatientLabTestId())) {
            throw new BadRequestException(11005);
        }

        if (Objects.isNull(requestData.getIsEmptyRanges()) || !requestData.getIsEmptyRanges()) {
            validatePatientLabTestResultRequest(requestData);
        }

        PatientLabTest patientLabTest = patientLabTestRepository.findByIdAndIsDeleted(requestData.getPatientLabTestId(),
                Constants.BOOLEAN_FALSE);

        if (Objects.isNull(patientLabTest)) {
            throw new DataNotFoundException(11004);
        }

        List<Long> labTestResultIds = getLabTestResultsByLabTestId(patientLabTest.getLabTestId());
        boolean isValidIds = labTestResultIds.containsAll(requestData.getPatientLabTestResults().stream()
                .map(result -> Long.parseLong(result.getId())).collect(Collectors.toList()));

        if (!isValidIds) {
            throw new DataNotAcceptableException(11007);
        }
        List<PatientLabTestResult> patientLabTestResults = constructPatientLabTestResults(requestData, patientLabTest);

        patientLabTestResults = patientLabTestResultRepository.saveAll(patientLabTestResults);

        updatePatientLabtestValues(requestData, patientLabTest);
        boolean isLastReview = !Objects.isNull(requestData.getRoleName())
                ? Constants.ROLE_LAB_TECHNICIAN.equals(requestData.getRoleName())
                : false;
        updatePatientTracker(patientLabTest.getPatientTrackId(), patientLabTest.getTenantId(),
                Constants.BOOLEAN_FALSE, isLastReview);
        return patientLabTestResults;
    }

    /**
     * This method is used to construct PatientLabTestResult Data.
     *
     * @param requestData    Request data
     * @param patientLabTest Patient LabTest Data
     * @return List of Constructed PatientLabTestResult
     * @author Niraimathi S
     */
    private List<PatientLabTestResult> constructPatientLabTestResults(PatientLabTestResultRequestDTO requestData,
            PatientLabTest patientLabTest) {
        List<PatientLabTestResult> results = new ArrayList<>();
        PatientLabTestResult patientLabTestResult = null;
        for (PatientLabTestResultDTO result : requestData.getPatientLabTestResults()) {
            patientLabTestResult = new PatientLabTestResult();
            patientLabTestResult.setPatientLabTestId(requestData.getPatientLabTestId());
            patientLabTestResult.setLabTestId(patientLabTest.getLabTestId());
            patientLabTestResult.setPatientVisitId(patientLabTest.getPatientVisitId());
            patientLabTestResult.setPatientTrackId(patientLabTest.getPatientTrackId());
            patientLabTestResult.setDisplayName(result.getDisplayName());
            patientLabTestResult.setResultName(result.getName());
            patientLabTestResult.setUnit(result.getUnit());
            patientLabTestResult.setTenantId(requestData.getTenantId());
            patientLabTestResult.setIsAbnormal(
                    Objects.isNull(result.getIsAbnormal()) ? Constants.BOOLEAN_FALSE : result.getIsAbnormal());
            patientLabTestResult.setPatientLabTestId(requestData.getPatientLabTestId());
            patientLabTestResult.setLabTestResultId(Long.parseLong(result.getId()));
            patientLabTestResult.setDisplayOrder(result.getDisplayOrder());
            patientLabTestResult.setResultStatus(result.getResultStatus());
            patientLabTestResult.setResultValue(result.getResultValue());
            if (!Objects.isNull(result.getIsAbnormal()) && result.getIsAbnormal()) {
                requestData.setIsAbnormal(Constants.BOOLEAN_TRUE);
            }
            results.add(patientLabTestResult);
        }
        return results;
    }

    /**
     * Validates the request data for PatientLabTestResult.
     *
     * @param requestData Request Data
     * @author Niraimathi S
     */
    private void validatePatientLabTestResultRequest(PatientLabTestResultRequestDTO requestData) {
        if (requestData.getPatientLabTestResults().isEmpty()) {
            throw new BadRequestException(10008);
        }
        for (PatientLabTestResultDTO result : requestData.getPatientLabTestResults()) {
            if (Objects.isNull(result.getDisplayName()) || Objects.isNull(result.getResultStatus())
                    || Objects.isNull(result.getIsAbnormal())) {
                throw new BadRequestException(11006);
            }
        }
    }

    /**
     * This method gets labtestResults using labtestId.
     *
     * @param labTestId Labtest Id
     * @return List of LabTestResult Ids
     * @author Niraimathi S
     */
    private List<Long> getLabTestResultsByLabTestId(Long labTestId) {
        List<LabTestResult> userResponse = apiInterface.getLabtestResults(
                Constants.BEARER + UserContextHolder.getUserDto().getAuthorization(),
                UserSelectedTenantContextHolder.get(), labTestId);
        return userResponse.stream().map(BaseEntity::getId).collect(Collectors.toList());
    }

    /**
     * Used for updating the result date, comments, and is reviewed in
     * patientLabTest.
     *
     * @param requestData    request data
     * @param patientLabTest patient labtest data
     * @author Niraimathi S
     */
    private void updatePatientLabtestValues(PatientLabTestResultRequestDTO requestData, PatientLabTest patientLabTest) {
        patientLabTest.setResultDate(requestData.getTestedOn());
        patientLabTest.setIsReviewed(requestData.getIsReviewed());
        patientLabTest.setComment(requestData.getComment());
        patientLabTest.setTenantId(requestData.getTenantId());
        patientLabTest.setResultUpdateBy(UserContextHolder.getUserDto().getId());
        patientLabTest.setIsAbnormal(requestData.getIsAbnormal());
        patientLabTestRepository.save(patientLabTest);
    }

    /**
     * {@inheritDoc}
     */
    public PatientLabTestResultResponseDTO getPatientLabTestResults(PatientLabTestResultRequestDTO requestData) {
        PatientLabTestResultResponseDTO response = new PatientLabTestResultResponseDTO();
        if (Objects.isNull(requestData.getPatientLabTestId())) {
            throw new BadRequestException(11008);
        }
        PatientLabTest patientLabTest = patientLabTestRepository.findByIdAndIsDeleted(requestData.getPatientLabTestId(),
                Constants.BOOLEAN_FALSE);

        if (!Objects.isNull(patientLabTest)) {
            List<PatientLabTestResult> results = patientLabTestResultRepository
                    .findAllByPatientLabTestIdAndIsDeletedAndTenantId(requestData.getPatientLabTestId(),
                            Constants.BOOLEAN_FALSE, requestData.getTenantId());
            if (!results.isEmpty()) {
                response.setPatientLabTestResults(results);
                response.setResultDate(patientLabTest.getResultDate());
                response.setComment(patientLabTest.getComment());
            }
        }
        return response;
    }

    /**
     * Updates the isLabTestReferred field if a labtest referred to a patient in
     * PatientTracker.
     *
     * @param patientTrackId    PatientTracker Id
     * @param tenantId          tenantId
     * @param isLabTestReferred boolean value isLabTestReferred
     * @author Niraimathi S
     */
    private void updatePatientTracker(long patientTrackId, Long tenantId, boolean isLabTestReferred,
            boolean isLastReview) {
        PatientTracker patientTracker = patientTrackerService.getPatientTrackerById(patientTrackId);
        if (!isLabTestReferred) {
            List<PatientLabTest> labTests = patientLabTestRepository.getPatientLabTestsWithoutResults(patientTrackId,
                    tenantId);
            if (labTests.isEmpty()) {
                patientTracker.setLabtestReferred(Constants.BOOLEAN_FALSE);
            }
        } else {
            patientTracker.setLabtestReferred(Constants.BOOLEAN_TRUE);
            patientTracker.setLastLabtestReferredDate(new Date());
        }
        if (isLastReview) {
            patientTracker.setLastReviewDate(new Date());
            PatientTreatmentPlan patientTreatmentPlan = patientTreatmentPlanService
                    .getPatientTreatmentPlan(patientTracker.getId());
            if (!Objects.isNull(patientTreatmentPlan)) {
                Date nextMedicalReviewDate = patientTreatmentPlanService
                        .getTreatmentPlanFollowupDate(patientTreatmentPlan.getMedicalReviewFrequency(),
                                Constants.DEFAULT);
                patientTracker.setNextMedicalReviewDate(nextMedicalReviewDate);
            }
        }
        patientTracker.setTenantId(tenantId);
        patientTrackerService.addOrUpdatePatientTracker(patientTracker);
    }

    /**
     * {@inheritDoc}
     */
    public List<PatientLabTest> getPatientLabTest(Long patientTrackId, Long patientVisitId) {
        List<PatientLabTest> patientLabTests = patientLabTestRepository.getPatientLabTestList(patientTrackId,
                patientVisitId, Constants.BOOLEAN_FALSE);
        return patientLabTests.isEmpty() ? new ArrayList<>() : patientLabTests;
    }

    /**
     * {@inheritDoc}
     */
    public int getLabtestCount(Long patientTrackId) {
        return patientLabTestRepository.getLabTestNoReviewedCount(patientTrackId);
    }
}