package com.mdtlabs.coreplatform.spiceservice.frequency.controller;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.spice.FrequencyDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Frequency;
import com.mdtlabs.coreplatform.spiceservice.frequency.service.FrequencyService;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceservice.message.SuccessResponse;

/**
 * This class implements the handles the REST API calls for the frequency entity
 * and is responsible for responding with corresponding response.
 *
 * @since Jun 20, 2022
 * @author Niraimathi
 */
@RequestMapping("/frequency")
@RestController
public class FrequencyController {

    @Autowired
    private FrequencyService frequencyService;
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * This method is used to add a new frequency.
     *
     * @param frequencyDto - entity
     * @return Frequency Entity
     */
    @PostMapping
    public SuccessResponse<Frequency> addFrequency(@RequestBody FrequencyDTO frequencyDto) {
        return new SuccessResponse<>(SuccessCode.FREQUENCY_SAVE,
                frequencyService.addFrequency(modelMapper.map(frequencyDto, Frequency.class)), HttpStatus.CREATED);
    }

    /**
     * This method is used to get a frequency based on its id.
     *
     * @param id frequency Id
     * @return Frequency Entity.
     */
    @GetMapping(value = "/{id}")
    public SuccessResponse<Frequency> getFrequency(@PathVariable(Constants.ID) long id) {
        return new SuccessResponse<>(SuccessCode.GET_FREQUENCY, frequencyService.getFrequencyById(id), HttpStatus.OK);
    }
}
