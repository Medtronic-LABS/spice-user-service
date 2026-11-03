package com.mdtlabs.coreplatform.authservice.exception;

/**
 * <p>
 * Thrown when a Remember me token cannot be exchanged for a session: unknown, expired, revoked,
 * or reused after rotation.
 * </p>
 */
public class InvalidPersistentSessionException extends RuntimeException {

    private final boolean concurrentRotation;

    public InvalidPersistentSessionException(String message) {
        this(message, false);
    }

    public InvalidPersistentSessionException(String message, boolean concurrentRotation) {
        super(message);
        this.concurrentRotation = concurrentRotation;
    }

    /**
     * @return true when the token was rotated moments ago by another request (e.g. a second tab).
     *         The caller should retry with the cookie the browser now holds; the family is NOT revoked.
     */
    public boolean isConcurrentRotation() {
        return concurrentRotation;
    }
}
