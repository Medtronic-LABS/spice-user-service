package com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.controller;

import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.LabTestResultRangeRequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResultRange;
import com.mdtlabs.coreplatform.spiceadminservice.labtestresultranges.service.LabTestResultRangesService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;

/**
 * <p>
 * This controller class maintains the CRUD operations for lab test result
 * ranges.
 * </p>
 *
 * @author Jeyaharini T A created on Feb 7, 2023
 *
 */
@RestController
@RequestMapping(value = "/labtest-result-ranges")
@Validated
public class LabTestResultRangesController {

    @Autowired
    private LabTestResultRangesService labTestResultRangesService;

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     * To add the lab test result ranges for the lab test result by its id.
     * </p>
     *
     * @param labTestResultRangeRequestDto entity
     * @return List of added LabTestResultRange
     */
    @UserTenantValidation
    @PostMapping("/create")
    public SuccessResponse<List<LabTestResultRange>> addLabTestResultRanges(
        @Valid @RequestBody LabTestResultRangeRequestDTO labTestResultRangeRequestDto) {
        labTestResultRangesService.addLabTestResultRanges(labTestResultRangeRequestDto);
        return new SuccessResponse<>(SuccessCode.LAB_TEST_RESULT_RANGE_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * To update the lab test result ranges.
     * </p>
     *
     * @param labTestResultRangeRequestDto entity
     * @return List of updated LabTestResultRange
     */
    @UserTenantValidation
    @PutMapping("/update")
    public SuccessResponse<List<LabTestResultRange>> updateLabTestResultRanges(
        @Valid @RequestBody LabTestResultRangeRequestDTO labTestResultRangeRequestDto) {
        labTestResultRangesService.updateLabTestResultRanges(labTestResultRangeRequestDto);
        return new SuccessResponse(SuccessCode.LAB_TEST_RESULT_RANGE_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * To remove the lab test result range by its id.
     * </p>
     *
     * @param id - lab test result id
     * @return boolean - true or false
     */
    @UserTenantValidation
    @PutMapping("/remove")
    public SuccessResponse<Boolean> removeLabTestResultRanges(@RequestBody CommonRequestDTO request) {
        labTestResultRangesService.removeLabTestResultRange(request.getId(), request.getTenantId());
        return new SuccessResponse<>(SuccessCode.LAB_TEST_RESULT_RANGE_DELETE, HttpStatus.OK);
    }

    /**
     * <p>
     * To list the lab test result range's by lab test result id.
     * </p>
     *
     * @param labTestResultId - lab test result id
     * @return List of LabTestResultRanges
     */
    @GetMapping("/details/{labTestResultId}")
    public SuccessResponse<List<LabTestResultRangeDTO>> getLabTestResultRanges(@PathVariable long labTestResultId) {
        List<LabTestResultRange> retrievedLabTestResultRanges = labTestResultRangesService
            .getLabTestResultRange(labTestResultId);
        if (!retrievedLabTestResultRanges.isEmpty()) {
            List<LabTestResultRangeDTO> labTestResultRanges = modelMapper.map(retrievedLabTestResultRanges,
                new TypeToken<List<LabTestResultRangeDTO>>() {
                }.getType());
            return new SuccessResponse(SuccessCode.GET_LAB_TEST_RESULT_RANGE, labTestResultRanges,
                labTestResultRanges.size(), HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_LAB_TEST_RESULT_RANGE, retrievedLabTestResultRanges, Constants.ZERO,
            HttpStatus.OK);
    }


}
