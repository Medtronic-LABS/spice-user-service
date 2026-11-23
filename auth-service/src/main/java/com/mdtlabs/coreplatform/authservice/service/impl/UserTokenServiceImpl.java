package com.mdtlabs.coreplatform.authservice.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.authservice.service.PersistentSessionService;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.repository.UserTokenRepository;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserToken;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <p>
 * This service class contain all the business logic for User Token Service and
 * perform all the organization operation here.
 * </p>
 *
 * @author Karthick Murugesan created on Feb 01, 2024
 */
@Service
public class UserTokenServiceImpl implements UserTokenService {

    private static final String REDACTED = "[REDACTED]";

    private static final Pattern REDIS_LOGIN_KEY = Pattern.compile(
            Pattern.quote(Constants.SPICE + Constants.COLON + Constants.LOGIN + Constants.COLON) + "[^\\s,;\\])}'\"]*");

    /** Characters that can be part of a username (letters, digits, {@code . _ @ + -}). */
    private static final String IDENTIFIER_CHARS = "A-Za-z0-9._@+\\-";

    /** A sensitive value this long is never left embedded in a longer token; shorter values only match whole. */
    static final int MIN_EMBEDDED_LENGTH = 6;

    /** JWS (3 parts) and JWE (5 parts) compact serialisations. */
    private static final Pattern JWT = Pattern.compile("eyJ[A-Za-z0-9_-]*(?:\\.[A-Za-z0-9_-]*){1,4}");

    private final UserTokenRepository userTokenRepository;

    private final RedisTemplate<String, String> redisTemplate;

    private final PersistentSessionService persistentSessionService;

    @Value("${app.auth-token-time-limit-in-minutes}")
    private Long authTokenLimit;

    @Autowired
    public UserTokenServiceImpl(UserTokenRepository userTokenRepository, RedisTemplate<String, String> redisTemplate,
                                PersistentSessionService persistentSessionService) {
        this.userTokenRepository = userTokenRepository;
        this.redisTemplate = redisTemplate;
        this.persistentSessionService = persistentSessionService;
    }

    /**
     * {@inheritDoc}
     */
    public void saveUserToken(String authToken, String username, String client, long userId, String appVersion) {
        String key = new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                .append(Constants.COLON).append(username).append(Constants.COLON).append(authToken).toString();
        try {
            redisTemplate.opsForList().leftPush(key, authToken);
            redisTemplate.expire(key, authTokenLimit, TimeUnit.MINUTES);
            UserToken usertoken = new UserToken();
            usertoken.setAuthToken(authToken);
            usertoken.setClient(client);
            usertoken.setLastLoggedIn(new Date());
            usertoken.setUserId(userId);
            usertoken.setAppVersion(appVersion);
            userTokenRepository.save(usertoken);
        } catch (Exception exception) {
            Logger.logError(String.format("[saveUserToken] Failed to save user token for userId=%s, error=%s",
                    userId, safeError(exception, Arrays.asList(key, authToken, username))));
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteUserTokenByToken(String redisKey, String token, Long userId, String username) {
        try {
            redisTemplate.delete(redisKey);
            UserToken userToken = userTokenRepository.findByAuthToken(token);
            if (null == userToken) {
                Logger.logWarn(String.format("[deleteUserTokenByToken] No token record found for userId=%s; Redis key removed", userId));
                return;
            }
            userToken.setActive(Constants.BOOLEAN_FALSE);
            userToken.setLastLoggedOut(new Date());
            userToken.setAuthToken(null);
            userTokenRepository.save(userToken);
        } catch (Exception exception) {
            Logger.logError(String.format("[deleteUserTokenByToken] Failed to delete token for userId=%s, error=%s",
                    userId, safeError(exception, Arrays.asList(redisKey, token, username))));
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteUserTokenByUserName(String username, Long userId) {
        revokePersistentSessions(java.util.List.of(userId));
        List<String> tokens = List.of();
        try {
            List<UserToken> userTokens = userTokenRepository.findByUserIdAndIsActiveTrue(userId);
            tokens = userTokens.stream().map(authToken -> new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                    .append(Constants.COLON).append(username).append(Constants.COLON)
                    .append(authToken.getAuthToken()).toString()).toList();
            redisTemplate.delete(tokens);
            userTokens.stream().forEach(token -> {
                token.setActive(Constants.BOOLEAN_FALSE);
                token.setAuthToken(null);
            });
            userTokenRepository.saveAll(userTokens);
        } catch (Exception exception) {
            List<String> sensitiveValues = new ArrayList<>(tokens);
            sensitiveValues.add(username);
            Logger.logError(String.format("[deleteUserTokenByUserName] Failed to delete tokens for userId=%s, error=%s",
                    userId, safeError(exception, sensitiveValues)));
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteUsersToken(Map<Long, String> usernameIdMap) {
        revokePersistentSessions(usernameIdMap.keySet());
        List<String> tokens = List.of();
        try {
            List<UserToken> userTokens = userTokenRepository.findByUserIdInAndIsActiveTrue(usernameIdMap.keySet());
            tokens = userTokens.stream().map(authToken -> new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                    .append(Constants.COLON).append(usernameIdMap.get(authToken.getUserId())).append(Constants.COLON)
                    .append(authToken.getAuthToken()).toString()).toList();

            redisTemplate.delete(tokens);
            userTokens.stream().forEach(token -> {
                token.setActive(Constants.BOOLEAN_FALSE);
                token.setAuthToken(null);
            });
            userTokenRepository.saveAll(userTokens);
        } catch (Exception exception) {
            List<String> sensitiveValues = new ArrayList<>(tokens);
            sensitiveValues.addAll(usernameIdMap.values());
            Logger.logError(String.format("[deleteUsersToken] Failed to delete tokens for userIds=%s, error=%s",
                    usernameIdMap.keySet(), safeError(exception, sensitiveValues)));
        }
    }

    /**
     * Exception type plus its message with Redis login keys ({@code spice:login:<username>:<JWT>}), JWT-shaped
     * values and the given usernames/keys/tokens redacted. A value is only redacted as a whole identifier, so a short
     * value such as {@code use} cannot corrupt {@code refused}. Falls back to the type alone when the message is empty,
     * a value still matches after redaction, or a value of {@value #MIN_EMBEDDED_LENGTH}+ characters is left embedded
     * in a longer token (e.g. {@code john.doe-replica}). The throwable itself is never logged, since its message and
     * causes can repeat the key.
     */
    static String safeError(Exception exception, Collection<String> sensitiveValues) {
        String type = exception.getClass().getSimpleName();
        String message = exception.getMessage();
        if (null == message || message.isBlank()) {
            return type;
        }
        List<String> values = sensitiveValues.stream().filter(value -> null != value && !value.isBlank())
                .sorted(Comparator.comparingInt(String::length).reversed()).toList();
        String redacted = REDIS_LOGIN_KEY.matcher(message).replaceAll(REDACTED);
        redacted = JWT.matcher(redacted).replaceAll(REDACTED);
        for (String value : values) {
            redacted = wholeIdentifier(value).matcher(redacted).replaceAll(Matcher.quoteReplacement(REDACTED));
        }
        String result = redacted;
        boolean unsafe = REDIS_LOGIN_KEY.matcher(result).find() || JWT.matcher(result).find()
                || values.stream().anyMatch(value -> wholeIdentifier(value).matcher(result).find()
                        || (value.length() >= MIN_EMBEDDED_LENGTH && result.contains(value)));
        return unsafe ? type : type + ": " + result;
    }

    /** The value as a whole identifier: not directly preceded or followed by a letter, digit or {@code . _ @ + -}. */
    private static Pattern wholeIdentifier(String value) {
        return Pattern.compile("(?<![" + IDENTIFIER_CHARS + "])" + Pattern.quote(value) + "(?![" + IDENTIFIER_CHARS + "])");
    }

    /** Remember me sessions must die with the auth tokens (password change/reset, account disable). */
    private void revokePersistentSessions(java.util.Collection<Long> userIds) {
        try {
            persistentSessionService.revokeAllForUsers(userIds);
        } catch (Exception exception) {
            Logger.logError(String.format("[revokePersistentSessions] Failed for userIds=%s, error=%s",
                    userIds, exception.getMessage()));
        }
    }

}
