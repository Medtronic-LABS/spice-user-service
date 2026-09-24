package com.mdtlabs.coreplatform.authservice.service;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;

/**
 * <p>
 * Mints an internal assertion for a historical, possibly inactive, user - so a migration script
 * can authenticate <em>as</em> that user through normal, scoped application APIs instead of via a
 * privileged bulk loader. See UHIS-2542.
 * </p>
 *
 * <p>
 * Callable only by a {@code JOB_USER} account that also holds the
 * {@link com.mdtlabs.coreplatform.commonservice.common.Constants#ROLE_MIGRATION_IMPERSONATOR} role
 * - this does not relax {@code /session}'s own {@code is_active} gate, which stays untouched.
 * </p>
 */
public interface MigrationImpersonationService {

    /**
     * <p>
     * Builds a {@link UserContextDTO} directly from the target user id (bypassing the
     * {@code is_active}/{@code /session} check) and mints an internal assertion for it.
     * </p>
     *
     * @param caller       the already-authenticated caller's context, as resolved from their own
     *                     bearer token; must be a JOB_USER holding
     *                     {@code ROLE_MIGRATION_IMPERSONATOR}
     * @param targetUserId the id of the (possibly inactive) user to mint an assertion for
     * @return a {@link ContextsDTO} carrying the target user's context and the minted assertion
     */
    ContextsDTO mintAssertionForUser(UserContextDTO caller, Long targetUserId);
}
