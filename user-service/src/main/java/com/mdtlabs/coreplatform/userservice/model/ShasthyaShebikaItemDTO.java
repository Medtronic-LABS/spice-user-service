package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShasthyaShebikaItemDTO {

    /**
     * Shasthya Shebika entity ID. If present, update existing; if null, create new.
     */
    private Long id;

    @NotBlank(message = "SS name is required")
    private String name;

    @NotBlank(message = "SS ID is required")
    private String ssId;

    private String phoneNumber;

    private List<Long> subVillageIds;
}

