package com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.modelmapper.internal.InheritingConfiguration;

import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResult;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResultRange;
import com.mdtlabs.coreplatform.spiceadminservice.labtest.repository.LabTestResultRepository;
import com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.repository.LabTestResultRangesRepository;
import com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.service.impl.LabTestResultRangesServiceImpl;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestConstants;
import com.mdtlabs.coreplatform.spiceadminservice.util.TestDataProvider;

/**
 * <p>
 *   This class has the test methods for LabTestResultRanges service implementation.
 * </p>
 *
 * @author Divya S
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LabTestResultRangesServiceTest {

    @InjectMocks
    LabTestResultRangesServiceImpl labTestResultRangesService;

    @Mock
    LabTestResultRangesRepository labTestResultRangesRepository;

    @Mock
    LabTestResultRepository labTestResultRepository;

    @Mock
    ModelMapper modelMapper;

    @Test
    public void testAddLabTestResultRanges() {
        //given
        LabTestResult labTestResult = TestDataProvider.getLabTestResult();
        LabTestResultRangeRequestDTO labTestResultRangeRequestDTO = TestDataProvider.getLabTestResultRangeRequestDto();
        LabTestResultRange labTestResultRangeEntity = new LabTestResultRange();
        labTestResultRangeEntity.setTenantId(labTestResultRangeRequestDTO.getTenantId());
        labTestResultRangeEntity.setLabTestId(labTestResult.getLabTestId());
        labTestResultRangeEntity.setLabTestResultId(labTestResult.getId());
        List<LabTestResultRange> listOfLabTestResultRangesToSave = new ArrayList<>();
        listOfLabTestResultRangesToSave.add(labTestResultRangeEntity);

        //when
        when(labTestResultRepository.findByIdAndIsDeletedAndTenantId(labTestResultRangeRequestDTO.getLabTestResultId(),
                false, labTestResultRangeRequestDTO.getTenantId())).thenReturn(labTestResult);
        when(labTestResultRangesRepository.saveAll(listOfLabTestResultRangesToSave)).thenReturn(listOfLabTestResultRangesToSave);

        //then
        List<LabTestResultRange> addLabTestResultRanges = labTestResultRangesService.addLabTestResultRanges(labTestResultRangeRequestDTO);
        assertFalse(addLabTestResultRanges.isEmpty());
        assertEquals(labTestResultRangeRequestDTO.getTenantId(), addLabTestResultRanges.get(0).getTenantId());
        assertEquals(listOfLabTestResultRangesToSave.size(), addLabTestResultRanges.size());
    }

    @Test
    public void testValidateLabTestResultRanges() {
        //given
        LabTestResultRangeRequestDTO labTestResultRangeRequestDTO = TestDataProvider.getLabTestResultRangeRequestDto();
        LabTestResult labTestResult = TestDataProvider.getLabTestResult();
        List<LabTestResultRange> labTestResultRanges = TestDataProvider.getLabTestResultRanges();

        //when
        when(labTestResultRangesRepository.findByLabTestResultIdAndIsDeletedOrderByDisplayOrderAsc(labTestResultRangeRequestDTO.getLabTestResultId(), false)).thenReturn(labTestResultRanges);

        //then
        List<LabTestResultRange> actualLabTestResults = labTestResultRangesService
                .validateLabTestResultRanges(labTestResultRangeRequestDTO);
        assertNotNull(actualLabTestResults);
        assertEquals(labTestResultRanges, actualLabTestResults);
    }

    @Test
    public void toVerifyValidateLabTestResultRanges() {
        //given
        LabTestResultRangeRequestDTO labTestResultRangeRequestDTO = TestDataProvider.getLabTestResultRangeRequestDto();
        LabTestResult labTestResult = TestDataProvider.getLabTestResult();
        List<LabTestResultRange> labTestResultRanges = TestDataProvider.getLabTestResultRanges();

        //when
        when(labTestResultRangesRepository.findByLabTestResultIdAndIsDeletedOrderByDisplayOrderAsc(labTestResultRangeRequestDTO.getLabTestResultId(),
                false)).thenReturn(labTestResultRanges);

        //then
        List<LabTestResultRange> actualLabTestResultRangess = labTestResultRangesService
                .validateLabTestResultRanges(labTestResultRangeRequestDTO);
        assertNotNull(actualLabTestResultRangess);
        assertEquals(labTestResultRanges, actualLabTestResultRangess);
    }

    @Test
    void checkBadRequestException() {
        //given
        LabTestResultRangeRequestDTO labTestResultRangeRequestDTO = new LabTestResultRangeRequestDTO();

        //then
        assertThrows(BadRequestException.class, () -> labTestResultRangesService.validateLabTestResultRanges(null));
        assertThrows(BadRequestException.class, () -> labTestResultRangesService
                .validateLabTestResultRanges(labTestResultRangeRequestDTO));
    }

    @Test
    public void testUpdateLabTestResultRanges() {
        //given
        LabTestResultRangeRequestDTO labTestResultRangeRequestDTO = TestDataProvider.getLabTestResultRangeRequestDto();
        LabTestResultRangeDTO secondLabTestResultRangeDTO = TestDataProvider.getLabTestResultRangeDTO();
        secondLabTestResultRangeDTO.setId(TestConstants.TWO);
        labTestResultRangeRequestDTO.getLabTestResultRanges().add(secondLabTestResultRangeDTO);
        LabTestResult labTestResult = TestDataProvider.getLabTestResult();
        List<LabTestResultRange> existingLabTestResultRanges = TestDataProvider.getLabTestResultRanges();
        LabTestResultRangeDTO labTestResultRangeDto = TestDataProvider.getLabTestResultRangeDTO();
        LabTestResultRange labTestResultRange = TestDataProvider.getLabTestResultRange();
        LabTestResultRange existingLabTestResultRangeEntity = TestDataProvider.getLabTestResultRange();
        List<LabTestResultRange> labTestResultRangesToUpdate = TestDataProvider.getLabTestResultRanges();
        List<LabTestResultRange> labTestResultRanges = TestDataProvider.getLabTestResultRanges();

        //when
        when(labTestResultRangesRepository.findByLabTestResultIdAndIsDeletedOrderByDisplayOrderAsc(labTestResultRangeRequestDTO.getLabTestResultId(),
                false)).thenReturn(labTestResultRanges);when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        when(labTestResultRangesRepository.findByIdsAndIsDeletedAndTenantId(
                List.of(TestConstants.ONE, TestConstants.TWO), false, labTestResultRangeRequestDTO.getTenantId()))
                .thenReturn(existingLabTestResultRanges);
        when(labTestResultRepository.findByIdAndIsDeletedAndTenantId(labTestResultRangeRequestDTO.getLabTestResultId(),
                false, labTestResultRangeRequestDTO.getTenantId())).thenReturn(labTestResult);
        when(modelMapper.map(labTestResultRangeDto, LabTestResultRange.class)).thenReturn(labTestResultRange);
        doNothing().when(modelMapper).map(labTestResultRangeDto, existingLabTestResultRangeEntity);
        when(labTestResultRangesRepository.saveAll(labTestResultRangesToUpdate)).thenReturn(labTestResultRangesToUpdate);

        //then
        List<LabTestResultRange> actualLabTestResultRanges = labTestResultRangesService
                .updateLabTestResultRanges(labTestResultRangeRequestDTO);
        assertNotNull(actualLabTestResultRanges);
        assertFalse(actualLabTestResultRanges.isEmpty());
        assertEquals(labTestResultRanges.size(), actualLabTestResultRanges.size());
    }

    @Test
    public void toVerifyUpdateLabTestResultRanges() {
        //given
        LabTestResultRangeRequestDTO labTestResultRangeRequestDTO = TestDataProvider.getLabTestResultRangeRequestDto();
        labTestResultRangeRequestDTO.setId(TestConstants.ZERO);
        LabTestResultRangeDTO secondLabTestResultRangeDTO = TestDataProvider.getLabTestResultRangeDTO();
        secondLabTestResultRangeDTO.setId(TestConstants.TWO);
        labTestResultRangeRequestDTO.getLabTestResultRanges().add(secondLabTestResultRangeDTO);
        LabTestResult labTestResult = TestDataProvider.getLabTestResult();
        List<LabTestResultRange> existingLabTestResultRanges = TestDataProvider.getLabTestResultRanges();
        LabTestResultRange labTestResultRange = TestDataProvider.getLabTestResultRange();
        List<LabTestResultRange> labTestResultRanges = TestDataProvider.getLabTestResultRanges();

        //when
        when(labTestResultRangesRepository.findByLabTestResultIdAndIsDeletedOrderByDisplayOrderAsc(labTestResultRangeRequestDTO.getLabTestResultId(),
                false)).thenReturn(labTestResultRanges);
        when(modelMapper.map(labTestResultRangeRequestDTO, LabTestResultRange.class)).thenReturn(labTestResultRange);
        doNothing().when(modelMapper).map(secondLabTestResultRangeDTO, existingLabTestResultRanges.get(0));
        when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        when(labTestResultRangesRepository.findByIdsAndIsDeletedAndTenantId(
                List.of(TestConstants.ONE, TestConstants.TWO), Boolean.FALSE,
                labTestResultRangeRequestDTO.getTenantId())).thenReturn(existingLabTestResultRanges);
        when(labTestResultRepository.findByIdAndIsDeletedAndTenantId(labTestResultRangeRequestDTO.getLabTestResultId(),
                false, labTestResultRangeRequestDTO.getTenantId())).thenReturn(labTestResult);

        //then
        List<LabTestResultRange> actualLabTestResultRanges = labTestResultRangesService
                .updateLabTestResultRanges(labTestResultRangeRequestDTO);
        assertNotNull(actualLabTestResultRanges);
        assertTrue(actualLabTestResultRanges.isEmpty());
    }



    @ParameterizedTest
    @ValueSource(longs = {1, 2})
    public void testRemoveLabTestResultRange(long id) {
        //given
        Optional<LabTestResultRange> labTestResultRange = Optional.of(TestDataProvider.getLabTestResultRange());
        LabTestResultRange resultRange = labTestResultRange.get();
        resultRange.setDeleted(Boolean.TRUE);

        //when
        when(labTestResultRangesRepository.findById(TestConstants.ONE)).thenReturn(labTestResultRange);
        when(labTestResultRangesRepository.findById(TestConstants.TWO)).thenReturn(Optional.empty());
        when(labTestResultRangesRepository.save(resultRange)).thenReturn(resultRange);

        //then
        boolean isRemoved = labTestResultRangesService.removeLabTestResultRange(id, resultRange.getTenantId());
        assertTrue(isRemoved);
    }

    @Test
    public void testGetLabTestResultRange() {
        //given
        List<LabTestResultRange> labTestResultRanges = TestDataProvider.getLabTestResultRanges();

        //when
        when(labTestResultRangesRepository.findByLabTestResultIdAndIsDeletedOrderByDisplayOrderAsc(TestConstants.ONE,
                false)).thenReturn(labTestResultRanges);

        //then
        List<LabTestResultRange> actualLabTestResultRanges = labTestResultRangesService.getLabTestResultRange(TestConstants.ONE);
        assertEquals(labTestResultRanges.size(), actualLabTestResultRanges.size());
        assertNotNull(actualLabTestResultRanges);
        assertFalse(actualLabTestResultRanges.isEmpty());
        assertEquals(labTestResultRanges.get(0), actualLabTestResultRanges.get(0));
    }
}
