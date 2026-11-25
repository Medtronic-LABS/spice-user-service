package com.mdtlabs.coreplatform.userservice.model;

/**
 * <p>
 * Per-user result of PUT /user/resync (UHIS-3301): what the freeze or release did to that user.
 * </p>
 */
public enum ResyncFreezeOutcome {
    /**
     * The user's active resync request is now frozen and their sessions were revoked.
     */
    FROZEN,
    /**
     * The user's frozen resync request was released and their sessions were revoked.
     */
    RELEASED,
    /**
     * Release asked for a user with no frozen resync request: nothing was changed and their
     * session was left valid.
     */
    NOT_FROZEN
}
