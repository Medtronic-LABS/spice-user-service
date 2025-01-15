package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.RequestEntity.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.ServletContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * <p>
 * This class has the test methods for Security config class.
 * </p>
 *
 * @author karthick M created on Jan 30, 2023
 */
@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @InjectMocks
    SecurityConfig securityConfig;

    @Mock
    private HttpSecurity httpSecurity;

    @Mock
    private MockMvc mockMvc;

    @Test
    void passwordEncoder() {
        //then
        PasswordEncoder actualPasswordEncoder = securityConfig.passwordEncoder();
        assertNotNull(actualPasswordEncoder);
    }

    @Test
    void authenticationSuccess() {
        //then
        AuthenticationSuccess authenticationSuccess = securityConfig.authenticationSuccess();
        assertNotNull(authenticationSuccess);
    }

    @Test
    void authenticationFailure() {
        //then
        AuthenticationFailure authenticationFailure = securityConfig.authenticationFailure();
        assertNotNull(authenticationFailure);
    }

    @Test
    void authenticationProvider() {
        //then
        AuthenticationProvider authenticationProvider = securityConfig.authenticationProvider();
        assertNotNull(authenticationProvider);
    }

    @Test
    void logoutSuccess() {
        //then
        LogoutSuccess logoutSuccess = securityConfig.logoutSuccess();
        assertNotNull(logoutSuccess);
    }

    @Test
    void testSecurityFilterChain() throws Exception {

        Mockito.when(httpSecurity.cors(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.authorizeHttpRequests(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.formLogin(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.exceptionHandling(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.logout(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.csrf(Mockito.any())).thenReturn(httpSecurity);

        SecurityFilterChain securityFilterChain = securityConfig.securityFilterChain(httpSecurity);

        verify(httpSecurity).cors(Mockito.any());
        verify(httpSecurity).authorizeHttpRequests(Mockito.any());
        verify(httpSecurity).formLogin(Mockito.any());
        verify(httpSecurity).exceptionHandling(Mockito.any());
        verify(httpSecurity).logout(Mockito.any());
        verify(httpSecurity).csrf(Mockito.any());

    }


}
