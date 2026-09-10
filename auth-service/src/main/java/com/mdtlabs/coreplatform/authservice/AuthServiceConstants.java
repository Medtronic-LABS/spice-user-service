package com.mdtlabs.coreplatform.authservice;

/**
 * <p>
 * To define the constants used within auth-service that are not shared with any other service.
 * </p>
 */
public class AuthServiceConstants {

    /**
     * Stand-in value minted into an internal assertion's {@code authorization} field in place of
     * the caller's live bearer token/cookie, so the assertion's signed (not encrypted) claims never
     * carry a credential that is recoverable from any header-capturing log/APM span for the
     * assertion's TTL. {@code AuthenticationFilter.setAuthenticationInSecurityContext} only checks
     * this field for non-null before authenticating the fast path, so a placeholder satisfies it
     * exactly as the real value would.
     */
    public static final String INTERNAL_ASSERTION_AUTH_PLACEHOLDER = "internal-assertion";

}
