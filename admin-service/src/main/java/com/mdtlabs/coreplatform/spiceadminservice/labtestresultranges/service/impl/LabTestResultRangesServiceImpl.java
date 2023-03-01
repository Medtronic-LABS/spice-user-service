package com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResultRange;
import com.mdtlabs.coreplatform.spiceadminservice.labtest.repository.LabTestResultRepository;
import com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.repository.LabTestResultRangesRepository;
import com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.service.LabTestResultRangesService;

/**
 * <p>
 * This service maintains the CRUD operations for Lab test result range.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 7, 2023
 */
@Service
public class LabTestResultRangesServiceImpl implements LabTestResultRangesService {

    private ModelMapper modelMapper = new ModelMapper();

    @Autowired
    private LabTestResultRangesRepository labTestResultRangesRepository;

    @Autowired
    private LabTestResultRepository labTestResultRepository;

    /**
     * {@inheritDoc}
     */
    public List<LabTestResultRange> addLabTestResultRanges(LabTestResultRangeRequestDTO labTestResultRangeRequestDto) {
        LabTestResult labTestResult = setLabTestResult(labTestResultRangeRequestDto);
        List<LabTestResultRange> listOfLabTestResultRangesToSave = new ArrayList<>();
        List<LabTestResultRangeDTO> labTestResultRanges = labTestResultRangeRequestDto.getLabTestResultRanges();
        labTestResultRanges.stream().forEach(labTestResultRange -> {
            LabTestResultRange labTestResultRangeEntity = new LabTestResultRange();
            labTestResultRangeEntity.setTenantId(labTestResultRangeRequestDto.getTenantId());
            labTestResultRangeEntity.setLabTestId(labTestResult.getLabTestId());
            labTestResultRangeEntity.setLabTestResultId(labTestResult.getId());
            setLabTestResultRangeEntity(labTestResultRangeEntity, labTestResultRange);
            listOfLabTestResultRangesToSave.add(labTestResultRangeEntity);
        });
        return labTestResultRangesRepository.saveAll(listOfLabTestResultRangesToSave);
    }

    /**
     * <p>
     * Sets lab test result range entity by lab test result range dto.
     * </p>
     *
     * @param labTestResultRangeEntity - entity
     * @param labTestResultRangeDto - lab test result range dto
     */
    private void setLabTestResultRangeEntity(LabTestResultRange labTestResultRangeEntity,
            LabTestResultRangeDTO labTestResultRangeDto) {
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
    }

    /**
     * <p>
     * Sets lab test result by lab test result range request dto.
     * </p>
     *
     * @param labTestResultRangeRequestDto - dto
     * @return LabTestResult - entity
     */
    private LabTestResult setLabTestResult(LabTestResultRangeRequestDTO labTestResultRangeRequestDto) {
        if (Objects.isNull(labTestResultRangeRequestDto)
                || labTestResultRangeRequestDto.getLabTestResultRanges().isEmpty()
                || Objects.isNull(labTestResultRangeRequestDto.getLabTestResultRanges())) {
            throw new BadRequestException(1003);
        }
        if (Objects.isNull(labTestResultRangeRequestDto.getLabTestResultId())) {
            throw new BadRequestException(28008);
        }
        LabTestResult labTestResult = labTestResultRepository.findByIdAndIsDeletedAndTenantId(
                labTestResultRangeRequestDto.getLabTestResultId(), false, labTestResultRangeRequestDto.getTenantId());
        if (Objects.isNull(labTestResult)) {
            throw new DataNotAcceptableException(28010);
        }
        return labTestResult;
    }

    /**
     * <p>
     * Validates the labtest result ranges.
     * </p>
     * 
     * @param labTestResultRangeRequestDto - request DTO containing labTest Result
     *                                     Id and labTest Result ranges .
     * @return LabTestResult - LabTestResult Entity
     */
    public List<LabTestResultRange> validateLabTestResultRanges(LabTestResultRangeRequestDTO labTestResultRangeRequestDto) {
        if (Objects.isNull(labTestResultRangeRequestDto)) {
            throw new BadRequestException(1003);
        }
        if (Objects.isNull(labTestResultRangeRequestDto.getLabTestResultId())) {
            throw new BadRequestException(28008);
        }
            List<LabTestResultRange> labTestRangeResult = labTestResultRangesRepository.findByLabTestResultIdAndIsDeletedOrderByDisplayOrderAsc(labTestResultRangeRequestDto.getLabTestResultId(), false);
        for (LabTestResultRangeDTO labTestResultRangeDto : labTestResultRangeRequestDto.getLabTestResultRanges()) {
            if (!Objects.isNull(labTestResultRangeDto.getId())
                && !Objects.isNull(labTestRangeResult) && labTestRangeResult
                    .stream().noneMatch(labTestRange -> labTestRange.getId().equals(labTestResultRangeDto.getId()))) {
                throw new DataNotAcceptableException(28011);
            }
        }
        return labTestRangeResult;
    }

    /**
     * {@inheritDoc}
     */
    public List<LabTestResultRange> updateLabTestResultRanges(
        LabTestResultRangeRequestDTO labTestResultRangeRequestDto) {
        List<LabTestResultRange> labTestResultRangesToUpdate = new ArrayList<>();
        List<LabTestResultRange> existingLabTestResultRanges = new ArrayList<>();
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        List<Long> labTestResultRangeIds = labTestResultRangeRequestDto.getLabTestResultRanges().stream()
            .filter(labTestResultRange -> !Objects.isNull(labTestResultRange.getId())).map(LabTestResultRangeDTO::getId)
            .toList();
        if (!Objects.isNull(labTestResultRangeIds) && !labTestResultRangeIds.isEmpty()) {
            existingLabTestResultRanges = labTestResultRangesRepository.findByIdsAndIsDeletedAndTenantId(
                    labTestResultRangeIds, false, labTestResultRangeRequestDto.getTenantId());
            if (Objects.isNull(existingLabTestResultRanges) || existingLabTestResultRanges.isEmpty()
                || existingLabTestResultRanges.size() != labTestResultRangeIds.size()) {
                throw new DataNotFoundException(28006);
            }
        }
        List<LabTestResultRange> labTestResult = validateLabTestResultRanges(labTestResultRangeRequestDto);
        setLabTestResutlRange(labTestResultRangeRequestDto, labTestResultRangesToUpdate, existingLabTestResultRanges,
                labTestResult);
        return labTestResultRangesRepository.saveAll(labTestResultRangesToUpdate);
    }

    /**<p>
     * Sets lab test result range information.
     * </p>
     *
     * @param labTestResultRangeRequestDto - lab test result range request dto
     * @param labTestResultRangesToUpdate - list of lab test result range
     * @param existingLabTestResultRanges - list of lab test result range
     * @param labTestResult - lab test result range
     */
    private void setLabTestResutlRange(LabTestResultRangeRequestDTO labTestResultRangeRequestDto,
            List<LabTestResultRange> labTestResultRangesToUpdate, List<LabTestResultRange> existingLabTestResultRanges,
            List<LabTestResultRange> labTestResult) {
        LabTestResultRange labTestResultRange = null;
        for (LabTestResultRangeDTO labTestResultRangeDto : labTestResultRangeRequestDto.getLabTestResultRanges()) {
            if (Objects.isNull(labTestResultRangeDto.getId()) || Constants.ZERO == labTestResultRangeDto.getId()) {
                labTestResultRange = modelMapper.map(labTestResultRangeDto, LabTestResultRange.class);
                labTestResultRange.setLabTestResultId(labTestResultRangeRequestDto.getLabTestResultId());
                labTestResultRange.setLabTestId( labTestResult.get(0).getLabTestId());
                labTestResultRangesToUpdate.add(labTestResultRange);
            } else {
                LabTestResultRange existingLabTestResultRangeEntity = existingLabTestResultRanges.stream().filter(
                    existingLabTestResultRange -> (Objects.equals(existingLabTestResultRange.getId(), labTestResultRangeDto.getId())))
                    .findFirst().orElseThrow(() -> new DataNotFoundException(28006));
                modelMapper.map(labTestResultRangeDto, existingLabTestResultRangeEntity);
                existingLabTestResultRangeEntity.setLabTestId(labTestResult.get(0).getLabTestId());
                existingLabTestResultRangeEntity.setLabTestResultId(labTestResultRangeRequestDto.getLabTestResultId());
                labTestResultRangesToUpdate.add(existingLabTestResultRangeEntity);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    public boolean removeLabTestResultRange(long id, Long tenantId) {
        Optional<LabTestResultRange> labTestResultRange = labTestResultRangesRepository.findByIdAndTenantId(id, tenantId);
        if(!labTestResultRange.isEmpty()) {
            LabTestResultRange resultRange = labTestResultRange.get();
            resultRange.setDeleted(true);
            labTestResultRangesRepository.save(resultRange);
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public List<LabTestResultRange> getLabTestResultRange(long labTestResultId) {
        return labTestResultRangesRepository.findByLabTestResultIdAndIsDeletedOrderByDisplayOrderAsc(labTestResultId, false);
    }

    /**
     * {@inheritDoc}
     */
    public Map<Long, List<LabTestResultRangeDTO>> getLabTestResultRange(List<Long> labTestResultIds) {
        List<LabTestResultRange> labtestRanges = labTestResultRangesRepository.findByLabTestResultIdInAndIsDeletedOrderByDisplayOrderAsc(labTestResultIds, false);
        Map<Long, List<LabTestResultRangeDTO>> labtestRangesMap = new HashMap<>();
        labtestRanges.stream().forEach(ranges -> {
            if (!labtestRangesMap.keySet().contains(ranges.getLabTestResultId())) {
                labtestRangesMap.put(ranges.getLabTestResultId(), new ArrayList<>());
            }
            labtestRangesMap.get(ranges.getLabTestResultId()).add(modelMapper.map(ranges, LabTestResultRangeDTO.class));
        });
        return labtestRangesMap;
    }
}
