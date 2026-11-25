package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.text.ParseException;


import com.mdtlabs.coreplatform.authservice.common.TestDataProvider;
import com.mdtlabs.coreplatform.authservice.service.PersistentSessionService;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jwt.EncryptedJWT;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.authservice.common.TestConstants;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class LogoutSuccessTest {

    @InjectMocks
    LogoutSuccess logoutSuccess;

    @Mock
    RSAPrivateKey privateRsaKey;

    @Mock
    UserTokenService userTokenService;

    @Mock
    PersistentSessionService persistentSessionService;

    @org.mockito.Spy
    PersistentSessionCookies persistentSessionCookies = new PersistentSessionCookies();


    private static MockedStatic<EncryptedJWT> encryptedJwt;
    private static MockedStatic<RSADecrypter>  rSADecrypter;

    @Test
    void onLogoutSuccess() throws IOException, ServletException, NoSuchAlgorithmException {
        //given
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        java.security.KeyPair keyPair = keyGen.generateKeyPair();
        privateRsaKey = (RSAPrivateKey) keyPair.getPrivate();
        ReflectionTestUtils.setField(logoutSuccess, "privateRsaKey", privateRsaKey);
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(HttpHeaders.AUTHORIZATION, Constants.BEARER + TestConstants.TOKEN);
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = mock(Authentication.class);

        //then
        assertThrows(Validation.class, () -> logoutSuccess.onLogoutSuccess(httpServletRequest, httpServletResponse, authentication));
    }

    @Test
    void onLogoutSuccess_client() throws NoSuchAlgorithmException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        privateRsaKey = (RSAPrivateKey) keyPair.getPrivate();
        ReflectionTestUtils.setField(logoutSuccess, "privateRsaKey", privateRsaKey);
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_WEB);

        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = mock(Authentication.class);
        Cookie cookie = new Cookie(Constants.AUTH_COOKIE_NAME, Constants.AUTH_COOKIE_NAME);
        httpServletRequest.setCookies(cookie);
        assertThrows(Validation.class, () -> logoutSuccess.onLogoutSuccess(httpServletRequest, httpServletResponse, authentication));
    }

    //@Test
    void onLogoutSuccess_clientParse() throws NoSuchAlgorithmException, ParseException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        privateRsaKey = (RSAPrivateKey) keyPair.getPrivate();
        ReflectionTestUtils.setField(logoutSuccess, "privateRsaKey", privateRsaKey);
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_WEB);

        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = mock(Authentication.class);
        Cookie cookie = new Cookie(Constants.AUTH_COOKIE_NAME, Constants.AUTH_COOKIE_NAME);
        httpServletRequest.setCookies(cookie);
        User user = TestDataProvider.getUser();
        encryptedJwt = mockStatic(EncryptedJWT.class);
        rSADecrypter = mockStatic(RSADecrypter.class);

        logoutSuccess.onLogoutSuccess(httpServletRequest, httpServletResponse, authentication);
    }

    @Test
    void onLogoutSuccess_passesUserIdFromDecryptedTokenToTokenDeletion() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        ReflectionTestUtils.setField(logoutSuccess, "privateRsaKey", keyPair.getPrivate());
        EncryptedJWT jwt = new EncryptedJWT(
                new com.nimbusds.jose.JWEHeader(com.nimbusds.jose.JWEAlgorithm.RSA_OAEP_256, com.nimbusds.jose.EncryptionMethod.A128GCM),
                new com.nimbusds.jwt.JWTClaimsSet.Builder()
                        .claim(Constants.USER_DATA, java.util.Map.of("id", 42, "username", TestConstants.USER_NAME)).build());
        jwt.encrypt(new com.nimbusds.jose.crypto.RSAEncrypter((java.security.interfaces.RSAPublicKey) keyPair.getPublic()));
        String token = jwt.serialize();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, Constants.BEARER + token);

        logoutSuccess.onLogoutSuccess(request, new MockHttpServletResponse(), mock(Authentication.class));

        verify(userTokenService).deleteUserTokenByToken(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.eq(token), org.mockito.ArgumentMatchers.eq(42L),
                org.mockito.ArgumentMatchers.eq(TestConstants.USER_NAME));
    }

    @Test
    void throwDataNotFoundException() {
        //given
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(HttpHeaders.AUTHORIZATION, Constants.EMPTY);
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = mock(Authentication.class);
        //then
        assertThrows(NullPointerException.class, () -> logoutSuccess.onLogoutSuccess(httpServletRequest, httpServletResponse,
                authentication));
    }


    @Test
    void onLogoutSuccess_revokesRememberMeEvenWithoutAuthCookie() {
        PersistentSessionCookies realCookies = new PersistentSessionCookies();
        ReflectionTestUtils.setField(logoutSuccess, "persistentSessionCookies", realCookies);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_WEB);
        request.setCookies(new Cookie(PersistentSessionCookies.COOKIE_NAME, "raw-token"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        // No AuthCookie (it expired) - the existing flow throws, but the persistent session is already revoked.
        assertThrows(RuntimeException.class,
                () -> logoutSuccess.onLogoutSuccess(request, response, mock(Authentication.class)));

        org.mockito.Mockito.verify(persistentSessionService).revokeByToken("raw-token");
        String cleared = response.getHeader(HttpHeaders.SET_COOKIE);
        org.junit.jupiter.api.Assertions.assertTrue(cleared.contains("RememberMe=;"));
        org.junit.jupiter.api.Assertions.assertTrue(cleared.contains("Max-Age=0"));
    }


    @Test
    void onLogoutSuccess_withoutWebClientHeaderDoesNotRevokeRememberMe() {
        ReflectionTestUtils.setField(logoutSuccess, "persistentSessionCookies", new PersistentSessionCookies());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(PersistentSessionCookies.COOKIE_NAME, "raw-token"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThrows(RuntimeException.class,
                () -> logoutSuccess.onLogoutSuccess(request, response, mock(Authentication.class)));

        org.mockito.Mockito.verify(persistentSessionService, org.mockito.Mockito.never()).revokeByToken(org.mockito.ArgumentMatchers.any());
        org.junit.jupiter.api.Assertions.assertTrue(response.getHeaders(HttpHeaders.SET_COOKIE).isEmpty());
    }

    @Test
    void onLogoutSuccess_clearsSessionMarkerWithRememberMeCookie() {
        ReflectionTestUtils.setField(logoutSuccess, "persistentSessionCookies", new PersistentSessionCookies());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_WEB);
        request.setCookies(new Cookie(PersistentSessionCookies.COOKIE_NAME, "raw-token"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThrows(RuntimeException.class,
                () -> logoutSuccess.onLogoutSuccess(request, response, mock(Authentication.class)));

        org.junit.jupiter.api.Assertions.assertTrue(response.getHeaders(HttpHeaders.SET_COOKIE).stream()
                .anyMatch(h -> h.startsWith("AuthSession=;") && h.contains("Max-Age=0")));
    }

}
