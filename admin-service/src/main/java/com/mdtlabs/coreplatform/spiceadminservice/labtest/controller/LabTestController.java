package com.mdtlabs.coreplatform.spiceadminservice.labtest.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTest;
import com.mdtlabs.coreplatform.spiceadminservice.labtest.service.LabTestService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;

/**
 * <p>
 * This class is a controller class to perform operation on Labtest entities.
 * </p>
 *
 * @author Niraimathi S created on Feb 09, 2023
 */
@RestController
@RequestMapping(value = "/labtest")
@Validated
public class LabTestController {

    @Autowired
    private LabTestService labTestService;
    
    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     * This method is used to add a new Labtest.
     * </p>
     *
     * @param labTestDto - entity
     * @return LabTest Entity.
     */
    @UserTenantValidation
    @PostMapping("/create")
    public SuccessResponse<LabTest> addLabTest(@Valid @RequestBody LabTestDTO labTestDto) {
        Logger.logInfo("In Labtest Controller, creating a new labtest");
        labTestService.addLabTest(modelMapper.map(labTestDto, LabTest.class));
        return new SuccessResponse<>(SuccessCode.LABTEST_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * This method is used to get list of Labtests under a country.
     * </p>
     *
     * @param requestObject - request dto
     * @return List of LabTest Entities.
     */
    @UserTenantValidation
    @PostMapping("/list")
    public SuccessResponse<List<LabTestDTO>> getAllLabTests(@RequestBody RequestDTO requestObject) {
        Logger.logInfo("In Labtest Controller, getting labtest list");
        ResponseListDTO response = labTestService.getAllLabTests(requestObject);
        if ((Objects.isNull(response.getTotalCount()) || 0L == response.getTotalCount())) {
            return new SuccessResponse(SuccessCode.GET_LABTESTS, response.getData(), HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_LABTESTS, response.getData(), response.getTotalCount(),
            HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to search a labtest using labtest name.
     * </p>
     *
     * @param requestDto - request dto
     * @return List of LabTest entities.
     */
    @PostMapping("/search")
    public List<Map> searchLabtests(@RequestBody RequestDTO requestDto) {
        Logger.logInfo("In Labtest Controller, searching labtest");
        List<Map> labTests = labTestService.searchLabTests(requestDto);
        return Objects.isNull(labTests) ? new ArrayList<>() : labTests;
    }

    /**
     * <p>
     * Used to soft delete a labtest.
     * </p>
     *
     * @param requestDto Request data containing labtest id.
     * @return Boolean True if labtest removed else false.
     */
    @UserTenantValidation
    @DeleteMapping("/remove")
    public SuccessResponse<Boolean> removeLabTest(@RequestBody RequestDTO requestDto) {
        Logger.logInfo("In Labtest Controller, removing a labtest");
        labTestService.removeLabTest(requestDto, true);
        return new SuccessResponse<>(SuccessCode.LABTEST_DELETE, HttpStatus.OK);
    }

    /**
     * <p>
     * Used to update a labTest detail like name, etc.
     * </p>
     *
     * @param labTest - entity
     * @return labTest Entity
     */
    @UserTenantValidation
    @PatchMapping("/update")
    public SuccessResponse<LabTest> updateLabTest(@Valid @RequestBody LabTestDTO labTestDto) {
        Logger.logInfo("In Labtest Controller, updating labtest list");
        labTestService.updateLabTest(modelMapper.map(labTestDto, LabTest.class));
        return new SuccessResponse<>(SuccessCode.LABTEST_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to retrieve single labtest's details using labTestId.
     * </p>
     *
     * @param requestDto Request data containing labtest id.
     * @return LabTest Entity
     */
    @UserTenantValidation
    @PostMapping("/details")
    public SuccessResponse<LabTest> getLabTestById(@RequestBody RequestDTO requestDto) {
        Logger.logInfo("In Labtest Controller, getting a labtest details");
        return new SuccessResponse<>(SuccessCode.GET_LABTEST, labTestService.getLabTestById(requestDto), HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to retrieve single labtest results details using
     * labTestId.
     * </p>
     *
     * @param labTestId - lab test id
     * @return LabTest Entity
     */
    @GetMapping("/labtest-result/{id}")
    public List<LabTestResultDTO> getLabTestResultsById(@PathVariable(value = Constants.ID) long labTestId) {
        Logger.logInfo("In Labtest Controller, getting a labtest results");
        return labTestService.getLabTestResultsById(labTestId);
    }

    /**
     * <p>
     * Validates the labTest.
     * </p>
     *
     * @param labTest - entity
     * @return Boolean - true or false
     */
    @GetMapping("/validate")
    public SuccessResponse<Boolean> validateLabTest(@Valid @RequestBody LabTestDTO labTestDto) {
        Logger.logInfo("In Labtest Controller, validating a labtest");
        labTestService.validateLabTest(modelMapper.map(labTestDto, LabTest.class));
        return new SuccessResponse<>(SuccessCode.LABTEST_VALIDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * Gets single LabTest Entity based on the labTest name and countryId.
     * </p>
     *
     * @param searchRequestDto - search request dto
     * @return LabTest Entity
     */
    @PostMapping("/patient-labtest/get-by-name")
    public ResponseEntity<LabTest> getLabTestbyName(@RequestBody SearchRequestDTO searchRequestDto) {
        Logger.logInfo("In Labtest Controller, getting a labtest");
        return ResponseEntity.ok()
            .body(labTestService.getLabTestbyName(searchRequestDto.getSearchTerm(), searchRequestDto.getCountryId()));
    }

    /**
     * <p>
     * Get a List of LabTest based on list of labtest Ids.
     * </p>
     *
     * @param labTestIds - set of lab test ids
     * @return List of LabTest Entity.
     */
    @PostMapping("/patient-labtest/get-list-by-ids")
    public ResponseEntity<List<LabTest>> getLabTestsById(@RequestBody Set<Long> labTestIds) {
        Logger.logInfo("In Labtest Controller, getting labtest list");
        return ResponseEntity.ok().body(labTestService.getLabTestsById(labTestIds));
    }
}
