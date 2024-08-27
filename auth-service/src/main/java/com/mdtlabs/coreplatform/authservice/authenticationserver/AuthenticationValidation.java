package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.ParseException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jwt.EncryptedJWT;
import io.jsonwebtoken.ExpiredJwtException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import com.mdtlabs.coreplatform.authservice.ErrorConstants;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.CustomDateSerializer;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;

@Component
public class AuthenticationValidation {

    private RSAPrivateKey privateRsaKey = null;

    @Value("${app.private-key}")
    private String privateKey;

    private final RedisTemplate<String, String> redisTemplate;
    private final CustomDateSerializer customDateSerializer;

    @Autowired
    public AuthenticationValidation(RedisTemplate<String, String> redisTemplate, CustomDateSerializer customDateSerializer) {
        this.redisTemplate = redisTemplate;
        this.customDateSerializer = customDateSerializer;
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
        UserDTO userDetail = null;
        Object rawJson = jwt.getJWTClaimsSet().getClaim(Constants.USER_DATA);
        ObjectMapper objectMapper = new ObjectMapper();
        userDetail = objectMapper.convertValue(rawJson, UserDTO.class);
        userDetail.setAuthorization(jwtToken);

		if (null != userDetail.getTimezone()) {
			customDateSerializer.setUserZoneId(userDetail.getTimezone().getOffset());
		}
        
        String key = Constants.SPICE + Constants.COLON +
                Constants.LOGIN + Constants.COLON + userDetail.getUsername() +
                Constants.COLON + userDetail.getAuthorization();
        List<String> redisKeyList = redisTemplate.opsForList().range(key, Constants.ZERO, Constants.ONE);
        if (null == redisKeyList || redisKeyList.isEmpty()) {
            throw new ExpiredJwtException(null, null, ErrorConstants.TOKEN_EXPIRED);
        }
        userDetail.setClient(client);
        if (Objects.nonNull(client) && (Constants.CLIENT_ADMIN.equals(client) || Constants.CLIENT_CFR.equals(client))) {
            userDetail.setCookie(cookie);
        }
        redisTemplate.expire(key, Constants.AUTH_TOKEN_EXPIRY_MINUTES, TimeUnit.MINUTES);
        return new ContextsDTO(userDetail, tenants);
    }

    /**
     * <p>
     * Decrypt given jwe token using private key.
     * </p>
     */
    @PostConstruct
    private void tokenDecrypt() {
        try {
            Resource resource = new ClassPathResource(privateKey);
            byte[] bdata = FileCopyUtils.copyToByteArray(resource.getInputStream());
            PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(bdata);
            KeyFactory kf = KeyFactory.getInstance(Constants.RSA);
            this.privateRsaKey = (RSAPrivateKey) kf.generatePrivate(privateKeySpec);
        } catch (Exception exception) {
            Logger.logError(ErrorConstants.EXCEPTION_DURING_TOKEN_UTIL, exception);
        }

    }
}
