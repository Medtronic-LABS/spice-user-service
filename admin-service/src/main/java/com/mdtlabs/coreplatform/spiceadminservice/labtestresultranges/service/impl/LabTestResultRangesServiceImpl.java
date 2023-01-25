package com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.logger.SpiceLogger;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResultRange;
import com.mdtlabs.coreplatform.spiceadminservice.labtest.repository.LabTestResultRepository;
import com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.repository.LabTestResultRangesRepository;
import com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.service.LabTestResultRangesService;

/**
 * This service maintains the CRUD operations for Lab test result range.
 *
 * @author Jeyaharini T A
 */
@Service
public class LabTestResultRangesServiceImpl implements LabTestResultRangesService {

    @Autowired
    private LabTestResultRangesRepository repository;

    @Autowired
    private LabTestResultRepository resultRepository;

    ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    public List<LabTestResultRange> addLabTestResultRanges(LabTestResultRangeRequestDTO labTestResultRangeRequestDto) {

        if (Objects.isNull(labTestResultRangeRequestDto)
            || labTestResultRangeRequestDto.getLabTestResultRanges().isEmpty()
            || Objects.isNull(labTestResultRangeRequestDto.getLabTestResultRanges())) {
            throw new BadRequestException(12006);
        }

        if (Objects.isNull(labTestResultRangeRequestDto.getLabTestResultId())) {
            throw new BadRequestException(28008);
        }

        LabTestResult labTestResult = resultRepository
            .findByIdAndIsDeleted(labTestResultRangeRequestDto.getLabTestResultId(), false);

        if (Objects.isNull(labTestResult)) {
            throw new DataNotAcceptableException(28010);
        }

        List<LabTestResultRange> listOfLabTestResultRangesToSave = new ArrayList<>();

        List<LabTestResultRangeDTO> labTestResultRanges = labTestResultRangeRequestDto.getLabTestResultRanges();
        SpiceLogger.logInfo("labTestResultRanges: " + labTestResultRanges);
        for (int i = 0; i < labTestResultRanges.size(); i++) {
            LabTestResultRange labTestResultRangeEntity = new LabTestResultRange();
            labTestResultRangeEntity.setTenantId(labTestResultRangeRequestDto.getTenantId());
            labTestResultRangeEntity.setLabTestId(labTestResult.getLabTestId());
            labTestResultRangeEntity.setLabTestResultId(labTestResult.getId());
            LabTestResultRangeDTO labTestResultRangeDto = labTestResultRanges.get(i);
            if (!Objects.isNull(labTestResultRangeDto.getMinimumValue())) {
                labTestResultRangeEntity.setMinimumValue(labTestResultRangeDto.getMinimumValue());
            }
            if (!Objects.isNull(labTestResultRangeDto.getMaximumValue())) {
                labTestResultRangeEntity.setMaximumValue(labTestResultRangeDto.getMaximumValue());
            }
            if (!Objects.isNull(labTestResultRangeDto.getDisplayName())) {
                labTestResultRangeEntity.setDisplayName(labTestResultRangeDto.getDisplayName());
            }
            if (!Objects.isNull(labTestResultRangeDto.getDisplayOrder())) {
                labTestResultRangeEntity.setDisplayOrder(labTestResultRangeDto.getDisplayOrder());
            }
            if (!Objects.isNull(labTestResultRangeDto.getUnit())) {
                labTestResultRangeEntity.setUnit(labTestResultRangeDto.getUnit());
            }
            if (!Objects.isNull(labTestResultRangeDto.getUnitId())) {
                labTestResultRangeEntity.setUnitId(labTestResultRangeDto.getUnitId());
            }
            listOfLabTestResultRangesToSave.add(labTestResultRangeEntity);
        }
        return repository.saveAll(listOfLabTestResultRangesToSave);
    }

    /**
     * Validates the labtest result ranges.
     * 
     * @param labTestResultRangeRequestDto - request DTO containing labTest Result
     *                                     Id and labTest Result ranges .
     * @return LabTestResult - LabTestResult Entity
     * @author Niraimathi S
     */
    public LabTestResult validateLabTestResultRanges(LabTestResultRangeRequestDTO labTestResultRangeRequestDto) {
        if (Objects.isNull(labTestResultRangeRequestDto)) {
            throw new BadRequestException(12006);
        }
        if (Objects.isNull(labTestResultRangeRequestDto.getLabTestResultId())) {
            throw new BadRequestException(28008);
        }
        LabTestResult labTestResult = resultRepository
            .findByIdAndIsDeleted(labTestResultRangeRequestDto.getLabTestResultId(), false);
        for (LabTestResultRangeDTO labTestResultRangeDto : labTestResultRangeRequestDto.getLabTestResultRanges()) {
            if (!Objects.isNull(labTestResultRangeDto.getId())
                && !Objects.isNull(labTestResult.getLabTestResultRanges()) && labTestResult.getLabTestResultRanges()
                    .stream().noneMatch(labTestRange -> labTestRange.getId() == labTestResultRangeDto.getId())) {
                throw new DataNotAcceptableException(28011);
            }
        }
        return labTestResult;
    }

    /**
     * {@inheritDoc}
     */
    public List<LabTestResultRange> updateLabTestResultRanges(
        LabTestResultRangeRequestDTO labTestResultRangeRequestDto) {
        List<LabTestResultRange> labTestResultRangesToUpdate = new ArrayList<>();
        List<LabTestResultRange> existingLabTestResultRanges = new ArrayList<>();
        LabTestResult labTestResult = validateLabTestResultRanges(labTestResultRangeRequestDto);
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        List<Long> labTestResultRangeIds = labTestResultRangeRequestDto.getLabTestResultRanges().stream()
            .filter(labTestResultRange -> !Objects.isNull(labTestResultRange.getId())).map(LabTestResultRangeDTO::getId)
            .collect(Collectors.toList());
        if (!Objects.isNull(labTestResultRangeIds) && !labTestResultRangeIds.isEmpty()) {
            existingLabTestResultRanges = repository.findByIdsAndIsDeleted(labTestResultRangeIds, false);
            if (Objects.isNull(existingLabTestResultRanges) || existingLabTestResultRanges.isEmpty()
                || existingLabTestResultRanges.size() != labTestResultRangeIds.size()) {
                throw new DataNotFoundException(28006);
            }
        }
        LabTestResultRange labTestResultRange = null;
        for (LabTestResultRangeDTO labTestResultRangeDto : labTestResultRangeRequestDto.getLabTestResultRanges()) {
            if (Objects.isNull(labTestResultRangeDto.getId()) || 0 == labTestResultRangeDto.getId()) {
                labTestResultRange = modelMapper.map(labTestResultRangeDto, LabTestResultRange.class);
                labTestResultRange.setLabTestResultId(labTestResultRangeRequestDto.getLabTestResultId());
                labTestResultRange.setLabTestId(labTestResult.getLabTestId());
                labTestResultRangesToUpdate.add(labTestResultRange);
            } else {
                LabTestResultRange existingLabTestResultRangeEntity = existingLabTestResultRanges.stream().filter(
                    existingLabTestResultRange -> (existingLabTestResultRange.getId() == labTestResultRangeDto.getId()))
                    .findFirst().orElseThrow(() -> new DataNotFoundException(28006));
                modelMapper.map(labTestResultRangeDto, existingLabTestResultRangeEntity);
                existingLabTestResultRangeEntity.setLabTestId(labTestResult.getLabTestId());
                existingLabTestResultRangeEntity.setLabTestResultId(labTestResultRangeRequestDto.getLabTestResultId());
                labTestResultRangesToUpdate.add(existingLabTestResultRangeEntity);
            }
        }
        return repository.saveAll(labTestResultRangesToUpdate);
    }

    /**
     * {@inheritDoc}
     */
    public boolean removeLabTestResultRange(long id) {
        repository.removeLabTestResultRange(id, true);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public List<LabTestResultRange> getLabTestResultRange(long labTestResultId) {

        List<LabTestResultRange> labTestResultRangeList = repository
            .findByLabTestResultIdAndIsDeletedOrderByDisplayOrderAsc(labTestResultId, false);
        return labTestResultRangeList;
    }
}
