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
import com.mdtlabs.coreplatform.authservice.service.MigrationImpersonationService;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;

/**
 * <p>
 * The AuthenticationController class is a REST controller that handles requests related to Authentication and Authorization.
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

    @Autowired
    private MigrationImpersonationService migrationImpersonationService;

    /**
     * <p>
     * Authenticates a user by validating their token.
     * This method takes an authorization token and a client name as parameters.
     * It calls the validateAspect method of the AuthenticationValidation service with the token and client name.
     * The validateAspect method validates the token and returns a ContextsDTO object.
     * This object contains the context information of the authenticated user.
     * </p>
     *
     * @param token  The authorization token of the user.
     * @param client The name of the client application.
     * @return A ContextsDTO object containing the context information of the authenticated user.
     * @throws JsonProcessingException If a JSON processing error occurs.
     * @throws ParseException          If a parsing error occurs.
     * 
     */
    @PostMapping("/authenticate")
    public ContextsDTO authenticateToken(@RequestHeader("Authorization") String token,
            @RequestHeader(value = "client", required = false) String client,
            @RequestHeader(value = "auth-cookie", required = false) String cookie)
            throws JsonProcessingException, ParseException {
        return authenticationValidation.validateAspect(token, client, cookie);
    }

    /**
     * <p>
     * Deletes a user's token.
     * This method takes an authorization token, a client name, a username, and a user ID as parameters.
     * It first calls the validateAspect method of the AuthenticationValidation service with the token and client name to authenticate the user.
     * If the user is authenticated, it calls the deleteUserTokenByUserName method of the UserTokenService to delete the user's token.
     * </p>
     *
     * @param token    The authorization token of the user.
     * @param client   The name of the client application.
     * @param username The username of the user.
     * @param userId   The ID of the user.
     * @throws JsonProcessingException If a JSON processing error occurs.
     * @throws ParseException          If a parsing error occurs.
     */
    @PostMapping("/remove-token/{username}/{userId}")
    public void deleteToken(@RequestHeader("Authorization") String token, @RequestHeader(value = "auth-cookie", required = false) String cookie, @RequestHeader("client") String client, @PathVariable("username") String username, @PathVariable("userId") Long userId) throws JsonProcessingException, ParseException {
        authenticationValidation.validateAspect(token, client, cookie);
        userTokenService.deleteUserTokenByUserName(username, userId);
    }

    /**
     * <p>
     * Deletes tokens for multiple users.
     * This method takes an authorization token, a client name, and a map of user IDs and usernames as parameters.
     * It first calls the validateAspect method of the AuthenticationValidation service with the token and client name to authenticate the user.
     * If the user is authenticated, it calls the deleteUsersToken method of the UserTokenService to delete the tokens for the users specified in the map.
     * </p>
     *
     * @param token         The authorization token of the user.
     * @param client        The name of the client application.
     * @param usernameIdMap A map of user IDs and usernames for which to delete tokens.
     * @throws JsonProcessingException If a JSON processing error occurs.
     * @throws ParseException          If a parsing error occurs.
     */
    @PostMapping("/users-remove-token")
    public void deleteUsersToken(@RequestHeader("Authorization") String token, @RequestHeader(value = "auth-cookie", required = false) String cookie, @RequestHeader("client") String client, @RequestBody Map<Long, String> usernameIdMap) throws JsonProcessingException, ParseException {
        authenticationValidation.validateAspect(token, client, cookie);
        userTokenService.deleteUsersToken(usernameIdMap);
    }

    /**
     * <p>
     * Mints a session assertion for a historical, possibly inactive user, for migration/ETL use
     * only (UHIS-2542). The caller's own bearer token is validated exactly like {@code /authenticate};
     * the caller is then additionally required to be a {@code JOB_USER} holding
     * {@code ROLE_MIGRATION_IMPERSONATOR} before an assertion is minted for the target user id -
     * {@code /session}'s own {@code is_active} gate is untouched by this path.
     * </p>
     *
     * @param token        the calling JOB_USER's own authorization token.
     * @param client       the name of the client application.
     * @param cookie       the calling JOB_USER's own auth cookie, if any.
     * @param targetUserId the id of the (possibly inactive) user to mint an assertion for.
     * @return a {@link ContextsDTO} carrying the target user's context and the minted assertion.
     * @throws JsonProcessingException If a JSON processing error occurs.
     * @throws ParseException          If a parsing error occurs.
     */
    @PostMapping("/migration-assertion/{targetUserId}")
    public ContextsDTO mintMigrationAssertion(@RequestHeader("Authorization") String token,
            @RequestHeader(value = "client", required = false) String client,
            @RequestHeader(value = "auth-cookie", required = false) String cookie,
            @PathVariable("targetUserId") Long targetUserId)
            throws JsonProcessingException, ParseException {
        ContextsDTO callerContext = authenticationValidation.validateAspect(token, client, cookie);
        return migrationImpersonationService.mintAssertionForUser(callerContext.getUserDetail(), targetUserId);
    }

}
