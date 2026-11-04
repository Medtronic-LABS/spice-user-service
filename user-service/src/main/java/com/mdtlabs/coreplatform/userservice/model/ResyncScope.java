package com.mdtlabs.coreplatform.userservice.model;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * <p>
 * Part of a user's synced data that a remote resync makes the device download again (UHIS-3301).
 * The device also resets everything below the chosen level (households → members → assessment
 * history). Stored by name in user_resync_request.resync_scope.
 * </p>
 */
public enum ResyncScope {
    HOUSEHOLDS,
    MEMBERS,
    ASSESSMENT_HISTORY;

    /**
     * Reads a scope from the request body. An unknown value maps to null, so the service rejects it
     * with a validation error instead of the request failing to parse. The app ignores a token with
     * an unknown scope, which would leave the reset silently unapplied.
     *
     * @param name the scope name
     * @return the scope, or null when the name is missing or unknown
     */
    @JsonCreator
    public static ResyncScope fromName(String name) {
        return Arrays.stream(values()).filter(scope -> scope.name().equals(name)).findFirst().orElse(null);
    }
}
