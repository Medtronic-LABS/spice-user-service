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
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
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
            throw new BadRequestException(12006);
        } else {
            if (null != labTest.getLabTestResults() && !labTest.getLabTestResults().isEmpty()) {
                labTest.setResultTemplate(true);
            }

            LabTest existingLabtest = labTestRepository.findByCountryIdAndNameAndIsDeleted(labTest.getCountryId(),
                    labTest.getName(), false);

            if (!Objects.isNull(existingLabtest)) {
                throw new DataConflictException(18000);
            }
            if (labTest.isResultTemplate()) {
                Set<String> resultNames = new HashSet<String>();

                for (LabTestResult result : labTest.getLabTestResults()) {
                    result.setTenantId(labTest.getTenantId());
                    resultNames.add(result.getName());
                }
                if (labTest.getLabTestResults().size() != resultNames.size()) {
                    throw new DataConflictException(18007);
                }
            }
            LabTest labtestResponse = labTestRepository.save(labTest);
            return labtestResponse;
        }
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getAllLabTests(RequestDTO requestObject) {
        List<LabTest> labTests = new ArrayList<>();
        List<LabTestDTO> labTestDtos = new ArrayList<>();
        int totalCount = 0;
        if (requestObject.isPaginated()) {
            Pageable pageable = Pagination.setPagination(requestObject.getSkip(), requestObject.getLimit(),
                    Sort.by(Constants.UPDATED_AT).descending());
            labTests = labTestRepository.getAllLabTests(requestObject.getSearchTerm(), requestObject.getCountryId(),
                    requestObject.getTenantId(), pageable);
        } else {
            labTests = labTestRepository.getAllLabTests(requestObject.getSearchTerm(), requestObject.getCountryId(),
                    requestObject.getTenantId());
        }
        if (!labTests.isEmpty()) {
            labTestDtos = mapper.map(labTests, new TypeToken<List<LabTestDTO>>() {
            }.getType());
        }
        totalCount = Objects.isNull(labTestDtos) ? 0
                : (requestObject.isPaginated()
                        ? labTestRepository.getAllLabTestCount(requestObject.getSearchTerm(),
                                requestObject.getCountryId(), requestObject.getTenantId())
                        : labTestDtos.size());
        return Map.of(Constants.COUNT, totalCount, Constants.DATA, labTestDtos);
    }

    /**
     * {@inheritDoc}
     */
    public List<Map> searchLabTests(RequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();
        if (Objects.isNull(searchTerm) || Constants.ZERO == searchTerm.length()) {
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
        LabTest labTest = labTestRepository.findByIdAndIsDeleted(requestDto.getId(), Constants.BOOLEAN_FALSE);
        if (Objects.isNull(labTest)) {
            throw new DataNotFoundException(18001);
        }
        labTest.setDeleted(Constants.BOOLEAN_TRUE);
        if (!labTest.getLabTestResults().isEmpty()) {
            for (LabTestResult labTestResult : labTest.getLabTestResults()) {
                labTestResult.setDeleted(status);
            }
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
        existingLabTest.setResultTemplate(labTest.isResultTemplate());
        existingLabTest.setTenantId(labTest.getTenantId());

        if (labTestResults.isEmpty()) {
            existingLabTest.setResultTemplate(Constants.BOOLEAN_FALSE);
        }
        return labTestRepository.save(existingLabTest);
    }

    private List<LabTestResult> validateLabTestResultsAndUpdate(LabTest labTest, LabTest existingLabTest) {

        List<LabTestResult> resultsToUpdate = new ArrayList<>();
        Set<String> resultNamesToAddAndUpdate = new HashSet<>();
        Map<Long, String> deletedResultMap = new HashMap<>();

        for (LabTestResult labTestResult : labTest.getLabTestResults()) {

            if (Objects.isNull(labTestResult.getId())) {
                labTestResult.setLabTestId(existingLabTest.getId());
                labTestResult.setTenantId(existingLabTest.getTenantId());
                resultNamesToAddAndUpdate.add(labTestResult.getName());
            } else {
                if (!labTestResult.isDeleted()) {
                    labTestResult.setLabTestId(existingLabTest.getId());
                    labTestResult.setTenantId(existingLabTest.getTenantId());
                    resultNamesToAddAndUpdate.add(labTestResult.getName());
                } else {
                    deletedResultMap.put(labTestResult.getId(), labTestResult.getName());
                }
            }
            resultsToUpdate.add(labTestResult);
        }
        if (labTest.getLabTestResults().size() != (deletedResultMap.size() + resultNamesToAddAndUpdate.size())) {
            throw new DataConflictException(18007);
        }

        boolean isNameExists;

        for (LabTestResult labTestResult : resultsToUpdate) {
            isNameExists = existingLabTest.getLabTestResults().stream()
                    .anyMatch(result -> (((Objects.isNull(result.getId())) || ((result.getId() != labTestResult.getId())
                            && !deletedResultMap.containsKey(result.getId())))
                            && result.getName().equalsIgnoreCase(labTestResult.getName()) && !result.isDeleted()));
            if (isNameExists) {
                throw new DataConflictException(18012);
            }
        }

        return labTestResultRepository.saveAll(resultsToUpdate);

    }

    private LabTest validateLabTestRequest(LabTest labTest) {
        if (Objects.isNull(labTest.getId())) {
            throw new DataNotAcceptableException(18009);
        }
        LabTest existingLabTest = labTestRepository.findByIdAndIsDeleted(labTest.getId(), Constants.BOOLEAN_FALSE);
        if (Objects.isNull(existingLabTest)) {
            throw new DataNotFoundException(18001);
        }
        if (!Objects.isNull(labTest.getName()) && !existingLabTest.getName().equals(labTest.getName())) {
            throw new DataNotAcceptableException(18010);
        }
        if (!Objects.isNull(labTest.getCountryId()) && labTest.getCountryId() != existingLabTest.getCountryId()) {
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
            throw new DataNotFoundException(18001);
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
        if (!Objects.isNull(labTestCountryDetail) && labTest.getId() != labTestCountryDetail.getId()) {
            throw new DataConflictException(18000);
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public void validateLabTestResults(LabTest labTest) {
        if (!labTest.getLabTestResults().isEmpty()) {
            for (LabTestResult labTestResult : labTest.getLabTestResults()) {
                if (0 != labTestResult.getId() && labTestResult.isDeleted()) {
                    labTestResult.setActive(false);
                }
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    public List<LabTestResult> getLabTestResultsById(long labTestId) {
        Set<LabTestResult> labTestResults = labTestRepository.findByIdAndIsDeleted(labTestId, false)
                .getLabTestResults();
        return labTestResults.stream().filter(labTestResult -> labTestResult.isActive() == true)
                .collect(Collectors.toList());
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
        List<LabTest> labTests = new ArrayList<>();
        for (Long id : uniqueLabTestIds) {
            LabTest labTest = labTestRepository.findByIdAndIsDeleted(id, Constants.BOOLEAN_FALSE);
            if (!Objects.isNull(labTest)) {
                labTests.add(labTest);
            }
        }
        return labTests;
    }

}
