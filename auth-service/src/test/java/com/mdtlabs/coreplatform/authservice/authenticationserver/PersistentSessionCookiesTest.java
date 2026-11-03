package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

import jakarta.servlet.http.Cookie;

class PersistentSessionCookiesTest {

    private PersistentSessionCookies cookies;

    @BeforeEach
    void setUp() {
        cookies = new PersistentSessionCookies();
        ReflectionTestUtils.setField(cookies, "domainName", "example.org");
        ReflectionTestUtils.setField(cookies, "environment", "prod");
        ReflectionTestUtils.setField(cookies, "cookiePath", "/auth-service");
    }

    @Test
    void issue_isHttpOnlySecureStrictAndPathScoped() {
        String header = cookies.issue("tok", 1209600).toString();

        assertTrue(header.startsWith("RememberMe=tok"));
        assertTrue(header.contains("HttpOnly"));
        assertTrue(header.contains("Secure"));
        assertTrue(header.contains("SameSite=Strict"));
        assertTrue(header.contains("Path=/auth-service"));
        assertTrue(header.contains("Domain=example.org"));
        assertTrue(header.contains("Max-Age=1209600"));
    }

    @Test
    void issue_usesSameSiteNoneOnlyInDevEnvironment() {
        ReflectionTestUtils.setField(cookies, "environment", Constants.DEV_ENVIRONMENT);

        assertTrue(cookies.issue("tok", 10).toString().contains("SameSite=None"));
    }

    @Test
    void issue_neverEmitsNegativeMaxAge() {
        assertTrue(cookies.issue("tok", -50).toString().contains("Max-Age=0"));
    }

    @Test
    void clear_expiresImmediatelyWithSameAttributes() {
        ResponseCookie cleared = cookies.clear();
        String header = cleared.toString();

        assertEquals("", cleared.getValue());
        assertTrue(header.contains("Max-Age=0"));
        assertTrue(header.contains("HttpOnly"));
        assertTrue(header.contains("Path=/auth-service"));
    }

    @Test
    void read_findsCookieIgnoringOthersAndBlanks() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(Constants.AUTH_COOKIE_NAME, "auth"), new Cookie("RememberMe", "abc"));

        assertEquals("abc", cookies.read(request).orElseThrow());

        MockHttpServletRequest blank = new MockHttpServletRequest();
        blank.setCookies(new Cookie("RememberMe", ""));
        assertFalse(cookies.read(blank).isPresent());
        assertFalse(cookies.read(new MockHttpServletRequest()).isPresent());
    }

    @Test
    void sessionMarker_isASessionCookieAtRootPath() {
        String header = cookies.sessionMarker().toString();

        assertTrue(header.startsWith("AuthSession=1"));
        assertTrue(header.contains("HttpOnly") && header.contains("Secure") && header.contains("SameSite=Strict"));
        assertTrue(header.contains("Path=/;") || header.endsWith("Path=/") || header.contains("Path=/ "), header);
        assertFalse(header.contains("Max-Age"), header);
    }

    @Test
    void clearSessionMarker_expiresImmediately() {
        assertTrue(cookies.clearSessionMarker().toString().contains("Max-Age=0"));
    }
}
