package com.mdtlabs.coreplatform.spiceadminservice.labtest.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTest;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResult;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceadminservice.labtest.repository.LabTestRepository;
import com.mdtlabs.coreplatform.spiceadminservice.labtest.repository.LabTestResultRepository;
import com.mdtlabs.coreplatform.spiceadminservice.labtest.service.LabTestService;

/**
 * <p>
 * This service class contain all the business logic for lab test module and
 * perform all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class LabTestServiceImpl implements LabTestService {

    @Autowired
    private LabTestRepository labTestRepository;

    @Autowired
    private LabTestResultRepository labTestResultRepository;

    private ModelMapper mapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    public LabTest addLabTest(LabTest labTest) {
        if (Objects.isNull(labTest)) {
            Logger.logError(ErrorConstants.REQUEST_NOT_EMPTY);
            throw new BadRequestException(1003);
        }
        validateLabTest(labTest);
        if (!Objects.isNull(labTest.getLabTestResults()) && !labTest.getLabTestResults().isEmpty()) {
            labTest.setResultTemplate(true);
            labTest.getLabTestResults().stream().forEach(result -> result.setTenantId(labTest.getTenantId()));
        }
        return labTestRepository.save(labTest);
    }

    /**
     * {@inheritDoc}
     */
    public ResponseListDTO getAllLabTests(RequestDTO requestDto) {
        Page<LabTest> labTests;
        ResponseListDTO response = new ResponseListDTO();
        Pageable pageable = null;
        if (requestDto.isPaginated()) {
            pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit(),
                    Sort.by(Constants.UPDATED_AT).descending());
            labTests = labTestRepository.getAllLabTests(requestDto.getSearchTerm(), requestDto.getCountryId(),
                    requestDto.getTenantId(), pageable);
        } else {
            labTests = labTestRepository.getAllLabTests(requestDto.getSearchTerm(), requestDto.getCountryId(),
                requestDto.getTenantId(), pageable);
        }
        if (!labTests.isEmpty()) {
            response.setData(mapper.map(labTests.stream().toList(), new TypeToken<List<LabTestDTO>>() {}.getType()));
            response.setTotalCount(labTests.getTotalElements());
        }
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public List<Map> searchLabTests(RequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();
        if (Objects.isNull(searchTerm) || Constants.ZERO == searchTerm.length()) {
            Logger.logError("Search Term should not be empty.");
            throw new DataNotAcceptableException(18008);
        }
        List<LabTest> labTests = labTestRepository.searchLabTests(searchTerm, requestDto.getCountryId(),
            requestDto.getIsActive());
        return labTests
                .stream().map(labTest -> Map.of(FieldConstants.ID, labTest.getId(), FieldConstants.NAME,
                        labTest.getName(), FieldConstants.COUNTRY, labTest.getCountryId()))
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    public boolean removeLabTest(RequestDTO requestDto, boolean status) {
        Logger.logDebug("Remove the labtest meta data for id - " + requestDto.getId());
        LabTest labTest = labTestRepository.findByIdAndIsDeleted(requestDto.getId(), Constants.BOOLEAN_FALSE);
        if (Objects.isNull(labTest)) {
            Logger.logError(ErrorConstants.LABTEST_NOT_FOUND + requestDto.getId());
            throw new DataNotFoundException(18013, requestDto.getId().toString());
        }
        labTest.setDeleted(Constants.BOOLEAN_TRUE);
        if (!labTest.getLabTestResults().isEmpty()) {
            labTest.getLabTestResults().stream().forEach(result -> result.setDeleted(status));
        }
        return !Objects.isNull(labTestRepository.save(labTest));
    }

    /**
     * {@inheritDoc}
     */
    public LabTest updateLabTest(LabTest labTest) {
        LabTest existingLabTest = validateLabTestRequest(labTest);
        List<LabTestResult> labTestResults = new ArrayList<>();
        if (!Objects.isNull(labTest.getLabTestResults()) && !labTest.getLabTestResults().isEmpty()) {
            labTestResults = validateLabTestResultsAndUpdate(labTest, existingLabTest);
        }
        if (!Objects.isNull(labTest.getDisplayOrder()) && 0 != labTest.getDisplayOrder()) {
            existingLabTest.setDisplayOrder(labTest.getDisplayOrder());
        }
        existingLabTest.setActive(labTest.isActive());
        if (labTestResults.isEmpty()) {
            existingLabTest.setResultTemplate(Constants.BOOLEAN_FALSE);
        }
        return labTestRepository.save(existingLabTest);
    }

    /**
     * <p>
     *  Validates the labtest results of a labtest.
     * </p>
     *
     * @param labTest - labtest to update
     * @param existingLabTest - existing labtest
     * @return List - list of LabTestResult Entities
     */
    private List<LabTestResult> validateLabTestResultsAndUpdate(LabTest labTest, LabTest existingLabTest) {
        Set<String> resultNamesToAddAndUpdate = new HashSet<>();
        Map<Long, String> deletedResultMap = new HashMap<>();
        List<LabTestResult> resultsToUpdate = new ArrayList<>();
        for (LabTestResult labTestResult : labTest.getLabTestResults()) {
            if (Objects.isNull(labTestResult.getId()) || !labTestResult.isDeleted()) {
                labTestResult.setLabTestId(existingLabTest.getId());
                labTestResult.setTenantId(existingLabTest.getTenantId());
                resultNamesToAddAndUpdate.add(labTestResult.getName());
            } else if (Objects.isNull(labTestResult.getId()) && labTestResult.isDeleted()) {
                deletedResultMap.put(labTestResult.getId(), labTestResult.getName());
            }
            resultsToUpdate.add(labTestResult);
        }
        if (labTest.getLabTestResults().size() != (deletedResultMap.size() + resultNamesToAddAndUpdate.size())) {
            Logger.logError("You are not allowed to add a lab test result with same name");
            throw new DataConflictException(18007);
        }
        boolean isNameExists;
        for (LabTestResult labTestResult : resultsToUpdate) {
            isNameExists = existingLabTest.getLabTestResults().stream()
                .anyMatch(result -> (((Objects.isNull(result.getId()))
                    || ((!Objects.equals(result.getId(), labTestResult.getId()))
                        && !deletedResultMap.containsKey(result.getId())))
                    && result.getName().equalsIgnoreCase(labTestResult.getName()) && !result.isDeleted()));
            if (isNameExists) {
                Logger.logError("LabTest result name already exist(s)");
                throw new DataConflictException(18012);
            }
        }
        return labTestResultRepository.saveAll(resultsToUpdate);
    }

    /**
     * <p>
     * This method validates the given labtests and return the validated labtest.
     * </p>
     *
     * @param labTest - Labtest to be validated
     * @return LabTest - Validates labtest
     */
    private LabTest validateLabTestRequest(LabTest labTest) {
        if (Objects.isNull(labTest.getId())) {
            Logger.logError("Invalid or Empty LabTest ID.");
            throw new DataNotAcceptableException(18009);
        }
        LabTest existingLabTest = labTestRepository.findByIdAndIsDeleted(labTest.getId(), Constants.BOOLEAN_FALSE);
        if (Objects.isNull(existingLabTest)) {
            Logger.logError(ErrorConstants.LABTEST_NOT_FOUND + labTest.getId());
            throw new DataNotFoundException(18013, labTest.getId().toString());
        }
        if (!Objects.isNull(labTest.getName()) && !existingLabTest.getName().equals(labTest.getName())) {
            Logger.logError("Lab Test name should not be changed.");
            throw new DataNotAcceptableException(18010);
        }
        if (!Objects.isNull(labTest.getCountryId())
            && !Objects.equals(labTest.getCountryId(), existingLabTest.getCountryId())) {
            Logger.logError("Country should not be changed.");
            throw new DataNotAcceptableException(18011);
        }
        return existingLabTest;
    }

    /**
     * {@inheritDoc}
     */
    public LabTest getLabTestById(RequestDTO requestDto) {
        LabTest labTest = labTestRepository.findByIdAndIsDeletedOrderByDisplayOrderAsc(requestDto.getId(),
            Constants.BOOLEAN_FALSE);
        if (Objects.isNull(labTest)) {
            Logger.logError(ErrorConstants.LABTEST_NOT_FOUND + requestDto.getId());
            throw new DataNotFoundException(18013, requestDto.getId().toString());
        }
        labTest.setLabTestResults(labTest.getLabTestResults().stream()
            .filter(labTestResult -> !labTestResult.isDeleted()).collect(Collectors.toSet()));
        return labTest;
    }

    /**
     * {@inheritDoc}
     */
    public Boolean validateLabTest(LabTest labTest) {
        LabTest labTestCountryDetail = labTestRepository.findByCountryIdAndNameAndIsDeleted(labTest.getCountryId(),
            labTest.getName(), false);
        if (!Objects.isNull(labTestCountryDetail) && !Objects.equals(labTest.getId(), labTestCountryDetail.getId())) {
            Logger.logError(labTest.getName() + " already exist(s) in the regional database.");
            throw new DataConflictException(18000, labTest.getName());
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public void validateLabTestResults(LabTest labTest) {
        if (!labTest.getLabTestResults().isEmpty()) {
            labTest.getLabTestResults().stream().forEach(result -> {
                if (Constants.ZERO != result.getId() && result.isDeleted()) {
                    result.setActive(false);
                }
            });
        }
    }

    /**
     * {@inheritDoc}
     */
    public List<LabTestResult> getLabTestResultsById(long labTestId) {
        Set<LabTestResult> labTestResults = labTestRepository.findByIdAndIsDeleted(labTestId, false)
            .getLabTestResults();
        return labTestResults.stream().filter(BaseEntity::isActive).toList();
    }

    /**
     * {@inheritDoc}
     */
    public LabTest getLabTestbyName(String searchTerm, long countryId) {
        return labTestRepository.findByNameIgnoreCaseAndCountryId(searchTerm, countryId);
    }

    /**
     * {@inheritDoc}
     */
    public List<LabTest> getLabTestsById(Set<Long> uniqueLabTestIds) {
        List<LabTest> labTests = labTestRepository.findByIdInAndIsDeleted(uniqueLabTestIds, Constants.BOOLEAN_FALSE);
		return Objects.isNull(labTests) ? new ArrayList<>() : labTests;
    }
}
