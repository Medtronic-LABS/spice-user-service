package com.mdtlabs.coreplatform.userservice.service.impl;

import java.security.Key;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.crypto.spec.SecretKeySpec;
import javax.transaction.Transactional;
import javax.xml.bind.DatatypeConverter;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.AuthenticationFilter;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.constants.cfr.CfrConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.EmailDTO;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrUserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.RoleDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.SiteListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CultureRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OutBoundEmailDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PaginateDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserSuperAdminDto;
import com.mdtlabs.coreplatform.common.model.entity.EmailTemplate;
import com.mdtlabs.coreplatform.common.model.entity.EmailTemplateValue;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.repository.TimezoneRepository;
import com.mdtlabs.coreplatform.common.service.UserTokenService;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.DateUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.common.util.StringUtil;
import com.mdtlabs.coreplatform.userservice.CfrApiInterface;
import com.mdtlabs.coreplatform.userservice.NotificationApiInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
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
    private AuthenticationFilter authenticationFilter;
    
    @Autowired
    private NotificationApiInterface notificationApiInterface;
    
    @Autowired
    private OrganizationService organizationService;
    
    @Autowired
    private RoleService roleService;
    
    @Autowired
    private TimezoneRepository timezoneRepository;
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserTokenService userTokenService;

    @Autowired
    private CfrApiInterface cfrApiInterface;

    @Value("${app.email-app-url}")
    private String appUrl;

    @Value("${app.cfr-email-app-url}")
    private String cfrAppUrl;

    @Value("${app.forget-password-count-limit}")
    private int forgotPasswordCountLimit;
    
    @Value("${app.forgot-password-time-limit-in-minutes}")
    private int forgotPasswordtimeLimitInMinutes;
    
    @Value("${app.page-count}")
    private int gridDisplayValue;
    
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

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    public User addUser(User user) {
        User updatedUser = null;
        if (!user.getRoles().isEmpty()) {
            if (Objects.isNull(user.getId()) || Constants.ZERO == user.getId()) {
                if (null != userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(user.getUsername())) {
                    throw new SpiceValidation(1009);
                }
                user.setForgetPasswordCount(Constants.ZERO);
                user.setUsername(user.getUsername().toLowerCase());
                updatedUser = userRepository.save(user);
                forgotPassword(updatedUser.getUsername(), updatedUser, Boolean.TRUE, Constants.SPICE);
            } else {
                updatedUser = userRepository.save(user);
            }
            return updatedUser;
        }
        throw new SpiceValidation(1007);
    }

    /**
     * {@inheritDoc}
     */
    public List<User> getUsers(int pageNumber) {
        Pageable pageable = PageRequest.of(pageNumber - Constants.ONE, gridDisplayValue);
        Page<User> users = userRepository.getUsers(Boolean.TRUE, pageable);
        return Objects.nonNull(users) ? users.stream().toList() : Collections.emptyList();
    }

    /**
     * {@inheritDoc}
     */
    public User updateUser(User user) {
        if (Objects.isNull(user.getId())) {
            throw new DataNotAcceptableException(1016);
        }
        User existingUser = getUserById(user.getId());
        if (!Objects.equals(UserContextHolder.getUserDto().getId(), user.getId())) {
            throw new SpiceValidation(1104);
        }
        userMapper.setExistingUser(user, existingUser);
        return userRepository.save(existingUser);       
    }

    /**
     * {@inheritDoc}
     */
    public boolean deleteUserById(long userId) {
        UserDTO userDto = UserContextHolder.getUserDto();
        if (null != userDto.getRoles()) {
            User user = getUserById(userId);
            if (null != user) {
                user.setActive(Boolean.FALSE);
                user.setDeleted(Boolean.TRUE);
                user.setOrganizations(null);
                user.setUpdatedBy(userDto.getId());
                userRepository.save(user);
                userTokenService.deleteUserTokenByUserName(user.getUsername(), user.getId());
                return Boolean.TRUE;
            }
            return  Boolean.FALSE;
        }
        throw new SpiceValidation(1011);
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
    public User getUserDetailsById(long userId) {
        User user = userRepository.getUserDetailsById(userId);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(1010);
        }
        return user;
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
    public List<UserOrganizationDTO> getUsersByTenantIds(List<Long> tenantIds) {
        List<User> users = userRepository.findUsersByTenantIds(tenantIds, Boolean.TRUE);
        List<UserOrganizationDTO> userDtos = null;
        if (!Objects.isNull(users)) {
            userDtos = modelMapper.map(users, new TypeToken<List<UserOrganizationDTO>>() {
            }.getType());
        }
        return userDtos;
    }

    /**
     * {@inheritDoc}
     */
    public void validateUsers(List<String> requestUsers) {
        if (requestUsers.isEmpty()) {
            List<User> validatedUsers = userRepository.findByUsernameInAndIsDeletedFalse(requestUsers);
            if (!Objects.isNull(validatedUsers) && !validatedUsers.isEmpty()) {
                throw new DataConflictException(1103);
            }  
        }
    }

    /**
     * {@inheritDoc}
     */
    public Boolean forgotPassword(String emailId, User user, boolean isFromCreation, String appType) {
        user = (null == user) ? userRepository.getUserByUsername(emailId, Boolean.TRUE) : user;
        if (null != user) {
            if (Objects.isNull(appType) || appType.isEmpty()) {
                throw new BadRequestException(3013);
            }
            boolean forgotPasswordLimitExceed = checkForgotPasswordLimitExceed(user, isFromCreation);
            if (Boolean.TRUE.equals(user.getIsBlocked())) {
                Logger.logError(StringUtil.constructString(ErrorConstants.ERROR_ACCOUNT_DISABLED));
                throw new BadCredentialsException(ErrorConstants.ERROR_ACCOUNT_DISABLED);
            }
            if (!forgotPasswordLimitExceed) {
                String jwtToken = null;
                try {
                    jwtToken = forgotPasswordTokenCreation(user);
                    sendEmail(user, jwtToken, isFromCreation, appType);
                    user.setForgetPasswordToken(jwtToken);
                    userRepository.save(user);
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
        return jwtBuilder.setId(String.valueOf(user.getId()))
                .setExpiration(Date.from(ZonedDateTime.now().plusHours(Constants.TWENTY_FOUR).toInstant()))
                .setIssuedAt(Date.from(ZonedDateTime.now().toInstant())).setIssuer(Constants.ISSUER).compact();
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
    public void sendEmail(User user, String jweToken, boolean isFromCreation, String appType) {
        try {      
            ResponseEntity<EmailTemplate> emailTemplateResponse = notificationApiInterface.getEmailTemplate(
                    (isFromCreation ? Constants.NEW_USER_CREATION : Constants.FORGOT_PASSWORD_USER), appType);
            if (null == emailTemplateResponse.getBody()) {
                throw new SpiceValidation(3010);
            } else {
                EmailDTO emailDto = new EmailDTO();
                Map<String, String> data = new HashMap<>();
                if (isFromCreation) {
                    emailDto = constructUserCreationEmail(user, jweToken, data, emailDto,
                            emailTemplateResponse.getBody(), appType);
                } else {
                    emailDto = constructForgotEmail(user, jweToken, data, emailDto, emailTemplateResponse.getBody(),
                            appType);
                }
                createOutBoundEmail(emailDto);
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
     * @param emailTemplate         - email template response
     * @param appType               - application type
     */
    private EmailDTO constructUserCreationEmail(User user, String jwtToken, Map<String, String> data, EmailDTO emailDto,
            EmailTemplate emailTemplate, String appType) {
        String url = "";
        if (Constants.SPICE.equals(appType)) {
            url = appUrl;
        }
        for (EmailTemplateValue emailTemplateValue : emailTemplate.getEmailTemplateValues()) {
            if (Constants.APP_URL_EMAIL.equalsIgnoreCase(emailTemplateValue.getName())) {
                data.put(Constants.APP_URL_EMAIL, url + jwtToken);
                data.put(Constants.EMAIL, user.getUsername());
                emailTemplateValue.setValue(appUrl + jwtToken);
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
        String url = "";
        switch (appType) {
            case Constants.SPICE -> url = appUrl;
            case CfrConstants.CFR -> url = cfrAppUrl;
            default -> {break;}
        }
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
     * @param notificationIp - notification info
     * @param emailDto       - email entity
     */
    private void createOutBoundEmail(EmailDTO emailDto) {
        OutBoundEmailDTO outBoundEmailDto = modelMapper.map(emailDto, OutBoundEmailDTO.class);
        ResponseEntity<Boolean> emailResponse = notificationApiInterface.createOutBoundEmail(outBoundEmailDto);
        if (!Boolean.TRUE.equals(emailResponse.getBody())) {
            throw new SpiceValidation(3011);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.getUserByUsername(username, Boolean.TRUE);
        Set<GrantedAuthority> grantedAuthorities = new HashSet<>();
        user.getRoles().stream().forEach(role -> grantedAuthorities.add(new SimpleGrantedAuthority(role.getName())));
        return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(),
                grantedAuthorities);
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
        int forgotPasswordCount = user.getForgetPasswordCount();
        Date forgotPasswordTime = DateUtil.formatDate(user.getForgetPasswordTime());
        Date currentDate = DateUtil.formatDate(new Date());
        long getDateDiffInMinutes = DateUtil.getDateDiffInMinutes(forgotPasswordTime, currentDate);
        if (getDateDiffInMinutes >= forgotPasswordtimeLimitInMinutes) {
            user.setForgetPasswordTime(currentDate);
            user.setForgetPasswordCount(Constants.ONE);
            user.setIsBlocked(Boolean.FALSE);
        } else {
            if (Constants.ZERO == forgotPasswordCount) {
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

    /**
     * {@inheritDoc}
     */
    public void clearApiPermissions() {
        authenticationFilter.apiPermissionMap.clear();
    }

    /**
     * <p>
     * This method is used to generate secret key.
     * </p>
     *
     * @return Key - secret key
     */
    private Key secretKeySpecCreation() {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(Constants.AES_KEY_TOKEN);
        return new SecretKeySpec(apiKeySecretBytes, signatureAlgorithm.getJcaName());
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
            redRiskUserUpdate(existingUser, isRedRisk);
        }
        userMapper.setExistingUser(user, existingUser);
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

        existingUser.getOrganizations().removeIf(organization -> Objects.equals(organization.getId(), tenantId));
        if (existingUser.getOrganizations().isEmpty()) {
            userTokenService.deleteUserTokenByUserName(existingUser.getUsername(),
                existingUser.getId());
            existingUser.setDeleted(Constants.BOOLEAN_TRUE);
        } else {
            Organization org = existingUser.getOrganizations().stream().findFirst().orElse(null);
            if (org != null) {
                existingUser.setTenantId(org.getId());
            }
        }
        userRepository.save(existingUser);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public UserListDTO validateUser(RequestDTO requestData) {
        if (requestData.getEmail().isBlank()) {
            throw new DataNotAcceptableException(5003);
        }
        User user = userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail());
        UserListDTO userDTO = null;
        if (!Objects.isNull(user)) {
            if (!Objects.isNull(requestData.getParentOrganizationId()) && (user.getOrganizations().stream()
                .map(Organization::getId).toList().contains(requestData.getIgnoreTenantId()))) {
                throw new DataConflictException(1103);
            }
            if (!Objects.isNull(requestData.getParentOrganizationId())) {
                organizationService.validateParentOrganization(requestData.getParentOrganizationId(), user);
            }
            userDTO = modelMapper.map(user, UserListDTO.class);
            if (Constants.SPICE_EMR_ROLES.values().contains(userDTO.getDefaultRoleName())) {
                throw new BadRequestException(1105);
            }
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
        Role role = roleService.getRoleByName(Constants.ROLE_SUPER_ADMIN);
        if (Objects.isNull(role)) {
            throw new DataNotFoundException(2005);
        }
        Map<String, Object> responseMap = new HashMap<>();
        Pageable pageable = null;
        String searchTerm = null;
        if (!Objects.isNull(searchRequest)) {
            searchTerm = searchRequest.getSearchTerm();
            if (!CommonUtil.isValidSearchData(searchTerm, Constants.USER_SEARCH_TERM)) {
                return Map.of(Constants.TOTAL_COUNT, Constants.ZERO, Constants.USER_DATA, new ArrayList<>());
            }
            pageable = Pagination.setPagination(searchRequest.getSkip(), searchRequest.getLimit(), Constants.UPDATED_AT,
                    Constants.BOOLEAN_FALSE);

        }
        List<User> users = null;
        if (Objects.isNull(pageable)) {
            users = userRepository.searchSuperAdminUsers(role.getId(), searchTerm);
        } else {
            Page<User> usersList = userRepository.searchSuperAdminUsersWithPagination(role.getId(), searchTerm,
                pageable);
            if (!Objects.isNull(usersList)) {
                if (Constants.ZERO == searchRequest.getSkip()) {
                    responseMap.put(Constants.TOTAL_COUNT,
                        (Constants.ZERO == searchRequest.getSkip()) ? usersList.getTotalElements() : null);
                }
                users = usersList.stream().toList();
            }  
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
        if (user.isDeleted()) {
            throw new DataConflictException(5004);
        }
        user.setDeleted(Constants.BOOLEAN_TRUE);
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
        user = userMapper.setSuperAdminUser(userDto, user);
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
        List<User> users = userRepository.findUsersByTenantIds(tenantIds, !isActive);
        if (!users.isEmpty()) {
            users.stream().forEach(user -> user.setActive(isActive));
            users = userRepository.saveAll(users);
        }
        return null != users;
    }

    /**
     * {@inheritDoc}
     */
    public ResponseListDTO<UserListDTO> searchUser(SearchRequestDTO requestDto) {
        ResponseListDTO<UserListDTO> response = new ResponseListDTO<>();
        String searchTerm = requestDto.getSearchTerm().strip();
        if (!CommonUtil.isValidSearchData(searchTerm, Constants.USER_SEARCH_TERM)) {
            response.setTotalCount(0L);
            return response;
        }
        Organization organization = organizationService.getOrganizationById(requestDto.getTenantId());
        Page<User> users = null;
        Map<String, List<Long>> childIds;
        if (!Objects.isNull(organization)) {
            childIds = organizationService.getChildOrganizations(requestDto.getTenantId(), organization.getFormName());
            List<Long> tenantIds = childIds.values().stream().flatMap(List::stream).collect(Collectors.toList());
            tenantIds.add(requestDto.getTenantId());
            Pageable pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit(),
                Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);
            users = userRepository.searchUsersByTenantIds(tenantIds, searchTerm,
                    requestDto.getUserType(), pageable);
        }
        if (!Objects.isNull(users) && !users.isEmpty()) {
            response.setData(modelMapper.map(users.stream().toList(), new TypeToken<List<UserListDTO>>(){}.getType()));
            response.setTotalCount(users.getTotalElements());
        }
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public Map<Long, User> getUserByIds(Set<Long> ids) {
        List<User> users = userRepository.findByIdIn(ids);
        Map<Long, User> userMap = new HashMap<>();
        users.stream().forEach(user -> userMap.put(user.getId(), user));
        return userMap;
    }

    /**
     * {@inheritDoc}
     */
    public List<User> getUserByRoleName(String roleName) {
        return userRepository.getUsersByRoleName(roleName);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> verifySetPassword(String token) {
        validateToken(token);
        Boolean isPasswordSet = Constants.BOOLEAN_FALSE;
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
        if (!Boolean.TRUE.equals(user.getIsBlocked())) {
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
        List<UserDTO> lockedUsersDtos = new ArrayList<>();
        if (!CommonUtil.isValidSearchData(searchTerm, Constants.USER_SEARCH_TERM)) {
            return Map.of(Constants.COUNT, Constants.ZERO, Constants.DATA, lockedUsersDtos);
        }
        Pageable pageable = Pagination.setPagination(requestObject.getSkip(), requestObject.getLimit(),
                Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);
        List<User> lockedUsers;
        List<Long> tenantIdList;
        int totalCount = 0;
        if (null == requestObject.getTenantId()) {
            lockedUsers = userRepository.getBlockedUsers(searchTerm, pageable);
            totalCount = userRepository.getBlockedUsersCount(searchTerm);
            lockedUsersDtos = modelMapper.map(lockedUsers, new TypeToken<List<UserOrganizationDTO>>() {
            }.getType());
        }else {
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
        return Map.of(Constants.COUNT, totalCount, Constants.DATA, lockedUsersDtos);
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
        User user = validateToken(token);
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
        User user = validateToken(token);
        if (!Objects.isNull(user.getPassword()) && user.getPassword().equals(userInfo.get(FieldConstants.PASSWORD))) {
            Logger.logError(StringUtil.constructString(ErrorConstants.SAME_PASSWORD));
            throw new SpiceValidation(1012);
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
     */
    public void redRiskUserUpdate(User existingUser, boolean isRedRisk) {
        boolean isRedRiskUser = existingUser.getRoles().stream()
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

    /**
     * {@inheritDoc}
     */
    public void createSuperAdmin(List<User> usersList) {
        validateUsers(usersList.stream().map(User::getUsername).toList());
        Role role = roleService.getRoleByName(Constants.ROLE_SUPER_ADMIN);
        usersList.stream().forEach(user -> {
        	user.getRoles().add(role);
			user.setTenantId(null);
        });
        List<User> userResponse = userRepository.saveAll(usersList);
        for (User user : userResponse) {
            forgotPassword(user.getUsername(), user, Boolean.TRUE, Constants.SPICE);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void addUsers(List<User> users, List<String> newUsernames) {
        List<User> userResponse = userRepository.saveAll(users);
        for (User user : userResponse) {
            if (!Objects.isNull(newUsernames) && newUsernames.contains(user.getUsername())) {
                forgotPassword(user.getUsername(), user, Boolean.TRUE, Constants.SPICE);
            }
        }
    }

    /**
     * <p>
     * This method used to validate the token
     * </p>
     *
     * @param token 
     * @return User valid user
     */
    private User validateToken(String token) {
        User user = userRepository.findByForgetPasswordToken(token);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(3012);
        }
        user.setForgetPasswordToken(null);
        Key secretKeySpec = secretKeySpecCreation();
        Claims body = Jwts.parser().setSigningKey(secretKeySpec).parseClaimsJws(token).getBody();

        if (ZonedDateTime.ofInstant(body.getExpiration().toInstant(), ZoneId.of(FieldConstants.UTC))
                .isBefore(ZonedDateTime.now(ZoneId.of(FieldConstants.UTC)))) {
            Logger.logError(StringUtil.constructString(ErrorConstants.LINK_EXPIRED));
            throw new SpiceValidation(3009);
        }
        return user;
    }

    /**
     * {@inheritDoc}
     */    
    public List<User> getUserListByRole(CommonRequestDTO requestDto) {
        List<String> roleNames = Objects.isNull(requestDto.getRoleNames()) 
                ? new ArrayList<>(Arrays.asList(Constants.ROLE_PROVIDER, Constants.ROLE_PHYSICIAN_PRESCRIBER)) 
                        : requestDto.getRoleNames() ;
    	Set<Role> siteUserRoles = roleService
                .getRolesByName(roleNames);
    	List<Long> roleIds = new ArrayList<>();
    	for(Role role: siteUserRoles) {
    		roleIds.add(role.getId());
    	}
    	return userRepository.findUsersByRoleIdS(roleIds, requestDto.getTenantId(), requestDto.getSearchTerm());
    }

    /**
     * {@inheritDoc}
     */  
    public void updateCulture(CultureRequestDTO requestDTO) {
        User user = userRepository.findById(requestDTO.getUserId()).orElseThrow(() -> new DataNotFoundException(1010));
        user.setCultureId(requestDTO.getCultureId());
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RoleDTO> getUserRolesByUserId(Long userId) {
        Set<Role> roles = userRepository.findRolesById(userId);
        return roles.isEmpty() ? new ArrayList<>() :
                roles.stream().map(role -> new ModelMapper().map(role, RoleDTO.class)).toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getUserList(CfrRequestDTO requestDTO) {
        if (Objects.isNull(requestDTO.getCountryId())) {
            throw new BadRequestException(1003);
        }
        long countryId = requestDTO.getCountryId();
        String searchTerm = Objects.isNull(requestDTO.getSearchTerm()) || requestDTO.getSearchTerm().isBlank() ?
                null : requestDTO.getSearchTerm().strip().toLowerCase();
        Pageable pageable = Pagination.setPagination(requestDTO.getSkip(), requestDTO.getLimit(), Constants.UPDATED_AT,
                Constants.BOOLEAN_FALSE);
        Page<Map<String, Object>> users = userRepository.findUsers(countryId, searchTerm, pageable);
        List<CfrUserListDTO> cfrUserListDTOs = users.stream().map(userList -> {
            CfrUserListDTO cfrUserListDTO = new ModelMapper().map(userList, CfrUserListDTO.class);
            if (Objects.nonNull(userList.get("user"))) {
                User user = (User) userList.get("user");
                String applicationName = (String) userList.get("applicationName");
                cfrUserListDTO.setId(user.getId());
                cfrUserListDTO.setEmail(user.getUsername());
                cfrUserListDTO.setFirstName(user.getFirstName());
                cfrUserListDTO.setLastName(user.getLastName());
                cfrUserListDTO.setIsAssigned(isAssignedUser(user, applicationName));
                cfrUserListDTO.setIsQuicksightUser(isQuicksightUser(user));
            }
            return cfrUserListDTO;
        }).toList();
        long totalCount = users.getTotalElements();
        return Map.of(Constants.DATA, cfrUserListDTOs, Constants.COUNT, totalCount);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<SiteListDTO> getSiteList(CfrRequestDTO requestDTO) {
        if (Objects.isNull(requestDTO.getId())) {
            throw new BadRequestException(1000);
        }
        return modelMapper.map(userRepository.findSiteListByUserId(requestDTO.getId()),
                new org.modelmapper.TypeToken<List<SiteListDTO>>() {
                }.getType());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void assignRole(CfrRequestDTO requestDTO) {
        if (Objects.isNull(requestDTO.getId())) {
            throw new BadRequestException(1000);
        }
        boolean isRoleRemoved = Objects.nonNull(requestDTO.getIsRoleRemoved()) ? requestDTO.getIsRoleRemoved() :
                Constants.BOOLEAN_FALSE;
        boolean isQuicksightRoleAssign = Objects.nonNull(requestDTO.getIsQuicksightRoleAssign())
                ? requestDTO.getIsQuicksightRoleAssign() : Constants.BOOLEAN_FALSE;
        boolean isQuicksightRoleRemove = Objects.nonNull(requestDTO.getIsQuicksightRoleRemove())
                ? requestDTO.getIsQuicksightRoleRemove() : Constants.BOOLEAN_FALSE;

        Map<String, Object> userApplicationName = userRepository.findUserAndOrganizationByUserId(requestDTO.getId());
        User user = (User) userApplicationName.get("user");
        String applicationName = (String) userApplicationName.get("applicationName");
        Role role = null;
        if (isQuicksightRoleAssign) {
            assignQuicksightRole(user, Constants.BOOLEAN_TRUE);
            return;
        } else if (isQuicksightRoleRemove) {
            assignQuicksightRole(user, Constants.BOOLEAN_FALSE);
            return;
        } else if (Constants.REGION.equalsIgnoreCase(applicationName)) {
            role = roleService.getRoleByName(Constants.ROLE_EMR_REGION_ADMIN);
        } else if (Constants.ACCOUNT.equalsIgnoreCase(applicationName)) {
            role = roleService.getRoleByName(Constants.ROLE_EMR_ACCOUNT_ADMIN);
        } else if (Constants.OPERATING_UNIT.equalsIgnoreCase(applicationName)) {
            role = roleService.getRoleByName(Constants.ROLE_EMR_OPERATING_UNIT_ADMIN);
        } else if (Constants.SITE.equalsIgnoreCase(applicationName)) {
            role = roleService.getRoleByName(Constants.ROLE_EMR_SITE_ADMIN);
            updateSitesUser(requestDTO, user, role);
            return;
        }
        if (!isRoleRemoved) {
            Logger.logInfo("Added EMR admin role to the user");
            user.getRoles().add(role);
        } else {
            Logger.logInfo("Removed EMR admin role from the user");
            user.getRoles().remove(role);
            if (user.getRoles().isEmpty()) {
                Logger.logWarn("The user has no role, so the user has been deleted");
                user.setDeleted(Constants.BOOLEAN_TRUE);
            }
        }
        userRepository.save(user);
    }

    /**
     * <p>
     * Update the user's organization based on the user and tenant ids.
     * </p>
     *
     * @param requestDTO {@link CfrRequestDTO} contains the user id, siteTenants, etc.
     * @param user The {@link User} to update.
     * @param role The {@link Role} to update in user.
     */
    private void updateSitesUser(CfrRequestDTO requestDTO, User user, Role role) {
        List<Long> siteTenants = Objects.isNull(
                requestDTO.getSiteTenants()) ? new ArrayList<>() : requestDTO.getSiteTenants();
        List<Long> removedSiteTenants = Objects.isNull(requestDTO.getRemovedSites()) ? new ArrayList<>() :
                requestDTO.getRemovedSites();
        Set<Organization> userOrganizations = user.getOrganizations();
        List<Long> tenantIds = new ArrayList<>();
        tenantIds.addAll(siteTenants);
        tenantIds.addAll(removedSiteTenants);
        List<Organization> organizations = organizationService.getOrganizationsByIds(tenantIds);
        organizations.forEach(organization -> {
            if (siteTenants.contains(organization.getId())) {
                userOrganizations.add(organization);
            } else if (removedSiteTenants.contains(organization.getId())) {
                userOrganizations.remove(organization);
            }
        });
        if (userOrganizations.isEmpty()) {
            Logger.logInfo("Removed EMR Site admin role from the user");
            user.getRoles().remove(role);
            Logger.logWarn("The user has no organization, so the user has been deleted.");
            user.setDeleted(Constants.BOOLEAN_TRUE);
        } else {
            Logger.logInfo("Added EMR Site admin role to the user");
            user.getRoles().add(role);
        }
        user.setOrganizations(userOrganizations);
        userRepository.save(user);
    }

    /**
     * <p>
     * Checks if the user is assigned to the role based on the given application name.
     * </p>
     *
     * @param user The {@link User} to check.
     * @param applicationName Application name of the organization.
     * @return true if the user is assigned to the role otherwise false.
     */
    private boolean isAssignedUser(User user, String applicationName) {
        String roleName;
        if (Objects.isNull(applicationName) || applicationName.isEmpty()) {
            return Constants.BOOLEAN_FALSE;
        }
        if (Constants.REGION.equalsIgnoreCase(applicationName)) {
            roleName = Constants.ROLE_EMR_REGION_ADMIN;
        } else if (Constants.ACCOUNT.equalsIgnoreCase(applicationName)) {
            roleName = Constants.ROLE_EMR_ACCOUNT_ADMIN;
        } else if (Constants.OPERATING_UNIT.equalsIgnoreCase(applicationName)) {
            roleName = Constants.ROLE_EMR_OPERATING_UNIT_ADMIN;
        } else if (Constants.SITE.equalsIgnoreCase(applicationName)) {
            roleName = Constants.ROLE_EMR_SITE_ADMIN;
        } else {
            return Constants.BOOLEAN_FALSE;
        }
        return user.getRoles().stream().anyMatch(role -> role.getName().equalsIgnoreCase(roleName));
    }

    /**
     * <p>
     * Assign the Quicksight role to the user and register the user in Quicksight.
     * </p>
     *
     * @param user the user to be assigned.
     * @param isQuicksightAssign determines whether the user assign or removed for the role.
     */
    private void assignQuicksightRole(User user, boolean isQuicksightAssign) {
        Role role = roleService.getRoleByName(Constants.ROLE_EMR_QUICKSIGHT_ADMIN);
        if (isQuicksightAssign) {
            Logger.logInfo("Added EMR Quicksight admin role to the user");
            user.getRoles().add(role);
            cfrApiInterface.registerQuicksightUserByUsername(CommonUtil.getAuthToken(),
                    UserSelectedTenantContextHolder.get(), user.getUsername());
        } else {
            Logger.logInfo("Removed EMR Quicksight admin role to the user");
            user.getRoles().remove(role);
            cfrApiInterface.deleteQuicksightUserByUsername(CommonUtil.getAuthToken(),
                    UserSelectedTenantContextHolder.get(), user.getUsername());
            if (user.getRoles().isEmpty()) {
                Logger.logWarn("The user has no role, so the user has been deleted");
                user.setDeleted(Constants.BOOLEAN_TRUE);
            }
        }
        userRepository.save(user);
    }
    /**
     * <p>
     * Checks if the user is assigned to the EMR_QUICKSIGHT_ADMIN.
     * </p>
     *
     * @param user The {@link User} to check.
     * @return true if the user is assigned to the role otherwise false.
     */
    private boolean isQuicksightUser(User user) {
        if (!user.getRoles().isEmpty()) {
            return user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.ROLE_EMR_QUICKSIGHT_ADMIN));
        }
        return Constants.BOOLEAN_FALSE;
    }
}
