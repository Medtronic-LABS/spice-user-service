package com.mdtlabs.coreplatform.userservice.util;

import java.util.Collection;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * <p>
 * Revokes "Remember me" sessions (UHIS-2851) when an account's credentials or status change. The
 * {@code persistent_session} table is owned by auth-service, but password reset/change and account
 * deactivation are performed here, and this service invalidates auth tokens directly rather than
 * through auth-service, so it must revoke persistent sessions the same way.
 * </p>
 */
@Component
public class PersistentSessionRevoker {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Revokes every live persistent session of the given users. Never throws: failing to revoke must not
     * break the password change itself, and the refresh endpoint re-checks the user on every use.
     */
    // REQUIRES_NEW: a failed statement aborts a PostgreSQL transaction, so it must not share the caller's
    // (e.g. the password save) while we swallow the error.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeForUsers(Collection<Long> userIds) {
        if (null == userIds || userIds.isEmpty()) {
            return;
        }
        try {
            entityManager.createNativeQuery("UPDATE persistent_session SET revoked_at = now(), updated_at = now() "
                            + "WHERE user_id IN (:userIds) AND revoked_at IS NULL")
                    .setParameter("userIds", List.copyOf(userIds))
                    .executeUpdate();
        } catch (RuntimeException exception) {
            Logger.logError("[revokeForUsers] Failed to revoke persistent sessions for userIds=" + userIds, exception);
        }
    }
}
