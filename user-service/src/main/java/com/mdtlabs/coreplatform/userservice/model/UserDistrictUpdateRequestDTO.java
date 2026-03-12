package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for POST /user/update-districts (Phase 3: DM).
 */
@Data
@NoArgsConstructor
public class UserDistrictUpdateRequestDTO {

    private Long userId;
    private List<Long> districtIds;
}
