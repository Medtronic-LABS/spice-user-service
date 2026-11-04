package com.mdtlabs.coreplatform.authservice.authenticationserver;

/**
 * A device binding that passed validation in {@link AuthenticationProvider} and must be committed by
 * {@link AuthenticationSuccess} once the login can no longer fail on role resolution (UHIS-3229).
 * Carried as a request attribute under {@link #REQUEST_ATTRIBUTE}.
 *
 * @param userId   the authenticated user's id
 * @param username the authenticated user's login name
 * @param deviceId raw device id header value
 */
public record PendingDeviceBind(Long userId, String username, String deviceId) {

    public static final String REQUEST_ATTRIBUTE = PendingDeviceBind.class.getName();
}
