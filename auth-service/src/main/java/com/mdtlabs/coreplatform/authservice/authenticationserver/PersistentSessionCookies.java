package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.Cookie.SameSite;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

import jakarta.servlet.http.HttpServletRequest;

/**
 * <p>
 * Builds, clears and reads the {@code RememberMe} cookie (UHIS-2851). Attributes mirror the AuthCookie
 * (HttpOnly, Secure, SameSite Strict - None in the dev environment), but the path is scoped to the
 * auth-service prefix so the browser sends it only to /refresh and /logout, never to API calls.
 * </p>
 */
@Component
public class PersistentSessionCookies {

    public static final String COOKIE_NAME = "RememberMe";

    @Value("${app.domain-name:}")
    private String domainName;

    @Value("${app.environment:}")
    private String environment;

    @Value("${app.persistent-session.cookie-path:/auth-service}")
    private String cookiePath;

    public ResponseCookie issue(String token, long maxAgeSeconds) {
        return base(token).maxAge(Duration.ofSeconds(Math.max(maxAgeSeconds, 0))).build();
    }

    public ResponseCookie clear() {
        return base("").maxAge(Duration.ZERO).build();
    }

    /**
     * Session-lifetime marker for logins WITHOUT Remember me. The common-service AuthenticationFilter re-issues
     * the AuthCookie on every request; while this marker is present it re-issues it without a Max-Age.
     */
    public ResponseCookie sessionMarker() {
        return markerBase("1").build();
    }

    public ResponseCookie clearSessionMarker() {
        return markerBase("").maxAge(Duration.ZERO).build();
    }

    private ResponseCookie.ResponseCookieBuilder markerBase(String value) {
        SameSite sameSite = Constants.DEV_ENVIRONMENT.equals(environment) ? SameSite.NONE : SameSite.STRICT;
        return ResponseCookie.from(Constants.AUTH_SESSION_MARKER_COOKIE_NAME, value)
                .domain(domainName)
                .httpOnly(Boolean.TRUE).secure(Boolean.TRUE)
                .sameSite(sameSite.attributeValue())
                .path(Constants.FORWARD_SLASH);
    }

    public Optional<String> read(HttpServletRequest request) {
        if (null == request.getCookies()) {
            return Optional.empty();
        }
        return Arrays.stream(request.getCookies())
                .filter(cookie -> COOKIE_NAME.equals(cookie.getName()))
                .map(jakarta.servlet.http.Cookie::getValue)
                .filter(value -> null != value && !value.isBlank())
                .findFirst();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        SameSite sameSite = Constants.DEV_ENVIRONMENT.equals(environment) ? SameSite.NONE : SameSite.STRICT;
        return ResponseCookie.from(COOKIE_NAME, value)
                .domain(domainName)
                .httpOnly(Boolean.TRUE).secure(Boolean.TRUE)
                .sameSite(sameSite.attributeValue())
                .path(cookiePath);
    }
}
