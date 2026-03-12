package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for POST /user/update-branches (Phase 3: Branch/AM/DM).
 */
@Data
@NoArgsConstructor
public class UserBranchUpdateRequestDTO {

    private Long userId;
    private List<Long> branchIds;
}
