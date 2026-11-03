package com.mdtlabs.coreplatform.authservice.service;

import java.util.Collection;
import java.util.Date;

import com.mdtlabs.coreplatform.authservice.exception.InvalidPersistentSessionException;

/**
 * <p>
 * Server-managed "Remember me" sessions (UHIS-2851). The raw token only ever exists in the response
 * cookie; the database holds its SHA-256 digest.
 * </p>
 */
public interface PersistentSessionService {

    /** A freshly issued token and its (absolute) expiry. */
    record IssuedSession(String token, Date expiresAt) {
    }

    /** Result of a successful rotation: the owner, the replacement token and the unchanged absolute expiry. */
    record RotatedSession(Long userId, String client, String token, Date expiresAt, Long previousId, Long newId) {

        public RotatedSession(Long userId, String client, String token, Date expiresAt) {
            this(userId, client, token, expiresAt, null, null);
        }
    }

    boolean isEnabled();

    /** Lifetime of a persistent session in seconds (for the cookie max-age). */
    long getLifetimeSeconds();

    /** Starts a new family for a user who just authenticated with their credentials. */
    IssuedSession issue(Long userId, String client, String userAgent, String ipAddress);

    /**
     * Exchanges a live token for a new one in the same family. The absolute expiry is not extended.
     * Presenting an already-rotated token outside the grace window revokes the whole family.
     *
     * @throws InvalidPersistentSessionException if the token cannot be used
     */
    RotatedSession rotate(String rawToken, String userAgent, String ipAddress);

    /**
     * Undoes a rotation whose response never reached the browser: the previous token becomes usable again and
     * the unissued successor is deleted. Without this the browser keeps a revoked cookie and its next attempt
     * after the grace window is misread as token reuse, which revokes the whole family.
     */
    void rollbackRotation(RotatedSession rotated);

    /** Revokes the session behind the presented token (logout). Unknown tokens are ignored. */
    void revokeByToken(String rawToken);

    /** Revokes every live session of the given users (password change/reset, account disable). */
    void revokeAllForUsers(Collection<Long> userIds);

    /** Deletes rows that expired before the retention cut-off. */
    int purgeExpired();
}
