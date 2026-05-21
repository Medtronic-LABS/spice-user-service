package com.mdtlabs.coreplatform.userservice.model;

import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for POST /user/report/upazilas (report upazila / chiefdom filter list).
 */
@Data
@NoArgsConstructor
public class UserReportUpazilaRequestDTO {

    @NotNull
    private Long userId;

    @NotNull
    private Long countryId;

    private Long divisionId;

    private Long districtId;
}
