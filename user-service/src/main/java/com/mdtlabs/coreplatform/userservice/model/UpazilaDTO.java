package com.mdtlabs.coreplatform.userservice.model;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for upazila (chiefdom) list APIs in user-service.
 */
@Data
@NoArgsConstructor
public class UpazilaDTO {

    private Long id;

    private String name;

    private String code;

    private Long tenantId;

    private Long countryId;

    private Long districtId;
}
