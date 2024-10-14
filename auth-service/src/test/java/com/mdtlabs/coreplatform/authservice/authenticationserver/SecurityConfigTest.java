package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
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
        // Mock the method chaining for HttpSecurity
        Mockito.when(httpSecurity.cors(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.authorizeHttpRequests(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.formLogin(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.exceptionHandling(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.logout(Mockito.any())).thenReturn(httpSecurity);
        Mockito.when(httpSecurity.csrf(Mockito.any())).thenReturn(httpSecurity);

        // Call the method under test
        SecurityFilterChain securityFilterChain = securityConfig.securityFilterChain(httpSecurity);

        // Verify that the security configurations are applied correctly
        verify(httpSecurity).cors(Mockito.any());
        verify(httpSecurity).authorizeHttpRequests(Mockito.any());
        verify(httpSecurity).formLogin(Mockito.any());
        verify(httpSecurity).exceptionHandling(Mockito.any());
        verify(httpSecurity).logout(Mockito.any());
        verify(httpSecurity).csrf(Mockito.any());

        // Assert that the SecurityFilterChain is not null
//        assertNotNull(securityFilterChain, "SecurityFilterChain should not be null");
    }


}
