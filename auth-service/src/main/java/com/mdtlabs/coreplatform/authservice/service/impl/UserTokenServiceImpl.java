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

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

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
        try {
            String key = new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                    .append(Constants.COLON).append(username).append(Constants.COLON).append(authToken).toString();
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
            Logger.logError(String.format("[saveUserToken] Failed to save user token for userId=%s, username=%s, error=%s",
                    userId, username, exception.getMessage()));
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteUserTokenByToken(String redisKey, String token) {
        try {
            redisTemplate.delete(redisKey);
            UserToken userToken = userTokenRepository.findByAuthToken(token);
            userToken.setActive(Constants.BOOLEAN_FALSE);
            userToken.setLastLoggedOut(new Date());
            userToken.setAuthToken(null);
            userTokenRepository.save(userToken);
        } catch (Exception exception) {
            Logger.logError(String.format("[deleteUserTokenByToken] Failed to delete token for redisKey=%s, error=%s",
                    redisKey, exception.getMessage()));
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteUserTokenByUserName(String username, Long userId) {
        revokePersistentSessions(java.util.List.of(userId));
        try {
            List<UserToken> userTokens = userTokenRepository.findByUserIdAndIsActiveTrue(userId);
            List<String> tokens = userTokens.stream().map(authToken -> new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                    .append(Constants.COLON).append(username).append(Constants.COLON)
                    .append(authToken.getAuthToken()).toString()).toList();
            redisTemplate.delete(tokens);
            userTokens.stream().forEach(token -> {
                token.setActive(Constants.BOOLEAN_FALSE);
                token.setAuthToken(null);
            });
            userTokenRepository.saveAll(userTokens);
        } catch (Exception exception) {
            Logger.logError(String.format("[deleteUserTokenByUserName] Failed to delete tokens for userId=%s, username=%s, error=%s",
                    userId, username, exception.getMessage()));
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteUsersToken(Map<Long, String> usernameIdMap) {
        revokePersistentSessions(usernameIdMap.keySet());
        try {
            List<UserToken> userTokens = userTokenRepository.findByUserIdInAndIsActiveTrue(usernameIdMap.keySet());
            List<String> tokens = userTokens.stream().map(authToken -> new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                    .append(Constants.COLON).append(usernameIdMap.get(authToken.getUserId())).append(Constants.COLON)
                    .append(authToken.getAuthToken()).toString()).toList();

            redisTemplate.delete(tokens);
            userTokens.stream().forEach(token -> {
                token.setActive(Constants.BOOLEAN_FALSE);
                token.setAuthToken(null);
            });
            userTokenRepository.saveAll(userTokens);
        } catch (Exception exception) {
            Logger.logError(String.format("[deleteUsersToken] Failed to delete tokens for userIds=%s, error=%s",
                    usernameIdMap.keySet(), exception.getMessage()));
        }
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
