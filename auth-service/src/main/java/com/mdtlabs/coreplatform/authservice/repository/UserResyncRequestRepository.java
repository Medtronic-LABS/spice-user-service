package com.mdtlabs.coreplatform.authservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserResyncRequest;

/**
 * <p>
 * Repository for {@link UserResyncRequest}: a user's remote resync requests (UHIS-3301). At most one
 * row per user is active (enforced by the uq_user_resync_request_active partial unique index).
 * </p>
 */
@Repository
public interface UserResyncRequestRepository extends JpaRepository<UserResyncRequest, Long> {

    /**
     * The user's current resync request, or null when none was ever made.
     *
     * @param userId the user id
     * @return the active, non-deleted row, or null
     */
    UserResyncRequest findByUserIdAndIsActiveTrueAndIsDeletedFalse(Long userId);
}
