package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.Assert.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.authservice.common.TestConstants;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AuthenticationValidationTest {

    @InjectMocks
    AuthenticationValidation authenticationValidation;
    
    @Test
    void validateAspect() {
        String jwtToken = TestConstants.TOKEN;
        String client = "client";
        
        //when
        assertThrows(Validation.class, () -> authenticationValidation.validateAspect(jwtToken, client, null));

    }
}
