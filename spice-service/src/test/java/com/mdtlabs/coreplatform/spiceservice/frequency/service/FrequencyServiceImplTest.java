package com.mdtlabs.coreplatform.spiceservice.frequency.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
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
    private List<Frequency> frequencies;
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
    @DisplayName("GetFrequenciesById Test")
    void getFrequencyById() {
        //given
        Long id = 1l;
        frequencies = new ArrayList<>();
        List<Frequency> frequencyList = List.of(frequency);
        //when
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencyList);
        //then
        actualFrequency = frequencyService.getFrequencyById(id);
        Assertions.assertTrue(frequencies.isEmpty());
        Assertions.assertFalse(frequencyList.isEmpty());
        Assertions.assertEquals(frequency.getId(), actualFrequency.getId());

    }

    @Test
    @DisplayName("GetFrequencyByIdNull Test")
    void getFrequencyByIdNull() {
        //given
        Long id = 0l;
        frequencies = new ArrayList<>();
        //when
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencies);
        //then
        actualFrequency = frequencyService.getFrequencyById(id);
        Assertions.assertTrue(frequencies.isEmpty());
        Assertions.assertEquals(null, actualFrequency);
    }
    @Test
    @DisplayName("GetFrequencyByNameAndType Test")
    void getFrequencyByNameAndType() {
        //given
        frequencies  = new ArrayList<>();
        List<Frequency> frequencyList = List.of(frequency);
        //when
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencyList);
        //then
        actualFrequency = frequencyService
                .getFrequencyByFrequencyNameAndType(frequency.getName(), frequency.getType());
        Assertions.assertTrue(frequencies.isEmpty());
        Assertions.assertEquals(frequency.getName(), actualFrequency.getName());
        Assertions.assertEquals(frequency.getType(), actualFrequency.getType());
        Assertions.assertEquals(frequency.getId(), actualFrequency.getId());
        Assertions.assertEquals(actualFrequency.getName(), frequencyList.get(0).getName());
        //given
        frequencies  = new ArrayList<>();
        //when
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencies);
        //then
        actualFrequency = frequencyService.getFrequencyByFrequencyNameAndType(Constants.EMPTY, Constants.EMPTY);
        Assertions.assertEquals(null, actualFrequency);
    }

    @Test
    @DisplayName("GetFrequencyByRiskLevel Test")
    void getFrequencyByRiskLevel() {
        //given
        frequencies  = new ArrayList<>();
        List<Frequency> frequencyList = List.of(frequency);
        //when
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencyList);
        //then
        Assertions.assertTrue(frequencies.isEmpty());
        Assertions.assertNotNull(frequencyList);
        actualFrequencies = frequencyService.getFrequencyListByRiskLevel(frequency.getRiskLevel());
        Assertions.assertEquals(frequency.getRiskLevel(), actualFrequencies.get(0).getRiskLevel());
    }

    @Test
    @DisplayName("GetActiveFrequencies Test")
    void findByIsDeletedAndIsActiveTrue() {
        //given
        frequencies = new ArrayList<>();
        List<Frequency> frequencyList = List.of(frequency);
        //when
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencyList);
        //then
        Assertions.assertTrue(frequencies.isEmpty());
        actualFrequencies = frequencyService.findByIsDeletedFalseAndIsActiveTrue();
        Assertions.assertEquals(frequencyList.size(), actualFrequencies.size());
        Assertions.assertEquals(frequencyList.get(0), actualFrequencies.get(0));
        Assertions.assertEquals(frequencyList.get(0).getId(), actualFrequencies.get(0).getId());
        Assertions.assertEquals(frequencyList.get(0).getName(), actualFrequencies.get(0).getName());

        //given
        frequencies = List.of(frequency);
        Assertions.assertFalse(frequencies.isEmpty());
        actualFrequencies = frequencyService.findByIsDeletedFalseAndIsActiveTrue();
        Assertions.assertEquals(frequencies, actualFrequencies);
        Assertions.assertEquals(frequencies.size(), actualFrequencies.size());
    }

    @Test
    @DisplayName("GetFrequencyByCultureId Test")
    void testGetFrequencyByCulture() {
        //given
        Long cultureId = 1l;
        frequencies = new ArrayList<>();
        List<Frequency> frequencyList = List.of(frequency);
        //when
        when(frequencyRepository.findByIsDeletedFalseAndIsActiveTrueOrderByDisplayOrderAsc()).thenReturn(frequencyList);
        //then
        Assertions.assertTrue(frequencies.isEmpty());
        actualFrequencies = frequencyService.findByCultureIdAndIsDeletedFalseAndIsActiveTrue(cultureId);
        Assertions.assertTrue(frequencies.isEmpty());
        Assertions.assertEquals(frequencyList.get(0).getCultureId(), actualFrequencies.get(0).getCultureId());
        //given
        frequencies = List.of(frequency);
        Assertions.assertFalse(frequencies.isEmpty());
        actualFrequencies = frequencyService.findByCultureIdAndIsDeletedFalseAndIsActiveTrue(cultureId);
        Assertions.assertEquals(frequencies.size(), actualFrequencies.size());
        Assertions.assertEquals(frequencies.get(0).getCultureId(), actualFrequencies.get(0).getCultureId());
    }


}
