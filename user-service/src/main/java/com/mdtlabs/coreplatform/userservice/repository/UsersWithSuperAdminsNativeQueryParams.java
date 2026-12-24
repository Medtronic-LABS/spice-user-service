package com.mdtlabs.coreplatform.userservice.repository;

/**
 * Bind parameters for {@link UserRepository#getUsersWithSuperAdminsNative}.
 */
public record UsersWithSuperAdminsNativeQueryParams(
        Long[] tenantIds,
        String searchTerm,
        String[] roles,
        String[] notInRoles,
        String userName,
        boolean includesDisabled,
        Long loggedInUserId,
        boolean applyRoleLevelFilter,
        Long viewerRoleLevel,
        boolean includeLoggedInUser) {
}
