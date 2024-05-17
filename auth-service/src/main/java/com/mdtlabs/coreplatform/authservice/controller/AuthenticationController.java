package com.mdtlabs.coreplatform.authservice.controller;

import java.text.ParseException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mdtlabs.coreplatform.authservice.authenticationserver.AuthenticationValidation;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;

/**
 * <p>
 * The AuthenticationController class is a REST controller that handles requests related to Aun.
 * </p>
 *
 * @author Karthick M
 */
@RestController
@RequestMapping
public class AuthenticationController {

    @Autowired
    private AuthenticationValidation authenticationValidation;

    @Autowired
    private UserTokenService userTokenService;
    
    /**
     * Authentcates a User by validating token.
     * 
     * @param token JWE token
     * @param client String 
     * @return ContextsDTO
     * @throws JsonProcessingException
     * @throws ParseException
     */
    @PostMapping("/authenticate")
    public ContextsDTO authenticateToken(@RequestHeader("Authorization") String token, @RequestHeader("client") String client) throws JsonProcessingException, ParseException {
        return authenticationValidation.validateAspect(token, client);
    }

    /**
     * Removes the token.
     * 
     * @param token JWE token
     * @param client String 
     * @param username String
     * @param userId Long
     * @throws JsonProcessingException
     * @throws ParseException
     */
    @PostMapping("/remove-token/{username}/{userId}")
    public void deleteToken(@RequestHeader("Authorization") @RequestBody String token, @RequestHeader("client") String client, @PathVariable("username") String username, @PathVariable("userId") Long userId)  throws JsonProcessingException, ParseException {
        authenticationValidation.validateAspect(token, client);
        userTokenService.deleteUserTokenByUserName(username, userId);
    }

    /**
     * Removes the token.
     * 
     * @param token JWE token
     * @param client String 
     * @param username String
     * @param userId Long
     * @throws JsonProcessingException
     * @throws ParseException
     */
    @PostMapping("/users-remove-token")
    public void deleteUsersToken(@RequestHeader("Authorization") @RequestBody String token, @RequestHeader("client") String client, @RequestBody Map<Long, String> usernameIdMap)  throws JsonProcessingException, ParseException {
        authenticationValidation.validateAspect(token, client);
        userTokenService.deleteUsersToken(usernameIdMap);
    }


}
