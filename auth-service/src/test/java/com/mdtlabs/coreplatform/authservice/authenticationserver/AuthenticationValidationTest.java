package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.interfaces.RSAPrivateKey;
import java.text.ParseException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mdtlabs.coreplatform.authservice.common.TestConstants;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jwt.EncryptedJWT;
import com.nimbusds.jwt.JWTClaimsSet;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AuthenticationValidationTest {

    @InjectMocks
    AuthenticationValidation authenticationValidation;
    
    @Mock
    RSAPrivateKey privateRsaKey;
    
    @Mock
    RedisTemplate<String, String> redisTemplate;
    
    @Test
    void validateAspect() throws JsonProcessingException, ParseException {
        String jwtToken = TestConstants.TOKEN;
        String client = "client";
        EncryptedJWT encryptedJWTMock = mock(EncryptedJWT.class);
        ContextsDTO context = null;
        
        //when
        assertThrows(Validation.class, () -> authenticationValidation.validateAspect(jwtToken, client, null));
        
        // when
        when(EncryptedJWT.parse(jwtToken)).thenThrow(Validation.class);
        assertThrows(Validation.class, () -> authenticationValidation.validateAspect(jwtToken, client, null));

    }
}
