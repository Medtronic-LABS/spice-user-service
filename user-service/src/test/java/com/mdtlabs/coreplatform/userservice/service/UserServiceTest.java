package com.mdtlabs.coreplatform.userservice.service;

import com.mdtlabs.coreplatform.userservice.util.UserTransactionExecutor;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Request;
import feign.RetryableException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import com.mdtlabs.coreplatform.commonservice.apiinterface.AuthServiceApiInterface;
import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.OrganizationUtil;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.*;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.*;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.*;
import com.mdtlabs.coreplatform.commonservice.common.repository.UserTokenRepository;
import com.mdtlabs.coreplatform.commonservice.common.util.DateUtil;
import com.mdtlabs.coreplatform.commonservice.common.util.Pagination;
import com.mdtlabs.coreplatform.userservice.apiinterface.*;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.BranchRepository;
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
import com.mdtlabs.coreplatform.userservice.repository.VillageRepository;
import com.mdtlabs.coreplatform.userservice.service.impl.OrganizationServiceImpl;
import com.mdtlabs.coreplatform.userservice.service.impl.UserServiceImpl;
import com.mdtlabs.coreplatform.userservice.model.UpazilaDTO;
import com.mdtlabs.coreplatform.userservice.model.DistrictDTO;
import com.mdtlabs.coreplatform.userservice.model.BranchUsersReportRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UserRoleSummaryDTO;
import com.mdtlabs.coreplatform.userservice.util.GeoEnrichmentUtil;
import com.mdtlabs.coreplatform.userservice.service.geoscope.GeoScopeService;
import com.mdtlabs.coreplatform.userservice.service.geoscope.MultiDistrictAdminUserPolicy;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScope;
import com.mdtlabs.coreplatform.userservice.util.TestConstants;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;
import org.junit.Assert;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceTest {

    @org.mockito.Mock
    private com.mdtlabs.coreplatform.userservice.util.PersistentSessionRevoker persistentSessionRevoker;

    @InjectMocks
    UserServiceImpl userService;

    @Mock
    MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy;

    @Spy
    private UserTransactionExecutor userTransactionExecutor = new UserTransactionExecutor();

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationInterface notificationApiInterface;

    @Mock
    private OrganizationServiceImpl organizationService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private RoleService roleService;

    @Mock
    private UserSupervisorRepository userSupervisorRepository;

    @Mock
    private SkProgramOrganizerRepository skProgramOrganizerRepository;

    @Mock
    private DeactivatedHealthfacilityUserRepository deactivatedHealthfacilityUserRepository;

    @Mock
    private AdminServiceApiInterface adminApiInterface;

    @Mock
    private OrganizationUtil organizationUtil;

    @Mock
    private AuthServiceApiInterface authServiceApiInterface;

    @Mock
    private FhirServiceApiInterface fhirServiceApiInterface;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private UserTokenRepository userTokenRepository;

    @Mock
    private ShortUrlInterface shortUrlInterface;

    @Mock
    SupersetUserURIInterface supersetUserURIInterface;

    @Mock
    private VillageRepository villageRepository;

    @Mock
    private UserBranchRepository userBranchRepository;

    @Mock
    private UserDistrictRepository userDistrictRepository;

    @Mock
    private UserChiefdomRepository userChiefdomRepository;

    @Mock
    private UserDivisionRepository userDivisionRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private DistrictRepository districtRepository;

    @Mock
    private ChiefdomRepository chiefdomRepository;

    @Mock
    private GeoEnrichmentUtil geoEnrichmentUtil;

    @Mock
    private GeoScopeService geoScopeService;

    @AfterEach
    void tearDownStaticMocks() {
        TestDataProvider.cleanUp();
    }

    @Test
    void passwordSetupDoesNotOverwriteMigratedAccount() {
        User user = TestDataProvider.getUser();
        com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.replace(user, "ab".repeat(64), true);
        String original = user.getPasswordHash();
        user.setForgetPasswordTokenExpiresAt(DateUtil.addMinutesToCurrentDate(60));
        when(userRepository.findByForgetPasswordShortTokenAndIsDeletedFalseAndIsActiveTrue(UserServiceImpl.hashResetToken("setup")))
                .thenReturn(user);
        userService.setUserPassword("setup", Map.of(FieldConstants.PASSWORD, "cd".repeat(64)));
        assertEquals(original, user.getPasswordHash());
        verify(userRepository, never()).save(user);
    }

    @Test
    void resetMigratedPasswordRejectsReuseAndClearsLegacyAndResetTokens() {
        User user = TestDataProvider.getUser();
        com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.replace(user, "ab".repeat(64), true);
        user.setForgetPasswordTokenExpiresAt(DateUtil.addMinutesToCurrentDate(60));
        user.setForgetPasswordShortToken("reset");
        when(userRepository.findByForgetPasswordShortTokenAndIsDeletedFalseAndIsActiveTrue(UserServiceImpl.hashResetToken("reset")))
                .thenReturn(user);
        assertThrows(SpiceValidation.class, () -> userService.resetUserPassword("reset",
                Map.of(FieldConstants.PASSWORD, "ab".repeat(64))));
        userService.resetUserPassword("reset", Map.of(FieldConstants.PASSWORD, "cd".repeat(64)));
        assertNull(user.getPassword());
        assertNull(user.getForgetPasswordToken());
        assertNull(user.getForgetPasswordShortToken());
        assertTrue(com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.matches(user, "cd".repeat(64)));
        assertFalse(com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.matches(user, "ab".repeat(64)));
    }

    @Test
    void createRejectsOverlongPasswordWithValidationError() {
        User user = new User();
        user.setPassword("a".repeat(129));
        assertThrows(DataNotAcceptableException.class, () -> userService.createUser(user, false));
        assertThrows(DataNotAcceptableException.class, () -> userService.createUsers(List.of(user)));
        verify(userRepository, never()).save(user);
    }

    @Test
    void createsHashOnlyUserWhenActivated() {
        ReflectionTestUtils.setField(userService, "passwordHashingEnabled", true);
        User user = new User();
        user.setPassword("ab".repeat(64));
        userService.createUser(user, false);
        assertNull(user.getPassword());
        assertTrue(com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.matches(user, "ab".repeat(64)));
        verify(userRepository).save(user);
    }

    @Test
    void testAddUser() {
        User userRequest = TestDataProvider.getUser();
        User mockUser = TestDataProvider.getUser();

        userRequest.setUsername(null);
        assertThrows(BadRequestException.class, () -> userService.createUser(userRequest, true));

        userRequest.setUsername(TestConstants.USER_NAME);
        userRequest.setRoles(null);
        assertThrows(BadRequestException.class, () -> userService.createUser(userRequest, true));

        userRequest.setRoles(new HashSet<>());
        assertThrows(BadRequestException.class, () -> userService.createUser(userRequest, true));

        userRequest.setRoles(Set.of(TestDataProvider.getRole()));
        userRequest.setPhoneNumber(null);
        assertThrows(BadRequestException.class, () -> userService.createUser(userRequest, true));
        userRequest.setPhoneNumber(TestConstants.PHONE_NUMBER);
        userRequest.setCountryCode(TestConstants.COUNTRY_CODE);
        userRequest.setEmail(TestConstants.EMAIL);

        when(userRepository.getUserByUsernameOrPhoneNumberOrEmail(userRequest.getUsername().toLowerCase(), userRequest.getPhoneNumber(), userRequest.getEmail().toLowerCase(), userRequest.getCountryCode())).thenReturn(mockUser);
        assertThrows(SpiceValidation.class, () -> userService.createUser(userRequest, true));

        when(userRepository.getUserByUsernameOrPhoneNumberOrEmail(userRequest.getUsername().toLowerCase(), userRequest.getPhoneNumber(), userRequest.getEmail().toLowerCase(), userRequest.getCountryCode())).thenReturn(null);
        when(userRepository.save(userRequest)).thenReturn(mockUser);


        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        User userResponse = userService.createUser(userRequest, true);
        User userResponseNotValidating = userService.createUser(userRequest, false);
        TestDataProvider.cleanUp();
        Assertions.assertNotNull(userResponse);
        Assertions.assertNotNull(userResponseNotValidating);
    }

    @Test
    void createUserAppliesRequestedVillageEffectiveFrom() {
        User user = TestDataProvider.getUser();
        user.setId(7L);
        Date effectiveFrom = new Date(0L);
        user.setVillageEffectiveFrom(effectiveFrom);
        when(userRepository.save(user)).thenReturn(user);

        userService.createUser(user, false);

        verify(userRepository).updateActiveVillageEffectiveFrom(7L, effectiveFrom);
    }

    @Test
    void activateAdminRestoresVillagesForShasthyaKormi() {
        User user = new User();
        user.setId(7L);
        Role role = new Role();
        role.setName(Constants.ROLE_SHASTIYA_KORMI);
        user.setRoles(Set.of(role));
        Date effectiveFrom = new Date(0L);
        List<Village> villages = List.of(new Village());
        UserRequestDTO request = new UserRequestDTO();
        request.setId(7L);
        request.setVillageIds(List.of(62L));
        request.setEffectiveFrom(effectiveFrom);
        UserResponseDTO response = new UserResponseDTO();

        when(userRepository.findByIdAndIsDeletedFalse(7L)).thenReturn(user);
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(List.of(62L), false, true))
                .thenReturn(villages);
        when(userRepository.save(user)).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(response);

        userService.activateAdmin(request);

        assertTrue(user.isActive());
        assertEquals(villages, user.getVillages());
        verify(userRepository).updateActiveVillageEffectiveFrom(7L, effectiveFrom);
    }

    @Test
    @Disabled("no need to give")
    void testForgotPassword() {
        ReflectionTestUtils.setField(userService, "forgotPasswordtimeLimitInMinutes", 60);
        ReflectionTestUtils.setField(userService, "forgotPasswordCountLimit", 5);

        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.getUserByUsername(TestConstants.USER_NAME, Boolean.TRUE)).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE, null, null));
        user.setForgetPasswordCount(6);
        user.setIsBlocked(true);
        when(userRepository.getUserByUsername(TestConstants.USER_NAME)).thenReturn(user);
        assertThrows(ForbiddenException.class, () -> userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE, null, null));

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate.setSubject("Welcome to our platform");
        emailTemplate.setBody("Dear [USERNAME], welcome!");
        EmailTemplateValue emailTemplateValue = new EmailTemplateValue();
        emailTemplateValue.setName("app_url_email");
        emailTemplate.setEmailTemplateValues(List.of(emailTemplateValue, new EmailTemplateValue()));
        ResponseEntity<EmailTemplate> emailTemplateResponse = null;
        user.setForgetPasswordCount(0);
        Boolean response = null;
        user.setIsBlocked(false);
        when(userRepository.getUserByUsername(TestConstants.USER_NAME, Boolean.TRUE)).thenReturn(user);
        emailTemplateResponse = ResponseEntity.ok(emailTemplate);
        when(notificationApiInterface.getEmailTemplate(any(), any())).thenReturn(emailTemplateResponse);
        response = userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE, null, null);
        Assertions.assertNotNull(response);

        user.setForgetPasswordCount(5);
        response = userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE, null, null);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(Boolean.FALSE, response);

        user.setForgetPasswordCount(0);

        when(userRepository.save(user)).thenReturn(user);
        response = userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE, null, null);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(Boolean.FALSE, response);

        // for sms send
        SMSTemplate template = new SMSTemplate();
        template.setBody("Welcome");
        SMSTemplateValues templateValue = new SMSTemplateValues();
        templateValue.setKey("url");
        template.setSmsTemplateValues(List.of(templateValue));
        ResponseEntity<SMSTemplate> smsTemplate = ResponseEntity.ok(template);
        ReflectionTestUtils.setField(userService, "appUrl", "localhost:80/");
        ReflectionTestUtils.setField(userService, "environment", "dev");
        ReflectionTestUtils.setField(userService, "shortenUrlToken", "fdhkshf");
        ValueOperations operations = mock(ValueOperations.class);

        when(redisTemplate.opsForValue()).thenReturn(operations);
        when(notificationApiInterface.getSmsTemplateValues(Constants.FORGOT_PASSWORD_USER)).thenReturn(smsTemplate);

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put(Constants.SHORT_URL, "http://shorturl");
        ResponseEntity<Map<String, Object>> responseEntity = new ResponseEntity<>(responseMap, HttpStatus.OK);
        when(shortUrlInterface.shortenURL(any(), any())).thenReturn(responseEntity);
        user.setShortenUrl("shortenurl");
        response = userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE, Constants.SMS, "mob");
        Assertions.assertNotNull(response);
    }

    @Test
    @DisplayName("forgetPassword: when input looks like email, finds user by email column first")
    void forgetPassword_whenInputLooksLikeEmail_findsUserByEmail() {
        ReflectionTestUtils.setField(userService, "forgotPasswordtimeLimitInMinutes", 60);
        ReflectionTestUtils.setField(userService, "forgotPasswordCountLimit", 5);
        ReflectionTestUtils.setField(userService, "mailUser", "noreply@test.com");
        ReflectionTestUtils.setField(userService, "appUrl", "http://localhost/");
        ReflectionTestUtils.setField(userService, "environment", "dev");
        ReflectionTestUtils.setField(userService, "shortenUrlToken", "test-token");
        Map<String, Object> shortUrlResponseMap = new HashMap<>();
        shortUrlResponseMap.put(Constants.SHORT_URL, "http://short.url/abc");
        when(shortUrlInterface.shortenURL(any(), any())).thenReturn(ResponseEntity.ok(shortUrlResponseMap));

        String emailInput = "user@example.com";
        User user = TestDataProvider.getUser();
        user.setEmail(emailInput);
        user.setForgetPasswordCount(0);
        user.setIsBlocked(false);

        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(emailInput)).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(user);

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate.setSubject("Reset password");
        emailTemplate.setBody("Reset link: [app_url_email]");
        when(notificationApiInterface.getEmailTemplate(Constants.FORGOT_PASSWORD_USER, Constants.SPICE))
                .thenReturn(ResponseEntity.ok(emailTemplate));
        when(notificationApiInterface.createOutBoundEmail(any())).thenReturn(ResponseEntity.ok(Boolean.TRUE));
        when(userMapper.setForgotPasswordEmailTemplate(any(), any(), any(), any(), any())).thenAnswer(inv -> inv.getArgument(3));
        when(modelMapper.map(any(EmailDTO.class), eq(OutBoundEmailDTO.class))).thenReturn(new OutBoundEmailDTO());

        Boolean result = userService.forgetPassword(emailInput, Constants.SPICE, null, null);

        assertTrue(result);
        verify(userRepository).findByEmailIgnoreCaseAndIsDeletedFalse(emailInput);
        verify(userRepository, never()).getUserByUsername(anyString());

        // UHIS-3574: the link carries a raw 256-bit token; only its SHA-256 and an expiry are stored.
        org.mockito.ArgumentCaptor<com.mdtlabs.coreplatform.userservice.model.RequestDTO> sent =
                org.mockito.ArgumentCaptor.forClass(com.mdtlabs.coreplatform.userservice.model.RequestDTO.class);
        verify(shortUrlInterface).shortenURL(any(), sent.capture());
        String rawToken = sent.getValue().getUrl().substring("http://localhost/".length());
        assertEquals(43, rawToken.length());
        assertEquals(UserServiceImpl.hashResetToken(rawToken), user.getForgetPasswordShortToken());
        assertFalse(rawToken.equals(user.getForgetPasswordShortToken()));
        assertTrue(user.getForgetPasswordTokenExpiresAt().after(new Date()));
        assertNull(user.getForgetPasswordToken());
    }

    @Test
    @DisplayName("forgetPassword: when input looks like email and email lookup returns null, falls back to username")
    void forgetPassword_whenInputLooksLikeEmail_andEmailNotFound_fallsBackToUsername() {
        ReflectionTestUtils.setField(userService, "forgotPasswordtimeLimitInMinutes", 60);
        ReflectionTestUtils.setField(userService, "forgotPasswordCountLimit", 5);
        ReflectionTestUtils.setField(userService, "mailUser", "noreply@test.com");
        ReflectionTestUtils.setField(userService, "appUrl", "http://localhost/");
        ReflectionTestUtils.setField(userService, "environment", "dev");
        ReflectionTestUtils.setField(userService, "shortenUrlToken", "test-token");
        Map<String, Object> shortUrlResponseMap = new HashMap<>();
        shortUrlResponseMap.put(Constants.SHORT_URL, "http://short.url/abc");
        when(shortUrlInterface.shortenURL(any(), any())).thenReturn(ResponseEntity.ok(shortUrlResponseMap));

        String emailInput = "legacy@example.com";
        User user = TestDataProvider.getUser();
        user.setUsername(emailInput);
        user.setForgetPasswordCount(0);
        user.setIsBlocked(false);

        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(emailInput)).thenReturn(null);
        when(userRepository.getUserByUsername(emailInput)).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(user);

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate.setSubject("Reset password");
        emailTemplate.setBody("Reset link: [app_url_email]");
        when(notificationApiInterface.getEmailTemplate(Constants.FORGOT_PASSWORD_USER, Constants.SPICE))
                .thenReturn(ResponseEntity.ok(emailTemplate));
        when(notificationApiInterface.createOutBoundEmail(any())).thenReturn(ResponseEntity.ok(Boolean.TRUE));
        when(userMapper.setForgotPasswordEmailTemplate(any(), any(), any(), any(), any())).thenAnswer(inv -> inv.getArgument(3));
        when(modelMapper.map(any(EmailDTO.class), eq(OutBoundEmailDTO.class))).thenReturn(new OutBoundEmailDTO());

        Boolean result = userService.forgetPassword(emailInput, Constants.SPICE, null, null);

        assertTrue(result);
        verify(userRepository).findByEmailIgnoreCaseAndIsDeletedFalse(emailInput);
        verify(userRepository).getUserByUsername(emailInput);
    }

    @Test
    @DisplayName("forgetPassword: when input looks like email and user not found by email or username, throws DataNotFoundException")
    void forgetPassword_whenInputLooksLikeEmail_andUserNotFound_throwsDataNotFoundException() {
        String emailInput = "nobody@example.com";
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(emailInput)).thenReturn(null);
        when(userRepository.getUserByUsername(emailInput)).thenReturn(null);

        assertThrows(DataNotFoundException.class,
                () -> userService.forgetPassword(emailInput, Constants.SPICE, null, null));

        verify(userRepository).findByEmailIgnoreCaseAndIsDeletedFalse(emailInput);
        verify(userRepository).getUserByUsername(emailInput);
    }

    @Test
    @DisplayName("forgetPassword: trailing space in email must still find registered user (trim required)")
    void forgetPassword_emailWithTrailingSpace_findsUserAfterTrim() {
        ReflectionTestUtils.setField(userService, "forgotPasswordtimeLimitInMinutes", 60);
        ReflectionTestUtils.setField(userService, "forgotPasswordCountLimit", 5);
        ReflectionTestUtils.setField(userService, "mailUser", "noreply@test.com");
        ReflectionTestUtils.setField(userService, "appUrl", "http://localhost/");
        ReflectionTestUtils.setField(userService, "environment", "dev");
        ReflectionTestUtils.setField(userService, "shortenUrlToken", "test-token");

        String cleanEmail = "user@example.com";
        String emailWithTrailingSpace = cleanEmail + " ";

        User user = TestDataProvider.getUser();
        user.setEmail(cleanEmail);
        user.setForgetPasswordCount(0);
        user.setIsBlocked(false);

        // Only the TRIMMED email is in the DB — space-padded version must NOT be found
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(cleanEmail)).thenReturn(user);
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(emailWithTrailingSpace)).thenReturn(null);
        when(userRepository.save(any(User.class))).thenReturn(user);

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate.setSubject("Reset password");
        emailTemplate.setBody("Reset link: [app_url_email]");
        when(notificationApiInterface.getEmailTemplate(Constants.FORGOT_PASSWORD_USER, Constants.SPICE))
                .thenReturn(ResponseEntity.ok(emailTemplate));
        when(notificationApiInterface.createOutBoundEmail(any())).thenReturn(ResponseEntity.ok(Boolean.TRUE));
        when(userMapper.setForgotPasswordEmailTemplate(any(), any(), any(), any(), any())).thenAnswer(inv -> inv.getArgument(3));
        when(modelMapper.map(any(EmailDTO.class), eq(OutBoundEmailDTO.class))).thenReturn(new OutBoundEmailDTO());
        Map<String, Object> shortUrlResponseMap = new HashMap<>();
        shortUrlResponseMap.put(Constants.SHORT_URL, "http://short.url/abc");
        when(shortUrlInterface.shortenURL(any(), any())).thenReturn(ResponseEntity.ok(shortUrlResponseMap));

        // BEFORE fix: throws DataNotFoundException because "user@example.com " ≠ "user@example.com" in DB
        // AFTER fix (.trim() added): returns true because the service trims before lookup
        Boolean result = userService.forgetPassword(emailWithTrailingSpace, Constants.SPICE, null, null);
        assertTrue(result);

        // After fix the lookup must use the TRIMMED email
        verify(userRepository).findByEmailIgnoreCaseAndIsDeletedFalse(cleanEmail);
        verify(userRepository, never()).getUserByUsername(anyString());
    }

    @Test
    @DisplayName("forgetPassword: leading space in email must still find registered user (trim required)")
    void forgetPassword_emailWithLeadingSpace_findsUserAfterTrim() {
        ReflectionTestUtils.setField(userService, "forgotPasswordtimeLimitInMinutes", 60);
        ReflectionTestUtils.setField(userService, "forgotPasswordCountLimit", 5);
        ReflectionTestUtils.setField(userService, "mailUser", "noreply@test.com");
        ReflectionTestUtils.setField(userService, "appUrl", "http://localhost/");
        ReflectionTestUtils.setField(userService, "environment", "dev");
        ReflectionTestUtils.setField(userService, "shortenUrlToken", "test-token");

        String cleanEmail = "user@example.com";
        String emailWithLeadingSpace = " " + cleanEmail;

        User user = TestDataProvider.getUser();
        user.setEmail(cleanEmail);
        user.setForgetPasswordCount(0);
        user.setIsBlocked(false);

        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(cleanEmail)).thenReturn(user);
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(emailWithLeadingSpace)).thenReturn(null);
        when(userRepository.save(any(User.class))).thenReturn(user);

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate.setSubject("Reset password");
        emailTemplate.setBody("Reset link: [app_url_email]");
        when(notificationApiInterface.getEmailTemplate(Constants.FORGOT_PASSWORD_USER, Constants.SPICE))
                .thenReturn(ResponseEntity.ok(emailTemplate));
        when(notificationApiInterface.createOutBoundEmail(any())).thenReturn(ResponseEntity.ok(Boolean.TRUE));
        when(userMapper.setForgotPasswordEmailTemplate(any(), any(), any(), any(), any())).thenAnswer(inv -> inv.getArgument(3));
        when(modelMapper.map(any(EmailDTO.class), eq(OutBoundEmailDTO.class))).thenReturn(new OutBoundEmailDTO());
        Map<String, Object> shortUrlResponseMap = new HashMap<>();
        shortUrlResponseMap.put(Constants.SHORT_URL, "http://short.url/abc");
        when(shortUrlInterface.shortenURL(any(), any())).thenReturn(ResponseEntity.ok(shortUrlResponseMap));

        // BEFORE fix: throws DataNotFoundException because " user@example.com" ≠ "user@example.com" in DB
        // AFTER fix (.trim() added): returns true because the service trims before lookup
        Boolean result = userService.forgetPassword(emailWithLeadingSpace, Constants.SPICE, null, null);
        assertTrue(result);

        verify(userRepository).findByEmailIgnoreCaseAndIsDeletedFalse(cleanEmail);
        verify(userRepository, never()).getUserByUsername(anyString());
    }

    @Test
    @DisplayName("forgetPassword: when input is username not email, does not call findByEmail")
    void forgetPassword_whenInputIsUsername_notEmail_usesGetUserByUsernameOnly() {
        ReflectionTestUtils.setField(userService, "forgotPasswordtimeLimitInMinutes", 60);
        ReflectionTestUtils.setField(userService, "forgotPasswordCountLimit", 5);
        ReflectionTestUtils.setField(userService, "mailUser", "noreply@test.com");
        ReflectionTestUtils.setField(userService, "appUrl", "http://localhost/");
        ReflectionTestUtils.setField(userService, "environment", "dev");
        ReflectionTestUtils.setField(userService, "shortenUrlToken", "test-token");
        Map<String, Object> shortUrlResponseMap = new HashMap<>();
        shortUrlResponseMap.put(Constants.SHORT_URL, "http://short.url/abc");
        when(shortUrlInterface.shortenURL(any(), any())).thenReturn(ResponseEntity.ok(shortUrlResponseMap));

        String usernameInput = "testEmailId"; // no @, so not treated as email
        User user = TestDataProvider.getUser();
        user.setForgetPasswordCount(0);
        user.setIsBlocked(false);

        when(userRepository.getUserByUsername(usernameInput)).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(user);

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate.setSubject("Reset password");
        emailTemplate.setBody("Reset link");
        when(notificationApiInterface.getEmailTemplate(Constants.FORGOT_PASSWORD_USER, Constants.SPICE))
                .thenReturn(ResponseEntity.ok(emailTemplate));
        when(notificationApiInterface.createOutBoundEmail(any())).thenReturn(ResponseEntity.ok(Boolean.TRUE));
        when(userMapper.setForgotPasswordEmailTemplate(any(), any(), any(), any(), any())).thenAnswer(inv -> inv.getArgument(3));
        when(modelMapper.map(any(EmailDTO.class), eq(OutBoundEmailDTO.class))).thenReturn(new OutBoundEmailDTO());

        Boolean result = userService.forgetPassword(usernameInput, Constants.SPICE, null, null);

        assertTrue(result);
        verify(userRepository).getUserByUsername(usernameInput);
        verify(userRepository, never()).findByEmailIgnoreCaseAndIsDeletedFalse(anyString());
    }

    @Test
    void testSendEmailForUserCreation() {
        ReflectionTestUtils.setField(userService, "mailUser", "test@test.com");

        User user = new User();
        user.setUsername("testUser");
        String jweToken = "mockedJweToken";
        boolean isFromCreation = true;
        String appType = "mockedAppType";

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate.setSubject("Welcome to our platform");
        emailTemplate.setBody("Dear [USERNAME], welcome!");
        EmailTemplateValue emailTemplateValue = new EmailTemplateValue();
        emailTemplateValue.setName("app_url_email");
        emailTemplate.setEmailTemplateValues(List.of(emailTemplateValue, new EmailTemplateValue()));
        Map<String, String> data = new HashMap<>();
        EmailDTO emailDto = new EmailDTO();
        EmailDTO expectedEmailDto = new EmailDTO();
        expectedEmailDto.setSubject("Welcome to our platform");
        OutBoundEmailDTO outBoundEmailDto = new OutBoundEmailDTO();

        ResponseEntity<EmailTemplate> emailTemplateResponse = null;
        assertThrows(SpiceValidation.class, () -> userService.sendEmail(user, jweToken, true, appType));

        emailTemplateResponse = ResponseEntity.ok(null);
        when(notificationApiInterface.getEmailTemplate(any(), any())).thenReturn(emailTemplateResponse);
        assertThrows(SpiceValidation.class, () -> userService.sendEmail(user, jweToken, true, appType));

        ResponseEntity<Boolean> isCreateOutbound = new ResponseEntity<Boolean>(true, HttpStatus.OK);
        emailTemplateResponse = ResponseEntity.ok(emailTemplate);
        when(notificationApiInterface.getEmailTemplate(any(), any())).thenReturn(emailTemplateResponse);


        data.put("app_url_email", "mockedJweToken");
        data.put("email", "testUser");
        when(userMapper.setUserCreationEmailTemplate(user, emailTemplate, emailDto, data, Boolean.FALSE)).thenReturn(expectedEmailDto);
        when(userMapper.setUserCreationEmailTemplate(any(), any(), any(), any(), anyBoolean())).thenReturn(expectedEmailDto);
        when(notificationApiInterface.createOutBoundEmail(any())).thenReturn(isCreateOutbound);
        userService.sendEmail(user, jweToken, isFromCreation, appType);

        String mailUser = "test@test.com";
        when(userMapper.setForgotPasswordEmailTemplate(any(), any(), any(), any(), any())).thenReturn(emailDto);
        userService.sendEmail(user, jweToken, false, appType);
    }

    @Test
    void verifyJwtToken() {
        String requestToken = "yhgeqwfsdvbdfv";
        User user = TestDataProvider.getUser();

        when(userRepository.findByForgetPasswordToken(requestToken)).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> userService.verifyJwtToken(requestToken));

        user.setForgetPasswordTokenExpiresAt(DateUtil.addMinutesToCurrentDate(60));

        when(userRepository.findByForgetPasswordShortTokenAndIsDeletedFalseAndIsActiveTrue(UserServiceImpl.hashResetToken(requestToken))).thenReturn(user);

        User response = userService.verifyJwtToken(requestToken);
        Assertions.assertNotNull(response);

        user.setForgetPasswordTokenExpiresAt(DateUtil.addMinutesToCurrentDate(-1));
        assertThrows(ForbiddenException.class, () -> userService.verifyJwtToken(requestToken));

        user.setForgetPasswordTokenExpiresAt(null);
        assertThrows(ForbiddenException.class, () -> userService.verifyJwtToken(requestToken));
    }

    @Test
    void testUpdatePassword() {
        String requestToken = "yhgeqwfsdvbdfv";
        Map<String, String> userInfo = new HashMap<>();
        User user = TestDataProvider.getUser();
        assertThrows(DataNotAcceptableException.class, () -> userService.updatePassword(requestToken, userInfo));

        when(userRepository.findByForgetPasswordToken(requestToken)).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> userService.verifyJwtToken(requestToken));

        userInfo.put(Constants.PASSWORD, "GHJKNC6789");
        user.setForgetPasswordTokenExpiresAt(DateUtil.addMinutesToCurrentDate(60));

        com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.replace(user, "GHJKNC6789", true);
        when(userRepository.findByForgetPasswordShortTokenAndIsDeletedFalseAndIsActiveTrue(UserServiceImpl.hashResetToken(requestToken))).thenReturn(user);
        assertThrows(SpiceValidation.class, () -> userService.updatePassword(requestToken, userInfo));

        user.setPasswordHash(null);
        when(userRepository.findByForgetPasswordToken(requestToken)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        Boolean response = userService.updatePassword(requestToken, userInfo);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(Boolean.TRUE, response);
    }

    @Test
    void shouldChangeOldToNewPasswordSuccessfully() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        requestDTO.setUserId(1L);
        requestDTO.setOldPassword("oldPassword");
        requestDTO.setNewPassword("newPassword");

        User user = new User();
        user.setId(1L);
        com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.replace(user, "oldPassword", true);

        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.changeOldToNewPassword(requestDTO);

        verify(userRepository, times(1)).save(user);
        TestDataProvider.cleanUp();
    }

    @Test
    void shouldThrowExceptionWhenUserIdIsNull() {
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        requestDTO.setOldPassword("oldPassword");
        requestDTO.setNewPassword("newPassword");

        assertThrows(DataNotAcceptableException.class, () -> userService.changeOldToNewPassword(requestDTO));
    }

    @Test
    void shouldThrowExceptionWhenOldPasswordIsNull() {
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        requestDTO.setUserId(1L);
        requestDTO.setNewPassword("newPassword");

        assertThrows(DataNotAcceptableException.class, () -> userService.changeOldToNewPassword(requestDTO));
    }

    @Test
    void shouldThrowExceptionWhenNewPasswordIsNull() {
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        requestDTO.setUserId(1L);
        requestDTO.setOldPassword("oldPassword");

        assertThrows(DataNotAcceptableException.class, () -> userService.changeOldToNewPassword(requestDTO));
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        requestDTO.setUserId(1l);
        requestDTO.setOldPassword("oldPassword");
        requestDTO.setNewPassword("newPassword");

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(DataNotAcceptableException.class, () -> userService.changeOldToNewPassword(requestDTO));
        TestDataProvider.cleanUp();
    }

    @Test
    void shouldThrowExceptionWhenOldPasswordDoesNotMatch() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        requestDTO.setUserId(1L);
        requestDTO.setOldPassword("oldPassword");
        requestDTO.setNewPassword("newPassword");

        User user = new User();
        user.setId(1L);
        user.setPassword("differentOldPassword");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(DataConflictException.class, () -> userService.changeOldToNewPassword(requestDTO));
        TestDataProvider.cleanUp();
    }

    @Test
    void shouldThrowExceptionWhenOldPasswordEqualsNewPassword() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        requestDTO.setUserId(1L);
        requestDTO.setOldPassword("oldPassword");
        requestDTO.setNewPassword("oldPassword");

        User user = new User();
        user.setId(1l);
        com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.replace(user, "oldPassword", true);

        when(userRepository.findById(Long.valueOf(1L))).thenReturn(Optional.of(user));

        assertThrows(SpiceValidation.class, () -> userService.changeOldToNewPassword(requestDTO));
        TestDataProvider.cleanUp();
    }

    @Test
    void testValidateUsers() {
        List<String> usernames = List.of("testuser");
        List<String> phoneNumbers = List.of("9858482492");
        UserRequestDTO userRequest = TestDataProvider.getUserRequestDTO();
        List<UserRequestDTO> users = List.of(userRequest);
//        List<String> userUnitIds = List.of("12345");

        userRequest.setUsername(null);

        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));

        userRequest.setUsername("testuser");
        userRequest.setPhoneNumber(null);
        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));

        userRequest.setPhoneNumber("fkek");
        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));

        userRequest.setPhoneNumber("9858482492");
        userRequest.setRoleIds(null);
        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));

        userRequest.setRoleIds(new ArrayList<>());
        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));
        userRequest.setRoleIds(List.of(1l));

        User user = TestDataProvider.getUser();
        user.setUsername("testuser");
        List<User> users2 = List.of(user);

        when(userRepository.getUsersByUsernameOrPhoneNumber(usernames, phoneNumbers)).thenReturn(users2);
        assertThrows(SpiceValidation.class, () -> userService.validateUsers(users));
    }

    @Test
    @DisplayName("validateUsers with duplicate username among new users throws DataConflictException 2026")
    void validateUsers_duplicateUsernameAmongNewUsers_throwsDataConflictException() {
        UserRequestDTO u1 = TestDataProvider.getUserRequestDTO();
        u1.setId(null);
        u1.setUsername("sameuser");
        u1.setPhoneNumber("1111111111");
        u1.setRoleIds(List.of(1L));
        UserRequestDTO u2 = TestDataProvider.getUserRequestDTO();
        u2.setId(null);
        u2.setUsername("sameuser");
        u2.setPhoneNumber("2222222222");
        u2.setRoleIds(List.of(1L));
        List<UserRequestDTO> users = List.of(u1, u2);

        assertThrows(DataConflictException.class, () -> userService.validateUsers(users));
    }

    @Test
    @DisplayName("validateUsers with null or empty list does not throw")
    void validateUsers_nullOrEmptyList_doesNotThrow() {
        assertDoesNotThrow(() -> userService.validateUsers(null));
        assertDoesNotThrow(() -> userService.validateUsers(Collections.emptyList()));
    }

    @Test
    @DisplayName("validateUsers with duplicate email among new users throws DataConflictException 2026")
    void validateUsers_duplicateEmailAmongNewUsers_throwsDataConflictException() {
        UserRequestDTO u1 = TestDataProvider.getUserRequestDTO();
        u1.setId(null);
        u1.setUsername("user1");
        u1.setPhoneNumber("1111111111");
        u1.setEmail("same@example.com");
        u1.setRoleIds(List.of(1L));
        UserRequestDTO u2 = TestDataProvider.getUserRequestDTO();
        u2.setId(null);
        u2.setUsername("user2");
        u2.setPhoneNumber("2222222222");
        u2.setEmail("same@example.com");
        u2.setRoleIds(List.of(1L));
        List<UserRequestDTO> users = List.of(u1, u2);

        assertThrows(DataConflictException.class, () -> userService.validateUsers(users));
    }

    @Test
    @DisplayName("validateUsers when new user email already exists in DB throws SpiceValidation 2003")
    void validateUsers_existingEmailInDb_throwsSpiceValidation() {
        UserRequestDTO newUser = TestDataProvider.getUserRequestDTO();
        newUser.setId(null);
        newUser.setUsername("newuser");
        newUser.setPhoneNumber("9999999999");
        newUser.setEmail("existing@example.com");
        newUser.setRoleIds(List.of(1L));
        List<UserRequestDTO> users = List.of(newUser);

        List<User> existingUserByEmail = List.of(TestDataProvider.getUser());
        when(userRepository.findUsersByEmailInIgnoreCaseAndIsDeletedFalse(List.of("existing@example.com")))
                .thenReturn(existingUserByEmail);
        when(userRepository.getUsersByUsernameOrPhoneNumber(List.of("newuser"), List.of("9999999999")))
                .thenReturn(Collections.emptyList());

        assertThrows(SpiceValidation.class, () -> userService.validateUsers(users));
        verify(userRepository).findUsersByEmailInIgnoreCaseAndIsDeletedFalse(List.of("existing@example.com"));
    }

    @Test
    @DisplayName("validateUsers treats email as case-insensitive and lowercases before repository call")
    void validateUsers_existingEmailInDb_caseInsensitive_throwsSpiceValidation() {
        UserRequestDTO newUser = TestDataProvider.getUserRequestDTO();
        newUser.setId(null);
        newUser.setUsername("newuser");
        newUser.setPhoneNumber("9999999999");
        newUser.setEmail("Existing@Example.COM");
        newUser.setRoleIds(List.of(1L));
        List<UserRequestDTO> users = List.of(newUser);

        List<User> existingUserByEmail = List.of(TestDataProvider.getUser());
        when(userRepository.findUsersByEmailInIgnoreCaseAndIsDeletedFalse(List.of("existing@example.com")))
                .thenReturn(existingUserByEmail);
        when(userRepository.getUsersByUsernameOrPhoneNumber(List.of("newuser"), List.of("9999999999")))
                .thenReturn(Collections.emptyList());

        assertThrows(SpiceValidation.class, () -> userService.validateUsers(users));
        verify(userRepository).findUsersByEmailInIgnoreCaseAndIsDeletedFalse(List.of("existing@example.com"));
    }

    @Test
    @DisplayName("validateUsers with only existing users does not call getUsersByUsernameOrPhoneNumber")
    void validateUsers_onlyExistingUsers_doesNotCallRepository() {
        UserRequestDTO existing = TestDataProvider.getUserRequestDTO();
        existing.setId(1L);
        existing.setUsername("existing");
        existing.setPhoneNumber("9999999999");
        existing.setRoleIds(List.of(1L));
        List<UserRequestDTO> users = List.of(existing);

        userService.validateUsers(users);

        verify(userRepository, never()).getUsersByUsernameOrPhoneNumber(any(), any());
        verify(userRepository, never()).findUsersByEmailInIgnoreCaseAndIsDeletedFalse(any());
    }

    @Test
    void testGetUsersByIds() {
        List<Long> ids = List.of(1l);
        List<User> users = List.of(TestDataProvider.getUser());

        when(userRepository.findByIdInAndIsDeletedAndIsActive(ids, false, true)).thenReturn(users);
        List<User> response = userService.getUsersByIds(ids);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(users, response);

        when(userRepository.findByIdInAndIsDeletedAndIsActive(ids, false, true)).thenReturn(null);
        response = userService.getUsersByIds(ids);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(new ArrayList<>(), response);
    }

    @Test
    void testgetUserById() {
        Long id = 1l;
        User user = TestDataProvider.getUser();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(id)).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> userService.getUserById(id));
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(id)).thenReturn(user);

        User response = userService.getUserById(id);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(user, response);
    }

    @Test
    void testupdateOrganizationUser() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        assertThrows(DataNotAcceptableException.class, () -> userService.updateOrganizationUser(request));

    }

    @Test
    void testUnlockUser() {
        //given
        User userToUnlock = TestDataProvider.getUser();
        userToUnlock.setIsBlocked(Boolean.TRUE);
        User user = TestDataProvider.getUser();
        user.setIsBlocked(Constants.BOOLEAN_FALSE);
        user.setInvalidLoginAttempts(Constants.ZERO);
        user.setActive(Constants.BOOLEAN_TRUE);
        user.setBlockedDate(null);
        SearchRequestDTO commonRequestDTO = TestDataProvider.getSearchRequestDTO();

        //when
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(commonRequestDTO.getId())).thenReturn(userToUnlock);
        when(userRepository.save(userToUnlock)).thenReturn(user);

        //then
        Boolean isUserUnlocked = userService.unlockUser(commonRequestDTO);
        assertNotNull(isUserUnlocked);
    }

    @Test
    void unlockUserExceptions() {
        //given
        User userToUnlock = TestDataProvider.getUser();
        userToUnlock.setIsBlocked(Boolean.FALSE);
        SearchRequestDTO commonRequestDTO = TestDataProvider.getSearchRequestDTO();
        commonRequestDTO.setId(null);
        SearchRequestDTO secondCommonRequestDTO = TestDataProvider.getSearchRequestDTO();
        secondCommonRequestDTO.setId(TestConstants.TWO);
        SearchRequestDTO thirdCommonRequestDTO = TestDataProvider.getSearchRequestDTO();

        //when
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(TestConstants.TWO)).thenReturn(null);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(thirdCommonRequestDTO.getId())).thenReturn(userToUnlock);

        //then
        assertThrows(DataNotAcceptableException.class, () -> userService.unlockUser(commonRequestDTO));
        assertThrows(DataNotFoundException.class, () -> userService.unlockUser(secondCommonRequestDTO));
        assertThrows(BadRequestException.class, () -> userService.unlockUser(thirdCommonRequestDTO));
    }

    @Test
    void toVerifySiteAdminValidateUser() {
        //given
        SearchRequestDTO requestData = new SearchRequestDTO();
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setTenantId(TestConstants.ONE);

        User user = TestDataProvider.getUser();
        user.setTenantId(TestConstants.ONE);

        // Set up SPICE role
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_DISTRICT_ADMIN);
        role.setGroupName(Constants.GROUP_NAME_SPICE);
        user.getRoles().clear();
        user.getRoles().add(role);

        UserResponseDTO userDTO = TestDataProvider.getUserResponseDTO();
        userDTO.setDefaultRoleName(Constants.ROLE_DISTRICT_ADMIN);

        //when
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        // Mock isCommunityApp to return true to trigger the community app validation path
        TestDataProvider.mockIsCommunityApp(true);
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(requestData.getEmail())).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userDTO);

        //then
        assertThrows(DataConflictException.class, () -> userService.validateUser(requestData));
        TestDataProvider.cleanUp();
    }

    @Test
    void testUpdateSuperAdmin() {
        //given
        User user = TestDataProvider.getUser();
        UserSuperAdminDto userSuperAdminDto = TestDataProvider.getUserSuperAdminDto();

        //when
        when(userRepository.findById(userSuperAdminDto.getId())).thenReturn(Optional.of(user));
        when(userMapper.setSuperAdminUser(userSuperAdminDto, user)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.updateSuperAdmin(userSuperAdminDto);
        verify(userRepository, atLeastOnce()).findById(userSuperAdminDto.getId());
        verify(userMapper, atLeastOnce()).setSuperAdminUser(userSuperAdminDto, user);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void toVerifyUpdateSuperAdmin() {
        //given
        User user = TestDataProvider.getUser();
        UserSuperAdminDto userSuperAdminDto = TestDataProvider.getUserSuperAdminDto();

        //when
        when(userRepository.findById(userSuperAdminDto.getId())).thenReturn(Optional.of(user));
        when(userMapper.setSuperAdminUser(userSuperAdminDto, user)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.updateSuperAdmin(userSuperAdminDto);
        verify(userRepository, atLeastOnce()).findById(userSuperAdminDto.getId());
        verify(userMapper, atLeastOnce()).setSuperAdminUser(userSuperAdminDto, user);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void testCreateSuperAdmin() {
        //given
        User user = new User();
        user.setUsername(TestConstants.USER_NAME);
        Role role = TestDataProvider.getRole();
        user.setRoles(Set.of(role));
        user.setSuiteAccess(Set.of("Admin"));
        user.setForgetPasswordTime(new Date());

        List<UserRequestDTO> userRequestDTOs = List.of(TestDataProvider.getUserRequestDTO());

        List<User> userList = List.of(user);
//        List<User> userList = List.of(modelMapper.map(TestDataProvider.getUserRequestDTO(), User.class));
//        userList.get(0).getRoles().add(role);
//        userList.get(0).getSuiteAccess().add("Admin");
//        // userList.get(0).setForgetPasswordTime(new Date());


        //when
        when(roleService.getRolesByIds(userRequestDTOs.get(0).getRoleIds())).thenReturn(Set.of(role));
        when(userRepository.saveAll(userList)).thenReturn(userList);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        //then
        userService.createSuperAdmin(userRequestDTOs);
        // verify(userRepository, atLeastOnce()).saveAll(userList);
        TestDataProvider.cleanUp();
    }

    @Test
    void saveAllUsers() {
        List<User> users = List.of(TestDataProvider.getUser());
        when(userRepository.saveAll(users)).thenReturn(users);
        userService.saveAllUsers(users);
        assertNotNull(users);
    }

    @Test
    void saveUser() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.save(user)).thenReturn(user);

        //then
        User response = userService.saveUser(user);
        assertNotNull(response);
    }

    @Test
    void getUserByVillageIdsTest() {
        Set<Long> villageIds = Set.of(1l, 2l);
        List<User> user = List.of(TestDataProvider.getUser());
        when(userRepository.findAllByVillageIds(villageIds, TestConstants.ONE)).thenReturn(user);
        assertNotNull(userService.getUserByVillageIds(villageIds, TestConstants.ONE));
    }



    @Test
    void getUsersByFhirIds_emptyInput_returnsEmptyList() {
        assertTrue(userService.getUsersByFhirIds(null).isEmpty());
        assertTrue(userService.getUsersByFhirIds(List.of()).isEmpty());
        verify(userRepository, never()).findByFhirIdInAndIsDeletedFalseWithRoles(any());
    }

    @Test
    void getUsersByFhirIds_mapsNameAndMobileRole() {
        User user = TestDataProvider.getUser();
        user.setFhirId("496426");
        Role role = new Role();
        role.setName(Constants.ROLE_SHASTIYA_KORMI);
        role.setDisplayName("Shasthya Kormi");
        user.setRoles(Set.of(role));
        when(userRepository.findByFhirIdInAndIsDeletedFalseWithRoles(List.of("496426")))
                .thenReturn(List.of(user));

        var summaries = userService.getUsersByFhirIds(List.of("496426"));

        assertEquals(1, summaries.size());
        assertEquals("496426", summaries.get(0).getFhirId());
        assertEquals(TestConstants.FIRST_NAME, summaries.get(0).getFirstName());
        assertEquals(TestConstants.LAST_NAME, summaries.get(0).getLastName());
        assertEquals("Shasthya Kormi", summaries.get(0).getRoleName());
        assertEquals(Constants.ROLE_SHASTIYA_KORMI, summaries.get(0).getRoleCode());
    }

    @Test
    void getShasthyaKormiUsersByVillageIds_delegatesToRepository() {
        List<Long> villageIds = Arrays.asList(1L, 1L, null, 2L);
        List<User> users = List.of(TestDataProvider.getUser());
        when(userRepository.findActiveShasthyaKormiUsersByVillageIdsAndTenant(
                Set.of(1L, 2L), Constants.ROLE_SHASTIYA_KORMI, 99L)).thenReturn(users);

        List<User> response = userService.getShasthyaKormiUsersByVillageIds(villageIds, 99L);

        assertEquals(1, response.size());
        verify(userRepository).findActiveShasthyaKormiUsersByVillageIdsAndTenant(
                Set.of(1L, 2L), Constants.ROLE_SHASTIYA_KORMI, 99L);
    }

    @Test
    void validateAndCreateUsers_logAggregateCountsWithoutPii() {
        String username = "pii-username";
        String phone = "98584pii";
        String email = "pii@example.org";
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setUsername(username);
        request.setPhoneNumber(phone);
        User saved = TestDataProvider.getUser();
        saved.setId(42L);
        saved.setUsername(username);
        saved.setPhoneNumber(phone);
        saved.setEmail(email);
        List<User> users = List.of(saved);
        when(userRepository.saveAll(users)).thenReturn(users);

        // the whole stream, unfiltered: createUsers also runs forgotPassword, which fails here (no app URL)
        List<String> logs = captureUserServiceLogs(() -> {
            // the phone fails NUMBER_REGEX, so the failure reason is logged
            assertThrows(BadRequestException.class, () -> userService.validateUsers(List.of(request)));
            userService.createUsers(users);
        });

        assertTrue(logs.stream().anyMatch(log -> log.contains("[validateUsers] Entry: users=size=1")), logs.toString());
        assertTrue(logs.stream().anyMatch(log -> log.contains("phoneNumber invalid: reason=non-numeric, length=8")), logs.toString());
        assertTrue(logs.stream().anyMatch(log -> log.contains("[CREATE-USERS] Saved 1 users: ids=[42]")), logs.toString());
        // the PII-free configuration diagnostic (no app URL) is kept, with the failing stage and the
        // throw site's own frame; the username is not
        assertTrue(logs.stream().anyMatch(log -> log.contains(
                "[FORGOT-PWD] Exception for userId: 42, stage: token creation, error: NullPointerException: "
                + "Cannot invoke \"String.concat(String)\" because \"this.appUrl\" is null")
                && log.contains("at com.mdtlabs.coreplatform.userservice.service.impl.UserServiceImpl.getShortenUrl")),
                logs.toString());
        assertNoneContain(logs, username, phone, email, TestConstants.COUNTRY_CODE);
    }

    @Test
    void createUsers_moreThanTwentyUsers_logsTotalAndFirstTwentyIds() {
        List<User> users = new ArrayList<>();
        for (long id = 1; id <= 25; id++) {
            User user = TestDataProvider.getUser();
            user.setId(id);
            user.setUsername("bulk-user-" + id);
            user.setEmail("bulk-" + id + "@example.invalid");
            users.add(user);
        }
        when(userRepository.saveAll(users)).thenReturn(users);

        List<String> logs = captureUserServiceLogs(() -> userService.createUsers(users));

        assertTrue(logs.stream().anyMatch(log -> log.contains(
                "[CREATE-USERS] Saved 25 users: ids=[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20] (+5 more)")),
                logs.toString());
        assertNoneContain(logs, "bulk-user-", "@example.invalid");
    }

    @Test
    void validateUsers_blankUsername_logsReasonWithoutSuppliedValues() {
        String phone = "98584pii";
        String email = "pii@example.org";
        UserRequestDTO blank = TestDataProvider.getUserRequestDTO();
        blank.setUsername("   ");
        blank.setPhoneNumber(phone);
        blank.setEmail(email);
        UserRequestDTO missing = TestDataProvider.getUserRequestDTO();
        missing.setUsername(null);
        missing.setPhoneNumber(phone);
        missing.setEmail(email);

        List<String> logs = captureUserServiceLogs(() -> {
            assertThrows(BadRequestException.class, () -> userService.validateUsers(List.of(blank)));
            assertThrows(BadRequestException.class, () -> userService.validateUsers(List.of(missing)));
        });

        Assertions.assertEquals(2, logs.stream().filter(log -> log.contains("Validation failed at user[0]: username is null or blank")).count(),
                logs.toString());
        assertNoneContain(logs, phone, email, TestConstants.COUNTRY_CODE);
    }

    /**
     * Captures every log event (formatted message plus any attached stack trace) while the action runs.
     * TestDataProvider.init() is not used: it mocks MessageFormat, which blanks every log message.
     */
    private static List<String> captureUserServiceLogs(Runnable action) {
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setClient("test-client");
        ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory
                .getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent> appender =
                new ch.qos.logback.core.read.ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            action.run();
        } finally {
            root.detachAppender(appender);
        }
        return appender.list.stream().map(event -> event.getFormattedMessage() + (null == event.getThrowableProxy() ? ""
                : ch.qos.logback.classic.spi.ThrowableProxyUtil.asString(event.getThrowableProxy()))).toList();
    }

    private static void assertNoneContain(List<String> logs, String... values) {
        logs.forEach(log -> {
            for (String value : values) {
                Assertions.assertFalse(log.contains(value), () -> "log leaks '" + value + "': " + log);
            }
        });
    }

    @Test
    void createUsers() {
        List<User> users = List.of(TestDataProvider.getUser());
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        when(userRepository.saveAll(users)).thenReturn(users);
        List<User> response = userService.createUsers(users);
        assertNotNull(response);
        TestDataProvider.cleanUp();
    }

    @Test
    void createUsersForExisting() {

        List<User> users = List.of(TestDataProvider.getUser());
        List<Long> existingIds = List.of(2l);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        when(userRepository.saveAll(users)).thenReturn(users);
        List<User> response = userService.createUsers(users, existingIds);
        assertNotNull(response);

        existingIds = List.of(1l);
        response = userService.createUsers(users, existingIds);
        assertNotNull(response);
        TestDataProvider.cleanUp();
    }

    /** Stands in for the database: gives every new user an id, like the identity column does. */
    private static List<User> saveWithIds(org.mockito.invocation.InvocationOnMock invocation) {
        List<User> saved = invocation.getArgument(0);
        long nextId = 100L;
        for (User user : saved) {
            if (Objects.isNull(user.getId())) {
                user.setId(nextId++);
            }
        }
        return saved;
    }

    private static Organization detachedOrganization(long id) {
        Organization organization = new Organization();
        organization.setId(id);
        return organization;
    }

    private static Role detachedRole(long id) {
        Role role = new Role();
        role.setId(id);
        return role;
    }

    private static User newUserWith(Set<Role> roles, Set<Organization> organizations) {
        User user = TestDataProvider.getUser();
        user.setId(null);
        user.setRoles(roles);
        user.setOrganizations(organizations);
        return user;
    }

    @Test
    void createUsersAttachesManagedOrganizationsAndRolesToNewUsers() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Organization managedOrganization = detachedOrganization(5L);
        Organization managedReportOrganization = detachedOrganization(6L);
        Role managedRole = detachedRole(7L);
        Role managedSecondRole = detachedRole(8L);
        User first = newUserWith(new HashSet<>(Set.of(detachedRole(7L))), new HashSet<>(Set.of(detachedOrganization(5L))));
        first.setReportUserOrganization(new ArrayList<>(List.of(detachedOrganization(6L))));
        first.setInsightUserOrganization(new ArrayList<>(List.of(detachedOrganization(5L))));
        User second = newUserWith(new HashSet<>(Set.of(detachedRole(7L), detachedRole(8L))),
                new HashSet<>(Set.of(detachedOrganization(5L))));
        when(organizationService.getOrganizationById(5L)).thenReturn(managedOrganization);
        when(organizationService.getOrganizationById(6L)).thenReturn(managedReportOrganization);
        when(roleService.getRoleMap(anyList())).thenReturn(Map.of(7L, managedRole, 8L, managedSecondRole));
        when(userRepository.saveAll(anyList())).thenAnswer(UserServiceTest::saveWithIds);

        List<User> response = userService.createUsers(List.of(first, second), List.of());

        assertEquals(2, response.size());
        assertSame(managedOrganization, first.getOrganizations().iterator().next());
        assertSame(managedOrganization, first.getInsightUserOrganization().get(0));
        assertSame(managedReportOrganization, first.getReportUserOrganization().get(0));
        assertSame(managedRole, first.getRoles().iterator().next());
        assertSame(managedOrganization, second.getOrganizations().iterator().next());
        assertEquals(Set.of(managedRole, managedSecondRole), second.getRoles());
        // shared organizations and roles are loaded once, not once per user
        verify(organizationService, times(1)).getOrganizationById(5L);
        verify(organizationService, times(1)).getOrganizationById(6L);
        ArgumentCaptor<List<Long>> roleIds = ArgumentCaptor.forClass(List.class);
        verify(roleService, times(1)).getRoleMap(roleIds.capture());
        assertEquals(Set.of(7L, 8L), new HashSet<>(roleIds.getValue()));
        TestDataProvider.cleanUp();
    }

    @Test
    void createUsersLeavesExistingUsersUntouched() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Organization organization = detachedOrganization(5L);
        Role role = detachedRole(7L);
        User existing = newUserWith(new HashSet<>(Set.of(role)), new HashSet<>(Set.of(organization)));
        existing.setId(9L);
        when(userRepository.saveAll(anyList())).thenAnswer(UserServiceTest::saveWithIds);

        userService.createUsers(List.of(existing), List.of(9L));

        assertSame(organization, existing.getOrganizations().iterator().next());
        assertSame(role, existing.getRoles().iterator().next());
        verify(organizationService, never()).getOrganizationById(anyLong());
        verify(roleService, never()).getRoleMap(anyList());
        TestDataProvider.cleanUp();
    }

    @Test
    void createUsersReloadsOnlyTheNewUsersOfAMixedRequest() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Organization existingOrganization = detachedOrganization(4L);
        Role existingRole = detachedRole(3L);
        User existing = newUserWith(new HashSet<>(Set.of(existingRole)), new HashSet<>(Set.of(existingOrganization)));
        existing.setId(9L);
        User created = newUserWith(new HashSet<>(Set.of(detachedRole(7L))), new HashSet<>(Set.of(detachedOrganization(5L))));
        Organization managedOrganization = detachedOrganization(5L);
        Role managedRole = detachedRole(7L);
        when(organizationService.getOrganizationById(5L)).thenReturn(managedOrganization);
        when(roleService.getRoleMap(List.of(7L))).thenReturn(Map.of(7L, managedRole));
        when(userRepository.saveAll(anyList())).thenAnswer(UserServiceTest::saveWithIds);

        userService.createUsers(List.of(existing, created), List.of(9L));

        assertSame(existingOrganization, existing.getOrganizations().iterator().next());
        assertSame(existingRole, existing.getRoles().iterator().next());
        assertSame(managedOrganization, created.getOrganizations().iterator().next());
        assertSame(managedRole, created.getRoles().iterator().next());
        verify(organizationService, never()).getOrganizationById(4L);
        TestDataProvider.cleanUp();
    }

    @Test
    void createUsersKeepsAbsentOrganizationsOfANewUser() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Role managedRole = detachedRole(7L);
        // a user with only global-admin roles has no organizations at all
        User created = newUserWith(new HashSet<>(Set.of(detachedRole(7L))), null);
        created.setInsightUserOrganization(null);
        created.setReportUserOrganization(null);
        when(roleService.getRoleMap(anyList())).thenReturn(Map.of(7L, managedRole));
        when(userRepository.saveAll(anyList())).thenAnswer(UserServiceTest::saveWithIds);

        userService.createUsers(List.of(created), List.of());

        assertNull(created.getOrganizations());
        assertNull(created.getInsightUserOrganization());
        assertNull(created.getReportUserOrganization());
        assertSame(managedRole, created.getRoles().iterator().next());
        verify(organizationService, never()).getOrganizationById(anyLong());
        TestDataProvider.cleanUp();
    }

    @Test
    void createUsersFailsBeforeSavingWhenTheOrganizationIsGone() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        User created = newUserWith(new HashSet<>(Set.of(detachedRole(7L))), new HashSet<>(Set.of(detachedOrganization(5L))));
        Role managedRole = detachedRole(7L);
        when(roleService.getRoleMap(anyList())).thenReturn(Map.of(7L, managedRole));
        when(organizationService.getOrganizationById(5L)).thenReturn(null);

        List<User> users = List.of(created);
        List<Long> existingIds = List.of();
        assertThrows(DataNotFoundException.class, () -> userService.createUsers(users, existingIds));

        verify(userRepository, never()).saveAll(anyList());
        TestDataProvider.cleanUp();
    }

    @Test
    void addOrganizationForUsers() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        List<User> users = List.of(TestDataProvider.getUser());
        Organization organization = TestDataProvider.getOrganization();
        List<Long> linkedSupervisorIds = List.of(2L);

        when(userRepository.saveAll(users)).thenReturn(users);
        when(userRepository.getUserByRoleOrId(Constants.ROLE_COMMUNITY_HEALTH_ASSISTANT, List.of(organization.getId()), linkedSupervisorIds)).thenReturn(users);

        userService.addOrganizationForUsers(linkedSupervisorIds, organization, new ArrayList<>());

        linkedSupervisorIds = List.of(1L);
        userService.addOrganizationForUsers(linkedSupervisorIds, organization, new ArrayList<>());

        TestDataProvider.cleanUp();
//        verify(userRepository, atLeastOnce()).findByIdIn(linkedSupervisorIds);
    }

    @Test
    void getUserDetails() {
        Long id = 1l;
        UserResponseDTO responseDTO = new UserResponseDTO();
        User user = TestDataProvider.getUser();
        UserSupervisor userSupervisor = new UserSupervisor();

        doNothing().when(geoScopeService).assertUserAccessible(id);
        when(userRepository.findByIdAndIsDeletedFalse(id)).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(responseDTO);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(id)).thenReturn(null);

        UserResponseDTO response = userService.getUserDetails(id);
        assertNotNull(response);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(id)).thenReturn(userSupervisor);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userSupervisor.getSupervisorId())).thenReturn(user);

        response = userService.getUserDetails(id);
        assertNotNull(response);

    }

    @Test
    void updateOrganizationUser() {
        UserRequestDTO userRequest = TestDataProvider.getUserRequestDTO();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        assertThrows(DataNotAcceptableException.class, () -> userService.updateOrganizationUser(userRequest));

        userRequest.setId(1l);
        User user = TestDataProvider.getUser();

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userRequest.getId())).thenReturn(user);
        doNothing().when(userMapper).setExistingUser(userRequest, user);
        user.setFhirId("23232");
        userRequest.setFhirId("23232");
        when(userRepository.save(user)).thenReturn(user);
        User response = userService.updateOrganizationUser(userRequest);
        when(fhirServiceApiInterface.updateUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), userRequest)).thenReturn(null);
        assertNotNull(response);
        TestDataProvider.cleanUp();
    }

    @Test
    void getUsersByTenants() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setIsSiteUsers(Constants.BOOLEAN_TRUE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_TRUE);
        Page<User> userPage = new PageImpl<>(List.of(TestDataProvider.getUser()));
        Map<String, List<RoleResponseDTO>> roleGroup = Map.of(Constants.GROUP_NAME_SPICE, List.of(TestDataProvider.getRoleResponse(Constants.ROLE_REGION_ADMIN),
                TestDataProvider.getRoleResponse(Constants.ROLE_DISTRICT_ADMIN),
                TestDataProvider.getRoleResponse(Constants.ROLE_CHIEFDOM_ADMIN)));
        Map<Long, List<Long>> tenantMap = Map.of(1l, List.of(2l, 3l));

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> userMap = objectMapper.convertValue(TestDataProvider.getUser(), Map.class);
        userMap.put(Constants.SUITE_ACCESS, "value");
        userMap.put(Constants.ROLE_REDIS_KEY, "role");
        Page<Map<String, Object>> users = new PageImpl<>(List.of(userMap));
        when(roleService.getRoleGroups(request)).thenReturn(roleGroup);
        when(userRepository.getUsers(any(), any(), any(), any(), any(), any())).thenReturn(userPage);
        when(organizationUtil.getParentChildTenantMap()).thenReturn(tenantMap);
        when(geoScopeService.isGeoScopedWithNoAccess()).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(userRepository.getUsersnative(any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(users);
        User listUser = TestDataProvider.getUser();
        when(userRepository.findWithListResponseAssociationsByIdIn(any())).thenReturn(List.of(listUser));
        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);
        assertNotNull(response);
        OrganizationDetailsDTO organizationDetailsDTO = new OrganizationDetailsDTO(TestConstants.ONE, Constants.FORM_NAME_CHIEFDOM, TestConstants.ONE, TestConstants.COUNTRY_NAME, TestConstants.ONE,
                TestConstants.ONE, TestConstants.ONE, TestConstants.USER_NAME, TestConstants.ONE, TestConstants.ONE, TestConstants.ONE, TestConstants.USER_NAME, TestConstants.ONE, TestConstants.ONE);
        organizationDetailsDTO.setFormName(Constants.FORM_NAME_CHIEFDOM);
        request.setUserBased(true);
        response = userService.getUsersByTenants(request);
        assertNotNull(response);

        request.setUserBased(false);
        request.setTenantBased(true);
        request.setTenantId(1L);
        response = userService.getUsersByTenants(request);
        assertNotNull(response);
        response = userService.getUsersByTenants(request);
        assertNotNull(response);
        response = userService.getUsersByTenants(request);
        assertNotNull(response);
    }

    @Test
    void getUsersByTenants_missingFacilityUsersOnlyFlagIsTreatedAsFalse() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setIsFacilityUsersOnly(null);
        Map<String, List<RoleResponseDTO>> roleGroup = Map.of(Constants.GROUP_NAME_SPICE,
                List.of(TestDataProvider.getRoleResponse(Constants.ROLE_REGION_ADMIN)));
        User testUser = TestDataProvider.getUser();
        Map<String, Object> userMap = new ObjectMapper().convertValue(testUser, Map.class);
        Page<Map<String, Object>> users = new PageImpl<>(List.of(userMap));
        when(roleService.getRoleGroups(request)).thenReturn(roleGroup);
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(1L, List.of(2L, 3L)));
        when(geoScopeService.isGeoScopedWithNoAccess()).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(userRepository.getUsersnative(any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(users);
        User listUser = TestDataProvider.getUser();
        when(userRepository.findWithListResponseAssociationsByIdIn(any())).thenReturn(List.of(listUser));

        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);

        assertNotNull(response);
        verify(userRepository).getUsersnative(any(), any(), any(), any(), any(), any(), eq(false), anyBoolean(), any(),
                anyBoolean(), any(), anyBoolean(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    void getUsersByTenants_commonUtil() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);
        assertNotNull(response);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants never fetches Shasthya Shebikas, branches, or villages for the list, even when SK users are present")
    void getUsersByTenants_doesNotFetchShasthyaShebikasForListResponse() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setIsSiteUsers(Constants.BOOLEAN_TRUE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_TRUE);
        Map<String, List<RoleResponseDTO>> roleGroup = Map.of(Constants.GROUP_NAME_SPICE, List.of(TestDataProvider.getRoleResponse(Constants.ROLE_REGION_ADMIN),
                TestDataProvider.getRoleResponse(Constants.ROLE_DISTRICT_ADMIN),
                TestDataProvider.getRoleResponse(Constants.ROLE_CHIEFDOM_ADMIN)));
        Map<Long, List<Long>> tenantMap = Map.of(1l, List.of(2l, 3l));

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> userMap = objectMapper.convertValue(TestDataProvider.getUser(), Map.class);
        userMap.put(Constants.SUITE_ACCESS, "value");
        userMap.put(Constants.ROLE_REDIS_KEY, "role");
        Page<Map<String, Object>> users = new PageImpl<>(List.of(userMap));
        when(roleService.getRoleGroups(request)).thenReturn(roleGroup);
        when(organizationUtil.getParentChildTenantMap()).thenReturn(tenantMap);
        when(geoScopeService.isGeoScopedWithNoAccess()).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(userRepository.getUsersnative(any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(users);

        User skUser = TestDataProvider.getUser();
        Role skRole = new Role();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        skUser.setRoles(Set.of(skRole));
        when(userRepository.findWithListResponseAssociationsByIdIn(any())).thenReturn(List.of(skUser));

        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);

        assertNotNull(response);
        verify(adminApiInterface, never()).getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList());
        verify(userBranchRepository, never()).findByUserIdInAndIsDeletedFalseAndIsActiveTrue(any());
        verify(villageRepository, never()).findActiveVillagesByUserIds(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants applies chiefdom scope for AM on COMMUNITY app instead of getAllUsers")
    void getUsersByTenants_communityApp_geoScopedAreaManager_usesChiefdomScope() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockIsCommunityApp(true);
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        GeoScope amScope = GeoScope.chiefdomScoped(List.of(99L), List.of(10L));
        when(geoScopeService.resolveForCurrentUser()).thenReturn(amScope);
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(geoScopeService.isUserInScope(anyLong())).thenReturn(true);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setAppTypes(List.of(Constants.APP_TYPE_COMMUNITY));
        request.setCountryId(1L);
        request.setSearchTerm("am");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_TRUE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(List.of(TestConstants.ONE));

        Map<String, List<RoleResponseDTO>> roleGroup = Map.of(Constants.GROUP_NAME_SPICE,
                List.of(TestDataProvider.getRoleResponse(Constants.ROLE_REGION_ADMIN)));
        when(roleService.getRoleGroups(request)).thenReturn(roleGroup);
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));
        when(roleService.getAllRoles()).thenReturn(List.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());

        ArgumentCaptor<Long[]> tenantCaptor = ArgumentCaptor.forClass(Long[].class);
        Page<Map<String, Object>> users = new PageImpl<>(List.of());
        when(userRepository.getUsersnativeWithChiefdomAndFacilityScope(tenantCaptor.capture(), any(), any(), any(),
                any(), any(), anyBoolean(), anyBoolean(), eq(List.of(99L)), eq(List.of(TestConstants.ONE)), any(),
                anyBoolean(), any(), anyBoolean(), any())).thenReturn(users);

        userService.getUsersByTenants(request);

        verify(userRepository, never()).getAllUsersNative(any(), any(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any());
        verify(userRepository, never()).getAllUsersNativeWithDistrictScope(any(), any(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any(), any());
        verify(userRepository).getUsersnativeWithChiefdomAndFacilityScope(any(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), eq(List.of(99L)), eq(List.of(TestConstants.ONE)), any(), anyBoolean(),
                any(), anyBoolean(), any());
        // the org tenant filter is still dropped - the facility selection now rides the facility filter
        assertNull(tenantCaptor.getValue());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants geo-scoped native list includes email but no longer populates villages")
    void getUsersByTenants_geoScoped_includesEmailAndVillages() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        GeoScope amScope = GeoScope.chiefdomScoped(List.of(99L), List.of(10L));
        when(geoScopeService.resolveForCurrentUser()).thenReturn(amScope);
        doNothing().when(geoScopeService).applyUserListScope(any());

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(null);
        request.setTenantId(null);
        request.setCountryId(1L);
        request.setSearchTerm("sk");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_TRUE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);

        Role skRole = new Role();
        skRole.setId(35L);
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Set.of(skRole));
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Collections.emptyMap());

        Map<String, Object> userRow = new HashMap<>();
        userRow.put(Constants.ID, 87L);
        userRow.put(Constants.PARAM_FIRST_NAME, "Iwa");
        userRow.put(Constants.PARAM_LAST_NAME, "SK");
        userRow.put(Constants.USERNAME, "ncdsk_up");
        userRow.put(Constants.EMAIL, "ncdsk_up@spice.com");
        userRow.put(Constants.PARAM_PHONE_NUMBER, "01110000384");
        userRow.put(Constants.COUNTRY_CODE, "880");
        userRow.put(Constants.FHIR_ID, "201675");
        userRow.put(Constants.ROLE_REDIS_KEY, Constants.ROLE_SHASTIYA_KORMI);
        userRow.put(Constants.IS_ACTIVE, true);
        userRow.put("isDeleted", false);
        userRow.put(Constants.INSIGHT_USER_ORGANIZATIONS, "[]");
        userRow.put(Constants.REPORT_ORGANIZATIONS, "[]");

        User loadedUser = new User();
        loadedUser.setId(87L);
        loadedUser.setFirstName("Iwa");
        loadedUser.setLastName("SK");
        loadedUser.setUsername("ncdsk_up");
        loadedUser.setEmail("ncdsk_up@spice.com");
        loadedUser.setRoles(Set.of(skRole));

        when(userRepository.getUsersnativeWithChiefdomScope(any(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), eq(List.of(99L)), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of(userRow)));
        when(userRepository.findWithListResponseAssociationsByIdIn(List.of(87L))).thenReturn(List.of(loadedUser));

        when(modelMapper.map(anyList(), any())).thenAnswer(invocation -> {
            List<User> sourceUsers = invocation.getArgument(0);
            return sourceUsers.stream().map(sourceUser -> {
                UserResponseDTO dto = new UserResponseDTO();
                dto.setId(sourceUser.getId());
                dto.setFirstName(sourceUser.getFirstName());
                dto.setLastName(sourceUser.getLastName());
                dto.setUsername(sourceUser.getUsername());
                dto.setEmail(sourceUser.getEmail());
                return dto;
            }).toList();
        });

        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);

        assertNotNull(response.getData());
        assertEquals(1, response.getData().size());
        UserResponseDTO row = response.getData().get(0);
        assertEquals("ncdsk_up@spice.com", row.getEmail());
        assertTrue(row.getVillages() == null || row.getVillages().isEmpty());
        verify(villageRepository, never()).findActiveVillagesByUserIds(any());
        verify(userRepository).findWithListResponseAssociationsByIdIn(List.of(87L));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants geo-scoped list hydrates full user entities for response mapping")
    void getUsersByTenants_geoScoped_usesFullUserEntitiesForResponseMapping() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        GeoScope amScope = GeoScope.chiefdomScoped(List.of(99L), List.of(10L));
        when(geoScopeService.resolveForCurrentUser()).thenReturn(amScope);
        doNothing().when(geoScopeService).applyUserListScope(any());

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(null);
        request.setTenantId(null);
        request.setCountryId(1L);
        request.setSearchTerm("admin");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_FALSE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Collections.emptyMap());

        Map<String, Object> userRow = Map.of(Constants.ID, 42L);
        when(userRepository.getUsersnativeWithChiefdomScope(any(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), eq(List.of(99L)), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of(userRow)));

        Country country = new Country("Bangladesh");
        country.setId(1L);
        country.setDisplayValues(Map.of("district", Map.of("s", "District")));

        Timezone timezone = new Timezone();
        timezone.setId(3L);
        timezone.setOffset("+06:00");
        timezone.setDescription("Asia/Dhaka");

        Organization organization = new Organization();
        organization.setId(10L);
        organization.setName("Test District");
        organization.setFormName(Constants.FORM_NAME_DISTRICT);

        User loadedUser = new User();
        loadedUser.setId(42L);
        loadedUser.setCountry(country);
        loadedUser.setTimezone(timezone);
        loadedUser.setOrganizations(Set.of(organization));

        when(userRepository.findWithListResponseAssociationsByIdIn(List.of(42L))).thenReturn(List.of(loadedUser));
        when(userBranchRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(any())).thenReturn(Collections.emptyList());
        when(userDistrictRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(any())).thenReturn(Collections.emptyList());
        when(userChiefdomRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(any())).thenReturn(Collections.emptyList());
        when(villageRepository.findActiveVillagesByUserIds(any())).thenReturn(Collections.emptyList());

        when(modelMapper.map(anyList(), any())).thenAnswer(invocation -> {
            List<User> sourceUsers = invocation.getArgument(0);
            return sourceUsers.stream().map(sourceUser -> {
                UserResponseDTO dto = new UserResponseDTO();
                dto.setId(sourceUser.getId());
                dto.setCountry(sourceUser.getCountry());
                dto.setTimezone(sourceUser.getTimezone());
                dto.setOrganizations(sourceUser.getOrganizations());
                return dto;
            }).toList();
        });

        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);

        assertNotNull(response.getData());
        assertEquals(1, response.getData().size());
        UserResponseDTO row = response.getData().get(0);
        assertNotNull(row.getCountry());
        assertNotNull(row.getCountry().getDisplayValues());
        assertEquals("District", ((Map<?, ?>) row.getCountry().getDisplayValues().get("district")).get("s"));
        assertNotNull(row.getTimezone());
        assertEquals(3L, row.getTimezone().getId());
        assertEquals("+06:00", row.getTimezone().getOffset());
        assertNotNull(row.getOrganizations());
        assertEquals(1, row.getOrganizations().size());
        verify(userRepository).findWithListResponseAssociationsByIdIn(List.of(42L));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants geo-scoped AM site list includes lower-level roles but not DM or hierarchy admins")
    void getUsersByTenants_geoScopedAreaManager_includesAmExcludesHierarchyAdmins() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        GeoScope amScope = GeoScope.chiefdomScoped(List.of(99L), List.of(10L));
        when(geoScopeService.resolveForCurrentUser()).thenReturn(amScope);
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(geoScopeService.isUserInScope(anyLong())).thenReturn(true);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(1L);
        request.setSearchTerm("user");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_TRUE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setRoleNames(Collections.emptyList());

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));
        when(roleService.getAllRoles()).thenReturn(List.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());

        ArgumentCaptor<String[]> rolesCaptor = ArgumentCaptor.forClass(String[].class);
        ArgumentCaptor<String[]> notInRolesCaptor = ArgumentCaptor.forClass(String[].class);
        when(userRepository.getUsersnativeWithChiefdomAndFacilityScope(any(), any(), any(), rolesCaptor.capture(),
                notInRolesCaptor.capture(), any(), anyBoolean(), anyBoolean(), eq(List.of(99L)), any(), any(),
                anyBoolean(), any(), anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        assertTrue(Arrays.asList(rolesCaptor.getValue()).contains(Constants.ROLE_AREA_MANAGER));
        assertTrue(Arrays.asList(rolesCaptor.getValue()).contains(Constants.ROLE_SHASTIYA_KORMI));
        assertTrue(Arrays.asList(rolesCaptor.getValue()).contains(Constants.ROLE_HE));
        assertFalse(Arrays.asList(rolesCaptor.getValue()).contains(Constants.ROLE_DIVISIONAL_MANAGER));
        assertFalse(Arrays.asList(rolesCaptor.getValue()).contains(MultiDistrictAdminUserPolicy.ROLE_MULTI_DISTRICT_ADMIN));
        assertTrue(Arrays.asList(notInRolesCaptor.getValue()).contains(Constants.ROLE_REGION_ADMIN));
        assertTrue(Arrays.asList(notInRolesCaptor.getValue()).contains(Constants.ROLE_DIVISIONAL_MANAGER));
        assertFalse(Arrays.asList(notInRolesCaptor.getValue()).contains(Constants.ROLE_AREA_MANAGER));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants geo-scoped HO site list includes DM so username search finds divisional managers without role filter")
    void getUsersByTenants_geoScopedHeadOffice_includesDivisionalManagerForSiteList() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);
        // UHIS-3593: the DM-inclusion rule now asks "is this caller specifically HO" directly
        // (see UserServiceImpl.isHeadOffice) instead of reading it off the geo-scope type.
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_HO))).thenReturn(true);

        GeoScope hoScope = GeoScope.districtScoped(List.of(10L));
        when(geoScopeService.resolveForCurrentUser()).thenReturn(hoScope);
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(geoScopeService.isUserInScope(anyLong())).thenReturn(true);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(1L);
        request.setSearchTerm("dmuser");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_TRUE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setRoleNames(Collections.emptyList());

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));
        when(roleService.getAllRoles()).thenReturn(List.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());

        ArgumentCaptor<String[]> rolesCaptor = ArgumentCaptor.forClass(String[].class);
        ArgumentCaptor<Boolean> includeLoggedInUserCaptor = ArgumentCaptor.forClass(Boolean.class);
        when(userRepository.getUsersnativeWithDistrictAndFacilityScope(any(), any(), any(), rolesCaptor.capture(),
                any(), any(), anyBoolean(), anyBoolean(), eq(List.of(10L)), any(), any(), anyBoolean(), any(),
                includeLoggedInUserCaptor.capture(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        assertTrue(Arrays.asList(rolesCaptor.getValue()).contains(Constants.ROLE_DIVISIONAL_MANAGER));
        assertTrue(Arrays.asList(rolesCaptor.getValue()).contains(Constants.ROLE_AREA_MANAGER));
        // UHIS-4047: HO creates DSOs, so the unfiltered list must find them too.
        assertTrue(Arrays.asList(rolesCaptor.getValue()).contains(MultiDistrictAdminUserPolicy.ROLE_MULTI_DISTRICT_ADMIN));
        // No role filter picked: the caller's own row is still listed.
        assertTrue(includeLoggedInUserCaptor.getValue());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants HO with a role filter lists only that role and not the caller's own row (UHIS-4047)")
    void getUsersByTenants_geoScopedHeadOffice_roleFilter_excludesLoggedInUser() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_HO))).thenReturn(true);

        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.districtScoped(List.of(10L)));
        doNothing().when(geoScopeService).applyUserListScope(any());

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(1L);
        request.setSearchTerm("");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_TRUE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(Collections.emptyList());
        request.setRoleNames(List.of(MultiDistrictAdminUserPolicy.ROLE_MULTI_DISTRICT_ADMIN));

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());

        ArgumentCaptor<String[]> rolesCaptor = ArgumentCaptor.forClass(String[].class);
        ArgumentCaptor<Boolean> includeLoggedInUserCaptor = ArgumentCaptor.forClass(Boolean.class);
        when(userRepository.getUsersnativeWithDistrictScope(any(), any(), any(), rolesCaptor.capture(),
                any(), any(), anyBoolean(), anyBoolean(), eq(List.of(10L)), any(), anyBoolean(), any(),
                includeLoggedInUserCaptor.capture(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        assertEquals(List.of(MultiDistrictAdminUserPolicy.ROLE_MULTI_DISTRICT_ADMIN),
                Arrays.asList(rolesCaptor.getValue()));
        assertFalse(includeLoggedInUserCaptor.getValue());
        TestDataProvider.cleanUp();
    }

    private SearchRequestDTO multiDistrictAdminSiteListRequest(List<String> roleNames) {
        TestDataProvider.mockValidSearchData(true);
        GeoScope dsoScope = GeoScope.districtScoped(List.of(10L));
        when(geoScopeService.resolveForCurrentUser()).thenReturn(dsoScope);
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        MultiDistrictAdminUserPolicy realPolicy = new MultiDistrictAdminUserPolicy(null, null);
        when(multiDistrictAdminUserPolicy.visibleRoleNames(any()))
                .thenAnswer(invocation -> realPolicy.visibleRoleNames(invocation.getArgument(0)));
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(1L);
        request.setSearchTerm("user");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_TRUE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setRoleNames(roleNames);
        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        return request;
    }

    @Test
    @DisplayName("getUsersByTenants for a DSO: only assignable roles, DMs included, HO and other DSOs excluded (UHIS-3796)")
    void getUsersByTenants_multiDistrictAdmin_siteList_showsOnlyRolesItMayManage() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = multiDistrictAdminSiteListRequest(Collections.emptyList());
        when(multiDistrictAdminUserPolicy.hiddenRoleNames())
                .thenReturn(List.of(Constants.ROLE_HO, MultiDistrictAdminUserPolicy.ROLE_MULTI_DISTRICT_ADMIN));
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        ArgumentCaptor<String[]> rolesCaptor = ArgumentCaptor.forClass(String[].class);
        ArgumentCaptor<String[]> notInRolesCaptor = ArgumentCaptor.forClass(String[].class);
        when(userRepository.getUsersnativeWithDistrictAndFacilityScope(any(), any(), any(), rolesCaptor.capture(),
                notInRolesCaptor.capture(), any(), anyBoolean(), anyBoolean(), eq(List.of(10L)), any(), any(),
                anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        List<String> roles = Arrays.asList(rolesCaptor.getValue());
        assertTrue(roles.contains(Constants.ROLE_DIVISIONAL_MANAGER));
        assertTrue(roles.contains(Constants.ROLE_AREA_MANAGER));
        assertTrue(roles.contains(Constants.ROLE_SHASTIYA_KORMI));
        assertTrue(MultiDistrictAdminUserPolicy.ASSIGNABLE_ROLE_NAMES.containsAll(roles));
        List<String> notInRoles = Arrays.asList(notInRolesCaptor.getValue());
        assertTrue(notInRoles.contains(Constants.ROLE_HO));
        assertTrue(notInRoles.contains(MultiDistrictAdminUserPolicy.ROLE_MULTI_DISTRICT_ADMIN));
        assertTrue(notInRoles.contains(Constants.ROLE_REGION_ADMIN));
        verify(userRepository, never()).existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                TestConstants.ONE, Constants.ROLE_HO);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants for a DSO filtering only by roles it may not manage returns nothing (UHIS-3796)")
    void getUsersByTenants_multiDistrictAdmin_filterOnlyByHiddenRoles_returnsEmpty() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = multiDistrictAdminSiteListRequest(List.of(Constants.ROLE_HO));

        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);

        assertEquals(Long.valueOf(0L), response.getTotalCount());
        assertTrue(response.getData().isEmpty());
        verify(userRepository, never()).getUsersnativeWithDistrictAndFacilityScope(any(), any(), any(), any(), any(),
                any(), anyBoolean(), anyBoolean(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("changeSiteUserPassword: a DSO cannot change the password of a user it may not manage (UHIS-3796)")
    void changeSiteUserPassword_multiDistrictAdmin_targetRefused_passwordUnchanged() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setUserId(7L);
        request.setNewPassword("TestPassword");
        ForbiddenException refusal = new ForbiddenException(1001);
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        doThrow(refusal).when(geoScopeService).assertUserAccessible(7L);

        assertThrows(ForbiddenException.class, () -> userService.changeSiteUserPassword(request));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("changeSiteUserPassword: other callers get no new target check (UHIS-3796)")
    void changeSiteUserPassword_otherCaller_noTargetCheck() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setUserId(7L);
        request.setNewPassword("TestPassword");

        assertThrows(DataNotFoundException.class, () -> userService.changeSiteUserPassword(request));

        verify(geoScopeService, never()).assertUserAccessible(any());
    }

    @Test
    @DisplayName("unlockUser: a DSO cannot unlock a user it may not manage (UHIS-3796)")
    void unlockUser_multiDistrictAdmin_targetRefused_userUnchanged() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setId(7L);
        ForbiddenException refusal = new ForbiddenException(1001);
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        doThrow(refusal).when(geoScopeService).assertUserAccessible(7L);

        assertThrows(ForbiddenException.class, () -> userService.unlockUser(request));

        verify(userRepository, never()).findByIdAndIsDeletedFalseAndIsActiveTrue(7L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("getUsersByTenants geo-scoped HO admin list forwards email searchTerm to district-scoped native query")
    void getUsersByTenants_geoScopedHeadOffice_forwardsEmailSearchTerm() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        GeoScope hoScope = GeoScope.districtScoped(List.of(10L));
        when(geoScopeService.resolveForCurrentUser()).thenReturn(hoScope);
        doNothing().when(geoScopeService).applyUserListScope(any());

        RoleDTO hoRole = new RoleDTO();
        hoRole.setName(Constants.ROLE_HO);
        hoRole.setLevel(HO_ROLE_LEVEL);
        hoRole.setSuiteAccessName(Constants.CLIENT_ADMIN);
        when(roleService.getLoggedUserDefaultAdminRole()).thenReturn(hoRole);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(1L);
        request.setSearchTerm("user@example.com");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_FALSE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setRoleNames(Collections.emptyList());

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());

        ArgumentCaptor<String> searchTermCaptor = ArgumentCaptor.forClass(String.class);
        when(userRepository.getUsersnativeWithDistrictAndFacilityScope(any(), searchTermCaptor.capture(), any(),
                any(), any(), any(), anyBoolean(), anyBoolean(), eq(List.of(10L)), any(), any(), anyBoolean(), any(),
                anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        assertEquals("user@example.com", searchTermCaptor.getValue());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants geo-scoped DM site list includes AM and lower roles but excludes hierarchy admins and peer DMs")
    void getUsersByTenants_geoScopedDivisionalManager_includesAmAndDmExcludesHierarchyAdmins() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        GeoScope dmScope = GeoScope.districtScoped(List.of(10L));
        when(geoScopeService.resolveForCurrentUser()).thenReturn(dmScope);
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(geoScopeService.isUserInScope(anyLong())).thenReturn(true);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(1L);
        request.setSearchTerm("user");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_TRUE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setRoleNames(Collections.emptyList());

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));
        when(roleService.getAllRoles()).thenReturn(List.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());

        ArgumentCaptor<String[]> rolesCaptor = ArgumentCaptor.forClass(String[].class);
        ArgumentCaptor<String[]> notInRolesCaptor = ArgumentCaptor.forClass(String[].class);
        when(userRepository.getUsersnativeWithDistrictAndFacilityScope(any(), any(), any(), rolesCaptor.capture(),
                notInRolesCaptor.capture(), any(), anyBoolean(), anyBoolean(), eq(List.of(10L)), any(), any(),
                anyBoolean(), any(), anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        assertTrue(Arrays.asList(rolesCaptor.getValue()).contains(Constants.ROLE_AREA_MANAGER));
        assertFalse(Arrays.asList(rolesCaptor.getValue()).contains(Constants.ROLE_DIVISIONAL_MANAGER));
        assertTrue(Arrays.asList(rolesCaptor.getValue()).contains(Constants.ROLE_HE));
        assertTrue(Arrays.asList(notInRolesCaptor.getValue()).contains(Constants.ROLE_REGION_ADMIN));
        assertFalse(Arrays.asList(notInRolesCaptor.getValue()).contains(Constants.ROLE_AREA_MANAGER));
        assertFalse(Arrays.asList(notInRolesCaptor.getValue()).contains(Constants.ROLE_DIVISIONAL_MANAGER));
        TestDataProvider.cleanUp();
    }

    private static final long HO_ROLE_LEVEL = 10L;
    private static final long DM_ROLE_LEVEL = 12L;
    private static final long AM_ROLE_LEVEL = 15L;

    @Test
    @DisplayName("getUsersByTenants HO admin list passes role-level SQL visibility parameters")
    void getUsersByTenants_headOffice_passesRoleLevelVisibilitySqlParams() {
        assertHierarchyRoleLevelVisibilitySqlParams(
                Constants.ROLE_HO,
                HO_ROLE_LEVEL,
                GeoScope.districtScoped(List.of(10L)),
                false);
    }

    @Test
    @DisplayName("getUsersByTenants DM admin list passes role-level SQL visibility parameters")
    void getUsersByTenants_divisionalManager_passesRoleLevelVisibilitySqlParams() {
        assertHierarchyRoleLevelVisibilitySqlParams(
                Constants.ROLE_DIVISIONAL_MANAGER,
                DM_ROLE_LEVEL,
                GeoScope.districtScoped(List.of(10L)),
                false);
    }

    @Test
    @DisplayName("getUsersByTenants AM admin list passes role-level SQL visibility parameters")
    void getUsersByTenants_areaManager_passesRoleLevelVisibilitySqlParams() {
        assertHierarchyRoleLevelVisibilitySqlParams(
                Constants.ROLE_AREA_MANAGER,
                AM_ROLE_LEVEL,
                GeoScope.chiefdomScoped(List.of(99L), List.of(10L)),
                true);
    }

    @Test
    @DisplayName("getUsersByTenants non-hierarchy admin caller disables role-level SQL visibility filter")
    void getUsersByTenants_superAdmin_disablesRoleLevelVisibilityFilter() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        doNothing().when(geoScopeService).applyUserListScope(any());

        RoleDTO superAdminRole = new RoleDTO();
        superAdminRole.setName(Constants.ROLE_SUPER_ADMIN);
        superAdminRole.setLevel(1L);
        superAdminRole.setSuiteAccessName(Constants.CLIENT_ADMIN);
        when(roleService.getLoggedUserDefaultAdminRole()).thenReturn(superAdminRole);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(1L);
        request.setSearchTerm("admin");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_FALSE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setRoleNames(Collections.emptyList());

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));

        ArgumentCaptor<Long> loggedInUserIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Boolean> applyFilterCaptor = ArgumentCaptor.forClass(Boolean.class);
        ArgumentCaptor<Long> viewerLevelCaptor = ArgumentCaptor.forClass(Long.class);
        when(userRepository.getUsersnative(any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(),
                loggedInUserIdCaptor.capture(), applyFilterCaptor.capture(), viewerLevelCaptor.capture(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        assertEquals(TestConstants.ONE, loggedInUserIdCaptor.getValue());
        assertFalse(applyFilterCaptor.getValue());
        assertNull(viewerLevelCaptor.getValue());
        verify(userRepository).getUsersnative(any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(),
                eq(TestConstants.ONE), eq(false), isNull(), anyBoolean(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants super-admin list passes role-level SQL visibility parameters")
    void getUsersByTenants_superAdminList_passesRoleLevelVisibilitySqlParams() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        doNothing().when(geoScopeService).applyUserListScope(any());

        Organization organization = TestDataProvider.getOrganization();
        when(organizationService.getOrganization(TestConstants.ONE)).thenReturn(organization);

        RoleDTO hoRole = new RoleDTO();
        hoRole.setName(Constants.ROLE_HO);
        hoRole.setLevel(HO_ROLE_LEVEL);
        hoRole.setSuiteAccessName(Constants.CLIENT_ADMIN);
        hoRole.setHierarchyVisibilityScoped(true);
        when(roleService.getLoggedUserDefaultAdminRole()).thenReturn(hoRole);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(organization.getFormDataId());
        request.setSearchTerm("admin");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_FALSE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantId(TestConstants.ONE);
        request.setRoleNames(Collections.emptyList());

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(
                Constants.GROUP_NAME_SPICE, List.of(TestDataProvider.getRoleResponse(Constants.ROLE_SUPER_ADMIN))));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));

        ArgumentCaptor<UsersWithSuperAdminsNativeQueryParams> queryCaptor =
                ArgumentCaptor.forClass(UsersWithSuperAdminsNativeQueryParams.class);
        when(userRepository.getUsersWithSuperAdminsNative(queryCaptor.capture(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        UsersWithSuperAdminsNativeQueryParams captured = queryCaptor.getValue();
        assertEquals(TestConstants.ONE, captured.loggedInUserId());
        assertTrue(captured.applyRoleLevelFilter());
        assertEquals(Long.valueOf(HO_ROLE_LEVEL), captured.viewerRoleLevel());
        assertTrue(captured.includeLoggedInUser());
        verify(userRepository).getUsersWithSuperAdminsNative(any(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants super-admin list applies the requested district scope instead of returning everything")
    void getUsersByTenants_superAdminList_appliesDistrictScope() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        doNothing().when(geoScopeService).applyUserListScope(any());

        Organization organization = TestDataProvider.getOrganization();
        when(organizationService.getOrganization(TestConstants.ONE)).thenReturn(organization);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(organization.getFormDataId());
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_FALSE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantId(TestConstants.ONE);
        request.setRoleNames(Collections.emptyList());
        request.setDistrictIds(List.of(5L));

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(
                Constants.GROUP_NAME_SPICE, List.of(TestDataProvider.getRoleResponse(Constants.ROLE_SUPER_ADMIN))));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));
        when(userRepository.getUsersWithSuperAdminsNativeWithDistrictScope(any(), eq(List.of(5L)), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        verify(userRepository).getUsersWithSuperAdminsNativeWithDistrictScope(any(), eq(List.of(5L)), any());
        verify(userRepository, never()).getUsersWithSuperAdminsNative(any(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants disables role-level filter when default admin role is unavailable")
    void getUsersByTenants_noDefaultAdminRole_disablesRoleLevelVisibilityFilter() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        doNothing().when(geoScopeService).applyUserListScope(any());
        doThrow(new DataNotFoundException(2025)).when(roleService).getLoggedUserDefaultAdminRole();

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(1L);
        request.setSearchTerm("admin");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_FALSE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(List.of(TestConstants.ONE));
        request.setRoleNames(Collections.emptyList());

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(TestConstants.ONE, List.of(2L)));

        ArgumentCaptor<Long> loggedInUserIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Boolean> applyFilterCaptor = ArgumentCaptor.forClass(Boolean.class);
        ArgumentCaptor<Long> viewerLevelCaptor = ArgumentCaptor.forClass(Long.class);
        when(userRepository.getUsersnative(any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(),
                loggedInUserIdCaptor.capture(), applyFilterCaptor.capture(), viewerLevelCaptor.capture(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(request);

        assertEquals(TestConstants.ONE, loggedInUserIdCaptor.getValue());
        assertFalse(applyFilterCaptor.getValue());
        assertNull(viewerLevelCaptor.getValue());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUsersByTenants includes districts/chiefdoms for PO users")
    void getUsersByTenants_enrichesGeoForProgramOrganizer() {
        TestDataProvider.mockCallerUserContext();
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());

        SearchRequestDTO request = new SearchRequestDTO();
        request.setSearchTerm("po");
        request.setSkip(0);
        request.setLimit(10);
        request.setCountryId(1L);
        request.setIncludesDisabled(false);
        request.setAppTypes(List.of(Constants.APP_TYPE_COMMUNITY));
        request.setTenantIds(List.of(2L));

        Role poRole = new Role();
        poRole.setId(38L);
        poRole.setName(Constants.ROLE_PROGRAM_ORGANIZER);
        poRole.setSuiteAccessName(Constants.CLIENT_SPICE_MOBILE);

        Village village1 = new Village();
        village1.setId(62L);
        village1.setDistrictId(1L);
        village1.setChiefdomId(3L);
        village1.setCountryId(1L);
        Village village2 = new Village();
        village2.setId(63L);
        village2.setDistrictId(1L);
        village2.setChiefdomId(3L);
        village2.setCountryId(1L);

        User poUser = new User();
        poUser.setId(500L);
        poUser.setFirstName("PO");
        poUser.setRoles(Set.of(poRole));
        poUser.setVillages(List.of(village1, village2));

        Map<String, Object> poUserRow = new HashMap<>();
        poUserRow.put(Constants.ID, 500L);
        when(userRepository.getAllUsersNative(any(), any(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of(poUserRow)));
        when(userRepository.findWithListResponseAssociationsByIdIn(List.of(500L))).thenReturn(List.of(poUser));
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenAnswer(invocation -> {
            List<User> inputUsers = invocation.getArgument(0);
            return inputUsers.stream().map(u -> {
                UserResponseDTO dto = new UserResponseDTO();
                dto.setId(u.getId());
                return dto;
            }).toList();
        });
        when(villageRepository.findActiveVillagesByUserIds(any())).thenReturn(List.of(
                Map.of("userid", 500L, "id", 62L, "districtid", 1L, "chiefdomid", 3L),
                Map.of("userid", 500L, "id", 63L, "districtid", 1L, "chiefdomid", 3L)));

        District district = new District();
        district.setId(1L);
        district.setName("LALMONIRHAT");
        district.setCode("52");
        district.setCountryId(1L);
        district.setTenantId(4L);
        when(districtRepository.findAllById(any())).thenReturn(List.of(district));

        Chiefdom chiefdom = new Chiefdom();
        chiefdom.setId(3L);
        chiefdom.setName("HATIBANDHA");
        chiefdom.setDistrictId(1L);
        chiefdom.setCountryId(1L);
        chiefdom.setTenantId(6L);
        when(chiefdomRepository.findAllById(any())).thenReturn(List.of(chiefdom));
        doAnswer(invocation -> {
            UserResponseDTO target = invocation.getArgument(0);
            DistrictSummaryDTO districtSummary = new DistrictSummaryDTO(1L, "LALMONIRHAT", "52", 4L, 1L);
            ChiefdomSummaryDTO chiefdomSummary = new ChiefdomSummaryDTO(3L, "HATIBANDHA", null, 6L, 1L, 1L);
            chiefdomSummary.setDistrictName("LALMONIRHAT");
            target.setDistricts(List.of(districtSummary));
            target.setChiefdoms(List.of(chiefdomSummary));
            return null;
        }).when(geoEnrichmentUtil).enrichFromVillages(any(UserResponseDTO.class));

        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);

        assertNotNull(response);
        assertNotNull(response.getData());
        assertEquals(1, response.getData().size());
        UserResponseDTO row = response.getData().get(0);
        assertNotNull(row.getDistricts());
        assertEquals(1, row.getDistricts().size());
        assertEquals(1L, row.getDistricts().get(0).getId().longValue());
        assertNotNull(row.getChiefdoms());
        assertEquals(1, row.getChiefdoms().size());
        assertEquals(3L, row.getChiefdoms().get(0).getId().longValue());
        assertEquals("LALMONIRHAT", row.getChiefdoms().get(0).getDistrictName());
    }

    @Test
    @DisplayName("getUsersByTenants includes districts/chiefdoms for FO users")
    void getUsersByTenants_enrichesGeoForFieldOrganizer() {
        TestDataProvider.mockCallerUserContext();
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());

        SearchRequestDTO request = new SearchRequestDTO();
        request.setSearchTerm("fo");
        request.setSkip(0);
        request.setLimit(10);
        request.setCountryId(1L);
        request.setIncludesDisabled(false);
        request.setAppTypes(List.of(Constants.APP_TYPE_COMMUNITY));
        request.setTenantIds(List.of(2L));

        Role foRole = new Role();
        foRole.setId(39L);
        foRole.setName(Constants.ROLE_FIELD_ORGANIZER);
        foRole.setSuiteAccessName(Constants.CLIENT_SPICE_MOBILE);

        Village village1 = new Village();
        village1.setId(72L);
        village1.setDistrictId(1L);
        village1.setChiefdomId(3L);
        village1.setCountryId(1L);
        Village village2 = new Village();
        village2.setId(73L);
        village2.setDistrictId(2L);
        village2.setChiefdomId(4L);
        village2.setCountryId(1L);

        User foUser = new User();
        foUser.setId(700L);
        foUser.setFirstName("FO");
        foUser.setRoles(Set.of(foRole));
        foUser.setVillages(List.of(village1, village2));

        Map<String, Object> foUserRow = new HashMap<>();
        foUserRow.put(Constants.ID, 700L);
        when(userRepository.getAllUsersNative(any(), any(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of(foUserRow)));
        when(userRepository.findWithListResponseAssociationsByIdIn(List.of(700L))).thenReturn(List.of(foUser));
        when(modelMapper.map(anyList(), any(java.lang.reflect.Type.class))).thenAnswer(invocation -> {
            List<User> inputUsers = invocation.getArgument(0);
            return inputUsers.stream().map(u -> {
                UserResponseDTO dto = new UserResponseDTO();
                dto.setId(u.getId());
                return dto;
            }).toList();
        });
        when(villageRepository.findActiveVillagesByUserIds(any())).thenReturn(List.of(
                Map.of("userid", 700L, "id", 72L, "districtid", 1L, "chiefdomid", 3L),
                Map.of("userid", 700L, "id", 73L, "districtid", 2L, "chiefdomid", 4L)));

        doAnswer(invocation -> {
            UserResponseDTO target = invocation.getArgument(0);
            DistrictSummaryDTO district1 = new DistrictSummaryDTO(1L, "LALMONIRHAT", "52", 4L, 1L);
            DistrictSummaryDTO district2 = new DistrictSummaryDTO(2L, "KURIGRAM", "49", 5L, 1L);
            ChiefdomSummaryDTO chiefdom1 = new ChiefdomSummaryDTO(3L, "HATIBANDHA", null, 6L, 1L, 1L);
            chiefdom1.setDistrictName("LALMONIRHAT");
            ChiefdomSummaryDTO chiefdom2 = new ChiefdomSummaryDTO(4L, "NAGESHWARI", null, 7L, 2L, 1L);
            chiefdom2.setDistrictName("KURIGRAM");
            target.setDistricts(List.of(district1, district2));
            target.setChiefdoms(List.of(chiefdom1, chiefdom2));
            return null;
        }).when(geoEnrichmentUtil).enrichFromVillages(any(UserResponseDTO.class));

        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);

        assertNotNull(response);
        assertNotNull(response.getData());
        assertEquals(1, response.getData().size());
        UserResponseDTO row = response.getData().get(0);
        assertNotNull(row.getDistricts());
        assertEquals(2, row.getDistricts().size());
        assertNotNull(row.getChiefdoms());
        assertEquals(2, row.getChiefdoms().size());
    }

    @Test
    @DisplayName("getUsersByTenants numeric searchTerm should search username and phoneNumber")
    void getUsersByTenants_numericSearchTerm_searchesUsernameAndPhone() {
        TestDataProvider.mockCallerUserContext();
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());

        SearchRequestDTO request = new SearchRequestDTO();
        request.setSearchTerm("1111010101");
        request.setSkip(0);
        request.setLimit(10);
        request.setCountryId(1L);
        request.setIncludesDisabled(false);
        request.setAppTypes(List.of(Constants.APP_TYPE_COMMUNITY));
        request.setTenantIds(List.of(2L));

        when(userRepository.getAllUsersNative(any(), any(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);

        assertNotNull(response);
        verify(userRepository).getAllUsersNative(
                any(),
                eq("1111010101"),
                any(),
                any(),
                eq(1111010101L),
                anyBoolean(),
                any(),
                anyBoolean(),
                any());
        verify(userRepository, never()).getAllUsersNativeWithDistrictScope(any(), any(), any(), any(), any(),
                anyBoolean(), any(), anyBoolean(), any(), any());
    }

    private SearchRequestDTO districtAndFacilityFilterRequest(List<Long> districtIds, List<Long> facilityTenantIds) {
        SearchRequestDTO request = districtFilterRequest(districtIds);
        request.setTenantIds(facilityTenantIds);
        return request;
    }

    private SearchRequestDTO districtFilterRequest(List<Long> districtIds) {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setSearchTerm("");
        request.setSkip(0);
        request.setLimit(10);
        request.setCountryId(1L);
        request.setDistrictIds(districtIds);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        return request;
    }

    @Test
    @DisplayName("getUsersByTenants normalises a [null] districtIds payload to no filter before scoping")
    void getUsersByTenants_nullDistrictIdInPayload_normalisedBeforeScoping() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.districtScoped(List.of(10L, 11L)));
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(userRepository.getUsersnativeWithDistrictScope(any(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));
        ArgumentCaptor<SearchRequestDTO> requestCaptor = ArgumentCaptor.forClass(SearchRequestDTO.class);
        List<Long> districtIdsWithNull = new ArrayList<>();
        districtIdsWithNull.add(null);

        userService.getUsersByTenants(districtFilterRequest(districtIdsWithNull));

        verify(geoScopeService).applyUserListScope(requestCaptor.capture());
        assertTrue(requestCaptor.getValue().getDistrictIds().isEmpty());
    }

    @Test
    @DisplayName("getUsersByTenants filters an unrestricted admin list by requested districtIds")
    void getUsersByTenants_unrestricted_filtersByRequestedDistricts() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(userRepository.getUsersnativeWithDistrictScope(any(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(districtFilterRequest(List.of(5L)));

        verify(userRepository).getUsersnativeWithDistrictScope(isNull(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), eq(List.of(5L)), any(), anyBoolean(), any(), anyBoolean(), any());
        verify(userRepository, never()).getUsersnative(any(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("getUsersByTenants narrows a DM list to the requested districts")
    void getUsersByTenants_divisionalManager_filtersByRequestedDistricts() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.districtScoped(List.of(10L, 11L)));
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(userRepository.getUsersnativeWithDistrictScope(any(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(districtFilterRequest(List.of(10L)));

        verify(userRepository).getUsersnativeWithDistrictScope(any(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), eq(List.of(10L)), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("UHIS-3513: getUsersByTenants narrows a DM list to the requested districts AND facilities")
    void getUsersByTenants_divisionalManager_filtersByRequestedDistrictsAndFacilities() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.districtScoped(List.of(10L, 11L)));
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of());
        when(userRepository.getUsersnativeWithDistrictAndFacilityScope(any(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(districtAndFacilityFilterRequest(List.of(10L), List.of(500L)));

        // the org tenant filter stays dropped (it would lose users with no user_organization row);
        // the facility selection is applied through the facility scope filter instead
        verify(userRepository).getUsersnativeWithDistrictAndFacilityScope(isNull(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), eq(List.of(10L)), eq(List.of(500L)), any(), anyBoolean(), any(), anyBoolean(), any());
        verify(userRepository, never()).getUsersnativeWithDistrictScope(any(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("UHIS-3513: getUsersByTenants narrows an AM list to the in-scope chiefdoms AND requested facilities")
    void getUsersByTenants_areaManager_filtersByChiefdomsAndRequestedFacilities() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser())
                .thenReturn(GeoScope.chiefdomScoped(List.of(98L, 99L), List.of(10L, 11L)));
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of());
        Chiefdom inDistrict = new Chiefdom();
        inDistrict.setId(99L);
        inDistrict.setDistrictId(10L);
        Chiefdom otherDistrict = new Chiefdom();
        otherDistrict.setId(98L);
        otherDistrict.setDistrictId(11L);
        when(chiefdomRepository.findByIdInAndIsDeletedFalse(List.of(98L, 99L)))
                .thenReturn(List.of(otherDistrict, inDistrict));
        when(userRepository.getUsersnativeWithChiefdomAndFacilityScope(any(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(districtAndFacilityFilterRequest(List.of(10L), List.of(500L)));

        verify(userRepository).getUsersnativeWithChiefdomAndFacilityScope(isNull(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), eq(List.of(99L)), eq(List.of(500L)), any(), anyBoolean(), any(), anyBoolean(), any());
        verify(userRepository, never()).getUsersnativeWithChiefdomScope(any(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("UHIS-3513: an empty facility selection leaves the geo-scoped list on its plain district query")
    void getUsersByTenants_geoScoped_emptyFacilitySelection_usesPlainDistrictScope() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.districtScoped(List.of(10L, 11L)));
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(userRepository.getUsersnativeWithDistrictScope(any(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(districtAndFacilityFilterRequest(List.of(10L), List.of()));

        verify(userRepository).getUsersnativeWithDistrictScope(isNull(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), eq(List.of(10L)), any(), anyBoolean(), any(), anyBoolean(), any());
        verify(userRepository, never()).getUsersnativeWithDistrictAndFacilityScope(any(), any(), any(), any(), any(),
                any(), anyBoolean(), anyBoolean(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("UHIS-3513: a [null] tenantIds payload reads as no facility filter rather than an empty IN list")
    void getUsersByTenants_geoScoped_nullFacilityIdInPayload_usesPlainDistrictScope() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.districtScoped(List.of(10L, 11L)));
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of());
        when(userRepository.getUsersnativeWithDistrictScope(any(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));
        List<Long> facilityIdsWithNull = new ArrayList<>();
        facilityIdsWithNull.add(null);

        userService.getUsersByTenants(districtAndFacilityFilterRequest(List.of(10L), facilityIdsWithNull));

        verify(userRepository).getUsersnativeWithDistrictScope(isNull(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), eq(List.of(10L)), any(), anyBoolean(), any(), anyBoolean(), any());
        verify(userRepository, never()).getUsersnativeWithDistrictAndFacilityScope(any(), any(), any(), any(), any(),
                any(), anyBoolean(), anyBoolean(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("UHIS-3513: an unrestricted caller keeps the org tenant filter and never takes the facility path")
    void getUsersByTenants_unrestricted_facilitySelection_keepsOrgTenantFilter() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Map.of(500L, List.of(500L)));
        ArgumentCaptor<Long[]> tenantCaptor = ArgumentCaptor.forClass(Long[].class);
        when(userRepository.getUsersnativeWithDistrictScope(tenantCaptor.capture(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(districtAndFacilityFilterRequest(List.of(5L), List.of(500L)));

        assertEquals(List.of(500L), Arrays.asList(tenantCaptor.getValue()));
        verify(userRepository, never()).getUsersnativeWithDistrictAndFacilityScope(any(), any(), any(), any(), any(),
                any(), anyBoolean(), anyBoolean(), any(), any(), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("getUsersByTenants rejects a DM requesting an out-of-scope district")
    void getUsersByTenants_divisionalManager_outOfScopeDistrict_propagatesForbidden() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.districtScoped(List.of(10L, 11L)));
        doThrow(new ForbiddenException()).when(geoScopeService).applyUserListScope(any());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());

        assertThrows(ForbiddenException.class,
                () -> userService.getUsersByTenants(districtFilterRequest(List.of(99L))));
        verify(userRepository, never()).getUsersnativeWithDistrictScope(any(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("getUsersByTenants narrows an AM list to assigned chiefdoms within the requested districts")
    void getUsersByTenants_areaManager_filtersChiefdomsByRequestedDistricts() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser())
                .thenReturn(GeoScope.chiefdomScoped(List.of(98L, 99L), List.of(10L, 11L)));
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        Chiefdom inDistrict = new Chiefdom();
        inDistrict.setId(99L);
        inDistrict.setDistrictId(10L);
        Chiefdom otherDistrict = new Chiefdom();
        otherDistrict.setId(98L);
        otherDistrict.setDistrictId(11L);
        when(chiefdomRepository.findByIdInAndIsDeletedFalse(List.of(98L, 99L))).thenReturn(List.of(otherDistrict, inDistrict));
        when(userRepository.getUsersnativeWithChiefdomScope(any(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));

        userService.getUsersByTenants(districtFilterRequest(List.of(10L)));

        verify(userRepository).getUsersnativeWithChiefdomScope(any(), any(), any(), any(), any(), any(), anyBoolean(),
                anyBoolean(), eq(List.of(99L)), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("getUsersByTenants returns empty, not forbidden, when an AM's district has none of their chiefdoms")
    void getUsersByTenants_areaManager_districtWithNoMatchingChiefdoms_returnsEmpty() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser())
                .thenReturn(GeoScope.chiefdomScoped(List.of(98L), List.of(10L, 11L)));
        doNothing().when(geoScopeService).applyUserListScope(any());
        when(roleService.getRoleGroups(any())).thenReturn(Map.of());
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        Chiefdom otherDistrict = new Chiefdom();
        otherDistrict.setId(98L);
        otherDistrict.setDistrictId(11L);
        when(chiefdomRepository.findByIdInAndIsDeletedFalse(List.of(98L))).thenReturn(List.of(otherDistrict));

        ResponseListDTO<UserResponseDTO> response =
                userService.getUsersByTenants(districtFilterRequest(List.of(10L)));

        assertEquals(Long.valueOf(0L), response.getTotalCount());
        assertTrue(response.getData().isEmpty());
        verify(userRepository, never()).getUsersnativeWithChiefdomScope(any(), any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), any(), any(), anyBoolean(), any(), anyBoolean(), any());
    }

    @Test
    @DisplayName("getUsersByTenants community list filters by requested districtIds via SQL")
    void getUsersByTenants_communityApp_filtersByRequestedDistricts() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        Map<String, Object> userRow = new HashMap<>();
        userRow.put(Constants.ID, 7L);
        when(userRepository.getAllUsersNativeWithDistrictScope(any(), any(), any(), any(), any(), anyBoolean(),
                any(), anyBoolean(), eq(List.of(5L)), any())).thenReturn(new PageImpl<>(List.of(userRow)));
        User loadedUser = new User();
        loadedUser.setId(7L);
        when(userRepository.findWithListResponseAssociationsByIdIn(List.of(7L))).thenReturn(List.of(loadedUser));
        SearchRequestDTO request = districtFilterRequest(List.of(5L));
        request.setAppTypes(List.of(Constants.APP_TYPE_COMMUNITY));

        userService.getUsersByTenants(request);

        verify(userRepository).getAllUsersNativeWithDistrictScope(any(), any(), any(), any(), any(), anyBoolean(),
                any(), anyBoolean(), eq(List.of(5L)), any());
        verify(userRepository, never()).getAllUsersNative(any(), any(), any(), any(), any(), anyBoolean(), any(),
                anyBoolean(), any());
    }

    @Test
    @DisplayName("getUsersByTenants community list returns empty when no users belong to the requested districts")
    void getUsersByTenants_communityApp_noUsersInRequestedDistricts_returnsEmpty() {
        TestDataProvider.mockCallerUserContext();
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.unrestricted());
        when(userRepository.getAllUsersNativeWithDistrictScope(any(), any(), any(), any(), any(), anyBoolean(),
                any(), anyBoolean(), eq(List.of(5L)), any())).thenReturn(new PageImpl<>(List.of()));
        SearchRequestDTO request = districtFilterRequest(List.of(5L));
        request.setAppTypes(List.of(Constants.APP_TYPE_COMMUNITY));

        ResponseListDTO<UserResponseDTO> response = userService.getUsersByTenants(request);

        assertEquals(Long.valueOf(0L), response.getTotalCount());
        assertTrue(response.getData().isEmpty());
        verify(userRepository, never()).findWithListResponseAssociationsByIdIn(any());
    }

    private Page<User> getUsers() {
        List<User> usersList = TestDataProvider.getUsers();
        // Create a Page object
        Page<User> usersPage = new PageImpl<>(usersList);
        return usersPage;
    }

    @Test
    void userProfileUpdate() {
        UserRequestDTO requestDTO = TestDataProvider.getUserRequestDTO();
        assertThrows(DataNotAcceptableException.class, () -> userService.userProfileUpdate(requestDTO));
        requestDTO.setId(1l);
        User user = TestDataProvider.getUser();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(user);
        doNothing().when(userMapper).setExistingUser(requestDTO, user);
        when(userRepository.save(user)).thenReturn(user);

        User response = userService.userProfileUpdate(requestDTO);
        assertNotNull(response);

        user.setFhirId("1");
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(user);
        response = userService.userProfileUpdate(requestDTO);
        assertNotNull(response);

        TestDataProvider.cleanUp();
    }

    @Test
    void getUsersByIdsAsMap() {
        List<User> users = List.of(TestDataProvider.getUser());
        List<Long> ids = List.of(1l);

        when(userRepository.findByIdInAndIsDeletedAndIsActive(ids, false, true)).thenReturn(users);
        Map<Long, User> response = userService.getUsersByIdsAsMap(ids);
        assertNotNull(response);

        when(userRepository.findByIdInAndIsDeletedAndIsActive(ids, false, true)).thenReturn(null);
        response = userService.getUsersByIdsAsMap(ids);
        assertNotNull(response);
    }

    @Test
    void getRoleGroupes() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        Map<String, List<RoleResponseDTO>> roles = new HashMap<>();
        when(roleService.getRoleGroups(request)).thenReturn(roles);

        Map<String, List<RoleResponseDTO>> response = userService.getRoleGroupes(request);
        assertNotNull(response);
    }

    @Test
    void getUserVillages() {
        Long id = 1l;
        User user = TestDataProvider.getUser();

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(id)).thenReturn(user);

        List<VillageDTO> response = userService.getUserVillages(id);
        assertNotNull(response);

        user.getVillages().add(TestDataProvider.getVillage());
        response = userService.getUserVillages(id);
        assertNotNull(response);
    }

    private void callSetBranchesForUser(Long userId, List<Long> branchIds) {
        userService.setBranchesForUser(userId, branchIds);
    }

    private void callGetBranchesByUserId(Long userId) {
        userService.getBranchesByUserId(userId);
    }

    private void callSetDistrictsForUser(Long userId, List<Long> districtIds) {
        userService.setDistrictsForUser(userId, districtIds);
    }

    private void callSetUpazilasForUser(Long userId, List<Long> chiefdomIds) {
        userService.setUpazilasForUser(userId, chiefdomIds);
    }

    private Long throwTestUserId;
    private List<Long> throwTestBranchIds;
    private List<Long> throwTestDistrictIds;
    private List<Long> throwTestChiefdomIds;

    private void runSetBranchesForUserThrowTest() {
        callSetBranchesForUser(throwTestUserId, throwTestBranchIds);
    }

    private void runSetDistrictsForUserThrowTest() {
        callSetDistrictsForUser(throwTestUserId, throwTestDistrictIds);
    }

    private void runSetUpazilasForUserThrowTest() {
        callSetUpazilasForUser(throwTestUserId, throwTestChiefdomIds);
    }

    @Test
    void setBranchesForUser_throwsWhenUserNotFound() {
        throwTestUserId = 1L;
        throwTestBranchIds = List.of(1L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(throwTestUserId)).thenReturn(null);
        assertThrows(DataNotFoundException.class, this::runSetBranchesForUserThrowTest);
    }

    @Test
    void setBranchesForUser_clearsAndSaves() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        testUser.setId(userId);
        testUser.setTenantId(1L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(testUser));
        // Existing mapping that should be updated/reused
        UserBranch existing = new UserBranch();
        existing.setUserId(userId);
        existing.setBranchId(10L);
        when(userBranchRepository.findByUserId(userId)).thenReturn(List.of(existing));

        userService.setBranchesForUser(userId, List.of(10L, 20L));
        verify(userBranchRepository).findByUserId(userId);
        verify(userBranchRepository).saveAll(argThat(iter ->
                iter != null
                        && iter instanceof List<?>
                        && ((List<?>) iter).size() == 2
                        && ((List<?>) iter).stream().allMatch(UserBranch.class::isInstance)
                        && ((List<?>) iter).stream().map(e -> (UserBranch) e).allMatch(ub -> ub.getUserId().equals(userId))
        ));
    }

    @Test
    void getBranchesByUserId_throwsWhenUserNotFound() {
        Long userId = 1L;
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> callGetBranchesByUserId(userId));
    }

    @Test
    void getBranchesByUserId_returnsEmptyWhenNone() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userBranchRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(Collections.emptyList());
        List<UserBranchDTO> result = userService.getBranchesByUserId(userId);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void setDistrictsForUser_throwsWhenUserNotFound() {
        throwTestUserId = 1L;
        throwTestDistrictIds = List.of(1L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(throwTestUserId)).thenReturn(null);
        assertThrows(DataNotFoundException.class, this::runSetDistrictsForUserThrowTest);
    }

    @Test
    void getDistrictsByUserId_returnsEmptyWhenNone() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(Collections.emptyList());
        List<UserDistrictDTO> result = userService.getDistrictsByUserId(userId);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getReportDistrictsForUser_returnsAllDistrictsForNonScopedRole() {
        Long userId = 1L;
        Long divisionId = 20L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);
        District district = new District("Dhaka", "DHK", 10L, 20L, 1L);
        district.setId(100L);
        district.setActive(true);
        district.setDeleted(false);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER))).thenReturn(false);
        when(districtRepository.findActiveDistrictsByDivisionIdIn(List.of(divisionId))).thenReturn(List.of(district));

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<DistrictDTO> result = userService.getReportDistrictsForUser(List.of(divisionId));

            Assertions.assertEquals(1, result.size());
            Assertions.assertEquals(100L, result.get(0).getId());
            Assertions.assertEquals("Dhaka", result.get(0).getName());
            Assertions.assertEquals(20L, result.get(0).getDivisionId());
        }
    }

    @Test
    void getReportDistrictsForUser_returnsAssignedDistrictsForAreaManager() {
        Long userId = 1L;
        Long divisionId = 20L;
        Long chiefdomId = 50L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);
        UserChiefdom chiefdomAssignment = new UserChiefdom();
        chiefdomAssignment.setUserId(userId);
        chiefdomAssignment.setChiefdomId(chiefdomId);
        Chiefdom chiefdom = new Chiefdom();
        chiefdom.setId(chiefdomId);
        chiefdom.setDistrictId(100L);
        District district = new District("Dhaka", "DHK", 10L, divisionId, 1L);
        district.setId(100L);
        district.setActive(true);
        district.setDeleted(false);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER))).thenReturn(true);
        when(userChiefdomRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(List.of(chiefdomAssignment));
        when(chiefdomRepository.findAllById(List.of(chiefdomId))).thenReturn(List.of(chiefdom));
        when(districtRepository.findActiveDistrictsByDivisionIdInAndIdIn(List.of(divisionId), List.of(100L)))
                .thenReturn(List.of(district));

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<DistrictDTO> result = userService.getReportDistrictsForUser(List.of(divisionId));

            Assertions.assertEquals(1, result.size());
            Assertions.assertEquals(100L, result.get(0).getId());
        }
    }

    @Test
    void getReportDistrictsForUser_returnsEmptyWhenScopedUserHasNoAssignments() {
        Long userId = 1L;
        Long divisionId = 20L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER))).thenReturn(false);
        when(userRepository.findActiveGeoScopeLevelsByUserId(userId)).thenReturn(List.of("DISTRICT"));
        when(userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(Collections.emptyList());

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<DistrictDTO> result = userService.getReportDistrictsForUser(List.of(divisionId));

            assertTrue(result.isEmpty());
            verify(districtRepository, never()).findActiveDistrictsByDivisionIdInAndIdIn(any(), any());
        }
    }

    @Test
    void getReportDistrictsForUser_returnsAllTaggedDistrictsWhenDivisionOmittedForScopedRole() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);
        UserDistrict assignment = new UserDistrict();
        assignment.setUserId(userId);
        assignment.setDistrictId(100L);
        District district = new District("Dhaka", "DHK", 10L, 20L, 1L);
        district.setId(100L);
        district.setActive(true);
        district.setDeleted(false);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.findActiveGeoScopeLevelsByUserId(userId)).thenReturn(List.of("DISTRICT"));
        when(userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(List.of(assignment));
        when(districtRepository.findActiveDistrictsByIdIn(List.of(100L))).thenReturn(List.of(district));

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<DistrictDTO> result = userService.getReportDistrictsForUser(null);

            Assertions.assertEquals(1, result.size());
            Assertions.assertEquals(100L, result.get(0).getId());
            verify(districtRepository, times(1)).findActiveDistrictsByIdIn(List.of(100L));
            verify(districtRepository, never()).findActiveDistrictsByDivisionIdIn(any());
        }
    }

    @Test
    void getReportUpazilasForUser_returnsAllChiefdomsForNonScopedRole() {
        Long userId = 1L;
        Long districtId = 30L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);
        Chiefdom chiefdom = new Chiefdom("U1", "C1", 10L, districtId, 1L);
        chiefdom.setId(200L);
        chiefdom.setActive(true);
        chiefdom.setDeleted(false);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER))).thenReturn(false);
        when(userRepository.findActiveGeoScopeLevelsByUserId(userId)).thenReturn(List.of());
        when(chiefdomRepository.findActiveChiefdomsByDistrictIdIn(List.of(districtId))).thenReturn(List.of(chiefdom));

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<UpazilaDTO> result = userService.getReportUpazilasForUser(List.of(districtId));

            Assertions.assertEquals(1, result.size());
            Assertions.assertEquals(200L, result.get(0).getId());
            Assertions.assertEquals("U1", result.get(0).getName());
            Assertions.assertEquals(districtId, result.get(0).getDistrictId());
            verify(chiefdomRepository, never()).findActiveChiefdomsByDistrictIdInAndIdIn(any(), any());
        }
    }

    @Test
    void getReportUpazilasForUser_returnsAssignedChiefdomsForScopedRole() {
        Long userId = 1L;
        Long districtId = 30L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);
        UserChiefdom assignment = new UserChiefdom();
        assignment.setUserId(userId);
        assignment.setChiefdomId(200L);
        Chiefdom chiefdom = new Chiefdom("U1", "C1", 10L, districtId, 1L);
        chiefdom.setId(200L);
        chiefdom.setActive(true);
        chiefdom.setDeleted(false);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER))).thenReturn(true);
        when(userRepository.findActiveGeoScopeLevelsByUserId(userId)).thenReturn(List.of());
        when(userChiefdomRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(List.of(assignment));
        when(chiefdomRepository.findActiveChiefdomsByDistrictIdInAndIdIn(List.of(districtId), List.of(200L)))
                .thenReturn(List.of(chiefdom));

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<UpazilaDTO> result = userService.getReportUpazilasForUser(List.of(districtId));

            Assertions.assertEquals(1, result.size());
            Assertions.assertEquals(200L, result.get(0).getId());
            verify(chiefdomRepository, never()).findActiveChiefdomsByDistrictIdIn(any());
        }
    }

    @Test
    void getReportUpazilasForUser_returnsEmptyWhenScopedUserHasNoChiefdomAssignments() {
        Long userId = 1L;
        Long districtId = 30L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER))).thenReturn(true);
        when(userRepository.findActiveGeoScopeLevelsByUserId(userId)).thenReturn(List.of());
        when(userChiefdomRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(Collections.emptyList());

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<UpazilaDTO> result = userService.getReportUpazilasForUser(List.of(districtId));

            assertTrue(result.isEmpty());
            verify(chiefdomRepository, never()).findActiveChiefdomsByDistrictIdInAndIdIn(any(), any());
        }
    }

    @Test
    void getReportUpazilasForUser_returnsAllChiefdomsInDistrictForDivisionalManager() {
        Long userId = 1L;
        Long districtId = 30L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);
        UserDistrict districtAssignment = new UserDistrict();
        districtAssignment.setUserId(userId);
        districtAssignment.setDistrictId(districtId);
        Chiefdom chiefdom1 = new Chiefdom("U1", "C1", 10L, districtId, 1L);
        chiefdom1.setId(200L);
        chiefdom1.setActive(true);
        chiefdom1.setDeleted(false);
        Chiefdom chiefdom2 = new Chiefdom("U2", "C2", 10L, districtId, 1L);
        chiefdom2.setId(201L);
        chiefdom2.setActive(true);
        chiefdom2.setDeleted(false);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER))).thenReturn(false);
        when(userRepository.findActiveGeoScopeLevelsByUserId(userId)).thenReturn(List.of("DISTRICT"));
        when(userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(List.of(districtAssignment));
        when(chiefdomRepository.findActiveChiefdomsByDistrictIdIn(List.of(districtId)))
                .thenReturn(List.of(chiefdom1, chiefdom2));

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<UpazilaDTO> result = userService.getReportUpazilasForUser(List.of(districtId));

            Assertions.assertEquals(2, result.size());
            verify(userChiefdomRepository, never()).findByUserIdAndIsDeletedFalseAndIsActiveTrue(any());
            verify(chiefdomRepository, never()).findActiveChiefdomsByDistrictIdInAndIdIn(any(), any());
        }
    }

    @Test
    void getReportUpazilasForUser_returnsEmptyForDivisionalManagerWhenDistrictNotAssigned() {
        Long userId = 1L;
        Long districtId = 30L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);
        UserDistrict districtAssignment = new UserDistrict();
        districtAssignment.setUserId(userId);
        districtAssignment.setDistrictId(99L);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER))).thenReturn(false);
        when(userRepository.findActiveGeoScopeLevelsByUserId(userId)).thenReturn(List.of("DISTRICT"));
        when(userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(List.of(districtAssignment));

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<UpazilaDTO> result = userService.getReportUpazilasForUser(List.of(districtId));

            assertTrue(result.isEmpty());
            verify(chiefdomRepository, never()).findActiveChiefdomsByDistrictIdIn(any());
        }
    }

    @Test
    void getReportUpazilasForUser_returnsChiefdomsAcrossMultipleDistrictsForNonScopedRole() {
        Long userId = 1L;
        Long districtId1 = 30L;
        Long districtId2 = 31L;
        User testUser = TestDataProvider.getUser();
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(userId);
        Chiefdom chiefdom1 = new Chiefdom("U1", "C1", 10L, districtId1, 1L);
        chiefdom1.setId(200L);
        chiefdom1.setActive(true);
        chiefdom1.setDeleted(false);
        Chiefdom chiefdom2 = new Chiefdom("U2", "C2", 10L, districtId2, 1L);
        chiefdom2.setId(201L);
        chiefdom2.setActive(true);
        chiefdom2.setDeleted(false);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER))).thenReturn(false);
        when(userRepository.findActiveGeoScopeLevelsByUserId(userId)).thenReturn(List.of());
        when(chiefdomRepository.findActiveChiefdomsByDistrictIdIn(List.of(districtId1, districtId2)))
                .thenReturn(List.of(chiefdom1, chiefdom2));

        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            List<UpazilaDTO> result = userService.getReportUpazilasForUser(List.of(districtId1, districtId2));

            Assertions.assertEquals(2, result.size());
            verify(chiefdomRepository).findActiveChiefdomsByDistrictIdIn(List.of(districtId1, districtId2));
        }
    }

    @Test
    void getReportBranchesForUser_returnsAllBranchesForNonScopedRole() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Long chiefdomId = 40L;
        Branch branch = new Branch();
        branch.setId(500L);
        branch.setName("Branch A");
        branch.setCode("BRA");
        branch.setCurrentAccountCode("ACC500");
        branch.setDistrictId(30L);
        branch.setChiefdomId(40L);
        branch.setActive(true);
        branch.setDeleted(false);
        District district = new District("Dhaka", "DHK", 10L, 1L);
        district.setId(30L);
        Chiefdom chiefdom = new Chiefdom("U1", "C1", 10L, 30L, 1L);
        chiefdom.setId(40L);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER))).thenReturn(false);
        when(branchRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class)))
                .thenReturn(List.of(branch));
        when(districtRepository.findAllById(List.of(30L))).thenReturn(List.of(district));
        when(chiefdomRepository.findAllById(List.of(40L))).thenReturn(List.of(chiefdom));

        List<BranchDTO> result = userService.getReportBranchesForUser(chiefdomId);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(500L, result.get(0).getId());
        Assertions.assertEquals("Branch A", result.get(0).getName());
        Assertions.assertEquals("Dhaka", result.get(0).getDistrictName());
        Assertions.assertEquals("U1", result.get(0).getChiefdomName());
        verify(userBranchRepository, never()).findByUserIdAndIsDeletedFalseAndIsActiveTrue(any());
    }

    @Test
    void getReportBranchesForUser_returnsAssignedBranchesForScopedRole() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Long chiefdomId = 40L;
        UserBranch assignment = new UserBranch();
        assignment.setUserId(userId);
        assignment.setBranchId(500L);
        Branch branch = new Branch();
        branch.setId(500L);
        branch.setName("Branch A");
        branch.setCode("BRA");
        branch.setCurrentAccountCode("ACC500");
        branch.setDistrictId(30L);
        branch.setActive(true);
        branch.setDeleted(false);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER))).thenReturn(true);
        when(userBranchRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(List.of(assignment));
        when(branchRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class)))
                .thenReturn(List.of(branch));
        when(districtRepository.findAllById(List.of(30L))).thenReturn(List.of());

        List<BranchDTO> result = userService.getReportBranchesForUser(chiefdomId);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(500L, result.get(0).getId());
        verify(userBranchRepository, times(1)).findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId);
    }

    @Test
    void getReportBranchesForUser_returnsEmptyWhenScopedUserHasNoBranchAssignments() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Long chiefdomId = 40L;

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER))).thenReturn(true);
        when(userBranchRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(Collections.emptyList());

        List<BranchDTO> result = userService.getReportBranchesForUser(chiefdomId);

        assertTrue(result.isEmpty());
        verify(branchRepository, never()).findAll(any(org.springframework.data.jpa.domain.Specification.class));
    }

    @Test
    void getReportBranchesForUser_throwsWhenUserNotFound() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setId(99L);
        TestDataProvider.setUserContextDTO(userContextDTO);
        Long chiefdomId = 40L;
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(99L)).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> userService.getReportBranchesForUser(chiefdomId));
    }

    @Test
    void getReportBranchesForUser_throwsWhenSessionUserMissing() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.setUserContextDTO(null);
        Long chiefdomId = 40L;

        assertThrows(UnauthorizedException.class, () -> userService.getReportBranchesForUser(chiefdomId));
    }

    @Test
    void getUsersByBranchesAndRoles_returnsUsersForNonScopedRole() {
        Long userId = TestConstants.ONE;
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        User testUser = TestDataProvider.getUser();

        Role poRole = new Role();
        poRole.setId(101L);
        poRole.setName("PO");

        User user = new User();
        user.setId(200L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setUsername("john.doe");
        user.setRoles(Set.of(poRole));

        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        request.setBranchIds(List.of(10L, 20L));
        request.setUserRoles(List.of("PO"));

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER)))
                .thenReturn(false);
        when(roleService.getRolesByName(request.getUserRoles())).thenReturn(Set.of(poRole));
        when(userRepository.findUsersByRoleIdsAndBranchIds(List.of(101L), List.of(10L, 20L)))
                .thenReturn(List.of(user));

        List<UserRoleSummaryDTO> result = userService.getUsersByBranchesAndRoles(request);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("John Doe", result.get(0).getName());
        Assertions.assertEquals("john.doe", result.get(0).getUsername());
        Assertions.assertEquals("PO", result.get(0).getRole());
        verify(userBranchRepository, never()).findByUserIdAndIsDeletedFalseAndIsActiveTrue(anyLong());
    }

    @Test
    void getUsersByBranchesAndRoles_appliesBranchIntersectionForScopedRole() {
        Long userId = TestConstants.ONE;
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        User testUser = TestDataProvider.getUser();

        Role poRole = new Role();
        poRole.setId(101L);
        poRole.setName("PO");

        User user = new User();
        user.setId(200L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setUsername("john.doe");
        user.setRoles(Set.of(poRole));

        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        // Intersection with assigned branches should be [10, 30]
        request.setBranchIds(List.of(10L, 20L, 30L));
        request.setUserRoles(List.of("PO"));

        UserBranch assignment1 = new UserBranch();
        assignment1.setUserId(userId);
        assignment1.setBranchId(10L);
        assignment1.setActive(true);
        assignment1.setDeleted(false);

        UserBranch assignment2 = new UserBranch();
        assignment2.setUserId(userId);
        assignment2.setBranchId(30L);
        assignment2.setActive(true);
        assignment2.setDeleted(false);

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER)))
                .thenReturn(true);
        when(userBranchRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(List.of(assignment1, assignment2));
        when(roleService.getRolesByName(request.getUserRoles())).thenReturn(Set.of(poRole));
        when(userRepository.findUsersByRoleIdsAndBranchIds(List.of(101L), List.of(10L, 30L)))
                .thenReturn(List.of(user));

        List<UserRoleSummaryDTO> result = userService.getUsersByBranchesAndRoles(request);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("John Doe", result.get(0).getName());
        Assertions.assertEquals("john.doe", result.get(0).getUsername());
        Assertions.assertEquals("PO", result.get(0).getRole());
        verify(userBranchRepository, times(1)).findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId);
    }

    @Test
    void getUsersByBranchesAndRoles_returnsEmptyWhenScopedUserHasNoBranchAssignments() {
        Long userId = TestConstants.ONE;
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        User testUser = TestDataProvider.getUser();

        Role poRole = new Role();
        poRole.setId(101L);
        poRole.setName("PO");

        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        request.setBranchIds(List.of(10L, 20L));
        request.setUserRoles(List.of("PO"));

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER)))
                .thenReturn(true);
        when(userBranchRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId))
                .thenReturn(Collections.emptyList());

        List<UserRoleSummaryDTO> result = userService.getUsersByBranchesAndRoles(request);

        assertTrue(result.isEmpty());
        verify(roleService, never()).getRolesByName(any());
        verify(userRepository, never()).findUsersByRoleIdsAndBranchIds(anyList(), anyList());
    }

    // UHIS-3796: a DISTRICT-scoped user with no branch tags (DSO, HO) sees branches only in its assigned districts.

    private void stubDistrictScopedUserWithoutBranchTags(Long userId, List<Long> assignedDistrictIds) {
        List<UserDistrict> assignments = assignedDistrictIds.stream().map(districtId -> {
            UserDistrict assignment = new UserDistrict();
            assignment.setUserId(userId);
            assignment.setDistrictId(districtId);
            return assignment;
        }).toList();
        User sessionUser = TestDataProvider.getUser();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(sessionUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER))).thenReturn(false);
        when(userRepository.findActiveGeoScopeLevelsByUserId(userId)).thenReturn(List.of("DISTRICT"));
        when(userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(assignments);
    }

    @Test
    void getReportBranchesForUser_districtScopedUser_returnsBranchesForUpazilaInAssignedDistrict() {
        Long userId = 1L;
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Branch branch = new Branch();
        branch.setId(500L);
        branch.setName("Branch A");
        branch.setDistrictId(30L);
        branch.setChiefdomId(40L);
        Chiefdom chiefdom = new Chiefdom("U1", "C1", 10L, 30L, 1L);
        chiefdom.setId(40L);
        stubDistrictScopedUserWithoutBranchTags(userId, List.of(30L));
        when(chiefdomRepository.findByIdInAndIsDeletedFalse(List.of(40L))).thenReturn(List.of(chiefdom));
        when(branchRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class)))
                .thenReturn(List.of(branch));

        List<BranchDTO> result = userService.getReportBranchesForUser(40L);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(500L, result.get(0).getId());
        verify(userBranchRepository, never()).findByUserIdAndIsDeletedFalseAndIsActiveTrue(any());
    }

    @Test
    void getReportBranchesForUser_districtScopedUser_returnsEmptyForUpazilaOutsideAssignedDistricts() {
        Long userId = 1L;
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Chiefdom chiefdom = new Chiefdom("U9", "C9", 10L, 99L, 1L);
        chiefdom.setId(40L);
        stubDistrictScopedUserWithoutBranchTags(userId, List.of(30L));
        when(chiefdomRepository.findByIdInAndIsDeletedFalse(List.of(40L))).thenReturn(List.of(chiefdom));

        List<BranchDTO> result = userService.getReportBranchesForUser(40L);

        assertTrue(result.isEmpty());
        verify(branchRepository, never()).findAll(any(org.springframework.data.jpa.domain.Specification.class));
    }

    @Test
    void getReportBranchesForUser_districtScopedUser_returnsEmptyWithNoAssignedDistricts() {
        Long userId = 1L;
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        stubDistrictScopedUserWithoutBranchTags(userId, List.of());

        List<BranchDTO> result = userService.getReportBranchesForUser(40L);

        assertTrue(result.isEmpty());
        verify(branchRepository, never()).findAll(any(org.springframework.data.jpa.domain.Specification.class));
    }

    @Test
    void getUsersByBranchesAndRoles_districtScopedUser_keepsOnlyBranchesInAssignedDistricts() {
        Long userId = TestConstants.ONE;
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Role poRole = new Role();
        poRole.setId(101L);
        poRole.setName("PO");
        User user = new User();
        user.setId(200L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setUsername("john.doe");
        user.setRoles(Set.of(poRole));
        Branch inside = new Branch();
        inside.setId(10L);
        inside.setDistrictId(30L);
        Branch outside = new Branch();
        outside.setId(20L);
        outside.setDistrictId(99L);
        List<Branch> found = List.of(inside, outside);

        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        request.setBranchIds(List.of(10L, 20L));
        request.setUserRoles(List.of("PO"));
        stubDistrictScopedUserWithoutBranchTags(userId, List.of(30L));
        when(branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(Set.of(10L, 20L))).thenReturn(found);
        when(roleService.getRolesByName(request.getUserRoles())).thenReturn(Set.of(poRole));
        when(userRepository.findUsersByRoleIdsAndBranchIds(List.of(101L), List.of(10L))).thenReturn(List.of(user));

        List<UserRoleSummaryDTO> result = userService.getUsersByBranchesAndRoles(request);

        Assertions.assertEquals(1, result.size());
        verify(userRepository).findUsersByRoleIdsAndBranchIds(List.of(101L), List.of(10L));
        verify(userRepository, never()).findUsersByRoleIdsAndBranchIds(List.of(101L), List.of(10L, 20L));
    }

    @Test
    void getUsersByBranchesAndRoles_districtScopedUser_returnsEmptyWhenNoRequestedBranchIsInside() {
        Long userId = TestConstants.ONE;
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Branch outside = new Branch();
        outside.setId(20L);
        outside.setDistrictId(99L);
        List<Branch> found = List.of(outside);

        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        request.setBranchIds(List.of(20L));
        request.setUserRoles(List.of("PO"));
        stubDistrictScopedUserWithoutBranchTags(userId, List.of(30L));
        when(branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(Set.of(20L))).thenReturn(found);

        List<UserRoleSummaryDTO> result = userService.getUsersByBranchesAndRoles(request);

        assertTrue(result.isEmpty());
        verify(roleService, never()).getRolesByName(any());
        verify(userRepository, never()).findUsersByRoleIdsAndBranchIds(anyList(), anyList());
    }

    @Test
    void getUsersByBranchesAndRoles_returnsEmptyWhenRoleNamesNotResolved() {
        Long userId = TestConstants.ONE;
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        User testUser = TestDataProvider.getUser();

        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        request.setBranchIds(List.of(10L, 20L));
        request.setUserRoles(List.of("UNKNOWN_ROLE"));

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                userId, List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_DIVISIONAL_MANAGER)))
                .thenReturn(false);
        when(roleService.getRolesByName(request.getUserRoles())).thenReturn(Collections.emptySet());

        List<UserRoleSummaryDTO> result = userService.getUsersByBranchesAndRoles(request);

        assertTrue(result.isEmpty());
        verify(userRepository, never()).findUsersByRoleIdsAndBranchIds(anyList(), anyList());
    }

    @Test
    void getUsersByBranchesAndRoles_throwsWhenSessionUserMissing() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.setUserContextDTO(null);

        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        request.setBranchIds(List.of(10L));
        request.setUserRoles(List.of("PO"));

        assertThrows(UnauthorizedException.class, () -> userService.getUsersByBranchesAndRoles(request));
        verify(userRepository, never()).findByIdAndIsDeletedFalseAndIsActiveTrue(anyLong());
    }

    @Test
    void setUpazilasForUser_throwsWhenUserNotFound() {
        throwTestUserId = 1L;
        throwTestChiefdomIds = List.of(1L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(throwTestUserId)).thenReturn(null);
        assertThrows(DataNotFoundException.class, this::runSetUpazilasForUserThrowTest);
    }

    @Test
    void getUpazilasByUserId_returnsEmptyWhenNone() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userChiefdomRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(Collections.emptyList());
        List<UserChiefdomDTO> result = userService.getUpazilasByUserId(userId);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void setBranchesForUser_withNullBranchIds_clearsOnly() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        testUser.setId(userId);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        userService.setBranchesForUser(userId, null);
        // Null branchIds means "do not change branch assignment"
        verifyNoInteractions(userBranchRepository);
    }

    @Test
    void setBranchesForUser_withEmptyBranchIds_clearsOnly() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        testUser.setId(userId);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        // Existing mappings should be soft-deleted when an empty list is sent
        UserBranch existing1 = new UserBranch();
        existing1.setUserId(userId);
        existing1.setBranchId(10L);
        existing1.setActive(true);
        existing1.setDeleted(false);
        when(userBranchRepository.findByUserId(userId)).thenReturn(List.of(existing1));

        userService.setBranchesForUser(userId, Collections.emptyList());

        verify(userBranchRepository).findByUserId(userId);
        verify(userBranchRepository).saveAll(argThat(iter ->
                iter != null
                        && iter instanceof List<?>
                        && ((List<?>) iter).size() == 1
                        && ((List<?>) iter).stream().allMatch(UserBranch.class::isInstance)
                        && ((List<?>) iter).stream().map(e -> (UserBranch) e).allMatch(ub ->
                                ub.getUserId().equals(userId)
                                        && Boolean.FALSE.equals(ub.isActive())
                                        && Boolean.TRUE.equals(ub.isDeleted())
                        )
        ));
    }

    @Test
    void getBranchesByUserId_returnsDtoWithBranchNameWhenBranchFound() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        UserBranch ub = new UserBranch();
        ub.setId(1L);
        ub.setUserId(userId);
        ub.setBranchId(10L);
        Branch branch = new Branch();
        branch.setId(10L);
        branch.setName("Branch A");
        branch.setCurrentAccountCode("ACC001");
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userBranchRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(List.of(ub));
        when(branchRepository.findAllById(anyList())).thenReturn(List.of(branch));
        List<UserBranchDTO> result = userService.getBranchesByUserId(userId);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Long.valueOf(10L), result.get(0).getBranchId());
        assertEquals("Branch A", result.get(0).getBranchName());
        assertEquals("ACC001", result.get(0).getBranchCode());
    }

    @Test
    void getBranchesByUserIds_returnsEmptyMapWhenUserIdsEmpty() {
        Map<Long, List<UserBranchDTO>> result = userService.getBranchesByUserIds(Collections.emptySet());

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verifyNoInteractions(userBranchRepository);
        verifyNoInteractions(branchRepository);
    }

    @Test
    void getBranchesByUserIds_returnsEmptyMapWhenUserIdsNull() {
        Map<Long, List<UserBranchDTO>> result = userService.getBranchesByUserIds(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verifyNoInteractions(userBranchRepository);
        verifyNoInteractions(branchRepository);
    }

    @Test
    void getBranchesByUserIds_returnsMappedBranchesForUsers() {
        Set<Long> userIds = Set.of(1L, 2L);
        UserBranch user1Branch = new UserBranch();
        user1Branch.setId(11L);
        user1Branch.setUserId(1L);
        user1Branch.setBranchId(101L);
        UserBranch user2Branch = new UserBranch();
        user2Branch.setId(12L);
        user2Branch.setUserId(2L);
        user2Branch.setBranchId(102L);

        Branch branch1 = new Branch();
        branch1.setId(101L);
        branch1.setName("Branch 101");
        branch1.setCurrentAccountCode("B101");
        Branch branch2 = new Branch();
        branch2.setId(102L);
        branch2.setName("Branch 102");
        branch2.setCurrentAccountCode("B102");

        when(userBranchRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(userIds))
                .thenReturn(List.of(user1Branch, user2Branch));
        when(branchRepository.findAllById(anyList())).thenReturn(List.of(branch1, branch2));

        Map<Long, List<UserBranchDTO>> result = userService.getBranchesByUserIds(userIds);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsKey(1L));
        assertTrue(result.containsKey(2L));
        assertEquals(1, result.get(1L).size());
        assertEquals(1, result.get(2L).size());
        assertEquals("Branch 101", result.get(1L).get(0).getBranchName());
        assertEquals("B102", result.get(2L).get(0).getBranchCode());
        verify(userBranchRepository, times(1)).findByUserIdInAndIsDeletedFalseAndIsActiveTrue(userIds);
        verify(branchRepository, times(1)).findAllById(anyList());
    }

    @Test
    void getBranchesByUserIds_returnsPrePopulatedMapWhenAllBranchIdsNull() {
        Set<Long> userIds = Set.of(1L, 2L);
        UserBranch user1Branch = new UserBranch();
        user1Branch.setId(11L);
        user1Branch.setUserId(1L);
        user1Branch.setBranchId(null);
        UserBranch user2Branch = new UserBranch();
        user2Branch.setId(12L);
        user2Branch.setUserId(2L);
        user2Branch.setBranchId(null);

        when(userBranchRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(userIds))
                .thenReturn(List.of(user1Branch, user2Branch));

        Map<Long, List<UserBranchDTO>> result = userService.getBranchesByUserIds(userIds);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsKey(1L));
        assertTrue(result.containsKey(2L));
        assertTrue(result.get(1L).isEmpty());
        assertTrue(result.get(2L).isEmpty());
        verify(userBranchRepository, times(1)).findByUserIdInAndIsDeletedFalseAndIsActiveTrue(userIds);
        verify(branchRepository, times(0)).findAllById(anyList());
    }

    @Test
    void setDistrictsForUser_withEmptyList_clearsOnly() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userDistrictRepository.findByUserId(userId)).thenReturn(Collections.emptyList());
        userService.setDistrictsForUser(userId, Collections.emptyList());
        verify(userDistrictRepository).findByUserId(userId);
        verify(userDistrictRepository).saveAll(argThat(iter ->
                iter != null
                        && iter instanceof List<?>
                        && ((List<?>) iter).isEmpty()
        ));
    }

    @Test
    void getDistrictsByUserId_returnsDtoWithDistrictNameWhenFound() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        UserDistrict ud = new UserDistrict();
        ud.setId(1L);
        ud.setUserId(userId);
        ud.setDistrictId(5L);
        District district = new District();
        district.setId(5L);
        district.setName("District X");
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(List.of(ud));
        when(districtRepository.findAllById(anyList())).thenReturn(List.of(district));
        List<UserDistrictDTO> result = userService.getDistrictsByUserId(userId);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Long.valueOf(5L), result.get(0).getDistrictId());
        assertEquals("District X", result.get(0).getDistrictName());
    }

    @Test
    void setUpazilasForUser_withEmptyList_clearsOnly() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userChiefdomRepository.findByUserId(userId)).thenReturn(Collections.emptyList());
        userService.setUpazilasForUser(userId, Collections.emptyList());
        verify(userChiefdomRepository).findByUserId(userId);
        verify(userChiefdomRepository).saveAll(argThat(iter ->
                iter != null
                        && iter instanceof List<?>
                        && ((List<?>) iter).isEmpty()
        ));
    }

    @Test
    void getUpazilasByUserId_returnsDtoWithChiefdomNameWhenFound() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        UserChiefdom uc = new UserChiefdom();
        uc.setId(1L);
        uc.setUserId(userId);
        uc.setChiefdomId(100L);
        Chiefdom chiefdom = new Chiefdom();
        chiefdom.setId(100L);
        chiefdom.setName("Upazila Y");
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userChiefdomRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(List.of(uc));
        when(chiefdomRepository.findAllById(anyList())).thenReturn(List.of(chiefdom));
        List<UserChiefdomDTO> result = userService.getUpazilasByUserId(userId);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Long.valueOf(100L), result.get(0).getChiefdomId());
        assertEquals("Upazila Y", result.get(0).getChiefdomName());
    }

    @Test
    void setBranchesForUser_usesContextTenantIdWhenUserTenantNull() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        testUser.setId(userId);
        testUser.setTenantId(null);
        UserContextDTO contextDto = new UserContextDTO();
        contextDto.setId(1L);
        contextDto.setTenantId(2L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(testUser));
        try (MockedStatic<UserContextHolder> mockedHolder = mockStatic(UserContextHolder.class)) {
            mockedHolder.when(UserContextHolder::getUserDto).thenReturn(contextDto);
            userService.setBranchesForUser(userId, List.of(10L));
        }
        verify(userBranchRepository).saveAll(argThat(iter -> {
            if (iter == null || !(iter instanceof List) || ((List<?>) iter).size() != 1) return false;
            return Long.valueOf(2L).equals(((UserBranch) ((List<?>) iter).get(0)).getTenantId());
        }));
    }

    @Test
    void getBranchesByUserId_whenBranchNotFoundInRepo_dtoHasNullNameAndCode() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        UserBranch ub = new UserBranch();
        ub.setId(1L);
        ub.setUserId(userId);
        ub.setBranchId(99L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userBranchRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(List.of(ub));
        when(branchRepository.findAllById(anyList())).thenReturn(Collections.emptyList());
        List<UserBranchDTO> result = userService.getBranchesByUserId(userId);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Long.valueOf(99L), result.get(0).getBranchId());
        assertNull(result.get(0).getBranchName());
        assertNull(result.get(0).getBranchCode());
    }

    @Test
    void setDistrictsForUser_clearsAndSaves() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        testUser.setId(userId);
        testUser.setTenantId(1L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(testUser));
        when(userDistrictRepository.findByUserId(userId)).thenReturn(Collections.emptyList());
        userService.setDistrictsForUser(userId, List.of(5L, 6L));
        verify(userDistrictRepository).findByUserId(userId);
        verify(userDistrictRepository).saveAll(argThat(iter ->
                iter != null
                        && iter instanceof List<?>
                        && ((List<?>) iter).size() == 2
                        && ((List<?>) iter).stream().allMatch(UserDistrict.class::isInstance)
        ));
    }

    @Test
    void getDistrictsByUserId_whenDistrictNotFound_dtoHasNullName() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        UserDistrict ud = new UserDistrict();
        ud.setId(1L);
        ud.setUserId(userId);
        ud.setDistrictId(99L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userDistrictRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(List.of(ud));
        when(districtRepository.findById(99L)).thenReturn(java.util.Optional.empty());
        List<UserDistrictDTO> result = userService.getDistrictsByUserId(userId);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Long.valueOf(99L), result.get(0).getDistrictId());
        assertNull(result.get(0).getDistrictName());
    }

    @Test
    void setUpazilasForUser_clearsAndSaves() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        testUser.setId(userId);
        testUser.setTenantId(1L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(testUser));
        when(userChiefdomRepository.findByUserId(userId)).thenReturn(Collections.emptyList());
        userService.setUpazilasForUser(userId, List.of(100L, 200L));
        verify(userChiefdomRepository).findByUserId(userId);
        verify(userChiefdomRepository).saveAll(argThat(iter ->
                iter != null
                        && iter instanceof List<?>
                        && ((List<?>) iter).size() == 2
                        && ((List<?>) iter).stream().allMatch(UserChiefdom.class::isInstance)
        ));
    }

    @Test
    void getUpazilasByUserId_whenChiefdomNotFound_dtoHasNullName() {
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        UserChiefdom uc = new UserChiefdom();
        uc.setId(1L);
        uc.setUserId(userId);
        uc.setChiefdomId(999L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userChiefdomRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(List.of(uc));
        when(chiefdomRepository.findById(999L)).thenReturn(java.util.Optional.empty());
        List<UserChiefdomDTO> result = userService.getUpazilasByUserId(userId);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Long.valueOf(999L), result.get(0).getChiefdomId());
        assertNull(result.get(0).getChiefdomName());
    }

    // -----------------------------------------------------------------------
    // applyGeoMappingUpsert edge-case tests
    // -----------------------------------------------------------------------

    @Test
    void setBranchesForUser_duplicateExistingRows_doesNotThrow() {
        // Two DB rows with the same branchId — previously caused IllegalStateException
        // from Collectors.toMap without a merge function.
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        testUser.setId(userId);
        testUser.setTenantId(5L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(testUser));

        UserBranch row1 = new UserBranch();
        row1.setId(1L);
        row1.setUserId(userId);
        row1.setBranchId(10L);
        row1.setActive(false);
        row1.setDeleted(true);

        UserBranch row2 = new UserBranch();
        row2.setId(2L);
        row2.setUserId(userId);
        row2.setBranchId(10L);  // same branchId as row1
        row2.setActive(true);
        row2.setDeleted(false);

        when(userBranchRepository.findByUserId(userId)).thenReturn(List.of(row1, row2));

        // Must not throw; the active row (row2) should be reused
        assertDoesNotThrow(() -> userService.setBranchesForUser(userId, List.of(10L)));

        verify(userBranchRepository).saveAll(argThat(iter -> {
            List<?> saved = (List<?>) iter;
            // Only one entry for branchId=10 (the active row, reactivated or reused)
            return saved.size() == 1 && ((UserBranch) saved.get(0)).getBranchId().equals(10L);
        }));
    }

    @Test
    void setBranchesForUser_reactivatesInactiveAmongDuplicates_prefersActiveRow() {
        // One active and one inactive row for the same branchId.
        // The upsert must reuse the active row and must NOT create a third row.
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        testUser.setId(userId);
        testUser.setTenantId(5L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(testUser));

        UserBranch inactive = new UserBranch();
        inactive.setId(10L);
        inactive.setUserId(userId);
        inactive.setBranchId(20L);
        inactive.setActive(false);
        inactive.setDeleted(true);

        UserBranch active = new UserBranch();
        active.setId(11L);
        active.setUserId(userId);
        active.setBranchId(20L);
        active.setActive(true);
        active.setDeleted(false);

        when(userBranchRepository.findByUserId(userId)).thenReturn(List.of(inactive, active));

        userService.setBranchesForUser(userId, List.of(20L));

        verify(userBranchRepository).saveAll(argThat(iter -> {
            List<?> saved = (List<?>) iter;
            if (saved.size() != 1) return false;
            UserBranch ub = (UserBranch) saved.get(0);
            // The active row (id=11) must be kept; it should still be active/not-deleted
            return Long.valueOf(11L).equals(ub.getId())
                    && ub.isActive()
                    && !ub.isDeleted();
        }));
    }

    @Test
    void setBranchesForUser_mixedActiveInactive_removedIdSoftDeleted() {
        // branchId=10 is being removed (not in new list); branchId=20 is kept.
        // Both have duplicate legacy rows. Verify soft-delete is applied to all
        // rows for branchId=10, and only one save is issued.
        Long userId = 1L;
        User testUser = TestDataProvider.getUser();
        testUser.setId(userId);
        testUser.setTenantId(5L);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(testUser);
        when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(testUser));

        // Two duplicate rows for branchId=10 (to be removed)
        UserBranch dupA = new UserBranch();
        dupA.setId(1L);
        dupA.setUserId(userId);
        dupA.setBranchId(10L);
        dupA.setActive(true);
        dupA.setDeleted(false);

        UserBranch dupB = new UserBranch();
        dupB.setId(2L);
        dupB.setUserId(userId);
        dupB.setBranchId(10L);
        dupB.setActive(false);
        dupB.setDeleted(true);

        // One row for branchId=20 (to be kept)
        UserBranch keep = new UserBranch();
        keep.setId(3L);
        keep.setUserId(userId);
        keep.setBranchId(20L);
        keep.setActive(true);
        keep.setDeleted(false);

        when(userBranchRepository.findByUserId(userId)).thenReturn(List.of(dupA, dupB, keep));

        // New list only contains branchId=20 — branchId=10 rows should be soft-deleted
        userService.setBranchesForUser(userId, List.of(20L));

        verify(userBranchRepository).saveAll(argThat(iter -> {
            List<?> saved = (List<?>) iter;
            // 1 kept (branchId=20) + 1 soft-deleted (winner of branchId=10 dedup) = 2
            if (saved.size() != 2) return false;
            long activeKept = saved.stream()
                    .map(e -> (UserBranch) e)
                    .filter(ub -> ub.getBranchId().equals(20L) && ub.isActive() && !ub.isDeleted())
                    .count();
            long softDeleted = saved.stream()
                    .map(e -> (UserBranch) e)
                    .filter(ub -> ub.getBranchId().equals(10L) && !ub.isActive() && ub.isDeleted())
                    .count();
            return activeKept == 1 && softDeleted == 1;
        }));
    }

    @Test
    void phoneNumberValidation() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setPhoneNumber("9876554787");
        User user = null;
        when(userRepository.findByPhoneNumberAndIsDeletedFalse(request.getPhoneNumber())).thenReturn(user);
        assertDoesNotThrow(() -> userService.phoneNumberValidation(request));

    }

    @Test
    void phoneNumberValidationThrowAnExceptionWhenPhoneNumberIsNotValid() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        User user = TestDataProvider.getUser();
        request.setPhoneNumber(user.getPhoneNumber());
        when(userRepository.findByPhoneNumberAndCountryCodeAndIsDeletedFalse(request.getPhoneNumber(), request.getCountryCode())).thenReturn(user);
        assertThrows(DataConflictException.class, () -> userService.phoneNumberValidation(request));

        request.setPhoneNumber("HBW8");
        assertThrows(BadRequestException.class, () -> userService.phoneNumberValidation(request));
    }

    @Test
    void getPeerSupervisor() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        List<Long> tenantIds = List.of(1l);
        request.setTenantIds(tenantIds);
        Map<Long, List<Long>> tenantMap = Map.of(1l, List.of(2l, 3l));
        Set<Long> childTenantIds = Set.of(2l, 3l);
        List<User> users = List.of(TestDataProvider.getUser());
        when(userRepository.getUsersByRoleName(Constants.ROLE_COMMUNITY_HEALTH_ASSISTANT, childTenantIds)).thenReturn(users);

        when(organizationUtil.getParentChildTenantMap()).thenReturn(tenantMap);
        List<UserResponseDTO> response = userService.getPeerSupervisor(request);
        assertNotNull(response);
    }

    @Test
    void testSetUserPassword() {
        //given
        Map<String, String> userInfo = new HashMap<>();

        assertThrows(DataNotAcceptableException.class, () -> {
            userService.resetUserPassword(TestConstants.TOKEN, userInfo);
        });

        assertThrows(DataNotAcceptableException.class, () -> {
            userService.resetUserPassword(TestConstants.TOKEN, userInfo);
        });

        userInfo.put(FieldConstants.PASSWORD, TestConstants.PASSWORD);

        //when
        when(userRepository.findByForgetPasswordToken(TestConstants.TOKEN)).thenReturn(null);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            userService.setUserPassword(TestConstants.TOKEN, userInfo);
        });

        User user = TestDataProvider.getUser();
        userInfo.put(FieldConstants.PASSWORD, "test-password-placeholder");
        user.setForgetPasswordTokenExpiresAt(DateUtil.addMinutesToCurrentDate(60));
        user.setPassword(null);
        when(userRepository.findByForgetPasswordShortTokenAndIsDeletedFalseAndIsActiveTrue(UserServiceImpl.hashResetToken(TestConstants.TOKEN))).thenReturn(user);
        when(userService.verifyJwtToken(TestConstants.TOKEN)).thenReturn(user);

        Map<String, Object> response = userService.setUserPassword(TestConstants.TOKEN, userInfo);
        assertNotNull(response);
    }


    @Test
    void resetUserPassword() {
        User user = TestDataProvider.getUser();
        Map<String, String> userInfo = new HashMap<>();
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.resetUserPassword(TestConstants.TOKEN, userInfo);
        });

        userInfo.put(FieldConstants.PASSWORD, "test-password-placeholder");
        user.setForgetPasswordTokenExpiresAt(DateUtil.addMinutesToCurrentDate(60));
        when(userRepository.findByForgetPasswordShortTokenAndIsDeletedFalseAndIsActiveTrue(UserServiceImpl.hashResetToken(TestConstants.TOKEN))).thenReturn(user);
        when(userService.verifyJwtToken(TestConstants.TOKEN)).thenReturn(user);

        Map<String, Object> response = userService.resetUserPassword(TestConstants.TOKEN, userInfo);
        assertNotNull(response);
    }

    @Test
    void deleteOrganizationUser() {
        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(null);
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHW);
        user.setRoles(Set.of(role));
        user.setInsightUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setReportUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setInsightId(TestConstants.TEN);
        ReflectionTestUtils.setField(userService,"supersetEnable",Boolean.TRUE);
        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("access_token", new Object());
        ResponseEntity<Map<String, Object>> responses = new ResponseEntity<>(hashMap, HttpStatus.CREATED);
        when(supersetUserURIInterface.supersetLogin(any())).thenReturn(responses);
        when(supersetUserURIInterface.supersetDelete(any(),any())).thenReturn(responses);

        assertThrows(DataNotAcceptableException.class, () -> userService.deleteOrganizationUser(requestDTO));
        requestDTO.setId(1L);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                requestDTO.getId(), Constants.ROLE_SUPER_USER)).thenReturn(true);
        assertThrows(DataNotAcceptableException.class, () -> userService.deleteOrganizationUser(requestDTO));
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                requestDTO.getId(), Constants.ROLE_SUPER_USER)).thenReturn(false);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        requestDTO.setId(1l);
        requestDTO.setTenantIds(List.of(1l, 2l));
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(user);
        List<UserSupervisor> userSupervisor = new ArrayList<>(TestDataProvider.getUserSupervisor());
        when(userSupervisorRepository.findByUserIdAndIsDeletedAndIsActive(any(), anyBoolean(), anyBoolean())).thenReturn(userSupervisor);
        UserResponseDTO response = userService.deleteOrganizationUser(requestDTO);
        assertNotNull(response);

        requestDTO.setTenantIds(List.of(1l));
        Role roleName = TestDataProvider.getRole();
        roleName.setName(Constants.ROLE_SUPER_ADMIN);
        user.setRoles(Set.of(roleName));
        user.setTenantId(TestConstants.ONE);
        user.setOrganizations(TestDataProvider.getSetOrganizations());
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(user);
        when(userSupervisorRepository.findByUserIdAndIsDeletedAndIsActive(any(), anyBoolean(), anyBoolean())).thenReturn(userSupervisor);
        UserResponseDTO userResponse = userService.deleteOrganizationUser(requestDTO);
        assertNotNull(userResponse);

        role = TestDataProvider.getRole();
        role.setName(Constants.PEER_SUPERVISOR);
        user.setRoles(Set.of(role));
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(user);
        userSupervisor.get(0).setSupervisorId(TestConstants.TWO);
        when(userSupervisorRepository.findBySupervisorIdAndIsDeletedAndIsActive(any(), anyBoolean(), anyBoolean())).thenReturn(userSupervisor);
        userResponse = userService.deleteOrganizationUser(requestDTO);
        assertNotNull(userResponse);
        TestDataProvider.cleanUp();
    }

    // The two tests that stood here - deleteOrganizationUser_rejectsWhenProgramOrganizerLinkedToSk
    // and _clearsMappingWhenProgramOrganizerNotLinked - covered
    // validateProgramOrganizerNotLinkedToSk, which blocked deleting or deactivating a PO while any
    // SK was mapped. That guard is deleted: the documented behaviour is that the operation CLOSES
    // the mappings. The replacements below assert the close, and the delete/deactivate modes.

    /**
     * Builds an open mapping row and a marker row for a PO and stubs the cascade lookup with both.
     */
    private List<SkProgramOrganizer> stubOpenRowsForProgramOrganizer(Long poId) {
        SkProgramOrganizer mapping = new SkProgramOrganizer(200L, poId);
        SkProgramOrganizer marker = new SkProgramOrganizer(null, poId);
        List<SkProgramOrganizer> openRows = List.of(mapping, marker);
        when(skProgramOrganizerRepository.findOpenRowsForUsers(List.of(poId))).thenReturn(openRows);
        return openRows;
    }

    @Test
    @DisplayName("deleteOrganizationUser closes a PO's mappings and marker row as deleted")
    void deleteOrganizationUser_closesProgramOrganizerRowsAsDeleted() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(1L);
        requestDTO.setTenantIds(List.of(1L));

        User poUser = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_PROGRAM_ORGANIZER);
        poUser.setRoles(Set.of(role));

        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                requestDTO.getId(), Constants.ROLE_SUPER_USER)).thenReturn(false);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(poUser);
        // Built before the stub, not inside it: SkProgramOrganizer extends BaseEntity, whose
        // createdBy initializer reads UserContextHolder at construction time. Constructing it
        // inside the when(...) argument runs that read mid-stub and Mockito reports it as an
        // unfinished stubbing.
        List<SkProgramOrganizer> openRows = stubOpenRowsForProgramOrganizer(poUser.getId());

        // No longer rejected: the PO is deleted and its team falls away with it.
        userService.deleteOrganizationUser(requestDTO);

        verify(skProgramOrganizerRepository).saveAll(openRows);
        openRows.forEach(row -> {
            assertNotNull(row.getEffectiveTo());
            assertNotNull(row.getDeletedAt());
            assertTrue(row.isDeleted());
            assertFalse(row.isActive());
        });
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deleteOrganizationUser saves nothing when the user is in no sk_po row")
    void deleteOrganizationUser_closesNothingWhenUserHasNoMappings() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(1L);
        requestDTO.setTenantIds(List.of(1l, 2l));

        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_PROGRAM_ORGANIZER);
        user.setRoles(Set.of(role));
        user.setInsightUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setReportUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setInsightId(TestConstants.TEN);
        ReflectionTestUtils.setField(userService,"supersetEnable",Boolean.TRUE);
        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("access_token", new Object());
        ResponseEntity<Map<String, Object>> responses = new ResponseEntity<>(hashMap, HttpStatus.CREATED);
        when(supersetUserURIInterface.supersetLogin(any())).thenReturn(responses);
        when(supersetUserURIInterface.supersetDelete(any(),any())).thenReturn(responses);

        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                requestDTO.getId(), Constants.ROLE_SUPER_USER)).thenReturn(false);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(user);
        List<UserSupervisor> userSupervisor = new ArrayList<>(TestDataProvider.getUserSupervisor());
        when(userSupervisorRepository.findByUserIdAndIsDeletedAndIsActive(any(), anyBoolean(), anyBoolean())).thenReturn(userSupervisor);
        when(skProgramOrganizerRepository.findOpenRowsForUsers(List.of(user.getId()))).thenReturn(List.of());

        UserResponseDTO response = userService.deleteOrganizationUser(requestDTO);

        assertNotNull(response);
        verify(skProgramOrganizerRepository).findOpenRowsForUsers(List.of(user.getId()));
        verify(skProgramOrganizerRepository, never()).saveAll(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deleteOrganizationUser cascades SS removal to admin-service when deleting a Shastiya Kormi")
    void deleteOrganizationUser_cascadesShasthyaShebikaRemovalForShastiyaKormi() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(1L);
        // Covers every organization on the user, so the delete takes the full-removal branch.
        requestDTO.setTenantIds(List.of(1L, 2L));

        User skUser = TestDataProvider.getUser();
        Role skRole = TestDataProvider.getRole();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        skUser.setRoles(Set.of(skRole));

        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                requestDTO.getId(), Constants.ROLE_SUPER_USER)).thenReturn(false);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(skUser);
        when(modelMapper.map(skUser, UserResponseDTO.class)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = userService.deleteOrganizationUser(requestDTO);

        assertNotNull(response);
        verify(adminApiInterface, times(1))
                .removeShasthyaShebikasByKormiId(anyString(), any(), eq(skUser.getId()));
        verify(userRepository, times(1)).save(skUser);
        assertTrue(skUser.isDeleted());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deleteOrganizationUser does not call admin-service when the deleted user is not a Shastiya Kormi")
    void deleteOrganizationUser_doesNotCascadeShasthyaShebikaRemovalForNonKormi() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(1L);
        requestDTO.setTenantIds(List.of(1L, 2L));

        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHW);
        user.setRoles(Set.of(role));

        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                requestDTO.getId(), Constants.ROLE_SUPER_USER)).thenReturn(false);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = userService.deleteOrganizationUser(requestDTO);

        assertNotNull(response);
        verify(adminApiInterface, never()).removeShasthyaShebikasByKormiId(anyString(), any(), anyLong());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deleteOrganizationUser skips the SS cascade when the Shastiya Kormi keeps another organization")
    void deleteOrganizationUser_doesNotCascadeWhenShastiyaKormiStillHasOrganization() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(1L);
        // Does not match the user's organization (id 2), so the user is only unlinked, not deleted.
        requestDTO.setTenantIds(List.of(99L));

        User skUser = TestDataProvider.getUser();
        Role skRole = TestDataProvider.getRole();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        skUser.setRoles(Set.of(skRole));

        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                requestDTO.getId(), Constants.ROLE_SUPER_USER)).thenReturn(false);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(skUser);
        when(modelMapper.map(skUser, UserResponseDTO.class)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = userService.deleteOrganizationUser(requestDTO);

        assertNotNull(response);
        assertFalse(skUser.isDeleted());
        verify(adminApiInterface, never()).removeShasthyaShebikasByKormiId(anyString(), any(), anyLong());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deleteOrganizationUser fails and leaves the Shastiya Kormi intact when the SS cascade fails")
    void deleteOrganizationUser_failsWhenShasthyaShebikaCascadeFails() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(1L);
        requestDTO.setTenantIds(List.of(1L, 2L));

        User skUser = TestDataProvider.getUser();
        Role skRole = TestDataProvider.getRole();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        skUser.setRoles(Set.of(skRole));

        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                requestDTO.getId(), Constants.ROLE_SUPER_USER)).thenReturn(false);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(skUser);
        // Built up front: the constructor itself touches the static MessageFormat mock,
        // which would otherwise interrupt the stubbing below.
        ServicesException cascadeFailure = new ServicesException(20001, "admin-service unavailable");
        when(adminApiInterface.removeShasthyaShebikasByKormiId(anyString(), any(), eq(skUser.getId())))
                .thenThrow(cascadeFailure);

        // The cascade failure must abort the whole deletion so the transaction rolls back,
        // rather than leaving SS / ss_sub_village rows behind with no SK owner.
        assertThrows(ServicesException.class, () -> userService.deleteOrganizationUser(requestDTO));

        assertFalse(skUser.isDeleted());
        verify(userRepository, never()).save(any(User.class));
        // The cascade runs before every irreversible step, so none of them was reached.
        verify(userTokenRepository, never()).findByUserIdAndIsActiveTrue(anyLong());
        verify(fhirServiceApiInterface, never()).deleteUser(anyString(), any(), any(), any());
        verify(supersetUserURIInterface, never()).supersetDelete(any(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deactivateOrganizationUser closes a PO's rows without marking them deleted")
    void deactivateOrganizationUser_closesProgramOrganizerRowsWithoutDeleting() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(1L);

        User poUser = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_PROGRAM_ORGANIZER);
        poUser.setRoles(Set.of(role));

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(poUser);
        List<SkProgramOrganizer> openRows = stubOpenRowsForProgramOrganizer(poUser.getId());

        userService.deactivateOrganizationUser(requestDTO);

        verify(skProgramOrganizerRepository).saveAll(openRows);
        openRows.forEach(row -> {
            assertNotNull(row.getEffectiveTo());
            assertFalse(row.isActive());
            // The distinction that matters: deactivation is not deletion, and only the flag below
            // tells them apart afterwards.
            assertFalse(row.isDeleted());
            assertNull(row.getDeletedAt());
        });
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deactivateOrganizationUser saves nothing when the user is in no sk_po row")
    void deactivateOrganizationUser_closesNothingWhenUserHasNoMappings() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(1L);

        User poUser = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_PROGRAM_ORGANIZER);
        poUser.setRoles(Set.of(role));

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(requestDTO.getId())).thenReturn(poUser);
        when(skProgramOrganizerRepository.findOpenRowsForUsers(List.of(poUser.getId()))).thenReturn(List.of());

        userService.deactivateOrganizationUser(requestDTO);

        verify(skProgramOrganizerRepository).findOpenRowsForUsers(List.of(poUser.getId()));
        verify(skProgramOrganizerRepository, never()).saveAll(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("activateDeactivateUser closes every affected user's rows when deactivating in bulk")
    void activateDeactivateUser_bulkDeactivation_closesMappings() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        List<Long> tenantIds = List.of(TestConstants.ONE);
        List<User> users = TestDataProvider.getUsers();
        List<Long> userIds = users.stream().map(User::getId).toList();
        SkProgramOrganizer openRow = new SkProgramOrganizer(200L, userIds.get(0));
        List<SkProgramOrganizer> openRows = List.of(openRow);

        when(userRepository.findUsersByTenantIds(tenantIds, true)).thenReturn(users);
        when(userRepository.saveAll(users)).thenReturn(users);
        when(skProgramOrganizerRepository.findOpenRowsForUsers(userIds)).thenReturn(openRows);

        userService.activateDeactivateUser(tenantIds, false);

        verify(skProgramOrganizerRepository).saveAll(openRows);
        assertNotNull(openRow.getEffectiveTo());
        assertFalse(openRow.isDeleted());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("activateDeactivateUser gives a reactivated PO a fresh marker row and no team")
    void activateDeactivateUser_reactivation_opensMarkerRowWithoutReopeningMappings() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        List<Long> tenantIds = List.of(TestConstants.ONE);
        List<User> users = TestDataProvider.getUsers();
        List<Long> userIds = users.stream().map(User::getId).toList();
        Long poId = userIds.get(0);

        when(userRepository.findUsersByTenantIds(tenantIds, false)).thenReturn(users);
        when(userRepository.saveAll(users)).thenReturn(users);
        when(userRepository.findIdsByIdInAndRoleName(userIds, Constants.ROLE_PROGRAM_ORGANIZER))
                .thenReturn(List.of(poId));
        when(skProgramOrganizerRepository.findByPoIdInAndSkIdIsNullAndEffectiveToIsNull(List.of(poId)))
                .thenReturn(List.of());

        userService.activateDeactivateUser(tenantIds, true);

        ArgumentCaptor<List<SkProgramOrganizer>> captor = ArgumentCaptor.forClass(List.class);
        verify(skProgramOrganizerRepository).saveAll(captor.capture());
        List<SkProgramOrganizer> saved = captor.getValue();
        assertEquals(1, saved.size());
        // A marker row, not a revived mapping: reactivation never reopens a closed row.
        assertNull(saved.get(0).getSkId());
        assertEquals(poId, saved.get(0).getPoId());
        verify(skProgramOrganizerRepository, never()).findOpenRowsForUsers(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("activateDeactivateUser does not add a second marker row on reactivation")
    void activateDeactivateUser_reactivation_doesNotDuplicateMarkerRow() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        List<Long> tenantIds = List.of(TestConstants.ONE);
        List<User> users = TestDataProvider.getUsers();
        List<Long> userIds = users.stream().map(User::getId).toList();
        Long poId = userIds.get(0);
        List<SkProgramOrganizer> existingMarker = List.of(new SkProgramOrganizer(null, poId));

        when(userRepository.findUsersByTenantIds(tenantIds, false)).thenReturn(users);
        when(userRepository.saveAll(users)).thenReturn(users);
        when(userRepository.findIdsByIdInAndRoleName(userIds, Constants.ROLE_PROGRAM_ORGANIZER))
                .thenReturn(List.of(poId));
        when(skProgramOrganizerRepository.findByPoIdInAndSkIdIsNullAndEffectiveToIsNull(List.of(poId)))
                .thenReturn(existingMarker);

        userService.activateDeactivateUser(tenantIds, true);

        verify(skProgramOrganizerRepository, never()).saveAll(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("activateDeactivateUser touches no sk_po row when no user holds the PO role")
    void activateDeactivateUser_reactivation_ignoresNonProgramOrganizers() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        List<Long> tenantIds = List.of(TestConstants.ONE);
        List<User> users = TestDataProvider.getUsers();
        List<Long> userIds = users.stream().map(User::getId).toList();

        when(userRepository.findUsersByTenantIds(tenantIds, false)).thenReturn(users);
        when(userRepository.saveAll(users)).thenReturn(users);
        when(userRepository.findIdsByIdInAndRoleName(userIds, Constants.ROLE_PROGRAM_ORGANIZER))
                .thenReturn(List.of());

        userService.activateDeactivateUser(tenantIds, true);

        verify(skProgramOrganizerRepository, never()).saveAll(any());
        verify(skProgramOrganizerRepository, never()).save(any(SkProgramOrganizer.class));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getProgramOrganizersByVillageIds returns empty list without querying when villageIds is null or empty")
    void getProgramOrganizersByVillageIds_nullOrEmptyVillageIds_returnsEmptyListWithoutQuery() {
        assertTrue(userService.getProgramOrganizersByVillageIds(null).isEmpty());
        assertTrue(userService.getProgramOrganizersByVillageIds(List.of()).isEmpty());
        verify(userRepository, never()).findActiveProgramOrganizerUsersByVillageIds(any(), any());
    }

    @Test
    @DisplayName("getProgramOrganizersByVillageIds queries distinct non-null village ids with the PO role")
    void getProgramOrganizersByVillageIds_success_returnsRepositoryResult() {
        List<Long> villageIds = new ArrayList<>(Arrays.asList(62L, 62L, null, 63L));
        User po = TestDataProvider.getUser();
        po.setId(99L);
        when(userRepository.findActiveProgramOrganizerUsersByVillageIds(anySet(), eq(Constants.ROLE_PROGRAM_ORGANIZER)))
                .thenReturn(List.of(po));

        List<User> result = userService.getProgramOrganizersByVillageIds(villageIds);

        assertEquals(1, result.size());
        assertEquals(Long.valueOf(99L), result.get(0).getId());
        ArgumentCaptor<Set<Long>> captor = ArgumentCaptor.forClass(Set.class);
        verify(userRepository).findActiveProgramOrganizerUsersByVillageIds(captor.capture(), eq(Constants.ROLE_PROGRAM_ORGANIZER));
        assertEquals(Set.of(62L, 63L), captor.getValue());
    }


    @Test
    @DisplayName("getShasthyaKormiLinkStatus returns empty list without querying when villageIds is null or empty")
    void getShasthyaKormiLinkStatus_nullOrEmptyVillageIds_returnsEmptyListWithoutQuery() {
        assertTrue(userService.getShasthyaKormiLinkStatus(null).isEmpty());
        assertTrue(userService.getShasthyaKormiLinkStatus(List.of()).isEmpty());
        verify(userRepository, never()).findActiveShasthyaKormiUsersByVillageIds(any(), any());
    }

    @Test
    @DisplayName("getShasthyaKormiLinkStatus queries distinct non-null village ids with the SK role")
    void getShasthyaKormiLinkStatus_deduplicatesVillageIds() {
        List<Long> villageIds = new ArrayList<>(Arrays.asList(62L, 62L, null, 63L));
        User shasthyaKormi = TestDataProvider.getUser();
        shasthyaKormi.setId(99L);
        List<User> candidates = List.of(shasthyaKormi);
        when(userRepository.findActiveShasthyaKormiUsersByVillageIds(anySet(), eq(Constants.ROLE_SHASTIYA_KORMI)))
                .thenReturn(candidates);

        List<ShasthyaKormiLinkStatusDTO> result = userService.getShasthyaKormiLinkStatus(villageIds);

        assertEquals(1, result.size());
        ArgumentCaptor<Set<Long>> captor = ArgumentCaptor.forClass(Set.class);
        verify(userRepository).findActiveShasthyaKormiUsersByVillageIds(captor.capture(),
                eq(Constants.ROLE_SHASTIYA_KORMI));
        assertEquals(Set.of(62L, 63L), captor.getValue());
    }

    @Test
    @DisplayName("getShasthyaKormiLinkStatus marks a mapped SK linked and carries its PO id")
    void getShasthyaKormiLinkStatus_marksMappedShasthyaKormiAsLinked() {
        User linked = TestDataProvider.getUser();
        linked.setId(99L);
        User unlinked = TestDataProvider.getUser();
        unlinked.setId(100L);
        List<User> candidates = List.of(linked, unlinked);
        List<SkProgramOrganizer> openRows = List.of(new SkProgramOrganizer(99L, 58L));
        when(userRepository.findActiveShasthyaKormiUsersByVillageIds(anySet(), eq(Constants.ROLE_SHASTIYA_KORMI)))
                .thenReturn(candidates);
        when(skProgramOrganizerRepository.findBySkIdInAndEffectiveToIsNull(List.of(99L, 100L)))
                .thenReturn(openRows);

        List<ShasthyaKormiLinkStatusDTO> result = userService.getShasthyaKormiLinkStatus(List.of(62L));

        assertEquals(2, result.size());
        // Both are returned, linked and unlinked alike - the client decides what to disable, and
        // this is what keeps a PO's own SKs visible on its own edit form.
        ShasthyaKormiLinkStatusDTO linkedDto = result.get(0);
        assertTrue(linkedDto.isLinked());
        assertEquals(Long.valueOf(58L), linkedDto.getLinkedPoId());
        ShasthyaKormiLinkStatusDTO unlinkedDto = result.get(1);
        assertFalse(unlinkedDto.isLinked());
        assertNull(unlinkedDto.getLinkedPoId());
    }

    @Test
    @DisplayName("getShasthyaKormiLinkStatus does not query mappings when no candidate matches")
    void getShasthyaKormiLinkStatus_noCandidates_skipsMappingLookup() {
        when(userRepository.findActiveShasthyaKormiUsersByVillageIds(anySet(), eq(Constants.ROLE_SHASTIYA_KORMI)))
                .thenReturn(List.of());

        assertTrue(userService.getShasthyaKormiLinkStatus(List.of(62L)).isEmpty());

        verify(skProgramOrganizerRepository, never()).findBySkIdInAndEffectiveToIsNull(any());
    }

    @Test
    void shouldReturnAllMobileUsersWhenExist() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        List<User> mockUsers = new ArrayList<>();
        User mockUser = new User();
        mockUsers.add(mockUser);

        when(userRepository.findAllBySuiteAccess(any())).thenReturn(mockUsers);

        List<UserResponseDTO> response = userService.getAllMobileUsers();

        verify(userRepository, times(1)).findAllBySuiteAccess(any());
        TestDataProvider.cleanUp();
        assertNotNull(response);
        assertEquals(1, response.size());
    }

    @Test
    void shouldReturnEmptyListWhenNoMobileUsersExist() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        String client = UserContextHolder.getUserDto().getClient();
        when(userRepository.findAllBySuiteAccess(client)).thenReturn(Collections.emptyList());

        List<UserResponseDTO> response = userService.getAllMobileUsers();

        verify(userRepository, times(1)).findAllBySuiteAccess(client);
        TestDataProvider.cleanUp();
        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void shouldReturnAllUsersByTenantIdWhenExist() {
        SearchRequestDTO mockRequest = new SearchRequestDTO();
        mockRequest.setTenantId(1L);
        List<User> mockUsers = new ArrayList<>();
        User mockUser = new User();
        mockUsers.add(mockUser);

        when(userRepository.findAllByTenantId(List.of(mockRequest.getTenantId()))).thenReturn(Collections.emptyList());

        List<UserResponseDTO> response = userService.getAllUsersByTenantId(mockRequest);

        verify(userRepository, times(1)).findAllByTenantId(List.of(mockRequest.getTenantId()));
        assertNotNull(response);
        assertEquals(0, response.size());
    }

    @Test
    void shouldReturnEmptyListWhenNoUsersByTenantIdExist() {
        SearchRequestDTO mockRequest = new SearchRequestDTO();
        mockRequest.setTenantId(1L);

        when(userRepository.findAllByTenantId(List.of(mockRequest.getTenantId()))).thenReturn(Collections.emptyList());

        List<UserResponseDTO> response = userService.getAllUsersByTenantId(mockRequest);

        verify(userRepository, times(1)).findAllByTenantId(List.of(mockRequest.getTenantId()));
        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void shouldThrowDataNotFoundExceptionWhenTenantIdIsNull() {
        SearchRequestDTO mockRequest = new SearchRequestDTO();

        assertThrows(DataNotFoundException.class, () -> userService.getAllUsersByTenantId(mockRequest));
    }

    @Test
    void changeSiteUserPassword() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        assertThrows(DataNotAcceptableException.class, () -> userService.changeSiteUserPassword(request));

        // When user is not found
        request.setUserId(1L);
        request.setNewPassword("TestPassword");
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getUserId())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> userService.changeSiteUserPassword(request));

        // When FHIR service throws exception
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any()))
            .thenThrow(new RuntimeException("FHIR service error"));
        assertThrows(RuntimeException.class, () -> userService.changeSiteUserPassword(request));
    }

    @Test
    void addPeerSupervisors() {
        List<Long> linkedSupervisorIds = List.of(1L);
        List<User> users = List.of(TestDataProvider.getUser());
        Organization organization = TestDataProvider.getOrganization();

        when(userRepository.findByIdIn(linkedSupervisorIds)).thenReturn(users);
        userService.addPeerSupervisors(linkedSupervisorIds, organization);

        organization.setId(2L);
        userService.addPeerSupervisors(linkedSupervisorIds, organization);
    }

    @Test
    void createSuperAdmin() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        List<UserRequestDTO> requests = List.of(TestDataProvider.getUserRequestDTO());

        userService.createSuperAdmin(requests);
        TestDataProvider.cleanUp();
    }

    @Test
    void removeSuperAdmin() {
        assertThrows(DataNotAcceptableException.class, () -> userService.removeSuperAdmin(null));

        User user = TestDataProvider.getUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        userService.removeSuperAdmin(1L);

        user.setDeleted(Boolean.TRUE);
        assertThrows(DataConflictException.class, () -> userService.removeSuperAdmin(1L));
    }

    @Test
    void setUserPassword() {
        Map<String, String> userInfo = new HashMap<>();
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.setUserPassword(TestConstants.TOKEN, userInfo);
        });

//        String token = TestConstants.TOKEN;
//        Map<String, String> userInfo = new HashMap<String, String>();
//        userInfo.put(FieldConstants.PASSWORD, TestConstants.PASSWORD);
//        User user = TestDataProvider.getUser();
//        user.setForgetPasswordToken(token);
//        when(userRepository.findByForgetPasswordToken(token)).thenReturn(user);
//        when(userService.verifyJwtToken(token)).thenReturn(user);
//
//        Map<String, Object> response = userService.setUserPassword(token, userInfo);
//        assertNotNull(response);
    }

    @Test
    void getSuperAdminUsers() {
        SearchRequestDTO searchRequest = TestDataProvider.getSearchRequestDTO();
        Pageable pageable = Pagination.setPagination(searchRequest.getSkip(), searchRequest.getLimit(), Constants.UPDATED_AT,
                Constants.BOOLEAN_FALSE);
        User user = TestDataProvider.getUser();
        Page<User> users = new PageImpl<User>(List.of(user));

        when(userRepository.getSuperAdminUsers(Constants.ROLE_SUPER_ADMIN, searchRequest.getSearchTerm(), pageable)).thenReturn(users);

        ResponseListDTO<UserSuperAdminDto> response = userService.getSuperAdminUsers(searchRequest);
        assertNotNull(response);
    }

    @Test
    void deleteOrganizationUsers() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        List<User> users = List.of(TestDataProvider.getUser());

        when(userRepository.findByOrganizations_IdAndIsDeletedAndIsActive(request.getTenantId(), false, true)).thenReturn(users);

        userService.deleteOrganizationUsers(request);
        TestDataProvider.cleanUp();
    }

    @Test
    void deleteOrganizationUsers_if() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        User user = TestDataProvider.getUser();
        user.setOrganizations(new HashSet<>());
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);
        List<User> users = List.of(user);

        when(userRepository.findByOrganizations_IdAndIsDeletedAndIsActive(request.getTenantId(), false, true)).thenReturn(users);

        userService.deleteOrganizationUsers(request);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deleteOrganizationUsers closes mappings only for the users it actually deleted")
    void deleteOrganizationUsers_closesMappingsForDeletedUsersOnly() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();

        // Holds no organization once the tenant's is removed, so it is deleted outright.
        User deletedUser = TestDataProvider.getUser();
        deletedUser.setOrganizations(new HashSet<>());
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_PROGRAM_ORGANIZER);
        deletedUser.setRoles(Set.of(role));
        List<User> users = List.of(deletedUser);
        SkProgramOrganizer openRow = new SkProgramOrganizer(200L, deletedUser.getId());
        List<SkProgramOrganizer> openRows = List.of(openRow);

        when(userRepository.findByOrganizations_IdAndIsDeletedAndIsActive(request.getTenantId(), false, true))
                .thenReturn(users);
        when(skProgramOrganizerRepository.findOpenRowsForUsers(List.of(deletedUser.getId())))
                .thenReturn(openRows);

        userService.deleteOrganizationUsers(request);

        verify(skProgramOrganizerRepository).saveAll(openRows);
        assertTrue(openRow.isDeleted());
        assertNotNull(openRow.getDeletedAt());
        TestDataProvider.cleanUp();
    }

    @Test
    void getUserProfile() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        User user = TestDataProvider.getUser();

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(user.getId())).thenReturn(user);

        UserResponseDTO response = userService.getUserProfile();
        assertNotNull(response);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUserProfile returns the web permission keys of the user's active roles (UHIS-3797)")
    void getUserProfile_returnsPermissionKeysOfActiveRoles() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        User user = TestDataProvider.getUser();
        Role dso = new Role();
        dso.setId(46L);
        dso.setName("MULTI_DISTRICT_ADMIN");
        dso.setSuiteAccessName("admin");
        Role inactive = new Role();
        inactive.setId(47L);
        inactive.setName("RETIRED_ROLE");
        inactive.setSuiteAccessName("admin");
        inactive.setActive(false);
        user.setRoles(new HashSet<>(List.of(dso, inactive)));
        List<String> keys = List.of("BRANCH_VIEW", "REGION_VIEW");
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(user.getId())).thenReturn(user);
        when(roleService.getUiPermissionKeys(List.of("MULTI_DISTRICT_ADMIN"))).thenReturn(keys);

        UserResponseDTO response = userService.getUserProfile();

        assertEquals(keys, response.getPermissions());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("getUserProfile returns an empty key list for a role with no keys (UHIS-3797)")
    void getUserProfile_roleWithoutKeys_returnsEmptyPermissions() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        User user = TestDataProvider.getUser();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(user.getId())).thenReturn(user);

        UserResponseDTO response = userService.getUserProfile();

        assertNotNull(response.getPermissions());
        assertTrue(response.getPermissions().isEmpty());
        TestDataProvider.cleanUp();
    }

    @Test
    void validatePeerSupervisors() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setIds(List.of(1L));
        List<UserSupervisor> userSupervisors = List.of(new UserSupervisor(1l, 2l));

        when(userSupervisorRepository
                .findBySupervisorIdInAndIsDeletedAndIsActive(request.getIds(),
                        false, true)).thenReturn(userSupervisors);

        userService.validatePeerSupervisors(request);
    }

    @Test
    void getPasswordResetUrl() {
        String url = "url";
        String originalUrl = "originalUrl";
        ValueOperations operations = mock(ValueOperations.class);
        operations.set(url, null);
        when(redisTemplate.opsForValue()).thenReturn(operations);
        assertThrows(DataNotFoundException.class, () -> userService.getPasswordResetUrl(url));

        when(operations.get(url)).thenReturn(originalUrl);
        assertEquals(originalUrl, userService.getPasswordResetUrl(url));
    }


    @Test
    void testGetUserByRoleName() {
        //given
        List<User> users = TestDataProvider.getUsers();

        //when
        when(userRepository.getUsersByRole(TestConstants.ROLE_NAME)).thenReturn(users);

        //then
        List<User> userList = userService.getUserByRoleName(TestConstants.ROLE_NAME);
        Assertions.assertEquals(users.size(), userList.size());
    }

    @Test
    void toVerifySiteAdminValidateUsers() {
        //given
        SearchRequestDTO requestData = new SearchRequestDTO();
        requestData.setUserId(TestConstants.ONE);
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setNewPassword(TestConstants.PASSWORD);
        requestData.setParentOrganizationId(TestConstants.FIVE);
        requestData.setIgnoreTenantId(TestConstants.ZERO);
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_DISTRICT_ADMIN);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        UserResponseDTO userDTO = TestDataProvider.getUserResponseDTO();
        userDTO.setRoles(roles);
//        UserDTO loggedUserDTO = TestDataProvider.getUserDTO();
        UserContextDTO loggedUserDTO = new UserContextDTO();
        loggedUserDTO.setId(TestConstants.ONE);
        Role loggedUserRole = TestDataProvider.getRole();
        loggedUserRole.setName(Constants.ROLE_HEALTH_FACILITY_ADMIN);
        loggedUserDTO.setRoles(List.of(loggedUserRole));
        loggedUserDTO.setIsSuperUser(Boolean.FALSE);
        loggedUserDTO.setTenantId(TestConstants.ONE);
        //when
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        // Override with specific user context for this test
        TestDataProvider.getUserDtoMock(false);
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        doNothing().when(organizationService).validateParentOrganization(TestConstants.ONE, user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userDTO);


        //then
        UserResponseDTO userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse.getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(requestData);
        TestDataProvider.cleanUp();
    }

    @Test
    void toVerifySiteAdminValidateUserException() {
        //given
        SearchRequestDTO requestData = new SearchRequestDTO();
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setTenantId(TestConstants.ONE);
        requestData.setIgnoreTenantId(TestConstants.ONE);

        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_HEALTH_FACILITY_ADMIN);
        role.setGroupName(Constants.GROUP_NAME_SPICE);
        user.getRoles().clear();
        user.getRoles().add(role);
        user.setTenantId(TestConstants.TWO);

        UserResponseDTO userDTO = TestDataProvider.getUserResponseDTO();
        userDTO.setDefaultRoleName(Constants.ROLE_HEALTH_FACILITY_ADMIN);

        // Set up logged in user context
        UserContextDTO loggedUserDTO = new UserContextDTO();
        loggedUserDTO.setId(TestConstants.ONE);
        Role loggedUserRole = TestDataProvider.getRole();
        loggedUserRole.setName(Constants.ROLE_HEALTH_FACILITY_ADMIN);
        loggedUserDTO.setRoles(List.of(loggedUserRole));
        loggedUserDTO.setIsSuperUser(Boolean.FALSE);
        loggedUserDTO.setTenantId(TestConstants.ONE);

        //when
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        // Override with specific user context for this test - need to set role to HEALTH_FACILITY_ADMIN
        TestDataProvider.setUserContextDTO(loggedUserDTO);
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(requestData.getEmail())).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userDTO);

        //then
        assertThrows(InvalidPathException.class, () -> userService.validateUser(requestData));
        TestDataProvider.cleanUp();
    }

    @Test
    void testValidateUser() {
        //given
        SearchRequestDTO requestData = TestDataProvider.getSearchRequestDTO();
        requestData.setIgnoreTenantId(TestConstants.ONE);
        User user = TestDataProvider.getUser();
        UserResponseDTO userDTO = TestDataProvider.getUserResponseDTO();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_DISTRICT_ADMIN);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        userDTO.setRoles(roles);
//        UserDTO loggedUserDTO = TestDataProvider.getUserDTO();
//        loggedUserDTO.setId(TestConstants.ONE);
//        loggedUserDTO.setRoles(Set.of(TestDataProvider.getRole()));
//        loggedUserDTO.setIsSuperUser(Boolean.FALSE);
//        loggedUserDTO.setTenantId(TestConstants.ONE);
        UserContextDTO loggedUserDTO = new UserContextDTO();
        loggedUserDTO.setId(TestConstants.ONE);
        loggedUserDTO.setRoles(List.of(TestDataProvider.getRole()));
        loggedUserDTO.setIsSuperUser(Boolean.FALSE);
        loggedUserDTO.setTenantId(TestConstants.ONE);
        
        //when
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        // Override with specific user context for this test
        TestDataProvider.getUserDtoMock(false);
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userDTO);
        //then
        UserResponseDTO userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse.getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(user);

        //given
        requestData.setIgnoreTenantId(null);
        requestData.setParentOrganizationId(TestConstants.ONE);
        //then
        userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse.getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(user);
        TestDataProvider.cleanUp();
    }


    @Test
    void testValidateUserWithNull() {
        //given
        SearchRequestDTO requestData = TestDataProvider.getSearchRequestDTO();
        User user = null;

        //when
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);

        //then
        UserResponseDTO userDTO = userService.validateUser(requestData);
        Assertions.assertNull(userDTO);
    }

    @Test
    void toVerifyValidateUser() {
        //given
        SearchRequestDTO requestData = new SearchRequestDTO();
        requestData.setUserId(TestConstants.ONE);
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setNewPassword(TestConstants.PASSWORD);
        requestData.setParentOrganizationId(TestConstants.FIVE);
        requestData.setIgnoreTenantId(TestConstants.ZERO);
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_DISTRICT_ADMIN);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        UserResponseDTO userDTO = TestDataProvider.getUserResponseDTO();
        userDTO.setRoles(roles);
//        UserDTO loggedUserDTO = TestDataProvider.getUserDTO();
        UserContextDTO loggedUserDTO = new UserContextDTO();
        loggedUserDTO.setId(TestConstants.ONE);
        loggedUserDTO.setRoles(List.of(TestDataProvider.getRole()));
        loggedUserDTO.setIsSuperUser(Boolean.FALSE);
        loggedUserDTO.setTenantId(TestConstants.ONE);

        //when
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        // Override with specific user context for this test
        TestDataProvider.getUserDtoMock(false);
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        doNothing().when(organizationService).validateParentOrganization(TestConstants.ONE, user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userDTO);

        //then
        UserResponseDTO userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse.getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(requestData);
        TestDataProvider.cleanUp();
    }

    @Test
    void checkDataConflictException() {
        //given
        SearchRequestDTO requestData = new SearchRequestDTO();
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setTenantId(TestConstants.ONE);

        User user = TestDataProvider.getUser();
        user.setActive(true);
        user.setTenantId(TestConstants.ONE);

        // Set up SPICE role
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_DISTRICT_ADMIN);
        role.setGroupName(Constants.GROUP_NAME_SPICE);
        user.getRoles().clear();
        user.getRoles().add(role);

        UserResponseDTO userDTO = TestDataProvider.getUserResponseDTO();
        userDTO.setDefaultRoleName(Constants.ROLE_DISTRICT_ADMIN);

        //when
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        // Mock isCommunityApp to return true to trigger the community app validation path
        TestDataProvider.mockIsCommunityApp(true);
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(requestData.getEmail())).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userDTO);

        //then
        assertThrows(DataConflictException.class, () -> userService.validateUser(requestData));
        TestDataProvider.cleanUp();
    }

    @Test
    void getUserVillagesOfPeerSupervisorWithPaginationTest() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        Pageable pageable = Pagination.setPagination(request.getSkip(), request.getLimit(),
                Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> userMap = objectMapper.convertValue(TestDataProvider.getUser(), Map.class);
        Page<Map<String, Object>> users = new PageImpl<>(List.of(userMap));
        when(userRepository.getUsersMappedToPeerSupervisorWithPagination(request.getUserId(), request.getUserIds(), request.getVillageIds(), pageable)).thenReturn(users);

        List<UserVillageDTO> response = userService.getUserVillagesOfPeerSupervisorWithPagination(request);

        Assertions.assertNull(response);
    }

    @Test
    void updateUserTermsAndConditionDetailsById() {
        //given
        TestDataProvider.init();
        User user = TestDataProvider.getUser();
        User existingUser = TestDataProvider.getUser();
        existingUser.setIsTermsAndConditionsAccepted(Boolean.TRUE);

        //when
        TestDataProvider.getStaticMock();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(TestConstants.ONE)).thenReturn(user);
        when(userRepository.save(existingUser)).thenReturn(existingUser);

        //then
        userService.updateUserTermsAndConditionDetailsById();
        verify(userRepository, atLeastOnce()).findByIdAndIsDeletedFalseAndIsActiveTrue(TestConstants.ONE);
        TestDataProvider.cleanUp();
    }

    @Test
    void updateUserTermsAndConditionDetailsByIdException() {
        //given
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(TestConstants.ONE)).thenReturn(null);
        Assert.assertThrows(DataNotFoundException.class, () -> userService.updateUserTermsAndConditionDetailsById());

        //given
        User user = TestDataProvider.getUser();
        user.setIsTermsAndConditionsAccepted(Boolean.TRUE);

        //when
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(TestConstants.ONE)).thenReturn(user);
        Assert.assertThrows(DataNotAcceptableException.class, () -> userService.updateUserTermsAndConditionDetailsById());
        TestDataProvider.cleanUp();
    }

    @Test
    void activateDeactivateUser() {
        TestDataProvider.init();
        List<Long> tenantIds = List.of(TestConstants.ONE);
        boolean isActive = Boolean.TRUE;
        List<User> users = TestDataProvider.getUsers();
        List<String> fhirUsers = List.of(TestConstants.USER_NAME);

        //when
        TestDataProvider.getStaticMock();
        when(userRepository.findUsersByTenantIds(tenantIds, !isActive)).thenReturn(users);
        when(userRepository.saveAll(users)).thenReturn(users);
        when(fhirServiceApiInterface.activateDeactivateUsers(CommonUtil.getAuthToken(),
                CommonUtil.getClient(), fhirUsers, isActive)).thenReturn(new UserRequestDTO());

        //then
        Boolean result = userService.activateDeactivateUser(tenantIds, isActive);
        Assertions.assertNotNull(result);
        TestDataProvider.cleanUp();
    }

    @Test
    void getLockedUsers() {
        TestDataProvider.init();
        SearchRequestDTO requestObject = TestDataProvider.getSearchRequestDTO();
        requestObject.setSearchTerm(Constants.USER_SEARCH_TERM);
        //then
        Map<String, Object> result = userService.getLockedUsers(requestObject);
        Assertions.assertNotNull(result);
        TestDataProvider.cleanUp();
    }

    @Test
    void getLockedUsers_if() {
        SearchRequestDTO requestObject = TestDataProvider.getSearchRequestDTO();
        requestObject.setSearchTerm(Constants.USER_SEARCH_TERM);
        requestObject.setRoleType(Constants.ROLE_HEALTH_FACILITY_ADMIN);
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setId(123L);
        User user = new User();
        //then
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        // Override with specific user context for this test
        TestDataProvider.getUserDtoMock(false);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(123L)).thenReturn(user);

        Map<String, Object> result = userService.getLockedUsers(requestObject);
        Assertions.assertNotNull(result);
        TestDataProvider.cleanUp();
    }

    @Test
    void getLockedUsers_elseIf() {
        SearchRequestDTO requestObject = TestDataProvider.getSearchRequestDTO();
        requestObject.setSearchTerm(Constants.USER_SEARCH_TERM);
        requestObject.setTenantId(null);
        requestObject.setRoleType(null);

        //then
        Map<String, Object> result = userService.getLockedUsers(requestObject);
        Assertions.assertNotNull(result);
    }

    @Test
    void getLockedUsers_else() {
        SearchRequestDTO requestObject = TestDataProvider.getSearchRequestDTO();
        requestObject.setSearchTerm(Constants.USER_SEARCH_TERM);
        Organization organization = TestDataProvider.getOrganization();
        User user = TestDataProvider.getUser();
        Page<User> lockedUsers =  new PageImpl<User>(List.of(user));
        Pageable pageable = Pagination.setPagination(requestObject.getSkip(), requestObject.getLimit(),
                Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);
        when(organizationService.getOrganizationById(requestObject.getTenantId())).thenReturn(organization);
        when(userRepository.getLockedUsers("searchTerm", TestDataProvider.getSearchRequestDTO().getTenantIds(), pageable )).thenReturn(lockedUsers);
        //then
        Map<String, Object> result = userService.getLockedUsers(requestObject);
        Assertions.assertNotNull(result);
    }

    @Test
    void getUserListByRoleNames_returnsEmptyWhenRoleNamesMissing() {
        CommonRequestDTO requestDTO = new CommonRequestDTO();
        requestDTO.setRoleNames(Collections.emptyList());

        List<UserRoleSummaryDTO> result = userService.getUserListByRoleNames(requestDTO);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
        verifyNoInteractions(roleService, userRepository);
    }

    @Test
    void getUserListByRoleNames_returnsEmptyWhenRolesNotResolved() {
        CommonRequestDTO requestDTO = new CommonRequestDTO();
        requestDTO.setRoleNames(List.of("PO"));
        when(roleService.getRolesByName(requestDTO.getRoleNames())).thenReturn(Collections.emptySet());

        List<UserRoleSummaryDTO> result = userService.getUserListByRoleNames(requestDTO);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
        verify(userRepository, never()).findUsersByRoleIds(anyList());
        verify(userRepository, never()).findUsersByRoleIdsAndChiefdomId(anyList(), anyLong());
    }

    @Test
    void getUserListByRoleNames_withoutChiefdom_usesRoleIdsQueryAndBuildsName() {
        Role role = new Role();
        role.setId(10L);
        role.setName("PO");

        User user = new User();
        user.setId(1L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setRoles(Set.of(role));

        CommonRequestDTO requestDTO = new CommonRequestDTO();
        requestDTO.setRoleNames(List.of("PO"));
        when(roleService.getRolesByName(requestDTO.getRoleNames())).thenReturn(Set.of(role));
        when(userRepository.findUsersByRoleIds(List.of(10L))).thenReturn(List.of(user));

        List<UserRoleSummaryDTO> result = userService.getUserListByRoleNames(requestDTO);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("John Doe", result.get(0).getName());
        Assertions.assertEquals("PO", result.get(0).getRole());
        verify(userRepository).findUsersByRoleIds(List.of(10L));
        verify(userRepository, never()).findUsersByRoleIdsAndChiefdomId(anyList(), anyLong());
    }

    @Test
    void getUserListByRoleNames_withChiefdom_usesChiefdomQueryAndHandlesBlankName() {
        Role role = new Role();
        role.setId(11L);
        role.setName("SK");

        User user = new User();
        user.setId(2L);
        user.setFirstName("   ");
        user.setLastName(null);
        user.setRoles(Set.of(role));

        CommonRequestDTO requestDTO = new CommonRequestDTO();
        requestDTO.setRoleNames(List.of("SK"));
        requestDTO.setChiefdomId(100L);
        when(roleService.getRolesByName(requestDTO.getRoleNames())).thenReturn(Set.of(role));
        when(userRepository.findUsersByRoleIdsAndChiefdomId(List.of(11L), 100L)).thenReturn(List.of(user));

        List<UserRoleSummaryDTO> result = userService.getUserListByRoleNames(requestDTO);

        Assertions.assertEquals(1, result.size());
        Assertions.assertNull(result.get(0).getName());
        verify(userRepository).findUsersByRoleIdsAndChiefdomId(List.of(11L), 100L);
        verify(userRepository, never()).findUsersByRoleIds(anyList());
    }

    @Test
    void getUserListByRoleNames_throwsWhenIdProvidedWithoutChiefdomId() {
        CommonRequestDTO requestDTO = new CommonRequestDTO();
        requestDTO.setRoleNames(List.of("PO"));
        requestDTO.setId(55L);

        Role role = new Role();
        role.setId(1L);
        when(roleService.getRolesByName(requestDTO.getRoleNames())).thenReturn(Set.of(role));

        Assertions.assertThrows(BadRequestException.class, () -> userService.getUserListByRoleNames(requestDTO));
        verify(userRepository, never()).findUsersByRoleIds(anyList());
        verify(userRepository, never()).findUsersByRoleIdsAndChiefdomId(anyList(), anyLong());
    }

    @Test
    void updateSuperAdmin_ThrowsException() {
        UserSuperAdminDto userDto = new UserSuperAdminDto();
        userDto.setId(null);
        Assertions.assertThrows(DataNotAcceptableException.class, () -> userService.updateSuperAdmin(userDto));
    }

    @Test
    void testChangeSiteUserPassword_NullRequest_ThrowsException() {
        DataNotAcceptableException exception = assertThrows(DataNotAcceptableException.class, () -> {
            userService.changeSiteUserPassword(null);
        });

        assertTrue(exception.getMessage().contains("Invalid request for password reset.")); // or the expected message content
    }

    @Test
    void testChangeSiteUserPassword_Success() {
        // Arrange
        Long userId = 1L;
        String newPassword = "newPassword123";

        SearchRequestDTO request = new SearchRequestDTO();
        request.setUserId(userId);
        request.setNewPassword(newPassword);

        User user = new User();
        user.setId(userId);
        user.setActive(true);
        user.setDeleted(false);

        Mockito.when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                userId, Constants.ROLE_SUPER_USER)).thenReturn(false);
        Mockito.when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(user);

        // Act
        userService.changeSiteUserPassword(request);

        // Assert: verify all fields updated by setPassword
        assertNull(user.getPassword());
        assertTrue(com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials.matches(user, newPassword));
        assertFalse(user.getIsBlocked());
        assertNull(user.getBlockedDate());
        assertNull(user.getInvalidLoginTime());
        assertNull(user.getForgetPasswordTime());
        assertEquals(Constants.ZERO, user.getInvalidLoginAttempts());
        assertEquals(Constants.ZERO, user.getForgetPasswordCount());
        assertNull(user.getForgetPasswordToken());
        assertNull(user.getForgetPasswordShortToken());

        // Verify save called once with updated user
        Mockito.verify(userRepository, Mockito.times(1)).save(user);
    }

    @Test
    void testChangeSiteUserPassword_SuperUser_ThrowsException() {
        Long userId = 1L;
        SearchRequestDTO request = new SearchRequestDTO();
        request.setUserId(userId);
        request.setNewPassword("newPassword123");

        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                userId, Constants.ROLE_SUPER_USER)).thenReturn(true);

        DataNotAcceptableException exception =
                assertThrows(DataNotAcceptableException.class, () -> userService.changeSiteUserPassword(request));
        assertTrue(exception.getMessage().contains("Password cannot set for this user."));
        verify(userRepository, never()).findByIdAndIsDeletedFalseAndIsActiveTrue(anyLong());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changeSiteUsersPassword_Success() {
        // Given
        final SearchRequestDTO request = new SearchRequestDTO();
        request.setUserId(1L);
        request.setNewPassword("TestPassword");
        final User user = TestDataProvider.getUser();

        // When
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                request.getUserId(), Constants.ROLE_SUPER_USER)).thenReturn(false);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getUserId())).thenReturn(user);
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Then
        assertDoesNotThrow(() -> userService.changeSiteUserPassword(request));
        verify(userRepository).save(any(User.class));
    }

    @Test
    void changeSiteUsersPassword_Exceptions() {
        // Test case 1: When request is null
        assertThrows(DataNotAcceptableException.class, () -> userService.changeSiteUserPassword(null));

        // Test case 2: When userId is null
        final SearchRequestDTO request1 = new SearchRequestDTO();
        request1.setNewPassword("TestPassword");
        assertThrows(DataNotAcceptableException.class, () -> userService.changeSiteUserPassword(request1));

        // Test case 3: When newPassword is null
        final SearchRequestDTO request2 = new SearchRequestDTO();
        request2.setUserId(1L);
        assertThrows(DataNotAcceptableException.class, () -> userService.changeSiteUserPassword(request2));

        // Test case 4: When newPassword is blank
        final SearchRequestDTO request3 = new SearchRequestDTO();
        request3.setUserId(1L);
        request3.setNewPassword("   ");
        assertThrows(DataNotAcceptableException.class, () -> userService.changeSiteUserPassword(request3));

        // Test case 5: When user is not found
        final SearchRequestDTO request4 = new SearchRequestDTO();
        request4.setUserId(1L);
        request4.setNewPassword("TestPassword");
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                request4.getUserId(), Constants.ROLE_SUPER_USER)).thenReturn(false);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request4.getUserId())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> userService.changeSiteUserPassword(request4));

        // Test case 6: When user is super user
        final SearchRequestDTO request5 = new SearchRequestDTO();
        request5.setUserId(2L);
        request5.setNewPassword("TestPassword");
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                request5.getUserId(), Constants.ROLE_SUPER_USER)).thenReturn(true);
        DataNotAcceptableException exception =
                assertThrows(DataNotAcceptableException.class, () -> userService.changeSiteUserPassword(request5));
        assertTrue(exception.getMessage().contains("Password cannot set for this user."));
    }

    @Test
    void testDeleteUserTokenByUserName_ExceptionHandling() {
        // Arrange
        String username = "testUser";
        Long userId = 1L;

        Mockito.when(userTokenRepository.findByUserIdAndIsActiveTrue(userId))
                .thenThrow(new RuntimeException("DB error"));

        // Act
        userService.deleteUserTokenByUserName(username, userId);

        // Verify no further interactions with redisTemplate or saveAll
        Mockito.verifyNoInteractions(redisTemplate);
        Mockito.verify(userTokenRepository, Mockito.never()).saveAll(Mockito.any());
    }


    @Test
    void testDeleteUserTokenByUserName_Success() {
        // Arrange
        String username = "testUser";
        Long userId = 1L;

        UserToken token1 = new UserToken();
        token1.setAuthToken("token1");
        token1.setActive(true);

        UserToken token2 = new UserToken();
        token2.setAuthToken("token2");
        token2.setActive(true);

        List<UserToken> userTokens = Arrays.asList(token1, token2);

        Mockito.when(userTokenRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(userTokens);

        // Build expected tokens list BEFORE calling the method under test
        List<String> expectedTokens = userTokens.stream()
                .map(authToken -> new StringBuilder()
                        .append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                        .append(Constants.COLON).append(username).append(Constants.COLON)
                        .append(authToken.getAuthToken()).toString())
                .toList();

        // Act
        userService.deleteUserTokenByUserName(username, userId);

        // Assert
        Mockito.verify(redisTemplate).delete(expectedTokens);

        for (UserToken token : userTokens) {
            assertFalse(token.isActive());
            assertNull(token.getAuthToken());
        }

        Mockito.verify(userTokenRepository).saveAll(userTokens);
    }

    @Test
    void testDeleteUserTokenByUserName_NoTokens() {
        // Given
        String username = "testuser";
        Long userId = 1L;
        User user = TestDataProvider.getUser();
        user.setId(userId);
        user.setUsername(username);

        when(userRepository.getUserByUsername(username)).thenReturn(user);
        when(userTokenRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(new ArrayList<>());

        // When
        userService.deleteUserTokenByUserName(username, userId);

        // Then
        verify(userTokenRepository, never()).deleteAll(anyList());
    }

    @Test
    void deactivateHealthFacilityUser_Success() {
        // Given
        SearchRequestDTO requestDTO = TestDataProvider.getSearchRequestDTO();
        requestDTO.setId(1L);
        requestDTO.setTenantId(2L);
        List<User> users = List.of(TestDataProvider.getUser());
        HealthFacility healthFacility = new HealthFacility();
        healthFacility.setId(1L);
        List<Village> villages = new ArrayList<>();
        Village village = new Village();
        village.setId(1L);
        villages.add(village);
        healthFacility.setLinkedVillages(new ArrayList<>(villages));

        // Mock UserContextHolder and CommonUtil
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setAuthorization("test-auth-token");
        userContextDTO.setClient("test-client");
        userContextDTO.setId(1L);

        try (MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);
             MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class)) {

            userContextHolder.when(UserContextHolder::getUserDto).thenReturn(userContextDTO);
            commonUtil.when(CommonUtil::getAuthToken).thenReturn("test-auth-token");
            commonUtil.when(CommonUtil::getAuthCookie).thenReturn("test-cookie");
            commonUtil.when(CommonUtil::getClient).thenReturn("test-client");

            // When
            when(userRepository.findAllUsersInHealthFacility(requestDTO.getTenantId(), Constants.BOOLEAN_TRUE))
                .thenReturn(users);
            when(adminApiInterface.getHealthFacilityById(anyString(), anyString(), eq(requestDTO.getId())))
                .thenReturn(healthFacility);

            // Then
            userService.deactivateHealthFacilityUser(requestDTO);

            // Verify
            verify(userRepository, times(1)).findAllUsersInHealthFacility(requestDTO.getTenantId(), Constants.BOOLEAN_TRUE);
            verify(adminApiInterface, times(1)).getHealthFacilityById(anyString(), anyString(), eq(requestDTO.getId()));
        }
    }

    @Test
    void validateUserConvertsUsernameAndEmailToLowerCase() {
        //given
        User user = TestDataProvider.getUser();
        user.setUsername("TestUser@Example.COM");
        user.setEmail("TestEmail@Example.COM");
        user.setPhoneNumber(TestConstants.PHONE_NUMBER);
        user.setCountryCode(TestConstants.COUNTRY_CODE);

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        //when
        when(userRepository.getUserByUsernameOrPhoneNumberOrEmail(
                "testuser@example.com", TestConstants.PHONE_NUMBER,
                "testemail@example.com", TestConstants.COUNTRY_CODE))
                .thenReturn(null);
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.createUser(user, true);
        TestDataProvider.cleanUp();

        //then
        Assertions.assertNotNull(result);
        Assertions.assertEquals("testuser@example.com", user.getUsername());
        Assertions.assertEquals("testemail@example.com", user.getEmail());
    }

    @Test
    void validateUserConvertsAlreadyLowercaseValues() {
        //given
        User user = TestDataProvider.getUser();
        user.setUsername("alreadylower@test.com");
        user.setEmail("alreadylower@test.com");
        user.setPhoneNumber(TestConstants.PHONE_NUMBER);
        user.setCountryCode(TestConstants.COUNTRY_CODE);

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        //when
        when(userRepository.getUserByUsernameOrPhoneNumberOrEmail(
                "alreadylower@test.com", TestConstants.PHONE_NUMBER,
                "alreadylower@test.com", TestConstants.COUNTRY_CODE))
                .thenReturn(null);
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.createUser(user, true);
        TestDataProvider.cleanUp();

        //then
        Assertions.assertNotNull(result);
        Assertions.assertEquals("alreadylower@test.com", user.getUsername());
        Assertions.assertEquals("alreadylower@test.com", user.getEmail());
    }

    @Test
    void validateUserHandlesNullEmail() {
        //given
        User user = TestDataProvider.getUser();
        user.setUsername("TestUser@Example.COM");
        user.setEmail(null);
        user.setPhoneNumber(TestConstants.PHONE_NUMBER);
        user.setCountryCode(TestConstants.COUNTRY_CODE);

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        //when
        when(userRepository.getUserByUsernameOrPhoneNumberOrEmail(
                "testuser@example.com", TestConstants.PHONE_NUMBER,
                null, TestConstants.COUNTRY_CODE))
                .thenReturn(null);
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.createUser(user, true);
        TestDataProvider.cleanUp();

        //then
        Assertions.assertNotNull(result);
        Assertions.assertEquals("testuser@example.com", user.getUsername());
        Assertions.assertNull(user.getEmail());
    }

    @Test
    void validateUserDuplicateCheckUsesLowercaseValues() {
        //given
        User user = TestDataProvider.getUser();
        user.setUsername("DUPLICATE@TEST.COM");
        user.setEmail("DUPLICATE@TEST.COM");
        user.setPhoneNumber(TestConstants.PHONE_NUMBER);
        user.setCountryCode(TestConstants.COUNTRY_CODE);
        User existingUser = TestDataProvider.getUser();

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        //when
        when(userRepository.getUserByUsernameOrPhoneNumberOrEmail(
                "duplicate@test.com", TestConstants.PHONE_NUMBER,
                "duplicate@test.com", TestConstants.COUNTRY_CODE))
                .thenReturn(existingUser);

        //then
        Assertions.assertThrows(SpiceValidation.class, () -> userService.createUser(user, true));
        TestDataProvider.cleanUp();
    }

    @Mock
    UserResponseDTO mockUserResponseDTO;

    @Mock
    User mockUser;

    @Test
    void testGetUserDetails_WithSKRole_ShouldPopulateShasthyaShebikas() {
        // Given
        Long userId = 1L;
        User user = TestDataProvider.getUser();
        user.setId(userId);
        Role skRole = new Role();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        user.setRoles(Set.of(skRole));

        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setId(userId);
        responseDTO.setRoles(Set.of(skRole));

        List<com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO> ssList = new ArrayList<>();
        com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO ssDTO =
                new com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO();
        ssDTO.setId(1L);
        ssDTO.setName("Test SS");
        ssDTO.setSsId("SS01");
        ssList.add(ssDTO);

        Map<Long, List<com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO>> ssMap =
                Map.of(userId, ssList);

        try (MockedStatic<CommonUtil> mockedCommonUtil = mockStatic(CommonUtil.class);
             MockedStatic<UserSelectedTenantContextHolder> tenantHolder = mockStatic(UserSelectedTenantContextHolder.class)) {

            mockedCommonUtil.when(CommonUtil::getAuthToken).thenReturn("test-token");
            tenantHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1L);

            doNothing().when(geoScopeService).assertUserAccessible(userId);
            when(userRepository.findByIdAndIsDeletedFalse(userId)).thenReturn(user);
            when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(responseDTO);
            when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(null);
            when(villageRepository.getHealthFacilityIdByIds(any())).thenReturn(new ArrayList<>());
            AdminServiceApiResponse<Map<Long, List<ShasthyaShebikaDTO>>> ssApiResponse = new AdminServiceApiResponse<>();
            ssApiResponse.setData(ssMap);
            when(adminApiInterface.getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList()))
                    .thenReturn(ssApiResponse);

            // When
            UserResponseDTO result = userService.getUserDetails(userId);

            // Then
            assertNotNull(result);
            assertNotNull(result.getShasthyaShebikas());
            assertEquals(1, result.getShasthyaShebikas().size());
            assertEquals("Test SS", result.getShasthyaShebikas().get(0).getName());
            verify(adminApiInterface, times(1)).getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList());
        }
    }

    @Test
    void testGetUserDetails_WithSKRole_IncludeShasthyaShebikasFalse_ShouldNotCallAdminService() {
        // Given
        Long userId = 1L;
        User user = TestDataProvider.getUser();
        user.setId(userId);
        Role skRole = new Role();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        user.setRoles(Set.of(skRole));

        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setId(userId);
        responseDTO.setRoles(Set.of(skRole));

        doNothing().when(geoScopeService).assertUserAccessible(userId);
        when(userRepository.findByIdAndIsDeletedFalse(userId)).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(responseDTO);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(null);

        // When
        UserResponseDTO result = userService.getUserDetails(userId, false);

        // Then
        assertNotNull(result);
        assertNull(result.getShasthyaShebikas());
        verify(adminApiInterface, never()).getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList());
    }

    @Test
    @DisplayName("getUserDetails fills an SK's Program Organizer from the open sk_po row, for the SK form")
    void testGetUserDetails_WithOpenMapping_ShouldPopulateProgramOrganizer() {
        Long skId = 1L;
        Long poId = 58L;
        User user = TestDataProvider.getUser();
        user.setId(skId);
        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setId(skId);
        User programOrganizer = TestDataProvider.getUser();
        programOrganizer.setId(poId);
        UserResponseDTO programOrganizerResponse = new UserResponseDTO();
        programOrganizerResponse.setId(poId);
        SkProgramOrganizer mapping = new SkProgramOrganizer(skId, poId);
        List<SkProgramOrganizer> openMappings = List.of(mapping);

        doNothing().when(geoScopeService).assertUserAccessible(skId);
        when(userRepository.findByIdAndIsDeletedFalse(skId)).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(responseDTO);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(skId)).thenReturn(null);
        when(skProgramOrganizerRepository.findBySkIdAndEffectiveToIsNull(skId)).thenReturn(openMappings);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(poId)).thenReturn(programOrganizer);
        when(modelMapper.map(programOrganizer, UserResponseDTO.class)).thenReturn(programOrganizerResponse);

        UserResponseDTO result = userService.getUserDetails(skId, false);

        assertNotNull(result.getProgramOrganizer());
        assertEquals(poId, result.getProgramOrganizer().getId());
    }

    @Test
    @DisplayName("getUserDetails leaves the Program Organizer empty when the SK has no open sk_po row")
    void testGetUserDetails_WithoutOpenMapping_ShouldLeaveProgramOrganizerNull() {
        Long skId = 1L;
        User user = TestDataProvider.getUser();
        user.setId(skId);
        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setId(skId);

        doNothing().when(geoScopeService).assertUserAccessible(skId);
        when(userRepository.findByIdAndIsDeletedFalse(skId)).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(responseDTO);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(skId)).thenReturn(null);
        when(skProgramOrganizerRepository.findBySkIdAndEffectiveToIsNull(skId)).thenReturn(List.of());

        UserResponseDTO result = userService.getUserDetails(skId, false);

        assertNull(result.getProgramOrganizer());
        verify(userRepository, never()).findByIdAndIsDeletedFalseAndIsActiveTrue(anyLong());
    }

    @Test
    void testGetUserDetails_WithNonSKRole_ShouldNotFetchShasthyaShebikas() {
        // Given
        Long userId = 1L;
        User user = TestDataProvider.getUser();
        user.setId(userId);
        
        Role otherRole = new Role();
        otherRole.setName("OTHER_ROLE");
        user.setRoles(Set.of(otherRole));
        
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(userId);
        userResponseDTO.setRoles(Set.of(otherRole));

        doNothing().when(geoScopeService).assertUserAccessible(userId);
        when(userRepository.findByIdAndIsDeletedFalse(userId)).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userResponseDTO);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId)).thenReturn(null);
        when(villageRepository.getHealthFacilityIdByIds(any())).thenReturn(new ArrayList<>());

        // When
        UserResponseDTO result = userService.getUserDetails(userId);

        // Then
        assertNotNull(result);
        assertNull(result.getShasthyaShebikas());
        verify(adminApiInterface, never()).getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList());
    }

    @Test
    void testGetUserProfile_WithSKRole_ShouldPopulateShasthyaShebikas() {
        // Given
        User user = TestDataProvider.getUser();
        user.setId(1L);
        
        Role skRole = new Role();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        user.setRoles(Set.of(skRole));
        
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(1L);
        userResponseDTO.setRoles(Set.of(skRole));
        
        List<com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO> ssList = new ArrayList<>();
        Map<Long, List<com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO>> ssMap = 
                Map.of(1L, ssList);

        try (MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);
             MockedStatic<CommonUtil> commonUtil = mockStatic(CommonUtil.class);
             MockedStatic<UserSelectedTenantContextHolder> tenantHolder = mockStatic(UserSelectedTenantContextHolder.class)) {
            
            UserContextDTO userContextDTO = new UserContextDTO();
            userContextDTO.setId(1L);
            userContextHolder.when(UserContextHolder::getUserDto).thenReturn(userContextDTO);
            
            commonUtil.when(CommonUtil::getClient).thenReturn("mob");
            commonUtil.when(CommonUtil::getAuthToken).thenReturn("test-token");
            tenantHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1L);
            
            when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(1L)).thenReturn(user);
            when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userResponseDTO);
            AdminServiceApiResponse<Map<Long, List<ShasthyaShebikaDTO>>> ssApiResponse = new AdminServiceApiResponse<>();
            ssApiResponse.setData(ssMap);
            when(adminApiInterface.getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList()))
                    .thenReturn(ssApiResponse);

            // When
            UserResponseDTO result = userService.getUserProfile();

            // Then
            assertNotNull(result);
            verify(adminApiInterface, times(1)).getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList());
        }
    }

    @Test
    void testGetUser_WithSKRole_ShouldPopulateShasthyaShebikas() {
        // Given
        Long userId = 1L;
        User user = TestDataProvider.getUser();
        user.setId(userId);
        
        Role skRole = new Role();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        user.setRoles(Set.of(skRole));
        
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(userId);
        userResponseDTO.setRoles(Set.of(skRole));
        
        List<com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO> ssList = new ArrayList<>();
        Map<Long, List<com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO>> ssMap = 
                Map.of(userId, ssList);

        try (MockedStatic<CommonUtil> mockedCommonUtil = mockStatic(CommonUtil.class);
             MockedStatic<UserSelectedTenantContextHolder> tenantHolder = mockStatic(UserSelectedTenantContextHolder.class)) {
            
            mockedCommonUtil.when(CommonUtil::getAuthToken).thenReturn("test-token");
            tenantHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1L);

            when(userRepository.findByIdAndIsDeletedFalse(userId)).thenReturn(user);
            when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userResponseDTO);
            AdminServiceApiResponse<Map<Long, List<ShasthyaShebikaDTO>>> ssApiResponse = new AdminServiceApiResponse<>();
            ssApiResponse.setData(ssMap);
            when(adminApiInterface.getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList()))
                    .thenReturn(ssApiResponse);

            // When
            UserResponseDTO result = userService.getUser(userId);

            // Then
            assertNotNull(result);
            verify(adminApiInterface, times(1)).getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList());
        }
    }

    @Test
    void testMapUsersToUserResponseDTO_WithSKUsers_ShouldPopulateShasthyaShebikasInBulk() {
        // Given
        User skUser1 = TestDataProvider.getUser();
        skUser1.setId(1L);
        Role skRole = new Role();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        skUser1.setRoles(Set.of(skRole));
        
        User skUser2 = TestDataProvider.getUser();
        skUser2.setId(2L);
        skUser2.setRoles(Set.of(skRole));
        
        User regularUser = TestDataProvider.getUser();
        regularUser.setId(3L);
        Role otherRole = new Role();
        otherRole.setName("OTHER_ROLE");
        regularUser.setRoles(Set.of(otherRole));
        
        List<User> users = List.of(skUser1, skUser2, regularUser);
        
        List<com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO> ssList1 = new ArrayList<>();
        com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO ssDTO1 = 
                new com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO();
        ssDTO1.setId(1L);
        ssDTO1.setName("SS 1");
        ssList1.add(ssDTO1);
        
        Map<Long, List<com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO>> ssMap = 
                Map.of(1L, ssList1, 2L, Collections.emptyList());

        try (MockedStatic<UserContextHolder> mockedUserContextHolder = mockStatic(UserContextHolder.class);
             MockedStatic<CommonUtil> mockedCommonUtil = mockStatic(CommonUtil.class);
             MockedStatic<UserSelectedTenantContextHolder> tenantHolder = mockStatic(UserSelectedTenantContextHolder.class)) {

            UserContextDTO userContextDTO = new UserContextDTO();
            userContextDTO.setClient("mob");
            mockedUserContextHolder.when(UserContextHolder::getUserDto).thenReturn(userContextDTO);

            mockedCommonUtil.when(CommonUtil::getAuthToken).thenReturn("test-token");
            mockedCommonUtil.when(CommonUtil::getClient).thenReturn("mob");
            tenantHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1L);
            
            when(userRepository.findAllBySuiteAccess("mob")).thenReturn(users);
            AdminServiceApiResponse<Map<Long, List<ShasthyaShebikaDTO>>> ssApiResponse = new AdminServiceApiResponse<>();
            ssApiResponse.setData(ssMap);
            when(adminApiInterface.getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList()))
                    .thenReturn(ssApiResponse);

            // When
            List<UserResponseDTO> result = userService.getAllMobileUsers();

            // Then - Verify that SS API was called with both SK user IDs
            assertNotNull(result);
            verify(adminApiInterface, atLeastOnce()).getShasthyaShebikasByShasthyaKormiId(
                    eq("test-token"), eq(1L), argThat(list -> list.contains(1L) && list.contains(2L)));
        }
    }

    /**
     * UHIS-2990: a failing admin-service Shasthya Shebika lookup must degrade to an empty list, never to a failed
     * request. In prod the lookup blocked for 133-300 s against a dead admin-service backend and then threw
     * {@link RetryableException}; the user lookup itself still has to succeed.
     */
    @Test
    void getUser_withSkRole_returnsAnEmptyShasthyaShebikaList_whenTheAdminServiceCallTimesOut() {
        assertGetUserDegradesGracefully(shasthyaShebikaLookupTimeout());
    }

    @Test
    void getUser_withSkRole_returnsAnEmptyShasthyaShebikaList_whenTheAdminServiceCallFailsOutright() {
        assertGetUserDegradesGracefully(new IllegalStateException("admin-service returned an unreadable response"));
    }

    /**
     * The failure prod actually saw: the Feign call to admin-service never reached a live backend and gave up on the
     * TCP connect after ~135 s.
     */
    private RetryableException shasthyaShebikaLookupTimeout() {
        Request request = Request.create(Request.HttpMethod.POST,
                "http://admin-service:8086/shasthya-shebika/by-shasthya-kormi-id",
                Map.of(), new byte[0], StandardCharsets.UTF_8, null);
        return new RetryableException(-1, "connect timed out", Request.HttpMethod.POST,
                new SocketTimeoutException("connect timed out"), (Long) null, request);
    }

    private void assertGetUserDegradesGracefully(RuntimeException adminServiceFailure) {
        Long userId = 1L;
        User user = TestDataProvider.getUser();
        user.setId(userId);
        Role skRole = new Role();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        user.setRoles(Set.of(skRole));

        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(userId);
        userResponseDTO.setRoles(Set.of(skRole));

        try (MockedStatic<CommonUtil> mockedCommonUtil = mockStatic(CommonUtil.class);
             MockedStatic<UserSelectedTenantContextHolder> tenantHolder = mockStatic(UserSelectedTenantContextHolder.class)) {

            mockedCommonUtil.when(CommonUtil::getAuthToken).thenReturn("test-token");
            tenantHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1L);

            when(userRepository.findByIdAndIsDeletedFalse(userId)).thenReturn(user);
            when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(userResponseDTO);
            when(adminApiInterface.getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList()))
                    .thenThrow(adminServiceFailure);

            // When - the admin-service lookup blows up
            UserResponseDTO result = userService.getUser(userId);

            // Then - the user is still returned, with the Shasthya Shebikas degraded to an empty list
            assertNotNull(result);
            assertNotNull(result.getShasthyaShebikas());
            assertTrue(result.getShasthyaShebikas().isEmpty());
            verify(adminApiInterface, times(1)).getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList());
        }
    }

    /**
     * UHIS-2990: the bulk lookup has the same contract - every Shasthya Kormi in the page comes back with an empty
     * list rather than the whole listing failing.
     */
    @Test
    void getAllMobileUsers_returnsEmptyShasthyaShebikaLists_whenTheBulkAdminServiceCallFails() {
        User skUser = TestDataProvider.getUser();
        skUser.setId(1L);
        Role skRole = new Role();
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        skUser.setRoles(Set.of(skRole));

        try (MockedStatic<UserContextHolder> mockedUserContextHolder = mockStatic(UserContextHolder.class);
             MockedStatic<CommonUtil> mockedCommonUtil = mockStatic(CommonUtil.class);
             MockedStatic<UserSelectedTenantContextHolder> tenantHolder = mockStatic(UserSelectedTenantContextHolder.class)) {

            UserContextDTO userContextDTO = new UserContextDTO();
            userContextDTO.setClient("mob");
            mockedUserContextHolder.when(UserContextHolder::getUserDto).thenReturn(userContextDTO);
            mockedCommonUtil.when(CommonUtil::getAuthToken).thenReturn("test-token");
            mockedCommonUtil.when(CommonUtil::getClient).thenReturn("mob");
            tenantHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1L);

            when(userRepository.findAllBySuiteAccess("mob")).thenReturn(List.of(skUser));
            when(adminApiInterface.getShasthyaShebikasByShasthyaKormiId(anyString(), anyLong(), anyList()))
                    .thenThrow(shasthyaShebikaLookupTimeout());

            // When
            List<UserResponseDTO> result = userService.getAllMobileUsers();

            // Then
            assertNotNull(result);
            result.forEach(userResponse -> {
                assertNotNull(userResponse.getShasthyaShebikas());
                assertTrue(userResponse.getShasthyaShebikas().isEmpty());
            });
        }
    }

    /**
     * Asserts that geo-scoped HO/DM/AM admin list calls pass the role-level visibility SQL parameters:
     * loggedInUserId, applyRoleLevelFilter=true, and viewerRoleLevel matching the caller's admin role level.
     */
    private void assertHierarchyRoleLevelVisibilitySqlParams(
            String roleName,
            long roleLevel,
            GeoScope geoScope,
            boolean chiefdomScoped) {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        TestDataProvider.mockValidSearchData(true);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                eq(TestConstants.ONE), eq(Constants.ROLE_SUPER_USER))).thenReturn(false);

        when(geoScopeService.resolveForCurrentUser()).thenReturn(geoScope);
        doNothing().when(geoScopeService).applyUserListScope(any());

        RoleDTO defaultRole = new RoleDTO();
        defaultRole.setName(roleName);
        defaultRole.setLevel(roleLevel);
        defaultRole.setSuiteAccessName(Constants.CLIENT_ADMIN);
        defaultRole.setHierarchyVisibilityScoped(true);
        when(roleService.getLoggedUserDefaultAdminRole()).thenReturn(defaultRole);

        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setCountryId(1L);
        request.setSearchTerm("admin");
        request.setSkip(0);
        request.setLimit(10);
        request.setIsSiteUsers(Constants.BOOLEAN_FALSE);
        request.setIsFacilityUsersOnly(Constants.BOOLEAN_FALSE);
        request.setTenantIds(null);
        request.setTenantId(null);
        request.setRoleNames(Collections.emptyList());

        when(roleService.getRoleGroups(request)).thenReturn(Map.of(Constants.GROUP_NAME_SPICE, List.of()));
        when(roleService.findAllByGroupNamesIn(any())).thenReturn(Collections.emptySet());
        when(organizationUtil.getParentChildTenantMap()).thenReturn(Collections.emptyMap());

        ArgumentCaptor<Long> loggedInUserIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Boolean> applyFilterCaptor = ArgumentCaptor.forClass(Boolean.class);
        ArgumentCaptor<Long> viewerLevelCaptor = ArgumentCaptor.forClass(Long.class);

        if (chiefdomScoped) {
            when(userRepository.getUsersnativeWithChiefdomScope(
                    any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(),
                    eq(geoScope.getChiefdomIds()),
                    loggedInUserIdCaptor.capture(),
                    applyFilterCaptor.capture(),
                    viewerLevelCaptor.capture(),
                    anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));
        } else {
            when(userRepository.getUsersnativeWithDistrictScope(
                    any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(),
                    eq(geoScope.getDistrictIds()),
                    loggedInUserIdCaptor.capture(),
                    applyFilterCaptor.capture(),
                    viewerLevelCaptor.capture(),
                    anyBoolean(), any())).thenReturn(new PageImpl<>(List.of()));
        }

        userService.getUsersByTenants(request);

        assertEquals(TestConstants.ONE, loggedInUserIdCaptor.getValue());
        assertTrue(applyFilterCaptor.getValue());
        assertEquals(Long.valueOf(roleLevel), viewerLevelCaptor.getValue());

        if (chiefdomScoped) {
            verify(userRepository).getUsersnativeWithChiefdomScope(
                    any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(),
                    eq(geoScope.getChiefdomIds()),
                    eq(TestConstants.ONE), eq(true), eq(roleLevel), anyBoolean(), any());
        } else {
            verify(userRepository).getUsersnativeWithDistrictScope(
                    any(), any(), any(), any(), any(), any(), anyBoolean(), anyBoolean(),
                    eq(geoScope.getDistrictIds()),
                    eq(TestConstants.ONE), eq(true), eq(roleLevel), anyBoolean(), any());
        }

        TestDataProvider.cleanUp();
    }

    @Test
    void getUserVillageIds_returnsDistinctNonNullIdsWithoutLoadingTheVillages() {
        when(userRepository.existsByIdAndIsDeletedFalseAndIsActiveTrue(159L)).thenReturn(true);
        when(userRepository.findVillageIdsByUserId(159L)).thenReturn(Arrays.asList(10L, 10L, null, 20L));

        assertEquals(List.of(10L, 20L), userService.getUserVillageIds(159L));
        verify(userRepository, never()).findByIdAndIsDeletedFalseAndIsActiveTrue(any());
    }

    @Test
    void getUserVillageIds_unknownUser_throwsNotFound() {
        when(userRepository.existsByIdAndIsDeletedFalseAndIsActiveTrue(159L)).thenReturn(false);

        assertThrows(DataNotFoundException.class, () -> userService.getUserVillageIds(159L));
        verify(userRepository, never()).findVillageIdsByUserId(any());
    }

    @Test
    void getUserResponseById_mapsTheRolesAndVillagesOfTheLoadedUser() {
        User user = TestDataProvider.getUser();
        user.setId(5L);
        user.getVillages().add(TestDataProvider.getVillage());
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(5L)).thenReturn(user);

        UserResponseDTO response = userService.getUserResponseById(5L);

        assertEquals(Long.valueOf(5L), response.getId());
        assertEquals(1, response.getVillages().size());
        assertFalse(response.getRoles().isEmpty());
    }

    @Test
    void getUserResponsesByIds_mapsEveryActiveUser() {
        User first = TestDataProvider.getUser();
        first.setId(5L);
        User second = TestDataProvider.getUser();
        second.setId(6L);
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(5L, 6L), false, true))
                .thenReturn(List.of(first, second));

        List<UserResponseDTO> response = userService.getUserResponsesByIds(List.of(5L, 6L));

        assertEquals(2, response.size());
        assertEquals(Long.valueOf(6L), response.get(1).getId());
    }

    @Test
    void getUserByRoleName_returnsTheUsersFoundByRole() {
        User user = TestDataProvider.getUser();
        when(userRepository.getUsersByRole("SHASTIYA_KORMI")).thenReturn(List.of(user));

        assertEquals(List.of(user), userService.getUserByRoleName("SHASTIYA_KORMI"));
    }

    @Test
    void getUsersByIdsAsMap_keysTheLoadedUsersById() {
        User user = TestDataProvider.getUser();
        user.setId(5L);
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(5L), false, true)).thenReturn(List.of(user));

        assertEquals(Map.of(5L, user), userService.getUsersByIdsAsMap(List.of(5L)));
    }

    @Test
    void addPeerSupervisors_addsTheManagedOrganizationToTheSupervisors() {
        User supervisor = TestDataProvider.getUser();
        supervisor.setOrganizations(new HashSet<>());
        Organization detached = new Organization();
        detached.setId(7L);
        Organization managed = new Organization();
        managed.setId(7L);
        when(userRepository.findByIdIn(List.of(1L))).thenReturn(List.of(supervisor));
        when(organizationService.getOrganizationById(7L)).thenReturn(managed);

        userService.addPeerSupervisors(List.of(1L), detached);

        assertEquals(1, supervisor.getOrganizations().size());
        org.junit.jupiter.api.Assertions.assertSame(managed, supervisor.getOrganizations().iterator().next());
        verify(userRepository).saveAll(List.of(supervisor));
    }

    @Test
    void addPeerSupervisors_andActivateHealthFacilityUser_runInATransaction() throws NoSuchMethodException {
        assertNotNull(UserServiceImpl.class.getMethod("addPeerSupervisors", List.class, Organization.class)
                .getAnnotation(org.springframework.transaction.annotation.Transactional.class));
        assertNotNull(UserServiceImpl.class.getMethod("activateHealthFacilityUser", SearchRequestDTO.class)
                .getAnnotation(org.springframework.transaction.annotation.Transactional.class));
    }

    @Test
    void addOrganizationForUsers_persistsTheChangeBeforeTheTokenRevokeAndFhirDelete() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Organization organization = TestDataProvider.getOrganization();
        Organization managed = new Organization();
        managed.setId(organization.getId());
        User kept = TestDataProvider.getUser();
        kept.setId(2L);
        kept.setOrganizations(new HashSet<>());
        User removed = TestDataProvider.getUser();
        removed.setId(3L);
        removed.setFhirId("fhir-3");
        Organization linkedOnly = new Organization();
        linkedOnly.setId(organization.getId());
        removed.setOrganizations(new HashSet<>(Set.of(linkedOnly)));
        List<User> peerSupervisors = List.of(kept, removed);
        when(organizationService.getOrganizationById(organization.getId())).thenReturn(managed);
        when(userRepository.getUserByRoleOrId(Constants.ROLE_COMMUNITY_HEALTH_ASSISTANT, List.of(organization.getId()),
                List.of(2L))).thenReturn(peerSupervisors);
        when(userSupervisorRepository.findBySupervisorIdAndIsDeletedAndIsActive(3L, false, true))
                .thenReturn(new ArrayList<>());

        userService.addOrganizationForUsers(List.of(2L), organization, new ArrayList<>());

        assertTrue(kept.getOrganizations().contains(managed));
        assertTrue(removed.isDeleted());
        assertFalse(removed.isActive());
        org.mockito.InOrder inOrder = inOrder(userRepository, fhirServiceApiInterface);
        inOrder.verify(userRepository).saveAll(peerSupervisors);
        inOrder.verify(fhirServiceApiInterface).deleteUsers(any(), any(), any(), eq(List.of("fhir-3")));
        TestDataProvider.cleanUp();
    }

    @Test
    void reassignUser_movesTheOrganizationsInATransactionAndDeactivatesTheUserAfterTheRemoteCalls() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        Organization organization = TestDataProvider.getOrganization();
        User chw = TestDataProvider.getUser();
        chw.setId(11L);
        chw.setOrganizations(new HashSet<>(Set.of(organization)));
        User newSupervisor = TestDataProvider.getUser();
        newSupervisor.setId(12L);
        newSupervisor.setOrganizations(new HashSet<>());
        User oldSupervisor = TestDataProvider.getUser();
        oldSupervisor.setId(13L);
        oldSupervisor.setActive(true);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(11L)).thenReturn(chw);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(12L)).thenReturn(newSupervisor);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(13L)).thenReturn(oldSupervisor);
        UserRequestDTO request = new UserRequestDTO();
        request.setDeactivateUserId(13L);
        request.setReassignUserList(List.of(Map.of(Constants.CHW_ID, 11L, Constants.PEER_SUPERVISOR_ID, 12L)));

        userService.reassignUser(request);

        assertTrue(newSupervisor.getOrganizations().contains(organization));
        assertFalse(oldSupervisor.isActive());
        org.mockito.InOrder inOrder = inOrder(userRepository);
        inOrder.verify(userRepository).save(newSupervisor);
        inOrder.verify(userRepository).save(oldSupervisor);
        TestDataProvider.cleanUp();
    }

    @Test
    void changeSiteUserPassword_revokesRememberMeSessions() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setUserId(77L);
        request.setNewPassword("NewPassword1");
        User user = new User();
        user.setId(77L);
        Mockito.when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(77L, Constants.ROLE_SUPER_USER))
                .thenReturn(false);
        Mockito.when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(77L)).thenReturn(user);

        userService.changeSiteUserPassword(request);

        Mockito.verify(persistentSessionRevoker).revokeForUsers(List.of(77L));
    }

    @Test
    void setPasswordForNewUserWithoutIdDoesNotTouchSessions() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setUserId(78L);
        request.setNewPassword("NewPassword1");
        User user = new User();
        Mockito.when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(78L, Constants.ROLE_SUPER_USER))
                .thenReturn(false);
        Mockito.when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(78L)).thenReturn(user);

        userService.changeSiteUserPassword(request);

        Mockito.verify(persistentSessionRevoker, Mockito.never()).revokeForUsers(Mockito.any());
    }

    @Test
    void deleteUserTokenByUserName_revokesRememberMeEvenWithNoActiveAuthToken() {
        Mockito.when(userTokenRepository.findByUserIdAndIsActiveTrue(5L)).thenReturn(new ArrayList<>());

        userService.deleteUserTokenByUserName("someone", 5L);

        Mockito.verify(persistentSessionRevoker).revokeForUsers(List.of(5L));
    }

    // ---- UHIS-3796: DSO/HO/DM/AM may act only on facilities and users in their own area ----

    private static User userWithId(Long id) {
        User user = new User();
        user.setId(id);
        user.setRoles(new HashSet<>());
        return user;
    }

    @Test
    void deactivateHealthFacilityUser_facilityOutsideScope_isForbiddenBeforeAnythingChanges() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(9L);
        request.setTenantId(5L);
        doThrow(new com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException(1001))
                .when(geoScopeService).assertTenantInScope(5L);

        assertThrows(com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException.class,
                () -> userService.deactivateHealthFacilityUser(request));
        verify(userRepository, never()).findAllUsersInHealthFacility(any(), any());
        verify(adminApiInterface, never()).getHealthFacilityById(any(), any(), any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void activateHealthFacilityUser_facilityOutsideScope_isForbiddenBeforeAnythingChanges() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(9L);
        request.setTenantId(5L);
        doThrow(new com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException(1001))
                .when(geoScopeService).assertTenantInScope(5L);

        assertThrows(com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException.class,
                () -> userService.activateHealthFacilityUser(request));
        verify(deactivatedHealthfacilityUserRepository, never()).findByHealthFacilityId(any());
        verify(userRepository, never()).findAllUsersInHealthFacility(any(), any());
    }

    @Test
    void reassignUser_chwOutsideScope_isForbiddenBeforeAnythingChanges() {
        UserRequestDTO request = new UserRequestDTO();
        request.setDeactivateUserId(1L);
        Map<String, Long> pair = new HashMap<>();
        pair.put(Constants.CHW_ID, 2L);
        pair.put(Constants.PEER_SUPERVISOR_ID, 3L);
        request.setReassignUserList(List.of(pair));
        doThrow(new com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException(1001))
                .when(geoScopeService).assertUserAccessible(2L);

        assertThrows(com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException.class,
                () -> userService.reassignUser(request));
        verify(geoScopeService).assertUserAccessible(1L);
        verify(organizationService, never()).addAdmin(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getAllUsersByTenantId_returnsOnlyUsersInTheCallersScope() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setTenantId(1L);
        when(userRepository.findAllByTenantId(List.of(1L))).thenReturn(List.of(userWithId(1L), userWithId(2L)));
        when(geoScopeService.filterUsersInScope(List.of(1L, 2L))).thenReturn(new LinkedHashSet<>(List.of(2L)));

        List<UserResponseDTO> response = userService.getAllUsersByTenantId(request);

        assertEquals(1, response.size());
        assertEquals(Long.valueOf(2L), response.get(0).getId());
    }

    @Test
    void getLockedUsers_geoScopedCaller_filtersThenPagesAndCountsOnlyVisibleUsers() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setTenantId(null);
        request.setRoleType(null);
        request.setSkip(1);
        request.setLimit(1);
        User first = userWithId(1L);
        User third = userWithId(3L);
        when(geoScopeService.resolveForCurrentUser()).thenReturn(GeoScope.districtScoped(List.of(10L)));
        when(userRepository.getBlockedUsers(any(), any())).thenReturn(new PageImpl<>(List.of(first, userWithId(2L), third)));
        when(geoScopeService.filterUsersInScope(List.of(1L, 2L, 3L))).thenReturn(new LinkedHashSet<>(List.of(1L, 3L)));

        Map<String, Object> result = userService.getLockedUsers(request);

        assertEquals(2, ((Number) result.get(Constants.COUNT)).intValue());
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(userRepository).getBlockedUsers(any(), pageable.capture());
        assertEquals(Integer.MAX_VALUE, pageable.getValue().getPageSize());
        // skip 1, limit 1 over the visible users [1, 3] leaves user 3
        List<?> page = (List<?>) result.get(Constants.DATA);
        assertEquals(1, page.size());
        assertEquals(3L, ((com.mdtlabs.coreplatform.commonservice.common.model.dto.UserOrganizationDTO) page.get(0)).getId());
    }

    private static Organization facilityOrganization(Long tenantId, Long healthFacilityId) {
        Organization organization = new Organization();
        organization.setId(tenantId);
        organization.setFormName(Constants.FORM_NAME_HEALTH_FACILITY);
        organization.setFormDataId(healthFacilityId);
        return organization;
    }

    @Test
    void activateHealthFacilityUser_idIsNotTheTenantsFacility_isRefusedBeforeAnythingChanges() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(9L);
        request.setTenantId(5L);
        when(organizationService.getOrganizationById(5L)).thenReturn(facilityOrganization(5L, 8L));

        assertThrows(BadRequestException.class, () -> userService.activateHealthFacilityUser(request));
        verify(geoScopeService).assertTenantInScope(5L);
        verify(deactivatedHealthfacilityUserRepository, never()).findByHealthFacilityId(any());
        verify(userRepository, never()).findAllUsersInHealthFacility(any(), any());
    }

    @Test
    void activateHealthFacilityUser_tenantIsNotAFacility_isRefusedBeforeAnythingChanges() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(9L);
        request.setTenantId(5L);
        Organization district = facilityOrganization(5L, 9L);
        district.setFormName(Constants.FORM_NAME_DISTRICT);
        when(organizationService.getOrganizationById(5L)).thenReturn(district);

        assertThrows(BadRequestException.class, () -> userService.activateHealthFacilityUser(request));
        verify(deactivatedHealthfacilityUserRepository, never()).findByHealthFacilityId(any());
    }

    @Test
    void activateHealthFacilityUser_matchingFacilityAndTenant_goesAhead() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(9L);
        request.setTenantId(5L);
        when(organizationService.getOrganizationById(5L)).thenReturn(facilityOrganization(5L, 9L));
        when(userRepository.findAllUsersInHealthFacility(5L, Constants.BOOLEAN_FALSE)).thenReturn(List.of());

        assertDoesNotThrow(() -> userService.activateHealthFacilityUser(request));
        verify(deactivatedHealthfacilityUserRepository).findByHealthFacilityId(9L);
    }

    @Test
    void validateUser_dsoAndUserOutOfReach_saysTakenWithoutDetails() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setEmail("someone@example.com");
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse("someone@example.com")).thenReturn(userWithId(4L));
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        when(geoScopeService.filterUsersInScope(List.of(4L))).thenReturn(new LinkedHashSet<>());

        DataConflictException thrown = assertThrows(DataConflictException.class,
                () -> userService.validateUser(request));
        assertEquals(Integer.valueOf(2002), thrown.getCode());
    }

    @Test
    void validateUser_notADso_isNotFiltered() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setEmail("someone@example.com");
        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse("someone@example.com")).thenReturn(userWithId(4L));
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(false);

        UserResponseDTO response = userService.validateUser(request);

        assertEquals(Long.valueOf(4L), response.getId());
        verify(geoScopeService, never()).filterUsersInScope(any());
    }

    @Test
    void getPeerSupervisorByTenants_dso_keepsOnlySupervisorsInItsArea() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setTenantIds(List.of(1L));
        when(userRepository.getUsersByRoleName(any(), any())).thenReturn(List.of(userWithId(1L), userWithId(2L)));
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        when(geoScopeService.filterUsersInArea(List.of(1L, 2L))).thenReturn(new LinkedHashSet<>(List.of(2L)));

        List<UserResponseDTO> response = userService.getPeerSupervisorByTenants(request);

        assertEquals(1, response.size());
        assertEquals(Long.valueOf(2L), response.get(0).getId());
        verify(geoScopeService, never()).filterUsersInScope(any());
    }

    @Test
    void getPeerSupervisorByTenants_notADso_isNotFiltered() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setTenantIds(List.of(1L));
        when(userRepository.getUsersByRoleName(any(), any())).thenReturn(List.of(userWithId(1L), userWithId(2L)));
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(false);

        assertEquals(2, userService.getPeerSupervisorByTenants(request).size());
        verify(geoScopeService, never()).filterUsersInArea(any());
    }

    @Test
    void getChwsByPeerSupervisors_dsoAndSupervisorOutsideItsArea_isForbidden() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setUserId(3L);
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        when(geoScopeService.filterUsersInArea(List.of(3L))).thenReturn(new LinkedHashSet<>());

        assertThrows(ForbiddenException.class, () -> userService.getChwsByPeerSupervisors(request));
        verify(userRepository, never()).getChwsByPeerSupervisors(any(), any());
    }

    @Test
    void getChwsByPeerSupervisors_dsoAndSupervisorInItsArea_listsTheChws() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setUserId(3L);
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        when(geoScopeService.filterUsersInArea(List.of(3L))).thenReturn(new LinkedHashSet<>(List.of(3L)));
        when(userRepository.getChwsByPeerSupervisors(any(), any())).thenReturn(new PageImpl<>(List.of()));

        assertEquals(List.of(), userService.getChwsByPeerSupervisors(request));
        verify(userRepository).getChwsByPeerSupervisors(any(), any());
    }
}