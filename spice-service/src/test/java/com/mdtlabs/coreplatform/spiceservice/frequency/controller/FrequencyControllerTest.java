package com.mdtlabs.coreplatform.spiceservice.frequency.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.common.model.dto.spice.FrequencyDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Frequency;
import com.mdtlabs.coreplatform.spiceservice.frequency.service.impl.FrequencyServiceImpl;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.spiceservice.util.TestDataProvider;

/**
 * <p>
 *  FrequencyControllerTest class used to test all possible positive
 *  and negative cases for all methods and conditions used in FrequencyController class.
 * </p>
 *
 * @author Jaganathan created on Jan 30, 2023
 */
@ExtendWith(MockitoExtension.class)
public class FrequencyControllerTest {

    @InjectMocks
    private FrequencyController frequencyController;
    @Mock
    private FrequencyServiceImpl frequencyService;
    private Frequency otherFrequency = null;
    private Frequency frequency = TestDataProvider.getFrequency();;

    @Test
    @DisplayName("AddFrequency test")
    void addFrequency() {
        //given
        FrequencyDTO frequencyDTO = TestDataProvider.getFrequencyDTO();
        SuccessResponse<Frequency> frequencySuccessResponse;
        //when
        when(frequencyService.addFrequency(frequency)).thenReturn(frequency);
        //then
        frequencySuccessResponse = frequencyController.addFrequency(frequencyDTO);
        Assertions.assertEquals(frequencySuccessResponse.getStatusCode(), HttpStatus.CREATED);
        Assertions.assertEquals(frequencyService.addFrequency(frequency).getId(), frequency.getId());
        Assertions.assertNull(frequencyService.addFrequency(otherFrequency));
    }

    @Test
    @DisplayName("getFrequency test")
    void getFrequency() {
        //given
        SuccessResponse<Frequency> frequencySuccessResponse;
        long id = 1l;
        //when
        when(frequencyService.getFrequencyById(id)).thenReturn(frequency);
        //then
        frequencySuccessResponse = frequencyController.getFrequency(id);
        Assertions.assertEquals(frequencySuccessResponse.getStatusCode(),HttpStatus.OK);
        Assertions.assertEquals(frequencyService.getFrequencyById(id).getId(), frequency.getId());
        Assertions.assertEquals(frequencyService.getFrequencyById(0l), otherFrequency);
    }
}
