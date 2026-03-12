package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for POST /user/update-upazilas (Phase 3: AM).
 */
@Data
@NoArgsConstructor
public class UserChiefdomUpdateRequestDTO {

    private Long userId;
    private List<Long> chiefdomIds;
}
