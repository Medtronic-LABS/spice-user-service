package com.mdtlabs.coreplatform.spiceservice.frequency.service;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.model.entity.spice.Frequency;
import com.mdtlabs.coreplatform.spiceservice.frequency.repository.FrequencyRepository;
import com.mdtlabs.coreplatform.spiceservice.frequency.service.impl.FrequencyServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *     FrequencyServiceImplTest class used to test all possible positive
 *     and negative cases for all methods and conditions used in FrequencyServiceImpl class.
 * </p>
 *
 * @author Jaganathan created on Feb 8, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class FrequencyServiceImplTest {

    @InjectMocks
    private FrequencyServiceImpl frequencyService;
    @Mock
    private FrequencyRepository frequencyRepository;
    private Frequency frequency = TestDataProvider.getFrequency();
    private List<Frequency> frequencies = new ArrayList<>();
    private  Frequency actualFrequency;
    private List<Frequency> actualFrequencies;

    @Test
    @DisplayName("AddFrequency NullTest")
    void addNullFrequency() {
        Assertions.assertThrows(BadRequestException.class, ()->{
            frequencyService.addFrequency(null);});
    }

    @Test
    @DisplayName("SaveFrequency Test")
    void saveFrequency() {
        //when
        when(frequencyRepository.save(frequency)).thenReturn(frequency);
        //then
        actualFrequency = frequencyService.addFrequency(frequency);
        Assertions.assertNotNull(actualFrequency);
        Assertions.assertEquals(frequency, actualFrequency);
    }

    @Test
    @DisplayName("FrequenciesEmptyCheck")
    void isEmptyCheck() {
        frequencies = List.of();
        Assertions.assertTrue(frequencies.isEmpty());
    }

    @Test
    @DisplayName("GetFrequenciesById Test")
    void getFrequencyById() {
        Assertions.assertTrue(frequencies.isEmpty());
        Assertions.assertEquals(0, frequencies.size());
        frequencies.add(frequency);
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencies);
        actualFrequency = frequencyService.getFrequencyById(1L);
        Assertions.assertEquals(frequency.getId(), actualFrequency.getId());

    }

    @Test
    @DisplayName("GetFrequencyByNameAndType Test")
    void getFrequencyByNameAndType() {
        Assertions.assertTrue(frequencies.isEmpty());
        frequencies.add(frequency);
        Assertions.assertNotNull(frequency);
        Assertions.assertNotNull(frequencies);
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencies);
        actualFrequency = frequencyService.getFrequencyByFrequencyNameAndType(frequency.getName(), frequency.getType());
        Assertions.assertEquals(frequency.getName(), actualFrequency.getName());
        Assertions.assertEquals(frequency.getType(), actualFrequency.getType());
        Assertions.assertEquals(frequency.getId(), actualFrequency.getId());
    }

    @Test
    @DisplayName("GetFrequencyByRiskLevel Test")
    void getFrequencyByRiskLevel() {
        Assertions.assertTrue(frequencies.isEmpty());
        frequencies.add(frequency);
        Assertions.assertNotNull(frequency);
        Assertions.assertNotNull(frequencies);
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencies);
        actualFrequencies = frequencyService.getFrequencyListByRiskLevel(frequency.getRiskLevel());
        Assertions.assertEquals(frequency.getRiskLevel(), actualFrequencies.get(0).getRiskLevel());
    }

    @Test
    @DisplayName("GetActiveFrequencies Test")
    void findByIsDeletedAndIsActiveTrue() {
        Assertions.assertTrue(frequencies.isEmpty());
        frequencies.add(frequency);
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencies);
        actualFrequencies = frequencyService.findByIsDeletedFalseAndIsActiveTrue();
        Assertions.assertEquals(frequencies.size(), actualFrequencies.size());

    }



}
