package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;

import jakarta.validation.Valid;
import lombok.Data;

@Data
public class UserWithSSRequestDTO {

    
    /**
     * User details. With {@code @JsonUnwrapped}, user fields can be sent at root level
     * so the request body remains backward compatible with the previous {@link UserRequestDTO}-only contract.
     */
    @Valid
    @JsonUnwrapped
    private UserRequestDTO user;

    /**
     * When non-null, the request is treated as Shasthya Kormi (SK) with Shebikas:
     * the same flow as POST /shasthya-shebika/kormi-with-shebikas is used.
     * Can be an empty list (SK with no shebikas).
     */
    private List<@Valid ShasthyaShebikaItemDTO> shasthyaShebikas;

    /**
     * Optional nested "users" array. Some clients send one wrapper object per group with
     * facility-like fields and a nested "users" array containing the actual user(s).
     * When present, use these inner users instead of this wrapper for processing.
     */
    private List<UserWithSSRequestDTO> users;
}
