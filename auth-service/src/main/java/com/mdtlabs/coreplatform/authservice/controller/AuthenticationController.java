package com.mdtlabs.coreplatform.authservice.controller;

import java.text.ParseException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mdtlabs.coreplatform.authservice.authenticationserver.AuthenticationSuccess;
import com.mdtlabs.coreplatform.authservice.authenticationserver.AuthenticationValidation;
import com.mdtlabs.coreplatform.authservice.authenticationserver.PersistentSessionCookies;
import com.mdtlabs.coreplatform.authservice.exception.InvalidPersistentSessionException;
import com.mdtlabs.coreplatform.authservice.repository.UserRepository;
import com.mdtlabs.coreplatform.authservice.service.PersistentSessionService;
import com.mdtlabs.coreplatform.authservice.service.MigrationImpersonationService;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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

    @Autowired
    private PersistentSessionService persistentSessionService;

    @Autowired
    private PersistentSessionCookies persistentSessionCookies;

    @Autowired
    private AuthenticationSuccess authenticationSuccess;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.allowed-origins:*}")
    private String allowedOrigins;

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


    /**
     * <p>
     * Exchanges the RememberMe cookie for a fresh session (UHIS-2851). Open URI: the caller has no
     * AuthCookie yet. On success the response is identical to POST /session (user context body,
     * tenant and assertion headers, new AuthCookie) plus a rotated RememberMe cookie.
     * </p>
     * <ul>
     *   <li>200 - session issued</li>
     *   <li>401 - no/invalid/expired/revoked token, or user no longer allowed to sign in; the cookie is cleared</li>
     *   <li>409 - the token was rotated a moment ago by another request; retry with the cookie the browser now holds</li>
     *   <li>403 - not a web client call, or Origin not allowed</li>
     * </ul>
     */
    @PostMapping("/refresh")
    public void refresh(HttpServletRequest request, HttpServletResponse response) {
        if (!persistentSessionService.isEnabled()
                || !Constants.CLIENT_WEB.equals(request.getHeader(Constants.HEADER_CLIENT))
                || !isOriginAllowed(request.getHeader(HttpHeaders.ORIGIN))) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return;
        }
        String rawToken = persistentSessionCookies.read(request).orElse(null);
        if (null == rawToken) {
            reject(response, HttpStatus.UNAUTHORIZED, false);
            return;
        }
        PersistentSessionService.RotatedSession rotated;
        try {
            rotated = persistentSessionService.rotate(rawToken, request.getHeader(HttpHeaders.USER_AGENT),
                    AuthenticationSuccess.clientIp(request));
        } catch (InvalidPersistentSessionException exception) {
            Logger.logInfo("[refresh] rejected: " + exception.getMessage());
            reject(response, exception.isConcurrentRotation() ? HttpStatus.CONFLICT : HttpStatus.UNAUTHORIZED,
                    !exception.isConcurrentRotation());
            return;
        } catch (DataAccessException exception) {
            // e.g. auth-service started before the user-service Flyway migration created persistent_session
            Logger.logError("[refresh] persistent session store unavailable", exception);
            reject(response, HttpStatus.SERVICE_UNAVAILABLE, false);
            return;
        }
        SecurityContext previous = SecurityContextHolder.getContext();
        try {
            User user = userRepository.findById(rotated.userId()).orElse(null);
            if (null == user || !user.isEnabled() || user.isDeleted() || Boolean.TRUE.equals(user.getIsBlocked())) {
                persistentSessionService.revokeAllForUsers(java.util.List.of(rotated.userId()));
                reject(response, HttpStatus.UNAUTHORIZED, true);
                return;
            }
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
            SecurityContextHolder.setContext(context);
            request.setAttribute(AuthenticationSuccess.REFRESHED_SESSION_ATTRIBUTE, rotated);
            authenticationSuccess.onAuthenticationSuccess(request, response, context.getAuthentication());
        } catch (BadCredentialsException | AuthenticationServiceException exception) {
            // e.g. the user lost every role usable from this client since the session was issued
            persistentSessionService.revokeAllForUsers(java.util.List.of(rotated.userId()));
            reject(response, HttpStatus.UNAUTHORIZED, true);
        } catch (RuntimeException exception) {
            // The new token never reached the browser: put the old one back so a retry still works.
            Logger.logError("[refresh] failed after rotation, rolling back", exception);
            persistentSessionService.rollbackRotation(rotated);
            reject(response, HttpStatus.INTERNAL_SERVER_ERROR, false);
        } finally {
            SecurityContextHolder.setContext(previous);
        }
    }

    private void reject(HttpServletResponse response, HttpStatus status, boolean clearCookie) {
        response.setStatus(status.value());
        if (clearCookie) {
            response.addHeader(HttpHeaders.SET_COOKIE, persistentSessionCookies.clear().toString());
        }
    }

    /**
     * CSRF guard for the cookie-authenticated refresh call: when an Origin is sent it must be one we serve.
     * A wildcard ALLOWED_ORIGINS cannot be verified, so it falls back to the client header + SameSite alone.
     */
    private boolean isOriginAllowed(String origin) {
        if (null == origin || origin.isBlank()) {
            return true;
        }
        for (String allowed : allowedOrigins.split(Constants.COMMA)) {
            String candidate = allowed.trim();
            if ("*".equals(candidate) || candidate.equalsIgnoreCase(origin)) {
                return true;
            }
        }
        return false;
    }

}
