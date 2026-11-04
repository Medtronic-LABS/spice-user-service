package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    /**
     * The current resync requests of the given users; users without one are simply missing.
     *
     * @param userIds the user ids
     * @return the active, non-deleted rows of those users
     */
    List<UserResyncRequest> findByUserIdInAndIsActiveTrueAndIsDeletedFalse(List<Long> userIds);

    /**
     * Lists resync requests, filtered by user, active state and frozen state.
     *
     * @param allUsers   true to ignore {@code userIds}
     * @param userIds    the users to list (a placeholder when {@code allUsers})
     * @param activeOnly true for current requests only
     * @param frozen     the frozen state to match, or null for both
     * @param pageable   page and sort
     * @return the matching non-deleted requests
     */
    @Query("SELECT r FROM UserResyncRequest r WHERE r.isDeleted = false "
            + "AND (:allUsers = true OR r.userId IN :userIds) "
            + "AND (:activeOnly = false OR r.isActive = true) "
            + "AND (:frozen IS NULL OR r.isFrozen = :frozen)")
    Page<UserResyncRequest> searchResyncRequests(@Param("allUsers") boolean allUsers, @Param("userIds") List<Long> userIds,
                                                 @Param("activeOnly") boolean activeOnly, @Param("frozen") Boolean frozen,
                                                 Pageable pageable);
}
