package com.mdtlabs.coreplatform.userservice.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.crypto.spec.SecretKeySpec;
import javax.transaction.Transactional;
import javax.xml.bind.DatatypeConverter;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.AuthenticationFilter;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.Validation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.EmailDTO;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PaginateDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserSuperAdminDto;
import com.mdtlabs.coreplatform.common.model.entity.EmailTemplate;
import com.mdtlabs.coreplatform.common.model.entity.EmailTemplateValue;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.OutBoundEmail;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.entity.UserToken;
import com.mdtlabs.coreplatform.common.repository.GenericRepository;
import com.mdtlabs.coreplatform.common.repository.TimezoneRepository;
import com.mdtlabs.coreplatform.common.repository.UserTokenRepository;
import com.mdtlabs.coreplatform.common.service.UserTokenService;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.DateUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.common.util.StringUtil;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.service.OrganizationService;
import com.mdtlabs.coreplatform.userservice.service.RoleService;
import com.mdtlabs.coreplatform.userservice.service.UserService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

/**
 * <p>
 * This service class contain all the business logic for user module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class UserServiceImpl implements UserService, UserDetailsService {

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserTokenRepository userTokenRepository;

    @Autowired
    private GenericRepository<UserToken> genericRepository;

    @Autowired
    private TimezoneRepository timezoneRepository;

    @Autowired
    private AuthenticationFilter authenticationFilter;

    @Autowired
    private OrganizationService organizationService;

    @Autowired
    private UserTokenService userTokenService;

    @Autowired
    private RoleService roleService;

    @Value("${app.page-count}")
    private int gridDisplayValue;

    @Value("${app.login-time-limit-in-hour}")
    private int loginTimeLimitInHour;

    @Value("${app.login-count-limit}")
    private int loginCountLimit;

    @Value("${app.forget-password-count-limit}")
    private int forgotPasswordCountLimit;

    @Value("${app.mail-user}")
    private String mailUser;

    @Value("${app.reset-password-count-limit}")
    private int resetPasswordCountLimit;

    @Value("${app.email-app-url}")
    private String appUrl;

    @Value("${app.forgot-password-time-limit-in-minutes}")
    private int forgotPasswordtimeLimitInMinutes;

    @Value("${app.reset-password-time-limit-in-minutes}")
    private int resetPasswordtimeLimitInMinutes;

    private ModelMapper modelMapper = new ModelMapper();

    private RestTemplate restService = new RestTemplate();

    /**
     * {@inheritDoc}
     */
    public User addUser(User user) {
        if (null != user.getRoles()) {
            if (null != getUserByUsername(user.getUsername())) {
                throw new Validation(1009);
            }
            Set<Role> roles = roleService
                    .getRolesByIds(user.getRoles().stream().map(Role::getId).collect(Collectors.toList()));
            user.setRoles(roles);
            user.setForgetPasswordCount(Constants.ZERO);
            Set<Organization> organizations = new HashSet<>();
            if (null != user.getOrganizations() && !user.getOrganizations().isEmpty()) {
                organizations = organizationService.getOrganizationsByIds(
                        user.getOrganizations().stream().map(Organization::getId).collect(Collectors.toList()));
                user.setOrganizations(organizations);
                user.setTenantId(organizations.stream().findFirst().get().getId());
            }
            user.setOrganizations(organizations);
            user.setUsername(user.getUsername().toLowerCase());
            User newUser = userRepository.save(user);
            if (Objects.nonNull(newUser)) {
                forgotPassword(user.getUsername(), Boolean.TRUE);
            }
            return newUser;
        }
        throw new Validation(1007);
    }

    /**
     * {@inheritDoc}
     */
    public List<User> getUsers(int pageNumber) {
        Pageable pageable = PageRequest.of(pageNumber - Constants.ONE, gridDisplayValue);
        Page<User> users = userRepository.getUsers(Boolean.TRUE, pageable);
        if (Objects.nonNull(users)) {
            return users.stream().collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    /**
     * {@inheritDoc}
     */
    public User updateUser(User user) {
        User exisitingUser = getUserById(user.getId());
        if (null == exisitingUser) {
            throw new Validation(1010);
        }
        if (exisitingUser.getUsername().equals(user.getUsername())) {
            if (null != user.getRoles()) {
                Set<Role> roles = roleService
                        .getRolesByIds(user.getRoles().stream().map(Role::getId).collect(Collectors.toList()));
                user.setRoles(roles);
                if (null != user.getOrganizations()) {
                    Set<Organization> organizations = organizationService.getOrganizationsByIds(
                            user.getOrganizations().stream().map(Organization::getId).collect(Collectors.toList()));

                    boolean isExist = organizations.stream().anyMatch(org -> (org.getId() == user.getTenantId()));
                    user.setTenantId(isExist ? user.getTenantId() : organizations.stream().findFirst().get().getId());
                    user.setOrganizations(organizations);
                }
                return userRepository.save(user);
            }
            throw new Validation(1105);
        }
        throw new Validation(1104);
    }

    /**
     * {@inheritDoc}
     */
    public boolean deleteUserById(long userId) {
        UserDTO userDto = UserContextHolder.getUserDto();
        User deletedUser = null;
        if (null != userDto.getRoles()) {
            User user = getUserById(userId);
            if (null != user) {
                user.setActive(Boolean.FALSE);
                user.setDeleted(Boolean.TRUE);
                user.setUpdatedBy(userDto.getId());
                deletedUser = userRepository.save(user);
                return Boolean.TRUE;
            }
            return (deletedUser == null) ? Boolean.FALSE : Boolean.TRUE;
        }
        throw new Validation(1011);
    }

    /**
     * {@inheritDoc}
     */
    public User getUserById(long userId) {
        return userRepository.getUserById(userId, Boolean.TRUE);
    }

    /**
     * {@inheritDoc}
     */
    public User getUserByUsername(String username) {
        return userRepository.getUserByUsername(username, Boolean.TRUE);
    }

    /**
     * {@inheritDoc}
     */
    public List<User> getUsersByTenantIds(List<Long> tenantIds) {
        return userRepository.findUsersByTenantIds(tenantIds);
    }

    /**
     * This method is used for validating user list.
     *
     * @param parentOrganizationId parent organization id
     * @param requestUsers         List of users to validate
     * @return List(User) - List of user entities
     */
    public List<User> validateUsers(Long parentOrganizationId, List<User> requestUsers) {
        if (Objects.isNull(requestUsers) || 0 == requestUsers.size()) {
            throw new DataNotAcceptableException(10000);
        }

        List<User> validatedUsers = new ArrayList<>();
        List<Long> existingUsersIds = new ArrayList<>();
        List<String> newUserEmails = new ArrayList<>();

        for (User user : requestUsers) {
            if (Objects.isNull(user.getId()) || 0 == user.getId()) {
                newUserEmails.add(user.getUsername());
            } else {
                existingUsersIds.add(user.getId());
            }
        }

        if (!Objects.isNull(parentOrganizationId) && !existingUsersIds.isEmpty()) {
            validatedUsers = userRepository.findByIsActiveTrueAndIdIn(existingUsersIds);
            if (validatedUsers.size() != existingUsersIds.size()) {
                throw new DataNotFoundException(1102);
            }
            if (!Objects.isNull(validatedUsers) && !validatedUsers.isEmpty()) {
                List<Long> userTenantsList = validatedUsers.stream().map(user -> user.getTenantId())
                        .collect(Collectors.toList());
                organizationService.validateParentOrganization(parentOrganizationId, userTenantsList);
//              users.addAll(validatedUsers);
            }
        } else if (Objects.isNull(parentOrganizationId) && !existingUsersIds.isEmpty()) {
            throw new DataConflictException(1103);
        }
        if (!Objects.isNull(newUserEmails) && !newUserEmails.isEmpty()) {
            validatedUsers = userRepository.findByUsernameIn(newUserEmails);
            if (!Objects.isNull(validatedUsers) && !validatedUsers.isEmpty()) {
                throw new DataConflictException(1103);
            }
            validatedUsers = null;
        }
        return validatedUsers;
    }

    /**
     * {@inheritDoc}
     */
    public List<User> addOrganizationUsers(List<User> users, List<String> roles, boolean isSiteUser) {
        if (Objects.isNull(users) || users.isEmpty()) {
            throw new BadRequestException(10000);
        }
        // if (isSiteUser) {
        // users.forEach(user -> user.setForgetPasswordCount(Constants.ZERO));
        // } else {
        // Set<Role> userRoles = roleService.getRolesByName(roles);
        // if (userRoles.isEmpty()) {
        // throw new DataNotFoundException(2002);
        // }
        // users.forEach(user -> {
        // user.setRoles(userRoles);
        // user.setForgetPasswordCount(Constants.ZERO);
        // });
        // }
        // users = userRepository.saveAll(users);
        // if (!Objects.isNull(users) && !users.isEmpty()) {
        // users.forEach(user -> forgotPassword(user.getUsername(), Boolean.TRUE));
        // }
        for (User user : users) {
            addUser(user);
        }
        return users;
    }

    /**
     * {@inheritDoc}
     */
    public Boolean updatePassword(String token, String password) {
        Key secretKeySpec = secretKeySpecCreation();
        Claims body = Jwts.parser().setSigningKey(secretKeySpec).parseClaimsJws(token).getBody();
        String userName = (String) body.get(FieldConstants.USERNAME);
        User user = userRepository.getUserByUsername(userName, Boolean.TRUE);
        String oldPassword = user.getPassword();
        if (null == user || !token.equals(user.getForgetPasswordToken())) {
            Logger.logError(StringUtil.constructString(ErrorConstants.LINK_EXPIRED));
            throw new Validation(3009);
        }
        if (null != oldPassword && oldPassword.equals(password)) {
            Logger.logError(StringUtil.constructString(ErrorConstants.SAME_PASSWORD));
            throw new Validation(1012);
        }
        try {
            checkUsernameSameAsPassword(user.getUsername(), password);
        } catch (NoSuchAlgorithmException e) {
            Logger.logError(StringUtil.concatString(ErrorConstants.ERROR_UPDATE_PASWORD, e.getMessage()));
        }
        removeAuthTokens(user);
        user.setPassword(password);
        user.setForgetPasswordToken(null);
        user.setForgetPasswordCount(0);
        return null != userRepository.save(user);
    }

    /**
     * This method is used to remove the auth tokens.
     *
     * @param user - entity
     */
    private void removeAuthTokens(User user) {
        Optional<List<UserToken>> userTokenList = userTokenRepository.findAllByUserId(user.getId());
        userTokenList.get().stream().forEach(userToken -> {
            String redisKey = new StringBuilder().append(user.getUsername()).append(Constants.DOUBLE_COLON)
                    .append(userToken.getAuthToken()).toString();
            userTokenService.deleteUserTokenByToken(redisKey, userToken.getAuthToken(), userToken.getId());
        });
    }

    /**
     * This method is used to compare username and password.
     *
     * @param username - user name of user
     * @param password - password of user
     * @throws NoSuchAlgorithmException - no such alogrithm exception
     */
    private void checkUsernameSameAsPassword(String username, String password) throws NoSuchAlgorithmException {
        String salt = Constants.SALT_KEY;
        MessageDigest md = MessageDigest.getInstance(Constants.HASHING_CODE);
        md.update(salt.getBytes(StandardCharsets.UTF_8));
        byte[] bytes = md.digest(username.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (int hash = Constants.ZERO; hash < bytes.length; hash++) {
            sb.append(Integer.toString((bytes[hash] & 0xff) + 0x100, 16).substring(Constants.ONE));
        }
        if (password.equals(sb.toString())) {
            Logger.logError(StringUtil.constructString(ErrorConstants.PASSWORD_ERROR));
            throw new Validation(1014);
        }
    }

    /**
     * {@inheritDoc}
     */
    public Boolean forgotPassword(String emailId, boolean isFromCreation) {
        User user = userRepository.getUserByUsername(emailId, true);

        if (null != user) {

            boolean forgotPasswordLimitExceed = checkForgotPasswordLimitExceed(user, isFromCreation);
            if (user.getIsBlocked()) {
                Logger.logError(StringUtil.constructString(ErrorConstants.ERROR_ACCOUNT_DISABLED));
                throw new BadCredentialsException(ErrorConstants.ERROR_ACCOUNT_DISABLED);
            }

            if (!forgotPasswordLimitExceed) {

//                boolean isForgotPasswordLimitExceed = checkForgotPasswordLimitExceed(user, isFromCreation);
//                if (isForgotPasswordLimitExceed) {
//                    Logger.logError(Constants.ERROR_USER_BLOCKED);
//                    throw new Validation(1101);
//                }

                String jwtToken = null;
                try {
                    jwtToken = forgotPasswordTokenCreation(user);
                    sendEmail(user, jwtToken, isFromCreation);
                    user.setForgetPasswordToken(jwtToken);
                    userRepository.save(user);
                    userTokenRepository.deleteByUserId(user.getId());
                    return Boolean.TRUE;
                } catch (Exception exception) {
                    Logger.logError(String.valueOf(exception));
                }
            }
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * <p>
     * Generate forgot password token.
     * </p>
     *
     * @param user - user entity
     * @return String - forgot password token
     */
    private String forgotPasswordTokenCreation(User user) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(Constants.AES_KEY_TOKEN);
        Key secretKeySpec = new SecretKeySpec(apiKeySecretBytes, signatureAlgorithm.getJcaName());
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put(FieldConstants.USERNAME, user.getUsername());
        JwtBuilder jwtBuilder = Jwts.builder().setClaims(userInfo).signWith(signatureAlgorithm, secretKeySpec);
        String jwtToken = jwtBuilder.setId(String.valueOf(user.getId()))
                .setExpiration(Date.from(ZonedDateTime.now().plusHours(Constants.TWENTY_FOUR).toInstant()))
                .setIssuedAt(Date.from(ZonedDateTime.now().toInstant())).setIssuer(Constants.ISSUER).compact();
        return jwtToken;
    }

    /**
     * {@inheritDoc}
     */
    public UserToken createUserToken(long id, Map<String, String> userInfo) {
        UserToken userToken = new UserToken();
        userToken.setUserId(id);
        userToken.setAuthToken(userInfo.get(Constants.JWE_TOKEN));
        userToken.setRefreshToken(userInfo.get(Constants.JWE_REFRESH_TOKEN));
        return genericRepository.save(userToken);
    }

    /**
     * {@inheritDoc}
     */
    public int getTotalSize() {
        return userRepository.getUsers(Boolean.TRUE).size();
    }

    /**
     * {@inheritDoc}
     */
    public void sendEmail(User user, String jweToken, boolean isFromCreation) {
        EmailTemplate emailTemplate = new EmailTemplate();
        String notificationIp = getNotificationInfo() + "/email";
        Map<String, String> data = new HashMap<>();
        try {
            EmailDTO emailDto = new EmailDTO();
            if (isFromCreation) {
                HttpEntity<String> entity = CommonUtil.getCurrentEntity();
                ResponseEntity<Map> emailTemplateResponse = restService.exchange(
                        notificationIp + "/email-type/" + Constants.NEW_USER_CREATION, HttpMethod.GET, entity,
                        Map.class);
                if (emailTemplateResponse.getBody() == null
                        || emailTemplateResponse.getBody().get(FieldConstants.ENTITY) == null) {
                    throw new Validation(3010);
                } else {
                    emailDto = constructUserCreationEmail(user, jweToken, data, emailDto, emailTemplateResponse);
                    createOutBoundEmail(notificationIp, emailDto);
                }
            } else {
                ResponseEntity<Map> emailTemplateResponse = restService
                        .getForEntity(notificationIp + "/email-type/" + Constants.FORGOT_PASSWORD_USER, Map.class);
                if (emailTemplateResponse.getBody() == null
                        || emailTemplateResponse.getBody().get(FieldConstants.ENTITY) == null) {
                    throw new Validation(3010);
                } else {
                    emailDto = constructForgotEmail(user, jweToken, data, emailDto, emailTemplateResponse);
                    createOutBoundEmail(notificationIp, emailDto);
                }
            }
        } catch (Exception e) {
            e.getMessage();
        }
    }

    /**
     * This method is used to construct the email.
     *
     * @param user                  - user entity
     * @param jwtToken              - jwt token
     * @param data                  - content of email
     * @param emailDto              - email entity
     * @param emailTemplateResponse - email template response
     */
    private EmailDTO constructUserCreationEmail(User user, String jwtToken, Map<String, String> data, EmailDTO emailDto,
            ResponseEntity<Map> emailTemplateResponse) {
        EmailTemplate emailTemplate = modelMapper.map(emailTemplateResponse.getBody().get(FieldConstants.ENTITY),
                EmailTemplate.class);
        for (EmailTemplateValue emailTemplateValue : emailTemplate.getEmailTemplateValues()) {
            if (Constants.APP_URL_EMAIL.equalsIgnoreCase(emailTemplateValue.getName())) {
                data.put(Constants.APP_URL_EMAIL, appUrl + jwtToken);
                emailTemplateValue.setValue(appUrl + jwtToken);
            }
        }
        emailDto.setBody(StringUtil.parseEmailTemplate(emailTemplate.getBody(), data));
        emailDto.setEmailTemplate(emailTemplate);
        emailDto.setSubject(Constants.RESET_NOTIFICATION_SUBJECT);
        emailDto.setTo(user.getUsername());
        emailDto.setFormDataId(user.getId());
        emailDto.setFormName(Constants.EMAIL_FORM_USER);
        return emailDto;
    }

    /**
     * This method is used to construct mail for forget password trigger.
     *
     * @param user                  - user entity
     * @param jwtToken              - jwe token
     * @param data                  - mail content
     * @param emailDto              - email dto
     * @param emailTemplateResponse - email template response
     */
    private EmailDTO constructForgotEmail(User user, String jwtToken, Map<String, String> data, EmailDTO emailDto,
            ResponseEntity<Map> emailTemplateResponse) {
        EmailTemplate emailTemplate = modelMapper.map(emailTemplateResponse.getBody().get(FieldConstants.ENTITY),
                EmailTemplate.class);

        StringBuilder appUrlWithTime = new StringBuilder().append(appUrl).append(jwtToken).append(Constants.EXPIRES)
                .append(ZonedDateTime.now(ZoneId.of(FieldConstants.UTC)).plusMinutes(forgotPasswordtimeLimitInMinutes)
                        .toInstant().toEpochMilli())
                .append(Constants.RESET_PASSWORD);

        for (EmailTemplateValue emailTemplateValue : emailTemplate.getEmailTemplateValues()) {
            if (Constants.APP_URL_EMAIL.equals(emailTemplateValue.getName())) {
                emailTemplateValue.setValue(appUrlWithTime.toString());
                data.put(Constants.APP_URL_EMAIL, appUrlWithTime.toString());
            } else if (FieldConstants.FORGET_PASSWORD_TOKEN.equals(emailTemplateValue.getName())) {
                emailTemplateValue.setValue(jwtToken);
                data.put(FieldConstants.FORGET_PASSWORD_TOKEN, jwtToken);
            }
        }
        emailDto.setBody(StringUtil.parseEmailTemplate(emailTemplate.getBody(), data));
        emailDto.setFromName(mailUser);
        emailDto.setSubject(Constants.FORGOT_NOTIFICATION_SUBJECT);
        emailDto.setTo(user.getUsername());
        emailDto.setFrom(mailUser);
        emailDto.setFormDataId(user.getId());
        emailDto.setFormName(Constants.EMAIL_FORM_USER);
        return emailDto;
    }

    /**
     * This method is used to send mail in runnable thread.
     *
     * @param notificationIp - notification info
     * @param emailDto       - email entity
     */
    private void createOutBoundEmail(String notificationIp, EmailDTO emailDto) {
        OutBoundEmail outBoundEmail = modelMapper.map(emailDto, OutBoundEmail.class);
        HttpHeaders header = new HttpHeaders();
        header.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<OutBoundEmail> emailEntity = new HttpEntity<>(outBoundEmail, header);
        ResponseEntity<Map> emailResponse = restService.exchange(notificationIp + "/create", HttpMethod.POST,
                emailEntity, Map.class);
        boolean isSuccess = modelMapper.map(emailResponse.getBody().get(FieldConstants.ENTITY), Boolean.class);
        if (!isSuccess) {
            throw new Validation(3011);
        }
    }

    /**
     * {@inheritDoc}
     */
    public boolean loginLimitExceed(String username) {
        User user = userRepository.getUserByUsername(username, Boolean.TRUE);
        if (null == user) {
            return Boolean.FALSE;
        }
        int invalidLoginAttempts = user.getInvalidLoginAttempts();
        Date invalidLoginTime = DateUtil.formatDate(user.getInvalidLoginTime());
        Date currentDate = DateUtil.formatDate(new Date());
        long differenceInHours = DateUtil.getDiffInHours(currentDate, invalidLoginTime);
        if (differenceInHours >= loginTimeLimitInHour) {
            user.setInvalidLoginTime(currentDate);
            setBlockInformation(user, Constants.ONE, Boolean.FALSE);
        } else {
            if (invalidLoginAttempts < loginCountLimit && invalidLoginAttempts >= Constants.ZERO) {
                user.setInvalidLoginAttempts(++invalidLoginAttempts);
            }
            if (invalidLoginAttempts >= loginCountLimit) {
                user.setBlockedDate(currentDate);
                setBlockInformation(user, Constants.ZERO, Boolean.TRUE);
            }
        }
        userRepository.save(user);
        return Boolean.TRUE;
    }

    /**
     * This method is used to set block information of user.
     *
     * @param user                - user entity
     * @param invalidLoginAttempt - invalid login attempt value
     * @param flag                - user blocked or no as true or falsea
     */
    private void setBlockInformation(User user, int invalidLoginAttempt, Boolean flag) {
        user.setInvalidLoginAttempts(invalidLoginAttempt);
        user.setIsBlocked(flag);
    }

    /**
     * {@inheritDoc}
     */
    public boolean isResetPasswordLimitExceed(String username) {
        User user = userRepository.getUserByUsername(username, true);
        if (null == user) {
            return false;
        }
        int passwordResetAttempts = user.getPasswordResetAttempts();
        Date invalidResetTime = DateUtil.formatDate(user.getInvalidResetTime());
        Date currentDate = DateUtil.formatDate(new Date());
        long getDateDiffInMinutes = DateUtil.getDateDiffInMinutes(invalidResetTime, currentDate);
        if (getDateDiffInMinutes >= resetPasswordtimeLimitInMinutes) {
            user.setInvalidResetTime(currentDate);
            user.setPasswordResetAttempts(Constants.ONE);
            user.setIsBlocked(Boolean.FALSE);
        } else {
            if (passwordResetAttempts < resetPasswordCountLimit && passwordResetAttempts >= 0) {
                user.setPasswordResetAttempts(++passwordResetAttempts);
            }
            if (passwordResetAttempts >= resetPasswordCountLimit) {
                user.setIsBlocked(Boolean.TRUE);
                user.setPasswordResetAttempts(Constants.ZERO);
                user.setIsPasswordResetEnabled(Boolean.FALSE);
                user.setBlockedDate(currentDate);
                userRepository.save(user);
                return true;
            }
        }
        userRepository.save(user);
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.getUserByUsername(username, Boolean.TRUE);
        Set<GrantedAuthority> grantedAuthorities = new HashSet<>();
        for (Role role : user.getRoles()) {
            grantedAuthorities.add(new SimpleGrantedAuthority(role.getName()));
        }
        return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(),
                grantedAuthorities);
    }

    /**
     * {@inheritDoc}
     */
    public Boolean isForgetPasswordLimitExceed(String username, boolean isFromCreation) {
        User user = userRepository.getUserByUsername(username, true);
        if (null == user) {
            return Boolean.FALSE;
        }
        return checkForgotPasswordLimitExceed(user, isFromCreation);
    }

    /**
     * <p>
     * Common method both api like limit check and forgot password.
     * </p>
     *
     * @param user           - User object
     * @param isFromCreation - From user cration
     * @return Boolean - True or False
     */
    private Boolean checkForgotPasswordLimitExceed(User user, boolean isFromCreation) {
        int forgotPasswordCount = user.getForgetPasswordCount();
        Date forgotPasswordTime = DateUtil.formatDate(user.getForgetPasswordTime());
        Date currentDate = DateUtil.formatDate(new Date());
        long getDateDiffInMinutes = DateUtil.getDateDiffInMinutes(forgotPasswordTime, currentDate);
        if (getDateDiffInMinutes >= forgotPasswordtimeLimitInMinutes) {
            user.setForgetPasswordTime(currentDate);
            user.setForgetPasswordCount(Constants.ONE);
            user.setIsBlocked(Boolean.FALSE);
        } else {
            if (forgotPasswordCount == Constants.ZERO) {
                user.setForgetPasswordTime(currentDate);
            }
            if (forgotPasswordCount < forgotPasswordCountLimit && forgotPasswordCount >= 0 && !isFromCreation) {
                user.setForgetPasswordCount(++forgotPasswordCount);
            }
            if (forgotPasswordCount == forgotPasswordCountLimit) {
                user.setIsBlocked(Boolean.TRUE);
                user.setForgetPasswordCount(Constants.ZERO);
                user.setBlockedDate(currentDate);
                userRepository.save(user);
                return Boolean.TRUE;
            }
        }
        userRepository.save(user);
        return Boolean.FALSE;
    }

    @Override
    public void clearApiPermissions() {
        authenticationFilter.apiPermissionMap.clear();
    }

    /**
     * This method is used to generate secret key.
     *
     * @return Key - secret key
     */
    private Key secretKeySpecCreation() {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(Constants.AES_KEY_TOKEN);
        return new SecretKeySpec(apiKeySecretBytes, signatureAlgorithm.getJcaName());
    }

    /**
     * This method is used to get notification information.
     *
     * @return String - notification information
     */
    private String getNotificationInfo() {
        String ipInfo = Constants.EMPTY;
        ServiceInstance instance = null;
        try {
            List<ServiceInstance> instanceList = discoveryClient.getInstances(Constants.NOTIFICATION_INSTANCE);
            if (!instanceList.isEmpty()) {
                instance = instanceList.get(Constants.ZERO);
            }
            if (null != instance) {
                ipInfo = instance.getUri().toString();

            }
        } catch (Exception e) {
            e.getMessage();
        }
        return ipInfo;
    }

    /**
     * {@inheritDoc}
     */
    public User updateOrganizationUser(User user, boolean isSiteUser, boolean isRedRisk) {
        if (Objects.isNull(user.getId())) {
            throw new DataNotAcceptableException(1016);
        }
        User existingUser = userRepository.findByIdAndTenantIdAndIsActiveTrue(user.getId(), user.getTenantId());
        if (Objects.isNull(existingUser)) {
            throw new DataNotFoundException(1010);
        }
        if (isSiteUser) {
            redRiskUserUpdate(existingUser, user, isRedRisk);
        }

        // existingUser.setCountryId(user.getCountry().getId());
        existingUser.setCountryCode(user.getCountryCode());
        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setPhoneNumber(user.getPhoneNumber());
        Timezone timezone = new Timezone();
        timezone.setId(user.getTimezone().getId());
        existingUser.setTimezone(timezone);
        existingUser.setGender(user.getGender());
        return userRepository.save(existingUser);
    }

    /**
     * {@inheritDoc}
     */
    public Boolean deleteOrganizationUser(CommonRequestDTO requestData) {
        Long userId = requestData.getId();
        Long tenantId = requestData.getTenantId();
        if (Objects.isNull(userId)) {
            throw new DataNotAcceptableException(1016);
        }
        User existingUser = userRepository.findByIdAndIsActiveTrue(userId);
        if (Objects.isNull(existingUser)) {
            throw new DataNotFoundException(1010);
        }

        existingUser.getOrganizations().removeIf(organization -> organization.getId() == tenantId);
        existingUser.setDeleted(Constants.BOOLEAN_TRUE);
        userRepository.save(existingUser);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public UserDTO validateUser(Map<String, String> requestData) {
        String email = requestData.get(Constants.EMAIL);
        Long parentOrganizationId = null;
        if (!Objects.isNull(requestData.get(Constants.PARENT_ORGANIZATION_ID))) {
            parentOrganizationId = Long.parseLong((requestData.get(Constants.PARENT_ORGANIZATION_ID)).toString());
        }

        if (email.isBlank()) {
            throw new DataNotAcceptableException(5003);
        }
        User user = userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(email);
        UserDTO userDTO = null;
        if (!Objects.isNull(user)) {
            if (!Objects.isNull(parentOrganizationId)) {
                List<Long> userTenantsList = user.getOrganizations().stream().map(Organization::getId).toList();
                organizationService.validateParentOrganization(parentOrganizationId, userTenantsList);
            }
            userDTO = modelMapper.map(user, UserDTO.class);
        }
        return userDTO;
    }

    /**
     * {@inheritDoc}
     */
    public List<User> getUserBySearchTermAndTenantId(Long tenantId, String searchTerm) {
        return userRepository.findUserBySerchTermAndTenantId(searchTerm, tenantId);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getSuperAdminUsers(PaginateDTO searchRequest) {

        Map<String, Object> responseMap = new HashMap<>();

        Pageable pageable = null;
        String searchTerm = null;

        Role role = roleService.getRoleByName(Constants.ROLE_SUPER_ADMIN);
        if (Objects.isNull(role)) {
            throw new DataNotFoundException(2005);
        }

        if (!Objects.isNull(searchRequest)) {
            pageable = Pagination.setPagination(searchRequest.getSkip(), searchRequest.getLimit(), Constants.UPDATED_AT,
                    Constants.BOOLEAN_FALSE);
            searchTerm = searchRequest.getSearchTerm();

            if (Constants.ZERO == searchRequest.getSkip()) {
                responseMap.put(Constants.TOTAL_COUNT,
                        userRepository.searchSuperAdminUsersCount(role.getId(), searchTerm));
            }
        }
        List<User> users = new ArrayList<>();
        if (Objects.isNull(pageable)) {
            users = userRepository.searchSuperAdminUsers(role.getId(), searchTerm);
        } else {
            users = userRepository.searchSuperAdminUsersWithPagination(role.getId(), searchTerm, pageable);
        }
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        List<UserSuperAdminDto> usersList = modelMapper.map(users, new TypeToken<List<UserSuperAdminDto>>() {
        }.getType());
        responseMap.put(Constants.USER_DATA, usersList);
        return responseMap;
    }

    /**
     * {@inheritDoc}
     */
    public void removeSuperAdmin(Long id) {
        if (Objects.isNull(id)) {
            throw new DataNotAcceptableException(1102);
        }
        User user = userRepository.findById(id).orElseThrow(() -> new DataNotFoundException(1102));
        Set<Role> roles = user.getRoles();
        Set<String> roleNames = roles.stream().map(role -> role.getName()).collect(Collectors.toSet());
        if (!roleNames.contains(Constants.ROLE_SUPER_ADMIN)) {
            throw new DataConflictException(5004);
        }
        roles.removeIf(role -> role.getName().equalsIgnoreCase(Constants.ROLE_SUPER_ADMIN));
        user.setRoles(roles);
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    public void updateSuperAdmin(UserSuperAdminDto userDto) {
        if (Objects.isNull(userDto)) {
            throw new DataNotAcceptableException(20004);
        }
        if (Objects.isNull(userDto.getId())) {
            throw new DataNotAcceptableException(1102);
        }

        User user = userRepository.findById(userDto.getId()).orElseThrow(() -> new DataNotFoundException(1102));

        if (!Objects.isNull(userDto.getGender())) {
            user.setGender(userDto.getGender());
        }
        if (!Objects.isNull(userDto.getFirstName())) {
            user.setFirstName(userDto.getFirstName());
        }
        if (!Objects.isNull(userDto.getLastName())) {
            user.setLastName(userDto.getLastName());
        }
        if (!Objects.isNull(userDto.getPhoneNumber())) {
            user.setPhoneNumber(userDto.getPhoneNumber());
        }
        if (!Objects.isNull(userDto.getCountryCode())) {
            user.setCountryCode(userDto.getCountryCode());
        }
        if (!Objects.isNull(userDto.getTimezoneId())) {
            Timezone timezone = timezoneRepository.findById(userDto.getTimezoneId())
                    .orElseThrow(() -> new DataNotFoundException(5005));
            user.setTimezone(timezone);
        }
        userRepository.save(user);

    }

    /**
     * {@inheritDoc}
     */
    public UserSuperAdminDto getSuperAdminById(Long id) {
        if (Objects.isNull(id)) {
            throw new DataNotAcceptableException(1102);
        }
        User user = userRepository.findById(id).orElseThrow(() -> new DataNotFoundException(1102));
        return modelMapper.map(user, UserSuperAdminDto.class);
    }

    /**
     * {@inheritDoc}
     */
    public Boolean activateDeactivateUser(List<Long> tenantIds, boolean isActive) {
        List<User> users = userRepository.findUsersByTenantIds(tenantIds);
        if (!users.isEmpty()) {
            users.stream().forEach(user -> user.setActive(isActive));
            users = userRepository.saveAll(users);
        }
        return null != users;
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> searchUser(SearchRequestDTO requestDTO) {
        Organization organization = organizationService.getOrganizationById(requestDTO.getTenantId());

        List<User> users = new ArrayList<>();
        List<UserDTO> usersDtos = new ArrayList<>();
        List<Long> tenantIds = new ArrayList<>();
        Map<String, List<Long>> childIds = new HashMap<>();
        Pageable pageable = Pagination.setPagination(requestDTO.getSkip(), requestDTO.getLimit(), Constants.UPDATED_AT,
                Constants.BOOLEAN_FALSE);
        String searchTerm = requestDTO.getSearchTerm();

        if (!Objects.isNull(searchTerm) && 0 > searchTerm.length()) {
            searchTerm = searchTerm.replaceAll(Constants.SEARCH_TERM, "");
        }
        if (!Objects.isNull(organization)) {
            childIds = organizationService.getChildOrganizations(requestDTO.getTenantId(), organization.getFormName());

            tenantIds = childIds.values().stream().flatMap(List::stream).collect(Collectors.toList());
            tenantIds.add(requestDTO.getTenantId());
            users = userRepository.searchUsersByTenantIds(tenantIds, requestDTO.getSearchTerm(),
                    requestDTO.getUserType(), pageable);

        }
        if (!Objects.isNull(users)) {
            users = filterUsers(users, requestDTO.getUserType());
            usersDtos = modelMapper.map(users, new TypeToken<List<UserDTO>>() {
            }.getType());
        }
        Map<String, Object> response = Map.of(Constants.COUNT,
                getUserCount(requestDTO.getUserType(), tenantIds, requestDTO), Constants.DATA, usersDtos);
        return response;
    }

    /**
     * Filter users based on organization.
     * 
     * @param users    - user list
     * @param userType - user type
     * @return List(User) - List of filtered users
     */
    private List<User> filterUsers(List<User> users, String userType) {
        List<User> filteredUsers = new ArrayList<>();
        boolean isUserTypeMatch = false;
        for (User user : users) {
            isUserTypeMatch = user.getOrganizations().stream()
                    .anyMatch(org -> org.getFormName().equalsIgnoreCase(userType));
            if (isUserTypeMatch) {
                filteredUsers.add(user);
            }
        }
        return filteredUsers;
    }

    /**
     * {@inheritDoc}
     */
    public List<User> getUserByIds(Set<Long> ids) {
        return userRepository.findByIdIn(ids);
    }

    /**
     * {@inheritDoc}
     */
    public List<User> getUserByRoleName(String roleName) {
        return userRepository.getUsersByRoleName(roleName);
    }

    /**
     * To get count of users based on tenantIds.
     * 
     * @param userType     - type of user to get.
     * @param childTenants - child organizations of the given tenantId.
     * @param requestDTO   - request Data containing pagination details.
     * @return Integer - count of users.
     */
    private int getUserCount(String userType, List<Long> tenantIds, SearchRequestDTO requestDTO) {
        int totalCount = 0;
        if (!Objects.isNull(requestDTO.getSearchTerm()) && requestDTO.getSearchTerm().isBlank()) {
            totalCount = userRepository.countUsersByTenantIds(tenantIds, userType);
        } else if (!Objects.isNull(requestDTO.getSearchTerm()) && !requestDTO.getSearchTerm().isBlank()) {
            totalCount = userRepository.getSearchedUserCount(tenantIds, requestDTO.getSearchTerm(), userType);
        }
        return totalCount;
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> verifySetPassword(String token) {
        User user = userRepository.findByForgetPasswordToken(token);
        Boolean isPasswordSet = Constants.BOOLEAN_FALSE;
        if (Objects.isNull(user)) {
            isPasswordSet = Constants.BOOLEAN_TRUE;
        }
        return Map.of(Constants.IS_PASSWORD_SET, isPasswordSet);
    }

    /**
     * {@inheritDoc}
     */
    public Boolean unlockUser(CommonRequestDTO requestDto) {
        if (Objects.isNull(requestDto.getId())) {
            throw new DataNotAcceptableException(1016);
        }
        User user = userRepository.findByIdAndIsDeletedFalse(requestDto.getId());
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(1010);
        }
        if (!user.getIsBlocked()) {
            throw new BadRequestException(1018);
        }
        user.setIsBlocked(Constants.BOOLEAN_FALSE);
        user.setInvalidLoginAttempts(Constants.ZERO);
        user.setActive(Constants.BOOLEAN_TRUE);
        user.setBlockedDate(null);
        return !Objects.isNull(userRepository.save(user));
    }

    public Map<String, Object> getLockedUsers(RequestDTO requestObject) {
        String searchTerm = requestObject.getSearchTerm();
        List<User> lockedUsers = new ArrayList<>();
        List<UserDTO> lockedUsersDtos = new ArrayList<>();
        List<Long> tenantIdList = new ArrayList<>();
        int totalCount = 0;
        Pageable pageable = Pagination.setPagination(requestObject.getSkip(), requestObject.getLimit(),
                Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);

        if (!Objects.isNull(searchTerm) && 0 > searchTerm.length()) {
            searchTerm = searchTerm.replaceAll(Constants.SEARCH_TERM, "");
        }
        if (requestObject.getTenantId() == null) {
            lockedUsers = userRepository.getBlockedUsers(searchTerm, pageable);
            totalCount = userRepository.getBlockedUsersCount(searchTerm);
            lockedUsersDtos = modelMapper.map(lockedUsers, new TypeToken<List<UserOrganizationDTO>>() {
            }.getType());
        }
        if (requestObject.getTenantId() != null) {
            Organization organization = organizationService.getOrganizationById(requestObject.getTenantId());
            if (!Objects.isNull(organization)) {
                Map<String, List<Long>> childIds = organizationService
                        .getChildOrganizations(requestObject.getTenantId(), organization.getFormName());
                tenantIdList = childIds.values().stream().flatMap(List::stream).collect(Collectors.toList());
                tenantIdList.add(requestObject.getTenantId());
                lockedUsers = userRepository.getLockedUsers(searchTerm, tenantIdList, pageable);
                lockedUsersDtos = modelMapper.map(lockedUsers, new TypeToken<List<UserOrganizationDTO>>() {
                }.getType());
                totalCount = userRepository.getLockedUsersCount(searchTerm, tenantIdList);
            }
        }

        Map<String, Object> response = Map.of(Constants.COUNT, totalCount, Constants.DATA, lockedUsersDtos);
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public void changeSiteUserPassword(Long userId, String newPassword) {
        if (Objects.isNull(userId) || Objects.isNull(newPassword)) {
            throw new DataNotAcceptableException(1021);
        }
        User user = userRepository.findByIdAndIsDeletedFalse(userId);
        if (Objects.isNull(user)) {
            throw new DataNotAcceptableException(1010);
        }
        Organization organization = user.getOrganizations().iterator().next();
        if (!organization.getFormName().equals(Constants.SITE)) {
            throw new DataNotAcceptableException(1021);
        }
        user.setPassword(newPassword);
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> setUserPassword(String token, Map<String, String> userInfo) {
        if (Objects.isNull(userInfo.get(FieldConstants.PASSWORD))) {
            throw new DataNotAcceptableException(1019);
        }
        User user = userRepository.findByForgetPasswordToken(token);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(1010);
        }

        if (Objects.isNull(user.getPassword()) || user.getPassword().isBlank()) {
            user.setPassword(userInfo.get(FieldConstants.PASSWORD));
            user.setForgetPasswordToken(null);
            userRepository.save(user);
            return Map.of(Constants.IS_PASSWORD_SET, Constants.BOOLEAN_FALSE);
        }
        return Map.of(Constants.IS_PASSWORD_SET, Constants.BOOLEAN_TRUE);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> resetUserPassword(String token, Map<String, String> userInfo) {
        if (Objects.isNull(userInfo.get(FieldConstants.PASSWORD))) {
            throw new DataNotAcceptableException(1019);
        }
        User user = userRepository.findByForgetPasswordToken(token);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(1010);
        }

        user.setForgetPasswordToken(null);
        Key secretKeySpec = secretKeySpecCreation();
        Claims body = Jwts.parser().setSigningKey(secretKeySpec).parseClaimsJws(token).getBody();

        if (ZonedDateTime.ofInstant(body.getExpiration().toInstant(), ZoneId.of(FieldConstants.UTC))
                .isBefore(ZonedDateTime.now(ZoneId.of(FieldConstants.UTC)))) {
            Logger.logError(StringUtil.constructString(ErrorConstants.LINK_EXPIRED));
            throw new Validation(3009);
        }
        if (user.getPassword().equals(userInfo.get(FieldConstants.PASSWORD))) {
            Logger.logError(StringUtil.constructString(ErrorConstants.SAME_PASSWORD));
            throw new Validation(1012);
        }

        user.setPassword(userInfo.get(FieldConstants.PASSWORD));
        userRepository.save(user);
        return Map.of(Constants.IS_PASSWORD_SET, Constants.BOOLEAN_TRUE);
    }

    /**
     * To update Red risk user details.
     * 
     * @param existingUser - existing user
     * @param userToUpdate - user Object containing details to update
     * @param isRedRisk    - isRedRisk value
     * @author Niraimathi S
     */
    private void redRiskUserUpdate(User existingUser, User userToUpdate, boolean isRedRisk) {
        if (!userToUpdate.getOrganizations().isEmpty()) {
            existingUser.getOrganizations().add(userToUpdate.getOrganizations().iterator().next());
        }
        Boolean isRedRiskUser = existingUser.getRoles().stream()
                .anyMatch(role -> role.getName().equalsIgnoreCase(Constants.ROLE_RED_RISK_USER));

        if (isRedRisk) {
            if (!isRedRiskUser) {
                Role role = roleService.getRoleByName(Constants.ROLE_RED_RISK_USER);
                existingUser.getRoles().add(role);
            }
        } else {
            if (isRedRiskUser) {
                existingUser.getRoles().removeIf(role -> role.getName().equalsIgnoreCase(Constants.ROLE_RED_RISK_USER));
            }
        }
    }

    @Override
    public void createSuperAdmin(List<User> usersList) {
        if (Objects.isNull(validateUsers(null, usersList))) {
            Role role = roleService.getRoleByName(Constants.ROLE_SUPER_ADMIN);
            usersList.stream().forEach(user -> user.getRoles().add(role));
            userRepository.saveAll(usersList);

        }
    }
}
