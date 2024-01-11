package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.io.IOException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.ParseException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.util.FileCopyUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.ErrorConstants;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.commonservice.common.service.UserTokenService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jwt.EncryptedJWT;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


/**
 * <p>
 * <tt>LogoutSuccess</tt> to handle successful logout.
 * </p>
 *
 * @since 16 Oct 2020
 * @author Vigneshkumar
 *
 */
public class LogoutSuccess implements LogoutSuccessHandler {
    
    private RSAPrivateKey privateRsaKey = null;
    
    @Value("${app.private-key}")
    private String privateKey;

    @Autowired
    private UserTokenService userTokenService;

    /**
	 * This method logout the requested user and delete the tokens.
	 *
	 */
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.isBlank(token)) {
            throw new DataNotFoundException();
        }

        UserDTO userDetail = null;
        try {
            userDetail = getUserDetails(token.substring(Constants.BEARER.length(), token.length()));
            String redisKey = new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                    .append(Constants.COLON).append(userDetail.getUsername()).append(Constants.COLON)
                    .append(token.substring(Constants.BEARER.length(), token.length())).toString();

            userTokenService.deleteUserTokenByToken(redisKey, token.substring(Constants.BEARER.length(), token.length()));
        } catch (JsonProcessingException | ParseException e) {
            Logger.logError(e);
        }
    }

    /**
	 * This method logout the requested user and delete the tokens.
	 *
	 */
    private UserDTO getUserDetails(String jwtToken) throws JsonProcessingException, ParseException {
        if (StringUtils.isBlank(jwtToken)) {
            jwtToken = Constants.SPACE;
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
        UserDTO userDetail = null;
        Object rawJson =  jwt.getJWTClaimsSet().getClaim(Constants.USER_DATA);
        ObjectMapper objectMapper = new ObjectMapper();
        userDetail = objectMapper.convertValue(rawJson, UserDTO.class);
        return userDetail;
    }

    /**
     * <p>
     * Decrypt given jwe token using private key.
     * </p>
     */
    private void tokenDecrypt() {
        try {
            Resource resource = new ClassPathResource(privateKey);
            byte[] bdata = FileCopyUtils.copyToByteArray(resource.getInputStream());
            PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(bdata);
            KeyFactory kf = KeyFactory.getInstance(Constants.RSA);
            this.privateRsaKey = (RSAPrivateKey) kf.generatePrivate(privateKeySpec);
        } catch (Exception execption) {
            Logger.logError(ErrorConstants.EXCEPTION_DURING_TOKEN_UTIL, execption);
        }

    }



    

}
