package com.mdtlabs.coreplatform.authservice.repository;

import java.util.Collection;
import java.util.Date;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.authservice.model.PersistentSession;

/**
 * <p>
 * Repository for {@link PersistentSession}.
 * </p>
 */
@Repository
public interface PersistentSessionRepository extends JpaRepository<PersistentSession, Long> {

    Optional<PersistentSession> findByTokenHash(String tokenHash);

    /** Atomically revokes a still-live row; returns 1 only for the caller that wins a rotation race. */
    @Transactional
    @Modifying
    @Query("UPDATE PersistentSession s SET s.revokedAt = :now WHERE s.id = :id AND s.revokedAt IS NULL")
    int revokeIfActive(@Param("id") Long id, @Param("now") Date now);

    /** Reverses a rotation: makes the previous row live again. */
    @Transactional
    @Modifying
    @Query("UPDATE PersistentSession s SET s.revokedAt = NULL, s.replacedBy = NULL WHERE s.id = :id")
    int reactivate(@Param("id") Long id);

    @Transactional
    @Modifying
    @Query("UPDATE PersistentSession s SET s.replacedBy = :replacedBy WHERE s.id = :id")
    int markReplaced(@Param("id") Long id, @Param("replacedBy") Long replacedBy);

    @Transactional
    @Modifying
    @Query("UPDATE PersistentSession s SET s.revokedAt = :now WHERE s.familyId = :familyId AND s.revokedAt IS NULL")
    int revokeFamily(@Param("familyId") String familyId, @Param("now") Date now);

    @Transactional
    @Modifying
    @Query("UPDATE PersistentSession s SET s.revokedAt = :now WHERE s.userId IN :userIds AND s.revokedAt IS NULL")
    int revokeAllForUsers(@Param("userIds") Collection<Long> userIds, @Param("now") Date now);

    @Transactional
    @Modifying
    @Query("DELETE FROM PersistentSession s WHERE s.expiresAt < :cutoff")
    int deleteExpiredBefore(@Param("cutoff") Date cutoff);
}
