package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mdtlabs.coreplatform.authservice.common.TestDataProvider;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.security.InternalAssertionService;
import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jwt.EncryptedJWT;
import com.nimbusds.jwt.JWTClaimsSet;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.authservice.AuthServiceConstants;
import com.mdtlabs.coreplatform.authservice.common.TestConstants;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.text.ParseException;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AuthenticationValidationTest {

    @InjectMocks
    AuthenticationValidation authenticationValidation;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations valueOperations;

    @Mock
    RSAPrivateKey privateRsaKey;

    @Mock
    private InternalAssertionService internalAssertionService;

    @Mock
    private RoleFlagBackfill roleFlagBackfill;

    private static MockedStatic<EncryptedJWT> encryptedJwt;

    @Test
    void validateAspect() {
        String jwtToken = TestConstants.TOKEN;
        String client = "client";
        UserContextDTO userDetail = new UserContextDTO();
        userDetail.setAuthorization(jwtToken);
        String key = Constants.SPICE + Constants.COLON +
                Constants.LOGIN + Constants.COLON + userDetail.getUsername() +
                Constants.COLON + userDetail.getAuthorization();
        //when
        when(redisTemplate.expire(key, Constants.AUTH_TOKEN_EXPIRY_MINUTES, TimeUnit.MINUTES)).thenReturn(null);
        assertThrows(Validation.class, () -> authenticationValidation.validateAspect(jwtToken, client, null));

    }

    //@Test
    void validateAspect_jwt() throws ParseException, JsonProcessingException, NoSuchAlgorithmException, JOSEException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        java.security.KeyPair keyPair = keyGen.generateKeyPair();
        privateRsaKey = (RSAPrivateKey) keyPair.getPrivate();
        ReflectionTestUtils.setField(authenticationValidation, "privateKey", "private_key.der");
        ReflectionTestUtils.setField(authenticationValidation, "privateRsaKey", privateRsaKey);
        String jwtToken = TestConstants.TOKEN;
        String client = "client";
        UserContextDTO userDetail = new UserContextDTO();
        userDetail.setAuthorization(jwtToken);
        String key = Constants.SPICE + Constants.COLON +
                Constants.LOGIN + Constants.COLON + userDetail.getUsername() +
                Constants.COLON + userDetail.getAuthorization();
//        EncryptedJWT jwt = mockStatic(EncryptedJWT.class);
       // encryptedJwt = mockStatic(EncryptedJWT.class);
//        encryptedJwt.when(EncryptedJWT::parse(any()))
//        rSADecrypter = mockStatic(RSADecrypter.class);
//        jwt = EncryptedJWT.parse(jwtToken);
//         MockedConstruction<EncryptedJWT> mockedJwt = mockConstruction(EncryptedJWT.class, (rest,context) ->{
//             rest.
//         });

//        try (MockedStatic<EncryptedJWT> dummyStatic = Mockito.mockStatic(EncryptedJWT.class)) {
//            dummyStatic.when(() -> EncryptedJWT.parse("param1"))
//                    .thenReturn(EncryptedJWT.parse(jwtToken));
//
//            //then
//            dummyStatic.verify(
//                    () -> EncryptedJWT.parse("param1")
//                    );
//        }

//            when(EncryptedJWT.parse(jwtToken)).thenReturn(encryptedJwt);
//            // Mock the decryption method to do nothing
//            doNothing().when(jwtMock).decrypt(any());
        //when
//        when(EncryptedJWT.parse(jwtToken)).thenReturn();
        //doNothing().when(jwt).decrypt(decrypter);

        EncryptedJWT mockJwt = mock(EncryptedJWT.class);
        encryptedJwt.when(() -> EncryptedJWT.parse(jwtToken)).thenReturn(mockJwt);
        doNothing().when(mockJwt).decrypt(any(RSADecrypter.class));

//        try (MockedStatic<EncryptedJWT> encryptedJwtMock = mockStatic(EncryptedJWT.class)) {
//            EncryptedJWT mockJwt = mock(EncryptedJWT.class);  // Create a mock EncryptedJWT instance
//            encryptedJwtMock.when(() -> EncryptedJWT.parse(jwtToken)).thenReturn(mockJwt);
//            doNothing().when(mockJwt).decrypt(any(RSADecrypter.class));
//        }
        when(redisTemplate.expire(key, Constants.AUTH_TOKEN_EXPIRY_MINUTES, TimeUnit.MINUTES)).thenReturn(null);

        authenticationValidation.validateAspect(jwtToken,client,null);
        encryptedJwt.close();
    }

   // @Test
    void validateAspectThrowsException() throws ParseException, JsonProcessingException, NoSuchAlgorithmException, JOSEException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        java.security.KeyPair keyPair = keyGen.generateKeyPair();
        privateRsaKey = (RSAPrivateKey) keyPair.getPrivate();
        ReflectionTestUtils.setField(authenticationValidation, "privateKey", "private_key.der");
        ReflectionTestUtils.setField(authenticationValidation, "privateRsaKey", privateRsaKey);
        String jwtToken = TestConstants.TOKEN;
        String client = "client";
        UserContextDTO userDetail = new UserContextDTO();
        userDetail.setAuthorization(jwtToken);
        String key = Constants.SPICE + Constants.COLON +
                Constants.LOGIN + Constants.COLON + userDetail.getUsername() +
                Constants.COLON + userDetail.getAuthorization();
        when(redisTemplate.expire(key, Constants.AUTH_TOKEN_EXPIRY_MINUTES, TimeUnit.MINUTES)).thenReturn(null);
        Assertions.assertThrows(Validation.class, () -> authenticationValidation.validateAspect(jwtToken, client, TestConstants.TOKEN));
        authenticationValidation.validateAspect(jwtToken,client,null);
    }

    @Test
    void validateAspect_TokenNull() {
        String jwtToken = null;
        String client = "client";

        //when
        assertThrows(Validation.class, () -> authenticationValidation.validateAspect(jwtToken, client, null));

    }

    @Test
    void mintInternalAssertion_returnsMintedAssertion() {
        UserContextDTO userDetail = new UserContextDTO();
        userDetail.setUsername("jane.doe");
        when(internalAssertionService.mint(userDetail)).thenReturn("signed-assertion");

        String assertion = ReflectionTestUtils.invokeMethod(authenticationValidation, "mintInternalAssertion", userDetail);

        assertEquals("signed-assertion", assertion);
    }

    @Test
    void mintInternalAssertion_returnsNullWithoutThrowing_whenMintingFails() {
        UserContextDTO userDetail = new UserContextDTO();
        userDetail.setUsername("jane.doe");
        when(internalAssertionService.mint(userDetail)).thenThrow(new IllegalStateException("key not configured"));

        String assertion = ReflectionTestUtils.invokeMethod(authenticationValidation, "mintInternalAssertion", userDetail);

        assertEquals(null, assertion);
    }

    @Test
    void mintSanitizedInternalAssertion_mintsWithPlaceholderAndRestoresRealValues() {
        UserContextDTO userDetail = new UserContextDTO();
        userDetail.setUsername("jane.doe");
        userDetail.setAuthorization(TestConstants.TOKEN);
        userDetail.setCookie("real-session-cookie");
        // UserContextDTO is mutable and the method restores it in a finally block, so an
        // ArgumentCaptor's getValue() (read after the call returns) would just see the restored,
        // real values - the placeholder swap must be observed synchronously, inside the mock's own
        // answer, at the moment mint() is actually invoked.
        when(internalAssertionService.mint(any(UserContextDTO.class))).thenAnswer(invocation -> {
            UserContextDTO passedToMint = invocation.getArgument(0);
            Assertions.assertEquals(AuthServiceConstants.INTERNAL_ASSERTION_AUTH_PLACEHOLDER, passedToMint.getAuthorization());
            Assertions.assertNull(passedToMint.getCookie());
            return "signed-assertion";
        });

        String assertion = ReflectionTestUtils.invokeMethod(authenticationValidation, "mintSanitizedInternalAssertion", userDetail);

        assertEquals("signed-assertion", assertion);
        // The caller's own userDetail must keep its real values once minting returns, since this
        // same instance is still returned to the caller via ContextsDTO#getUserDetail().
        Assertions.assertEquals(TestConstants.TOKEN, userDetail.getAuthorization());
        Assertions.assertEquals("real-session-cookie", userDetail.getCookie());
    }

    @Test
    void mintSanitizedInternalAssertion_restoresRealValues_whenMintingFails() {
        UserContextDTO userDetail = new UserContextDTO();
        userDetail.setUsername("jane.doe");
        userDetail.setAuthorization(TestConstants.TOKEN);
        userDetail.setCookie("real-session-cookie");
        when(internalAssertionService.mint(any(UserContextDTO.class))).thenThrow(new IllegalStateException("key not configured"));

        String assertion = ReflectionTestUtils.invokeMethod(authenticationValidation, "mintSanitizedInternalAssertion", userDetail);

        assertEquals(null, assertion);
        Assertions.assertEquals(TestConstants.TOKEN, userDetail.getAuthorization());
        Assertions.assertEquals("real-session-cookie", userDetail.getCookie());
    }
}
