package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.io.IOException;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.LinkedHashSet;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.Cookie;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingException;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingService;
import jakarta.servlet.ServletException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;

import com.mdtlabs.coreplatform.authservice.AuthServiceConstants;
import com.mdtlabs.coreplatform.authservice.ErrorConstants;
import com.mdtlabs.coreplatform.authservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.authservice.service.PersistentSessionService;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.authservice.repository.UserRepository;
import com.mdtlabs.coreplatform.authservice.repository.UserResyncRequestRepository;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResyncDetailsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserResyncRequest;
import com.mdtlabs.coreplatform.commonservice.common.security.InternalAssertionService;
import com.mdtlabs.coreplatform.commonservice.common.util.DateUtil;


import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.crypto.RSAEncrypter;
import com.nimbusds.jwt.EncryptedJWT;
import com.nimbusds.jwt.JWTClaimsSet;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * <p>
 * <tt>AuthenticationSuccess</tt> Sent to successful authentication.
 * </p>
 *
 * @author Karthick Murugesan
 * @since Jan 11, 2024
 */
public class AuthenticationSuccess extends SimpleUrlAuthenticationSuccessHandler {

    /** Optional form field on POST /session. */
    public static final String REMEMBER_ME_PARAMETER = "rememberMe";

    /** Request attribute set by /refresh with the {@link PersistentSessionService.RotatedSession} just issued. */
    public static final String REFRESHED_SESSION_ATTRIBUTE = "persistentSession.rotated";

    private RSAPublicKey publicRsaKey;

    @Value("${app.public-key-path}")
    private String publicKeyPath;

    @Value("${app.auth-token-time-limit-in-minutes}")
    private Long authTokenLimit;

    @Value("${app.domain-name:}")
    private String domainName;

    @Value("${app.environment:}")
    private String environment;
    
    @Autowired
    private UserTokenService userTokenService;

    @Autowired
    private PersistentSessionService persistentSessionService;

    @Autowired
    private PersistentSessionCookies persistentSessionCookies;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserResyncRequestRepository userResyncRequestRepository;

    @Autowired
    private RedisTemplate<String, Map<String, List<String>>> redisTemplate;

    @Autowired
    private InternalAssertionService internalAssertionService;

    @Autowired
    private DistrictCodeResolver districtCodeResolver;

    @Autowired
    private DeviceBindingService deviceBindingService;

    /**
     * <p>
     * This method is used to initialize a public RSA key from the configured key file path.
     * </p>
     */
    @PostConstruct
    public void init() {
        try {
            this.publicRsaKey = RsaKeyFileLoader.loadPublicKey(publicKeyPath);
        } catch (Exception e) {
            Logger.logError(ErrorConstants.EXCEPTION_TOKEN_UTILS, e);
        }
    }

    /**
     * <p>
     * This method is used to handle successful authentication and returns user information in JSON format.
     * </p>
     *
     * @param request        {@link HttpServletRequest} An object representing the HTTP request made by the client is given
     * @param response       {@link HttpServletResponse} The HttpServletResponse object that is used to send the response back to the
     *                       client after successful authentication is given
     * @param authentication {@link Authentication} The authentication object represents the user's authentication information is given
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) {
        if (!response.isCommitted()) {
            response.setStatus(HttpStatus.OK.value());
            response.setContentType(Constants.CONTENT_TEXT_TYPE);
            response.setHeader(Constants.CACHE_HEADER_NAME, Constants.CACHE_HEADER_VALUE);
            response.setHeader(Constants.ACCESS_CONTROL_EXPOSE_HEADERS, Constants.AUTHORIZATION);
            try {
                UserContextDTO user = getLoggedInUser();
                if (user != null) {
                    applyResyncDetails(user);
                    String client = request.getHeader(Constants.HEADER_CLIENT);
                    user.setClient(client);
                    validateApplication(client, user);
                    user = assignUserRoleByClient(client, user);
                    PendingDeviceBind pendingBind = (PendingDeviceBind) request.getAttribute(PendingDeviceBind.REQUEST_ATTRIBUTE);
                    boolean newlyBound;
                    try {
                        newlyBound = bindDevice(pendingBind);
                    } catch (DeviceBindingException exception) {
                        new AuthenticationFailure().onAuthenticationFailure(request, response, exception);
                        clearAuthenticationAttributes(request);
                        return;
                    }
                    try {
                        user.setCurrentDate(new Date().getTime());
                        ObjectWriter objectWriter = new ObjectMapper().writer().withDefaultPrettyPrinter();
                        String json = objectWriter.writeValueAsString(user);
                        response.getWriter().write(json);
                        responseHeaderUser(request, response, user, client, request.getHeader(Constants.APP_VERSION));
                    } catch (IOException | RuntimeException exception) {
                        // Token/session creation failed (e.g. Redis down): no session was issued, so do not
                        // leave this phone bound to a user who never got in.
                        if (newlyBound) {
                            deviceBindingService.releaseBinding(pendingBind.userId(), pendingBind.username());
                        }
                        throw exception;
                    }
                } else {
                    response.getWriter().write(ErrorConstants.INVALID_USER_ERROR);
                }
            } catch (IOException | ServletException e) {
                Logger.logError(ErrorConstants.LOGIN_ERROR + e);
            }

        }
        clearAuthenticationAttributes(request);
    }

    /**
     * Commits the device binding that {@link AuthenticationProvider} validated. Runs after the role for the
     * client was resolved, so a login rejected for its role never binds the device (UHIS-3229).
     *
     * @return true only if this call created the binding row
     * @throws DeviceBindingException if the device can no longer be bound (e.g. another user took it meanwhile)
     */
    private boolean bindDevice(PendingDeviceBind pendingBind) {
        return null != pendingBind
                && deviceBindingService.bind(pendingBind.userId(), pendingBind.username(), pendingBind.deviceId());
    }

    /**
     * <p>
     * Copies the user's active remote resync request (UHIS-3301) onto the login context. The same
     * object is written as the login JSON and, in {@code responseHeaderUser}, as the JWT USER_DATA
     * claim, so the app reads {@code resyncDetails} from the response and every service sees the
     * frozen flag in its request user context. Left null when the user has never had a reset.
     * </p>
     */
    private void applyResyncDetails(UserContextDTO user) {
        UserResyncRequest resyncRequest = userResyncRequestRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(user.getId());
        if (Objects.nonNull(resyncRequest)) {
            ResyncDetailsDTO resyncDetails = new ResyncDetailsDTO();
            resyncDetails.setToken(resyncRequest.getResyncToken());
            resyncDetails.setScope(resyncRequest.getResyncScope());
            // Freeze is an SK-only control: a frozen row on any other role must never hold that user.
            resyncDetails.setFrozen(resyncRequest.isFrozen() && isShasthyaKormi(user));
            user.setResyncDetails(resyncDetails);
        }
    }

    private boolean isShasthyaKormi(UserContextDTO user) {
        return Objects.nonNull(user.getRoles()) && user.getRoles().stream()
                .anyMatch(role -> Objects.nonNull(role) && Constants.ROLE_SHASTIYA_KORMI.equalsIgnoreCase(role.getName()));
    }

    /**
     * <p>
     * Assigns roles to a user based on the client application.
     * This method takes a client application name and a user object.
     * It retrieves the roles associated with the client application and checks if the user has any of these roles.
     * If the user has at least one role associated with the client application, these roles are assigned to the user.
     * If the user does not have any role associated with the client application, a BadCredentialsException is thrown.
     * </p>
     *
     * @param client The name of the client application.
     * @param user   The user to assign roles to.
     * @return The user with assigned roles.
     * @throws BadCredentialsException If the user does not have any role associated with the client application.
     */
    private UserContextDTO assignUserRoleByClient(String client, UserContextDTO user) {
        if (StringUtils.isBlank(client)) {
            throw new BadCredentialsException(ErrorConstants.ERROR_USER_DOESNT_ROLE);
        }
        Map<String, List<String>> applicationRoles = initiateRolesMap();
        boolean isExist = false;
        List<RoleDTO> userRoles = user.getRoles().stream().sorted(Comparator.comparing(RoleDTO::getLevel, Comparator.nullsFirst(Long::compareTo))).toList();
        LinkedHashSet<Role> roles = new LinkedHashSet<>();
        List<String> clients = Constants.CLIENT_WEB.equals(client) ? Constants.WEB_CLIENTS
                : (Constants.CLIENT_JOB.equals(client) ? Constants.JOB_CLIENTS : Constants.MOB_CLIENTS);
        for (RoleDTO userRole : userRoles) {
            for (String userClient : clients) {
                if (Objects.nonNull(applicationRoles.get(userClient)) &&
                        applicationRoles.get(userClient).contains(userRole.getName())) {
                    isExist = true;
                    Role role = new Role(userRole.getId(), userRole.getName(), userRole.getLevel(),
                            userRole.getSuiteAccessName(), userRole.getAppTypes());
                    role.setGeoScopeLevel(userRole.getGeoScopeLevel());
                    role.setChiefdomScoped(userRole.isChiefdomScoped());
                    role.setNonCommunity(userRole.isNonCommunity());
                    role.setTelecounselor(userRole.isTelecounselor());
                    role.setTeleSupport(userRole.isTeleSupport());
                    role.setHierarchyVisibilityScoped(userRole.isHierarchyVisibilityScoped());
                    roles.add(role);
                }
            }
        }
        user.setRoles(roles.stream().toList());
        if (!isExist) {
            throw new BadCredentialsException(ErrorConstants.ERROR_USER_DOESNT_ROLE);
        }
        return user;
    }

    /**
     * <p>
     * This method is used to set the response headers for a user's authentication token and tenant ID.
     * </p>
     *
     * @param request  {@link HttpServletRequest} The login or refresh request; carries the Remember me choice
     * @param response {@link HttpServletResponse} The HttpServletResponse object that represents the response to be sent back to
     *                 the client. It contains information such as the response status code, headers, and body is given
     * @param user     {@link UserContextDTO} An object of type AuthUserDTO which contains information about the authenticated
     *                 user is given
     * @param client   {@link String} The "client" parameter is a String that represents the client application that is
     *                 making the request to the server. It is used to create a user token for the client is given
     * @param appVersion    {@link String} The "appVersion" parameter is a String that represents the application version
     */
    private void responseHeaderUser(HttpServletRequest request, HttpServletResponse response, UserContextDTO user, String client, String appVersion) {
        // UHIS-3956: keep the token (and so the web AuthCookie) under the browser's 4096-byte cookie limit.
        Map<String, Object> userInfo = TokenUserData.of(user);
        String authToken = null;
        try {
            authToken = authTokenCreation(user, userInfo);
            createUserToken(authToken, client, appVersion);
            if (null == request.getAttribute(REFRESHED_SESSION_ATTRIBUTE)) {
                // A silent refresh presents no credentials, so it is not a "login" for last_logged_in purposes.
                User existingUser = userRepository.getUserByUsername(user.getUsername(), true);
                existingUser.setLastLoggedIn(DateUtil.formatDate(new Date()));
                userRepository.save(existingUser);
            }
            response.setHeader(Constants.HEADER_TENANT_ID, String.valueOf(user.getTenantId()));
            // Must be non-null before minting: AuthenticationFilter.setAuthenticationInSecurityContext
            // only populates Spring Security's SecurityContext when the verified assertion's
            // UserContextDTO has a non-null authorization - the same field AuthenticationValidation
            // .validateAspect already sets before its own mint call. Without it, the fast path
            // "succeeds" in our own filter but the request is then rejected downstream by Spring
            // Security's own AuthorizationFilter, which never saw an authenticated SecurityContext.
            // A placeholder (not the real authToken) is used deliberately: this assertion's claims
            // are signed but not encrypted, so embedding the live bearer token here would leak it to
            // every downstream hop and any header-capturing log/APM span for the assertion's TTL -
            // and nothing after this point in this method needs user.getAuthorization() to be real.
            user.setAuthorization(AuthServiceConstants.INTERNAL_ASSERTION_AUTH_PLACEHOLDER);
            String internalAssertion = mintInternalAssertion(user);
            if (StringUtils.isNotBlank(internalAssertion)) {
                response.setHeader(Constants.HEADER_INTERNAL_ASSERTION, internalAssertion);
            }
            if (Constants.CLIENT_WEB.equals(client)) {
                PersistentSessionService.RotatedSession rotated =
                        (PersistentSessionService.RotatedSession) request.getAttribute(REFRESHED_SESSION_ATTRIBUTE);
                boolean remember = persistentSessionService.isEnabled()
                        && (null != rotated || Boolean.parseBoolean(request.getParameter(REMEMBER_ME_PARAMETER)));
                // With Remember me off the AuthCookie is a true session cookie (no max-age) so it does not
                // outlive the browser session. The server-side token TTL is unchanged either way.
                boolean sessionCookie = persistentSessionService.isEnabled() && !remember;
                String sameSite = Constants.DEV_ENVIRONMENT.equals(environment)
                        ? Cookie.SameSite.NONE.attributeValue() : Cookie.SameSite.STRICT.attributeValue();
                ResponseCookie.ResponseCookieBuilder cookieBuilder = ResponseCookie.from(Constants.AUTH_COOKIE_NAME,
                                Base64.getEncoder().encodeToString(authToken.getBytes()))
                        .sameSite(sameSite)
                        .domain(domainName)
                        .httpOnly(Boolean.TRUE).secure(Boolean.TRUE)
                        .path(Constants.FORWARD_SLASH);
                if (!sessionCookie) {
                    cookieBuilder.maxAge(Duration.ofMinutes(authTokenLimit));
                }
                response.addHeader(HttpHeaders.SET_COOKIE, cookieBuilder.build().toString());
                if (persistentSessionService.isEnabled()) {
                    // Tell the common-service filter whether to keep re-issuing the AuthCookie as a session cookie.
                    response.addHeader(HttpHeaders.SET_COOKIE, (sessionCookie
                            ? persistentSessionCookies.sessionMarker()
                            : persistentSessionCookies.clearSessionMarker()).toString());
                }
                if (remember) {
                    addRememberMeCookie(request, response, user, client, rotated);
                }
            } else {
                response.setHeader(Constants.AUTHORIZATION, authToken);
            }
        } catch (JOSEException exception) {
            Logger.logError(ErrorConstants.ERROR_JWE_TOKEN, exception);
        }
    }

    /**
     * <p>
     * Mints the {@code X-Internal-Assertion} standing in for {@code user}, from the very same
     * in-memory {@link UserContextDTO} this login just used to build {@code authToken} - so a
     * JOB_USER caller (see offline-service's {@code getJobUserHeaders}) can pick up a ready-to-use
     * assertion straight off the login response instead of immediately re-validating the freshly
     * issued token against auth-service just to obtain one. A minting failure must never break
     * login: a null return just means this login's first assertion gets minted on the next hop's
     * legacy validation path instead, exactly as before this response header existed.
     * </p>
     */
    private String mintInternalAssertion(UserContextDTO user) {
        try {
            return internalAssertionService.mint(user);
        } catch (Exception exception) {
            Logger.logError("Failed to mint internal assertion", exception);
            return null;
        }
    }

    /**
     * <p>
     * This method is used to create an encrypted JWT authentication token with user and organization
     * information.
     * </p>
     *
     * @param user     {@link UserContextDTO} The user parameter is an instance of the AuthUserDTO class, which contains
     *                 information about the authenticated user, such as their ID and the organizations they belong to
     *                 is given
     * @param userInfo {@link Map<String, Object>} The userInfo parameter is a Map object that contains additional information
     *                 about the user, such as their name, email, and other relevant details is given
     * @return {@link String} The method returns a string that represents an encrypted JWT (JSON Web Token) is given
     */
    /**
     * Sets the RememberMe cookie: the rotated replacement when this is a refresh, otherwise a new session
     * family. Failure here must never fail the login itself - the user simply isn't remembered.
     */
    private void addRememberMeCookie(HttpServletRequest request, HttpServletResponse response, UserContextDTO user,
                                     String client, PersistentSessionService.RotatedSession rotated) {
        try {
            String token;
            long maxAgeSeconds;
            if (null != rotated) {
                token = rotated.token();
                maxAgeSeconds = (rotated.expiresAt().getTime() - System.currentTimeMillis()) / 1000;
            } else {
                PersistentSessionService.IssuedSession issued = persistentSessionService.issue(user.getId(), client,
                        request.getHeader(HttpHeaders.USER_AGENT), clientIp(request));
                token = issued.token();
                maxAgeSeconds = persistentSessionService.getLifetimeSeconds();
            }
            response.addHeader(HttpHeaders.SET_COOKIE, persistentSessionCookies.issue(token, maxAgeSeconds).toString());
        } catch (RuntimeException exception) {
            Logger.logError("[addRememberMeCookie] Could not create persistent session for userId=" + user.getId(), exception);
        }
    }

    public static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return StringUtils.isNotBlank(forwarded) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }

    private String authTokenCreation(UserContextDTO user, Map<String, Object> userInfo) throws JOSEException {
        List<Long> tenantIds = new ArrayList<>();
        if (!user.getOrganizationIds().isEmpty()) {
            tenantIds = user.getOrganizationIds().stream().toList();
        }
        JWTClaimsSet.Builder claimsSet = new JWTClaimsSet.Builder();
        claimsSet.issuer(Constants.TOKEN_ISSUER);
        claimsSet.subject(Constants.AUTH_TOKEN_SUBJECT);
        claimsSet.claim(Constants.USER_DATA, userInfo);
        claimsSet.claim(Constants.TENANT_IDS_CLAIM, tenantIds);
        claimsSet.claim(Constants.APPLICATION_TYPE, Constants.WEB);
        claimsSet.expirationTime(
                Date.from(ZonedDateTime.now().plusMinutes(authTokenLimit).toInstant()));
        claimsSet.notBeforeTime(new Date());
        claimsSet.jwtID(UUID.randomUUID().toString());
        JWEHeader header = new JWEHeader(JWEAlgorithm.RSA_OAEP_256, EncryptionMethod.A128GCM);
        EncryptedJWT jwt = new EncryptedJWT(header, claimsSet.build());
        RSAEncrypter encrypter = new RSAEncrypter(this.publicRsaKey);
        jwt.encrypt(encrypter);
        return Constants.BEARER.concat(jwt.serialize());
    }

    /**
     * <p>
     * This method is used to create a user token by saving the JWT token, username, client, and user ID in the
     * userTokenService if the user is logged in.
     * </p>
     *
     * @param jwtToken {@link String} The JWT token that needs to be saved for the user is given
     * @param client   {@link String} The "client" parameter in this method refers to the client application that is
     *                 requesting the creation of a user token is given
     */
    private void createUserToken(String jwtToken, String client, String appVersion) {
        UserContextDTO user = getLoggedInUser();
        if (user != null) {
            userTokenService.saveUserToken(jwtToken.substring(Constants.BEARER.length(), jwtToken.length()), user.getUsername(), client, user.getId(), appVersion);
        }
    }

    /**
     * <p>
     * This method is used to retrieve the currently logged in user's information and maps it to an AuthUserDTO
     * object.
     * </p>
     *
     * @return {@link UserContextDTO} The method is returning an instance of the class, which represents the
     * currently logged in user is given
     */
    private UserContextDTO getLoggedInUser() {
        if (null == SecurityContextHolder.getContext() || null == SecurityContextHolder.getContext().getAuthentication()
                || null == SecurityContextHolder.getContext().getAuthentication().getPrincipal()) {
            return null;
        }
        if (SecurityContextHolder.getContext().getAuthentication().getPrincipal().equals(Constants.ANONYMOUS_USER)) {
            return null;
        }
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        UserContextDTO userContextDTO;
        userContextDTO = new ModelMapper().map(SecurityContextHolder.getContext().getAuthentication().getPrincipal(),
                UserContextDTO.class);
        User user = (User) principal;
        userContextDTO.setOrganizationIds(Objects.nonNull(user.getOrganizations()) ? user.getOrganizations().stream().map(BaseEntity::getId).collect(
                Collectors.toSet()) : new HashSet<>());
        userContextDTO.setIsSuperUser(user.getRoles().stream().anyMatch(role -> role.getName().equalsIgnoreCase(Constants.ROLE_SUPER_USER)));
        userContextDTO.setIsJobUser(user.getRoles().stream().anyMatch(role -> role.getName().equalsIgnoreCase(Constants.ROLE_JOB_USER)));
        userContextDTO.setDistrictCode(districtCodeResolver.resolve(user));
        return userContextDTO;
    }

    /**
     * <p>
     * Initializes the roles map from Redis.
     * This method retrieves a list of role maps from Redis using the predefined key.
     * If the retrieved list is null or empty, it calls the loadRedisData method to load the data into Redis.
     * It then returns the first map from the updated list.
     * </p>
     *
     * @return A map of roles retrieved from Redis.
     */
    private Map<String, List<String>> initiateRolesMap() {
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        try {
            roleListRedis = redisTemplate.opsForList()
                    .range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE);

        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
        if (!Objects.isNull(roleListRedis) && roleListRedis.isEmpty()) {
            roleListRedis = loadRedisData(roleListRedis);
        }
        if (roleListRedis != null && !roleListRedis.isEmpty()) {
            return roleListRedis.get(Constants.ZERO);
        } else {
            return new HashMap<>();
        }
    }

    /**
     * <p>
     * Validates the client application against the user's suite access.
     * This method takes a client application name and a user object.
     * It checks if the user has access to the client application by comparing the client name with the user's suite access.
     * If the user does not have access to the client application, a BadCredentialsException is thrown.
     * </p>
     *
     * @param client The name of the client application.
     * @param user   The user to validate the application for.
     * @throws BadCredentialsException If the user does not have access to the client application.
     */
    private void validateApplication(String client, UserContextDTO user) {
        List<String> clients = Constants.CLIENT_WEB.equals(client) ? Constants.WEB_CLIENTS
                : (Constants.CLIENT_JOB.equals(client) ? Constants.JOB_CLIENTS : Constants.MOB_CLIENTS);
        if (!user.getSuiteAccess().stream().anyMatch(clients::contains)) {
            throw new BadCredentialsException(ErrorConstants.INVALID_CLIENT);
        }
    }

    /**
     * <p>
     * Loads role data into Redis.
     * This method takes a list of role maps and clears it.
     * It then retrieves a list of active roles from the role repository.
     * For each role, it checks if the role's suite access name exists in the application roles map.
     * If it does not exist, it adds a new entry to the map with the suite access name as the key and an empty list as the value.
     * It then adds the role name to the list associated with the suite access name in the application roles map.
     * The application roles map is then pushed to Redis using the predefined key.
     * The method retrieves the list of role maps from Redis again and assigns it to the role list.
     * If an exception occurs during this process, it is logged.
     * The method returns the updated list of role maps.
     * </p>
     *
     * @param roleListRedis A list of role maps to load into Redis.
     * @return The updated list of role maps retrieved from Redis.
     */
    private List<Map<String, List<String>>> loadRedisData(List<Map<String, List<String>>> roleListRedis) {
        try {
            Map<String, List<String>> applicationRoles = new HashMap<>();
            roleListRedis.clear();
            List<Role> roles = roleRepository.getActiveRoles();
            roles.forEach(role -> {
                if (!applicationRoles.containsKey(role.getSuiteAccessName())) {
                    applicationRoles.put(role.getSuiteAccessName(), new ArrayList<>());
                }
                applicationRoles.get(role.getSuiteAccessName()).add(role.getName());
            });
            redisTemplate.opsForList().leftPush(Constants.ROLE_REDIS_KEY, applicationRoles);
            redisTemplate.expire(Constants.ROLE_REDIS_KEY, Constants.ONE, TimeUnit.HOURS);
            roleListRedis = redisTemplate.opsForList()
                    .range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE);
        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
        return roleListRedis;
    }


}
