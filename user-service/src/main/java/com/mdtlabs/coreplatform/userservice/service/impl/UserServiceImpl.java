package com.mdtlabs.coreplatform.userservice.service.impl;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;
import javax.xml.bind.DatatypeConverter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Jwts.SIG;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.MacAlgorithm;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.ErrorConstants;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.OrganizationUtil;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserTenantsContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.EmailDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OutBoundEmailDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResponseListDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserSuperAdminDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.VillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.EmailTemplate;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.EmailTemplateValue;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.SMSTemplate;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserSupervisor;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;
import com.mdtlabs.coreplatform.commonservice.common.util.DateUtil;
import com.mdtlabs.coreplatform.commonservice.common.util.Pagination;
import com.mdtlabs.coreplatform.commonservice.common.util.StringUtil;
import com.mdtlabs.coreplatform.commonservice.apiinterface.AuthServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.FhirServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.NotificationInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserSupervisorRepository;
import com.mdtlabs.coreplatform.userservice.service.RoleService;
import com.mdtlabs.coreplatform.userservice.service.UserService;

/**
 * <p>
 * This service class contain all the business logic for user module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationInterface notificationInterface;

    @Autowired
    private AuthServiceApiInterface authServiceApiInterface;

    @Autowired
    private FhirServiceApiInterface fhirServiceApiInterface;

    @Autowired
    private UserSupervisorRepository userSupervisorRepository;

    @Value("${app.email-app-url}")
    private String appUrl;

    @Value("${app.forget-password-count-limit}")
    private int forgotPasswordCountLimit;

    @Value("${app.forgot-password-time-limit-in-minutes}")
    private int forgotPasswordtimeLimitInMinutes;

    @Value("${app.login-count-limit}")
    private int loginCountLimit;

    @Value("${app.login-time-limit-in-hour}")
    private int loginTimeLimitInHour;

    @Value("${app.mail-user}")
    private String mailUser;

    @Value("${app.reset-password-count-limit}")
    private int resetPasswordCountLimit;

    @Value("${app.reset-password-time-limit-in-minutes}")
    private int resetPasswordtimeLimitInMinutes;

    @Value("${app.sms-reset-url}")
    private String smsResetUrl;

    private ModelMapper modelMapper = new ModelMapper();

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleService roleService;

    @Autowired
    private OrganizationUtil organizationUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    private final int urlLength = 10;


    /**
     * {@inheritDoc}
     */
    public User createUser(User user, boolean needToValidate) {
        if (needToValidate) {
            validateUser(user);
            userRepository.save(user);
            forgotPassword(user, Boolean.TRUE, UserContextHolder.getUserDto().getClient(), null);
        } else {
            userRepository.save(user);
        }
        return user;
    }

    /**
     * Validates user
     *
     * @param user
     */
    private void validateUser(User user) {
        if (Objects.isNull(user)
                || Objects.isNull(user.getUsername())
                || (Objects.isNull(user.getRoles()) || user.getRoles().isEmpty())
                || StringUtils.isEmpty(user.getPhoneNumber())
                || !user.getPhoneNumber().matches(Constants.NUMBER_REGEX)) {
            throw new BadRequestException(2001);
        }
        User existingUser = userRepository.getUserByUsernameOrPhoneNumber(user.getUsername().toLowerCase(), user.getPhoneNumber());
        if (!Objects.isNull(existingUser)) {
            throw new SpiceValidation(2002);
        }

    }

    /**
     *
     * @param user
     * @param isFromCreation
     * @param appType
     * @return
     */
    private Boolean forgotPassword(User user, boolean isFromCreation, String appType, String type) {
        if (null != user) {

            boolean forgotPasswordLimitExceed = checkForgotPasswordLimitExceed(user, isFromCreation);
            if (forgotPasswordLimitExceed) {
                Logger.logError(StringUtil.constructString(ErrorConstants.PASSWORD_RESET_ERROR_MESSAGE));
                throw new ForbiddenException(20007);
            }else {
            	String jwtToken = null;
                try {
                    jwtToken = forgotPasswordTokenCreation(user);
                    user.setForgetPasswordToken(jwtToken);
                    userRepository.save(user);
                    if(Constants.SMS.equals(type)) {
                        sendForgetPasswordSms(user, jwtToken);
                        return Boolean.TRUE;
                    }
                    sendEmail(user, jwtToken, isFromCreation, appType);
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
     * Common method both api like limit check and forgot password.
     * </p>
     *
     * @param user           - User object
     * @param isFromCreation - From user creation
     * @return Boolean - True or False
     */
    private Boolean checkForgotPasswordLimitExceed(User user, boolean isFromCreation) {
        int forgotPasswordCount = user.getForgetPasswordCount(); //5
        forgotPasswordCount++;
        Date forgotPasswordTime = DateUtil.formatDate(user.getForgetPasswordTime());
        Date currentDate = DateUtil.formatDate(new Date());
        long getDateDiffInMinutes = DateUtil.getDateDiffInMinutes(forgotPasswordTime, currentDate);
        if (getDateDiffInMinutes >= forgotPasswordtimeLimitInMinutes) { //60
            user.setForgetPasswordTime(currentDate);
            user.setForgetPasswordCount(Constants.ONE);
        } else {
            if (forgotPasswordCount < forgotPasswordCountLimit && forgotPasswordCount >= 0 && !isFromCreation) {
            	 user.setForgetPasswordTime(currentDate);
                 user.setForgetPasswordCount(forgotPasswordCount);
            }
            if (forgotPasswordCount >= forgotPasswordCountLimit) {
                user.setForgetPasswordCount(forgotPasswordCountLimit);
                userRepository.save(user);
                return Boolean.TRUE;
            }
        }
        user.setForgetPasswordTime(currentDate);
        userRepository.save(user);
        return Boolean.FALSE;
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
        MacAlgorithm signatureAlgorithm = SIG.HS256;
        byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(Constants.AES_KEY_TOKEN);
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put(Constants.USERNAME, user.getUsername());
        JwtBuilder jwt = Jwts.builder().claims(userInfo).
        signWith(Keys.hmacShaKeyFor(apiKeySecretBytes),signatureAlgorithm).id(user.getId().toString()).expiration(DateUtil.addMinutesToCurrentDate(60)).issuedAt(new Date()).issuer(Constants.ISSUER);
        return jwt.compact();
    }

    /**
     * {@inheritDoc}
     */
    public Boolean forgetPassword(String username, String appType, String type) {
        User user = userRepository.getUserByUsername(username, Boolean.TRUE);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }
        return forgotPassword(user, Boolean.FALSE, appType, type);
    }

     /**
     * {@inheritDoc}
     */
    public void sendEmail(User user, String jweToken, boolean isFromCreation, String appType) {
        ResponseEntity<EmailTemplate> emailTemplateResponse = null;
        emailTemplateResponse = notificationInterface
                 .getEmailTemplate((isFromCreation ? Constants.NEW_USER_CREATION : Constants.FORGOT_PASSWORD_USER),
                 appType);
        if (Objects.isNull(emailTemplateResponse) || Objects.isNull(emailTemplateResponse.getBody())) {
            throw new SpiceValidation(2004);
        }
        EmailDTO emailDto = new EmailDTO();
        Map<String, String> data = new HashMap<>();
        try {
            if (isFromCreation && null != emailTemplateResponse.getBody()) {
                emailDto = constructUserCreationEmail(user, jweToken, data, emailDto, emailTemplateResponse.getBody(),
                        appType);
            } else {
                emailDto = constructForgotEmail(user, jweToken, data, emailDto, emailTemplateResponse.getBody(),
                        appType);
            }
        } catch (Exception e) {
            e.getMessage();
        }
        createOutBoundEmail(emailDto);
    }


    /**
     * This method is used to construct the email.
     *
     * @param user                  - user entity
     * @param jwtToken              - jwt token
     * @param data                  - content of email
     * @param emailDto              - email entity
     * @param emailTemplate         - email template response
     * @param appType               - application type
     */
    private EmailDTO constructUserCreationEmail(User user, String jwtToken, Map<String, String> data, EmailDTO emailDto,
            EmailTemplate emailTemplate, String appType) {
        String url = Constants.EMPTY;
        if (appType.equals(Constants.SPICE)) {
            url = appUrl;
        }
        for (EmailTemplateValue emailTemplateValue : emailTemplate.getEmailTemplateValues()) {
            if (Constants.APP_URL_EMAIL.equalsIgnoreCase(emailTemplateValue.getName())) {
                data.put(Constants.APP_URL_EMAIL, url + jwtToken);
                data.put(Constants.EMAIL, user.getUsername());
                emailTemplateValue.setValue(url + jwtToken);
            }
        }
        return userMapper.setUserCreationEmailTemplate(user, emailTemplate, emailDto, data);
    }


    /**
     * <p>
     * This method is used to construct mail for forget password trigger.
     * </p>
     *
     * @param user                  - user entity
     * @param jwtToken              - jwt token
     * @param data                  - mail content
     * @param emailDto              - email dto
     * @param emailTemplate         - email template response
     * @param appType               - application type
     */
    private EmailDTO constructForgotEmail(User user, String jwtToken, Map<String, String> data, EmailDTO emailDto,
            EmailTemplate emailTemplate, String appType) {
        String url = Constants.EMPTY;
        StringBuilder appUrlWithTime = new StringBuilder().append(url).append(jwtToken).append(Constants.EXPIRES)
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
        return userMapper.setForgotPasswordEmailTemplate(emailTemplate, mailUser, user, emailDto, data);
    }

    /**
     * <p>
     * This method is used to send mail in runnable thread.
     * </p>
     *
     * @param emailDto       - email entity
     */
    private void createOutBoundEmail(EmailDTO emailDto) {
        OutBoundEmailDTO outBoundEmailDto = modelMapper.map(emailDto, OutBoundEmailDTO.class);
        ResponseEntity<Boolean> emailResponse = notificationInterface.createOutBoundEmail(outBoundEmailDto);
        if (Boolean.FALSE.equals(emailResponse.getBody())) {
            throw new SpiceValidation(2006);
        }
    }

    /**
     * {@inheritDoc}
     */
    public User verifyJwtToken(String token) {
        User user = userRepository.findByForgetPasswordToken(token);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2007);
        }
        byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(Constants.AES_KEY_TOKEN);
        Key secretKeySpec = Keys.hmacShaKeyFor(apiKeySecretBytes);
        Claims body = Jwts.parser().verifyWith((SecretKey) secretKeySpec).build().parseSignedClaims(user.getForgetPasswordToken()).getPayload();
        if (body.getExpiration().before(new Date())) {
            Logger.logError(StringUtil.constructString(ErrorConstants.LINK_EXPIRED));
            throw new SpiceValidation(2008);
        }
        return user;
    }

    /**
     * {@inheritDoc}
     */
    public Boolean updatePassword(String token, Map<String, String> userInfo) {
        if (Objects.isNull(userInfo.get(FieldConstants.PASSWORD))) {
            throw new DataNotAcceptableException(2009);
        }
        User user = verifyJwtToken(token);
        if (!Objects.isNull(user.getPassword()) && user.getPassword().equals(userInfo.get(FieldConstants.PASSWORD))) {
            Logger.logError(StringUtil.constructString(ErrorConstants.SAME_PASSWORD));
            throw new SpiceValidation(2010);
        }
        user.setPassword(userInfo.get(FieldConstants.PASSWORD));
        userRepository.save(user);
        return Boolean.TRUE;
    }

    /**
     * {@inheritDoc}
     */
    public void changeSiteUserPassword(SearchRequestDTO request) {
        if (Objects.isNull(request) || Objects.isNull(request.getUserId())
                || Objects.isNull(request.getNewPassword())
                || request.getNewPassword().isBlank()) {
            throw new DataNotAcceptableException(2011);
        }
        User user =
                userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getUserId());
        if(Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }
        user.setPassword(request.getNewPassword());
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    public void validateUsers(List<UserRequestDTO> users) {
        boolean isValidUser = true;
        List<String> usernames = new ArrayList<>();
        List<String> phoneNumbers = new ArrayList<>();

        for (UserRequestDTO user : users) {
            if (Objects.isNull(user.getUsername())
                    || (Objects.isNull(user.getRoleIds()) || user.getRoleIds().isEmpty())
                    || Objects.isNull(user.getPhoneNumber())
                    || !user.getPhoneNumber().matches(Constants.NUMBER_REGEX)) {
                isValidUser = false;
                break;
            } else if(Objects.isNull(user.getId())) {
                usernames.add(user.getUsername());
                phoneNumbers.add(user.getPhoneNumber());
            }
        }
        if (!isValidUser) {
            throw new BadRequestException(2001);
        }
        List<User> existingUsers = userRepository.getUsersByUsernameOrPhoneNumber(usernames,phoneNumbers);
        if (!Objects.isNull(existingUsers) && !existingUsers.isEmpty()) {
            throw new SpiceValidation(2003);
        }
    }

    /**
     * {@inheritDoc}
     */
    public List<User> createUsers(List<User> users, List<Long> existingUserIds) {
        List<User> userResponse =  null;
        userResponse = userRepository.saveAll(users);
        for (User user : userResponse) {
            if (!existingUserIds.contains(user.getId())) {
                forgotPassword(user, Boolean.TRUE, UserContextHolder.getUserDto().getClient(), null);
            }
        }
        return userResponse;
    }

    /**
     * {@inheritDoc}
     */
    public List<User> createUsers(List<User> users) {
        List<User> userResponse =  null;
        userResponse = userRepository.saveAll(users);
        for (User user : userResponse) {
            forgotPassword(user, Boolean.TRUE, UserContextHolder.getUserDto().getClient(), null);
        }
        return userResponse;
    }

    /**
     * {@inheritDoc}
     */
    public List<User> saveAllUsers(List<User> users) {
        return userRepository.saveAll(users);
    }

    /**
     * {@inheritDoc}
     */
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public List<User> getUserByVillageIds(Set<Long> villageIds, Long id) {
        return userRepository.findAllByVillageIds(villageIds, id);
    }

    /**
     * {@inheritDoc}
     */
    public void addOrganizationForUsers(List<Long> linkedSupervisorIds, Organization organization) {
        List<User> peerSupervisors = userRepository.getUserByRoleOrId(Constants.ROLE_PEER_SUPERVISOR, List.of(organization.getId()), linkedSupervisorIds);     
        List<String> deletedUsers = new ArrayList<>();
        Map<Long, String> usernameIdMap = new HashMap<>();
        if (!Objects.isNull(peerSupervisors) && !peerSupervisors.isEmpty()) {
            peerSupervisors.forEach(user -> {
                if (!linkedSupervisorIds.contains(user.getId())) {
                    List<UserSupervisor> userSupervisors = userSupervisorRepository.findBySupervisorIdAndIsDeletedAndIsActive(
                            user.getId(),false, true);
                    user.getOrganizations().removeIf(org -> organization.getId().equals(org.getId()));
                    validatePeerSupervisor(userSupervisors, List.of(organization.getId()));
                    if (user.getOrganizations().isEmpty()) {
                        user.setDeleted(true);
                        user.setActive(false);
                        deletedUsers.add(user.getFhirId());
                        usernameIdMap.put(user.getId(), user.getUsername());
                        if (!userSupervisors.isEmpty()) {
                            throw new SpiceValidation(2022);
                        }
                    }
                } else if (!user.getOrganizations().stream().anyMatch(org -> organization.getId().equals(org.getId()))) {
                    user.getOrganizations().add(organization);
                }
            });
            userRepository.saveAll(peerSupervisors);
            if (!deletedUsers.isEmpty()) {
                authServiceApiInterface.deleteUsersToken(CommonUtil.getAuthToken(), CommonUtil.getClient(), usernameIdMap);
                fhirServiceApiInterface.deleteUsers(CommonUtil.getAuthToken(), CommonUtil.getClient(), deletedUsers); 
            }
        }   
        
    }

    /**
     * Validate Peer Supervisor and chw link
     *
     * @param userSupervisors List of Supervisor
     * @param tenantIds             organizationIds
     */
    private void validatePeerSupervisor(List<UserSupervisor> userSupervisors, List<Long> tenantIds) {
        Set<Long> userId = userSupervisors.stream().map(UserSupervisor::getUserId).collect(Collectors.toSet());
        List<User> userList = userRepository.findAllByRoleNamesAndTenantId(List.of(Constants.ROLE_CHW), tenantIds);
        if (userList.stream().anyMatch(userObj -> userId.contains(userObj.getId()))) {
            throw new SpiceValidation(2022);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void addPeerSupervisors(List<Long> linkedSupervisorIds, Organization organization) {
        List<User> users = userRepository.findByIdIn(linkedSupervisorIds);
        for (User user : users) {
            if (!user.getOrganizations().stream().anyMatch(org -> organization.getId().equals(org.getId()))) {
                user.getOrganizations().add(organization);
            }
        }
        userRepository.saveAll(users);
    }

    /**
     * {@inheritDoc}
     */
    public List<User> getUsersByIds(List<Long> ids) {
        List<User> users = userRepository.findByIdInAndIsDeletedAndIsActive(ids, false, true);
        return Objects.isNull(users) ? new ArrayList<>() : users;
    }

    /**
     * {@inheritDoc}
     */
    public User getUserById(Long id) {
        User user = userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(id);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }
        return user;
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO getUserDetails(Long id) {
        User user = getUserById(id);
        UserResponseDTO userResponse = modelMapper.map(user, UserResponseDTO.class);
        UserSupervisor userSupervisor = userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(id);
        if (!Objects.isNull(userSupervisor)) {
            User supervisor = userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userSupervisor.getSupervisorId());
            if (!Objects.isNull(supervisor)) {
                userResponse.setSupervisor(modelMapper.map(supervisor, UserResponseDTO.class));
            }
        }
        return userResponse;
    }

    /**
     * {@inheritDoc}
     */
    public User updateOrganizationUser(UserRequestDTO request) {
        if (Objects.isNull(request.getId())) {
            throw new DataNotAcceptableException(2013);
        }
        User existingUser = getUserById(request.getId());
        userMapper.setExistingUser(request, existingUser);

        existingUser = userRepository.save(existingUser);
        if (Objects.nonNull(existingUser.getFhirId())) {
            request.setFhirId(existingUser.getFhirId());
            fhirServiceApiInterface.updateUser(CommonUtil.getAuthToken(), CommonUtil.getClient(), request);
        }
        return existingUser;
    }

    /**
     * {@inheritDoc}
     */
    public ResponseListDTO<UserResponseDTO> getUsersByTenants(SearchRequestDTO request) {
        ResponseListDTO<UserResponseDTO> response = new ResponseListDTO<>();
        String searchTerm = request.getSearchTerm();
        if (!CommonUtil.isValidSearchData(searchTerm, Constants.USER_SEARCH_TERM)) { 
            response.setTotalCount(0L);
            return response;
        }
        Pageable pageable = Pagination.setPagination(request.getSkip(), request.getLimit(),
                    Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);
        List<Long> tenantIds =  request.isUserBased() ? UserTenantsContextHolder.get() : null;
        tenantIds = request.isTenantBased() ? List.of(request.getTenantId()) : tenantIds;
        Page<User> users = userRepository.getUsers(tenantIds, request.getCountryId(), searchTerm, pageable);

        if (!Objects.isNull(users) && !users.isEmpty()) {
            response.setData(modelMapper.map(users.stream().toList(), new TypeToken<List<UserResponseDTO>>() {}.getType()));
            response.setTotalCount(users.getTotalElements());
        }
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public Boolean unlockUser(SearchRequestDTO request) {
        if (Objects.isNull(request.getId())) {
            throw new DataNotAcceptableException(2013);
        }
        User user = getUserById(request.getId());
        if (!Boolean.TRUE.equals(user.getIsBlocked())) {
            throw new BadRequestException(2014);
        }
        user.setIsBlocked(Constants.BOOLEAN_FALSE);
        user.setInvalidLoginAttempts(Constants.ZERO);
        user.setForgetPasswordCount(Constants.ZERO);
        user.setInvalidLoginTime(null);
        user.setForgetPasswordTime(null);
        user.setActive(Constants.BOOLEAN_TRUE);
        user.setDeleted(Constants.BOOLEAN_FALSE);
        user.setBlockedDate(null);
        return !Objects.isNull(userRepository.save(user));
    }

    /**
     * {@inheritDoc}
     */
    public void createSuperAdmin(List<UserRequestDTO> usersList) {
        ModelMapper mapper = new ModelMapper();
        validateUsers(usersList);
        List<User> users = new ArrayList<>();
        usersList.stream().forEach(userRequest ->
        {
            Set<Role> roles = roleService.getRolesByIds(userRequest.getRoleIds());
            User user = mapper.map(userRequest, User.class);
            user.getRoles().addAll(roleService.getRolesByIds(userRequest.getRoleIds()));
            user.getSuiteAccess().addAll(roles.stream().map(Role::getSuiteAccessName).collect(Collectors.toSet()));
            users.add(user);
        });
        UserSelectedTenantContextHolder.set(null);
        List<User> userResponse = userRepository.saveAll(users);
        for (User user : userResponse) {
            forgotPassword(user, Boolean.TRUE, UserContextHolder.getUserDto().getClient(), null);
        }
    }

    /**
     * {@inheritDoc}
     */
    public User userProfileUpdate(UserRequestDTO user) {
        if (Objects.isNull(user.getId())) {
            throw new DataNotAcceptableException(2013);
        }
        User existingUser = getUserById(user.getId());
        if (!Objects.equals(UserContextHolder.getUserDto().getId(), user.getId())) {
            throw new SpiceValidation(2015);
        }
        userMapper.setExistingUser(user, existingUser);
        if (Objects.nonNull(existingUser.getFhirId())) {
            user.setFhirId(existingUser.getFhirId());
            fhirServiceApiInterface.updateUser(CommonUtil.getAuthToken(),
                    CommonUtil.getClient(), user);
        }
        return userRepository.save(existingUser);
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO deleteOrganizationUser(SearchRequestDTO request) {
        if (Objects.isNull(request.getId())) {
            throw new DataNotAcceptableException(2013);
        }

        List<UserSupervisor> userSupervisors = new ArrayList<>();
        User existingUser = getUserById(request.getId());
        if (existingUser.getRoles().stream()
                .anyMatch(role -> Objects.equals(Constants.ROLE_PEER_SUPERVISOR, role.getName()))) {
            userSupervisors = userSupervisorRepository.findBySupervisorIdAndIsDeletedAndIsActive(request.getId(), false,
                    true);
            if (!Objects.isNull(request.getTenantIds()) && Constants.ONE == request.getTenantIds().size()) {
                validatePeerSupervisor(userSupervisors, request.getTenantIds());
            }
        }
        existingUser.getOrganizations().removeIf(organization -> request.getTenantIds().contains(organization.getId()));
        if (existingUser.getOrganizations().isEmpty()) {
                if (!userSupervisors.isEmpty()) {
                    throw new SpiceValidation(2022);
                }
                deletePeerSupervisorLink(existingUser, request.getId());
            try {
                authServiceApiInterface.deleteUserToken(CommonUtil.getAuthToken(),
                        UserContextHolder.getUserDto().getClient(), existingUser.getUsername(), existingUser.getId());
            } catch (Exception e) {
                Logger.logError("Error while deleting token for username" + existingUser.getUsername() + "\n" +
                        e);
            }
            existingUser.setDeleted(true);
            existingUser.setActive(false);
            fhirServiceApiInterface.deleteUser(CommonUtil.getAuthToken(), CommonUtil.getClient(),
                    existingUser.getFhirId());
        } else if (request.getTenantIds().contains(existingUser.getTenantId())) {
            Organization org = existingUser.getOrganizations().stream().findFirst().get();
            if (org != null) {
                existingUser.setTenantId(org.getId());
            }
        }
        userRepository.save(existingUser);
        return new ModelMapper().map(existingUser, UserResponseDTO.class);
    }

    /**
     * Delete PeerSupervisor based on chw
     *
     * @param existingUser user Details
     * @param id           unique Id
     */
    private void deletePeerSupervisorLink(User existingUser, Long id) {
        if (existingUser.getRoles().stream().anyMatch(role -> Objects.equals(Constants.ROLE_CHW, role.getName()))) {
            List<UserSupervisor> userSupervisorsList = userSupervisorRepository.findByUserIdAndIsDeletedAndIsActive(
                    id, false, true);
            if (!Objects.isNull(userSupervisorsList) && !userSupervisorsList.isEmpty()) {
                userSupervisorsList.forEach(userSupervisor -> {
                    userSupervisor.setDeleted(true);
                    userSupervisor.setActive(false);
                });
                userSupervisorRepository.saveAll(userSupervisorsList);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    public void removeSuperAdmin(Long id) {
        if (Objects.isNull(id)) {
            throw new DataNotAcceptableException(2013);
        }
        User user = userRepository.findById(id).orElseThrow(() -> new DataNotFoundException(2003));
        if (user.isDeleted()) {
            throw new DataConflictException(2016);
        }
        user.setTenantId(Constants.LONG_ZERO);
        user.setDeleted(Constants.BOOLEAN_TRUE);
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    public void updateSuperAdmin(UserSuperAdminDto userDto) {
        if (Objects.isNull(userDto.getId())) {
            throw new DataNotAcceptableException(2013);
        }
        User user = userRepository.findById(userDto.getId()).orElseThrow(() -> new DataNotFoundException(2003));
        user.setTenantId(Constants.LONG_ZERO);
        user = userMapper.setSuperAdminUser(userDto, user);
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO validateUser(SearchRequestDTO requestData) {
        if (requestData.getEmail().isBlank()) {
            throw new DataNotAcceptableException(2017);
        }
        User user = userRepository.getUserByUsername(requestData.getEmail().toLowerCase());
        UserResponseDTO userDTO = null;
        if (!Objects.isNull(user)) {
            userDTO = modelMapper.map(user, UserResponseDTO.class);
            if (user.getRoles().stream().anyMatch(role -> Constants.ROLE_CHW.equals(role.getName()))) {
                UserSupervisor userSupervisor = userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userDTO.getId());
                if (!Objects.isNull(userSupervisor)) {
                    userDTO.setSupervisor(modelMapper.map(getUserById(userSupervisor.getSupervisorId()), UserResponseDTO.class));
                }
            }
        }
        return userDTO;
    }

    /**
     * {@inheritDoc}
     */
    public Map<Long, User> getUsersByIdsAsMap(List<Long> ids) {
        List<User> users = getUsersByIds(ids);
        Map<Long, User> usersMap = new HashMap<>();
        users.forEach(user ->{
            usersMap.put(user.getId(), user);
        });
        return usersMap;
    }

    /**
     * {@inheritDoc}
     */
    public ResponseListDTO<UserSuperAdminDto> getSuperAdminUsers(SearchRequestDTO searchRequest) {
        ResponseListDTO<UserSuperAdminDto> response = new ResponseListDTO<>();
        Pageable pageable = null;
        String searchTerm = null;
        if (!Objects.isNull(searchRequest)) {
            searchTerm = searchRequest.getSearchTerm();
            if (!CommonUtil.isValidSearchData(searchTerm, Constants.USER_SEARCH_TERM)) {
                return response;
            }
            pageable = Pagination.setPagination(searchRequest.getSkip(), searchRequest.getLimit(), Constants.UPDATED_AT,
                    Constants.BOOLEAN_FALSE);
        }
        Page<User> usersList = userRepository.getSuperAdminUsers(Constants.ROLE_SUPER_ADMIN, searchTerm,
                pageable);
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        List<UserSuperAdminDto> users = modelMapper.map(usersList.stream().toList(), new TypeToken<List<UserSuperAdminDto>>() {
        }.getType());
        response.setData(users);
        response.setTotalCount(usersList.getTotalElements());
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, List<RoleResponseDTO>> getRoleGroupes(SearchRequestDTO request) {
        return roleService.getRoleGroupes(request);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> resetUserPassword(String token, Map<String, String> userInfo) {
        if (Objects.isNull(userInfo.get(FieldConstants.PASSWORD))) {
            throw new DataNotAcceptableException(1003);
        }
        User user = verifyJwtToken(token);
        if (!Objects.isNull(user.getPassword()) && user.getPassword().equals(userInfo.get(FieldConstants.PASSWORD))) {
            Logger.logError(StringUtil.constructString(ErrorConstants.SAME_PASSWORD));
            throw new SpiceValidation(1004);
        }
        user.setPassword(userInfo.get(FieldConstants.PASSWORD));
        user.setIsBlocked(Boolean.FALSE);
        user.setBlockedDate(null);
        user.setInvalidLoginTime(null);
        user.setForgetPasswordTime(null);
        user.setInvalidLoginAttempts(Constants.ZERO);
        user.setForgetPasswordCount(Constants.ZERO);
        user.setForgetPasswordToken(null);
        userRepository.save(user);
        return Map.of(Constants.IS_PASSWORD_SET, Constants.BOOLEAN_TRUE);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> setUserPassword(String token, Map<String, String> userInfo) {
        if (Objects.isNull(userInfo.get(FieldConstants.PASSWORD))) {
            throw new DataNotAcceptableException(1003);
        }
        User user = verifyJwtToken(token);
        if (Objects.isNull(user.getPassword()) || user.getPassword().isBlank()) {
            user.setPassword(userInfo.get(FieldConstants.PASSWORD));
            user.setForgetPasswordToken(null);
            user.setIsBlocked(Boolean.FALSE);
            user.setBlockedDate(null);
            user.setInvalidLoginTime(null);
            user.setForgetPasswordTime(null);
            user.setInvalidLoginAttempts(Constants.ZERO);
            user.setForgetPasswordCount(Constants.ZERO);
            userRepository.save(user);
            return Map.of(Constants.IS_PASSWORD_SET, Constants.BOOLEAN_FALSE);
        }
        return Map.of(Constants.IS_PASSWORD_SET, Constants.BOOLEAN_TRUE);
    }

    /**
     * {@inheritDoc}
     */
    public void changeOldToNewPassword(SearchRequestDTO requestDTO) {
        if (Objects.isNull(requestDTO)
                || Objects.isNull(requestDTO.getUserId())
                || Objects.isNull(requestDTO.getNewPassword())
                || Objects.isNull(requestDTO.getOldPassword())) {
            throw new DataNotAcceptableException(1107);
        }

        if (!UserContextHolder.getUserDto().getId().equals(requestDTO.getUserId())) {
            throw new Validation(20005);
        }
        User user =
                userRepository.findById(requestDTO.getUserId()).orElseThrow(() -> new DataNotAcceptableException(2003));

        if (!user.getPassword().equals(requestDTO.getOldPassword())) {
            throw new DataConflictException(1015);
        }

        if (requestDTO.getOldPassword().equals(requestDTO.getNewPassword())) {
            Logger.logError(StringUtil.constructString(ErrorConstants.SAME_PASSWORD));
            throw new SpiceValidation(1004);
        }

        user.setPassword(requestDTO.getNewPassword());
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    public List<VillageDTO> getUserVillages(Long userId) {
        User user = getUserById(userId);
        List<VillageDTO> villages = new ArrayList<>();
        if (!Objects.isNull(user.getVillages()) && !user.getVillages().isEmpty()) {
            villages = modelMapper.map(user.getVillages(), new TypeToken<List<VillageDTO>>() {
            }.getType());
        }
        return villages;
    }

    /**
     * {@inheritDoc}
     */
    public void phoneNumberValidation(SearchRequestDTO request) {  
        User user = userRepository.findByPhoneNumberAndIsDeletedFalse(request.getPhoneNumber());
        if (!request.getPhoneNumber().matches(Constants.NUMBER_REGEX)) {
            throw new BadRequestException(2019);
        }
        if (!Objects.isNull(user) && !user.getId().equals(request.getId())) {
            throw new DataConflictException(2018);   
        }
    }

    /**
     * {@inheritDoc}
     */
    public List<UserResponseDTO> getPeerSupervisor(List<Long> tenantIds) {
        List<Long> childTenantIds = new ArrayList<>();
        Map<Long, List<Long>> tenants = organizationUtil.getParentChildTenantMap();
        tenantIds.forEach(tenantId -> {
            childTenantIds.addAll(tenants.get(tenantId));
        });
        List<UserResponseDTO> peerSupervisors = getPeerSupervisorByTenants(childTenantIds);
        return peerSupervisors;
    }

    /**
     * {@inheritDoc}
     */
    public List<UserResponseDTO> getPeerSupervisorByTenants(List<Long> tenantIds) {
        List<User> peerSupervisors = userRepository.getUsersByRoleName(Constants.ROLE_PEER_SUPERVISOR, tenantIds);
        return modelMapper.map(peerSupervisors, new TypeToken<List<UserResponseDTO>>() {
            }.getType());
    }

    /**
     * {@inheritDoc}
     */
    public List<UserResponseDTO> getAllMobileUsers() {
        return mapUsersToUserResponseDTO(userRepository.findAllBySuiteAccess(UserContextHolder.getUserDto().getClient()));
    }

    /**
     * {@inheritDoc}
     */
    public List<UserResponseDTO> getAllUsersByTenantId(SearchRequestDTO request) {
        if(Objects.isNull(request.getTenantId())) {
            throw new DataNotFoundException(1108);
        }
        return mapUsersToUserResponseDTO(userRepository.findAllByTenantId(List.of(request.getTenantId())));
    }

    /**
     * Map a list of User entities to a list of UserResponseDTOs.
     * It iterates over each User in the list, creates a new UserResponseDTO, sets the corresponding fields,
     * and then adds the UserResponseDTO to the list of UserResponseDTOs.
     *
     * @param users A list of User entities that need to be converted to UserResponseDTOs.
     * @return A list of UserResponseDTOs corresponding to the input list of Users.
     */
    private List<UserResponseDTO> mapUsersToUserResponseDTO(List<User> users){
        List<UserResponseDTO> userResponseDTOs = new ArrayList<>();
        for (User user : users) {
            UserResponseDTO userResponseDTO = new UserResponseDTO();
            userResponseDTO.setId(user.getId());
            userResponseDTO.setUsername(user.getUsername());
            userResponseDTO.setPhoneNumber(user.getPhoneNumber());
            
            userResponseDTO.setFirstName(user.getFirstName());
            userResponseDTO.setLastName(user.getLastName());
            userResponseDTO.setFhirId(user.getFhirId());
            userResponseDTO.setRoles(user.getRoles());
            userResponseDTO.setOrganizations(user.getOrganizations());
            userResponseDTOs.add(userResponseDTO);
        }
        return userResponseDTOs;
    } 
    
    /**
     * {@inheritDoc}
     */
    public void deleteOrganizationUsers(SearchRequestDTO request) {
        List<User> users = userRepository.findByOrganizations_IdAndIsDeletedAndIsActive(request.getTenantId(), false, true);
        List<String> fhirUsers = new ArrayList<>();
        List<UserSupervisor> userSupervisorList = new ArrayList<>();
        if (!Objects.isNull(users) && !users.isEmpty()) {
            users.forEach(user -> {
                user.getOrganizations().removeIf(organization -> organization.getId().equals(request.getTenantId()));
                if (user.getOrganizations().isEmpty()) {
                    user.setActive(false);
                    user.setDeleted(true);
                    getPeerLinkedSupervisor(user, user.getId(), userSupervisorList);
                    fhirUsers.add(user.getFhirId());
                } else if (user.getTenantId().equals(request.getTenantId())) {
                    Organization org = user.getOrganizations().stream().findFirst().get();
                    if (org != null) {
                        user.setTenantId(org.getId());
                    }
                }
            });
            userRepository.saveAll(users);
            Map<Long, String> usernameIdMap = new HashMap<>();
            users.forEach(user -> {
                usernameIdMap.put(user.getId(), user.getUsername());
            });
            authServiceApiInterface.deleteUsersToken(CommonUtil.getAuthToken(), CommonUtil.getClient(), usernameIdMap);
            fhirServiceApiInterface.deleteUsers(CommonUtil.getAuthToken(), CommonUtil.getClient(), fhirUsers);
            userSupervisorRepository.saveAll(userSupervisorList);
        }
    }

    /**
     * Get List of LinkedSupervisor for the chw
     * @param existingUser user Details
     * @param id unique Id
     * @param userSupervisors List of users
     */
    private void getPeerLinkedSupervisor(User existingUser, Long id,
                                         List<UserSupervisor> userSupervisors) {
        if (existingUser.getRoles().stream().anyMatch(role -> Objects.equals(Constants.ROLE_CHW, role.getName()))) {
            List<UserSupervisor> userSupervisorsList = userSupervisorRepository.findByUserIdAndIsDeletedAndIsActive(
                    id, false, true);
            if (!Objects.isNull(userSupervisorsList) && !userSupervisorsList.isEmpty()) {
                userSupervisorsList.forEach(userSupervisor -> {
                    userSupervisor.setDeleted(true);
                    userSupervisor.setActive(false);
                });
                userSupervisors.addAll(userSupervisorsList);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO getUserProfile() {
        ModelMapper mapper = new ModelMapper();
        User user = getUserById(UserContextHolder.getUserDto().getId());
        UserResponseDTO userResponse = mapper.map(user, UserResponseDTO.class);
        List<Role> userRoles = user.getRoles().stream().sorted((role2, role1) -> Long.compare(role1.getLevel(), role2.getLevel())).toList();
        Set<Role> roles = new HashSet<>();
        String client = CommonUtil.getClient();
        for (Role userRole: userRoles) {
            if (Objects.equals(client, userRole.getSuiteAccessName())) {
                roles.add(userRole);
            }
        }
        userResponse.setRoles(roles);
        return userResponse;
    }

    /**
     * {@inheritDoc}
     *
     */
    public void validatePeerSupervisors(SearchRequestDTO request) {
        if (Objects.nonNull(request.getIds()) && !request.getIds().isEmpty()) {
            List<UserSupervisor> userSupervisors = userSupervisorRepository
                    .findBySupervisorIdInAndIsDeletedAndIsActive(request.getIds(),
                            false, true);
            validatePeerSupervisor(userSupervisors, List.of(request.getTenantId()));
        }
    }

   /**
    * {@inheritDoc}
    */
    private void sendForgetPasswordSms(User user, String jwtToken) {
        SMSTemplate smsTemplate = notificationInterface.getSmsTemplateValues(Constants.FORGOT_PASSWORD_USER).getBody();
        String body = smsTemplate.getBody();
        StringBuilder appUrlWithTime = new StringBuilder().append(appUrl).append(jwtToken).append(Constants.EXPIRES)
                .append(ZonedDateTime.now(ZoneId.of(FieldConstants.UTC)).plusMinutes(forgotPasswordtimeLimitInMinutes)
                        .toInstant().toEpochMilli())
                .append(Constants.RESET_PASSWORD);
        String shortUrl = shortenUrl(appUrlWithTime.toString());
        String url = smsResetUrl + shortUrl;
        Map<String, String> data = new HashMap<>();
        smsTemplate.getSmsTemplateValues().stream().forEach(templateValue -> {
            if (Constants.URL.equals(templateValue.getKey())) {
                data.put(templateValue.getKey(), url);
            }
        });
        body = StringUtil.parseEmailTemplate(body, data);
        SmsDTO smsDto = new SmsDTO(body, user.getPhoneNumber(), user.getTenantId(), user.getId());
        notificationInterface.saveOutBoundSMS(List.of(smsDto));
    }

    /**
     * <p>
     * Encode the original url and reduce to short url.
     * </p>
     * @param url - Contains original url
     * @return - Return encoded short url.
     */
    private String shortenUrl(String url) {
      UUID uuid = UUID.randomUUID();
      String encodedUrl = Base64.getUrlEncoder().encodeToString((uuid.toString()+System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8));
      String shortUrl = encodedUrl.substring(0, urlLength);
      redisTemplate.opsForValue().set(shortUrl, url, Duration.ofMinutes(forgotPasswordtimeLimitInMinutes));
      return shortUrl;
    }

    /**
     * {@inheritDoc}
     */
    public String getPasswordResetUrl(String url) {
        String originalUrl = redisTemplate.opsForValue().get(url);
        if(originalUrl == null) {
            throw new DataNotFoundException(2025);
        }
        return originalUrl;
    }
}
