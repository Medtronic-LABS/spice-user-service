package com.mdtlabs.coreplatform.authservice.controller;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mdtlabs.coreplatform.authservice.authenticationserver.AuthenticationSuccess;
import com.mdtlabs.coreplatform.authservice.authenticationserver.AuthenticationValidation;
import com.mdtlabs.coreplatform.authservice.authenticationserver.PersistentSessionCookies;
import com.mdtlabs.coreplatform.authservice.exception.InvalidPersistentSessionException;
import com.mdtlabs.coreplatform.authservice.repository.UserRepository;
import com.mdtlabs.coreplatform.authservice.service.PersistentSessionService;
import com.mdtlabs.coreplatform.authservice.common.TestDataProvider;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import com.mdtlabs.coreplatform.authservice.common.TestConstants;
import com.mdtlabs.coreplatform.authservice.service.MigrationImpersonationService;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AuthenticationControllerTest {
    
    @InjectMocks
    AuthenticationController authenticationController;
    
    @Mock
    AuthenticationValidation authenticationValidation;
    
    @Mock
    UserTokenService userTokenService;

    @Mock
    MigrationImpersonationService migrationImpersonationService;

    @Mock
    PersistentSessionService persistentSessionService;

    @org.mockito.Spy
    PersistentSessionCookies persistentSessionCookies = new PersistentSessionCookies();

    @Mock
    AuthenticationSuccess authenticationSuccess;

    @Mock
    UserRepository userRepository;

    String token = TestConstants.TOKEN;
    String cookie = Constants.AUTH_COOKIE_NAME;
    String client = "client";
    
    @Test
    void authenticateToken() throws JsonProcessingException, ParseException {
        ContextsDTO context = new ContextsDTO(null, null);
        
        when(authenticationValidation.validateAspect(token, client, null)).thenReturn(context);
        
        ContextsDTO response = authenticationController.authenticateToken(token, client, null);
        
        assertNotNull(response);
    }
    
    @Test
    void deleteToken() throws JsonProcessingException, ParseException {
        doReturn(null).when(authenticationValidation).validateAspect(token, client, null);
        doNothing().when(userTokenService).deleteUserTokenByUserName(TestConstants.USER_NAME, 1L);
        
        authenticationController.deleteToken(token, cookie, client, TestConstants.USER_NAME, 1L);
    }
    
    @Test
    void deleteUsersToken() throws JsonProcessingException, ParseException {
        Map<Long, String> usernameIdMap = Map.of(1L, TestConstants.USER_NAME);
        doReturn(null).when(authenticationValidation).validateAspect(token, client, null);
        doNothing().when(userTokenService).deleteUsersToken(usernameIdMap);

        authenticationController.deleteUsersToken(token, cookie, client, usernameIdMap);
    }

    @Test
    void mintMigrationAssertion() throws JsonProcessingException, ParseException {
        UserContextDTO callerDetail = new UserContextDTO();
        ContextsDTO callerContext = new ContextsDTO(callerDetail, null);
        ContextsDTO mintedContext = new ContextsDTO(new UserContextDTO(), null);
        mintedContext.setInternalAssertion("minted-assertion");

        when(authenticationValidation.validateAspect(token, client, null)).thenReturn(callerContext);
        when(migrationImpersonationService.mintAssertionForUser(callerDetail, 42L)).thenReturn(mintedContext);

        ContextsDTO response = authenticationController.mintMigrationAssertion(token, client, null, 42L);

        assertNotNull(response);
        verify(migrationImpersonationService, times(1)).mintAssertionForUser(callerDetail, 42L);
    }


    // ---- UHIS-2851 /refresh ----

    private MockHttpServletRequest refreshRequest(boolean withCookie) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_WEB);
        if (withCookie) {
            request.setCookies(new jakarta.servlet.http.Cookie("RememberMe", "raw"));
        }
        return request;
    }

    @BeforeEach
    void refreshSetUp() {
        ReflectionTestUtils.setField(authenticationController, "allowedOrigins", "https://app.example.org");
        when(persistentSessionService.isEnabled()).thenReturn(true);
    }

    private boolean cookieCleared(MockHttpServletResponse response) {
        return response.getHeaders(HttpHeaders.SET_COOKIE).stream()
                .anyMatch(h -> h.startsWith("RememberMe=;") && h.contains("Max-Age=0"));
    }

    @Test
    void refresh_rejectsNonWebClientAndDisabledFeature() {
        MockHttpServletRequest mobile = new MockHttpServletRequest();
        mobile.addHeader(Constants.HEADER_CLIENT, "spice-mobile");
        MockHttpServletResponse response = new MockHttpServletResponse();
        authenticationController.refresh(mobile, response);
        assertEquals(403, response.getStatus());

        when(persistentSessionService.isEnabled()).thenReturn(false);
        MockHttpServletResponse disabled = new MockHttpServletResponse();
        authenticationController.refresh(refreshRequest(true), disabled);
        assertEquals(403, disabled.getStatus());
        verify(persistentSessionService, never()).rotate(any(), any(), any());
    }

    @Test
    void refresh_rejectsForeignOrigin() {
        MockHttpServletRequest request = refreshRequest(true);
        request.addHeader(HttpHeaders.ORIGIN, "https://evil.example.com");
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(request, response);

        assertEquals(403, response.getStatus());
        verify(persistentSessionService, never()).rotate(any(), any(), any());
    }

    @Test
    void refresh_acceptsConfiguredOriginAndNoOriginHeader() {
        when(persistentSessionService.rotate(any(), any(), any()))
                .thenThrow(new InvalidPersistentSessionException("unknown"));
        MockHttpServletRequest request = refreshRequest(true);
        request.addHeader(HttpHeaders.ORIGIN, "https://app.example.org");
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(request, response);

        assertEquals(401, response.getStatus(), "passed the origin guard, failed later on the token");
    }

    @Test
    void refresh_withoutCookieIs401AndClears() {
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(refreshRequest(false), response);

        assertEquals(401, response.getStatus());
        assertTrue(cookieCleared(response) || response.getHeaders(HttpHeaders.SET_COOKIE).isEmpty());
        verify(persistentSessionService, never()).rotate(any(), any(), any());
    }

    @Test
    void refresh_invalidTokenIs401AndClearsCookie() {
        when(persistentSessionService.rotate(eq("raw"), any(), any()))
                .thenThrow(new InvalidPersistentSessionException("expired"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(refreshRequest(true), response);

        assertEquals(401, response.getStatus());
        assertTrue(cookieCleared(response));
    }

    @Test
    void refresh_concurrentRotationIs409AndKeepsTheBrowsersNewCookie() {
        when(persistentSessionService.rotate(eq("raw"), any(), any()))
                .thenThrow(new InvalidPersistentSessionException("concurrent", true));
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(refreshRequest(true), response);

        assertEquals(409, response.getStatus());
        assertFalse(cookieCleared(response), "clearing here would delete the replacement cookie");
    }

    @Test
    void refresh_blockedOrDisabledUserIsRejectedAndAllSessionsRevoked() {
        User blocked = TestDataProvider.getUser();
        blocked.setIsBlocked(true);
        when(persistentSessionService.rotate(eq("raw"), any(), any())).thenReturn(
                new PersistentSessionService.RotatedSession(1L, "web", "new", new Date(System.currentTimeMillis() + 10_000)));
        when(userRepository.findById(1L)).thenReturn(Optional.of(blocked));
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(refreshRequest(true), response);

        assertEquals(401, response.getStatus());
        assertTrue(cookieCleared(response));
        verify(persistentSessionService).revokeAllForUsers(List.of(1L));
        verify(authenticationSuccess, never()).onAuthenticationSuccess(any(), any(), any());

        User inactive = TestDataProvider.getUser();
        inactive.setActive(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(inactive));
        MockHttpServletResponse second = new MockHttpServletResponse();
        authenticationController.refresh(refreshRequest(true), second);
        assertEquals(401, second.getStatus());

        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        MockHttpServletResponse third = new MockHttpServletResponse();
        authenticationController.refresh(refreshRequest(true), third);
        assertEquals(401, third.getStatus());
    }

    @Test
    void refresh_successDelegatesToLoginHandlerWithRotatedSessionAndRestoresContext() throws Exception {
        PersistentSessionService.RotatedSession rotated =
                new PersistentSessionService.RotatedSession(1L, "web", "new", new Date(System.currentTimeMillis() + 10_000));
        User user = TestDataProvider.getUser();
        when(persistentSessionService.rotate(eq("raw"), any(), any())).thenReturn(rotated);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        org.springframework.security.core.context.SecurityContext before = SecurityContextHolder.getContext();
        MockHttpServletRequest request = refreshRequest(true);
        MockHttpServletResponse response = new MockHttpServletResponse();
        java.util.concurrent.atomic.AtomicReference<Object> principalSeen = new java.util.concurrent.atomic.AtomicReference<>();
        org.mockito.Mockito.doAnswer(invocation -> {
            principalSeen.set(SecurityContextHolder.getContext().getAuthentication().getPrincipal());
            return null;
        }).when(authenticationSuccess).onAuthenticationSuccess(any(), any(), any());

        authenticationController.refresh(request, response);

        assertSame(user, principalSeen.get());
        assertSame(rotated, request.getAttribute(AuthenticationSuccess.REFRESHED_SESSION_ATTRIBUTE));
        assertSame(before, SecurityContextHolder.getContext(), "request-scoped context must not leak");
        assertEquals(200, response.getStatus());
    }

    @Test
    void refresh_userWithNoUsableRoleIs401AndRevokesSessions() throws Exception {
        when(persistentSessionService.rotate(eq("raw"), any(), any())).thenReturn(
                new PersistentSessionService.RotatedSession(1L, "web", "new", new Date(System.currentTimeMillis() + 10_000)));
        when(userRepository.findById(1L)).thenReturn(Optional.of(TestDataProvider.getUser()));
        doThrow(new BadCredentialsException("no role")).when(authenticationSuccess)
                .onAuthenticationSuccess(any(), any(), any());
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(refreshRequest(true), response);

        assertEquals(401, response.getStatus());
        assertTrue(cookieCleared(response));
        verify(persistentSessionService).revokeAllForUsers(List.of(1L));
    }


    @Test
    void refresh_unexpectedFailureAfterRotationRollsBackSoTheOldCookieStaysValid() throws Exception {
        PersistentSessionService.RotatedSession rotated = new PersistentSessionService.RotatedSession(
                1L, "web", "new", new Date(System.currentTimeMillis() + 10_000), 10L, 11L);
        when(persistentSessionService.rotate(eq("raw"), any(), any())).thenReturn(rotated);
        when(userRepository.findById(1L)).thenReturn(Optional.of(TestDataProvider.getUser()));
        doThrow(new NullPointerException("redis down")).when(authenticationSuccess)
                .onAuthenticationSuccess(any(), any(), any());
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(refreshRequest(true), response);

        assertEquals(500, response.getStatus());
        verify(persistentSessionService).rollbackRotation(rotated);
        verify(persistentSessionService, never()).revokeAllForUsers(any());
        assertFalse(cookieCleared(response), "the browser must keep the old cookie");
    }

    @Test
    void refresh_userLookupFailureAlsoRollsBack() {
        PersistentSessionService.RotatedSession rotated = new PersistentSessionService.RotatedSession(
                1L, "web", "new", new Date(System.currentTimeMillis() + 10_000), 10L, 11L);
        when(persistentSessionService.rotate(eq("raw"), any(), any())).thenReturn(rotated);
        when(userRepository.findById(1L)).thenThrow(new IllegalStateException("db"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(refreshRequest(true), response);

        assertEquals(500, response.getStatus());
        verify(persistentSessionService).rollbackRotation(rotated);
    }

    @Test
    void refresh_storeUnavailableIs503AndKeepsTheCookie() {
        when(persistentSessionService.rotate(eq("raw"), any(), any()))
                .thenThrow(new org.springframework.dao.DataAccessResourceFailureException("relation persistent_session does not exist"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationController.refresh(refreshRequest(true), response);

        assertEquals(503, response.getStatus());
        assertFalse(cookieCleared(response));
    }

    @Test
    void refresh_recordsTheForwardedClientIpNotTheProxy() {
        when(persistentSessionService.rotate(any(), any(), any()))
                .thenThrow(new InvalidPersistentSessionException("x"));
        MockHttpServletRequest request = refreshRequest(true);
        request.setRemoteAddr("172.18.0.2");
        request.addHeader("X-Forwarded-For", "203.0.113.9, 172.18.0.2");

        authenticationController.refresh(request, new MockHttpServletResponse());

        verify(persistentSessionService).rotate(eq("raw"), any(), eq("203.0.113.9"));
    }

}
