package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.AuthenticationException;

import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingException;

@ExtendWith(MockitoExtension.class)
class AuthenticationFailureTest {

    @InjectMocks
    AuthenticationFailure authenticationFailure;

    @Test
    void onAuthenticationFailure() throws ServletException, IOException {
        //given
        AuthenticationException authenticationException = new AuthenticationException("exception") {
        };
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        HttpServletRequest httpServletRequest = new MockHttpServletRequest();

        //then
        authenticationFailure.onAuthenticationFailure(httpServletRequest, httpServletResponse, authenticationException);
        assertEquals("exception", authenticationException.getMessage());
    }

    @Test
    void deviceBindingFailureWritesCodeAndFixedMessageWith401() throws ServletException, IOException {
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationFailure.onAuthenticationFailure(new MockHttpServletRequest(), response,
                new DeviceBindingException());

        assertEquals(401, response.getStatus());
        String body = response.getContentAsString();
        assertTrue(body.contains("\"code\":\"DEVICE_BINDING_FAILED\""));
        assertTrue(body.contains("\"message\":\"Unable to login from this device. Please contact support.\""));
    }

    @Test
    void otherFailuresKeepMessageOnlyBody() throws ServletException, IOException {
        MockHttpServletResponse response = new MockHttpServletResponse();

        authenticationFailure.onAuthenticationFailure(new MockHttpServletRequest(), response,
                new org.springframework.security.authentication.BadCredentialsException("Invalid credentials"));

        assertEquals(401, response.getStatus());
        assertEquals("{\"message\":\"Invalid credentials\"}", response.getContentAsString());
        assertFalse(response.getContentAsString().contains("code"));
    }
}
