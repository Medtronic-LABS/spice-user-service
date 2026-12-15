package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.security.interfaces.RSAPrivateKey;
import java.text.ParseException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import jakarta.annotation.PostConstruct;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jwt.EncryptedJWT;
import io.jsonwebtoken.ExpiredJwtException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.authservice.AuthServiceConstants;
import com.mdtlabs.coreplatform.authservice.ErrorConstants;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.CustomDateSerializer;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.security.InternalAssertionService;

@Component
public class AuthenticationValidation {

    private RSAPrivateKey privateRsaKey = null;

    @Value("${app.private-key-path}")
    private String privateKeyPath;

    @Value("${app.auth-token-time-limit-in-minutes}")
    private Long authTokenLimit;

    private final RedisTemplate<String, String> redisTemplate;
    private final CustomDateSerializer customDateSerializer;
    private final InternalAssertionService internalAssertionService;
    private final RoleFlagBackfill roleFlagBackfill;

    @Autowired
    public AuthenticationValidation(RedisTemplate<String, String> redisTemplate, CustomDateSerializer customDateSerializer,
            InternalAssertionService internalAssertionService, RoleFlagBackfill roleFlagBackfill) {
        this.redisTemplate = redisTemplate;
        this.customDateSerializer = customDateSerializer;
        this.internalAssertionService = internalAssertionService;
        this.roleFlagBackfill = roleFlagBackfill;
    }

    /**
     * <p>
     * Used to validate the authentication token
     * </p>
     *
     * @param jwtToken - jwt token of the logged in user
     * @return UserDTO - user information
     * @throws ParseException
     * @throws JsonProcessingException
     */
    public ContextsDTO validateAspect(String jwtToken, String client, String cookie)
            throws ParseException, JsonProcessingException {
        if (StringUtils.isBlank(jwtToken)) {
            jwtToken = Constants.SPACE;
        } else {
            jwtToken = jwtToken.substring(Constants.BEARER.length());
        }
        if (null == privateRsaKey) {
            tokenDecrypt();
        }

        EncryptedJWT jwt;
        try {
            jwt = EncryptedJWT.parse(jwtToken);
        } catch (ParseException e) {
            Logger.logError(e);
            throw new Validation(20002);
        }
        RSADecrypter decrypter = new RSADecrypter(privateRsaKey);
        try {
            jwt.decrypt(decrypter);
        } catch (JOSEException e) {
            Logger.logError(e);
            throw new Validation(20002);
        }
        Object tenants = jwt.getJWTClaimsSet().getClaim(Constants.TENANT_IDS_CLAIM);
        UserContextDTO userDetail = null;
        Object rawJson = jwt.getJWTClaimsSet().getClaim(Constants.USER_DATA);
        // UHIS-3588 (review P2-2): ignore fields this build doesn't know, so a token or assertion
        // issued by a newer build (e.g. one that added a role flag) still parses after a rollback
        // or while two versions run side by side.
        ObjectMapper objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // UHIS-3588: a token issued before the role flags existed has none of them; fill them in
        // from the role table so those sessions don't read every flag as false until re-login.
        JsonNode userData = objectMapper.valueToTree(rawJson);
        roleFlagBackfill.fillMissingFlags(userData);
        userDetail = objectMapper.convertValue(userData, UserContextDTO.class);
        userDetail.setAuthorization(jwtToken);
        String key = Constants.SPICE + Constants.COLON +
                Constants.LOGIN + Constants.COLON + userDetail.getUsername() +
                Constants.COLON + userDetail.getAuthorization();
        List<String> redisKeyList = redisTemplate.opsForList().range(key, Constants.ZERO, Constants.ONE);
        if (null == redisKeyList || redisKeyList.isEmpty()) {
            throw new ExpiredJwtException(null, null, ErrorConstants.TOKEN_EXPIRED);
        }
        userDetail.setClient(client);
        if (Objects.nonNull(client) && (Constants.CLIENT_WEB.equals(client))) {
            userDetail.setCookie(cookie);
        }
        redisTemplate.expire(key, authTokenLimit, TimeUnit.MINUTES);
        ContextsDTO contextsDTO = new ContextsDTO(userDetail, tenants);
        contextsDTO.setInternalAssertion(mintSanitizedInternalAssertion(userDetail));
        return contextsDTO;
    }

    /**
     * <p>
     * Mints the {@code X-Internal-Assertion} standing in for {@code userDetail}, without embedding
     * its live bearer token/cookie in the assertion's signed (not encrypted) claims - those two
     * fields are swapped for a non-sensitive placeholder for the duration of the mint call only,
     * then restored on {@code userDetail} so the real values still reach
     * {@link ContextsDTO#getUserDetail()} for this (non-assertion) request's own use. A placeholder
     * is all {@code AuthenticationFilter.setAuthenticationInSecurityContext} needs, since it only
     * checks {@code authorization} for non-null before authenticating the fast path.
     * </p>
     */
    private String mintSanitizedInternalAssertion(UserContextDTO userDetail) {
        String realAuthorization = userDetail.getAuthorization();
        String realCookie = userDetail.getCookie();
        try {
            userDetail.setAuthorization(AuthServiceConstants.INTERNAL_ASSERTION_AUTH_PLACEHOLDER);
            userDetail.setCookie(null);
            return mintInternalAssertion(userDetail);
        } finally {
            userDetail.setAuthorization(realAuthorization);
            userDetail.setCookie(realCookie);
        }
    }

    /**
     * <p>
     * Mints the {@code X-Internal-Assertion} standing in for {@code userDetail}. A minting failure
     * must never break authentication: callers still get a fully-populated
     * {@link ContextsDTO#getUserDetail()}, just with a null {@link ContextsDTO#getInternalAssertion()}
     * that forces every downstream hop back onto the full auth-service validation path.
     * </p>
     */
    private String mintInternalAssertion(UserContextDTO userDetail) {
        try {
            return internalAssertionService.mint(userDetail);
        } catch (Exception exception) {
            Logger.logError("Failed to mint internal assertion", exception);
            return null;
        }
    }

    /**
     * <p>
     * Decrypt given jwe token using private key.
     * </p>
     */
    @PostConstruct
    private void tokenDecrypt() {
        try {
            this.privateRsaKey = RsaKeyFileLoader.loadPrivateKey(privateKeyPath);
        } catch (Exception exception) {
            Logger.logError(ErrorConstants.EXCEPTION_DURING_TOKEN_UTIL, exception);
        }

    }
}
