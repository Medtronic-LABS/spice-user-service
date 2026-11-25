package com.mdtlabs.coreplatform.authservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.TimeUnit;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.authservice.common.TestConstants;
import com.mdtlabs.coreplatform.authservice.common.TestDataProvider;
import com.mdtlabs.coreplatform.commonservice.common.repository.UserTokenRepository;
import com.mdtlabs.coreplatform.authservice.service.impl.UserTokenServiceImpl;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserToken;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UserTokenServiceTest {
    
    @InjectMocks
    UserTokenServiceImpl userTokenService;
    
    @Mock
    UserTokenRepository userTokenRepository;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private PersistentSessionService persistentSessionService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(userTokenService, "authTokenLimit", Constants.AUTH_TOKEN_EXPIRY_MINUTES);
    }
    
    @Test
    void saveUserToken() {
        String authToken = TestConstants.TOKEN;
        String userName = TestConstants.USER_NAME;
        String client = "client";
        String key = Constants.SPICE + Constants.COLON + Constants.LOGIN +
                Constants.COLON + userName + Constants.COLON + authToken;

        ListOperations operations = mock(ListOperations.class);
        when(redisTemplate.opsForList()).thenReturn(operations);
        when(redisTemplate.opsForList().leftPush(key, authToken)).thenReturn(TestConstants.ONE);
        when(operations.leftPush("authKey", authToken)).thenReturn(TestConstants.ONE);
        when(redisTemplate.expire(key, Constants.AUTH_TOKEN_EXPIRY_MINUTES, TimeUnit.MINUTES)).thenReturn(null);
        userTokenService.saveUserToken(authToken, userName, client, 1l, TestConstants.APP_VERSION);
    }

    @Test
    void saveUserTokenThrowsException() {
        String authToken = TestConstants.TOKEN;
        String userName = TestConstants.USER_NAME;
        String client = "client";
        doThrow(new RedisConnectionFailureException("")).when(redisTemplate).opsForList();
        userTokenService.saveUserToken(authToken, userName, client, 1l, TestConstants.APP_VERSION);
    }

    @Test
    void deleteUserTokenByToken() {
        String redisKey = TestConstants.REDIS_KEY;
        String token = TestConstants.TOKEN;
        ListOperations operations = mock(ListOperations.class);
        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.leftPush("authKey", token)).thenReturn(TestConstants.ONE);
        when(redisTemplate.delete(redisKey)).thenReturn(null);
        when(userTokenRepository.findByAuthToken(token)).thenReturn(TestDataProvider.getUserToken());
        userTokenService.deleteUserTokenByToken(redisKey, token, 1L, TestConstants.USER_NAME);
    }

    @Test
    void deleteUserTokenByToken_ThrowsException() {
        String redisKey = TestConstants.REDIS_KEY;
        String token = TestConstants.TOKEN;
        doThrow(new RuntimeException("")).when(userTokenRepository).findByAuthToken(token);
        userTokenService.deleteUserTokenByToken(redisKey, token, 1L, TestConstants.USER_NAME);
    }

    @Test
    void deleteUserTokenByToken_redisFailureLogsCallerUserIdButNeverRedisKeyOrJwt() {
        // Redis fails before the DB lookup, so the userId must come from the caller, not the token row
        doThrow(new RedisConnectionFailureException(TestConstants.REDIS_KEY)).when(redisTemplate).delete(TestConstants.REDIS_KEY);

        ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try {
            userTokenService.deleteUserTokenByToken(TestConstants.REDIS_KEY, TestConstants.TOKEN, 42L, TestConstants.USER_NAME);
        } finally {
            root.detachAppender(appender);
        }

        List<ILoggingEvent> failures = appender.list.stream()
                .filter(event -> event.getFormattedMessage().contains("[deleteUserTokenByToken]")).toList();
        assertEquals(1, failures.size(), appender.list.toString());
        assertTrue(failures.get(0).getFormattedMessage().endsWith(
                "[deleteUserTokenByToken] Failed to delete token for userId=42, error=RedisConnectionFailureException: [REDACTED]"),
                failures.get(0).getFormattedMessage());
        assertNull(failures.get(0).getThrowableProxy());
        verify(userTokenRepository, never()).findByAuthToken(any());
        appender.list.forEach(event -> {
            String log = event.getFormattedMessage()
                    + (null == event.getThrowableProxy() ? "" : ThrowableProxyUtil.asString(event.getThrowableProxy()));
            assertFalse(log.contains(TestConstants.TOKEN), log);
            assertFalse(log.contains(TestConstants.USER_NAME), log);
            assertFalse(log.contains("spice:login:"), log);
        });
    }

    @Test
    void deleteUserTokenByToken_failureLogsUserIdButNeverRedisKeyOrJwt() {
        when(userTokenRepository.findByAuthToken(TestConstants.TOKEN)).thenReturn(TestDataProvider.getUserToken());
        // an exception whose message echoes the key must not leak it either
        doThrow(new RuntimeException(TestConstants.REDIS_KEY)).when(userTokenRepository).save(any());

        ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try {
            userTokenService.deleteUserTokenByToken(TestConstants.REDIS_KEY, TestConstants.TOKEN, 1L, TestConstants.USER_NAME);
        } finally {
            root.detachAppender(appender);
        }

        List<String> logs = appender.list.stream().map(event -> event.getFormattedMessage()
                + (null == event.getThrowableProxy() ? "" : ThrowableProxyUtil.asString(event.getThrowableProxy()))).toList();
        assertTrue(logs.stream().anyMatch(log -> log.contains("[deleteUserTokenByToken]") && log.contains("userId=1")), logs.toString());
        logs.forEach(log -> {
            assertFalse(log.contains(TestConstants.TOKEN), log);
            assertFalse(log.contains(TestConstants.USER_NAME), log);
            assertFalse(log.contains("spice:login:"), log);
        });
    }

    @Test
    void saveAndDeleteByUserName_failureLogsUserIdButNeverUsername() {
        doThrow(new RedisConnectionFailureException("Unable to connect to Redis")).when(redisTemplate).opsForList();
        doThrow(new RuntimeException("database unavailable")).when(userTokenRepository).findByUserIdAndIsActiveTrue(1L);

        ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try {
            userTokenService.saveUserToken(TestConstants.TOKEN, TestConstants.USER_NAME, "client", 1L, TestConstants.APP_VERSION);
            userTokenService.deleteUserTokenByUserName(TestConstants.USER_NAME, 1L);
        } finally {
            root.detachAppender(appender);
        }

        List<String> logs = appender.list.stream().map(event -> event.getFormattedMessage()
                + (null == event.getThrowableProxy() ? "" : ThrowableProxyUtil.asString(event.getThrowableProxy()))).toList();
        assertTrue(logs.stream().anyMatch(log -> log.contains("[saveUserToken]") && log.contains("userId=1")), logs.toString());
        assertTrue(logs.stream().anyMatch(log -> log.contains("[deleteUserTokenByUserName]") && log.contains("userId=1")), logs.toString());
        logs.forEach(log -> assertFalse(log.contains(TestConstants.USER_NAME), log));
    }

    // H3: Redis/driver messages that repeat the key, token or username are redacted, but keep their diagnostics

    private static final String SECOND_USER = "second.user@example.invalid";
    private static final String SECOND_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIyIn0.c2Vjb25kLXNpZ25hdHVyZQ";

    @Test
    void saveUserToken_exceptionEchoingRedisKeyTokenAndUsername_isRedacted() {
        String key = "spice:login:" + TestConstants.USER_NAME + ":" + TestConstants.TOKEN;
        doThrow(new RuntimeException("LPUSH failed for key " + key + " value " + TestConstants.TOKEN + " user "
                + TestConstants.USER_NAME + " (connection reset)")).when(redisTemplate).opsForList();

        List<String> logs = captureTokenLogs(() -> userTokenService.saveUserToken(TestConstants.TOKEN,
                TestConstants.USER_NAME, "client", 1L, TestConstants.APP_VERSION));

        assertTrue(logs.contains("[saveUserToken] Failed to save user token for userId=1, error=RuntimeException: "
                + "LPUSH failed for key [REDACTED] value [REDACTED] user [REDACTED] (connection reset)"), logs.toString());
        assertNoTokenSecrets(logs);
    }

    @Test
    void deleteUserTokenByToken_exceptionEchoingRedisKeyAndToken_isRedacted() {
        doThrow(new RuntimeException("DEL failed for " + TestConstants.REDIS_KEY + "; token=" + TestConstants.TOKEN))
                .when(redisTemplate).delete(TestConstants.REDIS_KEY);

        List<String> logs = captureTokenLogs(() -> userTokenService.deleteUserTokenByToken(TestConstants.REDIS_KEY,
                TestConstants.TOKEN, 7L, TestConstants.USER_NAME));

        assertTrue(logs.contains("[deleteUserTokenByToken] Failed to delete token for userId=7, error=RuntimeException: "
                + "DEL failed for [REDACTED]; token=[REDACTED]"), logs.toString());
        assertNoTokenSecrets(logs);
    }

    @Test
    void deleteUserTokenByUserName_exceptionEchoingRedisKeys_isRedacted() {
        UserToken userToken = TestDataProvider.getUserToken();
        when(userTokenRepository.findByUserIdAndIsActiveTrue(1L)).thenReturn(new ArrayList<>(List.of(userToken)));
        String key = "spice:login:" + TestConstants.USER_NAME + ":" + TestConstants.TOKEN;
        when(redisTemplate.delete(org.mockito.ArgumentMatchers.<String>anyCollection()))
                .thenThrow(new RuntimeException("DEL failed for keys " + List.of(key) + " of " + TestConstants.USER_NAME));

        List<String> logs = captureTokenLogs(() -> userTokenService.deleteUserTokenByUserName(TestConstants.USER_NAME, 1L));

        assertTrue(logs.stream().anyMatch(log -> log.startsWith(
                "[deleteUserTokenByUserName] Failed to delete tokens for userId=1, error=RuntimeException: DEL failed for keys")),
                logs.toString());
        assertNoTokenSecrets(logs);
    }

    @Test
    void deleteUsersToken_exceptionEchoingSeveralRedisKeys_isRedacted() {
        Map<Long, String> usernameIdMap = new LinkedHashMap<>();
        usernameIdMap.put(1L, TestConstants.USER_NAME);
        usernameIdMap.put(2L, SECOND_USER);
        UserToken first = TestDataProvider.getUserToken();
        UserToken second = TestDataProvider.getUserToken();
        second.setUserId(2L);
        second.setAuthToken(SECOND_TOKEN);
        when(userTokenRepository.findByUserIdInAndIsActiveTrue(usernameIdMap.keySet())).thenReturn(new ArrayList<>(List.of(first, second)));
        String keys = "spice:login:" + TestConstants.USER_NAME + ":" + TestConstants.TOKEN + ", spice:login:" + SECOND_USER + ":" + SECOND_TOKEN;
        when(redisTemplate.delete(org.mockito.ArgumentMatchers.<String>anyCollection()))
                .thenThrow(new RuntimeException("CROSSSLOT keys " + keys + " tokens " + TestConstants.TOKEN + " " + SECOND_TOKEN));

        List<String> logs = captureTokenLogs(() -> userTokenService.deleteUsersToken(usernameIdMap));

        assertTrue(logs.stream().anyMatch(log -> log.startsWith(
                "[deleteUsersToken] Failed to delete tokens for userIds=[1, 2], error=RuntimeException: CROSSSLOT keys")),
                logs.toString());
        assertNoTokenSecrets(logs);
        logs.forEach(log -> {
            assertFalse(log.contains(SECOND_USER), log);
            assertFalse(log.contains(SECOND_TOKEN), log);
        });
    }

    // M1: a missing token row is a WARN, not a NullPointerException logged as an error

    @Test
    void deleteUserTokenByToken_missingTokenRecord_warnsWithUserIdAfterRedisCleanup() {
        when(userTokenRepository.findByAuthToken(TestConstants.TOKEN)).thenReturn(null);

        List<String> logs = captureTokenLogs(() -> userTokenService.deleteUserTokenByToken(TestConstants.REDIS_KEY,
                TestConstants.TOKEN, 7L, TestConstants.USER_NAME));

        verify(redisTemplate).delete(TestConstants.REDIS_KEY);
        verify(userTokenRepository, never()).save(any());
        assertEquals(List.of("[deleteUserTokenByToken] No token record found for userId=7; Redis key removed"), logs);
        assertNoTokenSecrets(logs);
    }

    // N1: sensitive values are redacted only as whole identifiers, so short/common values cannot corrupt diagnostics

    @Test
    void safeError_shortSensitiveValue_doesNotCorruptUnrelatedMessage() {
        doThrow(new RuntimeException("Connection refused: pool exhausted")).when(redisTemplate).opsForList();

        List<String> logs = captureTokenLogs(() -> userTokenService.saveUserToken(TestConstants.TOKEN, "use", "client", 1L,
                TestConstants.APP_VERSION));

        assertEquals(List.of("[saveUserToken] Failed to save user token for userId=1, error=RuntimeException: "
                + "Connection refused: pool exhausted"), logs);
    }

    @Test
    void safeError_usernameInsideInfrastructureName_isNotRedactedOrCorrupted() {
        doThrow(new RuntimeException("admin-service unavailable")).when(userTokenRepository).findByUserIdAndIsActiveTrue(1L);

        List<String> logs = captureTokenLogs(() -> userTokenService.deleteUserTokenByUserName("admin", 1L));

        assertEquals(List.of("[deleteUserTokenByUserName] Failed to delete tokens for userId=1, error=RuntimeException: "
                + "admin-service unavailable"), logs);
    }

    @Test
    void safeError_longSensitiveValueEmbeddedInLargerToken_fallsBackToTypeOnly() {
        // "john.doe" cannot be cut out of "john.doe-replica" as a whole identifier, so nothing but the type is safe
        doThrow(new RuntimeException("connection to john.doe-replica failed")).when(redisTemplate).opsForList();

        List<String> logs = captureTokenLogs(() -> userTokenService.saveUserToken(TestConstants.TOKEN, "john.doe", "client",
                1L, TestConstants.APP_VERSION));

        assertEquals(List.of("[saveUserToken] Failed to save user token for userId=1, error=RuntimeException"), logs);
    }

    // N2: the logout path redacts a bare username even when no spice:login: key is present

    @Test
    void deleteUserTokenByToken_bareUsernameInExceptionMessage_isRedacted() {
        doThrow(new RuntimeException("bare username " + TestConstants.USER_NAME + " failed"))
                .when(redisTemplate).delete(TestConstants.REDIS_KEY);

        List<String> logs = captureTokenLogs(() -> userTokenService.deleteUserTokenByToken(TestConstants.REDIS_KEY,
                TestConstants.TOKEN, 7L, TestConstants.USER_NAME));

        assertEquals(List.of("[deleteUserTokenByToken] Failed to delete token for userId=7, error=RuntimeException: "
                + "bare username [REDACTED] failed"), logs);
        assertNoTokenSecrets(logs);
    }

    @Test
    void deleteUserTokenByToken_exceptionWithNullMessage_logsTypeOnly() {
        doThrow(new RuntimeException((String) null)).when(redisTemplate).delete(TestConstants.REDIS_KEY);

        List<String> logs = captureTokenLogs(() -> userTokenService.deleteUserTokenByToken(TestConstants.REDIS_KEY,
                TestConstants.TOKEN, 7L, TestConstants.USER_NAME));

        assertEquals(List.of("[deleteUserTokenByToken] Failed to delete token for userId=7, error=RuntimeException"), logs);
    }

    // N5: a null username must not turn the catch block into a NullPointerException

    @Test
    void saveUserToken_nullUsernameAndRedisFailure_logsWithoutThrowing() {
        doThrow(new RedisConnectionFailureException("Unable to connect to Redis")).when(redisTemplate).opsForList();

        List<String> logs = captureTokenLogs(() -> org.junit.jupiter.api.Assertions.assertDoesNotThrow(() ->
                userTokenService.saveUserToken(TestConstants.TOKEN, null, "client", 1L, TestConstants.APP_VERSION)));

        assertEquals(List.of("[saveUserToken] Failed to save user token for userId=1, error=RedisConnectionFailureException: "
                + "Unable to connect to Redis"), logs);
        assertNoTokenSecrets(logs);
    }

    /** Every event while the action runs: formatted message (logger prefix stripped) plus any attached stack trace. */
    private static List<String> captureTokenLogs(Runnable action) {
        ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try {
            action.run();
        } finally {
            root.detachAppender(appender);
        }
        return appender.list.stream().map(event -> event.getFormattedMessage().replaceAll("^(\\[ [^\\]]* \\] - (\\{1\\} - )?)+", "")
                + (null == event.getThrowableProxy() ? "" : ThrowableProxyUtil.asString(event.getThrowableProxy()))).toList();
    }

    private static void assertNoTokenSecrets(List<String> logs) {
        logs.forEach(log -> {
            assertFalse(log.contains(TestConstants.TOKEN), log);
            assertFalse(log.contains(TestConstants.USER_NAME), log);
            assertFalse(log.contains("spice:login:"), log);
            assertFalse(log.matches("(?s).*eyJ[A-Za-z0-9_-]+\\..*"), log);
        });
    }
    
    @Test
    void deleteUserTokenByUserName() {
        String userName = TestConstants.USER_NAME;
        UserToken userToken = TestDataProvider.getUserToken();
        List<UserToken> userTokens = new ArrayList<UserToken>();
        userTokens.add(userToken);
        
        when(userTokenRepository.findByUserIdAndIsActiveTrue(1L)).thenReturn(userTokens);
        
        userTokenService.deleteUserTokenByUserName(userName, 1L);
    }

    @Test
    void deleteUserTokenByUserName_ThrowsException() {
        String userName = TestConstants.USER_NAME;
        doThrow(new RuntimeException("")).when(userTokenRepository).findByUserIdAndIsActiveTrue(1L);
        userTokenService.deleteUserTokenByUserName(userName, 1L);
    }
    
    @Test
    void deleteUsersToken() {
        Map<Long, String> usernameIdMap = new HashMap<>();
        usernameIdMap.put(1L, TestConstants.USER_NAME);
        UserToken userToken = TestDataProvider.getUserToken();
        List<UserToken> userTokens = new ArrayList<UserToken>();
        userTokens.add(userToken);

        when(userTokenRepository.findByUserIdInAndIsActiveTrue(usernameIdMap.keySet()))
            .thenReturn(userTokens);
        
        userTokenService.deleteUsersToken(usernameIdMap);
    }

    @Test
    void deleteUsersToken_ThrowsException() {
        Map<Long, String> usernameIdMap = new HashMap<>();
        usernameIdMap.put(1L, TestConstants.USER_NAME);
        doThrow(new RuntimeException("")).when(userTokenRepository).findByUserIdInAndIsActiveTrue(usernameIdMap.keySet());
        userTokenService.deleteUsersToken(usernameIdMap);
    }


    @Test
    void deleteUserTokenByUserName_revokesPersistentSessions() {
        userTokenService.deleteUserTokenByUserName(TestConstants.USER_NAME, 7L);
        verify(persistentSessionService).revokeAllForUsers(List.of(7L));
    }

    @Test
    void deleteUsersToken_revokesPersistentSessionsEvenIfRedisFails() {
        Map<Long, String> users = Map.of(7L, "a", 8L, "b");
        doThrow(new RedisConnectionFailureException("")).when(redisTemplate).delete(anyCollection());
        userTokenService.deleteUsersToken(users);
        verify(persistentSessionService).revokeAllForUsers(users.keySet());
    }

    @Test
    void revokePersistentSessionsFailureDoesNotBreakTokenDeletion() {
        doThrow(new RuntimeException("db down")).when(persistentSessionService).revokeAllForUsers(any());
        userTokenService.deleteUserTokenByUserName(TestConstants.USER_NAME, 7L);
        verify(userTokenRepository).findByUserIdAndIsActiveTrue(7L);
    }

}
