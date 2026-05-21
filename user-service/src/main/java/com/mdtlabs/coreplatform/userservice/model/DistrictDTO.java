package com.mdtlabs.coreplatform.userservice.model;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for district list APIs in user-service.
 */
@Data
@NoArgsConstructor
public class DistrictDTO {

    private Long id;

    private String name;

    private String code;

    private Long tenantId;

    private String status;

    private Long countryId;

    private Long divisionId;
}
