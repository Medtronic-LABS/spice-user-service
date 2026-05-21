package com.mdtlabs.coreplatform.userservice.model;

import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for POST /user/report/user/districts.
 */
@Data
@NoArgsConstructor
public class UserReportDistrictRequestDTO {

    @NotNull
    private Long userId;

    @NotNull
    private Long countryId;

    private Long divisionId;
}
