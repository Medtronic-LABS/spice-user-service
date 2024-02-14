package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.io.IOException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.util.FileCopyUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import com.mdtlabs.coreplatform.authservice.ErrorConstants;
import com.mdtlabs.coreplatform.authservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.authservice.repository.UserRepository;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.AuthUserDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.commonservice.common.util.DateUtil;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.AuthOrganizationDTO;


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
 * @since 16 Oct 2020
 * @author Vigneshkumar
 *
 */
public class AuthenticationSuccess extends SimpleUrlAuthenticationSuccessHandler {

    private RSAPublicKey publicRsaKey;

    @Value("${app.public-key}")
    private String publicKey;

    @Autowired
    private UserTokenService userTokenService;

    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RedisTemplate<String, Map<String, List<String>>> redisTemplate;
    
    /**
     * This method is generates and configures the public key.
     * 
     */
    @PostConstruct
    public void init() {
        try {
            Resource resource = new ClassPathResource(publicKey);
            byte[] bdata = FileCopyUtils.copyToByteArray(resource.getInputStream());
            X509EncodedKeySpec spec = new X509EncodedKeySpec(bdata);
            KeyFactory kf = KeyFactory.getInstance(Constants.RSA);
            this.publicRsaKey = (RSAPublicKey) kf.generatePublic(spec);
        } catch (Exception e) {
            Logger.logError(ErrorConstants.EXCEPTION_TOKEN_UTILS, e);
        }
    }

    /**
     * Response creation in case the authentication is success.
     *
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
                AuthUserDTO user = getLoggedInUser();
                if (user != null) {
                    String client = request.getHeader(Constants.HEADER_CLIENT);
                    user.setClient(client);
                    validateApplication(client, user);
                    user = assignUserRoleByClient(client, user);
                    user.setCurrentDate(new Date().getTime());
                    ObjectWriter objectWriter = new ObjectMapper().writer().withDefaultPrettyPrinter();
                    String json = objectWriter.writeValueAsString(user);
                    response.getWriter().write(json);
                    responseHeaderUser(response, user, client);
                } else {
                    response.getWriter().write(ErrorConstants.INVALID_USER_ERROR);
                }
            } catch (IOException e) {
                Logger.logError(ErrorConstants.LOGIN_ERROR + e);
            }

        }
        clearAuthenticationAttributes(request);
    }

    /**
     * To get the role of logged in user.
     *
     * @return AuthUserDTO - user information
     */
    private AuthUserDTO assignUserRoleByClient(String client, AuthUserDTO user) {
        if (StringUtils.isBlank(client)) {
            throw new BadCredentialsException(ErrorConstants.ERROR_USER_DOESNT_ROLE);
        }
        Map<String, List<String>> applicationRoles = initiateRolesMap();
        boolean isExist = false;
        if (StringUtils.isEmpty(client)) {
            throw new BadCredentialsException(ErrorConstants.INVALID_CLIENT);
        }
        List<RoleDTO> userRoles = user.getRoles().stream().sorted((role2, role1) -> Long.compare(role1.getLevel(), role2.getLevel())).toList();
        Set<Role> roles = new HashSet<>();
        for (RoleDTO userRole: userRoles) {
            if (applicationRoles.get(client).contains(userRole.getName())) {
                isExist = true;
                Role role = new Role(userRole.getId(), userRole.getName(), userRole.getLevel());
                roles.add(role);
            }
        }
        user.setRoles(roles);
        if (!isExist) {
            throw new BadCredentialsException(ErrorConstants.ERROR_USER_DOESNT_ROLE);
        }
        return user;
    }

    /**
     * <p>
     * Assign the role of logged in cfr user.
     * </p>
     *
     * @param roleMap The roleMap contains the roles.
     * @param user The user to assign the role.
     * @return AuthUserDTO - user information
     */
    private AuthUserDTO assignCfrUserRole(Map<String, String> roleMap, AuthUserDTO user) {
        boolean isExist = false;
        Set<Role> roles = new HashSet<>();
        for (RoleDTO roleDto : user.getRoles()) {
            if (null != roleMap.get(roleDto.getName())) {
                isExist = true;
                Role role = new Role(roleDto.getId(), roleDto.getName(), roleDto.getLevel());
                roles.add(role);
            }
        }
        user.setRoles(roles);
        if (!isExist) {
            throw new BadCredentialsException(ErrorConstants.ERROR_USER_DOESNT_ROLE);
        }
        return user;
    }

    /**
     * This method is used to construct response header of the user. To get the role
     * of logged in user.
     *
     * @param response - http servlet reponse is passed
     * @param user     - user information is passed through DTO
     * @param maxRole  - role of the corresponding user being passed
     * @return AuthUserDTO - user information
     */
    private void responseHeaderUser(HttpServletResponse response, AuthUserDTO user, String client) {
        Map<String, Object> userInfo = new ObjectMapper().convertValue(user, Map.class);
        String authToken = null;
        try {
            authToken = authTokenCreation(user, userInfo);
            createUserToken(authToken, client);
            User existingUser = userRepository.getUserByUsername(user.getUsername(), true);
            existingUser.setLastLoggedIn(DateUtil.formatDate(new Date()));
            userRepository.save(existingUser);
            response.setHeader(Constants.AUTHORIZATION, authToken);
            response.setHeader(Constants.HEADER_TENANT_ID, String.valueOf(user.getTenantId()));
        } catch (JOSEException execption) {
            Logger.logError(ErrorConstants.ERROR_JWE_TOKEN, execption);
        }
    }

    /**
     * This method is used to create authorization token.
     *
     * @param user     - user information is passed through DTO
     * @param userInfo - user data is passed in map format
     * @return - String - jwt encrypted authorization token
     * @throws JOSEException - jose exception
     */

	private String authTokenCreation(AuthUserDTO user, Map<String, Object> userInfo) throws JOSEException {
        List<Long> tenantIds = new ArrayList<>();
        if (!user.getOrganizations().isEmpty()) {
            tenantIds = user.getOrganizations().stream().map(AuthOrganizationDTO::getId).toList();
        }
        JWTClaimsSet.Builder claimsSet = new JWTClaimsSet.Builder();
        Set<String> keysToRemove = Set.of(Constants.CREATED_BY, Constants.UPDATED_BY, Constants.CREATED_AT, Constants.UPDATED_AT, 
        		Constants.GENDER, Constants.ACTIVE, Constants.ACCOUNT_EXPIRED, Constants.ACCOUNT_LOCKED, Constants.CREDENTIALS_EXPIRED, Constants.CURRENT_DATE,
        		Constants.MIDDLE_NAME, Constants.PARAM_PHONE_NUMBER, Constants.COUNTRY_CODE, Constants.IS_BLOCKED, Constants.DEVICE_INFO_ID);
        userInfo.keySet().removeAll(keysToRemove);
        
        claimsSet.issuer(Constants.TOKEN_ISSUER);
        claimsSet.subject(Constants.AUTH_TOKEN_SUBJECT);
        claimsSet.claim(Constants.USER_DATA, userInfo);
        claimsSet.claim(Constants.TENANT_IDS_CLAIM, tenantIds);
        claimsSet.claim(Constants.APPLICATION_TYPE, Constants.WEB);
                        claimsSet.expirationTime(
                    Date.from(ZonedDateTime.now().plusMinutes(Constants.AUTH_TOKEN_EXPIRY_MINUTES).toInstant()));
        claimsSet.notBeforeTime(new Date());
        claimsSet.jwtID(UUID.randomUUID().toString());
        JWEHeader header = new JWEHeader(JWEAlgorithm.RSA_OAEP_256, EncryptionMethod.A128GCM);
        EncryptedJWT jwt = new EncryptedJWT(header, claimsSet.build());
        RSAEncrypter encrypter = new RSAEncrypter(this.publicRsaKey);
        jwt.encrypt(encrypter);
        return Constants.BEARER.concat(jwt.serialize());
    }

    /**
     * To update user token.
     *
     * @param userId   - id of the user
     * @param jwtToken - jwt token of the logged in user
     */
    private void createUserToken(String jwtToken, String client) {
        AuthUserDTO user = getLoggedInUser();
        if(user != null) {
        	 userTokenService.saveUserToken(jwtToken.substring(Constants.BEARER.length(), jwtToken.length()),user.getUsername(), client, user.getId());	
        }
    }

    /**
     * To get logged in user details.
     *
     * @return AuthUserDTO - user information
     */
    private AuthUserDTO getLoggedInUser() {
        if (null == SecurityContextHolder.getContext() || null == SecurityContextHolder.getContext().getAuthentication()
                || null == SecurityContextHolder.getContext().getAuthentication().getPrincipal()) {
            return null;
        }
        if (SecurityContextHolder.getContext().getAuthentication().getPrincipal().equals(Constants.ANONYMOUS_USER)) {
            return null;
        }
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        AuthUserDTO authUserDTO;
        authUserDTO = new ModelMapper().map(SecurityContextHolder.getContext().getAuthentication().getPrincipal(),
              AuthUserDTO.class);
        User user = (User) principal;
        authUserDTO.setIsSuperUser(user.getRoles().stream().anyMatch(role -> role.getName().equalsIgnoreCase(Constants.ROLE_SUPER_USER)));
        return authUserDTO;
    }

    /**
     * Initialze the roles map in redis
     * 
     * @return Map<String, List<String>>
     */
    private Map<String, List<String>> initiateRolesMap() {
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        try {
            roleListRedis = redisTemplate.opsForList()
                    .range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE);

        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
        if (!Objects.isNull(roleListRedis)  && roleListRedis.isEmpty()) {
            roleListRedis = loadRedisData(roleListRedis);
        } 
        return roleListRedis.get(Constants.ZERO);
    }

    /**
     * Validates the application
     * 
     * @param client
     * @param user
     */
    private void validateApplication(String client, AuthUserDTO user) {
        if (!user.getSuiteAccess().stream().anyMatch(userApp -> userApp.equals(client))) {
            throw new BadCredentialsException(ErrorConstants.INVALID_CLIENT);
        }
    }

    /**
     * <p>
     * Loads organization data into redis.
     * </p>
     *
     * @param organizationListRedis - list of organization
     * @return List - list of organization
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
            roleListRedis = redisTemplate.opsForList()
                    .range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE);
        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
        return roleListRedis;
    }

    
}
