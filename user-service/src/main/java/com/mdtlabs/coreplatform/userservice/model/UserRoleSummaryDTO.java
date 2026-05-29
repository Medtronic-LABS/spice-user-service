package com.mdtlabs.coreplatform.userservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lightweight response dto for user list by role names endpoint.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleSummaryDTO {

    private Long id;

    private String name;

    private String username;

    private String role;
}
