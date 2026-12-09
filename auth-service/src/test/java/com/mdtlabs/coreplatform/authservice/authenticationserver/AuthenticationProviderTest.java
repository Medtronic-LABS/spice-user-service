package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.slf4j.LoggerFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.mdtlabs.coreplatform.authservice.common.TestCommonMethods;
import com.mdtlabs.coreplatform.authservice.common.TestConstants;
import com.mdtlabs.coreplatform.authservice.common.TestDataProvider;
import com.mdtlabs.coreplatform.authservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.authservice.repository.UserRepository;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.CustomDateSerializer;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingException;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingOutcome;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingService;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.TimezoneDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.util.DateUtil;

/**
 * <p>
 * This class has the test methods for AuthenticationProvider class.
 * </p>
 *
 * @author Karthick M created on Jan 30, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthenticationProviderTest {

    @InjectMocks
    AuthenticationProvider authenticationProvider;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private CustomDateSerializer customDateSerializer;

    @Mock
    private DeviceBindingService deviceBindingService;

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void acceptsHashLoginAndRejectsLegacyOnlyCredentialWithoutWritingCredentials() {
        User user = TestDataProvider.getUser();
        String submitted = "ab".repeat(64);
        user.setPasswordHash(null);
        user.setPassword(submitted);
        user.setIsBlocked(false);
        user.setInvalidLoginAttempts(0);
        when(userRepository.getUserByAny("user")).thenReturn(user);
        when(roleRepository.getActiveRoles()).thenReturn(List.of(TestDataProvider.getRole()));
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 5);
        Authentication request = new UsernamePasswordAuthenticationToken("user", submitted);
        // UHIS-3487: the legacy encrypted column is no longer used for login.
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(request));
        org.junit.jupiter.api.Assertions.assertNull(user.getPasswordHash());

        user.setInvalidLoginAttempts(0);
        com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.replace(user, submitted, true);
        String hash = user.getPasswordHash();
        assertNotNull(authenticationProvider.authenticate(request));
        org.junit.jupiter.api.Assertions.assertNull(user.getPassword());
        assertEquals(hash, user.getPasswordHash());
    }

    @Test
    void wrongLegacyPasswordIsRejectedAndCounted() {
        User user = TestDataProvider.getUser();
        user.setPasswordHash(null);
        user.setPassword("ab".repeat(64));
        user.setIsBlocked(false);
        user.setInvalidLoginAttempts(0);
        when(userRepository.getUserByAny("user")).thenReturn(user);
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 5);
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(
                new UsernamePasswordAuthenticationToken("user", "cd".repeat(64))));
        org.junit.jupiter.api.Assertions.assertNull(user.getPasswordHash());
        assertEquals(1, user.getInvalidLoginAttempts());
    }

    @Test
    void authenticate() {
        //given
        Authentication authentication = mock(Authentication.class);
        Timezone timezone = new Timezone();
        timezone.setOffset("00:00:00");
        TimezoneDTO timezoneDTO = new TimezoneDTO();
        timezoneDTO.setOffset("00:00:00");
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();
        user.setTimezone(timezone);
        user.setInvalidLoginAttempts(Constants.FOUR);
        user.setIsBlocked(Boolean.FALSE);
        user.setBlockedDate(null);
        Set<GrantedAuthority> authorityList = user.getAuthorities();
        Authentication expectedAuthentication = new UsernamePasswordAuthenticationToken(user, user.getPassword(), authorityList);
        ModelMapper modelMapper = new ModelMapper();
        TimezoneDTO convertedTimeZone = modelMapper.map(user.getTimezone(), TimezoneDTO.class);

        //when
        doNothing().when(customDateSerializer).setUserZoneId(convertedTimeZone.getOffset());
        ;
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(roleRepository.getActiveRoles()).thenReturn(roles);
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");

        //then
        Authentication actualAuthentication = authenticationProvider.authenticate(authentication);
        assertNotNull(actualAuthentication);
        assertEquals(expectedAuthentication, actualAuthentication);
        
        //when
        user.setIsBlocked(Boolean.TRUE);
        user.setPassword("NewPassword");
        LocalDate localDate = LocalDate.of(2023, 3, 8);
        Date invalidLoginDate = java.sql.Date.valueOf(localDate);
        user.setInvalidLoginTime(invalidLoginDate);
        ReflectionTestUtils.setField(authenticationProvider, "loginTimeLimitInMinutes", 2);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
        
        //when
        user.setPassword(null);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
        
        //when
        user.setIsBlocked(Boolean.FALSE);
        // Stored credential changed: login checks the Argon2id hash only (UHIS-3487).
        com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.replace(user, "NewPassword", true);
        user.setInvalidLoginTime(null);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
        
        //when
        user.setIsBlocked(Boolean.TRUE);
        user.setInvalidLoginTime(invalidLoginDate);
        ReflectionTestUtils.setField(authenticationProvider, "loginTimeLimitInMinutes", -1);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);

        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
        
        //when
        user.setIsBlocked(Boolean.FALSE);
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 1);
        
        //when
        user.setInvalidLoginAttempts(1);
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 2);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
        
        user.setInvalidLoginAttempts(1);
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 3);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
        
    }

    @Test
    void isLoginWithinTimeLimit() {
        //given
        LocalDate localDate = LocalDate.of(2023, 3, 8);
        Date date = java.sql.Date.valueOf(localDate);
        ReflectionTestUtils.setField(authenticationProvider, "loginTimeLimitInMinutes", 2);
        User user = new User();
        user.setIsBlocked(Boolean.TRUE);
        user.setInvalidLoginAttempts(Constants.FOUR);
        user.setBlockedDate(date);
        TestCommonMethods.init();

        //then
        TestCommonMethods.getStaticMock();
        boolean actualResponse = authenticationProvider.isLoginWithinTimeLimit(user);
        TestCommonMethods.cleanUp();
        assertTrue(actualResponse);
    }

    @Test
    void supports() {
        //given
        Class<String> authentication = String.class;

        //then
        boolean actual = authenticationProvider.supports(authentication);
        assertFalse(actual);
    }

    @Test
    void authenticateException() {
        //given
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 7);
        Authentication authentication = mock(Authentication.class);
        Timezone timezone = new Timezone();
        timezone.setOffset("00:00:00");
        TimezoneDTO timezoneDTO = new TimezoneDTO();
        timezoneDTO.setOffset("00:00:00");
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();
        user.setPassword(Constants.USER_DATA);
        user.setTimezone(null);
        user.setInvalidLoginAttempts(Constants.FOUR);
        user.setIsBlocked(Boolean.FALSE);
        user.setBlockedDate(null);

        //when
        TestCommonMethods.init();
        TestCommonMethods.getStaticMock();
        // when(userRepository.getUserByUsername("superuser@test.com", Constants.BOOLEAN_TRUE)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        // when(roleRepository.getAllRoles(Boolean.TRUE)).thenReturn(roles);
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");

        //then
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
        TestCommonMethods.cleanUp();
    }

    @Test
    void throwBadCredentialsException() {
        //given
        Authentication authentication = mock(Authentication.class);
        Timezone timezone = new Timezone();
        timezone.setOffset("00:00:00");
        TimezoneDTO timezoneDTO = new TimezoneDTO();
        timezoneDTO.setOffset("00:00:00");
        List<Role> roleList = List.of(TestDataProvider.getRole());
        Role role = TestDataProvider.getRole();
        role.setName(null);
        Set<Role> roles = Set.of(role);
        User user = TestDataProvider.getUser();
        user.setTimezone(timezone);
        user.setRoles(roles);
        user.setIsBlocked(false);
        user.setInvalidLoginAttempts(Constants.FOUR);
        user.setIsBlocked(Boolean.FALSE);
        user.setBlockedDate(null);

        //when
        // when(userRepository.getUserByUsername("superuser@test.com", Constants.BOOLEAN_TRUE)).thenReturn(user);
        // when(roleRepository.getAllRoles(Boolean.TRUE)).thenReturn(roleList);
        when(userRepository.save(user)).thenReturn(user);
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");

        //then
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
    }

    @Test
    void usernamePasswordBlankException() {
        //given
        Authentication authentication = mock(Authentication.class);

        //when
        when(authentication.getCredentials()).thenReturn("");
        when(authentication.getPrincipal()).thenReturn("");

        //then
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
    }

    @Test
    void usernameBlankException() {
        //given
        Authentication authentication = mock(Authentication.class);

        //when
        when(authentication.getCredentials()).thenReturn("   ");
        when(authentication.getPrincipal()).thenReturn("   ");

        //then
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
    }

    @Test
    void nullUserException() {
        //given
        Authentication authentication = mock(Authentication.class);

        //then
        // when(userRepository.getUserByUsername("superuser@test.com", Constants.BOOLEAN_TRUE)).thenReturn(null);
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");

        //then
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
    }

    @Test
    void failedLoginIsLoggedAtWarnWithoutAttemptedUsername() {
        // the attempted username can be a mistyped password
        String attempted = "mistyped-secret-pwd";
        User noPassword = TestDataProvider.getUser();
        noPassword.setPassword(null);
        noPassword.setPasswordHash(null);
        when(userRepository.getUserByAny(attempted)).thenReturn(null);
        when(userRepository.getUserByAny(TestConstants.USER_NAME)).thenReturn(noPassword);

        ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try {
            assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(
                    new UsernamePasswordAuthenticationToken(attempted, TestConstants.PASSWORD)));
            assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(
                    new UsernamePasswordAuthenticationToken(TestConstants.USER_NAME, TestConstants.PASSWORD)));
        } finally {
            root.detachAppender(appender);
        }

        List<ILoggingEvent> failures = appender.list.stream()
                .filter(event -> event.getFormattedMessage().contains("Login failed")).toList();
        assertEquals(2, failures.size(), appender.list.toString());
        failures.forEach(event -> assertEquals(Level.WARN, event.getLevel()));
        appender.list.forEach(event -> {
            String log = event.getFormattedMessage()
                    + (null == event.getThrowableProxy() ? "" : ThrowableProxyUtil.asString(event.getThrowableProxy()));
            assertFalse(log.contains(attempted), log);
            assertFalse(log.contains(TestConstants.USER_NAME), log);
        });
    }

    @Test
    void wrongPasswordIsLoggedAtWarnWithUserIdButNoUsernameOrPassword() {
        String username = "wrong.password.canary@example.invalid";
        String wrongPassword = "cd".repeat(64);
        User user = TestDataProvider.getUser();
        user.setPassword("ab".repeat(64));
        user.setIsBlocked(false);
        user.setInvalidLoginAttempts(0);
        when(userRepository.getUserByAny(username)).thenReturn(user);
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 5);

        ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try {
            assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(
                    new UsernamePasswordAuthenticationToken(username, wrongPassword)));
        } finally {
            root.detachAppender(appender);
        }

        List<ILoggingEvent> failures = appender.list.stream()
                .filter(event -> event.getFormattedMessage().contains("Login failed")).toList();
        assertEquals(1, failures.size(), appender.list.toString());
        assertEquals(Level.WARN, failures.get(0).getLevel());
        assertTrue(failures.get(0).getFormattedMessage().endsWith("Login failed: invalid credentials for userId=" + user.getId()),
                failures.get(0).getFormattedMessage());
        appender.list.forEach(event -> {
            String log = event.getFormattedMessage()
                    + (null == event.getThrowableProxy() ? "" : ThrowableProxyUtil.asString(event.getThrowableProxy()));
            assertFalse(log.contains(username), log);
            assertFalse(log.contains(wrongPassword), log);
            assertFalse(log.contains(user.getPassword()), log);
        });
    }

    @Test
    void nullPasswordException() {
        //given
        Authentication authentication = mock(Authentication.class);
        User user = TestDataProvider.getUser();
        user.setPassword(null);

        //then
        // when(userRepository.getUserByUsername("superuser@test.com", Constants.BOOLEAN_TRUE)).thenReturn(user);
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");

        //then
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
    }

    @Test
    void loginWithinTimeLimitTrueException() {
        //given
        ReflectionTestUtils.setField(authenticationProvider, "loginTimeLimitInMinutes", 7);
        LocalDate localDate = LocalDate.of(2023, 3, 8);
        Date date = java.sql.Date.valueOf(localDate);
        Authentication authentication = mock(Authentication.class);
        Timezone timezone = new Timezone();
        timezone.setOffset("00:00:00");
        TimezoneDTO timezoneDTO = new TimezoneDTO();
        timezoneDTO.setOffset("00:00:00");
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();
        user.setTimezone(timezone);
        user.setIsBlocked(Boolean.TRUE);
        user.setInvalidLoginAttempts(Constants.FOUR);
        user.setBlockedDate(date);
        TestCommonMethods.init();

        //when
        TestCommonMethods.getStaticMock();
        // when(userRepository.getUserByUsername("superuser@test.com", Constants.BOOLEAN_TRUE)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        // when(roleRepository.getAllRoles(Boolean.TRUE)).thenReturn(roles);
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");

        //then
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
    }

    @Test
    void updateAccBLockStatusTrueException() {
        //given
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 5);
        Authentication authentication = mock(Authentication.class);
        Timezone timezone = new Timezone();
        timezone.setOffset("00:00:00");
        TimezoneDTO timezoneDTO = new TimezoneDTO();
        timezoneDTO.setOffset("00:00:00");
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();
        user.setPassword(Constants.USER_DATA);
        user.setTimezone(timezone);
        user.setInvalidLoginAttempts(Constants.FOUR);
        user.setIsBlocked(Boolean.FALSE);
        user.setBlockedDate(null);
        User updatedUser = TestDataProvider.getUser();
        updatedUser.setPassword(Constants.USER_DATA);
        updatedUser.setTimezone(timezone);
        updatedUser.setInvalidLoginAttempts(5);
        updatedUser.setIsBlocked(Boolean.FALSE);
        updatedUser.setBlockedDate(null);

        //when
        // when(userRepository.getUserByUsername("superuser@test.com", Constants.BOOLEAN_TRUE)).thenReturn(user);
        when(userRepository.save(updatedUser)).thenReturn(user);
        // when(roleRepository.getAllRoles(Boolean.TRUE)).thenReturn(roles);
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");

        //then
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
    }

    @Test
    void updateAccBLockStatusException() {
        //given
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 3);
        Authentication authentication = mock(Authentication.class);
        Timezone timezone = new Timezone();
        timezone.setOffset("00:00:00");
        TimezoneDTO timezoneDTO = new TimezoneDTO();
        timezoneDTO.setOffset("00:00:00");
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();
        user.setPassword(Constants.USER_DATA);
        user.setTimezone(timezone);
        user.setInvalidLoginAttempts(Constants.FOUR);
        user.setIsBlocked(Boolean.FALSE);
        user.setBlockedDate(null);

        User updatedUser = TestDataProvider.getUser();
        updatedUser.setPassword(Constants.USER_DATA);
        updatedUser.setTimezone(timezone);
        updatedUser.setInvalidLoginAttempts(5);
        updatedUser.setIsBlocked(Boolean.FALSE);
        updatedUser.setBlockedDate(null);

        //when
        // when(userRepository.getUserByUsername("superuser@test.com", Constants.BOOLEAN_TRUE)).thenReturn(user);
        when(userRepository.save(updatedUser)).thenReturn(user);
        // when(roleRepository.getAllRoles(Boolean.TRUE)).thenReturn(roles);
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");

        //then
        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(authentication));
    }
    
    @Test
    void isLoginLimitExceed() {
        //given
        User user = TestDataProvider.getUser();
        user.setInvalidLoginTime(new Date());
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 0);
        
        boolean response = authenticationProvider.isLoginLimitExceed(user);
        assertTrue(!response);
    }

    @Test
    void isLoginLimitExceed_returnFalse() {
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 0);
        boolean response = authenticationProvider.isLoginLimitExceed(null);
        assertFalse(response);
    }

    @Test
    void isLoginLimitExceed_else() {
        //given
        User user = TestDataProvider.getUser();
        user.setInvalidLoginTime(new Date());
        ReflectionTestUtils.setField(authenticationProvider, "loginTimeLimitInMinutes", 100);
        boolean response = authenticationProvider.isLoginLimitExceed(user);
        assertTrue(response);
    }

    @Test
    void isLoginLimitExceed_elseIf() {
        //given
        User user = TestDataProvider.getUser();
        user.setInvalidLoginTime(new Date());
        user.setInvalidLoginAttempts(Constants.ZERO);
        ReflectionTestUtils.setField(authenticationProvider, "loginTimeLimitInMinutes", 100);
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 100);
        boolean response = authenticationProvider.isLoginLimitExceed(user);
        assertFalse(response);
    }

    @Test
    void authenticateConvertsUsernameToLowerCase() {
        //given
        Authentication authentication = mock(Authentication.class);
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();
        user.setIsBlocked(Boolean.FALSE);
        user.setInvalidLoginAttempts(Constants.ZERO);

        //when
        when(authentication.getPrincipal()).thenReturn("SuperUser@Test.COM");
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(roleRepository.getActiveRoles()).thenReturn(roles);

        //then
        Authentication result = authenticationProvider.authenticate(authentication);
        assertNotNull(result);
        assertEquals(user, result.getPrincipal());
    }

    @Test
    void authenticateWithMixedCaseUsernameMatchesLowercaseInDb() {
        //given
        Authentication authentication = mock(Authentication.class);
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();
        user.setIsBlocked(Boolean.FALSE);
        user.setInvalidLoginAttempts(Constants.ZERO);

        //when
        when(authentication.getPrincipal()).thenReturn("SUPERUSER@TEST.COM");
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(roleRepository.getActiveRoles()).thenReturn(roles);

        //then
        Authentication result = authenticationProvider.authenticate(authentication);
        assertNotNull(result);
    }

    @Test
    void authenticateWithAlreadyLowercaseUsername() {
        //given
        Authentication authentication = mock(Authentication.class);
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();
        user.setIsBlocked(Boolean.FALSE);
        user.setInvalidLoginAttempts(Constants.ZERO);

        //when
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(roleRepository.getActiveRoles()).thenReturn(roles);

        //then
        Authentication result = authenticationProvider.authenticate(authentication);
        assertNotNull(result);
    }

    @Test
    void authenticateWithPhoneNumberFindsUserByPhone() {
        // Verifies getUserByAny works when identifier is a phone number (case-insensitive query with LOWER)
        Authentication authentication = mock(Authentication.class);
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();
        user.setPhoneNumber("9876543210");
        user.setIsBlocked(Boolean.FALSE);
        user.setInvalidLoginAttempts(Constants.ZERO);

        when(authentication.getPrincipal()).thenReturn("9876543210");
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        when(userRepository.getUserByAny("9876543210")).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(roleRepository.getActiveRoles()).thenReturn(roles);

        Authentication result = authenticationProvider.authenticate(authentication);
        assertNotNull(result);
        assertEquals(user, result.getPrincipal());
    }

    private User validUser() {
        User user = TestDataProvider.getUser();
        user.setIsBlocked(Boolean.FALSE);
        user.setInvalidLoginAttempts(Constants.ZERO);
        when(userRepository.getUserByAny("superuser@test.com")).thenReturn(user);
        when(roleRepository.getActiveRoles()).thenReturn(List.of(TestDataProvider.getRole()));
        return user;
    }

    private Authentication credentials() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn("superuser@test.com");
        when(authentication.getCredentials()).thenReturn(TestConstants.PASSWORD);
        return authentication;
    }

    private void bindRequest(String client, String deviceId) {
        bindRequest(client, deviceId, null);
    }

    private void bindRequest(String client, String deviceId, String legacyDeviceId) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (null != client) {
            request.addHeader(Constants.HEADER_CLIENT, client);
        }
        if (null != deviceId) {
            request.addHeader(Constants.HEADER_DEVICE_ID, deviceId);
        }
        if (null != legacyDeviceId) {
            request.addHeader(Constants.HEADER_DEVICE_ID_LEGACY, legacyDeviceId);
        }
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    void deviceBindingFlagOffDoesNotCallService() {
        User user = validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(false);
        bindRequest("mob", "D101");

        assertNotNull(authenticationProvider.authenticate(credentials()));
        verify(deviceBindingService, never()).validate(any(), anyString(), anyString());
    }

    @Test
    void deviceBindingSkippedForWebClient() {
        validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        bindRequest(Constants.CLIENT_WEB, null);

        assertNotNull(authenticationProvider.authenticate(credentials()));
        verify(deviceBindingService, never()).validate(any(), any(), any());
    }

    @Test
    void deviceBindingSkippedForJobClient() {
        validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        bindRequest(Constants.CLIENT_JOB, null);

        assertNotNull(authenticationProvider.authenticate(credentials()));
        verify(deviceBindingService, never()).validate(any(), any(), any());
    }

    @Test
    void deviceBindingCalledForMobileClientWithHeader() {
        User user = validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        bindRequest("mob", "D101");

        assertNotNull(authenticationProvider.authenticate(credentials()));
        verify(deviceBindingService).validate(user.getId(), user.getUsername(), "D101");
    }

    private PendingDeviceBind pendingBind() {
        return (PendingDeviceBind) ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest().getAttribute(PendingDeviceBind.REQUEST_ATTRIBUTE);
    }

    @Test
    void authenticateOnlyValidatesAndLeavesThePendingBindForTheSuccessHandler() {
        User user = validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        when(deviceBindingService.validate(user.getId(), user.getUsername(), "D101"))
                .thenReturn(DeviceBindingOutcome.NEEDS_BIND);
        bindRequest("mob", "D101");

        assertNotNull(authenticationProvider.authenticate(credentials()));

        assertEquals(new PendingDeviceBind(user.getId(), user.getUsername(), "D101"), pendingBind());
        verify(deviceBindingService, never()).bind(any(), any(), any());
        verify(deviceBindingService, never()).validateAndBind(any(), any(), any());
    }

    @Test
    void skippedOutcomeLeavesNothingPendingToBind() {
        User user = validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        when(deviceBindingService.validate(user.getId(), user.getUsername(), "D101"))
                .thenReturn(DeviceBindingOutcome.SKIP);
        bindRequest("mob", "D101");

        assertNotNull(authenticationProvider.authenticate(credentials()));

        assertNull(pendingBind());
    }

    @Test
    void deviceBindingFallsBackToLegacyDeviceIdHeader() {
        User user = validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        bindRequest("mob", null, "D202");

        assertNotNull(authenticationProvider.authenticate(credentials()));
        verify(deviceBindingService).validate(user.getId(), user.getUsername(), "D202");
    }

    @Test
    void deviceBindingPrefersXDeviceIdOverLegacyHeader() {
        User user = validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        bindRequest("mob", "D101", "D202");

        assertNotNull(authenticationProvider.authenticate(credentials()));
        verify(deviceBindingService).validate(user.getId(), user.getUsername(), "D101");
    }

    @Test
    void deviceBindingBlankXDeviceIdFallsBackToLegacyHeader() {
        User user = validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        bindRequest("mob", "  ", "D202");

        assertNotNull(authenticationProvider.authenticate(credentials()));
        verify(deviceBindingService).validate(user.getId(), user.getUsername(), "D202");
    }

    @Test
    void deviceBindingMissingHeaderIsPassedAsNullSoServiceRejects() {
        User user = validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        doThrow(new DeviceBindingException()).when(deviceBindingService)
                .validate(user.getId(), user.getUsername(), null);
        bindRequest("mob", null);

        assertThrows(DeviceBindingException.class, () -> authenticationProvider.authenticate(credentials()));
    }

    @Test
    void deviceBindingRejectionPropagates() {
        User user = validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        doThrow(new DeviceBindingException()).when(deviceBindingService)
                .validate(user.getId(), user.getUsername(), "D202");
        bindRequest("mob", "D202");

        DeviceBindingException exception = assertThrows(DeviceBindingException.class,
                () -> authenticationProvider.authenticate(credentials()));
        assertEquals(DeviceBindingException.MESSAGE, exception.getMessage());
    }

    @Test
    void deviceBindingFailsClosedWhenNoRequestIsBound() {
        validUser();
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        RequestContextHolder.resetRequestAttributes();

        assertThrows(DeviceBindingException.class, () -> authenticationProvider.authenticate(credentials()));
        verify(deviceBindingService, never()).validate(any(), any(), any());
    }

    @Test
    void badCredentialsNeverReachDeviceBinding() {
        User user = TestDataProvider.getUser();
        user.setPassword("ab".repeat(64));
        user.setIsBlocked(false);
        user.setInvalidLoginAttempts(0);
        when(userRepository.getUserByAny("user")).thenReturn(user);
        ReflectionTestUtils.setField(authenticationProvider, "loginCountLimit", 5);
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        bindRequest("mob", "D101");

        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(
                new UsernamePasswordAuthenticationToken("user", "cd".repeat(64))));
        verify(deviceBindingService, never()).validate(any(), any(), any());
    }

    @Test
    void inactiveRoleNeverReachesDeviceBinding() {
        User user = validUser();
        when(roleRepository.getActiveRoles()).thenReturn(List.of());
        when(deviceBindingService.isEnforcementEnabled()).thenReturn(true);
        bindRequest("mob", "D101");

        assertThrows(BadCredentialsException.class, () -> authenticationProvider.authenticate(credentials()));
        verify(deviceBindingService, never()).validate(any(), any(), any());
    }
}
