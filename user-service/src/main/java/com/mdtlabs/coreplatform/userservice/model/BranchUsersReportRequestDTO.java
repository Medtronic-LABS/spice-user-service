package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for `POST /user/tagged-users` (filters by `branchIds` and `userRoles`).
 */
@Data
@NoArgsConstructor
public class BranchUsersReportRequestDTO {

    @NotEmpty
    private List<Long> branchIds;

    @NotEmpty
    private List<String> userRoles;
}
