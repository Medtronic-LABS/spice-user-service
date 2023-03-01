package com.mdtlabs.coreplatform.spiceadminservice.medication.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.model.dto.spice.MedicationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OtherMedicationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.Medication;
import com.mdtlabs.coreplatform.spiceadminservice.medication.service.MedicationService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;

/**
 * <p>
 * This class is a controller class to perform operation on medication entities.
 * </p>
 *
 * @author Niraimathi created on Jun 30, 2022
 */
@RestController
@RequestMapping("/medication")
@Validated
public class MedicationController {

    @Autowired
    private MedicationService medicationService;

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * <p>
     * This method is used to add a new medication.
     * </p>
     *
     * @param medications List of medication
     * @return List of medication entities
     */
    @PostMapping("/create")
    @UserTenantValidation
    public SuccessResponse<List<MedicationDTO>> addMedication(@Valid @RequestBody List<Medication> medications) {
        medicationService.addMedication(medications);
        return new SuccessResponse<>(SuccessCode.MEDICATION_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Used to update a medication detail like name, etc.,
     * </p>
     *
     * @param medication entity
     * @return Medication Entity
     */
    @UserTenantValidation
    @PutMapping("/update")
    public SuccessResponse<Medication> updateMedication(@Valid @RequestBody MedicationDTO medicationDto) {
        medicationService.updateMedication(modelMapper.map(medicationDto, Medication.class));
        return new SuccessResponse<>(SuccessCode.MEDICATION_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to retrieve single medication's details using
     * medicationId.
     * </p>
     *
     * @param requestDto - request dto
     * @return Medication Entity
     */
    @GetMapping("/details")
    public SuccessResponse<Medication> getMedicationById(@RequestBody RequestDTO requestDto) {
        return new SuccessResponse<>(SuccessCode.GET_MEDICATION,
                medicationService.getMedicationById(requestDto), HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to retreive all medication details.
     * </p>
     *
     * @param requestObject - request dto
     * @return List of Medication Entity
     */
    @UserTenantValidation
    @PostMapping("/list")
    public SuccessResponse<List<MedicationDTO>> getAllMedications(@RequestBody RequestDTO requestObject) {
        Map<String, Object> medications = medicationService.getAllMedications(requestObject);
        List<Medication> medicationList = medications.containsKey(Constants.MEDICATION_LIST)
            ? (List<Medication>) medications.get(Constants.MEDICATION_LIST)
            : new ArrayList<>();
        Long totalMedicationCount = medications.containsKey(Constants.TOTAL_COUNT)
            ? Long.parseLong(medications.get(Constants.TOTAL_COUNT).toString())
            : 0;
        List<MedicationDTO> medicationDtos = new ArrayList<>();
        if (!medicationList.isEmpty()) {
            modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
            medicationDtos = modelMapper.map(medicationList, new TypeToken<List<MedicationDTO>>() {
            }.getType());
        }
        return new SuccessResponse(SuccessCode.GET_MEDICATIONS, medicationDtos, totalMedicationCount,
                HttpStatus.OK);
    }

    /**
     * <p>
     * Used to soft delete a medication.
     * </p>
     * 
     * @param requestDto - request dto
     * @return Boolean - true or false
     */
    @UserTenantValidation
    @DeleteMapping("/remove")
    public SuccessResponse<Boolean> deleteMedicationById(@RequestBody RequestDTO requestDto) {
        medicationService.deleteMedicationById(requestDto);
        return new SuccessResponse<>(SuccessCode.MEDICATION_STATUS_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * Search and get medications list based on country.
     * </p>
     *
     * @param requestObject - request dto
     * @return List of Medication entity
     */
    @PostMapping("/search")
    public SuccessResponse<List<MedicationDTO>> searchMedications(@RequestBody RequestDTO requestObject) {
        List<Medication> medications = medicationService.searchMedications(requestObject);
        if (!medications.isEmpty()) {
            List<MedicationDTO> medicationDtos = modelMapper.map(medications, new TypeToken<List<MedicationDTO>>() {
            }.getType());
            return new SuccessResponse(SuccessCode.GET_MEDICATIONS, medicationDtos, medicationDtos.size(),
                    HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_MEDICATIONS, Constants.NO_DATA_LIST , 0, HttpStatus.OK);
    }

    /**
     * <p>
     * Used to validate a medication.
     * </p>
     *
     * @param medication - entity
     * @return boolean based on validation
     */
    @UserTenantValidation
    @PostMapping("/validate")
    public SuccessResponse<Boolean> validateMedication(@RequestBody MedicationDTO medicationDto) {
        medicationService.validateMedication(modelMapper.map(medicationDto, Medication.class));
        return new SuccessResponse<>(SuccessCode.VALIDATE_MEDICATION, HttpStatus.OK);
    }

    /**
     * <p>
     * To get the other medication details.
     * </p>
     * 
     * @param countryId - country id
     * @return OtherMedicationDTO - entity
     */
    @GetMapping("/other-medication/{countryId}")
    public ResponseEntity<OtherMedicationDTO> getOtherMedications(@PathVariable(Constants.COUNTRY_ID) long countryId) {
        Medication medication = medicationService.getOtherMedication(countryId);
        if(Objects.isNull(medication)) {
        	throw new DataNotAcceptableException(12008);
        }
        OtherMedicationDTO otherMedicationDto = modelMapper.map(medication, OtherMedicationDTO.class);
        return ResponseEntity.ok().body(otherMedicationDto);
    }
}
