package com.mdtlabs.coreplatform.userservice.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HexFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.commonservice.apiinterface.AuthServiceApiInterface;
import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.ErrorConstants;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.OrganizationUtil;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.exception.UnauthorizedException;
import com.mdtlabs.coreplatform.commonservice.common.exception.InvalidPathException;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CommonRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.EmailDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OutBoundEmailDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.AdminServiceApiResponse;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResponseListDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaKormiLinkStatusDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SmsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SupersetDeleteRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SupersetLoginRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SupersetUserRequestDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserFhirSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserOrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.BranchDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserBranchDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserChiefdomDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDistrictDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserSuperAdminDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserVillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.VillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Culture;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Designation;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.EmailTemplate;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.SMSTemplate;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserResyncRequest;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Branch;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserBranch;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserChiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserDistrict;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserDivision;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserSupervisor;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.TenantBaseEntity;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserToken;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;
import com.mdtlabs.coreplatform.commonservice.common.repository.UserTokenRepository;
import com.mdtlabs.coreplatform.commonservice.common.util.DateUtil;
import com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials;
import com.mdtlabs.coreplatform.commonservice.common.util.Pagination;
import com.mdtlabs.coreplatform.commonservice.common.util.StringUtil;
import com.mdtlabs.coreplatform.userservice.apiinterface.AdminServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.FhirServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.NotificationInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.OfflineServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.ShortUrlInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.SupersetUserURIInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.model.DeactivatedHealthFacilityUser;
import com.mdtlabs.coreplatform.userservice.model.DistrictDTO;
import com.mdtlabs.coreplatform.userservice.model.RequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UpazilaDTO;
import com.mdtlabs.coreplatform.userservice.model.BranchUsersReportRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncFreezeOutcome;
import com.mdtlabs.coreplatform.userservice.model.ResyncFreezeRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncListRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncRequestDetailsDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncScope;
import com.mdtlabs.coreplatform.userservice.model.UserRoleSummaryDTO;
import com.mdtlabs.coreplatform.userservice.repository.UserResyncRequestRepository;
import org.springframework.dao.DataIntegrityViolationException;
import com.mdtlabs.coreplatform.userservice.repository.BranchRepository;
import com.mdtlabs.coreplatform.userservice.repository.specification.BranchReportFilterCriteria;
import com.mdtlabs.coreplatform.userservice.repository.specification.BranchSpecification;
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.DeactivatedHealthfacilityUserRepository;
import com.mdtlabs.coreplatform.userservice.repository.DistrictRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserBranchRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDistrictRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDivisionRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.repository.UsersWithSuperAdminsNativeQueryParams;
import com.mdtlabs.coreplatform.userservice.repository.UserSupervisorRepository;
import com.mdtlabs.coreplatform.userservice.repository.SkProgramOrganizerRepository;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.SkProgramOrganizer;
import com.mdtlabs.coreplatform.userservice.repository.VillageRepository;
import com.mdtlabs.coreplatform.userservice.service.OrganizationService;
import com.mdtlabs.coreplatform.userservice.util.UserNormalizationUtil;
import com.mdtlabs.coreplatform.userservice.util.GeoEnrichmentUtil;
import com.mdtlabs.coreplatform.userservice.util.UserTransactionExecutor;
import com.mdtlabs.coreplatform.userservice.util.UserTransactionExecutor.Association;
import com.mdtlabs.coreplatform.userservice.util.LogSanitizer;
import com.mdtlabs.coreplatform.userservice.util.PersistentSessionRevoker;
import com.mdtlabs.coreplatform.userservice.service.RoleService;
import com.mdtlabs.coreplatform.userservice.service.UserService;
import com.mdtlabs.coreplatform.userservice.service.geoscope.GeoScopeService;
import com.mdtlabs.coreplatform.userservice.service.geoscope.MultiDistrictAdminUserPolicy;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScope;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScopeResolver;

/**
 * <p>
 * This service class contain all the business logic for user module and perform
 * all the user operation here.
 * </p>
 *
 * @author Karthick Murugesan created on Jan 11, 2024
 */
@Service
public class UserServiceImpl implements UserService {

    @Value("${app.password-hashing-enabled:false}")
    private boolean passwordHashingEnabled;

    @Value("${app.email-app-url}")
    private String appUrl;

    @Value("${app.app-version}")
    private String appVersion;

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

    @Value("${app.shorten-app-token}")
    private String shortenUrlToken;

    @Value("${app.shorten-app}")
    private String shortenApp;

    @Value("${app.environment:}")
    private String environment;

    private ModelMapper modelMapper = new ModelMapper();

    private final UserRepository userRepository;
    private final NotificationInterface notificationInterface;
    private final AuthServiceApiInterface authServiceApiInterface;
    private final FhirServiceApiInterface fhirServiceApiInterface;
    private final UserSupervisorRepository userSupervisorRepository;
    private final UserMapper userMapper;
    private final RoleService roleService;
    private final OrganizationUtil organizationUtil;
    private final RedisTemplate<String, String> redisTemplate;
    private final OrganizationService organizationService;
    private final UserTokenRepository userTokenRepository;
    private final ShortUrlInterface shortUrlInterface;
    private final SupersetUserURIInterface supersetUserURIInterface;
    private final VillageRepository villageRepository;
    private final OfflineServiceApiInterface offlineServiceApiInterface;
    private final AdminServiceApiInterface adminApiInterface;
    private final DeactivatedHealthfacilityUserRepository deactivatedHealthfacilityUserRepository;
    private final UserBranchRepository userBranchRepository;
    private final UserDistrictRepository userDistrictRepository;
    private final UserChiefdomRepository userChiefdomRepository;
    private final UserDivisionRepository userDivisionRepository;
    private final BranchRepository branchRepository;
    private final DistrictRepository districtRepository;
    private final ChiefdomRepository chiefdomRepository;
    private final GeoEnrichmentUtil geoEnrichmentUtil;
    private final GeoScopeService geoScopeService;
    private final SkProgramOrganizerRepository skProgramOrganizerRepository;
    private final UserTransactionExecutor userTransactionExecutor;
    private final PersistentSessionRevoker persistentSessionRevoker;
    private final UserResyncRequestRepository userResyncRequestRepository;
    private final MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy;

    private final int urlLength = 10;

    /** Caps the created-user id list in the bulk-create log line; the total count is always logged. */
    static final int MAX_LOGGED_USER_IDS = 20;

    /**
     * Everything {@code UserResponseDTO} reads from a {@link User}.
     */
    private static final Association[] RESPONSE_ASSOCIATIONS = Association.values();

    /**
     * The associations the list responses built by {@code mapUsersToUserResponseDTO} read from a {@link User}.
     */
    private static final Association[] LIST_RESPONSE_ASSOCIATIONS = {Association.ROLES, Association.ORGANIZATIONS,
            Association.INSIGHT_ORGANIZATIONS, Association.REPORT_ORGANIZATIONS};

    /**
     * Says that the response is going out with an empty Shasthya Shebika list only because the admin-service lookup
     * failed, not because the Shasthya Kormi has none assigned. The caller cannot tell those two apart from the
     * payload, so the distinction only exists here (UHIS-2990). Carries the affected user ids so the degraded users
     * can be identified, and the cause so the failure can be alerted on.
     */
    private static final String SHASTHYA_SHEBIKAS_UNAVAILABLE_WARNING =
            "Shasthya Shebikas unavailable from admin-service, returning an empty list for SK user(s): %s. Cause: %s";

    public UserServiceImpl(AdminServiceApiInterface adminApiInterface,
                           UserRepository userRepository, NotificationInterface notificationInterface,
                           AuthServiceApiInterface authServiceApiInterface, FhirServiceApiInterface fhirServiceApiInterface,
                           UserSupervisorRepository userSupervisorRepository, UserMapper userMapper, RoleService roleService,
                           OrganizationUtil organizationUtil, RedisTemplate<String, String> redisTemplate,
                           @Lazy OrganizationService organizationService,
                           UserTokenRepository userTokenRepository, ShortUrlInterface shortUrlInterface,
                           SupersetUserURIInterface supersetUserURIInterface, VillageRepository villageRepository,
                           OfflineServiceApiInterface offlineServiceApiInterfac, DeactivatedHealthfacilityUserRepository deactivatedHealthfacilityUserRepository,
                           UserBranchRepository userBranchRepository, UserDistrictRepository userDistrictRepository,
                           UserChiefdomRepository userChiefdomRepository, UserDivisionRepository userDivisionRepository,
                           BranchRepository branchRepository,
                           DistrictRepository districtRepository, ChiefdomRepository chiefdomRepository,
                           GeoEnrichmentUtil geoEnrichmentUtil, GeoScopeService geoScopeService,
                           SkProgramOrganizerRepository skProgramOrganizerRepository,
                           UserTransactionExecutor userTransactionExecutor,
                           PersistentSessionRevoker persistentSessionRevoker,
                           UserResyncRequestRepository userResyncRequestRepository,
                           MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy) {
        this.adminApiInterface = adminApiInterface;
        this.userRepository = userRepository;
        this.notificationInterface = notificationInterface;
        this.authServiceApiInterface = authServiceApiInterface;
        this.fhirServiceApiInterface = fhirServiceApiInterface;
        this.userSupervisorRepository = userSupervisorRepository;
        this.userMapper = userMapper;
        this.roleService = roleService;
        this.organizationUtil = organizationUtil;
        this.redisTemplate = redisTemplate;
        this.organizationService = organizationService;
        this.userTokenRepository = userTokenRepository;
        this.shortUrlInterface = shortUrlInterface;
        this.supersetUserURIInterface = supersetUserURIInterface;
        this.villageRepository = villageRepository;
        this.offlineServiceApiInterface = offlineServiceApiInterfac;
        this.deactivatedHealthfacilityUserRepository = deactivatedHealthfacilityUserRepository;
        this.userBranchRepository = userBranchRepository;
        this.userDistrictRepository = userDistrictRepository;
        this.userChiefdomRepository = userChiefdomRepository;
        this.userDivisionRepository = userDivisionRepository;
        this.branchRepository = branchRepository;
        this.districtRepository = districtRepository;
        this.chiefdomRepository = chiefdomRepository;
        this.geoEnrichmentUtil = geoEnrichmentUtil;
        this.geoScopeService = geoScopeService;
        this.skProgramOrganizerRepository = skProgramOrganizerRepository;
        this.userTransactionExecutor = userTransactionExecutor;
        this.persistentSessionRevoker = persistentSessionRevoker;
        this.userResyncRequestRepository = userResyncRequestRepository;
        this.multiDistrictAdminUserPolicy = multiDistrictAdminUserPolicy;
    }

    @Value("${superset-enable}")
    private Boolean supersetEnable;

    @Value("${app.superset-login-username:}")
    private String supersetUsername;

    @Value("${app.superset-login-password:}")
    private String supersetPassword;

    /**
     * {@inheritDoc}
     */
    @Transactional
    public User createUser(User user, boolean needToValidate) {
        if (user != null) {
            storeSuppliedPassword(user);
        }
        if (needToValidate) {
            validateUser(user);
            userRepository.save(user);
            applyVillageEffectiveFrom(user);
            forgotPassword(user, Boolean.TRUE, UserContextHolder.getUserDto().getClient(), null);
        } else {
            userRepository.save(user);
            applyVillageEffectiveFrom(user);
        }
        return user;
    }

    private void applyVillageEffectiveFrom(User user) {
        if (user.getId() != null && user.getVillageEffectiveFrom() != null) {
            userRepository.updateActiveVillageEffectiveFrom(user.getId(), user.getVillageEffectiveFrom());
        }
    }

    /**
     * <p>
     * Validates the provided {@link User} object for necessary fields and uniqueness in the system.
     * This method checks if the user object is not null, has a username, has at least one role, has a valid phone number
     * according to the defined regex, and ensures the username or phone number does not already exist in the system.
     * If any validation fails, an appropriate exception is thrown.
     * </p>
     *
     * @param user The {@link User} object to validate.
     * @throws BadRequestException if the user object fails validation checks for nullability, roles, or phone number format.
     * @throws SpiceValidation     if the username or phone number already exists in the system.
     */
    private void validateUser(User user) {
        if (user == null || user.getUsername() == null) {
            throw new BadRequestException(2001);
        }
    
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            throw new BadRequestException(2001);
        }
    
        String phone = user.getPhoneNumber();
        if (phone == null || phone.isBlank() || !phone.matches(Constants.NUMBER_REGEX)) {
            throw new BadRequestException(2001);
        }
    
        String email = user.getEmail();
        if (email != null && !email.isBlank() && !CommonUtil.validateEmail(email)) {
            throw new BadRequestException(2033);
        }
    
        user.setUsername(UserNormalizationUtil.normalizeToLowerCase(user.getUsername()));
        if (email != null) {
            user.setEmail(UserNormalizationUtil.normalizeToLowerCase(email));
        }
    
        User existingUser =
            userRepository.getUserByUsernameOrPhoneNumberOrEmail(
                user.getUsername(), phone, user.getEmail(), user.getCountryCode()
            );
    
        if (existingUser != null) {
            throw new SpiceValidation(2002);
        }
    }
    

    /**
     * <p>
     * Attempts to reset a user's password by generating a new JWT token.
     * This method checks if the user has exceeded the limit for password reset attempts within a given timeframe.
     * If the limit is not exceeded, it generates a new JWT token for password reset, saves it to the user's profile,
     * and sends an email with the token. If any part of this process fails, it logs the error and returns false.
     * If the user is null, it immediately returns true, assuming no action is needed.
     * </p>
     *
     * @param user           The {@link User} object for which the password reset is being attempted.
     * @param isFromCreation A boolean flag indicating if the password reset request is part of the user creation process.
     * @param appType        The type of application requesting the password reset, used to customize the email content.
     * @return Boolean indicating the success of the password reset attempt. Returns true if the process is successful
     * or if the user object is null (indicating no action needed), and false if the password reset limit is exceeded
     * or if an error occurs during the process.
     */
    private Boolean forgotPassword(User user, boolean isFromCreation, String appType, String client) {
        if (null != user) {

            boolean forgotPasswordLimitExceed = checkForgotPasswordLimitExceed(user, isFromCreation);
            if (forgotPasswordLimitExceed) {
                Logger.logWarn(StringUtil.constructString(ErrorConstants.PASSWORD_RESET_ERROR_MESSAGE));
                throw new ForbiddenException(20007);
            } else {
                String resetToken = null;
                // Tracks which step was in flight when the catch below fires, so a failure can be pinned
                // to a stage (token/short-url, SMS, email, save) without attaching the raw throwable.
                String stage = "token creation";
                try {
                    resetToken = newResetToken();
                    // Only the hash is stored; the raw token travels in the emailed/SMS link.
                    user.setForgetPasswordShortToken(hashResetToken(resetToken));
                    user.setForgetPasswordTokenExpiresAt(DateUtil.addMinutesToCurrentDate(forgotPasswordtimeLimitInMinutes));
                    user.setShortenUrl(getShortenUrl(resetToken));
                    if (Constants.CLIENT_SPICE_MOBILE.equals(client)) {
                        stage = "SMS notification";
                        sendForgetPasswordSms(user);
                    }
                    stage = "email notification";
                    sendEmail(user, resetToken, isFromCreation, appType);
                    stage = "save";
                    userRepository.save(user);
                    return Boolean.TRUE;
                } catch (Exception exception) {
                    // userId, the failing stage and a sanitised cause chain: never the username/email/phone
                    // or a downstream response body, but enough class/frame detail to find the throw site.
                    Logger.logError(String.format("[FORGOT-PWD] Exception for userId: %s, stage: %s, error: %s",
                            user.getId(), stage,
                            LogSanitizer.safeCauseChain(exception, user.getUsername(), user.getEmail(), user.getPhoneNumber())));
                }
            }
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * <p>
     * Checks if the user has exceeded the limit for password reset attempts within a specified timeframe.
     * This method increments the user's password reset attempt count and compares it against a predefined limit.
     * If the count exceeds the limit within the specified timeframe, the user's attempt count is reset, and the method returns true,
     * indicating the limit has been exceeded. Otherwise, it updates the user's attempt count and time of the last attempt.
     * </p>
     *
     * @param user           The {@link User} object whose password reset attempts are being checked.
     * @param isFromCreation A boolean flag indicating if the check is part of the user creation process.
     * @return Boolean True if the password reset attempt limit has been exceeded, false otherwise.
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
     * {@inheritDoc}
     */
    public Boolean forgetPassword(String username, String appType, String type, String client) {
        if (username != null) {
            username = username.trim();
        }
        User user;
        if (username.matches(Constants.NUMBER_REGEX)) {
            user = userRepository.findByPhoneNumberAndIsDeletedFalse(username);
        } else if (looksLikeEmail(username)) {
            // Look up by email first (email column); fallback to username for legacy data where email was in username
            user = userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(username);
            if (user == null) {
                user = userRepository.getUserByUsername(username);
            }
        } else {
            user = userRepository.getUserByUsername(username);
        }
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }
        return forgotPassword(user, Boolean.FALSE, appType, client);
    }

    /**
     * Returns true if the string has the form of an email (local-part@domain).
     */
    private static boolean looksLikeEmail(String s) {
        if (s == null || s.isBlank()) {
            return false;
        }
        int at = s.indexOf('@');
        return at > 0 && at < s.length() - 1 && s.indexOf('.', at + 1) > at + 1;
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
     * <p>
     * Constructs an email for user creation.
     * This method prepares the email content for new user creation notifications. It dynamically generates the email
     * content based on the provided user details, JWT token, and application type. The method updates the email data map
     * with specific values such as the application URL and the user's email address. It leverages an {@link EmailTemplate}
     * to format the email content appropriately.
     * </p>
     *
     * @param user          The {@link User} entity for whom the email is being constructed.
     * @param jwtToken      The JWT token to be included in the email for authentication or action purposes.
     * @param data          A map holding key-value pairs for dynamic content replacement in the email template.
     * @param emailDto      The {@link EmailDTO} object that will be populated with the email content.
     * @param emailTemplate The {@link EmailTemplate} defining the structure and content of the email.
     * @param appType       The type of application (e.g., SPICE) to customize the email content accordingly.
     * @return The populated {@link EmailDTO} with the constructed email content.
     */
    private EmailDTO constructUserCreationEmail(User user, String jwtToken, Map<String, String> data, EmailDTO emailDto,
                                                EmailTemplate emailTemplate, String appType) {
        populateBaseEmailData(user, data);
        return userMapper.setUserCreationEmailTemplate(user, emailTemplate, emailDto, data, Boolean.FALSE);
    }

    /**
     * <p>
     * Constructs an email for the password reset process.
     * This method prepares the email content for password reset notifications by dynamically generating the email content
     * based on the provided user details, JWT token, and application type. It updates the email data map with specific values
     * such as the application URL with the token and the expiration time. It leverages an {@link EmailTemplate} to format
     * the email content appropriately.
     * </p>
     *
     * @param user          The {@link User} entity for whom the email is being constructed.
     * @param jwtToken      The JWT token to be included in the email for authentication or action purposes.
     * @param data          A map holding key-value pairs for dynamic content replacement in the email template.
     * @param emailDto      The {@link EmailDTO} object that will be populated with the email content.
     * @param emailTemplate The {@link EmailTemplate} defining the structure and content of the email.
     * @param appType       The type of application (e.g., SPICE) to customize the email content accordingly.
     * @return The populated {@link EmailDTO} with the constructed email content.
     */
    private EmailDTO constructForgotEmail(User user, String jwtToken, Map<String, String> data, EmailDTO emailDto,
                                          EmailTemplate emailTemplate, String appType) {
        populateBaseEmailData(user, data);
        return userMapper.setForgotPasswordEmailTemplate(emailTemplate, mailUser, user, emailDto, data);
    }

    private void populateBaseEmailData(User user, Map<String, String> data) {
        data.put(Constants.APP_URL_EMAIL, user.getShortenUrl());
        data.put(Constants.NAME, StringUtil.concatString(user.getFirstName(), Constants.SPACE, user.getLastName()));
        String emailForTemplate = (user.getEmail() != null && !user.getEmail().isBlank())
                ? user.getEmail() : user.getUsername();
        data.put(Constants.EMAIL, emailForTemplate);
    }

    /**
     * <p>
     * Sends an outbound email.
     * This method is responsible for sending the constructed email to the intended recipient. It maps the {@link EmailDTO}
     * to an {@link OutBoundEmailDTO} and makes a call to an external service to send the email. If the external service
     * indicates failure, a {@link SpiceValidation} exception is thrown.
     * </p>
     *
     * @param emailDto The {@link EmailDTO} containing the email content and recipient information.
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
        User user = userRepository.findByForgetPasswordShortTokenAndIsDeletedFalseAndIsActiveTrue(
                hashResetToken(token));
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2007);
        }
        Date expiresAt = user.getForgetPasswordTokenExpiresAt();
        if (Objects.isNull(expiresAt) || !expiresAt.after(new Date())) {
            Logger.logError(StringUtil.constructString(ErrorConstants.LINK_EXPIRED));
            throw new ForbiddenException(2008);
        }
        return user;
    }

    /**
     * {@inheritDoc}
     */
    public Boolean updatePassword(String token, Map<String, String> userInfo) {
        User user = requireNewPassword(token, userInfo, 2009, 2010);
        setPassword(user, userInfo.get(FieldConstants.PASSWORD));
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
        assertAccessibleToMultiDistrictAdmin(request.getUserId());

        boolean isSuperUser =
            userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                    request.getUserId(),
                    Constants.ROLE_SUPER_USER);

        if (isSuperUser) {
            throw new DataNotAcceptableException(2012);
        }

        User user =
                userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getUserId());
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }
        setPassword(user, request.getNewPassword());
        userRepository.save(user);
    }

    /**
     * Validates the list of users (e.g. for health facility / region creation).
     * Ensures roleIds, username, phoneNumber and email are present and valid for new users.
     * Duplicate check: detects duplicates only among new users within the request and between
     * new users and existing users (in request or in DB via getUsersByUsernameOrPhoneNumber and
     * findUsersByEmailInIgnoreCaseAndIsDeletedFalse for email).
     * Duplicate username/phone/email within the request for existing users only is not checked.
     */
    public void validateUsers(List<UserRequestDTO> users) {
        boolean isValidUser = true;
        String validationFailureReason = null;
        int failingUserIndex = -1;
        List<String> usernames = new ArrayList<>();
        List<String> phoneNumbers = new ArrayList<>();
        List<String> uniqueUsernames = new ArrayList<>();
        List<String> uniquePhoneNumbers = new ArrayList<>();
        List<String> emailsToCheck = new ArrayList<>();
        List<String> uniqueEmails = new ArrayList<>();
        Logger.logInfo(String.format("[validateUsers] Entry: users=%s", users == null ? "null" : "size=" + users.size()));
        if (Objects.nonNull(users) && !users.isEmpty()) {
            for (int i = 0; i < users.size(); i++) {
                UserRequestDTO user = users.get(i);
                boolean isNewUser = Objects.isNull(user.getId());
                boolean validRoleIds = user.getRoleIds() != null && !user.getRoleIds().isEmpty();
                if (!validRoleIds) {
                    validationFailureReason = "roleIds is null or empty";
                    failingUserIndex = i;
                    isValidUser = false;
                    Logger.logError(String.format("[validateUsers] Validation failed at user[%d]: %s (roleIds=%s)",
                            i, validationFailureReason, user.getRoleIds()));
                    break;
                }
                if (isNewUser) {
                    String username = user.getUsername();
                    String phoneNumber = user.getPhoneNumber() != null ? user.getPhoneNumber().trim() : null;
                    boolean validUsername = username != null && !username.isBlank();
                    boolean validPhone = phoneNumber != null && !phoneNumber.isBlank()
                            && phoneNumber.matches(Constants.NUMBER_REGEX);
                    if (!validUsername) {
                        validationFailureReason = "username is null or blank";
                        failingUserIndex = i;
                        isValidUser = false;
                        Logger.logError(String.format("[validateUsers] Validation failed at user[%d]: %s",
                                i, validationFailureReason));
                        break;
                    }
                    if (!validPhone) {
                        // category and length only, never the digits
                        String phoneProblem = "non-numeric";
                        if (phoneNumber == null) {
                            phoneProblem = "missing";
                        } else if (phoneNumber.isBlank()) {
                            phoneProblem = "blank";
                        }
                        validationFailureReason = String.format("phoneNumber invalid: reason=%s, length=%d",
                                phoneProblem, phoneNumber == null ? 0 : phoneNumber.length());
                        failingUserIndex = i;
                        isValidUser = false;
                        Logger.logError(String.format("[validateUsers] Validation failed at user[%d]: %s (NUMBER_REGEX=%s)",
                                i, validationFailureReason, Constants.NUMBER_REGEX));
                        break;
                    }
                    usernames.add(username.trim());
                    phoneNumbers.add(phoneNumber);
                } else {
                    if (user.getUsername() != null && !user.getUsername().isBlank()) {
                        uniqueUsernames.add(user.getUsername());
                    }
                    if (user.getPhoneNumber() != null && !user.getPhoneNumber().trim().isBlank()) {
                        uniquePhoneNumbers.add(user.getPhoneNumber().trim());
                    }
                }
                if (!isNewUser) {
                    continue;
                }
                String username = user.getUsername() != null ? user.getUsername().trim() : null;
                String phone = user.getPhoneNumber() != null ? user.getPhoneNumber().trim() : null;
                if ((username != null && !uniqueUsernames.isEmpty() && uniqueUsernames.contains(username))
                        || (phone != null && !uniquePhoneNumbers.isEmpty() && uniquePhoneNumbers.contains(phone))) {
                    throw new DataConflictException(2026);
                }
                if (username != null) {
                    uniqueUsernames.add(username);
                }
                if (phone != null) {
                    uniquePhoneNumbers.add(phone);
                }
                // Duplicate email check (email column only): within request and against DB
                String email = user.getEmail() != null ? user.getEmail().trim() : null;
                if (email != null && !email.isBlank()) {
                    String emailLower = UserNormalizationUtil.normalizeToLowerCase(email);
                    if (uniqueEmails.contains(emailLower)) {
                        throw new DataConflictException(2026);
                    }
                    uniqueEmails.add(emailLower);
                    emailsToCheck.add(emailLower);
                }
            }
        }
        if (!isValidUser) {
            Logger.logError(String.format("[validateUsers] Throwing BadRequestException(2001): reason=%s, failingUserIndex=%d, usersSize=%d",
                    validationFailureReason, failingUserIndex, users == null ? 0 : users.size()));
            throw new BadRequestException(2001);
        }
        if (usernames.isEmpty() && phoneNumbers.isEmpty() && emailsToCheck.isEmpty()) {
            return;
        }
        if (!emailsToCheck.isEmpty()) {
            List<User> existingUsersByEmail = userRepository.findUsersByEmailInIgnoreCaseAndIsDeletedFalse(emailsToCheck);
            if (!existingUsersByEmail.isEmpty()) {
                throw new SpiceValidation(2003);
            }
        }
        List<User> existingUsers = userRepository.getUsersByUsernameOrPhoneNumber(usernames, phoneNumbers);
        users.stream()
                .filter(userObj -> Objects.isNull(userObj.getId()))
                .forEach(userObj -> {
                    String username = userObj.getUsername();
                    String phone = userObj.getPhoneNumber() != null ? userObj.getPhoneNumber().trim() : null;
                    String countryCode = userObj.getCountryCode();
                    List<User> filteredUsers = existingUsers.stream()
                            .filter(user -> (phone != null && Objects.equals(user.getPhoneNumber(), phone)
                                    && Objects.equals(user.getCountryCode(), countryCode))
                                    || (username != null && username.equals(user.getUsername())))
                            .collect(Collectors.toList());
                    if (!filteredUsers.isEmpty()) {
                        throw new SpiceValidation(2003);
                    }
                });
    }

    /**
     * {@inheritDoc}
     */
    public List<User> createUsers(List<User> users, List<Long> existingUserIds) {
        // hashing is deliberately outside the transaction: Argon2id costs 19 MiB and tens of milliseconds per user,
        // which must not hold a database connection open across a bulk create
        users.forEach(this::storeSuppliedPassword);
        // the caller is not transactional, so the organizations and roles it put on the new users are detached; they
        // are reloaded inside this transaction because a new user cascades persist to them. forgotPassword calls the
        // notification service, so it stays outside the transaction
        List<User> userResponse = userTransactionExecutor.write(() -> {
            attachManagedReferences(users);
            return userRepository.saveAll(users);
        });
        for (User user : userResponse) {
            if (!existingUserIds.contains(user.getId())) {
                forgotPassword(user, Boolean.TRUE, UserContextHolder.getUserDto().getClient(), null);
            }
        }
        return userResponse;
    }

    /**
     * <p>
     * Replaces the organizations and roles of every new user (no id yet) with instances that are managed by the current
     * transaction. {@code User.organizations}, {@code User.roles} and the insight/report organizations cascade
     * {@code PERSIST}, so persisting a new user that holds detached ones fails with "detached entity passed to persist".
     * Existing users are left alone: they are merged, which accepts detached instances. Each organization is loaded
     * once and all roles in one query, however many users share them. Must run inside a transaction.
     * </p>
     *
     * @param users the users about to be saved
     */
    private void attachManagedReferences(List<User> users) {
        List<User> newUsers = users.stream().filter(user -> Objects.isNull(user.getId())).toList();
        if (newUsers.isEmpty()) {
            return;
        }
        List<Long> roleIds = newUsers.stream().filter(user -> Objects.nonNull(user.getRoles()))
                .flatMap(user -> user.getRoles().stream()).map(Role::getId).distinct().toList();
        Map<Long, Role> managedRoles = roleIds.isEmpty() ? Map.of() : roleService.getRoleMap(roleIds);
        Map<Long, Organization> managedOrganizations = new HashMap<>();
        for (User user : newUsers) {
            if (Objects.nonNull(user.getRoles())) {
                user.setRoles(user.getRoles().stream().map(role -> managedRoles.getOrDefault(role.getId(), role))
                        .collect(Collectors.toCollection(HashSet::new)));
            }
            if (Objects.nonNull(user.getOrganizations())) {
                user.setOrganizations(user.getOrganizations().stream()
                        .map(organization -> getManagedOrganization(organization, managedOrganizations))
                        .collect(Collectors.toCollection(HashSet::new)));
            }
            if (Objects.nonNull(user.getInsightUserOrganization())) {
                user.setInsightUserOrganization(user.getInsightUserOrganization().stream()
                        .map(organization -> getManagedOrganization(organization, managedOrganizations))
                        .collect(Collectors.toCollection(ArrayList::new)));
            }
            if (Objects.nonNull(user.getReportUserOrganization())) {
                user.setReportUserOrganization(user.getReportUserOrganization().stream()
                        .map(organization -> getManagedOrganization(organization, managedOrganizations))
                        .collect(Collectors.toCollection(ArrayList::new)));
            }
        }
    }

    /**
     * Returns the managed instance of the organization, loading it on first use only.
     *
     * @param organization the detached organization
     * @param cache        the organizations already loaded in this transaction, by id
     * @return the managed organization
     * @throws DataNotFoundException if the organization no longer exists
     */
    private Organization getManagedOrganization(Organization organization, Map<Long, Organization> cache) {
        return cache.computeIfAbsent(organization.getId(), id -> {
            Organization managedOrganization = organizationService.getOrganizationById(id);
            if (Objects.isNull(managedOrganization)) {
                throw new DataNotFoundException(1001);
            }
            return managedOrganization;
        });
    }

    /**
     * {@inheritDoc}
     */
    public List<User> createUsers(List<User> users) {
        List<User> userResponse = null;
        Logger.logInfo(String.format("[CREATE-USERS] Saving %d users", users.size()));
        users.forEach(this::storeSuppliedPassword);
        userResponse = userRepository.saveAll(users);
        List<Long> savedIds = userResponse.stream().map(User::getId).toList();
        int loggedIds = Math.min(savedIds.size(), MAX_LOGGED_USER_IDS);
        Logger.logInfo(String.format("[CREATE-USERS] Saved %d users: ids=%s%s", savedIds.size(),
                savedIds.subList(0, loggedIds),
                savedIds.size() > loggedIds ? String.format(" (+%d more)", savedIds.size() - loggedIds) : ""));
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
    @Override
    public List<User> getShasthyaKormiUsersByVillageIds(List<Long> villageIds, Long excludeUserId) {
        if (Objects.isNull(villageIds) || villageIds.isEmpty() || Objects.isNull(excludeUserId)) {
            return new ArrayList<>();
        }
        Set<Long> distinctVillageIds = villageIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (distinctVillageIds.isEmpty()) {
            return new ArrayList<>();
        }
        return userTransactionExecutor.loadUsers(() -> userRepository.findActiveShasthyaKormiUsersByVillageIdsAndTenant(
                distinctVillageIds, Constants.ROLE_SHASTIYA_KORMI, excludeUserId), Association.VILLAGES);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<User> getProgramOrganizersByVillageIds(List<Long> villageIds) {
        if (Objects.isNull(villageIds) || villageIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> distinctVillageIds = villageIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (distinctVillageIds.isEmpty()) {
            return new ArrayList<>();
        }
        return userTransactionExecutor.loadUsers(() -> userRepository.findActiveProgramOrganizerUsersByVillageIds(
                distinctVillageIds, Constants.ROLE_PROGRAM_ORGANIZER), Association.VILLAGES);
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * Linking status is resolved in one query over the whole candidate list rather than per SK.
     * Only open rows count as linked: a closed row is history, and a marker row has no
     * {@code skId} so it never appears in the lookup at all.
     * </p>
     *
     * <p>
     * Villages are deliberately not loaded. The response carries none, and the client re-fetches
     * this list whenever the union selection changes, so pruning its selection is "drop anything no
     * longer in the list" rather than anything that needs per-SK geography.
     * </p>
     */
    @Override
    @Transactional(readOnly = true)
    public List<ShasthyaKormiLinkStatusDTO> getShasthyaKormiLinkStatus(List<Long> villageIds) {
        if (Objects.isNull(villageIds) || villageIds.isEmpty()) {
            return List.of();
        }
        Set<Long> distinctVillageIds = villageIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (distinctVillageIds.isEmpty()) {
            return List.of();
        }
        List<User> candidates = userRepository.findActiveShasthyaKormiUsersByVillageIds(
                distinctVillageIds, Constants.ROLE_SHASTIYA_KORMI);
        if (candidates.isEmpty()) {
            return List.of();
        }
        List<Long> candidateIds = candidates.stream().map(User::getId).toList();
        Map<Long, Long> poIdBySkId = skProgramOrganizerRepository
                .findBySkIdInAndEffectiveToIsNull(candidateIds).stream()
                .collect(Collectors.toMap(SkProgramOrganizer::getSkId, SkProgramOrganizer::getPoId,
                        (first, second) -> first));
        return candidates.stream()
                .map(candidate -> new ShasthyaKormiLinkStatusDTO(candidate.getId(), candidate.getFirstName(),
                        candidate.getLastName(), poIdBySkId.get(candidate.getId())))
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserFhirSummaryDTO> getUsersByFhirIds(List<String> fhirIds) {
        if (Objects.isNull(fhirIds) || fhirIds.isEmpty()) {
            return List.of();
        }
        List<String> distinctFhirIds = fhirIds.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .distinct()
                .toList();
        if (distinctFhirIds.isEmpty()) {
            return List.of();
        }
        return userRepository.findByFhirIdInAndIsDeletedFalseWithRoles(distinctFhirIds).stream()
                .map(this::toUserFhirSummary)
                .toList();
    }

    private UserFhirSummaryDTO toUserFhirSummary(User user) {
        UserFhirSummaryDTO summary = new UserFhirSummaryDTO();
        summary.setId(user.getId());
        summary.setFhirId(user.getFhirId());
        summary.setFirstName(user.getFirstName());
        summary.setLastName(user.getLastName());
        summary.setRoleName(resolveAssessmentHistoryRoleName(user));
        summary.setRoleCode(resolveAssessmentHistoryRoleCode(user));
        return summary;
    }

    private String resolveAssessmentHistoryRoleCode(User user) {
        if (Objects.isNull(user.getRoles()) || user.getRoles().isEmpty()) {
            return null;
        }
        Map<String, Role> roleByName = user.getRoles().stream()
                .filter(role -> Objects.nonNull(role.getName()))
                .collect(Collectors.toMap(Role::getName, role -> role, (left, right) -> left));
        for (String mobileRole : Constants.MOBILE_APP_ROLES) {
            if (roleByName.containsKey(mobileRole)) {
                return roleByName.get(mobileRole).getName();
            }
        }
        return user.getRoles().iterator().next().getName();
    }

    private String resolveAssessmentHistoryRoleName(User user) {
        if (Objects.isNull(user.getRoles()) || user.getRoles().isEmpty()) {
            return null;
        }
        Map<String, Role> roleByName = user.getRoles().stream()
                .filter(role -> Objects.nonNull(role.getName()))
                .collect(Collectors.toMap(Role::getName, role -> role, (left, right) -> left));
        for (String mobileRole : Constants.MOBILE_APP_ROLES) {
            if (roleByName.containsKey(mobileRole)) {
                return resolveRoleDisplayName(roleByName.get(mobileRole));
            }
        }
        return resolveRoleDisplayName(user.getRoles().iterator().next());
    }

    private String resolveRoleDisplayName(Role role) {
        if (Objects.isNull(role)) {
            return null;
        }
        String displayName = role.getDisplayName();
        if (Objects.nonNull(displayName) && !displayName.isBlank()) {
            return displayName;
        }
        return role.getName();
    }

    /**
     * {@inheritDoc}
     */
    public void addOrganizationForUsers(List<Long> linkedSupervisorIds, Organization organization,
            List<String> appTypes) {
        boolean isCommunityApp = CommonUtil.isCommunityApp(appTypes);
        String roleName = isCommunityApp ? Constants.PEER_SUPERVISOR : Constants.ROLE_COMMUNITY_HEALTH_ASSISTANT;
        List<String> deletedUsers = new ArrayList<>();
        Map<Long, String> usernameIdMap = new HashMap<>();
        // the organization changes are persisted in one transaction; the token revoke and FHIR delete stay outside it
        userTransactionExecutor.execute(() -> {
            List<User> peerSupervisors = userRepository.getUserByRoleOrId(roleName, List.of(organization.getId()),
                    linkedSupervisorIds);
            if (!Objects.isNull(peerSupervisors) && !peerSupervisors.isEmpty()) {
                // the caller's organization is detached; the users cascade persist to what they hold
                Organization managedOrganization = organizationService.getOrganizationById(organization.getId());
                peerSupervisors.forEach(user -> {
                    if (!linkedSupervisorIds.contains(user.getId())) {
                        List<UserSupervisor> userSupervisors = userSupervisorRepository.findBySupervisorIdAndIsDeletedAndIsActive(
                                user.getId(), false, true);
                        user.getOrganizations().removeIf(org -> organization.getId().equals(org.getId()));
                        validatePeerSupervisor(userSupervisors, List.of(organization.getId()), isCommunityApp);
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
                        user.getOrganizations().add(managedOrganization);
                    }
                });
                userRepository.saveAll(peerSupervisors);
            }
        });
        if (!deletedUsers.isEmpty()) {
            revokeAndFhirDelete(usernameIdMap, deletedUsers);
        }
    }

    /**
     * <p>
     * Validates if any of the specified user supervisors are assigned as CHWs (Community Health Workers) within the
     * given tenant IDs. This method checks if any user supervisors, identified by their user IDs, are currently
     * assigned the role of a CHW within the specified tenants. If any such supervisors are found, it throws a
     * {@link SpiceValidation} exception, indicating a validation failure.
     * </p>
     *
     * @param userSupervisors A list of {@link UserSupervisor} entities representing the supervisors to be validated.
     * @param tenantIds       A list of tenant IDs within which the supervisors' roles are to be validated.
     * @param isCommunityApp
     * @throws SpiceValidation if any of the specified supervisors are assigned as CHWs within the given tenant IDs.
     */
    private void validatePeerSupervisor(List<UserSupervisor> userSupervisors, List<Long> tenantIds,
            boolean isCommunityApp) {
        Set<Long> userId = isCommunityApp
                ? userSupervisors.stream()
                .filter(userSupervisor -> !(userSupervisor.getSupervisorId().equals(userSupervisor.getUserId())))
                .map(UserSupervisor::getUserId).collect(Collectors.toSet())
                : userSupervisors.stream().map(UserSupervisor::getUserId).collect(Collectors.toSet());

        List<User> userList = userRepository.findAllByRoleNamesAndTenantId(isCommunityApp ? List.of(Constants.ROLE_CHW) : List.of(Constants.ROLE_CHP), tenantIds);
        if (userList.stream().anyMatch(userObj -> userId.contains(userObj.getId()))) {
            throw new SpiceValidation(2022);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void addPeerSupervisors(List<Long> linkedSupervisorIds, Organization organization) {
        List<User> users = userRepository.findByIdIn(linkedSupervisorIds);
        // the caller's organization is detached; the users cascade persist to what they hold
        Organization managedOrganization = organizationService.getOrganizationById(organization.getId());
        for (User user : users) {
            if (!user.getOrganizations().stream().anyMatch(org -> organization.getId().equals(org.getId()))) {
                user.getOrganizations().add(managedOrganization);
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
            Logger.logInfo("Object is Null");
            throw new DataNotFoundException(2003);
        }
        Logger.logInfo(String.format("User loaded from database: id=%s", user.getId()));
        return user;
    }

    /**
     * {@inheritDoc}
     */
    public User getUserByIdNotDeleted(Long id) {
        User user = userRepository.findByIdAndIsDeletedFalse(id);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }
        return user;
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO getUserDetails(Long id) {
        return getUserDetails(id, true);
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO getUserDetails(Long id, boolean includeShasthyaShebikas) {
        geoScopeService.assertUserAccessible(id);
        User user = userTransactionExecutor.loadUser(() -> getUserByIdNotDeleted(id), RESPONSE_ASSOCIATIONS);
        UserResponseDTO userResponse = modelMapper.map(user, UserResponseDTO.class);
        UserSupervisor userSupervisor = userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(id);
        if (!Objects.isNull(userSupervisor)) {
            User supervisor = userTransactionExecutor.loadUser(
                    () -> userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userSupervisor.getSupervisorId()),
                    RESPONSE_ASSOCIATIONS);
            if (!Objects.isNull(supervisor)) {
                userResponse.setSupervisor(modelMapper.map(supervisor, UserResponseDTO.class));
            }
        }
        // The mapping is shown on both forms, so both directions are filled from the open sk_po
        // rows: an SK's Program Organizer (pre-fills the SK form) and a PO's Shasthya Kormis
        // (pre-fills the PO form). A user holds one of those roles at most, so at most one side is
        // ever non-empty.
        List<SkProgramOrganizer> openProgramOrganizerMappings = skProgramOrganizerRepository
                .findBySkIdAndEffectiveToIsNull(id);
        if (!openProgramOrganizerMappings.isEmpty()) {
            User programOrganizer = userTransactionExecutor.loadUser(
                    () -> userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(
                            openProgramOrganizerMappings.get(0).getPoId()),
                    RESPONSE_ASSOCIATIONS);
            if (!Objects.isNull(programOrganizer)) {
                userResponse.setProgramOrganizer(modelMapper.map(programOrganizer, UserResponseDTO.class));
            }
        }
        // Marker rows are excluded, so a PO with no team gets an empty list rather than a list
        // containing a null.
        List<Long> mappedSkIds = skProgramOrganizerRepository
                .findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(id).stream()
                .map(SkProgramOrganizer::getSkId)
                .toList();
        if (!mappedSkIds.isEmpty()) {
            List<User> shasthyaKormis = userTransactionExecutor.loadUsers(
                    () -> userRepository.findByIdInAndIsDeletedAndIsActive(mappedSkIds, false, true),
                    RESPONSE_ASSOCIATIONS);
            if (!Objects.isNull(shasthyaKormis) && !shasthyaKormis.isEmpty()) {
                userResponse.setShasthyaKormis(shasthyaKormis.stream()
                        .map(shasthyaKormi -> modelMapper.map(shasthyaKormi, UserResponseDTO.class))
                        .toList());
            }
        }
        if (!Objects.isNull(userResponse.getVillages()) && !userResponse.getVillages().isEmpty()) {
            Map<Long, VillageDTO> userVillageMap = userResponse.getVillages().stream().collect(Collectors.toMap(VillageDTO::getId, villageDto -> villageDto));
            List<Map<String, Long>> villages =  villageRepository.getHealthFacilityIdByIds(userVillageMap.keySet());

            villages.forEach(village -> {
                Long villageId = ((Number) village.get(Constants.ID)).longValue();
                if (userVillageMap.containsKey(villageId)) {
                    userVillageMap.get(villageId).setHealthFacilityId(village.get(Constants.HEALTH_FACILITY_ID));
                }
            });
        }
        if (includeShasthyaShebikas) {
            populateShasthyaShebikasForUser(userResponse, user);
        }
        populateBranchesForUser(userResponse, user);
        geoEnrichmentUtil.enrichFromVillages(userResponse);
        geoEnrichmentUtil.enrichFromUserAssignments(List.of(userResponse));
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
            fhirUpdateUser(request);
        }
        return existingUser;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(readOnly = true)
    public ResponseListDTO<UserResponseDTO> getUsersByTenants(SearchRequestDTO request) {
        UserContextDTO userContext = UserContextHolder.getUserDto();
        if (userContext == null || userContext.getId() == null) {
            throw new UnauthorizedException(401);
        }
        Long userId = userContext.getId();
        boolean isSuperUser = userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                userId,
                Constants.ROLE_SUPER_USER);
        ResponseListDTO<UserResponseDTO> response = new ResponseListDTO<>();
        String searchTerm = request.getSearchTerm();
        if (!CommonUtil.isValidSearchData(searchTerm, Constants.USER_SEARCH_TERM)) {
            response.setTotalCount(0L);
            return response;
        }
        GeoScope geoScope = geoScopeService.resolveForCurrentUser();
        if (geoScope.hasNoAccess()) {
            return response;
        }
        // Captured before applyUserListScope, which replaces an empty filter with the caller's full scope.
        List<Long> requestedDistrictIds = Objects.isNull(request.getDistrictIds()) ? List.of()
                : request.getDistrictIds().stream().filter(Objects::nonNull).distinct().toList();
        // Normalise so a payload like [null] reads as "no filter" downstream (e.g. in
        // GeoScopeServiceImpl.applyUserListScope) instead of being treated as a requested id of null,
        // which would fail the allowed-ids subset check and yield a spurious 403.
        request.setDistrictIds(requestedDistrictIds);
        // AM/DM on COMMUNITY app must not use the unscoped community list path (see getAllUsersNative).
        if (CommonUtil.isCommunityApp(request.getAppTypes()) && !geoScope.isGeoScoped()) {
            Pageable pageable = Pagination.setPagination(request.getSkip(), request.getLimit(),
                    Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);
            List<Long> tenantIds = (Objects.nonNull(request.getTenantIds()) && !request.getTenantIds().isEmpty())
                    ? request.getTenantIds() : null;
            Long[] tenantIdArray = Objects.isNull(tenantIds) ? null : tenantIds.toArray(new Long[0]);
            Long phoneNumber = CommonUtil.isAllNumeric(searchTerm) ? Long.valueOf(searchTerm) : null;
            String[] roleArray = (Objects.isNull(request.getRoleNames()) || request.getRoleNames().isEmpty())
                    ? null : request.getRoleNames().toArray(new String[0]);
            Set<Long> userIds = new HashSet<>();
            List<Long> deactivatedIds = new ArrayList<>();
            getDeactivatedHealthFacilityUser(request, tenantIds, deactivatedIds, userIds);
            // District filter is pushed into SQL (USER_GEO_DISTRICT_SUBQUERY) rather than materializing
            // every matching user id in Java and re-binding them as an IN-list.
            Page<Map<String, Object>> rows = requestedDistrictIds.isEmpty()
                    ? userRepository.getAllUsersNative(tenantIdArray, searchTerm, request.getCountryId(), roleArray,
                        phoneNumber, request.isIncludesDisabled(), userIds, isSuperUser, pageable)
                    : userRepository.getAllUsersNativeWithDistrictScope(tenantIdArray, searchTerm, request.getCountryId(),
                        roleArray, phoneNumber, request.isIncludesDisabled(), userIds, isSuperUser,
                        requestedDistrictIds, pageable);
            List<User> usersList = loadUsersForListResponse(extractOrderedUserIds(rows.getContent()));
            if (usersList.isEmpty()) {
                return emptyResponse(response);
            }
            Page<User> users = new PageImpl<>(usersList, pageable, rows.getTotalElements());
            setActiveForDeactivatedUsers(users, deactivatedIds);
            removeChwRole(users, request);
            response.setData(buildUserListResponses(users.stream().toList()));
            response.setTotalCount(rows.getTotalElements());
            return response;
        }
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(new Sort.Order(Sort.Direction.DESC, Constants.UPDATED_AT));
        sorts.add(new Sort.Order(Sort.Direction.DESC, Constants.ID));
        Pageable pageable = Pagination.setPagination(request.getSkip(), request.getLimit(),
                sorts);
        boolean multiDistrictAdminCaller = multiDistrictAdminUserPolicy.appliesToCurrentUser();
        List<String> roleNames = null;
        List<String> notInRoleNames = null;
        Map<String, List<RoleResponseDTO>> roleMap = roleService.getRoleGroups(request);
        List<RoleResponseDTO> roles = new ArrayList<>(
                roleMap.getOrDefault(Constants.GROUP_NAME_SPICE, List.of()));
        if (Objects.nonNull(roleMap.get(Constants.GROUP_NAME_SPICE_INSIGHTS))) {
            roles.addAll(roleMap.get(Constants.GROUP_NAME_SPICE_INSIGHTS));
        }
        if (Objects.nonNull(roleMap.get(Constants.GROUP_NAME_REPORTS))) {
            roles.addAll(roleMap.get(Constants.GROUP_NAME_REPORTS));
        }

        if (geoScope.isGeoScoped() && Objects.nonNull(request.getIsSiteUsers())
                && request.getIsSiteUsers().equals(Constants.BOOLEAN_TRUE)) {
            // AM/DM: community mobile roles; exclude hierarchy/platform admin roles.
            // Same-role peers are excluded via role-level visibility filtering in SQL.
            Set<String> allowedRoleNames = new LinkedHashSet<>(Constants.MOBILE_APP_ROLES);
            allowedRoleNames.add(Constants.ROLE_AREA_MANAGER);
            // HO sees DMs; so does a DSO, which may create them (UHIS-3796). Not via isHeadOffice: the DSO is
            // not HO anywhere else.
            boolean headOfficeCaller = !multiDistrictAdminCaller && isHeadOffice(userContext);
            if (multiDistrictAdminCaller || headOfficeCaller) {
                allowedRoleNames.add(Constants.ROLE_DIVISIONAL_MANAGER);
            }
            // HO creates DSOs, so it must find them without picking the DSO role filter (UHIS-4047).
            // A DSO does not see its peers, and AM/DM sit below a DSO.
            if (headOfficeCaller) {
                allowedRoleNames.add(MultiDistrictAdminUserPolicy.ROLE_MULTI_DISTRICT_ADMIN);
            }
            roleNames = new ArrayList<>(allowedRoleNames);
            notInRoleNames = new ArrayList<>(Constants.SPICE_ADMIN_ROLE_FILTER);
            notInRoleNames.add(Constants.ROLE_SUPER_ADMIN);
            notInRoleNames.add(Constants.ROLE_SUPER_USER);
            notInRoleNames.add(Constants.ROLE_SYSTEM_ADMIN);
            notInRoleNames.addAll(Constants.SPICE_CFR_ROLES.keySet());
            notInRoleNames.add(Constants.ROLE_CFR_QUICKSIGHT_ADMIN);
            notInRoleNames.add(Constants.ROLE_CFR_USER_HEALTH_FACILITY_ADMIN);
            notInRoleNames.add(Constants.ROLE_CFR_HEALTH_FACILITY_USER);
            if (geoScope.getScopeType() == GeoScope.ScopeType.CHIEFDOM) {
                notInRoleNames.add(Constants.ROLE_DIVISIONAL_MANAGER);
            }
        } else {
            List<String> suiteAccessList;
            List<String> notInSuiteAccessList;
            if (Objects.nonNull(request.getIsSiteUsers())) {
                if (request.getIsSiteUsers().equals(Constants.BOOLEAN_TRUE)) {
                    suiteAccessList = new ArrayList<>(Arrays.asList(Constants.CLIENT_CFR_USER, Constants.CLIENT_SPICE_MOBILE, Constants.CLIENT_INSIGHTS, Constants.CLIENT_CFR));
                    notInSuiteAccessList = new ArrayList<>(Arrays.asList(Constants.CLIENT_CFR_ADMIN, Constants.CLIENT_ADMIN));
                } else {
                    suiteAccessList = new ArrayList<>(Arrays.asList(Constants.CLIENT_CFR_ADMIN, Constants.CLIENT_ADMIN,
                            Constants.CLIENT_CFR, Constants.CLIENT_INSIGHTS));
                    notInSuiteAccessList = new ArrayList<>(Arrays.asList(Constants.CLIENT_CFR_USER, Constants.CLIENT_SPICE_MOBILE));
                }
            } else {
                suiteAccessList = new ArrayList<>(Arrays.asList(Constants.CLIENT_ADMIN, Constants.CLIENT_SPICE_MOBILE,
                        Constants.CLIENT_CFR_ADMIN, Constants.CLIENT_INSIGHTS,
                        Constants.CLIENT_CFR_USER, Constants.CLIENT_CFR_QUICKSIGHT_ADMIN, Constants.CLIENT_CFR));
                notInSuiteAccessList = new ArrayList<>();
            }

            if (Objects.nonNull(request.getIsSiteUsers())) {
                roleNames = roles.stream()
                        .filter(roleResponseDTO -> suiteAccessList.contains(roleResponseDTO.getSuiteAccessName()))
                        .map(RoleResponseDTO::getName)
                        .collect(Collectors.toList());
                notInRoleNames = roles.stream()
                        .filter(roleResponseDTO -> notInSuiteAccessList.contains(roleResponseDTO.getSuiteAccessName()))
                        .map(RoleResponseDTO::getName)
                        .collect(Collectors.toList());
            }
        }

        List<String> requestRoleNames = request.getRoleNames();
        Set<Long> tenantIds = new HashSet<>();
        if (requestRoleNames != null && !requestRoleNames.isEmpty()) {
            roleNames = requestRoleNames;
        }
        if (multiDistrictAdminCaller) {
            // A DSO sees only users it may manage: an assignable role, and no role other than assignable
            // or REPORTS-group ones (UHIS-3796). Location is narrowed below like for any DISTRICT user.
            roleNames = multiDistrictAdminUserPolicy.visibleRoleNames(roleNames);
            if (roleNames.isEmpty()) {
                return emptyResponse(response);
            }
            List<String> hiddenRoleNames = new ArrayList<>(Objects.isNull(notInRoleNames) ? List.of() : notInRoleNames);
            hiddenRoleNames.addAll(multiDistrictAdminUserPolicy.hiddenRoleNames());
            notInRoleNames = hiddenRoleNames.stream().distinct().toList();
        }

        if (Objects.nonNull(request.getTenantIds()) && !request.getTenantIds().isEmpty()) {
            for (Long tenantId : request.getTenantIds()) {
                // A [null] entry reads as "no filter", the same way a [null] districtIds payload does
                // above, instead of a null-key lookup that an immutable tenant map rejects outright.
                if (Objects.isNull(tenantId)) {
                    continue;
                }
                List<Long> ids = organizationUtil.getParentChildTenantMap().get(tenantId);
                if (Objects.nonNull(ids)) {
                    tenantIds.addAll(ids);
                }
            }
        } else if (Objects.nonNull(request.getTenantId())) {
            tenantIds.addAll(organizationUtil.getParentChildTenantMap().get(request.getTenantId()));
        }
        Organization organization = Objects.nonNull(request.getTenantId()) ? organizationService.getOrganization(request.getTenantId()) : null;
        tenantIds = tenantIds.isEmpty() ? null : tenantIds;
        Boolean superAdminUsers = (Objects.nonNull(organization) && request.getCountryId().equals(organization.getFormDataId())) &&
                (Objects.nonNull(request.getIsSiteUsers()) && request.getIsSiteUsers().equals(Constants.BOOLEAN_FALSE))
                && (Objects.nonNull(roleNames) && (roleNames.contains(Constants.ROLE_SUPER_ADMIN)
                || roleNames.contains(Constants.ROLE_REPORT_SUPER_ADMIN)))
                ? Constants.BOOLEAN_TRUE : Constants.BOOLEAN_FALSE;
        String[] insightsReportRoles = roleService.findAllByGroupNamesIn(List.of(Constants.GROUP_NAME_SPICE_INSIGHTS,
                Constants.GROUP_NAME_REPORTS)).stream().map(Role::getName).toArray(String[]::new);
        List<Long> scopedChiefdomIds = null;
        List<Long> scopedDistrictIds = null;
        if (geoScope.isGeoScoped()) {
            // Rejects requested districts outside the caller's scope.
            geoScopeService.applyUserListScope(request);
            if (geoScope.getScopeType() == GeoScope.ScopeType.CHIEFDOM) {
                scopedChiefdomIds = requestedDistrictIds.isEmpty() ? geoScope.getChiefdomIds()
                        : filterChiefdomIdsByDistricts(geoScope.getChiefdomIds(), requestedDistrictIds);
            } else {
                // DISTRICT or DIVISION scope - both carry only districtIds (DIVISION's are derived
                // from the user's assigned divisions), so both are filtered the same way here.
                scopedDistrictIds = requestedDistrictIds.isEmpty() ? geoScope.getDistrictIds() : requestedDistrictIds;
            }
        } else if (!requestedDistrictIds.isEmpty()) {
            scopedDistrictIds = requestedDistrictIds;
        }
        if ((scopedChiefdomIds != null && scopedChiefdomIds.isEmpty())
                || (scopedDistrictIds != null && scopedDistrictIds.isEmpty())) {
            return emptyResponse(response);
        }
        Long countryId = request.getCountryId();
        Long[] tenantIdArray = tenantIds != null ? tenantIds.toArray(new Long[0]) : null;
        // The facilities the caller explicitly picked, as opposed to the tenant subtree that is inferred
        // from request.getTenantId() when nothing is picked. Only an explicit tenantIds list comes from
        // the facility dropdown, so only that may narrow the list below.
        List<Long> requestedFacilityTenantIds = Objects.isNull(request.getTenantIds()) ? List.of()
                : request.getTenantIds().stream().filter(Objects::nonNull).distinct().toList();
        List<Long> scopedFacilityTenantIds = null;
        // Geo-scoped (AM/DM/HO) list already filters by chiefdom/district; tenant/org overlap there
        // drops AM/HE users who are linked only via user_chiefdom, user_village, or tenant_id (no
        // user_organization row). Unrestricted callers (e.g. SUPER_ADMIN) filtering by district must
        // keep their tenant filter too, otherwise it's silently dropped (facility+district combo,
        // CHIEFDOM_ADMIN scope widening).
        if (geoScope.isGeoScoped() && (scopedChiefdomIds != null || scopedDistrictIds != null)) {
            tenantIdArray = null;
            // Dropping the org filter must not silently drop the facility selection with it (UHIS-3513).
            // It is re-applied through USER_FACILITY_SUBQUERY, which resolves facility membership the way
            // the geo filter resolves district membership, so village-linked users survive the narrowing.
            scopedFacilityTenantIds = requestedFacilityTenantIds.isEmpty() ? null : requestedFacilityTenantIds;
        }
        String[] roleNameArray = (Objects.nonNull(roleNames) && !roleNames.isEmpty())
                ? roleNames.toArray(new String[0]) : null;
        String[] notInRoleNameArray = (Objects.nonNull(notInRoleNames) && !notInRoleNames.isEmpty())
                ? notInRoleNames.toArray(new String[0]) : null;
        boolean includesDisabled = request.isIncludesDisabled();
        // Clients that omit the flag (e.g. the district/chiefdom admin search) must not NPE on unboxing (UHIS-3915).
        boolean facilityUsersOnly = Boolean.TRUE.equals(request.getIsFacilityUsersOnly());
        RoleLevelVisibility roleLevelVisibility = resolveRoleLevelVisibility(userContext);
        // The caller's own row is listed only while no role filter is picked; with one, it shows only if
        // it matches the picked roles like any other row (UHIS-4047).
        boolean includeLoggedInUser = Objects.isNull(requestRoleNames) || requestRoleNames.isEmpty();
        Page<Map<String, Object>> users;
        if (superAdminUsers) {
            UsersWithSuperAdminsNativeQueryParams superAdminsParams = new UsersWithSuperAdminsNativeQueryParams(
                    tenantIdArray, searchTerm, roleNameArray, notInRoleNameArray, Constants.SUPER_USER_USERNAME,
                    includesDisabled, roleLevelVisibility.loggedInUserId(), roleLevelVisibility.applyFilter(),
                    roleLevelVisibility.viewerRoleLevel(), includeLoggedInUser);
            // Apply the same chiefdom/district scope the other branches use below — otherwise a
            // geo-scoped (AM/DM/HO) caller who also satisfies the superAdminUsers conditions, or an
            // unrestricted caller filtering by district, would see every super admin unfiltered.
            if (scopedChiefdomIds != null) {
                users = userRepository.getUsersWithSuperAdminsNativeWithChiefdomScope(superAdminsParams,
                        scopedChiefdomIds, pageable);
            } else if (scopedDistrictIds != null) {
                users = userRepository.getUsersWithSuperAdminsNativeWithDistrictScope(superAdminsParams,
                        scopedDistrictIds, pageable);
            } else {
                users = userRepository.getUsersWithSuperAdminsNative(superAdminsParams, pageable);
            }
        } else if (scopedChiefdomIds != null) {
            if (scopedFacilityTenantIds != null) {
                users = userRepository.getUsersnativeWithChiefdomAndFacilityScope(tenantIdArray, searchTerm, countryId,
                        roleNameArray, notInRoleNameArray, insightsReportRoles, facilityUsersOnly,
                        includesDisabled, scopedChiefdomIds, scopedFacilityTenantIds,
                        roleLevelVisibility.loggedInUserId(), roleLevelVisibility.applyFilter(),
                        roleLevelVisibility.viewerRoleLevel(), includeLoggedInUser, pageable);
            } else {
                users = userRepository.getUsersnativeWithChiefdomScope(tenantIdArray, searchTerm, countryId,
                        roleNameArray, notInRoleNameArray, insightsReportRoles, facilityUsersOnly,
                        includesDisabled, scopedChiefdomIds, roleLevelVisibility.loggedInUserId(),
                        roleLevelVisibility.applyFilter(), roleLevelVisibility.viewerRoleLevel(), includeLoggedInUser, pageable);
            }
        } else if (scopedDistrictIds != null) {
            if (scopedFacilityTenantIds != null) {
                users = userRepository.getUsersnativeWithDistrictAndFacilityScope(tenantIdArray, searchTerm, countryId,
                        roleNameArray, notInRoleNameArray, insightsReportRoles, facilityUsersOnly,
                        includesDisabled, scopedDistrictIds, scopedFacilityTenantIds,
                        roleLevelVisibility.loggedInUserId(), roleLevelVisibility.applyFilter(),
                        roleLevelVisibility.viewerRoleLevel(), includeLoggedInUser, pageable);
            } else {
                users = userRepository.getUsersnativeWithDistrictScope(tenantIdArray, searchTerm, countryId,
                        roleNameArray, notInRoleNameArray, insightsReportRoles, facilityUsersOnly,
                        includesDisabled, scopedDistrictIds, roleLevelVisibility.loggedInUserId(),
                        roleLevelVisibility.applyFilter(), roleLevelVisibility.viewerRoleLevel(), includeLoggedInUser, pageable);
            }
        } else {
            users = userRepository.getUsersnative(tenantIdArray, searchTerm, countryId, roleNameArray,
                    notInRoleNameArray, insightsReportRoles, facilityUsersOnly, includesDisabled,
                    roleLevelVisibility.loggedInUserId(), roleLevelVisibility.applyFilter(),
                    roleLevelVisibility.viewerRoleLevel(), includeLoggedInUser, pageable);
        }
        List<Map<String, Object>> mappedResult = users.getContent().stream().toList();
        List<User> usersList = loadUsersForListResponse(extractOrderedUserIds(mappedResult));
        if (usersList.isEmpty()) {
            return emptyResponse(response);
        }
        response.setData(buildUserListResponses(usersList));
        response.setTotalCount(users.getTotalElements());
        return response;
    }

    private ResponseListDTO<UserResponseDTO> emptyResponse(ResponseListDTO<UserResponseDTO> response) {
        response.setData(Collections.emptyList());
        response.setTotalCount(0L);
        return response;
    }

    private record RoleLevelVisibility(Long loggedInUserId, boolean applyFilter, Long viewerRoleLevel) {
    }

    /**
     * Resolves whether hierarchy roles (HO/DM/AM) should use SQL role-level visibility:
     * logged-in user always visible; others visible only when their highest-privilege role level
     * (minimum level number) is strictly greater than the viewer's level.
     */
    private RoleLevelVisibility resolveRoleLevelVisibility(UserContextDTO userContext) {
        Long loggedInUserId = userContext.getId();
        try {
            RoleDTO defaultRole = roleService.getLoggedUserDefaultAdminRole();
            if (defaultRole != null
                    && defaultRole.getLevel() != null
                    && defaultRole.isHierarchyVisibilityScoped()) {
                return new RoleLevelVisibility(loggedInUserId, true, defaultRole.getLevel());
            }
        } catch (DataNotFoundException _) {
            // Non-admin suite users keep existing list behaviour.
        }
        return new RoleLevelVisibility(loggedInUserId, false, null);
    }

    private void enrichGeoForProgramOrganizers(List<UserResponseDTO> responses, List<User> users) {
        if (responses == null || users == null || responses.isEmpty() || users.isEmpty()) {
            return;
        }
        int size = Math.min(responses.size(), users.size());
        for (int index = 0; index < size; index++) {
            User user = users.get(index);
            if (user == null || user.getRoles() == null || user.getRoles().stream()
                    .filter(Objects::nonNull)
                    .noneMatch(role -> Objects.equals(Constants.ROLE_PROGRAM_ORGANIZER, role.getName())
                            || Objects.equals(Constants.ROLE_FIELD_ORGANIZER, role.getName()))) {
                continue;
            }

            UserResponseDTO response = responses.get(index);
            if (response == null || response.getVillages() == null || response.getVillages().isEmpty()) {
                continue;
            }
            geoEnrichmentUtil.enrichFromVillages(response);
        }
    }

    /**
     * <p>
     * Populates a list of User objects using data from a list of row maps and assigns various attributes
     * such as country, culture, designation, timezone, roles, and organizations to each User.
     * </p>
     *
     * @param mappedResult a List of Maps, where each map represents a row of user data. Each map contains
     *                     key-value pairs corresponding to user attributes (e.g., roles, country, timezone).
     * @param testUsers    a List to which the created User objects will be added.
     * @param roleMap      a Map where keys are role names (String) and values are Role objects, used to
     *                     assign roles to the User objects.
     *
     * This method iterates over each map in the mappedResult list, creates a User object, and populates it
     * with various fields such as personal details, roles, and organizations. The helper methods `setData`,
     * `getCountry`, `getCulture`, `getDesignation`, `getTimezone`, `setRoles`, `setOrganization`,
     * `setInsightUserOrganizations`, and `setReportUserOrganizations` are used to assign specific attributes
     * to the User. Once all the attributes are set, the User is added to the `testUsers` list.
     * - Each created User is added to the `testUsers` list, which is passed by reference.
     */
    private void setUsers(List<Map<String, Object>> mappedResult, List<User> testUsers, Map<String, Role> roleMap) {
        mappedResult.forEach(row -> {
            User user = new User();
            setData(row, user);
            user.setCountry(getCountry(row));
            user.setCulture(getCulture(row));
            user.setDesignation(getDesignation(row));
            user.setTimezone(getTimezone(row));
            setRoles(roleMap, row, user);
            setOrganization(row, user);
            setInsightUserOrganizations(row, user);
            setReportUserOrganizations(row, user);
            testUsers.add(user);
        });
    }

    /**
     * <p>
     * Sets the Report User Organization for the specified User object using data from the provided row map.
     * </p>
     *
     * @param row   a Map containing the user-related organization data. Expected keys include:
     *              - "reportUserOrganizationId" (Long or String) representing the organization's ID.
     *              - "reportUserOrganizationName" (String) representing the organization's name.
     *              - "reportUserOrganizationFormDataId" (Long or String) representing the form data ID.
     *              - "reportUserOrganizationParentOrganizationId" (Long or String) representing the parent organization ID.
     *              - "reportUserOrganizationFormName" (String) representing the organization's form name.
     * @param user  the User object to which the Report User Organization will be assigned.
     *
     * The method creates an Organization object using data from the row map, setting the ID, name, form data ID,
     * parent organization ID, and form name. If the "reportUserOrganizationId" is present in the row, the newly
     * created organization is added to the User's Report User Organization list. If the ID is absent, an empty list
     * is assigned instead.
     * - The Report User Organization is stored as a list, even if it contains only a single organization.
     */
    private void setReportUserOrganizations(Map<String, Object> row, User user) {
        user.setReportUserOrganization(parseOrganizationsFromRow(row, Constants.REPORT_ORGANIZATIONS,
                "report user organization"));
    }

    /**
     * <p>
     * Sets the Insight User Organization for the specified User object using data from the provided row map.
     * </p>
     *
     * @param row   a Map containing the user-related organization data. Expected keys include:
     *              - "insightUserOrganizationId" (Long or String) representing the organization's ID.
     *              - "insightUserOrganizationName" (String) representing the organization's name.
     *              - "insightUserOrganizationFormDataId" (Long or String) representing the form data ID.
     *              - "insightUserOrganizationParentOrganizationId" (Long or String) representing the parent organization ID.
     *              - "insightUserOrganizationFormName" (String) representing the organization's form name.
     * @param user  the User object to which the Insight User Organization will be assigned.
     * The method creates an Organization object using the data from the row map, including setting the ID,
     * name, form data ID, parent organization ID, and form name. If the "insightUserOrganizationId" is present
     * in the row, the newly created organization is added to the User's Insight User Organization list. If the ID
     * is absent, an empty list is assigned instead.
     */
    private void setInsightUserOrganizations(Map<String, Object> row, User user) {
        user.setInsightUserOrganization(parseOrganizationsFromRow(row, Constants.INSIGHT_USER_ORGANIZATIONS,
                "Insights user organization"));
    }

    private List<Organization> parseOrganizationsFromRow(Map<String, Object> row, String key, String errorContext) {
        try {
            List<Organization> organizations = new ObjectMapper().readValue(
                    String.valueOf(row.get(key)), new TypeReference<>() {});
            return organizations.stream().filter(org -> Objects.nonNull(org.getId())).toList();
        } catch (Exception _) {
            Logger.logError(String.format("Error while converting %s", errorContext));
            return new ArrayList<>();
        }
    }

    /**
     * <p>
     * Assigns roles to a User object based on the roles specified in the provided row map.
     * </p>
     *
     * @param rolesMap a Map where the key is a role name (String) and the value is a Role object.
     *                 This map is used to look up Role objects corresponding to the roles defined for the user.
     * @param row      a Map containing user data, including a "roles" key that holds a comma-separated list
     *                 of role names (String).
     * @param user     the User object to which the roles will be assigned.
     *
     * The method extracts the "roles" string from the row map, splits it into a list of role names,
     * and looks up the corresponding Role objects in the rolesMap. These Role objects are then added
     * to a Set, which is subsequently assigned to the User object's roles field.
     * - The roles are stored in a Set to ensure uniqueness and eliminate duplicates.
     */
    private void setRoles(Map<String, Role> rolesMap, Map<String, Object> row, User user) {
        String rolesString = (String) row.get(Constants.ROLE_REDIS_KEY);
        if (rolesString == null || rolesString.isBlank()) {
            user.setRoles(new HashSet<>());
            return;
        }
        Set<Role> roleSet = new HashSet<>();
        for (String roleName : rolesString.split(Constants.COMMA)) {
            String trimmedRoleName = roleName.trim();
            if (!trimmedRoleName.isEmpty() && rolesMap.containsKey(trimmedRoleName)) {
                roleSet.add(rolesMap.get(trimmedRoleName));
            }
        }
        user.setRoles(roleSet);
    }

    /**
     * <p>
     * Populates the organizations associated with a User object based on data from a provided row map.
     * </p>
     *
     * @param row  a Map containing organization-related data. Expected keys vary
     * @param user the User object to which organizations will be added. Any existing organizations
     *             associated with the user will remain and be augmented with new ones.
     *
     * The method identifies the type of organization data to process based on the "formName" field:
     * - For "chiefdom" forms, a single district-level organization is created and added.
     * - For "health facility" forms, both district-level and chiefdom-level organizations are created and added.
     *
     * Existing organizations in the User object are retained, and the new organizations are merged into the set.
     * - Each new organization is assigned an ID, form data ID, parent organization ID, name, and form type.
     */
    private void setOrganization(Map<String, Object> row, User user) {
        Set<Organization> organizations = new HashSet<>();
        if (Constants.FORM_NAME_DISTRICT.equals(String.valueOf(row.get(Constants.FORM_NAME)))) {
            Organization districtOrganization = new Organization();
            districtOrganization.setId(Long.parseLong(String.valueOf(row.get(Constants.DISTRICT_TENANT_ID))));
            districtOrganization.setFormDataId(Long.parseLong(String.valueOf(row.get(Constants.DISTRICT_ID))));
            districtOrganization.setParentOrganizationId(Long.parseLong(String.valueOf(row.get(Constants.DISTRICT_PARENT_ORGANIZATION_ID))));
            districtOrganization.setName(String.valueOf(row.get(Constants.DISTRICT_NAME)));
            districtOrganization.setFormName(Constants.FORM_NAME_DISTRICT);
            organizations.add(districtOrganization);
        }
        else if (Constants.FORM_NAME_CHIEFDOM.equals(String.valueOf(row.get(Constants.FORM_NAME)))) {
            Organization districtOrganization = new Organization();
            districtOrganization.setId(Long.parseLong(String.valueOf(row.get(Constants.CHIEFDOM_DISTRICT_TENANT_ID))));
            districtOrganization.setFormDataId(Long.parseLong(String.valueOf(row.get(Constants.CHIEFDOM_DISTRICT_ID))));
            districtOrganization.setParentOrganizationId(Long.parseLong(String.valueOf(row.get(Constants.CHIEFDOM_DISTRICT_PARENT_ORGANIZATION_ID))));
            districtOrganization.setName(String.valueOf(row.get(Constants.CHIEFDOM_DISTRICT_NAME)));
            districtOrganization.setFormName(Constants.FORM_NAME_DISTRICT);
            organizations.add(districtOrganization);
            Organization chiefdomOrganization = new Organization();
            chiefdomOrganization.setId(Long.parseLong(String.valueOf(row.get(Constants.CHIEFDOM_TENANT_ID))));
            chiefdomOrganization.setFormDataId(Long.parseLong(String.valueOf(row.get(Constants.CHIEFDOM_ID))));
            chiefdomOrganization.setParentOrganizationId(Long.parseLong(String.valueOf(row.get(Constants.CHIEFDOM_PARENT_ORGANIZATION_ID))));
            chiefdomOrganization.setName(String.valueOf(row.get(Constants.CHIEFDOM_NAME)));
            chiefdomOrganization.setFormName(Constants.FORM_NAME_CHIEFDOM);
            organizations.add(chiefdomOrganization);
        } else if (Constants.FORM_NAME_HEALTH_FACILITY.equals(String.valueOf(row.get(Constants.FORM_NAME)))) {
            Organization districtOrganization = new Organization();
            districtOrganization.setId(Long.parseLong(String.valueOf(row.get(Constants.HEALTH_FACILITY_DISTRICT_TENANT_ID))));
            districtOrganization.setFormDataId(Long.parseLong(String.valueOf(row.get(Constants.HEALTH_FACILITY_DISTRICT_ID))));
            districtOrganization.setParentOrganizationId(Long.parseLong(String.valueOf(row.get(Constants.HEALTH_FACILITY_DISTRICT_PARENT_ORGANIZATION_ID))));
            districtOrganization.setName(String.valueOf(row.get(Constants.HEALTH_FACILITY_DISTRICT_NAME)));
            districtOrganization.setFormName(Constants.FORM_NAME_DISTRICT);
            Organization chiefdomOrganization = new Organization();
            chiefdomOrganization.setId(Long.parseLong(String.valueOf(row.get(Constants.HEALTH_FACILITY_CHIEFDOM_TENANT_ID))));
            chiefdomOrganization.setFormDataId(Long.parseLong(String.valueOf(row.get(Constants.HEALTH_FACILITY_CHIEFDOM_ID))));
            chiefdomOrganization.setParentOrganizationId(Long.parseLong(String.valueOf(row.get(Constants.HEALTH_FACILITY_CHIEFDOM_PARENT_ORGANIZATION_ID))));
            chiefdomOrganization.setName(String.valueOf(row.get(Constants.HEALTH_FACILITY_CHIEFDOM_NAME)));
            chiefdomOrganization.setFormName(Constants.FORM_NAME_CHIEFDOM);
            Organization healthFacilityOrganization = new Organization();
            healthFacilityOrganization.setId(Long.parseLong(String.valueOf(row.get(Constants.HEALTH_FACILITY_TENANT_ID))));
            healthFacilityOrganization.setFormDataId(Long.parseLong(String.valueOf(row.get(Constants.HEALTHFACILITY_ID))));
            healthFacilityOrganization.setParentOrganizationId(Long.parseLong(String.valueOf(row.get(Constants.HEALTH_FACILITY_PARENT_ORGANIZATION_ID))));
            healthFacilityOrganization.setName(String.valueOf(row.get(Constants.HEALTH_FACILITY_NAME)));
            healthFacilityOrganization.setFormName(Constants.FORM_NAME_HEALTH_FACILITY);
            organizations.add(districtOrganization);
            organizations.add(chiefdomOrganization);
            organizations.add(healthFacilityOrganization);
        }
        organizations.addAll(user.getOrganizations());
        user.setOrganizations(organizations);
    }

    /**
     * <p>
     * Populates the properties of a User object using data from a provided row map.
     * </p>
     *
     * @param row  a Map containing user data with keys corresponding to User fields.
     * @param user the User object to populate with data from the row map.
     *
     * The method converts and maps values from the row map to the corresponding
     * fields in the User object, applying necessary parsing or transformation.
     * If certain keys are missing or null, the corresponding User fields will
     * be set to null (e.g., "suiteAccess", "tenantId").
     */
    private void setData(Map<String, Object> row, User user) {
        user.setId(Long.parseLong(String.valueOf(row.get(Constants.ID))));
        user.setFirstName(String.valueOf(row.get(Constants.PARAM_FIRST_NAME)));
        user.setUsername(String.valueOf(row.get(Constants.USERNAME)));
        if (Objects.nonNull(row.get(Constants.EMAIL))) {
            user.setEmail(String.valueOf(row.get(Constants.EMAIL)));
        }
        user.setPhoneNumber(String.valueOf(row.get(Constants.PARAM_PHONE_NUMBER)));
        user.setLastName(String.valueOf(row.get(Constants.PARAM_LAST_NAME)));
        if (Objects.nonNull(row.get(Constants.GENDER))) {
            user.setGender(String.valueOf(row.get(Constants.GENDER)));
        }
        user.setCountryCode(String.valueOf(row.get(Constants.COUNTRY_CODE)));
        user.setFhirId(String.valueOf(row.get(Constants.FHIR_ID)));
        String suiteAccessString = Objects.nonNull(row.get(Constants.SUITE_ACCESS)) ? (String) row.get(Constants.SUITE_ACCESS) : null;
        Set<String> suiteAccessSet = suiteAccessString == null ? null : Arrays.stream(suiteAccessString.split(Constants.COMMA)).map(String::trim).collect(Collectors.toSet());
        user.setSuiteAccess(suiteAccessSet);
        user.setTenantId(Objects.nonNull(row.get(Constants.TENANT_PARAMETER_NAME)) ? Long.parseLong(String.valueOf(row.get(Constants.TENANT_PARAMETER_NAME))) : null);
        Object activeFlag = row.get(Constants.IS_ACTIVE);
        if (activeFlag instanceof Boolean active) {
            user.setActive(active);
        } else if (activeFlag != null) {
            user.setActive(Boolean.parseBoolean(String.valueOf(activeFlag)));
        }
        Object deletedFlag = row.get("isDeleted");
        if (deletedFlag instanceof Boolean deleted) {
            user.setDeleted(deleted);
        } else if (deletedFlag != null) {
            user.setDeleted(Boolean.parseBoolean(String.valueOf(deletedFlag)));
        }
    }

    /**
     * <p>
     * Converts a row from a Map representation into a Timezone object.
     * </p>
     *
     * @param row a Map containing key-value pairs representing timezone attributes.
     *            Expected keys:
     *            - "timezoneId" (optional): The unique identifier for the timezone, expected as a numeric value.
     *            - "offset": The offset value for the timezone, typically a string representation of the UTC offset.
     *            - "description": A textual description of the timezone.
     *
     * @return a Timezone object populated with the values from the row.
     *         If "timezoneId" is missing or invalid, the ID will be set to null.
     *         The "offset" and "description" fields will be set to their string representations.
     */
    private Timezone getTimezone(Map<String, Object> row) {
        if (Objects.isNull(row.get(Constants.TIMEZONE_ID))) {
            return null;
        }
        Timezone timezone = new Timezone();
        timezone.setId(Long.parseLong(String.valueOf(row.get(Constants.TIMEZONE_ID))));
        Object offset = row.get(Constants.OFFSET);
        timezone.setOffset(offset != null ? String.valueOf(offset) : null);
        Object description = row.get(Constants.DESCRIPTION);
        timezone.setDescription(description != null ? String.valueOf(description) : null);
        return timezone;
    }

    /**
     * <p>
     * Converts a row from a Map representation into a Designation object.
     * </p>
     *
     * @param row a Map containing key-value pairs representing designation attributes.
     *            Expected keys:
     *            - "designationId" (optional): The unique identifier for the designation, expected as a numeric value.
     *            - "designationName": The name of the designation.
     *
     * @return a Designation object populated with the values from the row.
     *         If "designationId" is missing or invalid, the ID will be set to null.
     *         The "designationName" field will be set to its string representation.
     */
    private Designation getDesignation(Map<String, Object> row) {
        Designation designation = new Designation();
        designation.setId(Objects.nonNull(row.get(Constants.DESIGNATION_ID)) ? Long.parseLong(String.valueOf(row.get(Constants.DESIGNATION_ID))) : null);
        designation.setName(String.valueOf(row.get(Constants.DESIGNATION_NAME)));
        return Objects.nonNull(row.get(Constants.DESIGNATION_ID)) ? designation : new Designation();
    }

    /**
     * <p>
     * Converts a row from a Map representation into a Culture object.
     * </p>
     *
     * @param row a Map containing key-value pairs representing culture attributes.
     *            Expected keys:
     *            - "cultureId" (optional): The unique identifier for the culture, expected as a numeric value.
     *            - "cultureName": The name of the culture.
     *            - "cultureCode": The code associated with the culture.
     *
     * @return a Culture object populated with the values from the row. If "cultureId" is missing or invalid,
     *         the ID will be set to null. Other fields are set to their string representations.
     */
    private Culture getCulture(Map<String, Object> row) {
        Culture culture = null;
        if (Objects.nonNull(row.get(Constants.CULTURE_ID))) {
            culture = new Culture();
            culture.setId(Objects.nonNull(row.get(Constants.CULTURE_ID)) ? Long.parseLong(String.valueOf(row.get(
                    Constants.CULTURE_ID))) : null);
            culture.setName(String.valueOf(row.get(Constants.CULTURE_NAME)));
            culture.setCode(String.valueOf(row.get(Constants.CULTURE_CODE)));
        }
        return culture;
    }

    /**
     * <p>
     * Converts a map of row data into a Country object.
     * </p>
     *
     * This method takes a map containing key-value pairs representing attributes of a Country
     * and populates a Country object with the respective values. It handles null checks
     * and type conversions where necessary.
     *
     * @param row a map where keys are column names and values are the corresponding data
     *            retrieved from a database or another source.
     * @return a Country object populated with the values from the map. If certain keys are missing
     *         or have null values, the corresponding fields in the Country object will be null.
     */
    private Country getCountry(Map<String, Object> row) {
        Country country = null;
        if (Objects.nonNull(row.get(Constants.COUNTRY_ID))) {
            country = new Country();
            country.setId(Objects.nonNull(row.get(Constants.COUNTRY_ID)) ? Long.parseLong(String.valueOf(row.get(
                    Constants.COUNTRY_ID))) : null);
            country.setName(String.valueOf(row.get(Constants.COUNTRY_NAME)));
            country.setPhoneNumberCode(String.valueOf(row.get(Constants.PHONE_NUMBER_CODE)));
            country.setTenantId(Objects.nonNull(row.get(Constants.COUNTRY_TENANT_ID)) ? Long.parseLong(String.valueOf(
                    row.get(Constants.COUNTRY_TENANT_ID))) : null);
            country.setUnitMeasurement(String.valueOf(row.get(Constants.UNIT_MEASUREMENT)));
            if (Objects.nonNull(row.get(Constants.REGION_CODE))) {
                country.setRegionCode(String.valueOf(row.get(Constants.REGION_CODE)));
            }
            String appTypesString = (String) row.get(Constants.APP_TYPES);
            country.setAppTypes(appTypesString != null ? Arrays.asList(appTypesString.split(Constants.COMMA)) : null);
        }
        return country;
    }

    /**
     * {@inheritDoc}
     */
    public Boolean unlockUser(SearchRequestDTO request) {
        if (Objects.isNull(request.getId())) {
            throw new DataNotAcceptableException(2013);
        }
        assertAccessibleToMultiDistrictAdmin(request.getId());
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
    @Transactional
    public void createSuperAdmin(List<UserRequestDTO> usersList) {
        validateUsers(usersList);
        List<User> users = new ArrayList<>();
        usersList.stream().forEach(userRequest ->
        {
            Set<Role> roles = roleService.getRolesByIds(userRequest.getRoleIds());
            User user = modelMapper.map(userRequest, User.class);
            user.setVillageEffectiveFrom(userRequest.getEffectiveFrom());
            user.getRoles().addAll(roleService.getRolesByIds(userRequest.getRoleIds()));
            user.getSuiteAccess().addAll(roles.stream().map(Role::getSuiteAccessName).collect(Collectors.toSet()));
            users.add(user);
        });
        UserSelectedTenantContextHolder.set(null);
        List<User> userResponse = userRepository.saveAll(users);
        for (User user : userResponse) {
            applyVillageEffectiveFrom(user);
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
            fhirUpdateUser(user);
        }
        return userRepository.save(existingUser);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public UserResponseDTO deleteOrganizationUser(SearchRequestDTO request) {
        if (Objects.isNull(request.getId())) {
            throw new DataNotAcceptableException(2013);
        }
        geoScopeService.assertUserAccessible(request.getId());
        boolean isSuperUser =
                userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                        request.getId(),
                        Constants.ROLE_SUPER_USER);
        if (isSuperUser) {
            throw new DataNotAcceptableException(20005);
        }
        boolean isCommunityApp =  CommonUtil.isCommunityApp(request.getAppTypes());
        String roleName = isCommunityApp ? Constants.PEER_SUPERVISOR : Constants.ROLE_COMMUNITY_HEALTH_ASSISTANT;


        List<UserSupervisor> userSupervisors = new ArrayList<>();
        User existingUser = getUserById(request.getId());
        if (existingUser.getRoles().stream()
                .anyMatch(role -> Objects.equals(roleName, role.getName()))) {
            userSupervisors = userSupervisorRepository.findBySupervisorIdAndIsDeletedAndIsActive(request.getId(), false,
                    true);
            if (!Objects.isNull(request.getTenantIds()) && Constants.ONE == request.getTenantIds().size()) {
                validatePeerSupervisor(userSupervisors, request.getTenantIds(), isCommunityApp);
            }
            userSupervisors.removeIf(userSupervisor -> userSupervisor.getUserId().equals(userSupervisor.getSupervisorId()));
        }
        existingUser.getOrganizations().removeIf(organization -> request.getTenantIds().contains(organization.getId()));
        existingUser.getVillages().removeIf(village -> request.getHealthFacilityLinkedVillages().contains(village.getId()));
        // DELETE mode regardless of outcome below: this call always closes the mapping rows as
        // deleted, even when the user survives the branch further down because they still hold
        // another organisation (the tenantId-reassignment branch only updates the user, it does not
        // delete them). From sk_po's perspective, removing this user from this health facility is an
        // administrative removal of the mapping, not a user going temporarily inactive, independent
        // of whether the user record itself ends up deleted.
        closeMappingsForUser(existingUser.getId(), MappingCloseMode.DELETE);
        if (existingUser.getOrganizations().isEmpty()) {
            if (!userSupervisors.isEmpty()) {
                throw new SpiceValidation(2022);
            }
            removeShasthyaShebikasIfKormi(existingUser);
            deletePeerSupervisorLink(existingUser, request.getId(), isCommunityApp ? Constants.ROLE_CHW : Constants.ROLE_CHP );
            deleteUserTokenByUserName(existingUser.getUsername(), existingUser.getId());
            existingUser.setDeleted(true);
            fhirDeleteUser(existingUser.getFhirId());
            clearOrgListsIfPresent(existingUser);
            syncSupersetDeleteIfEnabled(existingUser);
        } else if (request.getTenantIds().contains(existingUser.getTenantId())) {
            Organization org = existingUser.getOrganizations().stream().findFirst().get();
            if (existingUser.getRoles().stream()
                    .anyMatch(role -> Objects.equals(Constants.ROLE_CHW, role.getName())) && existingUser.getVillages().isEmpty()) {
                throw new SpiceValidation(2027);
            }
            if (org != null) {
                existingUser.setTenantId(org.getId());
            }
        }
        userRepository.save(existingUser);
        UserResponseDTO userResponse = modelMapper.map(existingUser, UserResponseDTO.class);
        // the response re-maps the roles when it is serialised, after this transaction has committed
        UserTransactionExecutor.initialize(existingUser, RESPONSE_ASSOCIATIONS);
        populateShasthyaShebikasForUser(userResponse, existingUser);
        return userResponse;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public UserResponseDTO deactivateOrganizationUser(SearchRequestDTO request) {
        if (Objects.isNull(request.getId())) {
            throw new DataNotAcceptableException(2013);
        }
        geoScopeService.assertUserAccessible(request.getId());
        boolean isCommunityApp = CommonUtil.isCommunityApp(request.getAppTypes());
        String roleName = isCommunityApp ? Constants.ROLE_CHW : Constants.ROLE_CHP;
        User existingUser = getUserById(request.getId());
        // validateProgramOrganizerNotLinkedToSk used to run here and on the delete path above,
        // rejecting either operation while any SK was still mapped to this PO. It is deleted: the
        // documented behaviour is that deactivating or deleting a PO CLOSES the mappings, which
        // closeMappingsForUser now does. The admin is warned up front by the PO form instead.

        if (Objects.nonNull(existingUser.getRoles()) &&
                existingUser.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.ROLE_CHW))) {
            HealthFacility healthFacility = adminApiInterface.getHealthFacilityById(CommonUtil.getAuthToken(), CommonUtil.getClient(), request.getHealthFacilityId());
            Set<Long> villageIds = healthFacility.getLinkedVillages().stream().map(Village::getId).collect(Collectors.toSet());
            existingUser.getVillages().removeIf(villageId -> villageIds.contains(villageId.getId()));
            closeMappingsForUser(existingUser.getId(), MappingCloseMode.DEACTIVATE);
            deletePeerSupervisorLinkByFacility(existingUser, request.getHealthFacilityId());
            deactivateUserFromHealthFacility(request, existingUser);
        } else {
            existingUser.getVillages().clear();
            closeMappingsForUser(existingUser.getId(), MappingCloseMode.DEACTIVATE);
            deletePeerSupervisorLink(existingUser, request.getId(), roleName);
            deleteUserTokenByUserName(existingUser.getUsername(), existingUser.getId());
            existingUser.setActive(false);
            syncSupersetIfEnabled(existingUser);
        }
        userRepository.save(existingUser);
        UserResponseDTO userResponse = modelMapper.map(existingUser, UserResponseDTO.class);
        // the response re-maps the roles when it is serialised, after this transaction has committed
        UserTransactionExecutor.initialize(existingUser, RESPONSE_ASSOCIATIONS);
        populateShasthyaShebikasForUser(userResponse, existingUser);
        return userResponse;
    }

    /**
     * <p>
     * How a {@code sk_po} row is closed. Both modes stamp {@code effective_to} and clear
     * {@code is_active}; only {@code DELETE} also sets {@code is_deleted} and {@code deleted_at}.
     * </p>
     *
     * <p>
     * Keeping the two apart is the point. A closed-because-deactivated row and a
     * closed-because-deleted row are indistinguishable once {@code is_deleted} is set on both, and
     * that flag is the only state a later reactivation decision could act on.
     * </p>
     */
    private enum MappingCloseMode {
        DEACTIVATE,
        DELETE
    }

    /**
     * <p>
     * Closes every open {@code sk_po} row these users appear in, on either side - the mappings they
     * hold as a Shasthya Kormi, the mappings they hold as a Program Organizer, and a Program
     * Organizer's marker row.
     * </p>
     *
     * <p>
     * This is the single cascade for deactivation and deletion. Rows are closed, never removed:
     * {@code sk_po} is effective-dated, so the assignment history has to survive the user going
     * away. {@code effective_to} releases the partial-unique slot either way, so an SK whose PO was
     * deactivated can be re-tagged immediately.
     * </p>
     *
     * <p>
     * Nothing here reopens anything. Reactivation deliberately does not restore a team - see
     * {@link #openMarkerRowsForReactivatedProgramOrganizers}.
     * </p>
     *
     * @param userIds The users being deactivated or deleted.
     * @param mode    Whether this is a deactivation or a deletion.
     */
    private void closeMappingsForUsers(List<Long> userIds, MappingCloseMode mode) {
        if (Objects.isNull(userIds) || userIds.isEmpty()) {
            return;
        }
        List<SkProgramOrganizer> openRows = skProgramOrganizerRepository.findOpenRowsForUsers(userIds);
        if (openRows.isEmpty()) {
            return;
        }
        Date closedAt = new Date();
        openRows.forEach(row -> {
            row.setActive(false);
            row.setEffectiveTo(closedAt);
            if (MappingCloseMode.DELETE == mode) {
                row.setDeleted(true);
                row.setDeletedAt(closedAt);
            }
        });
        skProgramOrganizerRepository.saveAll(openRows);
    }

    /**
     * Single-user form of {@link #closeMappingsForUsers(List, MappingCloseMode)}.
     */
    private void closeMappingsForUser(Long userId, MappingCloseMode mode) {
        if (Objects.isNull(userId)) {
            return;
        }
        closeMappingsForUsers(List.of(userId), mode);
    }

    /**
     * <p>
     * Gives each reactivated Program Organizer a fresh marker row, so a PO that comes back exists in
     * {@code sk_po} again with an empty team.
     * </p>
     *
     * <p>
     * The mapping rows are deliberately <em>not</em> reopened. Reopening a closed row is what broke
     * the sibling {@code ss_sub_village} table in production: reconcile revived a stale row beside
     * an already-open one and the partial unique index rejected the update. The same shape exists
     * here - an SK whose mapping was closed may since have been tagged to another PO - so a
     * reactivated PO starts with no team and the SKs are re-tagged from either form.
     * </p>
     *
     * <p>
     * Role membership is read with a query rather than from {@code user.getRoles()}: the callers
     * hold users that may be detached, where touching the lazy collection would throw.
     * </p>
     *
     * @param userIds The users being reactivated; non-POs among them are ignored.
     */
    private void openMarkerRowsForReactivatedProgramOrganizers(List<Long> userIds) {
        if (Objects.isNull(userIds) || userIds.isEmpty()) {
            return;
        }
        List<Long> programOrganizerIds =
                userRepository.findIdsByIdInAndRoleName(userIds, Constants.ROLE_PROGRAM_ORGANIZER);
        if (programOrganizerIds.isEmpty()) {
            return;
        }
        Set<Long> alreadyMarked = skProgramOrganizerRepository
                .findByPoIdInAndSkIdIsNullAndEffectiveToIsNull(programOrganizerIds).stream()
                .map(SkProgramOrganizer::getPoId)
                .collect(Collectors.toSet());
        List<SkProgramOrganizer> markerRows = programOrganizerIds.stream()
                .filter(poId -> !alreadyMarked.contains(poId))
                .map(poId -> new SkProgramOrganizer(null, poId))
                .toList();
        if (!markerRows.isEmpty()) {
            skProgramOrganizerRepository.saveAll(markerRows);
        }
    }

    /**
     * <p>
     * This method is used to call create or edit API for super set id creation
     * </p>
     *
     * @param user  User entity
     * @return Integer supersetid
     */
    private void syncSupersetIfEnabled(User user) {
        if (Boolean.TRUE.equals(supersetEnable) && user.getInsightId() != null) {
            supersetCreateOrEdit(user);
        }
    }

    private void syncSupersetDeleteIfEnabled(User user) {
        if (Boolean.TRUE.equals(supersetEnable) && user.getInsightId() != null) {
            supersetDelete(user);
        }
    }

    private Integer supersetCreateOrEdit(User user) {
        String token = supersetLogin();
        SupersetUserRequestDto requestDto = new SupersetUserRequestDto();
        requestDto.setActive(user.isActive());
        requestDto.setUsername(user.getUsername());
        requestDto.setId(user.getId());
        requestDto.setFirstName(user.getFirstName());
        requestDto.setLastName(user.getLastName());
        List<Long> healthFacilities = !Objects.isNull(user.getInsightUserOrganization()) ? user.getInsightUserOrganization().stream().map(Organization::getFormDataId).toList() : new ArrayList<>();
        requestDto.setHealthFacilities(healthFacilities);
        String roleName = user.getRoles()
                .stream()
                .filter(role -> role.getGroupName().equals(Constants.INSIGHTS))
                .map(Role::getName)
                .findFirst().orElse(Constants.EMPTY);
        requestDto.setRole(roleName);
        requestDto.setSupersetId(!Objects.isNull(user.getInsightId()) ? user.getInsightId() : null);
        ResponseEntity<Map<String, Object>> response = supersetUserURIInterface.supersetCreateOrEdit(Constants.BEARER.concat(token), requestDto);
        if (Objects.isNull(response.getBody())) {
            throw new SpiceValidation(2031);
        }
        return (Integer) response.getBody().get(Constants.SUPERSET_ID_KEY);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public UserResponseDTO activateAdmin(UserRequestDTO request) {
        geoScopeService.assertUserAccessible(request.getId());
        User user = userRepository.findByIdAndIsDeletedFalse(request.getId());

        if (!Objects.isNull(user)) {

            if (Objects.nonNull(user.getRoles()) && user.getRoles().stream()
                    .anyMatch(role -> Constants.ROLE_CHW.equals(role.getName())
                            || Constants.ROLE_SHASTIYA_KORMI.equals(role.getName()))) {
                if (!Objects.isNull(request.getVillageIds())) {
                    user.setVillages(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(),
                            Constants.BOOLEAN_FALSE, Constants.BOOLEAN_TRUE));
                    user.setVillageEffectiveFrom(request.getEffectiveFrom());
                }

                if (!Objects.isNull(request.getSupervisorId())) {
                    updateSupervisorForUser(request.getId(), request.getSupervisorId());
                }
                DeactivatedHealthFacilityUser deactivatedUser = deactivatedHealthfacilityUserRepository.findByHealthFacilityId(request.getHealthFacilityId());
                if (Objects.nonNull(deactivatedUser)) {
                    Map<Long, Map<String, List<Long>>> removedUsers = new HashMap<>();
                    Map<String, List<Long>> reportMap = newEmptyReportMap();
                    Organization healthFacility = organizationService.getOrganizationById(request.getTenantId());
                    mapOrganization(deactivatedUser, removedUsers, user, reportMap, healthFacility);
                    removeMappedUsers(removedUsers);
                    deactivatedHealthfacilityUserRepository.save(deactivatedUser);
                }
                user.setActive(Boolean.TRUE);
                userRepository.save(user);
                applyVillageEffectiveFrom(user);
            } else {
                user.setActive(Boolean.TRUE);
                userRepository.save(user);
                syncSupersetIfEnabled(user);
            }
            UserResponseDTO userResponse = modelMapper.map(user, UserResponseDTO.class);
            // the response re-maps the roles when it is serialised, after this transaction has committed
            UserTransactionExecutor.initialize(user, RESPONSE_ASSOCIATIONS);
            populateShasthyaShebikasForUser(userResponse, user);
            return userResponse;
        }
        return new UserResponseDTO();
    }

    /**
     * <p>
     * Deletes the peer supervisor link for a given user if they are assigned as CHWs (Community Health Workers).
     * This method checks if the specified user has the role of a CHW. If so, it retrieves all active and non-deleted
     * UserSupervisor entities associated with the user's ID. Each retrieved UserSupervisor entity is then marked as deleted
     * and inactive. This operation is batch-executed to update all affected UserSupervisor entities in the repository.
     * </p>
     *
     * @param existingUser The {@link User} entity whose peer supervisor links are to be deleted.
     * @param id           The unique identifier of the user, used to find associated UserSupervisor entities.
     */
    /**
     * <p>
     * Cascade-removes every Shasthya Shebika (SS) assigned to {@code existingUser} when that user
     * is a Shastiya Kormi (SK), by calling admin-service. Must run before any other irreversible
     * step of SK deletion (FHIR delete, token revocation, Superset delete): if admin-service fails
     * or is unreachable, this throws and propagates uncaught so the surrounding
     * {@code @Transactional} deleteOrganizationUser rolls back entirely. SK deletion is never
     * allowed to succeed while its SS/sub-village mappings remain — no retry is attempted here.
     * </p>
     *
     * @param existingUser The user being deleted.
     */
    private void removeShasthyaShebikasIfKormi(User existingUser) {
        boolean isShasthyaKormi = existingUser.getRoles().stream()
                .anyMatch(role -> Constants.ROLE_SHASTIYA_KORMI.equals(role.getName()));
        if (isShasthyaKormi) {
            adminApiInterface.removeShasthyaShebikasByKormiId(CommonUtil.getAuthToken(), CommonUtil.getClient(),
                    existingUser.getId());
        }
    }

    private void deletePeerSupervisorLink(User existingUser, Long id, String roleName) {
        if (existingUser.getRoles().stream().anyMatch(role -> Objects.equals(roleName, role.getName()))) {
            List<UserSupervisor> supervisors = new ArrayList<>();
            collectAndDeactivateSupervisorLinks(id, supervisors);
            if (!supervisors.isEmpty()) {
                userSupervisorRepository.saveAll(supervisors);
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
        if ((requestData.getEmail()!=null && requestData.getEmail().isBlank()) && (requestData.getUsername()!=null && requestData.getUsername().isBlank())) {
            throw new DataNotAcceptableException(5003);
        }
        User user = null;
        if (requestData.getEmail()!=null && !requestData.getEmail().isBlank()) {
            user = userTransactionExecutor.loadUser(
                    () -> userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(requestData.getEmail()),
                    RESPONSE_ASSOCIATIONS);
        }else{
            user = userTransactionExecutor.loadUser(
                    () -> userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getUsername()),
                    RESPONSE_ASSOCIATIONS);
        }
        UserResponseDTO userDTO = null;

        if (Objects.isNull(user)) {
            return userDTO;
        }
        // UHIS-3796: a DSO learns only that the email or username is taken, not the details of a user outside its
        // districts or with a role it may not manage.
        if (multiDistrictAdminUserPolicy.appliesToCurrentUser()
                && geoScopeService.filterUsersInScope(List.of(user.getId())).isEmpty()) {
            throw new DataConflictException(2002);
        }

        if (CommonUtil.isCommunityApp(requestData.getAppTypes())) {
            if (!user.isActive()) {
                throw new DataConflictException(2033);
            }
            if (Objects.nonNull(user.getTenantId()) && (user.getTenantId().equals(requestData.getTenantId()))) {
                throw new DataConflictException(2002);
            }
            userDTO = modelMapper.map(user, UserResponseDTO.class);
            if (user.getRoles().stream().anyMatch(role -> Constants.ROLE_CHW.equals(role.getName()))) {
                UserSupervisor userSupervisor = userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userDTO.getId());
                if (!Objects.isNull(userSupervisor)) {
                    userDTO.setSupervisor(modelMapper.map(userTransactionExecutor.loadUser(
                            () -> getUserById(userSupervisor.getSupervisorId()), RESPONSE_ASSOCIATIONS),
                            UserResponseDTO.class));
                }
            }
            populateShasthyaShebikasForUser(userDTO, user);
            populateBranchesForUser(userDTO, user);
            return userDTO;
        }
        userDTO = modelMapper.map(user, UserResponseDTO.class);
        populateShasthyaShebikasForUser(userDTO, user);
        populateBranchesForUser(userDTO, user);
        if (user.getRoles().stream().anyMatch(role -> Constants.GROUP_NAME_SPICE.equals(role.getGroupName()))
                && user.getRoles().stream().noneMatch(role -> Constants.ROLE_RED_RISK_USER.equals(role.getName()))) {
            if (Objects.isNull(requestData.getIgnoreTenantId())
                    && Objects.isNull(requestData.getParentOrganizationId())) {
                throw new DataConflictException(11003);
            }
            if (!Objects.isNull(requestData.getParentOrganizationId()) && (user.getOrganizations().stream()
                    .map(Organization::getId).toList().contains(requestData.getIgnoreTenantId()))) {
                throw new DataConflictException(11003);
            }
            if (!Objects.isNull(requestData.getParentOrganizationId())) {
                organizationService.validateParentOrganization(requestData.getParentOrganizationId(), user);
            }
            if (Objects.nonNull(user.getTenantId()) && (user.getTenantId().equals(requestData.getTenantId()))) {
                throw new DataConflictException(2002);
            }
            if (Objects.nonNull(requestData.getIsSiteUsers()) && requestData.getIsSiteUsers() &&
                    Constants.SPICE_WEB_ROLES.containsValue(userDTO.getDefaultRoleName())) {
                throw new DataConflictException(11003);
            }
            if (Constants.SPICE_CFR_ROLES.values().contains(userDTO.getDefaultRoleName())) {
                throw new BadRequestException(1106);
            }
            if (UserContextHolder.getUserDto()
                    .getRoles()
                    .stream()
                    .anyMatch(role -> role.getName().equals(Constants.ROLE_HEALTH_FACILITY_ADMIN))
                    && userDTO.getDefaultRoleName().equals(Constants.ROLE_HEALTH_FACILITY_ADMIN)) {
                throw new InvalidPathException(50007);
            }
        }
        return userDTO;
    }

    /**
     * {@inheritDoc}
     */
    public Map<Long, User> getUsersByIdsAsMap(List<Long> ids) {
        // the caller adds an organization to each user, so the organizations must be loaded with them
        List<User> users = userTransactionExecutor.loadUsers(() -> getUsersByIds(ids), Association.ORGANIZATIONS);
        Map<Long, User> usersMap = new HashMap<>();
        users.forEach(user -> {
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
        return roleService.getRoleGroups(request);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> resetUserPassword(String token, Map<String, String> userInfo) {
        User user = requireNewPassword(token, userInfo, 1003, 1004);
        setPassword(user, userInfo.get(FieldConstants.PASSWORD));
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
        if (!PasswordCredentials.hasPassword(user)) {
            setPassword(user, userInfo.get(FieldConstants.PASSWORD));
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

        if (!PasswordCredentials.matches(user, requestDTO.getOldPassword())) {
            throw new DataConflictException(1015);
        }

        if (PasswordCredentials.matches(user, requestDTO.getNewPassword())) {
            Logger.logWarn(StringUtil.constructString(ErrorConstants.SAME_PASSWORD));
            throw new SpiceValidation(1004);
        }
        setPassword(user, requestDTO.getNewPassword());
        userRepository.save(user);
    }

    private User requireNewPassword(String token, Map<String, String> userInfo, int missingCode, int samePwdCode) {
        if (Objects.isNull(userInfo.get(FieldConstants.PASSWORD))) {
            throw new DataNotAcceptableException(missingCode);
        }
        User user = verifyJwtToken(token);
        if (PasswordCredentials.matches(user, userInfo.get(FieldConstants.PASSWORD))) {
            Logger.logWarn(StringUtil.constructString(ErrorConstants.SAME_PASSWORD));
            throw new SpiceValidation(samePwdCode);
        }
        return user;
    }

    /**
     * used to set password to user
     *
     * @param user     user objecct
     * @param password password
     */
    private void setPassword(User user, String password) {
        // A changed password must also end any Remember me session issued under the old one (UHIS-2851).
        if (Objects.nonNull(user.getId())) {
            persistentSessionRevoker.revokeForUsers(List.of(user.getId()));
        }
        storePassword(user, password);
        user.setIsBlocked(Boolean.FALSE);
        user.setBlockedDate(null);
        user.setInvalidLoginTime(null);
        user.setForgetPasswordTime(null);
        user.setInvalidLoginAttempts(Constants.ZERO);
        user.setForgetPasswordCount(Constants.ZERO);
        user.setForgetPasswordToken(null);
        user.setForgetPasswordShortToken(null);
        user.setForgetPasswordTokenExpiresAt(null);
    }

    /**
     * Hashes (or stores, while hashing is disabled) a password supplied on a create path.
     */
    private void storeSuppliedPassword(User user) {
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            storePassword(user, user.getPassword());
        }
    }

    private void storePassword(User user, String password) {
        if (!PasswordCredentials.isAcceptable(password)) {
            throw new DataNotAcceptableException(1003);
        }
        PasswordCredentials.replace(user, password, passwordHashingEnabled);
    }

    /**
     * {@inheritDoc}
     */
    public List<VillageDTO> getUserVillages(Long userId) {
        User user = userTransactionExecutor.loadUser(() -> getUserById(userId), Association.VILLAGES);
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
    public List<Long> getUserVillageIds(Long userId) {
        if (!userRepository.existsByIdAndIsDeletedFalseAndIsActiveTrue(userId)) {
            throw new DataNotFoundException(2003);
        }
        return userRepository.findVillageIdsByUserId(userId).stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO getUserResponseById(Long userId) {
        User user = userTransactionExecutor.loadUser(() -> getUserById(userId), RESPONSE_ASSOCIATIONS);
        return modelMapper.map(user, UserResponseDTO.class);
    }

    /**
     * {@inheritDoc}
     */
    public List<UserResponseDTO> getUserResponsesByIds(List<Long> ids) {
        List<User> users = userTransactionExecutor.loadUsers(() -> getUsersByIds(ids), RESPONSE_ASSOCIATIONS);
        return modelMapper.map(users, new TypeToken<List<UserResponseDTO>>() {
        }.getType());
    }

    /**
     * Resolves tenant ID from user or current context (Phase 3 assignment helpers).
     */
    private Long getTenantIdFromUserOrContext(User user) {
        return user.getTenantId() != null ? user.getTenantId() : UserContextHolder.getUserDto().getTenantId();
    }

    @Override
    @Transactional
    public void setBranchesForUser(Long userId, List<Long> branchIds) {
        User user = getUserById(userId);
        Long tenantId = getTenantIdFromUserOrContext(user);
        applyGeoMappingUpsert(userId, branchIds, tenantId,
                userBranchRepository::findByUserId,
                UserBranch::getBranchId,
                (id, tid) -> { UserBranch ub = new UserBranch(); ub.setUserId(userId); ub.setBranchId(id); ub.setTenantId(tid); ub.setActive(true); ub.setDeleted(false); return ub; },
                userBranchRepository::saveAll);
    }

    @Override
    public List<UserBranchDTO> getBranchesByUserId(Long userId) {
        getUserById(userId);
        List<UserBranch> list = userBranchRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId);
        List<UserBranchDTO> result = new ArrayList<>();
        if (list.isEmpty()) {
            return result;
        }
        List<Long> branchIds = list.stream().map(UserBranch::getBranchId).distinct().collect(Collectors.toList());
        Map<Long, Branch> branchMap = branchRepository.findAllById(branchIds).stream()
                .collect(Collectors.toMap(Branch::getId, b -> b));
        for (UserBranch ub : list) {
            UserBranchDTO dto = new UserBranchDTO();
            dto.setId(ub.getId());
            dto.setUserId(ub.getUserId());
            dto.setBranchId(ub.getBranchId());
            Branch b = branchMap.get(ub.getBranchId());
            if (b != null) {
                dto.setBranchName(b.getName());
                dto.setBranchCode(b.getCurrentAccountCode());
            }
            result.add(dto);
        }
        return result;
    }

    @Override
    public Map<Long, List<UserBranchDTO>> getBranchesByUserIds(Set<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new HashMap<>();
        }
        Map<Long, List<UserBranchDTO>> result = new LinkedHashMap<>();
        userIds.forEach(userId -> result.put(userId, new ArrayList<>()));

        List<UserBranch> userBranches = userBranchRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(userIds);
        if (userBranches == null || userBranches.isEmpty()) {
            return result;
        }

        List<Long> branchIds = userBranches.stream()
                .map(UserBranch::getBranchId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (branchIds.isEmpty()) {
            return result;
        }

        Map<Long, Branch> branchMap = branchRepository.findAllById(branchIds).stream()
                .collect(Collectors.toMap(Branch::getId, b -> b));

        for (UserBranch userBranch : userBranches) {
            Long currentUserId = userBranch.getUserId();
            if (currentUserId == null) {
                continue;
            }
            List<UserBranchDTO> branches = result.get(currentUserId);
            if (branches == null) {
                continue;
            }
            UserBranchDTO dto = new UserBranchDTO();
            dto.setId(userBranch.getId());
            dto.setUserId(currentUserId);
            dto.setBranchId(userBranch.getBranchId());
            Branch branch = branchMap.get(userBranch.getBranchId());
            if (branch != null) {
                dto.setBranchName(branch.getName());
                dto.setBranchCode(branch.getCurrentAccountCode());
            }
            branches.add(dto);
        }
        return result;
    }

    @Override
    @Transactional
    public void setDistrictsForUser(Long userId, List<Long> districtIds) {
        User user = getUserById(userId);
        Long tenantId = getTenantIdFromUserOrContext(user);
        applyGeoMappingUpsert(userId, districtIds, tenantId,
                userDistrictRepository::findByUserId,
                UserDistrict::getDistrictId,
                (id, tid) -> { UserDistrict ud = new UserDistrict(); ud.setUserId(userId); ud.setDistrictId(id); ud.setTenantId(tid); ud.setActive(true); ud.setDeleted(false); return ud; },
                userDistrictRepository::saveAll);
    }

    @Override
    @Transactional
    public void setDivisionsForUser(Long userId, List<Long> divisionIds) {
        User user = getUserById(userId);
        Long tenantId = getTenantIdFromUserOrContext(user);
        applyGeoMappingUpsert(userId, divisionIds, tenantId,
                userDivisionRepository::findByUserId,
                UserDivision::getDivisionId,
                (id, tid) -> { UserDivision ud = new UserDivision(); ud.setUserId(userId); ud.setDivisionId(id); ud.setTenantId(tid); ud.setActive(true); ud.setDeleted(false); return ud; },
                userDivisionRepository::saveAll);
    }

    @Override
    public List<UserDistrictDTO> getDistrictsByUserId(Long userId) {
        getUserById(userId);
        List<UserDistrict> list = userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId);
        List<UserDistrictDTO> result = new ArrayList<>();
        if (list.isEmpty()) {
            return result;
        }
        List<Long> districtIds = list.stream().map(UserDistrict::getDistrictId).distinct().collect(Collectors.toList());
        Map<Long, District> districtMap = districtRepository.findAllById(districtIds).stream()
                .collect(Collectors.toMap(District::getId, d -> d));
        for (UserDistrict ud : list) {
            UserDistrictDTO dto = new UserDistrictDTO();
            dto.setId(ud.getId());
            dto.setUserId(ud.getUserId());
            dto.setDistrictId(ud.getDistrictId());
            District d = districtMap.get(ud.getDistrictId());
            if (d != null) {
                dto.setDistrictName(d.getName());
            }
            result.add(dto);
        }
        return result;
    }

    /** Roles that see only explicitly assigned geo (upazila/district/branch) in report filter APIs. */
    private static final List<String> ASSIGNED_GEO_SCOPED_ROLES = List.of(
            Constants.ROLE_AREA_MANAGER,
            Constants.ROLE_DIVISIONAL_MANAGER);

    @Override
    @Transactional(readOnly = true)
    public List<UpazilaDTO> getReportUpazilasForUser(List<Long> districtIds) {
        List<Long> distinctDistrictIds = districtIds == null ? List.of() : districtIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (distinctDistrictIds.isEmpty()) {
            throw new BadRequestException(2019);
        }
        UserContextDTO userContext = UserContextHolder.getUserDto();
        if (userContext == null || userContext.getId() == null) {
            throw new UnauthorizedException(401);
        }
        Long userId = userContext.getId();
        getUserById(userId);

        boolean areaManager = userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER));
        boolean districtScopedRole = !areaManager && hasDistrictScopedRole(userId);

        List<Chiefdom> chiefdoms;
        if (areaManager) {
            List<Long> assignedChiefdomIds = userChiefdomRepository
                    .findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId).stream()
                    .map(UserChiefdom::getChiefdomId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            if (assignedChiefdomIds.isEmpty()) {
                return List.of();
            }
            chiefdoms = chiefdomRepository.findActiveChiefdomsByDistrictIdInAndIdIn(
                    distinctDistrictIds, assignedChiefdomIds);
        } else if (districtScopedRole) {
            List<Long> assignedDistrictIds = getAssignedDistrictIds(userId);
            List<Long> allowedDistrictIds = distinctDistrictIds.stream()
                    .filter(assignedDistrictIds::contains)
                    .toList();
            if (allowedDistrictIds.isEmpty()) {
                return List.of();
            }
            chiefdoms = chiefdomRepository.findActiveChiefdomsByDistrictIdIn(allowedDistrictIds);
        } else {
            chiefdoms = chiefdomRepository.findActiveChiefdomsByDistrictIdIn(distinctDistrictIds);
        }

        if (chiefdoms == null || chiefdoms.isEmpty()) {
            return List.of();
        }
        return chiefdoms.stream().map(this::toUpazilaDto).toList();
    }

    /**
     * True when the user holds an active role whose {@code geo_scope_level} is {@code DISTRICT}: today
     * {@code MULTI_DISTRICT_ADMIN} (DSO), {@code HO} and {@code DIVISIONAL_MANAGER}. Read from the database,
     * not role names, so a role moved to DISTRICT later is covered (UHIS-3796).
     */
    private boolean hasDistrictScopedRole(Long userId) {
        List<String> levels = userRepository.findActiveGeoScopeLevelsByUserId(userId);
        return levels != null && levels.contains(GeoScopeResolver.LEVEL_DISTRICT);
    }

    private List<Long> getAssignedDistrictIds(Long userId) {
        return userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId).stream()
                .map(UserDistrict::getDistrictId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private UpazilaDTO toUpazilaDto(Chiefdom chiefdom) {
        UpazilaDTO dto = new UpazilaDTO();
        dto.setId(chiefdom.getId());
        dto.setName(chiefdom.getName());
        dto.setCode(chiefdom.getCode());
        dto.setTenantId(chiefdom.getTenantId());
        dto.setCountryId(chiefdom.getCountryId());
        dto.setDistrictId(chiefdom.getDistrictId());
        return dto;
    }

    // Reuse ASSIGNED_GEO_SCOPED_ROLES for district scoping.

    @Override
    @Transactional(readOnly = true)
    public List<DistrictDTO> getReportDistrictsForUser(List<Long> divisionIds) {
        List<Long> distinctDivisionIds = divisionIds == null ? List.of() : divisionIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        UserContextDTO userContext = UserContextHolder.getUserDto();
        if (userContext == null || userContext.getId() == null) {
            throw new UnauthorizedException(401);
        }
        Long userId = userContext.getId();
        User user = getUserById(userId);

        boolean areaManager = userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER));
        boolean districtScopedRole = !areaManager && hasDistrictScopedRole(userId);

        List<District> districts;
        if (areaManager) {
            // AM scope is chiefdom-based — derive allowed districts from assigned chiefdoms
            List<Long> assignedChiefdomIds = userChiefdomRepository
                    .findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId).stream()
                    .map(UserChiefdom::getChiefdomId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            if (assignedChiefdomIds.isEmpty()) {
                return List.of();
            }
            List<Long> derivedDistrictIds = chiefdomRepository.findAllById(assignedChiefdomIds).stream()
                    .map(Chiefdom::getDistrictId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            if (derivedDistrictIds.isEmpty()) {
                return List.of();
            }
            districts = distinctDivisionIds.isEmpty()
                    ? districtRepository.findActiveDistrictsByIdIn(derivedDistrictIds)
                    : districtRepository.findActiveDistrictsByDivisionIdInAndIdIn(distinctDivisionIds, derivedDistrictIds);
        } else if (districtScopedRole) {
            List<Long> assignedDistrictIds = getAssignedDistrictIds(userId);
            if (assignedDistrictIds.isEmpty()) {
                return List.of();
            }
            districts = distinctDivisionIds.isEmpty()
                    ? districtRepository.findActiveDistrictsByIdIn(assignedDistrictIds)
                    : districtRepository.findActiveDistrictsByDivisionIdInAndIdIn(distinctDivisionIds, assignedDistrictIds);
        } else {
            if (distinctDivisionIds.isEmpty()) {
                Long countryId = user.getCountry() != null ? user.getCountry().getId() : null;
                districts = districtRepository.findActiveDistrictsByCountryAndDivision(countryId, null);
            } else {
                districts = districtRepository.findActiveDistrictsByDivisionIdIn(distinctDivisionIds);
            }
        }

        if (districts == null || districts.isEmpty()) {
            return List.of();
        }
        return districts.stream().map(this::toDistrictDto).toList();
    }

    /**
     * Applies the DSO user checks (location and roles, see {@link GeoScopeService#assertUserAccessible}) to
     * an endpoint that has no location check of its own. Other roles keep today's behaviour (UHIS-3796).
     */
    private void assertAccessibleToMultiDistrictAdmin(Long userId) {
        if (multiDistrictAdminUserPolicy.appliesToCurrentUser()) {
            geoScopeService.assertUserAccessible(userId);
        }
    }

    /**
     * UHIS-3593: {@code geoScope.getScopeType()} used to tell DM and HO apart via
     * {@code ScopeType.HEAD_OFFICE} - that distinction was dropped when DM/HO were merged into one
     * data-driven DISTRICT scope level (they resolve identical district data either way). This one
     * call site genuinely needs to know "is the caller specifically HO" - a hierarchy-visibility
     * rule (HO can see DM-role users in the list; DM cannot see DM peers), not a geo-scope one - so
     * it checks the role directly instead, same fallback-aware check
     * {@link com.mdtlabs.coreplatform.userservice.service.geoscope.GeoScopeServiceImpl} itself uses.
     */
    private boolean isHeadOffice(UserContextDTO userContext) {
        boolean hasRoleInToken = userContext.getRoles() != null
                && userContext.getRoles().stream().anyMatch(role -> Constants.ROLE_HO.equals(role.getName()));
        return hasRoleInToken || userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                userContext.getId(), Constants.ROLE_HO);
    }

    private List<Long> filterChiefdomIdsByDistricts(List<Long> chiefdomIds, List<Long> districtIds) {
        Set<Long> districtIdSet = new HashSet<>(districtIds);
        return chiefdomRepository.findByIdInAndIsDeletedFalse(chiefdomIds).stream()
                .filter(chiefdom -> districtIdSet.contains(chiefdom.getDistrictId()))
                .map(Chiefdom::getId)
                .toList();
    }

    private DistrictDTO toDistrictDto(District district) {
        DistrictDTO dto = new DistrictDTO();
        dto.setId(district.getId());
        dto.setName(district.getName());
        dto.setCode(district.getCode());
        dto.setTenantId(district.getTenantId());
        dto.setStatus(district.getStatus());
        dto.setCountryId(district.getCountryId());
        dto.setDivisionId(district.getDivisionId());
        return dto;
    }

    // Reuse ASSIGNED_GEO_SCOPED_ROLES for branch scoping.

    @Override
    @Transactional(readOnly = true)
    public List<BranchDTO> getReportBranchesForUser(Long chiefdomId) {
        if (chiefdomId == null) {
            throw new BadRequestException(2019);
        }
        UserContextDTO userContext = UserContextHolder.getUserDto();
        if (userContext == null || userContext.getId() == null) {
            throw new UnauthorizedException(401);
        }
        Long userId = userContext.getId();
        getUserById(userId);

        boolean branchScopedByAssignment = userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, ASSIGNED_GEO_SCOPED_ROLES);

        Collection<Long> scopedBranchIds = null;
        if (branchScopedByAssignment) {
            List<Long> assignedBranchIds = userBranchRepository
                    .findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId).stream()
                    .map(UserBranch::getBranchId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            if (assignedBranchIds.isEmpty()) {
                return List.of();
            }
            scopedBranchIds = assignedBranchIds;
        } else if (hasDistrictScopedRole(userId)) {
            // DSO and HO have no branch tags: they see the branches in their assigned districts (UHIS-3796).
            List<Long> assignedDistrictIds = getAssignedDistrictIds(userId);
            if (assignedDistrictIds.isEmpty()
                    || filterChiefdomIdsByDistricts(List.of(chiefdomId), assignedDistrictIds).isEmpty()) {
                return List.of();
            }
        }

        BranchReportFilterCriteria criteria = BranchReportFilterCriteria.builder()
                .upazilaId(chiefdomId)
                .branchIds(scopedBranchIds)
                .build();

        List<Branch> branches = branchRepository.findAll(BranchSpecification.forReport(criteria));
        if (branches == null || branches.isEmpty()) {
            return List.of();
        }
        return mapBranchesToDtos(branches);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserRoleSummaryDTO> getUsersByBranchesAndRoles(BranchUsersReportRequestDTO request) {
        if (request == null) {
            throw new BadRequestException(2019);
        }
        List<String> roleNames = request.getUserRoles();
        List<Long> requestedBranchIds = request.getBranchIds();
        if (roleNames == null || roleNames.isEmpty() || requestedBranchIds == null || requestedBranchIds.isEmpty()) {
            return Collections.emptyList();
        }

        // Session user is required to enforce AM/DM branch scoping.
        UserContextDTO userContext = UserContextHolder.getUserDto();
        if (userContext == null || userContext.getId() == null) {
            throw new UnauthorizedException(401);
        }
        Long userId = userContext.getId();
        getUserById(userId);

        List<Long> sanitizedRequestedBranchIds = requestedBranchIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (sanitizedRequestedBranchIds.isEmpty()) {
            return Collections.emptyList();
        }

        boolean branchScopedByAssignment = userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, ASSIGNED_GEO_SCOPED_ROLES);

        List<Long> effectiveBranchIds = sanitizedRequestedBranchIds;
        if (branchScopedByAssignment) {
            List<Long> assignedBranchIds = userBranchRepository
                    .findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId).stream()
                    .map(UserBranch::getBranchId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            if (assignedBranchIds.isEmpty()) {
                return Collections.emptyList();
            }

            Set<Long> allowedBranchIdSet = new HashSet<>(assignedBranchIds);
            effectiveBranchIds = sanitizedRequestedBranchIds.stream()
                    .filter(allowedBranchIdSet::contains)
                    .distinct()
                    .toList();
            if (effectiveBranchIds.isEmpty()) {
                return Collections.emptyList();
            }
        } else if (hasDistrictScopedRole(userId)) {
            // DSO and HO: keep only the requested branches inside their assigned districts (UHIS-3796).
            Set<Long> assignedDistrictIds = new HashSet<>(getAssignedDistrictIds(userId));
            if (assignedDistrictIds.isEmpty()) {
                return Collections.emptyList();
            }
            effectiveBranchIds = branchRepository
                    .findByIdInAndIsDeletedFalseOrderByNameAsc(new HashSet<>(sanitizedRequestedBranchIds)).stream()
                    .filter(branch -> assignedDistrictIds.contains(branch.getDistrictId()))
                    .map(Branch::getId)
                    .toList();
            if (effectiveBranchIds.isEmpty()) {
                return Collections.emptyList();
            }
        }

        Set<Role> roles = roleService.getRolesByName(roleNames);
        if (roles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> roleIds = roles.stream().map(Role::getId).toList();
        List<User> users = userRepository.findUsersByRoleIdsAndBranchIds(roleIds, effectiveBranchIds);
        return mapUsersToRoleSummaries(users, roleIds);
    }

    private List<UserRoleSummaryDTO> mapUsersToRoleSummaries(List<User> users, List<Long> roleIds) {
        return users.stream().map(user -> {
            String fullName = Stream.of(user.getFirstName(), user.getLastName())
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(name -> !name.isEmpty())
                    .collect(Collectors.joining(" "));
            fullName = fullName.isEmpty() ? null : fullName;
            String roleName = user.getRoles().stream()
                    .filter(role -> roleIds.contains(role.getId()))
                    .map(Role::getName)
                    .findFirst()
                    .orElse(null);
            return new UserRoleSummaryDTO(user.getId(), fullName, user.getUsername(), roleName);
        }).toList();
    }

    private List<BranchDTO> mapBranchesToDtos(List<Branch> branches) {
        List<Long> districtIds = branches.stream()
                .map(Branch::getDistrictId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        List<Long> chiefdomIds = branches.stream()
                .map(Branch::getChiefdomId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<Long, District> districtMap = districtIds.isEmpty()
                ? Map.of()
                : districtRepository.findAllById(districtIds).stream()
                        .collect(Collectors.toMap(District::getId, d -> d));
        Map<Long, Chiefdom> chiefdomMap = chiefdomIds.isEmpty()
                ? Map.of()
                : chiefdomRepository.findAllById(chiefdomIds).stream()
                        .collect(Collectors.toMap(Chiefdom::getId, c -> c));

        return branches.stream().map(branch -> toBranchDto(branch, districtMap, chiefdomMap)).toList();
    }

    private BranchDTO toBranchDto(Branch branch, Map<Long, District> districtMap, Map<Long, Chiefdom> chiefdomMap) {
        BranchDTO dto = new BranchDTO();
        dto.setId(branch.getId());
        dto.setName(branch.getName());
        dto.setCode(branch.getCode());
        dto.setCurrentAccountCode(branch.getCurrentAccountCode());
        dto.setDistrictId(branch.getDistrictId());
        dto.setChiefdomId(branch.getChiefdomId());
        dto.setSkPositionCount(branch.getSkPositionCount());
        dto.setSsPositionCount(branch.getSsPositionCount());
        dto.setPoPositionCount(branch.getPoPositionCount());
        dto.setFoPositionCount(branch.getFoPositionCount());
        dto.setIsActive(branch.isActive());
        if (branch.getDistrictId() != null) {
            District district = districtMap.get(branch.getDistrictId());
            if (district != null) {
                dto.setDistrictName(district.getName());
            }
        }
        if (branch.getChiefdomId() != null) {
            Chiefdom chiefdom = chiefdomMap.get(branch.getChiefdomId());
            if (chiefdom != null) {
                dto.setChiefdomName(chiefdom.getName());
            }
        }
        return dto;
    }

    @Override
    @Transactional
    public void setUpazilasForUser(Long userId, List<Long> chiefdomIds) {
        User user = getUserById(userId);
        Long tenantId = getTenantIdFromUserOrContext(user);
        applyGeoMappingUpsert(userId, chiefdomIds, tenantId,
                userChiefdomRepository::findByUserId,
                UserChiefdom::getChiefdomId,
                (id, tid) -> { UserChiefdom uc = new UserChiefdom(); uc.setUserId(userId); uc.setChiefdomId(id); uc.setTenantId(tid); uc.setActive(true); uc.setDeleted(false); return uc; },
                userChiefdomRepository::saveAll);
    }

    private <E extends TenantBaseEntity> void applyGeoMappingUpsert(
            Long userId, List<Long> entityIds, Long tenantId,
            java.util.function.Function<Long, List<E>> fetchExisting,
            java.util.function.Function<E, Long> getEntityId,
            java.util.function.BiFunction<Long, Long, E> createEntity,
            java.util.function.Consumer<List<E>> saveAll) {
        if (entityIds == null) {
            return;
        }
        Set<Long> newIds = new LinkedHashSet<>(entityIds);
        List<E> existingMappings = fetchExisting.apply(userId);
        // Use a merge function to handle legacy duplicate rows:
        // prefer the active row; if both have the same active state prefer the highest id
        // so we consistently touch one row rather than throwing IllegalStateException.
        Map<Long, E> existingMap = existingMappings.stream()
                .collect(Collectors.toMap(
                        getEntityId,
                        e -> e,
                        (a, b) -> {
                            if (!a.isDeleted() && a.isActive() && (b.isDeleted() || !b.isActive())) return a;
                            if (!b.isDeleted() && b.isActive() && (a.isDeleted() || !a.isActive())) return b;
                            return (a.getId() != null && b.getId() != null && a.getId() >= b.getId()) ? a : b;
                        }));
        List<E> toSave = new ArrayList<>();
        for (Long id : newIds) {
            E existing = existingMap.get(id);
            if (existing != null) {
                existing.setDeleted(false);
                existing.setActive(true);
                toSave.add(existing);
            } else {
                toSave.add(createEntity.apply(id, tenantId));
            }
        }
        for (Map.Entry<Long, E> entry : existingMap.entrySet()) {
            if (!newIds.contains(entry.getKey())) {
                E e = entry.getValue();
                e.setDeleted(true);
                e.setActive(false);
                toSave.add(e);
            }
        }
        saveAll.accept(toSave);
    }

    @Override
    public List<UserChiefdomDTO> getUpazilasByUserId(Long userId) {
        getUserById(userId);
        List<UserChiefdom> list = userChiefdomRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId);
        List<UserChiefdomDTO> result = new ArrayList<>();
        if (list.isEmpty()) {
            return result;
        }
        List<Long> chiefdomIds = list.stream().map(UserChiefdom::getChiefdomId).distinct().collect(Collectors.toList());
        Map<Long, Chiefdom> chiefdomMap = chiefdomRepository.findAllById(chiefdomIds).stream()
                .collect(Collectors.toMap(Chiefdom::getId, c -> c));
        for (UserChiefdom uc : list) {
            UserChiefdomDTO dto = new UserChiefdomDTO();
            dto.setId(uc.getId());
            dto.setUserId(uc.getUserId());
            dto.setChiefdomId(uc.getChiefdomId());
            Chiefdom c = chiefdomMap.get(uc.getChiefdomId());
            if (c != null) {
                dto.setChiefdomName(c.getName());
            }
            result.add(dto);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    public void phoneNumberValidation(SearchRequestDTO request) {
        User user = userRepository.findByPhoneNumberAndCountryCodeAndIsDeletedFalse(request.getPhoneNumber(), request.getCountryCode());
        if (request.getPhoneNumber().matches(Constants.NUMBER_ZERO_REGEX) || (!request.getPhoneNumber().matches(Constants.NUMBER_REGEX))) {
            throw new BadRequestException(2019);
        }
        if (!Objects.isNull(user) && !user.getId().equals(request.getId())) {
            throw new DataConflictException(2018);
        }
    }

    /**
     * {@inheritDoc}
     */
    public List<UserResponseDTO> getPeerSupervisor(SearchRequestDTO request) {
        List<Long> childTenantIds = new ArrayList<>();
        Map<Long, List<Long>> tenants = organizationUtil.getParentChildTenantMap();
        request.getTenantIds().forEach(tenantId -> {
            childTenantIds.addAll(tenants.get(tenantId));
            request.setTenantIds(childTenantIds);
        });
        List<UserResponseDTO> peerSupervisors = getPeerSupervisorByTenants(request);
        return peerSupervisors;
    }

    /**
     * {@inheritDoc}
     */
    public List<UserResponseDTO> getPeerSupervisorByTenants(SearchRequestDTO request) {
        List<User> peerSupervisors = new ArrayList<>();
        Set<Long> tenantIds = new HashSet<>(request.getTenantIds());
        String roleName = CommonUtil.isCommunityApp(request.getAppTypes()) ? Constants.PEER_SUPERVISOR
                : Constants.ROLE_COMMUNITY_HEALTH_ASSISTANT;
        peerSupervisors.addAll(userTransactionExecutor.loadUsers(
                () -> userRepository.getUsersByRoleName(roleName, tenantIds), RESPONSE_ASSOCIATIONS));
        // UHIS-3796: the tenant ids come from the request, so a DSO gets only the supervisors inside its districts.
        // By location only: the facility form shows them, and a DSO may not manage these roles.
        if (multiDistrictAdminUserPolicy.appliesToCurrentUser()) {
            Set<Long> inArea = geoScopeService.filterUsersInArea(peerSupervisors.stream().map(User::getId).toList());
            peerSupervisors.removeIf(supervisor -> !inArea.contains(supervisor.getId()));
        }
        return modelMapper.map(peerSupervisors, new TypeToken<List<UserResponseDTO>>() {
        }.getType());
    }

    /**
     * {@inheritDoc}
     */
    public List<UserResponseDTO> getAllMobileUsers() {
        String client = UserContextHolder.getUserDto().getClient();
        return mapUsersToUserResponseDTO(userTransactionExecutor.loadUsers(
                () -> userRepository.findAllBySuiteAccess(client), LIST_RESPONSE_ASSOCIATIONS));
    }

    /**
     * {@inheritDoc}
     */
    public List<UserResponseDTO> getAllUsersByTenantId(SearchRequestDTO request) {
        if (Objects.isNull(request.getTenantId())) {
            throw new DataNotFoundException(1108);
        }
        List<User> users = userTransactionExecutor.loadUsers(
                () -> userRepository.findAllByTenantId(List.of(request.getTenantId())), LIST_RESPONSE_ASSOCIATIONS);
        // UHIS-3796: a geo-scoped caller (DSO, HO, DM, AM) sees only the users it may see. Filtered rather than
        // refused, so the district and upazila details pages that call this still open; no-op when unscoped.
        Set<Long> visibleIds = geoScopeService.filterUsersInScope(users.stream().map(User::getId).toList());
        return mapUsersToUserResponseDTO(users.stream().filter(user -> visibleIds.contains(user.getId())).toList());
    }

    /**
     * <p>
     * Converts a list of {@link User} entities into a list of {@link UserResponseDTO} objects.
     * This method iterates over each {@link User} in the provided list, creating a new {@link UserResponseDTO}
     * for each, and populates it with the user's details such as ID, username, phone number, first name, last name,
     * FHIR ID, roles, and organizations. The resulting list of {@link UserResponseDTO} objects is then returned.
     * </p>
     *
     * @param users A list of {@link User} entities that need to be converted into {@link UserResponseDTO} objects.
     * @return A list of {@link UserResponseDTO} objects corresponding to the provided list of {@link User} entities.
     */
    private List<UserResponseDTO> mapUsersToUserResponseDTO(List<User> users) {
        List<UserResponseDTO> userResponseDTOs = new ArrayList<>();
        for (User user : users) {
            UserResponseDTO userResponseDTO = new UserResponseDTO();
            userResponseDTO.setId(user.getId());
            userResponseDTO.setUsername(user.getUsername());
            userResponseDTO.setPhoneNumber(user.getPhoneNumber());
            userResponseDTO.setSuiteAccess(user.getSuiteAccess());
            userResponseDTO.setFirstName(user.getFirstName());
            userResponseDTO.setLastName(user.getLastName());
            userResponseDTO.setFhirId(user.getFhirId());
            userResponseDTO.setRoles(user.getRoles());
            userResponseDTO.setOrganizations(user.getOrganizations());
            userResponseDTO.setGender(user.getGender());
            userResponseDTO.setCountryCode(user.getCountryCode());
            userResponseDTO.setTimezone(user.getTimezone());
            userResponseDTO.setDesignation(user.getDesignation());
            userResponseDTO.setReportUserOrganization(user.getReportUserOrganization());
            if (Objects.nonNull(user.getInsightUserOrganization())
                    && !user.getInsightUserOrganization().isEmpty()) {
                userResponseDTO.setInsightUserOrganization(
                        modelMapper.map(user.getInsightUserOrganization(), new TypeToken<List<OrganizationDTO>>() {
                }.getType()));
            }
            userResponseDTOs.add(userResponseDTO);
        }
        populateShasthyaShebikasForUsers(userResponseDTOs, users);
        populateBranchesForUsers(userResponseDTOs, users);
        return userResponseDTOs;
    }

    private List<UserResponseDTO> buildUserListResponses(List<User> users) {
        if (users == null || users.isEmpty()) {
            return Collections.emptyList();
        }
        List<UserResponseDTO> userResponseDTOs = modelMapper.map(users, new TypeToken<List<UserResponseDTO>>() {
        }.getType());
        // the DTO keeps the roles and organizations by reference and re-maps them when it is serialised, after the
        // transaction of the caller has closed
        UserTransactionExecutor.initialize(users, LIST_RESPONSE_ASSOCIATIONS);
        enrichUserListResponses(userResponseDTOs, users);
        return userResponseDTOs;
    }

    private List<Long> extractOrderedUserIds(List<Map<String, Object>> mappedResult) {
        if (mappedResult == null || mappedResult.isEmpty()) {
            return Collections.emptyList();
        }
        return mappedResult.stream()
                .map(row -> toLong(row.get(Constants.ID)))
                .filter(Objects::nonNull)
                .toList();
    }

    private List<User> loadUsersForListResponse(List<Long> orderedUserIds) {
        if (orderedUserIds == null || orderedUserIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<User> loadedUsers = userRepository.findWithListResponseAssociationsByIdIn(
                orderedUserIds.stream().distinct().toList());
        if (loadedUsers == null || loadedUsers.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, User> usersById = loadedUsers.stream()
                .collect(Collectors.toMap(User::getId, user -> user, (left, right) -> left));
        return orderedUserIds.stream()
                .map(usersById::get)
                .filter(Objects::nonNull)
                .toList();
    }

    private void enrichUserListResponses(List<UserResponseDTO> userResponseDTOs, List<User> users) {
        geoEnrichmentUtil.enrichFromUserAssignments(userResponseDTOs);
        enrichGeoForProgramOrganizers(userResponseDTOs, users);
    }

    private Map<Long, List<ShasthyaShebikaDTO>> unwrapShasthyaShebikasByKormiResponse(
            AdminServiceApiResponse<Map<Long, List<ShasthyaShebikaDTO>>> response) {
        if (response == null || response.getData() == null) {
            return Collections.emptyMap();
        }
        return response.getData();
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException _) {
            return null;
        }
    }

    /**
     * Populates Shasthya Shebikas data for SK role users in bulk.
     *
     * @param userResponseDTOs List of user response DTOs to populate
     * @param users List of user entities
     */
    private void populateShasthyaShebikasForUsers(List<UserResponseDTO> userResponseDTOs, List<User> users) {
        // Filter SK users
        List<Long> skUserIds = users.stream()
                .filter(user -> user.getRoles() != null && user.getRoles().stream()
                        .anyMatch(role -> role != null && Constants.ROLE_SHASTIYA_KORMI.equals(role.getName())))
                .map(User::getId)
                .toList();

        if (skUserIds.isEmpty()) {
            return;
        }

        try {
            Long tenantId = UserSelectedTenantContextHolder.get();
            Map<Long, List<ShasthyaShebikaDTO>> ssMap = unwrapShasthyaShebikasByKormiResponse(
                    adminApiInterface.getShasthyaShebikasByShasthyaKormiId(
                            CommonUtil.getAuthToken(), tenantId, skUserIds));

            // Map SS data to corresponding user response DTOs
            Map<Long, UserResponseDTO> userResponseMap = userResponseDTOs.stream()
                    .collect(Collectors.toMap(UserResponseDTO::getId, dto -> dto));

            ssMap.forEach((userId, ssList) -> {
                UserResponseDTO userResponse = userResponseMap.get(userId);
                if (userResponse != null) {
                    userResponse.setShasthyaShebikas(ssList);
                }
            });

            // Set empty list for SK users that don't have SS assigned
            skUserIds.forEach(userId -> {
                UserResponseDTO userResponse = userResponseMap.get(userId);
                if (userResponse != null && userResponse.getShasthyaShebikas() == null) {
                    userResponse.setShasthyaShebikas(Collections.emptyList());
                }
            });
        } catch (Exception e) {
            Logger.logError("Error fetching Shasthya Shebikas for SK users in bulk", e);
            Logger.logWarn(String.format(SHASTHYA_SHEBIKAS_UNAVAILABLE_WARNING, skUserIds, e));
            // Set empty list for all SK users on error
            Map<Long, UserResponseDTO> userResponseMap = userResponseDTOs.stream()
                    .collect(Collectors.toMap(UserResponseDTO::getId, dto -> dto));
            skUserIds.forEach(userId -> {
                UserResponseDTO userResponse = userResponseMap.get(userId);
                if (userResponse != null) {
                    userResponse.setShasthyaShebikas(Collections.emptyList());
                }
            });
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteOrganizationUsers(SearchRequestDTO request) {
        List<String> fhirUsers = new ArrayList<>();
        List<UserSupervisor> userSupervisorList = new ArrayList<>();
        Map<Long, String> usernameIdMap = new HashMap<>();
        // the user changes are persisted in one transaction; the token revoke and FHIR delete stay outside it
        userTransactionExecutor.execute(() -> {
            List<User> users = userRepository.findByOrganizations_IdAndIsDeletedAndIsActive(request.getTenantId(), false, true);
            if (Objects.isNull(users) || users.isEmpty()) {
                return;
            }
            List<Long> deletedUserIds = new ArrayList<>();
            users.forEach(user -> {
                user.getOrganizations().removeIf(organization -> organization.getId().equals(request.getTenantId()));
                if (user.getOrganizations().isEmpty()) {
                    user.setActive(false);
                    user.setDeleted(true);
                    deletedUserIds.add(user.getId());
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
            // Only the users that were actually deleted. The others merely lost one organisation
            // and stay active, so their mappings stay open.
            closeMappingsForUsers(deletedUserIds, MappingCloseMode.DELETE);
            usernameIdMap.putAll(users.stream().collect(Collectors.toMap(User::getId, User::getUsername)));
        });
        if (!usernameIdMap.isEmpty()) {
            revokeAndFhirDelete(usernameIdMap, fhirUsers);
            userSupervisorRepository.saveAll(userSupervisorList);
        }
    }

    /**
     * <p>
     * Retrieves and deactivates peer supervisor links for a specified user if they are assigned as CHWs (Community Health Workers).
     * This method checks if the given user has the role of a CHW. If so, it fetches all active and non-deleted
     * UserSupervisor entities associated with the user's ID. Each found UserSupervisor entity is then marked as deleted
     * and inactive. These changes are intended to be saved in the database in a batch operation outside this method.
     * </p>
     *
     * @param existingUser    The {@link User} entity whose peer supervisor links are being processed.
     * @param id              The unique identifier of the user, used to find associated UserSupervisor entities.
     * @param userSupervisors A list of {@link UserSupervisor} entities to be updated with the deactivation changes.
     */
    private void getPeerLinkedSupervisor(User existingUser, Long id,
                                         List<UserSupervisor> userSupervisors) {
        if (existingUser.getRoles().stream().anyMatch(role -> Objects.equals(Constants.ROLE_CHP, role.getName()))) {
            collectAndDeactivateSupervisorLinks(id, userSupervisors);
        }
    }

    private void collectAndDeactivateSupervisorLinks(Long userId, List<UserSupervisor> target) {
        List<UserSupervisor> links = userSupervisorRepository.findByUserIdAndIsDeletedAndIsActive(userId, false, true);
        if (!Objects.isNull(links) && !links.isEmpty()) {
            links.forEach(s -> { s.setDeleted(true); s.setActive(false); });
            target.addAll(links);
        }
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO getUserProfile() {
        User user = userTransactionExecutor.loadUser(() -> getUserById(UserContextHolder.getUserDto().getId()),
                RESPONSE_ASSOCIATIONS);
        UserResponseDTO userResponse = modelMapper.map(user, UserResponseDTO.class);
        userResponse.setReportPrivileges(new HashSet<>());
        List<Role> userRoles = user.getRoles().stream().sorted(Comparator.comparing(Role::getLevel, Comparator.nullsFirst(Long::compareTo))).toList();
        LinkedHashSet<Role> roles = new LinkedHashSet<>();
        String client = CommonUtil.getClient();
        List<String> clients = Constants.CLIENT_WEB.equals(client) ? Constants.WEB_CLIENTS : Constants.MOB_CLIENTS;
        for (Role userRole : userRoles) {
            userResponse.getReportPrivileges().addAll(userRole.getReportPrivileges());
            for (String userClient : clients) {
                if (Objects.equals(userClient, userRole.getSuiteAccessName())) {
                    roles.add(userRole);
                }
            }
        }
        userResponse.setRoles(roles);
        userResponse.setPermissions(getUiPermissionKeys(userRoles));
        populateShasthyaShebikasForUser(userResponse, user);
        return userResponse;
    }

    /**
     * UHIS-3797: the web permission keys of all the user's active roles, not only the roles shown for this
     * client, because a key belongs to the user. Empty for a role with no keys, which is every role except
     * MULTI_DISTRICT_ADMIN today, so those users see no change.
     */
    private List<String> getUiPermissionKeys(List<Role> userRoles) {
        List<String> roleNames = userRoles.stream()
                .filter(role -> role.isActive() && !role.isDeleted())
                .map(Role::getName)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return new ArrayList<>(roleService.getUiPermissionKeys(roleNames));
    }

    /**
     * {@inheritDoc}
     */
    public void validatePeerSupervisors(SearchRequestDTO request) {
        if (Objects.nonNull(request.getIds()) && !request.getIds().isEmpty()) {
            List<UserSupervisor> userSupervisors = userSupervisorRepository
                    .findBySupervisorIdInAndIsDeletedAndIsActive(request.getIds(),
                            false, true);
            validatePeerSupervisor(userSupervisors, List.of(request.getTenantId()), CommonUtil.isCommunityApp(request.getAppTypes()));
        }
    }

    /**
     * {@inheritDoc}
     */
    public List<UserVillageDTO> getUserVillagesOfPeerSupervisorWithPagination(SearchRequestDTO request) {
        Pageable pageable = Pagination.setPagination(request.getSkip(), request.getLimit(), Constants.ID,
                Constants.BOOLEAN_FALSE);
        Page<Map<String, Object>> users = userRepository.getUsersMappedToPeerSupervisorWithPagination(
                request.getUserId(), request.getUserIds(), request.getVillageIds(), pageable);
        return !Objects.isNull(users) ? users.stream().map(user -> modelMapper.map(user, UserVillageDTO.class)).collect(Collectors.toList()) : null;
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO getPeerSupervisorsByUserId(Long userId) {
        User peerSupervisor = userTransactionExecutor.loadUser(
                () -> userRepository.getPeerSupervisorsByUserId(userId), RESPONSE_ASSOCIATIONS);
        return Objects.nonNull(peerSupervisor) ? modelMapper.map(peerSupervisor, UserResponseDTO.class) : null;
    }

    /**
     * get Short Url from server
     *
     * @param shortToken token
     * @return short url
     */
    private String getShortenUrl(String shortToken){
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setUrl(appUrl.concat(shortToken));
        requestDTO.setApp(shortenApp);
        requestDTO.setEnv(environment);
        ResponseEntity<Map<String, Object>> shortUrlResponse = shortUrlInterface.shortenURL(Constants.BEARER.concat(shortenUrlToken), requestDTO);
        if (Objects.isNull(shortUrlResponse.getBody())) {
            throw new SpiceValidation(2026);
        }
        return  shortUrlResponse.getBody().get(Constants.SHORT_URL).toString();
    }

    /**
    * {@inheritDoc}
    */
    private void sendForgetPasswordSms(User user) {
        SMSTemplate smsTemplate = notificationInterface.getSmsTemplateValues(Constants.FORGOT_PASSWORD_USER).getBody();
        String body = smsTemplate.getBody();
        Map<String, String> data = new HashMap<>();
        data.put(Constants.URL, user.getShortenUrl());
        data.put(Constants.NAME, StringUtil.concatString(user.getFirstName(), Constants.SPACE, user.getLastName()));
        body = StringUtil.parseEmailTemplate(body, data);
        SmsDTO smsDto = new SmsDTO(body, user.getCountryCode() + user.getPhoneNumber(), user.getTenantId(), String.valueOf(user.getId()), user.getUsername());
        notificationInterface.saveOutBoundSMS(List.of(smsDto));
    }

    /**
     * <p>
     * Encode the original url and reduce to short url.
     * </p>
     *
     * @param url - Contains original url
     * @return - Return encoded short url.
     */
    private String shortenUrl(String url) {
        UUID uuid = UUID.randomUUID();
        String encodedUrl = Base64.getUrlEncoder().encodeToString((uuid.toString() + System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8));
        String shortUrl = encodedUrl.substring(0, urlLength);
        redisTemplate.opsForValue().set(shortUrl, url, Duration.ofMinutes(forgotPasswordtimeLimitInMinutes));
        return shortUrl;
    }

    /**
     * {@inheritDoc}
     */
    public String getPasswordResetUrl(String url) {
        String originalUrl = redisTemplate.opsForValue().get(url);
        if (originalUrl == null) {
            throw new DataNotFoundException(2025);
        }
        return originalUrl;
    }

    /**
     * Opaque reset token: 256 bits from a CSPRNG, URL-safe. Unguessable, so no uniqueness check is needed.
     */
    private String newResetToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * SHA-256 is enough (no bcrypt) because the token is high-entropy random, not a password.
     */
    public static String hashResetToken(String token) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(String.valueOf(token).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
    
    /**
     * {@inheritDoc}
     */
    public Boolean activateDeactivateUser(List<Long> tenantIds, boolean isActive) {
        List<User> users = userRepository.findUsersByTenantIds(tenantIds, !isActive);
        if (!users.isEmpty()) {
            List<String> fhirIds = applyActiveStateToUsers(users, isActive);
            List<Long> userIds = users.stream().map(User::getId).toList();
            if (isActive) {
                // Asymmetric on purpose. Deactivating closes every row; reactivating gives a PO a
                // fresh marker row and nothing else, so it comes back with an empty team.
                openMarkerRowsForReactivatedProgramOrganizers(userIds);
            } else {
                closeMappingsForUsers(userIds, MappingCloseMode.DEACTIVATE);
            }
            fhirServiceApiInterface.activateDeactivateUsers(CommonUtil.getAuthToken(), CommonUtil.getClient(), fhirIds, isActive);
        }
        return true;
    }

    private List<String> applyActiveStateToUsers(List<User> users, boolean isActive) {
        users.forEach(user -> user.setActive(isActive));
        List<String> fhirIds = users.stream().map(User::getFhirId).collect(Collectors.toList());
        userRepository.saveAll(users);
        return fhirIds;
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getLockedUsers(SearchRequestDTO requestObject) {
        String searchTerm = requestObject.getSearchTerm();
        List<UserDTO> lockedUsersDtos = new ArrayList<>();
        if (!CommonUtil.isValidSearchData(searchTerm, Constants.USER_SEARCH_TERM)) {
            return Map.of(Constants.COUNT, Constants.ZERO, Constants.DATA, lockedUsersDtos);
        }
        // UHIS-3796: a geo-scoped caller (DSO, HO, DM, AM) sees only locked users it may see. Its query is read
        // unpaged and filtered, then paged here, so the count stays right; locked users are few.
        GeoScope callerScope = geoScopeService.resolveForCurrentUser();
        boolean isGeoScoped = Objects.nonNull(callerScope) && callerScope.isGeoScoped();
        Pageable pageable = isGeoScoped
                ? Pagination.setPagination(0, Integer.MAX_VALUE, Constants.UPDATED_AT, Constants.BOOLEAN_FALSE)
                : Pagination.setPagination(requestObject.getSkip(), requestObject.getLimit(),
                        Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);
        Page<User> lockedUsers = null;
        long totalCount = 0;
        if (Objects.nonNull(requestObject.getRoleType()) && requestObject.getRoleType().equals(Constants.ROLE_HEALTH_FACILITY_ADMIN)) {
            Long userId = UserContextHolder.getUserDto().getId();
            modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
            User user = userTransactionExecutor.loadUser(() -> this.getUserById(userId), Association.ORGANIZATIONS);
            List<Long> ids = user.getOrganizations().stream().map(Organization::getId).toList();
            lockedUsers = userRepository.getLockedUsers(searchTerm, ids, pageable);
        } else if (null == requestObject.getTenantId()) {
            lockedUsers = userRepository.getBlockedUsers(searchTerm, pageable);
        } else {
            Organization organization = organizationService.getOrganizationById(requestObject.getTenantId());
            if (!Objects.isNull(organization)) {
                List<Long> tenantIdList;
                Map<String, List<Long>> childIds = organizationService
                        .getChildOrganizations(requestObject.getTenantId(), organization.getFormName());
                tenantIdList = childIds.values().stream().flatMap(List::stream).collect(Collectors.toList());
                tenantIdList.add(requestObject.getTenantId());
                lockedUsers = userRepository.getLockedUsers(searchTerm, tenantIdList, pageable);
            }
        }
        if (!Objects.isNull(lockedUsers) && isGeoScoped) {
            List<User> found = lockedUsers.getContent();
            Set<Long> visibleIds = geoScopeService.filterUsersInScope(found.stream().map(User::getId).toList());
            List<User> visible = found.stream().filter(user -> visibleIds.contains(user.getId())).toList();
            int limit = requestObject.getLimit() != 0 ? requestObject.getLimit() : 10; // as Pagination.setPagination
            int from = Math.min(Math.max(requestObject.getSkip(), 0), visible.size());
            int to = Math.min(from + limit, visible.size());
            lockedUsersDtos = modelMapper.map(visible.subList(from, to), new TypeToken<List<UserOrganizationDTO>>() {
            }.getType());
            totalCount = visible.size();
        } else if (!Objects.isNull(lockedUsers)) {
            lockedUsersDtos = modelMapper.map(lockedUsers.stream().toList(), new TypeToken<List<UserOrganizationDTO>>() {
            }.getType());
            totalCount = lockedUsers.getTotalElements();
        }
        return Map.of(Constants.COUNT, totalCount, Constants.DATA, lockedUsersDtos);
    }

    /**
     * {@inheritDoc}
     */
    public List<User> getUserByRoleName(String roleName) {
        return userTransactionExecutor.loadUsers(() -> userRepository.getUsersByRole(roleName), RESPONSE_ASSOCIATIONS);
    }

    /**
     * <p>
     * Deletes UserTokens by username and user ID.
     * This method takes a map where the key is the user ID and the value is the username, and deletes the corresponding UserTokens.
     * </p>
     *
     * @param usernameIdMap A map where the key is the user ID and the value is the username.
     */
    private void deleteUsersToken(Map<Long, String> usernameIdMap) {
        persistentSessionRevoker.revokeForUsers(usernameIdMap.keySet());
        try {
            List<UserToken> userTokens = userTokenRepository.findByUserIdInAndIsActiveTrue(usernameIdMap.keySet());
            deactivateTokenList(userTokens, token -> usernameIdMap.get(token.getUserId()));
        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
    }

    /**
     * <p>
     * Deletes a UserToken by username and user ID.
     * This method takes a username and a user ID as parameters and deletes the corresponding UserToken.
     * </p>
     *
     * @param username The username of the user.
     * @param userId   The ID of the user.
     */
    public void deleteUserTokenByUserName(String username, Long userId) {
        persistentSessionRevoker.revokeForUsers(List.of(userId));
        try {
            List<UserToken> userTokens = userTokenRepository.findByUserIdAndIsActiveTrue(userId);
            deactivateTokenList(userTokens, token -> username);
        } catch (Exception exception) {
            Logger.logError(String.format("[deleteUserTokenByUserName] Failed to delete token for userId=%s, error=%s",
                    userId, exception.getMessage()));
        }
    }

    private void revokeAndFhirDelete(Map<Long, String> usernameIdMap, List<String> fhirIds) {
        deleteUsersToken(usernameIdMap);
        fhirServiceApiInterface.deleteUsers(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), fhirIds);
    }

    private void fhirUpdateUser(UserRequestDTO request) {
        fhirServiceApiInterface.updateUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request);
    }

    private void fhirDeleteUser(String fhirId) {
        fhirServiceApiInterface.deleteUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), fhirId);
    }

    private void clearOrgListsIfPresent(User user) {
        if (!Objects.isNull(user.getInsightUserOrganization()) && !user.getInsightUserOrganization().isEmpty()) {
            user.getInsightUserOrganization().clear();
        }
        if (!Objects.isNull(user.getReportUserOrganization()) && !user.getReportUserOrganization().isEmpty()) {
            user.getReportUserOrganization().clear();
        }
    }

    private void deactivateTokenList(List<UserToken> userTokens, java.util.function.Function<UserToken, String> usernameResolver) {
        List<String> tokens = userTokens.stream()
                .map(authToken -> Constants.SPICE + Constants.COLON + Constants.LOGIN
                        + Constants.COLON + usernameResolver.apply(authToken)
                        + Constants.COLON + authToken.getAuthToken())
                .toList();
        redisTemplate.delete(tokens);
        userTokens.forEach(token -> {
            token.setActive(Constants.BOOLEAN_FALSE);
            token.setAuthToken(null);
        });
        userTokenRepository.saveAll(userTokens);
    }

    @Override
    public Map<String, Date> fetchUserOfflineSyncDetails(SearchRequestDTO searchRequestDTO) {
        return offlineServiceApiInterface.fetchUserOfflineSyncDetails(CommonUtil.getAuthToken(),
                CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(),searchRequestDTO);
    }

    /**
     * {@inheritDoc}
     */
    public void updateUserTermsAndConditionDetailsById() {
        User user = userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(UserContextHolder.getUserDto().getId());

        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }

        if (!Boolean.FALSE.equals(user.getIsTermsAndConditionsAccepted())) {
            throw new DataNotAcceptableException(3001);
        }
        user.setIsTermsAndConditionsAccepted(Boolean.TRUE);
        userRepository.save(user);
    }

    /**
     * <p>
     * This method is used to get token on login API of insights
     * </p>
     *
     * @return String token
     */
    private String supersetLogin() {
        SupersetLoginRequestDTO supersetLoginRequestDTO = new SupersetLoginRequestDTO();
        supersetLoginRequestDTO.setUsername(supersetUsername);
        supersetLoginRequestDTO.setPassword(supersetPassword);
        supersetLoginRequestDTO.setRefresh(Boolean.TRUE);
        supersetLoginRequestDTO.setProvider(Constants.SUPERSET_LOGIN_PROVIDER_NAME);
        ResponseEntity<Map<String, Object>> response = supersetUserURIInterface.supersetLogin(supersetLoginRequestDTO);
        if (Objects.isNull(response.getBody())) {
            throw new SpiceValidation(2030);
        }
        return response.getBody().get(Constants.SUPERSET_ACCESS_TOKEN_KEY).toString();
    }

    /**
     * <p>
     * This method is used to call delete for super set insights
     * </p>
     *
     * @param user User entity
     */
    private void supersetDelete(User user) {
        String token = supersetLogin();
        Integer supersetId = !Objects.isNull(user.getInsightId()) ? user.getInsightId() : null;
        SupersetDeleteRequestDTO requestDTO = new SupersetDeleteRequestDTO();
        requestDTO.setSupersetId(supersetId);
        ResponseEntity<Map<String, Object>> response = supersetUserURIInterface.supersetDelete(Constants.BEARER.concat(token), requestDTO);
        if (Objects.isNull(response.getBody())) {
            throw new SpiceValidation(2032);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<UserRoleSummaryDTO> getUserListByRoleNames(CommonRequestDTO requestDTO) {
        List<String> roleNames = requestDTO.getRoleNames();
        if (Objects.isNull(roleNames) || roleNames.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Role> roles = roleService.getRolesByName(roleNames);
        if (roles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> roleIds = roles.stream().map(Role::getId).toList();
        if (Objects.isNull(requestDTO.getChiefdomId()) && Objects.nonNull(requestDTO.getId())) {
            throw new BadRequestException(2001);
        }
        Long chiefdomId = requestDTO.getChiefdomId();
        List<User> users = Objects.isNull(chiefdomId)
                ? userRepository.findUsersByRoleIds(roleIds)
                : userRepository.findUsersByRoleIdsAndChiefdomId(roleIds, chiefdomId);
        return mapUsersToRoleSummaries(users, roleIds);
    }

    /**
     * {@inheritDoc}
     */
    public void updateCulture(UserDTO requestDTO) {
        User user = userRepository.findById(requestDTO.getId()).orElseThrow(() -> new DataNotFoundException(1010));
        user.setCulture(modelMapper.map(requestDTO.getCulture(), Culture.class));
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    public void reassignUser(UserRequestDTO requestDTO) {
        assertReassignUsersInScope(requestDTO);
        UserResponseDTO userResponseDTO = null;
        if (!Objects.isNull(requestDTO.getUsername())) {
            userResponseDTO = organizationService.addAdmin(requestDTO);
            requestDTO.setId(userResponseDTO.getId());
        }
        List<Map<String,Long>> reassignUserList = requestDTO.getReassignUserList();
        UserResponseDTO addedUser = userResponseDTO;
        // the organization reassignment is persisted in one transaction, the token and Superset calls stay outside it
        userTransactionExecutor.execute(() -> {
            if (reassignUserList.isEmpty()) {
                List<UserSupervisor> userSupervisors = userSupervisorRepository.findBySupervisorIdAndIsDeletedAndIsActive(requestDTO.getDeactivateUserId(),Boolean.FALSE,Boolean.TRUE);
                User peerSupervisor = getUserById(addedUser.getId());
                userSupervisors.forEach(userSupervisor -> {
                    User user =  getUserById(userSupervisor.getUserId());
                    user.getOrganizations().forEach(organization -> peerSupervisor.getOrganizations().add(organization));
                });
                userRepository.save(peerSupervisor);
                userSupervisors.forEach(userSupervisor -> updateSupervisorForUser(userSupervisor.getUserId(), requestDTO.getId()));
            } else {
                reassignUserList.forEach(user -> {
                    Long chwUserId = user.get(Constants.CHW_ID);
                    Long peerSupervisorId = user.get(Constants.PEER_SUPERVISOR_ID);
                    User chwUser =  getUserById(chwUserId);
                    User peerSupervisor = getUserById(peerSupervisorId);
                    chwUser.getOrganizations().forEach(organization -> peerSupervisor.getOrganizations().add(organization));
                    userRepository.save(peerSupervisor);
                    updateSupervisorForUser(chwUserId, peerSupervisorId);
                });
            }
        });
        User existingUser = userTransactionExecutor.loadUser(() -> getUserById(requestDTO.getDeactivateUserId()),
                Association.ROLES, Association.INSIGHT_ORGANIZATIONS);
        deleteUserTokenByUserName(existingUser.getUsername(), existingUser.getId());
        existingUser.setActive(false);
        syncSupersetIfEnabled(existingUser);
        userTransactionExecutor.execute(() -> {
            User managedUser = getUserById(existingUser.getId());
            managedUser.setActive(false);
            userRepository.save(managedUser);
            closeMappingsForUser(managedUser.getId(), MappingCloseMode.DEACTIVATE);
        });
    }

    /**
     * UHIS-3796: every user a reassignment touches must be one the caller may act on (its area and, for a DSO, its
     * manageable roles): the user being deactivated and each CHW and peer supervisor in the list. Checked before
     * anything is created or changed. No-op for unscoped callers.
     */
    private void assertReassignUsersInScope(UserRequestDTO requestDTO) {
        geoScopeService.assertUserAccessible(requestDTO.getDeactivateUserId());
        if (Objects.isNull(requestDTO.getReassignUserList())) {
            return;
        }
        requestDTO.getReassignUserList().forEach(user -> {
            geoScopeService.assertUserAccessible(user.get(Constants.CHW_ID));
            geoScopeService.assertUserAccessible(user.get(Constants.PEER_SUPERVISOR_ID));
        });
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void deactivateHealthFacilityUser(SearchRequestDTO requestDTO) {
        // UHIS-3796: a direct call must not reach a facility outside the caller's area (admin-service checks too)
        geoScopeService.assertTenantInScope(requestDTO.getTenantId());
        List<User> users =userRepository.findAllUsersInHealthFacility(requestDTO.getTenantId(), Constants.BOOLEAN_TRUE);
        HealthFacility healthFacility = adminApiInterface.getHealthFacilityById(CommonUtil.getAuthToken(), CommonUtil.getClient(), requestDTO.getId());
        Set<Long> villageIds = healthFacility.getLinkedVillages().stream().map(Village::getId).collect(Collectors.toSet());
        Map<String, Set<Long>> removedUsers = new HashMap<>();
        removedUsers.put(Constants.USERS, new HashSet<>());
        removedUsers.put(Constants.INSIGHT_USER_ORGANIZATIONS, new HashSet<>());
        removedUsers.put(Constants.REPORT_ORGANIZATIONS, new HashSet<>());
        users.forEach(user -> {deactivateUserAndRemoveOrganizationMapping(user, villageIds, requestDTO, removedUsers);});
        saveOrUpdateDeactivatedHealthFacilityUserBackUp(removedUsers, requestDTO);
    }

    /**
     * The `deactivateUserAndRemoveOrganizationMapping` method deactivates a user and removes organization
     * mappings based on certain conditions.
     *
     * @param user         The `user` parameter is an object of type `User`, which likely represents a user in your
     *                     system. This method `deactivateUserAndRemoveOrganizationMapping` is responsible for deactivating a
     *                     user and removing organization mappings based on the provided parameters and conditions.
     * @param villageIds   A set of village IDs that need to be removed from the user's villages list.
     * @param requestDTO   The `requestDTO` parameter in the `deactivateUserAndRemoveOrganizationMapping`
     *                     method is of type `SearchRequestDTO`. It is used to pass additional search criteria or information
     *                     to the method for processing.
     * @param removedUsers The `removedUsers` parameter in the `deactivateUserAndRemoveOrganizationMapping`
     *                     method is a list that will be populated with any users that are removed during the process. These
     *                     users are removed as part of the logic within the method, either by deactivating the user or
     *                     removing organization mappings.
     */
    private void deactivateUserAndRemoveOrganizationMapping(User user, Set<Long> villageIds, SearchRequestDTO requestDTO,
                                                            Map<String, Set<Long>> removedUsers) {
        user.getVillages().removeIf(villageId -> villageIds.contains(villageId.getId()));

        if (user.getOrganizations().size() <= Constants.ONE
                && user.getInsightUserOrganization().size() <= Constants.ONE
                && user.getReportUserOrganization().size() <= Constants.ONE) {
            deactivateUser(user, requestDTO);
        } else if (user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.ROLE_CHW))
                && user.getOrganizations().size() <= Constants.ONE
                && ((user.getInsightUserOrganization().size() > Constants.ONE
                || user.getReportUserOrganization().size() > Constants.ONE))) {
            removedUsers.get(Constants.USERS).add(user.getId());
        } else {
            removeOrganizationMapping(user, requestDTO, removedUsers);
        }
        userRepository.save(user);
    }

    /**
     * The `deactivateUser` method deactivates a user, deletes their token, removes supervisor mapping if
     * they are a peer supervisor, sets the user as inactive, and optionally creates or edits a user in
     * Superset if Superset is enabled and the user has an insight ID.
     *
     * @param user       The `user` parameter is an object of type `User`, which likely contains information
     *                   about a user in the system such as their username, roles, active status, and insight ID.
     * @param requestDTO The `requestDTO` parameter in the `deactivateUser` method is of type
     *                   `SearchRequestDTO`. It is used to pass search criteria or filters for searching users.
     */
    private void deactivateUser(User user, SearchRequestDTO requestDTO) {
        deleteUserTokenByUserName(user.getUsername(), user.getId());
        if (user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.PEER_SUPERVISOR))) {
            removeSupervisorAndUserMapping(user, requestDTO);
        }
        user.setActive(Boolean.FALSE);
        // Hooked here rather than in deactivateHealthFacilityUser: that method's other branches
        // only unpick an organisation mapping and leave the user active, and their sk_po rows
        // should survive. This is the branch that actually deactivates.
        closeMappingsForUser(user.getId(), MappingCloseMode.DEACTIVATE);
        syncSupersetIfEnabled(user);
    }

    /**
     * This function removes all supervisor-user mappings for a specific user and tenant.
     *
     * @param user       The `user` parameter is an object of type `User`, which represents a user in the system.
     * @param requestDTO The `requestDTO` parameter is an object of type `SearchRequestDTO` which contains
     *                   information related to a search request. It likely includes details such as the tenant ID for which
     *                   the search is being performed.
     */
    private void removeSupervisorAndUserMapping(User user, SearchRequestDTO requestDTO) {
        List<UserSupervisor> userSupervisors = userSupervisorRepository.findBySupervisorIdAndIsDeletedAndIsActive(
                user.getId(), true, false);
        if (Objects.nonNull(userSupervisors) && !userSupervisors.isEmpty()) {
            List<User> users = userRepository.findByIdIn(userSupervisors.stream().map(UserSupervisor::getUserId).toList());
            if (Objects.nonNull(users) && !users.isEmpty()) {
                List<Long> ids = users.stream()
                        .filter(savedUser -> savedUser.getOrganizations().stream()
                                .anyMatch(organization -> requestDTO.getId().equals(organization.getFormDataId())))
                        .map(User::getId)
                        .toList();
                List<UserSupervisor> userSupervisorList = userSupervisorRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(ids);
                userSupervisorList.forEach(
                        userSupervisor -> {
                            userSupervisor.setActive(Boolean.FALSE);
                            userSupervisor.setDeleted(Boolean.TRUE);
                        }
                );
                userSupervisorRepository.saveAll(userSupervisorList);
            }
        }
    }

    /**
     * The `removeOrganizationMapping` method removes organization mappings for a user based on a search
     * request, updates the tenant ID if necessary, and adds the user to a list of removed users.
     *
     * @param user         The `user` parameter in the `removeOrganizationMapping` method represents a user entity
     *                     in the system. This user has roles, organizations, report user organizations, and insight user
     *                     organizations associated with them. The method is responsible for removing organization mappings for
     *                     the user based on the `requestDTO` provided and
     * @param requestDTO   `requestDTO` is an object of type `SearchRequestDTO` which contains information
     *                     related to a search request, including the `tenantId` that is used to identify a specific
     *                     organization.
     * @param removedUsers The `removedUsers` parameter is a list that stores the users that have been
     *                     removed during the execution of the `removeOrganizationMapping` method. Each user that is removed
     *                     from the system is added to this list for tracking and further processing if needed.
     */
    private void removeOrganizationMapping(User user, SearchRequestDTO requestDTO, Map<String, Set<Long>> removedUsers) {
        if (user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.PEER_SUPERVISOR))) {
            removeSupervisorAndUserMapping(user, requestDTO);
        }
        if (user.getOrganizations().size() > Constants.ONE && user.getOrganizations().removeIf(organization -> organization.getId().equals(requestDTO.getTenantId()))) {
            removedUsers.get(Constants.USERS).add(user.getId());
        }

        if (user.getOrganizations().isEmpty() || user.getOrganizations().stream().noneMatch(organization -> organization.getId().equals(user.getTenantId()))) {
            if (!user.getOrganizations().isEmpty()) {
                user.setTenantId(user.getOrganizations().stream().findFirst().get().getId());
            }
        }

        if (user.getReportUserOrganization().size() > Constants.ONE && user.getReportUserOrganization().removeIf(reportOrg -> reportOrg.getId().equals(requestDTO.getTenantId()))) {
            removedUsers.get(Constants.REPORT_ORGANIZATIONS).add(user.getId());
        }

        if (user.getInsightUserOrganization().size() > Constants.ONE && user.getInsightUserOrganization().removeIf(insightOrg -> insightOrg.getId().equals(requestDTO.getTenantId()))) {
            removedUsers.get(Constants.INSIGHT_USER_ORGANIZATIONS).add(user.getId());
        }
        deleteUserTokenByUserName(user.getUsername(), user.getId());
    }

    /**
     * The function `saveOrUpdateDeactivatedHealthFacilityUserBackUp` saves or updates deactivated
     * health facility users based on their suite access.
     *
     * @param users      The `users` parameter in the `saveOrUpdateDeactivatedHealthFacilityUserBackUp`
     *                   method is a list of User objects. These User objects represent the users associated with a
     *                   health facility. The method processes these users based on their suite access and updates the
     *                   deactivated user information accordingly.
     * @param requestDTO The `saveOrUpdateDeactivatedHealthFacilityUserBackUp` method takes a list of
     *                   `User` objects and a `SearchRequestDTO` object as parameters. The `requestDTO` parameter is used
     *                   to retrieve the `id` of the health facility for which the deactivated user information needs to
     *                   be
     */
    private void saveOrUpdateDeactivatedHealthFacilityUserBackUp(Map<String, Set<Long>> users, SearchRequestDTO requestDTO) {
        DeactivatedHealthFacilityUser deactivatedUser = deactivatedHealthfacilityUserRepository.findByHealthFacilityId(requestDTO.getId());

        if (Objects.isNull(deactivatedUser)) {
            saveDeactivatedUser(requestDTO, users);
        } else {
            deactivatedUser.getReportUsers().addAll(users.get(Constants.REPORT_ORGANIZATIONS));
            deactivatedUser.getInsightUsers().addAll(users.get(Constants.INSIGHT_USER_ORGANIZATIONS));
            deactivatedUser.getUsers().addAll(users.get(Constants.USERS));
            deactivatedHealthfacilityUserRepository.save(deactivatedUser);
        }
    }

    /**
     * The `saveDeactivatedUser` method saves deactivated user information for a health facility if certain
     * conditions are met.
     *
     * @param requestDTO     The `requestDTO` parameter is of type `SearchRequestDTO`, which contains
     *                       information related to a search request, such as `tenantId` and `id`.
     */
    private void saveDeactivatedUser(SearchRequestDTO requestDTO, Map<String, Set<Long>> userIds) {
        if (Objects.nonNull(requestDTO.getTenantId())) {
            DeactivatedHealthFacilityUser deactivatedHealthFacilityUser = new DeactivatedHealthFacilityUser();
            deactivatedHealthFacilityUser.setHealthFacilityId(requestDTO.getId());
            deactivatedHealthFacilityUser.setInsightUsers(userIds.get(Constants.INSIGHT_USER_ORGANIZATIONS));
            deactivatedHealthFacilityUser.setReportUsers(userIds.get(Constants.REPORT_ORGANIZATIONS));
            deactivatedHealthFacilityUser.setUsers(userIds.get(Constants.USERS));
            deactivatedHealthfacilityUserRepository.save(deactivatedHealthFacilityUser);
        }
    }

    /**
     * <p>
     * Updates or creates a supervisor relationship for a user.
     * This method checks if an existing UserSupervisor entity is present for the
     * user. If so, it updates the supervisor ID if it has changed,
     * marking the old relationship as inactive and deleted. If no existing
     * relationship is found, a new UserSupervisor entity is created.
     * </p>
     *
     * @param userId       The ID of the user for whom the supervisor relationship
     *                     is to be updated or created.
     * @param supervisorId The ID of the supervisor to be assigned to the user.
     */
    private void updateSupervisorForUser(Long userId, Long supervisorId) {
        UserSupervisor userSupervisor = userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId);
        if (!Objects.isNull(userSupervisor)) {
            if (!Objects.equals(userSupervisor.getSupervisorId(), supervisorId)) {
                userSupervisor.setActive(false);
                userSupervisor.setDeleted(true);
                userSupervisorRepository.save(userSupervisor);
                userSupervisorRepository.save(new UserSupervisor(userId, supervisorId));
            }
        } else {
            userSupervisorRepository.save(new UserSupervisor(userId, supervisorId));
        }
    }

    /**
     * {@inheritDoc}
     */
    public List<UserDTO> getChwsByPeerSupervisors(SearchRequestDTO requestDTO) {
        if (Objects.isNull(requestDTO.getUserId())) {
            throw new SpiceValidation(2013);
        }
        // UHIS-3796: a DSO may list the CHWs only of a supervisor inside its districts.
        if (multiDistrictAdminUserPolicy.appliesToCurrentUser()
                && geoScopeService.filterUsersInArea(List.of(requestDTO.getUserId())).isEmpty()) {
            throw new ForbiddenException(1001);
        }
        Pageable pageable = Pagination.setPagination(requestDTO.getSkip(), requestDTO.getLimit());
        Page<Map<String, Object>> users = userRepository.getChwsByPeerSupervisors(requestDTO.getUserId(), pageable);
        return Objects.nonNull(users) ? users.stream().map(user ->
                modelMapper.map(user, UserDTO.class)).collect(Collectors.toList()) : new ArrayList<>();
    }

    /**
     * {@inheritDoc}
     */
//    public boolean validateUserUnitId(UserRequestDTO requestDTO) {
//        User user = Objects.nonNull(requestDTO.getId())
//                ? userRepository.findByUserUnitIdAndIdNotAndIsDeletedFalse(requestDTO.getUserUnitId(), requestDTO.getId())
//                : userRepository.findByUserUnitIdAndIsDeletedFalse(requestDTO.getUserUnitId());
//        if (Objects.nonNull(user)) {
//            return false;
//        }
//        return true;
//    }
    public boolean supportUsers(SearchRequestDTO requestDTO) {
        User user = userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getUserId());
        HealthFacility healthFacility = adminApiInterface.getHealthFacilityById(CommonUtil.getAuthToken(),
                CommonUtil.getClient(), requestDTO.getHealthFacilityId());
        if(Objects.isNull(healthFacility)) {
            throw new SpiceValidation(1021);
        }
        ResponseEntity<EmailTemplate> emailTemplateResponse = notificationInterface.getEmailTemplate("Support_Email", Constants.SPICE);
        if (null == emailTemplateResponse.getBody()) {
            throw new SpiceValidation(3010);
        }
        EmailDTO emailDTO = constructSupportEmail(user, emailTemplateResponse.getBody(), requestDTO.getSummary(), healthFacility);
        createOutBoundEmail(emailDTO);
        return true;
    }

    /**
     * Used to construct email for support menu
     * @param user
     * @param emailTemplate
     * @param summary
     * @return
     */
    private EmailDTO constructSupportEmail(User user, EmailTemplate emailTemplate, String summary, HealthFacility healthFacility) {
        try {

            EmailDTO emailDto = new EmailDTO();
            Map<String, String> data = new HashMap<>();
            data.put(Constants.USERNAME, user.getUsername());
            data.put(Constants.PARAM_PHONE_NUMBER, user.getPhoneNumber());
            data.put(Constants.SUMMARY, summary);
            data.put(Constants.HEALTH_FACILITY, healthFacility.getName());
            data.put(Constants.DATE_COLUMN, StringUtil.getDateString(new Date(), Constants.DD_MM_YYYY));
            emailDto = userMapper.setUserCreationEmailTemplate(user, emailTemplate, emailDto, data, Boolean.TRUE);
            emailDto.setSubject(emailTemplate.getSubject() + " " + appVersion);
            return emailDto;
        } catch (Exception e) {
            e.getMessage();
            return null;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void activateHealthFacilityUser(SearchRequestDTO requestDTO) {
        // UHIS-3796: a direct call must not reach a facility outside the caller's area (admin-service checks too)
        geoScopeService.assertTenantInScope(requestDTO.getTenantId());
        // The users to restore are looked up by id, so id must be the facility of the checked tenant; otherwise an
        // in-scope tenant could carry another facility's id. admin-service always sends a matching pair.
        assertTenantIsHealthFacility(requestDTO.getTenantId(), requestDTO.getId());
        DeactivatedHealthFacilityUser deactivatedFacility = deactivatedHealthfacilityUserRepository.findByHealthFacilityId(requestDTO.getId());
        List<User> userList = userRepository.findAllUsersInHealthFacility(requestDTO.getTenantId(), Constants.BOOLEAN_FALSE);
        Set<Long> userIds = new HashSet<>();
        if (Objects.nonNull(userList) && !userList.isEmpty()) {
            userIds.addAll(userList.stream().map(User::getId).toList());
        }

        if (Objects.nonNull(deactivatedFacility)) {
            userIds.addAll(deactivatedFacility.getReportUsers());
            userIds.addAll(deactivatedFacility.getInsightUsers());
            userIds.addAll(deactivatedFacility.getUsers());
            Map<Long, Map<String, List<Long>>> removedUsers = new HashMap<>();
            activateUsers(userIds, deactivatedFacility, removedUsers, requestDTO.getTenantId());

        deactivatedHealthfacilityUserRepository.save(deactivatedFacility);
        }
    }

    /**
     * UHIS-3796: refuses a request whose {@code healthFacilityId} is not the facility behind organization
     * {@code tenantId}. A facility organization stores the facility's id as its {@code formDataId}.
     */
    private void assertTenantIsHealthFacility(Long tenantId, Long healthFacilityId) {
        Organization organization = Objects.isNull(tenantId) ? null : organizationService.getOrganizationById(tenantId);
        if (Objects.isNull(organization) || Objects.isNull(healthFacilityId)
                || !Constants.FORM_NAME_HEALTH_FACILITY.equals(organization.getFormName())
                || !healthFacilityId.equals(organization.getFormDataId())) {
            throw new BadRequestException(21011, "The health facility does not match the tenant id");
        }
    }

    /**
     * The `activateUsers` method activates users by mapping organizations and saving user data.
     *
     * @param userIds                       A set of user IDs that need to be activated.
     * @param deactivatedHealthFacilityUser The `deactivatedHealthFacilityUser` parameter seems to be an
     *                                      object of type `DeactivatedHealthFacilityUser`. It is likely used to store information about a user
     *                                      who has been deactivated from a health facility. This object may contain details such as user
     *                                      information, deactivation status, and possibly
     * @param removedUsers                  The `removedUsers` parameter is a `Map<Long, Map<String, List<Long>>>` which
     *                                      stores information about removed users. The outer map's key is a `Long` representing a user ID, and
     *                                      the value is an inner map. The inner map has a `String` key and a
     * @param tenantId                      The `tenantId` parameter in the `activateUsers` method is used to identify the
     *                                      specific tenant or organization for which the activation of users is being performed. It is used to
     *                                      retrieve the organization (health facility) associated with the given `tenantId` from the
     *                                      `organizationService`. This organization is
     */
    private void activateUsers(Set<Long> userIds, DeactivatedHealthFacilityUser deactivatedHealthFacilityUser,
                               Map<Long, Map<String, List<Long>>> removedUsers, Long tenantId) {
        Map<String, List<Long>> reportMap = newEmptyReportMap();

        Organization healthFacility = organizationService.getOrganizationById(tenantId);
        List<User> users = userRepository.findAllById(userIds);

        users.forEach(user -> {
            if (user.getRoles().stream().noneMatch(role -> Constants.ROLE_CHW.equals(role.getName()))) {
                mapOrganization(deactivatedHealthFacilityUser, removedUsers, user, reportMap, healthFacility);
            }
        });
        removeMappedUsers(removedUsers);
        userRepository.saveAll(users);
    }

    /**
     * The `removeMappedUsers` function removes mapped users from a repository based on specified
     * criteria.
     *
     * @param removedUsers The `removeMappedUsers` method takes a `Map<Long, Map<String, List<Long>>>
     *                     removedUsers` as a parameter. This map contains Long keys mapped to inner maps, where each inner
     *                     map contains String keys mapped to List<Long> values.
     */
    private void removeMappedUsers(Map<Long, Map<String, List<Long>>> removedUsers) {
        if (!removedUsers.keySet().isEmpty()) {
            List<DeactivatedHealthFacilityUser> deactivatedHealthFacilityUsers = deactivatedHealthfacilityUserRepository.findByHealthFacilityIdIn(removedUsers.keySet());
            if (Objects.nonNull(deactivatedHealthFacilityUsers) && !deactivatedHealthFacilityUsers.isEmpty()) {
                deactivatedHealthFacilityUsers.stream().filter(deactivatedUser -> removedUsers.containsKey(deactivatedUser.getHealthFacilityId())).forEach(
                        healthFacilityUser -> {
                            healthFacilityUser.getReportUsers().addAll(removedUsers.get(healthFacilityUser.getHealthFacilityId()).get(Constants.REPORT_ORGANIZATIONS));
                            healthFacilityUser.getInsightUsers().addAll(removedUsers.get(healthFacilityUser.getHealthFacilityId()).get(Constants.INSIGHT_USER_ORGANIZATIONS));
                            healthFacilityUser.getUsers().addAll(removedUsers.get(healthFacilityUser.getHealthFacilityId()).get(Constants.USERS));
                        }
                );
                deactivatedHealthfacilityUserRepository.saveAll(deactivatedHealthFacilityUsers);
            }
        }
    }

    /**
     * The `mapOrganization` function updates user organization mappings based on a deactivated health
     * facility user's data.
     *
     * @param deactivatedHealthFacilityUser This method `mapOrganization` takes this object
     *                                      along with other parameters like `removedUsers`, `user`, `reportMap`, and `healthFacility` to
     *                                      perform certain operations
     * @param removedUsers                  It is used to store information about removed users in the context of a deactivated health facility user.
     * @param user                          The user entity in the
     *                                      that is being processed within the method to map it to a specific health facility
     *                                      organization based on certain conditions and criteria.
     * @param reportMap                     It is being used to store information related to reports in the `mapOrganization` method
     * @param healthFacility                `healthFacility` is an object representing an organization or a health
     *                                      facility.
     */
    private static Map<String, List<Long>> newEmptyReportMap() {
        Map<String, List<Long>> reportMap = new HashMap<>();
        reportMap.put(Constants.REPORT_ORGANIZATIONS, new ArrayList<>());
        reportMap.put(Constants.INSIGHT_USER_ORGANIZATIONS, new ArrayList<>());
        reportMap.put(Constants.USERS, new ArrayList<>());
        return reportMap;
    }

    private static void mapOrganization(
            DeactivatedHealthFacilityUser deactivatedHealthFacilityUser,
            Map<Long, Map<String, List<Long>>> removedUsers,
            User user,
            Map<String, List<Long>> reportMap,
            Organization healthFacility
    ) {
        handleOrgBucket(deactivatedHealthFacilityUser.getReportUsers(), removedUsers, user, reportMap,
                healthFacility, user.getReportUserOrganization(), Constants.REPORT_ORGANIZATIONS);
        handleOrgBucket(deactivatedHealthFacilityUser.getInsightUsers(), removedUsers, user, reportMap,
                healthFacility, user.getInsightUserOrganization(), Constants.INSIGHT_USER_ORGANIZATIONS);
        handleGeneralUser(deactivatedHealthFacilityUser, removedUsers, user, reportMap, healthFacility);
        user.setActive(Constants.BOOLEAN_TRUE);
    }

    private static void handleOrgBucket(
            Set<Long> bucket,
            Map<Long, Map<String, List<Long>>> removedUsers,
            User user,
            Map<String, List<Long>> reportMap,
            Organization healthFacility,
            List<Organization> orgList,
            String reportMapKey
    ) {
        if (Objects.nonNull(bucket) && !bucket.isEmpty() && bucket.contains(user.getId())) {
            bucket.remove(user.getId());
            if (Objects.nonNull(orgList) && Constants.ONE == orgList.size() && !orgList.getFirst().isActive()) {
                reportMap.get(reportMapKey).add(user.getId());
                removedUsers.put(orgList.getFirst().getFormDataId(), reportMap);
                orgList.clear();
                user.setTenantId(healthFacility.getId());
            }
            orgList.add(healthFacility);
        }
    }

    /**
     * The `handleGeneralUser` function updates user organization mappings based on a deactivated health
     * facility user's data.
     *
     * @param deactivatedHealthFacilityUser This method `mapOrganization` takes this object
     *                                      along with other parameters like `removedUsers`, `user`, `reportMap`, and `healthFacility` to
     *                                      perform certain operations
     * @param removedUsers                  It is used to store information about removed users in the context of a deactivated health facility user.
     * @param user                          The user entity in the
     *                                      that is being processed within the method to map it to a specific health facility
     *                                      organization based on certain conditions and criteria.
     * @param reportMap                     It is being used to store information related to reports in the `mapOrganization` method
     * @param healthFacility                `healthFacility` is an object representing an organization or a health
     *                                      facility.
     */
    private static void handleGeneralUser(
            DeactivatedHealthFacilityUser deactivatedHealthFacilityUser,
            Map<Long, Map<String, List<Long>>> removedUsers,
            User user,
            Map<String, List<Long>> reportMap,
            Organization healthFacility
    ) {
        if (Objects.nonNull(deactivatedHealthFacilityUser.getUsers()) && !deactivatedHealthFacilityUser.getUsers().isEmpty()
                && deactivatedHealthFacilityUser.getUsers().contains(user.getId())) {
            deactivatedHealthFacilityUser.getUsers().remove(user.getId());
            if (Objects.nonNull(user.getOrganizations()) && Constants.ONE == user.getOrganizations().size()
                    && !user.getOrganizations().stream().toList().getFirst().isActive()) {
                reportMap.get(Constants.USERS).add(user.getId());
                removedUsers.put(user.getOrganizations().stream().toList().getFirst().getFormDataId(), reportMap);
                user.getOrganizations().clear();
                user.setTenantId(healthFacility.getId());
            }
            user.getOrganizations().add(healthFacility);
        }
    }

    /**
     * <p>
     * This methodFetches deactivated user IDs associated with a health facility, based on tenant ID.
     * </p>
     *
     * @param request        The request DTO containing filtering options, including tenant IDs.
     * @param tenantIds      A list of tenant IDs to search from.
     * @param deactivatedIds A list to populate with IDs of deactivated users from the facility.
     * @param userIds        A set to populate with deactivated user IDs for downstream filtering.*
     */
    private void getDeactivatedHealthFacilityUser(SearchRequestDTO request, List<Long> tenantIds, List<Long> deactivatedIds, Set<Long> userIds) {
        if (request.isIncludesDisabled() && Objects.nonNull(tenantIds) && !tenantIds.isEmpty()) {
            DeactivatedHealthFacilityUser deactivatedHealthFacilityUser = deactivatedHealthfacilityUserRepository.getHealthFacilityUserByTenantId(request.getTenantIds().getFirst());
            if (Objects.nonNull(deactivatedHealthFacilityUser)) {
                deactivatedIds.addAll(Objects.nonNull(deactivatedHealthFacilityUser.getUsers()) ? deactivatedHealthFacilityUser.getUsers() : Collections.emptySet());
                userIds.addAll(deactivatedIds);
            }
        }
    }

    /**
     * <p>
     * This method used to set active status of users in the provided list as
     * inactive if their IDs are found in the deactivated user list.
     * </p>
     *
     * @param users          A pageable list of users to evaluate.
     * @param deactivatedIds A list of user IDs known to be deactivated.
     */
    private void setActiveForDeactivatedUsers(Page<User> users, List<Long> deactivatedIds) {
        users.stream()
                .filter(user -> deactivatedIds.contains(user.getId()))
                .forEach(user -> {
                    if (user.isActive()) {
                        user.setActive(Boolean.FALSE);
                    }
                });
    }
    /**
     * <p>
     * Removes the CHW (Community Health Worker) role from the provided list of users.
     * This method evaluates the users based on the given search request and performs
     * necessary operations to remove the CHW role if applicable.
     * </p>
     *
     * @param users   A pageable list of users to process for CHW role removal.
     * @param request The search request containing criteria for processing users.
     */
    private void removeChwRole(Page<User> users, SearchRequestDTO request) {

        if (!request.isIncludesDisabled()) {
            List<User> chwUsers = users.stream()
                .filter(user -> user.isActive() && 
                    user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.ROLE_CHW)) &&
                    user.getOrganizations().size() == Constants.ONE)
                .collect(Collectors.toList());
            if (chwUsers.isEmpty()) {
                return;
            }
            Set<Long> healthFacilityIds = chwUsers.stream()
                .map(user -> user.getOrganizations().iterator().next().getFormDataId())
                .collect(Collectors.toSet());
            Map<Long, Set<Long>> deactivatedUsersByFacility = new HashMap<>();
            if (!healthFacilityIds.isEmpty()) {
                List<DeactivatedHealthFacilityUser> deactivatedFacilities = 
                    deactivatedHealthfacilityUserRepository.findByHealthFacilityIdIn(healthFacilityIds);

                deactivatedFacilities.forEach(facility -> {
                    if (Objects.nonNull(facility.getUsers())) {
                        deactivatedUsersByFacility.put(facility.getHealthFacilityId(), facility.getUsers());
                    }
                });
            }

            chwUsers.forEach(user -> {
                Long facilityId = user.getOrganizations().iterator().next().getFormDataId();
                Set<Long> deactivatedUsers = deactivatedUsersByFacility.get(facilityId);
                
                if (Objects.nonNull(deactivatedUsers) && deactivatedUsers.contains(user.getId())) {
                    user.getRoles().removeIf(role -> role.getName().equals(Constants.ROLE_CHW));
                }
            });
        }
    }

    /**
     * <p>
     * This method deactivates a user from a specific health facility.
     * </p>
     *
     * @param request      The request containing the health facility ID to remove the user from.
     * @param existingUser The user being deactivated or unlinked from the health facility.
     */
    private void deactivateUserFromHealthFacility(SearchRequestDTO request, User existingUser) {
        if (existingUser.getOrganizations().size() == Constants.ONE
                && existingUser.getOrganizations().iterator().next().getFormDataId()
                .equals(request.getHealthFacilityId())) {
            existingUser.setActive(Boolean.FALSE);
            deleteUserTokenByUserName(existingUser.getUsername(), existingUser.getId());
        } else {
            mapOrganizationForDeactivatedUser(request, existingUser);
        }
    }

    /**
     * <p>
     * This method removes the specified health facility from the user's associated organizations
     * and maps the user to a {@link DeactivatedHealthFacilityUser} record for tracking purposes.
     * </p>
     *
     * @param request      The request containing the health facility ID to remove.
     * @param existingUser The user being removed from the specified health facility.
     */
    private void mapOrganizationForDeactivatedUser(SearchRequestDTO request, User existingUser) {
        DeactivatedHealthFacilityUser deactivatedHealthFacilityUser = deactivatedHealthfacilityUserRepository.findByHealthFacilityId(request.getHealthFacilityId());

        if (existingUser.getOrganizations().size() <= Constants.ONE
                && ((existingUser.getInsightUserOrganization().size() > Constants.ONE
                || existingUser.getReportUserOrganization().size() > Constants.ONE))) {
            deactivatedHealthFacilityUser.getUsers().add(existingUser.getId());
            deactivatedHealthfacilityUserRepository.save(deactivatedHealthFacilityUser);
        } else {
            Set<Organization> organizations = existingUser.getOrganizations();
            organizations.removeIf(organization -> organization.getFormDataId().equals(request.getHealthFacilityId()));

            if (!organizations.isEmpty() &&
                    organizations.stream().map(Organization::getId)
                            .noneMatch(id -> id.equals(existingUser.getTenantId()))) {
                existingUser.setTenantId(organizations.iterator().next().getId());
            }
            if (Objects.nonNull(deactivatedHealthFacilityUser)) {
                deactivatedHealthFacilityUser.getUsers().add(existingUser.getId());
                deactivatedHealthfacilityUserRepository.save(deactivatedHealthFacilityUser);
            } else {
                DeactivatedHealthFacilityUser healthFacilityUser = new DeactivatedHealthFacilityUser();
                Set<Long> users = new HashSet<>();
                users.add(existingUser.getId());
                healthFacilityUser.setHealthFacilityId(request.getHealthFacilityId());
                healthFacilityUser.setInsightUsers(new HashSet<>());
                healthFacilityUser.setReportUsers(new HashSet<>());
                healthFacilityUser.setUsers(users);
                deactivatedHealthfacilityUserRepository.save(healthFacilityUser);
            }
        }

    }

    /**
     * <p>
     * This method Deactivates supervisor links for a user based on the specified health facility.
     * </p>
     *
     * @param existingUser     The user whose supervisor links should be checked and deactivated.
     * @param healthFacilityId The ID of the health facility to filter supervisors by.
     */
    private void deletePeerSupervisorLinkByFacility(User existingUser, Long healthFacilityId) {
        List<UserSupervisor> userSupervisors = userSupervisorRepository
                .findByUserIdAndIsDeletedAndIsActive(existingUser.getId(), Constants.BOOLEAN_FALSE, Constants.BOOLEAN_TRUE);
        if (Objects.nonNull(userSupervisors) && !userSupervisors.isEmpty()) {
            List<Long> supervisorIds = userSupervisors.stream()
                    .map(UserSupervisor::getSupervisorId)
                    .toList();
            List<User> supervisors = userRepository.findByIdInAndIsDeletedAndIsActive(supervisorIds, Constants.BOOLEAN_FALSE, Constants.BOOLEAN_TRUE);

            // Filter UserSupervisor records where the supervisor's organizations match the user's organization
            Set<Long> supervisorIdsInSameOrg = supervisors.stream()
                    .filter(user -> user.getOrganizations().stream()
                            .anyMatch(org -> Objects.equals(org.getFormDataId(), healthFacilityId)))
                    .map(User::getId)
                    .collect(Collectors.toSet());

            userSupervisors.stream()
                    .filter(user -> supervisorIdsInSameOrg.contains(user.getSupervisorId()))
                    .forEach(userSupervisor -> {
                        userSupervisor.setActive(Boolean.FALSE);
                        userSupervisor.setDeleted(Boolean.TRUE);
                    });
            userSupervisorRepository.saveAll(userSupervisors);
        }
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO getUser(Long id) {
        geoScopeService.assertUserAccessible(id);
        User user = userTransactionExecutor.loadUser(() -> getUserByIdNotDeleted(id), RESPONSE_ASSOCIATIONS);
        UserResponseDTO userResponse = modelMapper.map(user, UserResponseDTO.class);
        populateShasthyaShebikasForUser(userResponse, user);
        return userResponse;
    }

    /**
     * Populates Shasthya Shebikas data for SK role users.
     *
     * @param userResponse The user response DTO to populate
     * @param user The user entity
     */
    private void populateShasthyaShebikasForUser(UserResponseDTO userResponse, User user) {
        if (user.getRoles() != null && user.getRoles().stream()
                .anyMatch(role -> role != null && Constants.ROLE_SHASTIYA_KORMI.equals(role.getName()))) {
            try {
                Long tenantId = UserSelectedTenantContextHolder.get();
                Map<Long, List<ShasthyaShebikaDTO>> ssMap = unwrapShasthyaShebikasByKormiResponse(
                        adminApiInterface.getShasthyaShebikasByShasthyaKormiId(
                                CommonUtil.getAuthToken(), tenantId, List.of(user.getId())));
                List<ShasthyaShebikaDTO> ssList =
                        ssMap.getOrDefault(user.getId(), Collections.emptyList());
                userResponse.setShasthyaShebikas(ssList);
            } catch (Exception e) {
                Logger.logError(String.format("Error fetching Shasthya Shebikas for SK user: %s", user.getId()), e);
                Logger.logWarn(String.format(SHASTHYA_SHEBIKAS_UNAVAILABLE_WARNING, user.getId(), e));
                userResponse.setShasthyaShebikas(Collections.emptyList());
            }
        }
    }

    /**
     * Populates BranchDTO list for the given user response based on UserBranch mappings.
     *
     * @param userResponse the user response DTO to enrich
     * @param user         the user entity
     */
    private BranchDTO toBranchDTO(Branch branch, Map<Long, String> districtNameMap, Map<Long, String> chiefdomNameMap) {
        BranchDTO dto = new BranchDTO();
        dto.setId(branch.getId());
        dto.setName(branch.getName());
        dto.setCode(branch.getCode());
        dto.setCurrentAccountCode(branch.getCurrentAccountCode());
        dto.setSkPositionCount(branch.getSkPositionCount());
        dto.setSsPositionCount(branch.getSsPositionCount());
        dto.setPoPositionCount(branch.getPoPositionCount());
        dto.setFoPositionCount(branch.getFoPositionCount());
        dto.setDistrictId(branch.getDistrictId());
        dto.setChiefdomId(branch.getChiefdomId());
        dto.setDistrictName(districtNameMap.get(branch.getDistrictId()));
        dto.setChiefdomName(chiefdomNameMap.get(branch.getChiefdomId()));
        dto.setIsActive(branch.isActive());
        return dto;
    }

    private void populateBranchesForUser(UserResponseDTO userResponse, User user) {
        List<UserBranch> userBranches = userBranchRepository
                .findByUserIdAndIsDeletedFalseAndIsActiveTrue(user.getId());
        if (userBranches == null || userBranches.isEmpty()) {
            userResponse.setBranches(new ArrayList<>());
            return;
        }

        Set<Long> branchIds = userBranches.stream()
                .map(UserBranch::getBranchId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (branchIds.isEmpty()) {
            userResponse.setBranches(new ArrayList<>());
            return;
        }

        List<Branch> branches = branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(branchIds);
        if (branches == null || branches.isEmpty()) {
            userResponse.setBranches(new ArrayList<>());
            return;
        }

        Set<Long> districtIds = branches.stream()
                .map(Branch::getDistrictId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> chiefdomIds = branches.stream()
                .map(Branch::getChiefdomId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, String> districtNameMap = districtRepository.findAllById(districtIds).stream()
                .collect(Collectors.toMap(District::getId, District::getName));
        Map<Long, String> chiefdomNameMap = chiefdomRepository.findAllById(chiefdomIds).stream()
                .collect(Collectors.toMap(Chiefdom::getId, Chiefdom::getName));

        List<BranchDTO> branchDTOs = new ArrayList<>();
        for (Branch branch : branches) {
            branchDTOs.add(toBranchDTO(branch, districtNameMap, chiefdomNameMap));
        }
        branchDTOs.sort(java.util.Comparator.comparing(BranchDTO::getName,
                java.util.Comparator.nullsLast(String::compareToIgnoreCase)));
        userResponse.setBranches(branchDTOs);
    }

    private void setEmptyBranchesForAllUserIds(Set<Long> userIds, List<UserResponseDTO> userResponseDTOs) {
        Map<Long, UserResponseDTO> dtoMap = userResponseDTOs.stream()
                .collect(Collectors.toMap(UserResponseDTO::getId, dto -> dto, (a, b) -> a));
        userIds.forEach(id -> {
            UserResponseDTO dto = dtoMap.get(id);
            if (dto != null) {
                dto.setBranches(new ArrayList<>());
            }
        });
    }

    /**
     * Batch-populates branches for multiple user response DTOs (for list endpoints).
     *
     * @param userResponseDTOs list of user response DTOs to enrich
     * @param users             list of user entities (same order/correspondence as DTOs)
     */
    private void populateBranchesForUsers(List<UserResponseDTO> userResponseDTOs, List<User> users) {
        if (userResponseDTOs == null || users == null || userResponseDTOs.isEmpty() || users.isEmpty()) {
            return;
        }
        Set<Long> userIds = users.stream().map(User::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return;
        }
        List<UserBranch> allUserBranches = userBranchRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(userIds);
        if (allUserBranches == null || allUserBranches.isEmpty()) {
            setEmptyBranchesForAllUserIds(userIds, userResponseDTOs);
            return;
        }
        Map<Long, List<UserBranch>> userToBranches = allUserBranches.stream()
                .collect(Collectors.groupingBy(UserBranch::getUserId));
        Set<Long> branchIds = allUserBranches.stream()
                .map(UserBranch::getBranchId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (branchIds.isEmpty()) {
            setEmptyBranchesForAllUserIds(userIds, userResponseDTOs);
            return;
        }
        List<Branch> branches = branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(branchIds);
        if (branches == null || branches.isEmpty()) {
            setEmptyBranchesForAllUserIds(userIds, userResponseDTOs);
            return;
        }
        Set<Long> districtIds = branches.stream().map(Branch::getDistrictId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> chiefdomIds = branches.stream().map(Branch::getChiefdomId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> districtNameMap = districtRepository.findAllById(districtIds).stream()
                .collect(Collectors.toMap(District::getId, District::getName));
        Map<Long, String> chiefdomNameMap = chiefdomRepository.findAllById(chiefdomIds).stream()
                .collect(Collectors.toMap(Chiefdom::getId, Chiefdom::getName));
        Map<Long, Branch> branchMap = branches.stream().collect(Collectors.toMap(Branch::getId, b -> b));

        Map<Long, List<BranchDTO>> userToBranchDTOs = new HashMap<>();
        for (Long userId : userIds) {
            List<UserBranch> ubs = userToBranches.get(userId);
            if (ubs == null || ubs.isEmpty()) {
                userToBranchDTOs.put(userId, new ArrayList<>());
                continue;
            }
            List<BranchDTO> dtos = new ArrayList<>();
            for (UserBranch ub : ubs) {
                Branch branch = branchMap.get(ub.getBranchId());
                if (branch != null) {
                    dtos.add(toBranchDTO(branch, districtNameMap, chiefdomNameMap));
                }
            }
            dtos.sort(java.util.Comparator.comparing(BranchDTO::getName,
                    java.util.Comparator.nullsLast(String::compareToIgnoreCase)));
            userToBranchDTOs.put(userId, dtos);
        }
        for (UserResponseDTO dto : userResponseDTOs) {
            if (dto.getId() != null) {
                dto.setBranches(userToBranchDTOs.getOrDefault(dto.getId(), new ArrayList<>()));
            } else {
                dto.setBranches(new ArrayList<>());
            }
        }
    }

    // ---- UHIS-3301: remote resync ----------------------------------------------------------------

    /**
     * {@inheritDoc}
     * <p>
     * Deliberately not {@code @Transactional}: the offline-service call runs before any write, so a
     * Feign failure leaves nothing persisted; the rows are written and committed in one transaction
     * through {@link UserTransactionExecutor}; sessions are revoked only after that commit, so the
     * forced relogin always reads the new row.
     * </p>
     */
    @Override
    public Map<Long, String> requestResync(ResyncRequestDTO request) {
        assertResyncAdministrator();
        if (Objects.isNull(request)) {
            throw new BadRequestException(3015);
        }
        if (Objects.isNull(request.getScope())) {
            throw new BadRequestException(3016);
        }
        List<User> users = findResyncUsers(request.getUserIds());
        if (request.isFreeze()) {
            assertFreezeTargetsAreShasthyaKormi(users);
        }
        // Clear the slices first: once the token is set, a device that logs in must not be served a
        // snapshot generated before the trigger. A frozen reset clears them on release instead, after
        // the fix; clearing now would not stop the nightly job rebuilding them mid-fix.
        if (request.isClearPreSyncFiles() && !request.isFreeze()) {
            invalidatePreSyncFiles(users);
        }
        Map<Long, String> tokens = persistResyncChange(() -> {
            Map<Long, String> minted = new LinkedHashMap<>();
            users.forEach(user -> {
                deactivateActiveResyncRequest(user.getId());
                UserResyncRequest reset = new UserResyncRequest();
                reset.setUserId(user.getId());
                reset.setResyncToken(UUID.randomUUID().toString());
                reset.setResyncScope(request.getScope().name());
                reset.setFrozen(request.isFreeze());
                userResyncRequestRepository.save(reset);
                minted.put(user.getId(), reset.getResyncToken());
            });
            return minted;
        });
        Logger.logInfo(String.format("[requestResync] Resync requested for users=%s scope=%s frozen=%s",
                tokens.keySet(), request.getScope().name(), request.isFreeze()));
        // A freeze reaches a device only through a fresh login, so freezing always logs the users out.
        if (request.isRevokeSession() || request.isFreeze()) {
            revokeResyncSessions(users);
        }
        return tokens;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Same transaction boundaries as {@link #requestResync}: slices first, then the flag (and the
     * scope, when given) on the existing active rows (no new row, no new token), then revocation
     * after commit.
     * </p>
     */
    @Override
    public Map<Long, String> updateResyncFreeze(ResyncFreezeRequestDTO request) {
        assertResyncAdministrator();
        if (Objects.isNull(request)) {
            throw new BadRequestException(3015);
        }
        // Optional scope: missing or blank keeps the current one; an unknown name is rejected rather
        // than silently ignored.
        boolean scopeGiven = Objects.nonNull(request.getScope()) && !request.getScope().isBlank();
        ResyncScope scope = scopeGiven ? ResyncScope.fromName(request.getScope().trim()) : null;
        if (scopeGiven && Objects.isNull(scope)) {
            throw new BadRequestException(3016);
        }
        List<User> users = findResyncUsers(request.getUserIds());
        return request.isFreeze() ? freezeActiveResync(users, scope)
                : releaseFrozenResync(users, scope, request.isClearPreSyncFiles());
    }

    /**
     * Freezes every user's active resync request in place and logs them out. The whole request is
     * rejected if any user has no active request.
     */
    private Map<Long, String> freezeActiveResync(List<User> users, ResyncScope scope) {
        assertFreezeTargetsAreShasthyaKormi(users);
        List<Long> userIds = users.stream().map(User::getId).toList();
        // Nothing to freeze for a user who has never had a reset; reject the whole request.
        if (userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(userIds).size() != userIds.size()) {
            throw new BadRequestException(3018);
        }
        persistResyncChange(() -> {
            // Re-read inside the transaction, so the update applies to managed, current rows.
            List<UserResyncRequest> activeRequests =
                    userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(userIds);
            if (activeRequests.size() != userIds.size()) {
                throw new BadRequestException(3018);
            }
            activeRequests.forEach(active -> applyFreezeState(active, true, scope));
            return userResyncRequestRepository.saveAll(activeRequests);
        });
        Logger.logInfo(String.format("[updateResyncFreeze] Resync frozen=true scope=%s for users=%s",
                Objects.nonNull(scope) ? scope.name() : "unchanged", userIds));
        // A new freeze reaches a device only through a fresh login.
        revokeResyncSessions(users);
        Map<Long, String> outcomes = new LinkedHashMap<>();
        userIds.forEach(userId -> outcomes.put(userId, ResyncFreezeOutcome.FROZEN.name()));
        return outcomes;
    }

    /**
     * Releases only the users whose active resync request is frozen. Anyone else (no active request,
     * or one that is not frozen) is left untouched, so a wrong or repeated user id never drops their
     * slices or logs them out (UHIS-3355).
     */
    private Map<Long, String> releaseFrozenResync(List<User> users, ResyncScope scope, boolean clearPreSyncFiles) {
        Set<Long> frozenIds = frozenUserIds(users.stream().map(User::getId).toList());
        List<User> frozenUsers = users.stream().filter(user -> frozenIds.contains(user.getId())).toList();
        Set<Long> releasedIds = new HashSet<>();
        if (!frozenUsers.isEmpty()) {
            // Release clears the slices first, so the reset never gets a slice built during the fix.
            if (clearPreSyncFiles) {
                invalidatePreSyncFiles(frozenUsers);
            }
            List<Long> frozenUserIds = frozenUsers.stream().map(User::getId).toList();
            persistResyncChange(() -> {
                // Re-read inside the transaction and keep only rows still frozen, so a concurrent
                // release is not applied (and its users not logged out) twice.
                List<UserResyncRequest> stillFrozen = userResyncRequestRepository
                        .findByUserIdInAndIsActiveTrueAndIsDeletedFalse(frozenUserIds).stream()
                        .filter(UserResyncRequest::isFrozen).toList();
                stillFrozen.forEach(active -> {
                    applyFreezeState(active, false, scope);
                    releasedIds.add(active.getUserId());
                });
                return stillFrozen.isEmpty() ? stillFrozen : userResyncRequestRepository.saveAll(stillFrozen);
            });
            // A frozen device only leaves its stop screen through a 401.
            revokeResyncSessions(frozenUsers.stream().filter(user -> releasedIds.contains(user.getId())).toList());
        }
        Map<Long, String> outcomes = new LinkedHashMap<>();
        users.forEach(user -> outcomes.put(user.getId(), releasedIds.contains(user.getId())
                ? ResyncFreezeOutcome.RELEASED.name() : ResyncFreezeOutcome.NOT_FROZEN.name()));
        Logger.logInfo(String.format("[updateResyncFreeze] Resync released scope=%s for users=%s; not frozen, "
                        + "skipped=%s", Objects.nonNull(scope) ? scope.name() : "unchanged", releasedIds,
                outcomes.entrySet().stream().filter(entry -> ResyncFreezeOutcome.NOT_FROZEN.name()
                        .equals(entry.getValue())).map(Map.Entry::getKey).toList()));
        return outcomes;
    }

    /**
     * Ids, among the given users, whose active resync request is currently frozen.
     */
    private Set<Long> frozenUserIds(List<Long> userIds) {
        return userResyncRequestRepository.findByUserIdInAndIsActiveTrueAndIsDeletedFalse(userIds).stream()
                .filter(UserResyncRequest::isFrozen).map(UserResyncRequest::getUserId).collect(Collectors.toSet());
    }

    /**
     * Sets the frozen flag, and the scope when one is given, on an active resync request.
     */
    private void applyFreezeState(UserResyncRequest active, boolean frozen, ResyncScope scope) {
        active.setFrozen(frozen);
        if (Objects.nonNull(scope)) {
            active.setResyncScope(scope.name());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ResponseListDTO<ResyncRequestDetailsDTO> getResyncRequests(ResyncListRequestDTO request) {
        assertResyncAdministrator();
        ResyncListRequestDTO filter = Objects.nonNull(request) ? request : new ResyncListRequestDTO();
        boolean allUsers = Objects.isNull(filter.getUserIds()) || filter.getUserIds().isEmpty();
        // A placeholder keeps the IN list non-empty when every user is listed; it is not evaluated then.
        List<Long> userIds = allUsers ? List.of(-1L) : filter.getUserIds();
        Pageable pageable = Pagination.setPagination(filter.getSkip(), filter.getLimit(), Constants.CREATED_AT, false);
        org.springframework.data.domain.Page<UserResyncRequest> page = userResyncRequestRepository.searchResyncRequests(
                allUsers, userIds, filter.isActiveOnly(), filter.getFrozen(), pageable);
        List<Long> pageUserIds = page.getContent().stream().map(UserResyncRequest::getUserId).distinct().toList();
        Map<Long, User> usersById = pageUserIds.isEmpty() ? Map.of()
                : userRepository.findByIdIn(pageUserIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user, (first, second) -> first));
        List<ResyncRequestDetailsDTO> rows = page.getContent().stream().map(row -> {
            ResyncRequestDetailsDTO dto = new ResyncRequestDetailsDTO();
            dto.setId(row.getId());
            dto.setUserId(row.getUserId());
            User user = usersById.get(row.getUserId());
            if (Objects.nonNull(user)) {
                dto.setUsername(user.getUsername());
                dto.setFirstName(user.getFirstName());
                dto.setLastName(user.getLastName());
            }
            dto.setResyncToken(row.getResyncToken());
            dto.setResyncScope(row.getResyncScope());
            dto.setFrozen(row.isFrozen());
            dto.setActive(row.isActive());
            dto.setCreatedBy(row.getCreatedBy());
            dto.setCreatedAt(row.getCreatedAt());
            dto.setUpdatedBy(row.getUpdatedBy());
            dto.setUpdatedAt(row.getUpdatedAt());
            return dto;
        }).toList();
        return new ResponseListDTO<>(rows, page.getTotalElements());
    }

    /**
     * Loads the active, non-deleted users for the given ids, rejecting the request when the list is
     * empty or any id is unknown.
     */
    private List<User> findResyncUsers(List<Long> userIds) {
        if (Objects.isNull(userIds) || userIds.isEmpty() || userIds.stream().anyMatch(Objects::isNull)) {
            throw new BadRequestException(3015);
        }
        List<Long> distinctIds = userIds.stream().distinct().toList();
        // roles are read after the lookup (SK-only freeze check, UHIS-3355), so load them inside the transaction
        List<User> users = userTransactionExecutor.loadUsers(
                () -> userRepository.findByIdInAndIsDeletedAndIsActive(distinctIds, false, true), Association.ROLES);
        if (Objects.isNull(users) || users.size() != distinctIds.size()) {
            throw new DataNotFoundException(3017);
        }
        return users;
    }

    /**
     * Freeze applies to SK users only. The whole request is rejected if any target lacks the SK
     * role, so Nurse/PO/FO accounts can never be frozen, even by a direct API call. Release is not
     * restricted, so a row frozen before this check existed can still be cleared.
     */
    private void assertFreezeTargetsAreShasthyaKormi(List<User> users) {
        boolean allSk = users.stream().allMatch(user -> Objects.nonNull(user.getRoles())
                && user.getRoles().stream().anyMatch(role -> Objects.nonNull(role)
                && Constants.ROLE_SHASTIYA_KORMI.equalsIgnoreCase(role.getName())));
        if (!allSk) {
            throw new BadRequestException(3021);
        }
    }

    /**
     * Soft-deletes the users' pre-generated first-sync slices in offline-service. A failure
     * propagates, so the caller stops before writing anything.
     */
    private void invalidatePreSyncFiles(List<User> users) {
        Integer invalidated = offlineServiceApiInterface.invalidatePreSyncFiles(CommonUtil.getAuthToken(),
                CommonUtil.getAuthCookie(), CommonUtil.getClient(), users.stream().map(User::getUsername).toList());
        Logger.logInfo(String.format("[invalidatePreSyncFiles] Pre-sync slices invalidated for %d users, rows=%s",
                users.size(), invalidated));
    }

    /**
     * Runs the resync row changes in one committed transaction. A violation of the one-active-row
     * index (a concurrent trigger for the same user) rolls everything back and is reported as a
     * conflict, never swallowed.
     */
    private <T> T persistResyncChange(java.util.function.Supplier<T> work) {
        try {
            return userTransactionExecutor.write(work);
        } catch (DataIntegrityViolationException exception) {
            Logger.logError(String.format("[persistResyncChange] Concurrent resync change rejected: %s",
                    exception.getMostSpecificCause().getMessage()));
            throw new DataConflictException(3019);
        }
    }

    /**
     * Marks the user's current resync request inactive. Must run inside the write transaction.
     */
    private void deactivateActiveResyncRequest(Long userId) {
        UserResyncRequest previous = userResyncRequestRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(userId);
        if (Objects.nonNull(previous)) {
            previous.setActive(false);
            // Flush now: Hibernate runs inserts before updates, so the new active row would otherwise
            // hit the one-active-row index before this row is deactivated.
            userResyncRequestRepository.saveAndFlush(previous);
        }
    }

    /**
     * Logs every device of the users out through the existing token revocation.
     */
    private void revokeResyncSessions(List<User> users) {
        users.forEach(user -> deleteUserTokenByUserName(user.getUsername(), user.getId()));
    }

    /**
     * AuthenticationFilter lets some roles bypass api_role_permission, so the permission row alone
     * cannot restrict the resync endpoints. Mirrors {@code DeviceBindingAdminService.assertAdministrator}.
     */
    private void assertResyncAdministrator() {
        UserContextDTO caller = UserContextHolder.getUserDto();
        boolean allowed = Objects.nonNull(caller) && (Boolean.TRUE.equals(caller.getIsSuperUser())
                || (Objects.nonNull(caller.getRoles()) && caller.getRoles().stream().map(RoleDTO::getName)
                .anyMatch(name -> Constants.ROLE_SUPER_ADMIN.equalsIgnoreCase(name)
                        || Constants.ROLE_SUPER_USER.equalsIgnoreCase(name))));
        if (!allowed) {
            throw new ForbiddenException(20001);
        }
    }
}
