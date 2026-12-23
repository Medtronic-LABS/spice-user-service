package com.mdtlabs.coreplatform.userservice.service;

import com.mdtlabs.coreplatform.userservice.util.UserTransactionExecutor;
import java.util.*;

import com.mdtlabs.coreplatform.commonservice.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.*;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.*;
import com.mdtlabs.coreplatform.userservice.apiinterface.SupersetUserURIInterface;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import com.mdtlabs.coreplatform.commonservice.common.SuccessMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.exception.PartiallyCompletedException;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.userservice.apiinterface.AdminServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.FhirServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.BranchRepository;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.DistrictRepository;
import com.mdtlabs.coreplatform.userservice.repository.HealthFacilityRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserSupervisorRepository;
import com.mdtlabs.coreplatform.userservice.repository.SkProgramOrganizerRepository;
import com.mdtlabs.coreplatform.userservice.repository.VillageRepository;
import com.mdtlabs.coreplatform.userservice.service.impl.OrganizationServiceImpl;
import com.mdtlabs.coreplatform.userservice.service.geoscope.GeoScopeService;
import com.mdtlabs.coreplatform.userservice.model.HealthFacilityAndUserRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UserWithSSRequestDTO;
import com.mdtlabs.coreplatform.userservice.util.GeoEnrichmentUtil;
import com.mdtlabs.coreplatform.userservice.util.TestConstants;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrganizationServiceTest {

    /*
     * Note on userService.createUser(any(User.class), ...): The service builds the User via mapUser()
     * so the test does not have the exact instance. Using any(User.class) avoids reference equality
     * but may hide bugs (e.g. wrong username/email). Prefer eq(user) when the test has the exact
     * user instance; consider argThat with key-field checks if verifying passed user is important.
     */

    @InjectMocks
    OrganizationServiceImpl organizationService;

    @Mock
    com.mdtlabs.coreplatform.userservice.service.geoscope.MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy;

    @Spy
    private UserTransactionExecutor userTransactionExecutor = new UserTransactionExecutor();

    @Mock
    UserService userService;

    @Mock
    OrganizationRepository organizationRepository;

    @Mock
    AdminServiceApiInterface adminServiceApiInterface;

    @Mock
    RoleService roleService;

    @Mock
    UserMapper userMapper;

    @Mock
    VillageRepository villageRepository;

    @Mock
    RedisTemplate<String, Map<Long, List<Long>>> redisTemplate;

    @Mock
    FhirServiceApiInterface fhirServiceApiInterface;

    @Mock
    UserSupervisorRepository userSupervisorRepository;

    @Mock
    SkProgramOrganizerRepository skProgramOrganizerRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    ModelMapper modelMapper;

    @Mock
    SupersetUserURIInterface supersetUserURIInterface;

    @Mock
    ChiefdomRepository chiefdomRepository;

    @Mock
    DistrictRepository districtRepository;

    @Mock
    GeoEnrichmentUtil geoEnrichmentUtil;

    @Mock
    GeoScopeService geoScopeService;

    @Mock
    HealthFacilityRepository healthFacilityRepository;

    @Mock
    BranchRepository branchRepository;

    @BeforeEach
    void setUp() {
        UserResponseDTO detailsResponse = new UserResponseDTO();
        detailsResponse.setId(1L);
        when(userService.getUserDetails(anyLong(), eq(true))).thenReturn(detailsResponse);
        doNothing().when(geoScopeService).assertUserRequestInScope(any());
        doNothing().when(geoScopeService).assertDistrictAndChiefdomAccessible(any(), any());
    }

    @AfterEach
    void clearCaller() {
        UserContextHolder.clear();
    }

    @Test
    void testCreateHealthFacility() {
        Organization organization = TestDataProvider.getOrganization();
        HealthFacilityAndUserRequestDTO request = TestDataProvider.getHealthFacilityAndUserRequestDTOWithInsightID();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.TRUE);
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(), Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(organization);

        HealthFacility healthFacility1 = TestDataProvider.getHealthFacility();
        ResponseEntity<HealthFacility> responseEntity1 = new ResponseEntity<HealthFacility>(healthFacility1, HttpStatus.CREATED);

        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.createHealthFacility(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(), request.getHealthFacility())).thenReturn(responseEntity1);
        organization = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(), request.getTenantId());
        when(organizationRepository.save(organization)).thenReturn(organization);
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(), Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(null);
        doNothing().when(userService).validateUsers(any());
        TestDataProvider.cleanUp();

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        ResponseEntity<HealthFacility> responseEntity = new ResponseEntity<HealthFacility>(healthFacility, HttpStatus.CREATED);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.createHealthFacility(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(), request.getHealthFacility())).thenReturn(responseEntity);
        List<Long> roleIds = List.of(1l, 1l);
        Map<Long, Role> roles = Map.of(1l, TestDataProvider.getRole());
        when(roleService.getRoleMap(roleIds)).thenReturn(roles);
        doNothing().when(userService).addOrganizationForUsers(request.getLinkedSupervisorIds(), organization,
                request.getAppTypes());
        when(fhirServiceApiInterface.createOrganization(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request.getHealthFacility())).thenReturn(request.getHealthFacility());
        when(fhirServiceApiInterface.createOrganization(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), UserContextHolder.getUserDto().getClient(), request.getHealthFacility())).thenReturn(request.getHealthFacility());
        when(adminServiceApiInterface.updateHealthFacility(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(), request.getHealthFacility())).thenReturn(responseEntity);


        organizationService.createHealthFacility(request);

        request.getUsers().get(0).getUser().setId(1L);
        List<Long> existingUserIDS = List.of(1L);
        List<UserSupervisor> userSupervisors = null;
        User existingUser = TestDataProvider.getUser();
        Map<Long, User> existingUsersMap = Map.of(1L, existingUser);
        // List<User>

        when(userService.getUsersByIdsAsMap(existingUserIDS)).thenReturn(existingUsersMap);
        when(userSupervisorRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(existingUserIDS)).thenReturn(userSupervisors);
        doNothing().when(userMapper).setExistingUser(request.getUsers().get(0).getUser(), existingUser);
        organizationService.createHealthFacility(request);

        userSupervisors = new ArrayList<>();
        when(userSupervisorRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(existingUserIDS)).thenReturn(userSupervisors);
        organizationService.createHealthFacility(request);


        request.getUsers().get(0).getUser().setSupervisorId(2l);
        organizationService.createHealthFacility(request);

        userSupervisors = List.of(new UserSupervisor(1l, 3l));
        when(userSupervisorRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(existingUserIDS)).thenReturn(userSupervisors);

        request.getUsers().get(0).getUser().setSupervisorId(3l);
        HealthFacility response = organizationService.createHealthFacility(request);
        TestDataProvider.cleanUp();
        assertNotNull(responseEntity, "Should not be return null");
        assertEquals(healthFacility, response, "The created health facility should match the expected one");

    }


    @Test
    void createRegionThrowDataConflictException() {
        Organization organization = TestDataProvider.getOrganization();
        CountryRequestDTO request = TestDataProvider.getCountryRequestDTO();
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(), Constants.FORM_NAME_COUNTRY, false, true)).thenReturn(organization);
        assertThrows(DataConflictException.class, () -> organizationService.createRegion(request));
    }

    @Test
    void createHealthFacilityThrowDataConflictExceptionWhenNameIsDuplicate() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        try {
            Organization organization = TestDataProvider.getOrganization();
            HealthFacilityAndUserRequestDTO request = TestDataProvider.getHealthFacilityAndUserRequestDTOWithInsightID();
            when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(), Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(organization);
            assertThrows(DataConflictException.class, () -> organizationService.createHealthFacility(request));
        } finally {
            TestDataProvider.cleanUp();
        }
    }

    @Test
    @DisplayName("Create health facility with empty users does not call validateUsers")
    void createHealthFacility_withEmptyUsers_doesNotCallValidateUsers() {
        HealthFacilityAndUserRequestDTO request = TestDataProvider.getHealthFacilityAndUserRequestDTOWithInsightID();
        request.setUsers(Collections.emptyList());
        request.setName("EmptyUsersFacility");

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(anyString(), eq(Constants.FORM_NAME_HEALTH_FACILITY), eq(false), eq(true))).thenReturn(null);
        when(adminServiceApiInterface.verifyHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(mock(HealthFacility.class), HttpStatus.OK));
        Organization org = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(), request.getTenantId());
        org.setId(1L);
        when(organizationRepository.save(any(Organization.class))).thenAnswer(inv -> {
            Organization o = inv.getArgument(0);
            if (o.getId() == null) o.setId(1L);
            return o;
        });
        HealthFacilityRequestDTO fhirResponse = new HealthFacilityRequestDTO();
        fhirResponse.setFhirId("fhir1");
        fhirResponse.setUsers(null);
        when(fhirServiceApiInterface.createOrganization(any(), any(), any(), any())).thenReturn(fhirResponse);
        HealthFacility hf = TestDataProvider.getHealthFacility();
        hf.setId(1L);
        when(adminServiceApiInterface.createHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(hf, HttpStatus.CREATED));

        organizationService.createHealthFacility(request);

        verify(userService, never()).validateUsers(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("UHIS-4058: the unchecked items reach admin-service's verify and create, before the organization is made")
    void createHealthFacility_passesTheUncheckedItemsToAdminService() {
        HealthFacilityAndUserRequestDTO request = TestDataProvider.getHealthFacilityAndUserRequestDTOWithInsightID();
        request.setUsers(Collections.emptyList());
        request.setName("ItemsFacility");
        request.setUnselectedItems(List.of("rmnch.kpi.pnc"));

        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        try {
            when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(anyString(), eq(Constants.FORM_NAME_HEALTH_FACILITY), eq(false), eq(true))).thenReturn(null);
            when(adminServiceApiInterface.verifyHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(mock(HealthFacility.class), HttpStatus.OK));
            when(organizationRepository.save(any(Organization.class))).thenAnswer(inv -> {
                Organization o = inv.getArgument(0);
                if (o.getId() == null) o.setId(1L);
                return o;
            });
            HealthFacilityRequestDTO fhirResponse = new HealthFacilityRequestDTO();
            fhirResponse.setFhirId("fhir1");
            when(fhirServiceApiInterface.createOrganization(any(), any(), any(), any())).thenReturn(fhirResponse);
            HealthFacility hf = TestDataProvider.getHealthFacility();
            hf.setId(1L);
            when(adminServiceApiInterface.createHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(hf, HttpStatus.CREATED));

            organizationService.createHealthFacility(request);

            org.mockito.InOrder order = org.mockito.Mockito.inOrder(adminServiceApiInterface, organizationRepository);
            order.verify(adminServiceApiInterface).verifyHealthFacility(any(), any(), any(),
                    org.mockito.ArgumentMatchers.argThat(f -> List.of("rmnch.kpi.pnc").equals(f.getUnselectedItems())));
            order.verify(organizationRepository).save(any(Organization.class));
            order.verify(adminServiceApiInterface).createHealthFacility(any(), any(), any(),
                    org.mockito.ArgumentMatchers.argThat(f -> List.of("rmnch.kpi.pnc").equals(f.getUnselectedItems())));
        } finally {
            TestDataProvider.cleanUp();
        }
    }

    @Test
    @DisplayName("When Shasthya Shebika creation fails after HF and users created, throws PartiallyCompletedException with code 21011")
    void createHealthFacility_whenShasthyaShebikaCreationFails_throwsPartiallyCompletedException() {
        HealthFacilityAndUserRequestDTO request = TestDataProvider.getHealthFacilityAndUserRequestDTOWithShasthyaShebikas();
        String kormiUsername = request.getUsers().get(0).getUser().getUsername();

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(anyString(), eq(Constants.FORM_NAME_HEALTH_FACILITY), eq(false), eq(true))).thenReturn(null);
        when(adminServiceApiInterface.verifyHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(mock(HealthFacility.class), HttpStatus.OK));
        Organization organization = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(), request.getTenantId());
        organization.setId(1L);
        when(organizationRepository.save(any(Organization.class))).thenAnswer(inv -> {
            Organization o = inv.getArgument(0);
            if (o.getId() == null) o.setId(1L);
            return o;
        });
        HealthFacilityRequestDTO fhirResponse = request.getHealthFacility();
        fhirResponse.setFhirId("fhir1");
        fhirResponse.setUsers(List.of(request.getUsers().get(0).getUser()));
        if (fhirResponse.getUsers() != null && !fhirResponse.getUsers().isEmpty()) {
            fhirResponse.getUsers().get(0).setFhirId("userFhir1");
        }
        when(fhirServiceApiInterface.createOrganization(any(), any(), any(), any())).thenReturn(fhirResponse);
        HealthFacility hfMock = mock(HealthFacility.class);
        when(hfMock.getId()).thenReturn(1L);
        when(adminServiceApiInterface.createHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(hfMock, HttpStatus.CREATED));
        when(roleService.getRoleMap(any())).thenReturn(Map.of(1L, mock(Role.class)));
        doNothing().when(userService).validateUsers(any());
        User createdUser = TestDataProvider.getUser();
        createdUser.setUsername(request.getUsers().get(0).getUser().getUsername() != null ? request.getUsers().get(0).getUser().getUsername().toLowerCase() : "kormi");
        createdUser.setId(10L);
        when(userService.createUsers(anyList(), anyList())).thenReturn(List.of(createdUser));
        when(userSupervisorRepository.saveAll(anyList())).thenReturn(new ArrayList<>());
        doThrow(new RuntimeException("SS creation failed")).when(adminServiceApiInterface).createOrUpdateKormiWithShebikas(any(), any(), any(), any());

        PartiallyCompletedException ex = assertThrows(PartiallyCompletedException.class, () -> organizationService.createHealthFacility(request));

        assertNotNull(ex);
        if (ex.getMessage() != null) {
            assertTrue(ex.getMessage().contains("Partially completed") || ex.getMessage().contains("Shasthya Shebika"),
                    "Expected message to mention partial completion or Shasthya Shebika");
        }
        TestDataProvider.cleanUp();
    }

    private static final String KORMI_CANARY = "kormi.canary@example.invalid";
    private static final String OTHER_USER_CANARY = "other.canary@example.invalid";
    private static final String BODY_CANARY = "SECRET-BODY phone=CANARY-555-0199";

    /**
     * Runs the Kormi/Shebika step directly (TestDataProvider.init() mocks MessageFormat, which blanks every log
     * and exception message) and returns everything logged: formatted message plus any attached stack trace.
     */
    private List<String> runKormiStep(Map<String, User> usernameToUser, java.util.concurrent.atomic.AtomicReference<RuntimeException> thrown) {
        UserRequestDTO kormi = new UserRequestDTO();
        kormi.setUsername(KORMI_CANARY);
        com.mdtlabs.coreplatform.userservice.model.ShasthyaShebikaItemDTO shebika =
                new com.mdtlabs.coreplatform.userservice.model.ShasthyaShebikaItemDTO();
        shebika.setName("Canary Shebika");
        UserWithSSRequestDTO userWithSS = new UserWithSSRequestDTO();
        userWithSS.setUser(kormi);
        userWithSS.setShasthyaShebikas(List.of(shebika, new com.mdtlabs.coreplatform.userservice.model.ShasthyaShebikaItemDTO()));
        Organization organization = new Organization();
        organization.setId(5L);
        com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO context =
                new com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO();
        context.setClient("web");
        ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent> appender = new ch.qos.logback.core.read.ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try (org.mockito.MockedStatic<com.mdtlabs.coreplatform.commonservice.common.CommonUtil> commonUtil =
                     org.mockito.Mockito.mockStatic(com.mdtlabs.coreplatform.commonservice.common.CommonUtil.class);
             org.mockito.MockedStatic<com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder> holder =
                     org.mockito.Mockito.mockStatic(com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder.class)) {
            commonUtil.when(com.mdtlabs.coreplatform.commonservice.common.CommonUtil::getAuthToken).thenReturn("BearerTest");
            holder.when(com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder::getUserDto).thenReturn(context);
            org.springframework.test.util.ReflectionTestUtils.invokeMethod(organizationService,
                    "createShasthyaShebikasForOneKormi", userWithSS, usernameToUser, organization);
        } catch (RuntimeException exception) {
            thrown.set(exception);
        } finally {
            root.detachAppender(appender);
        }
        return appender.list.stream().map(event -> event.getFormattedMessage() + (null == event.getThrowableProxy() ? ""
                : ch.qos.logback.classic.spi.ThrowableProxyUtil.asString(event.getThrowableProxy()))).toList();
    }

    private static void assertNoKormiCanaries(List<String> logs) {
        logs.forEach(log -> {
            assertFalse(log.contains(KORMI_CANARY), log);
            assertFalse(log.contains(OTHER_USER_CANARY), log);
            assertFalse(log.contains(BODY_CANARY), log);
        });
    }

    @Test
    void kormiNotInCreatedUsers_logsCountsButNoUsernames() {
        User other = new User();
        other.setId(20L);
        java.util.concurrent.atomic.AtomicReference<RuntimeException> thrown = new java.util.concurrent.atomic.AtomicReference<>();

        List<String> logs = runKormiStep(Map.of(OTHER_USER_CANARY, other), thrown);

        assertNull(thrown.get());
        assertTrue(logs.stream().anyMatch(log -> log.contains("Kormi not found in created users (createdUsers=1, shebikaCount=2)")), logs.toString());
        assertNoKormiCanaries(logs);
        verify(adminServiceApiInterface, org.mockito.Mockito.never()).createOrUpdateKormiWithShebikas(any(), any(), any(), any());
    }

    @Test
    void kormiShebikaCreationSucceeds_logsUserIdAndCountOnly() {
        User kormi = new User();
        kormi.setId(10L);
        when(modelMapper.map(any(), eq(UserRequestDTO.class))).thenReturn(new UserRequestDTO());
        java.util.concurrent.atomic.AtomicReference<RuntimeException> thrown = new java.util.concurrent.atomic.AtomicReference<>();

        List<String> logs = runKormiStep(Map.of(KORMI_CANARY, kormi), thrown);

        assertNull(thrown.get());
        assertTrue(logs.stream().anyMatch(log -> log.contains("Creating Shasthya Shebikas for Kormi userId=10, shebikaCount=2")), logs.toString());
        assertTrue(logs.stream().anyMatch(log -> log.contains("Shasthya Shebika creation succeeded for Kormi userId=10, shebikaCount=2")), logs.toString());
        assertNoKormiCanaries(logs);
    }

    @Test
    void kormiShebikaFeignFailure_logAndExceptionCarryNoUsernameOrResponseBody() {
        User kormi = new User();
        kormi.setId(10L);
        when(modelMapper.map(any(), eq(UserRequestDTO.class))).thenReturn(new UserRequestDTO());
        feign.Request feignRequest = feign.Request.create(feign.Request.HttpMethod.POST,
                "http://admin-service/shasthya-shebika/kormi-with-shebikas", Map.of(), null, java.nio.charset.StandardCharsets.UTF_8, null);
        feign.Response response = feign.Response.builder().status(500).reason("Server Error").request(feignRequest).headers(Map.of())
                .body("{\"message\":\"duplicate user " + KORMI_CANARY + " " + BODY_CANARY + "\"}", java.nio.charset.StandardCharsets.UTF_8).build();
        feign.FeignException feignException = feign.FeignException.errorStatus("AdminServiceApiInterface#createOrUpdateKormiWithShebikas", response);
        assertTrue(feignException.getMessage().contains(BODY_CANARY), "precondition: the Feign message carries the response body");
        doThrow(feignException).when(adminServiceApiInterface).createOrUpdateKormiWithShebikas(any(), any(), any(), any());
        java.util.concurrent.atomic.AtomicReference<RuntimeException> thrown = new java.util.concurrent.atomic.AtomicReference<>();

        List<String> logs = runKormiStep(Map.of(KORMI_CANARY, kormi), thrown);

        PartiallyCompletedException exception = Assertions.assertInstanceOf(PartiallyCompletedException.class, thrown.get());
        // ServicesExceptionHandler returns getMessage() as the HTTP 400 body (21011 = "{0}")
        assertEquals("Partially completed: Health facility and users were created, but Shasthya Shebika creation failed.",
                exception.getMessage());
        assertTrue(logs.stream().anyMatch(log -> log.contains("Shasthya Shebika creation failed for Kormi userId=10, error=FeignException status=500")), logs.toString());
        assertNoKormiCanaries(logs);
    }

    @Test
    void kormiShebikaNonFeignFailure_keepsSafeDiagnosticButRedactsUsername() {
        User kormi = new User();
        kormi.setId(10L);
        when(modelMapper.map(any(), eq(UserRequestDTO.class))).thenReturn(new UserRequestDTO());
        doThrow(new IllegalStateException("admin-service rejected " + KORMI_CANARY + ": duplicate shebika"))
                .when(adminServiceApiInterface).createOrUpdateKormiWithShebikas(any(), any(), any(), any());
        java.util.concurrent.atomic.AtomicReference<RuntimeException> thrown = new java.util.concurrent.atomic.AtomicReference<>();

        List<String> logs = runKormiStep(Map.of(KORMI_CANARY, kormi), thrown);

        Assertions.assertInstanceOf(PartiallyCompletedException.class, thrown.get());
        assertTrue(logs.stream().anyMatch(log -> log.contains("Shasthya Shebika creation failed for Kormi userId=10, "
                + "error=IllegalStateException: admin-service rejected [REDACTED]: duplicate shebika")), logs.toString());
        assertNoKormiCanaries(logs);
    }

    @Test
    @DisplayName("Create health facility with linkedSupervisorIds calls addPeerSupervisors")
    void createHealthFacility_withLinkedSupervisorIds_callsAddPeerSupervisors() {
        HealthFacilityAndUserRequestDTO request = TestDataProvider.getHealthFacilityAndUserRequestDTOWithInsightID();
        List<Long> linkedIds = List.of(5L, 6L);
        request.setLinkedSupervisorIds(linkedIds);

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(anyString(), eq(Constants.FORM_NAME_HEALTH_FACILITY), eq(false), eq(true))).thenReturn(null);
        when(adminServiceApiInterface.verifyHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(mock(HealthFacility.class), HttpStatus.OK));
        Organization organization = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(), request.getTenantId());
        organization.setId(1L);
        when(organizationRepository.save(any(Organization.class))).thenAnswer(inv -> {
            Organization o = inv.getArgument(0);
            if (o.getId() == null) o.setId(1L);
            return o;
        });
        HealthFacilityRequestDTO fhirResponse = request.getHealthFacility();
        fhirResponse.setFhirId("fhir1");
        fhirResponse.setUsers(new ArrayList<>(request.getUsers().stream().map(UserWithSSRequestDTO::getUser).filter(Objects::nonNull).toList()));
        when(fhirServiceApiInterface.createOrganization(any(), any(), any(), any())).thenReturn(fhirResponse);
        HealthFacility hf = TestDataProvider.getHealthFacility();
        hf.setId(1L);
        when(adminServiceApiInterface.createHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(hf, HttpStatus.CREATED));
        when(roleService.getRoleMap(any())).thenReturn(Map.of(1L, mock(Role.class)));
        doNothing().when(userService).validateUsers(any());
        when(userService.createUsers(anyList(), anyList())).thenReturn(List.of(mock(User.class)));
        when(userSupervisorRepository.saveAll(anyList())).thenReturn(new ArrayList<>());
        doNothing().when(userService).addPeerSupervisors(any(), any());

        organizationService.createHealthFacility(request);

        verify(userService).addPeerSupervisors(eq(linkedIds), any(Organization.class));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("Create health facility with FHIR response null users completes without NPE")
    void createHealthFacility_withFhirResponseNullUsers_completesWithoutNPE() {
        HealthFacilityAndUserRequestDTO request = TestDataProvider.getHealthFacilityAndUserRequestDTOWithInsightID();
        request.setName("FhirNullUsers");

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(anyString(), eq(Constants.FORM_NAME_HEALTH_FACILITY), eq(false), eq(true))).thenReturn(null);
        when(adminServiceApiInterface.verifyHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(mock(HealthFacility.class), HttpStatus.OK));
        Organization organization = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(), request.getTenantId());
        organization.setId(1L);
        when(organizationRepository.save(any(Organization.class))).thenAnswer(inv -> {
            Organization o = inv.getArgument(0);
            if (o.getId() == null) o.setId(1L);
            return o;
        });
        HealthFacilityRequestDTO fhirResponse = new HealthFacilityRequestDTO();
        fhirResponse.setFhirId("fhir1");
        fhirResponse.setUsers(null);
        when(fhirServiceApiInterface.createOrganization(any(), any(), any(), any())).thenReturn(fhirResponse);
        HealthFacility hf = TestDataProvider.getHealthFacility();
        hf.setId(1L);
        when(adminServiceApiInterface.createHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(hf, HttpStatus.CREATED));
        when(roleService.getRoleMap(any())).thenReturn(Map.of(1L, mock(Role.class)));
        doNothing().when(userService).validateUsers(any());
        User savedUser = TestDataProvider.getUser();
        savedUser.setUsername(request.getUsers().get(0).getUser().getUsername());
        when(userService.createUsers(anyList(), anyList())).thenReturn(List.of(savedUser));
        when(userSupervisorRepository.saveAll(anyList())).thenReturn(new ArrayList<>());

        HealthFacility result = organizationService.createHealthFacility(request);

        assertNotNull(result);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("Flattens nested UserWithSSRequestDTO so validateUsers receives flattened list")
    void createHealthFacility_flattensNestedUserWithSSList() {
        UserRequestDTO innerUser1 = TestDataProvider.getUserRequestDTO();
        innerUser1.setUsername("user1");
        innerUser1.setPhoneNumber("1111111111");
        innerUser1.setRoleIds(List.of(1L));
        UserRequestDTO innerUser2 = TestDataProvider.getUserRequestDTO();
        innerUser2.setUsername("user2");
        innerUser2.setPhoneNumber("2222222222");
        innerUser2.setRoleIds(List.of(1L));
        UserWithSSRequestDTO inner1 = new UserWithSSRequestDTO();
        inner1.setUser(innerUser1);
        UserWithSSRequestDTO inner2 = new UserWithSSRequestDTO();
        inner2.setUser(innerUser2);
        UserWithSSRequestDTO parent = new UserWithSSRequestDTO();
        parent.setUser(null);
        parent.setUsers(List.of(inner1, inner2));
        HealthFacilityAndUserRequestDTO request = TestDataProvider.getHealthFacilityAndUserRequestDTOWithInsightID();
        request.setName("NestedFlatten");
        request.setUsers(List.of(parent));

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(anyString(), eq(Constants.FORM_NAME_HEALTH_FACILITY), eq(false), eq(true))).thenReturn(null);
        when(adminServiceApiInterface.verifyHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(mock(HealthFacility.class), HttpStatus.OK));
        Organization organization = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(), request.getTenantId());
        organization.setId(1L);
        when(organizationRepository.save(any(Organization.class))).thenAnswer(inv -> {
            Organization o = inv.getArgument(0);
            if (o.getId() == null) o.setId(1L);
            return o;
        });
        HealthFacilityRequestDTO fhirResponse = new HealthFacilityRequestDTO();
        fhirResponse.setFhirId("fhir1");
        fhirResponse.setUsers(List.of(innerUser1, innerUser2));
        when(fhirServiceApiInterface.createOrganization(any(), any(), any(), any())).thenReturn(fhirResponse);
        HealthFacility hf = TestDataProvider.getHealthFacility();
        hf.setId(1L);
        when(adminServiceApiInterface.createHealthFacility(any(), any(), any(), any())).thenReturn(new ResponseEntity<>(hf, HttpStatus.CREATED));
        when(roleService.getRoleMap(any())).thenReturn(Map.of(1L, mock(Role.class)));
        doNothing().when(userService).validateUsers(argThat(list -> list != null && list.size() == 2));
        when(userService.createUsers(anyList(), anyList())).thenReturn(List.of(mock(User.class), mock(User.class)));
        when(userSupervisorRepository.saveAll(anyList())).thenReturn(new ArrayList<>());

        organizationService.createHealthFacility(request);

        verify(userService).validateUsers(argThat(list -> list != null && list.size() == 2));
        TestDataProvider.cleanUp();
    }

    @Test
    void testCreateRegion() {
        Organization organization = TestDataProvider.getOrganization();
        CountryRequestDTO request = TestDataProvider.getCountryRequestDTO();
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(), Constants.FORM_NAME_COUNTRY, false, true)).thenReturn(null);
        List<Long> roleIds = List.of(1l);
        Map<Long, Role> roles = Map.of(1l, TestDataProvider.getRole());
        when(roleService.getRoleMap(roleIds)).thenReturn(roles);
        doNothing().when(userService).validateUsers(request.getUsers());
        Role role = TestDataProvider.getRole();
        when(roleService.getRoleByName(Constants.ROLE_REGION_ADMIN)).thenReturn(role);
        organization = new Organization(Constants.FORM_NAME_COUNTRY, request.getName(), request.getTenantId());
        organization.setSequence(Constants.LONG_ZERO);
        when(organizationRepository.save(organization)).thenReturn(organization);
        Country country = TestDataProvider.getCountry();
        UserRequestDTO userFhirDTO = request.getUsers().get(0);
        userFhirDTO.setFhirId(Constants.STRING_FIVE);

        ResponseEntity<Country> responseEntity = new ResponseEntity<Country>(country, HttpStatus.CREATED);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.createCountry(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), UserContextHolder.getUserDto().getClient(),
                request)).thenReturn(responseEntity);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(),
                userFhirDTO)).thenReturn(userFhirDTO);

        Country response = organizationService.createRegion(request);
        TestDataProvider.cleanUp();
        assertEquals(response, country);
    }

    @Test
    void testAddAdmin() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(null);
        assertThrows(SpiceValidation.class, () -> organizationService.addAdmin(request));

        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        List<Long> roleIds = List.of(1l);
        Role chwRole = TestDataProvider.getRole();
        chwRole.setName(Constants.ROLE_CHP);
        roles = Set.of(chwRole);
        request.setVillageIds(List.of(1l));
        when(roleService.getRolesByIds(roleIds)).thenReturn(roles);
        User user = new ModelMapper().map(request, User.class);
        user.getRoles().addAll(roles);
        user.setOrganizations(Set.of(TestDataProvider.getOrganization()));
        user.getSuiteAccess().add("Admin");
        when(userService.createUser(any(User.class), eq(true))).thenReturn(user);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(request);
        when(userService.saveUser(user)).thenReturn(user);
        assertThrows(SpiceValidation.class, () -> organizationService.addAdmin(request));

        //when
        UserRequestDTO userFhirDTO = TestDataProvider.getUserRequestDTO();
        userFhirDTO.setFhirId("1");
        user.setFhirId(userFhirDTO.getFhirId());
        user.setVillages(List.of());
        request.setSupervisorId(1L);
        Set<Organization> organizations = new HashSet<Organization>();
        organization.setId(1L);
        organizations.add(organization);
        user.setOrganizations(organizations);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(user);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(userFhirDTO);
        when(userService.getUserById(request.getSupervisorId())).thenReturn(user);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getSupervisorId())).thenReturn(user);
        when(userService.getUserDetails(anyLong(), eq(true))).thenReturn(new UserResponseDTO());
        UserResponseDTO response = organizationService.addAdmin(request);
        assertNotNull(response);

        request.setVillageIds(List.of(1L));
        List<Village> villages = List.of(TestDataProvider.getVillage());
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true)).thenReturn(villages);
        user.setVillages(villages);

        response = organizationService.addAdmin(request);
        assertNotNull(response);

        UserSupervisor userSupervisor = new UserSupervisor(null, 2l);
        when(userSupervisorRepository.save(userSupervisor)).thenReturn(userSupervisor);
        //request.setSupervisorId(2l);
        response = organizationService.addAdmin(request);
        assertNotNull(response);

        User existinguser = TestDataProvider.getUser();
        existinguser.setId(1l);
        request.setId(1l);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existinguser);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existinguser);
        doNothing().when(userMapper).setExistingUser(request, existinguser, organization);
        when(userService.saveUser(existinguser)).thenReturn(existinguser);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(request);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(request.getId())).thenReturn(userSupervisor);

        response = organizationService.addAdmin(request);
        assertNotNull(response);

        //  request.setSupervisorId(3L);
        response = organizationService.addAdmin(request);
        assertNotNull(response);

        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(request.getId())).thenReturn(userSupervisor);
        response = organizationService.addAdmin(request);
        assertNotNull(response);

        Assertions.assertNotNull(response);


        //when
        request.setId(3L);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        assertThrows(SpiceValidation.class, () -> organizationService.addAdmin(request));

        //when
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        assertThrows(SpiceValidation.class, () -> organizationService.addAdmin(request));

        userFhirDTO.setFhirId("1");
        user.setFhirId(userFhirDTO.getFhirId());
        user.setVillages(List.of());
        request.setSupervisorId(1L);
        Organization userOrganization = TestDataProvider.getOrganization();
        Set<Organization> userOrganizations = new HashSet<>();
        userOrganization.setId(4L);
        userOrganizations.add(userOrganization);
        user.setOrganizations(userOrganizations);
        when(userService.createUser(user, false)).thenReturn(user);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(userFhirDTO);
        when(userService.getUserById(request.getSupervisorId())).thenReturn(user);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getSupervisorId())).thenReturn(user);
        request.setId(3L);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        userSupervisor = new UserSupervisor(1l, 6l);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(user.getId()))
                .thenReturn(userSupervisor);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        UserResponseDTO userResponse = organizationService.addAdmin(request);
        Assertions.assertNotNull(userResponse);

        Role userRole = TestDataProvider.getRole();
        userRole.setName(Constants.ROLE_SUPER_ADMIN);
        Set<Role> userRoles = Set.of(userRole);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(userRoles);
        Assertions.assertNotNull(organizationService.addAdmin(request));
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        TestDataProvider.cleanUp();

    }

    @Test
    void testAddAdmin_if() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setInsightUserOrganizationIds(List.of(TestConstants.ONE));
        request.setReportUserOrganizationIds(List.of(TestConstants.ONE));
        request.setCommunityUnitId(TestConstants.ONE);
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_SUPER_ADMIN);
        role.setSuiteAccessName(Constants.CLIENT_INSIGHTS);
        Set<Role> roles = Set.of(role);
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.TRUE);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(null);
        assertThrows(SpiceValidation.class, () -> organizationService.addAdmin(request));

        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        List<Long> roleIds = List.of(1l);
        Role chwRole = TestDataProvider.getRole();
        chwRole.setName(Constants.ROLE_CHP);
        chwRole.setGroupName(Constants.INSIGHTS);
        roles = Set.of(chwRole);
        request.setVillageIds(List.of(1l));
        when(roleService.getRolesByIds(roleIds)).thenReturn(roles);
        User user = new ModelMapper().map(request, User.class);
        user.getRoles().addAll(roles);
        user.setOrganizations(Set.of(TestDataProvider.getOrganization()));
        user.getSuiteAccess().add("Admin");
        when(userService.createUser(any(User.class), eq(true))).thenReturn(user);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(request);
        when(userService.saveUser(user)).thenReturn(user);
        assertThrows(SpiceValidation.class, () -> organizationService.addAdmin(request));

        //when
        UserRequestDTO userFhirDTO = TestDataProvider.getUserRequestDTO();
        userFhirDTO.setFhirId("1");
        user.setFhirId(userFhirDTO.getFhirId());
        user.setVillages(List.of());
        request.setSupervisorId(1L);
        Set<Organization> organizations = new HashSet<Organization>();
        organization.setId(1L);
        organizations.add(organization);
        user.setOrganizations(organizations);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(user);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(userFhirDTO);
        when(userService.getUserById(request.getSupervisorId())).thenReturn(user);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getSupervisorId())).thenReturn(user);
        when(userService.getUserDetails(anyLong(), eq(true))).thenReturn(new UserResponseDTO());
        UserResponseDTO response = organizationService.addAdmin(request);
        assertNotNull(response);

        request.setVillageIds(List.of(1L));
        List<Village> villages = List.of(TestDataProvider.getVillage());
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true)).thenReturn(villages);
        user.setVillages(villages);

        response = organizationService.addAdmin(request);
        assertNotNull(response);

        UserSupervisor userSupervisor = new UserSupervisor(null, 2l);
        when(userSupervisorRepository.save(userSupervisor)).thenReturn(userSupervisor);
        response = organizationService.addAdmin(request);
        assertNotNull(response);

        User existinguser = TestDataProvider.getUser();
        existinguser.setId(1l);
        request.setId(1l);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existinguser);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existinguser);
        doNothing().when(userMapper).setExistingUser(request, existinguser, organization);
        when(userService.saveUser(existinguser)).thenReturn(existinguser);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(request);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(request.getId())).thenReturn(userSupervisor);

        response = organizationService.addAdmin(request);
        assertNotNull(response);

        response = organizationService.addAdmin(request);
        assertNotNull(response);

        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(request.getId())).thenReturn(userSupervisor);
        response = organizationService.addAdmin(request);
        assertNotNull(response);

        Assertions.assertNotNull(response);


        //when
        request.setId(3L);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        assertThrows(SpiceValidation.class, () -> organizationService.addAdmin(request));

        //when
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        assertThrows(SpiceValidation.class, () -> organizationService.addAdmin(request));

        userFhirDTO.setFhirId("1");
        user.setFhirId(userFhirDTO.getFhirId());
        user.setVillages(List.of());
        //  request.setSupervisorId(1L);
        Organization userOrganization = TestDataProvider.getOrganization();
        Set<Organization> userOrganizations = new HashSet<>();
        userOrganization.setId(4L);
        userOrganizations.add(userOrganization);
        user.setOrganizations(userOrganizations);
        when(userService.createUser(user, false)).thenReturn(user);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(userFhirDTO);
        when(userService.getUserById(request.getSupervisorId())).thenReturn(user);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getSupervisorId())).thenReturn(user);
        request.setId(3L);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        userSupervisor = new UserSupervisor(1l, 6l);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(user.getId()))
                .thenReturn(userSupervisor);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        UserResponseDTO userResponse = organizationService.addAdmin(request);
        Assertions.assertNotNull(userResponse);
        SupersetLoginRequestDTO supersetLoginRequestDTO = new SupersetLoginRequestDTO();
        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("access_token", new Object());
        hashMap.put("supersetId", Integer.valueOf(10));
        ResponseEntity<Map<String, Object>> responses = new ResponseEntity<>(hashMap, HttpStatus.CREATED);
        supersetLoginRequestDTO.setUsername(TestConstants.USER_NAME);
        supersetLoginRequestDTO.setPassword(TestConstants.PASSWORD);
        supersetLoginRequestDTO.setRefresh(Boolean.TRUE);
        supersetLoginRequestDTO.setProvider(Constants.SUPERSET_LOGIN_PROVIDER_NAME);
        Role userRole = TestDataProvider.getRole();
        userRole.setName(Constants.ROLE_SUPER_ADMIN);
        userRole.setGroupName(Constants.INSIGHTS);
        userRole.setSuiteAccessName(Constants.CLIENT_INSIGHTS);
        Set<Role> userRoles = Set.of(userRole);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(userRoles);
        when(supersetUserURIInterface.supersetLogin(any())).thenReturn(responses);
        when(supersetUserURIInterface.supersetCreateOrEdit(any(),any())).thenReturn(responses);
        Assertions.assertNotNull(organizationService.addAdmin(request));
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        TestDataProvider.cleanUp();

    }

    @Test
    @DisplayName("addAdmin enriches districts/chiefdoms for PO from assigned villages")
    void addAdmin_programOrganizer_enrichesGeoResponse() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.FALSE);

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(null);
        request.setTenantId(2L);
        request.setVillageIds(List.of(62L, 63L));
        request.setSupervisorId(null);
        request.setRoleIds(List.of(38L));

        Role poRole = new Role();
        poRole.setId(38L);
        poRole.setName(Constants.ROLE_PROGRAM_ORGANIZER);
        poRole.setSuiteAccessName(Constants.CLIENT_SPICE_MOBILE);
        Set<Role> roles = Set.of(poRole);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(organization);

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
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true))
                .thenReturn(List.of(village1, village2));

        UserRequestDTO fhirResponse = new UserRequestDTO();
        fhirResponse.setFhirId("fhir-user-1");
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request)).thenReturn(fhirResponse);

        User savedUser = new User();
        savedUser.setId(101L);
        savedUser.setRoles(roles);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(savedUser);

        UserResponseDTO userDetails = new UserResponseDTO();
        VillageDTO villageDTO1 = new VillageDTO();
        villageDTO1.setId(62L);
        villageDTO1.setDistrictId(1L);
        villageDTO1.setChiefdomId(3L);
        villageDTO1.setCountryId(1L);
        VillageDTO villageDTO2 = new VillageDTO();
        villageDTO2.setId(63L);
        villageDTO2.setDistrictId(1L);
        villageDTO2.setChiefdomId(3L);
        villageDTO2.setCountryId(1L);
        userDetails.setVillages(List.of(villageDTO1, villageDTO2));
        when(userService.getUserDetails(101L, true)).thenReturn(userDetails);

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
        chiefdom.setCountryId(1L);
        chiefdom.setDistrictId(1L);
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

        UserResponseDTO response = organizationService.addAdmin(request);

        assertNotNull(response);
        assertNotNull(response.getDistricts());
        assertEquals(1, response.getDistricts().size());
        assertEquals(1L, response.getDistricts().get(0).getId());
        assertNotNull(response.getChiefdoms());
        assertEquals(1, response.getChiefdoms().size());
        assertEquals(3L, response.getChiefdoms().get(0).getId());
        assertEquals("LALMONIRHAT", response.getChiefdoms().get(0).getDistrictName());

        TestDataProvider.cleanUp();
    }

    // ------------------------------------------------------------------------------------
    // PO-side write path.
    //
    // Replaces updateAdmin_validateProgramOrganizerVillageRemoval_{rejectsWhenSkStillRelies,
    // allowsWhenNoSkRelies}. That method blocked a union removal while a mapped SK held the
    // union; it is deleted. Removing a union now narrows the team instead, and the first two
    // tests below are the same two scenarios under the new rule.
    //
    // The SK form writes the same rows from the other side; its tests follow this section.
    // ------------------------------------------------------------------------------------

    private static final long PO_ID = 58L;
    private static final long PO_ROLE_ID = 38L;
    private static final long SK_ID = 200L;
    private static final long UNION_KEPT = 62L;
    private static final long UNION_REMOVED = 63L;

    // Build every entity into a local BEFORE the when(...) that returns it. SkProgramOrganizer
    // extends BaseEntity, whose createdBy initialiser reads UserContextHolder, and
    // TestDataProvider.getUser() touches the static mocks - evaluating either between when(...)
    // and thenReturn(...) is a mock interaction mid-stub and throws UnfinishedStubbingException.

    private Village villageWithId(long villageId) {
        Village village = new Village();
        village.setId(villageId);
        return village;
    }

    /**
     * An active SK carrying the SHASTIYA_KORMI role and the given unions.
     */
    private User shasthyaKormi(long userId, long... villageIds) {
        User shasthyaKormi = TestDataProvider.getUser();
        shasthyaKormi.setId(userId);
        Role skRole = TestDataProvider.getRole();
        skRole.setId(39L);
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        shasthyaKormi.setRoles(new HashSet<>(Set.of(skRole)));
        List<Village> villages = new ArrayList<>();
        for (long villageId : villageIds) {
            villages.add(villageWithId(villageId));
        }
        shasthyaKormi.setVillages(villages);
        return shasthyaKormi;
    }

    /**
     * Stubs an "update PO 58, new union selection {62}" request - the PO previously held
     * {62, 63}, so every test built on this is removing union 63 - and every collaborator
     * updateAdminUser touches before it reaches the sk_po write path.
     */
    private UserRequestDTO stubProgramOrganizerUpdate(List<Long> skIds) {
        return stubProgramOrganizerUpdate(skIds, Constants.ROLE_PROGRAM_ORGANIZER);
    }

    /**
     * The role name is a parameter because the PO and SK roles are now immutable on an existing
     * user: a fixture whose persisted user holds one role while the request submits another is
     * rejected by validateImmutableRole before the test reaches what it meant to exercise.
     */
    private UserRequestDTO stubProgramOrganizerUpdate(List<Long> skIds, String roleName) {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(PO_ID);
        request.setTenantId(1L);
        request.setRoleIds(List.of(PO_ROLE_ID));
        request.setSupervisorId(null);
        request.setVillageIds(List.of(UNION_KEPT));
        request.setSkIds(skIds);

        Role poRole = TestDataProvider.getRole();
        poRole.setId(PO_ROLE_ID);
        poRole.setName(roleName);
        Set<Role> roles = Set.of(poRole);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        Village keptUnion = villageWithId(UNION_KEPT);
        keptUnion.setChiefdomId(3L);
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true))
                .thenReturn(List.of(keptUnion));

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(PO_ID);
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));
        existingUser.setVillages(new ArrayList<>(List.of(keptUnion, villageWithId(UNION_REMOVED))));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        return request;
    }

    @Test
    @DisplayName("updateAdmin unmaps an SK left with no union in common once a union is removed")
    void updateAdmin_unionRemoval_unmapsSkWithNoCommonUnion() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // The team is re-submitted unchanged; it is the PO's geography that narrowed.
        UserRequestDTO request = stubProgramOrganizerUpdate(List.of(SK_ID));
        SkProgramOrganizer mapping = new SkProgramOrganizer(SK_ID, PO_ID);
        List<SkProgramOrganizer> openMappings = List.of(mapping);
        List<User> outOfScopeSk = List.of(shasthyaKormi(SK_ID, UNION_REMOVED));
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(openMappings);
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(SK_ID), false, true))
                .thenReturn(outOfScopeSk);
        when(userRepository.findAllById(List.of(SK_ID))).thenReturn(outOfScopeSk);

        organizationService.updateAdmin(request);

        // Closed with untag semantics rather than the request being rejected.
        assertNotNull(mapping.getEffectiveTo());
        assertNotNull(mapping.getDeletedAt());
        assertTrue(mapping.isDeleted());
        assertFalse(mapping.isActive());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin keeps an SK that still shares a union after a union is removed")
    void updateAdmin_unionRemoval_keepsSkThatStillSharesAUnion() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of(SK_ID));
        SkProgramOrganizer mapping = new SkProgramOrganizer(SK_ID, PO_ID);
        List<SkProgramOrganizer> openMappings = List.of(mapping);
        List<User> overlappingSk = List.of(shasthyaKormi(SK_ID, UNION_KEPT, UNION_REMOVED));
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(openMappings);
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(SK_ID), false, true))
                .thenReturn(overlappingSk);
        when(userRepository.findAllById(List.of(SK_ID))).thenReturn(overlappingSk);

        UserResponseDTO response = organizationService.updateAdmin(request);

        assertNotNull(response);
        assertNull(mapping.getEffectiveTo());
        assertFalse(mapping.isDeleted());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin opens a mapping row for a newly tagged SK")
    void updateAdmin_tagsNewShasthyaKormi() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of(SK_ID));
        List<User> inScopeSk = List.of(shasthyaKormi(SK_ID, UNION_KEPT));
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(List.of());
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(SK_ID), false, true))
                .thenReturn(inScopeSk);
        // Marker row already open, isolating this test to just the new SK-tagging saveAndFlush -
        // see updateAdmin_opensMarkerRowWhenMissing for that call's own coverage. Built into a
        // local first: SkProgramOrganizer extends BaseEntity, whose createdBy initialiser reads
        // UserContextHolder, and constructing one inside a when() argument throws
        // UnfinishedStubbingException.
        SkProgramOrganizer existingMarkerRow = new SkProgramOrganizer(null, PO_ID);
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(List.of(existingMarkerRow));

        organizationService.updateAdmin(request);

        // Mapping rows are inserted one at a time with a flush so a uniqueness race can be
        // attributed to a specific SK - see openMapping.
        ArgumentCaptor<SkProgramOrganizer> captor = ArgumentCaptor.forClass(SkProgramOrganizer.class);
        verify(skProgramOrganizerRepository).saveAndFlush(captor.capture());
        assertEquals(SK_ID, captor.getValue().getSkId());
        assertEquals(PO_ID, captor.getValue().getPoId());
        assertNull(captor.getValue().getEffectiveTo());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin turns a uniqueness race on sk_po into a readable rejection")
    void updateAdmin_translatesUniquenessRaceIntoBadRequest() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of(SK_ID));
        List<User> inScopeSk = List.of(shasthyaKormi(SK_ID, UNION_KEPT));
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(List.of());
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(SK_ID), false, true))
                .thenReturn(inScopeSk);
        // Another admin tagged this SK between the validation above and the insert.
        when(skProgramOrganizerRepository.saveAndFlush(any(SkProgramOrganizer.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "duplicate key value violates unique constraint \"uk_sk_po_unique_open_sk\""));

        // A 400 naming the SK, not the 500 the equivalent constraint on ss_sub_village produced.
        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin with an empty skIds clears the whole team")
    void updateAdmin_emptySkIdsClearsTheTeam() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of());
        SkProgramOrganizer mapping = new SkProgramOrganizer(SK_ID, PO_ID);
        List<SkProgramOrganizer> openMappings = List.of(mapping);
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(openMappings);

        organizationService.updateAdmin(request);

        assertNotNull(mapping.getEffectiveTo());
        assertTrue(mapping.isDeleted());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects a PO update that omits skIds entirely")
    void updateAdmin_rejectsAbsentSkIds() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // null, not empty: an absent field must not be read as "clear the team".
        UserRequestDTO request = stubProgramOrganizerUpdate(null);

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(skProgramOrganizerRepository, never()).saveAll(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects a newly tagged SK outside the PO's unions")
    void updateAdmin_rejectsNewlyTaggedSkOutsidePoUnions() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of(SK_ID));
        List<User> outOfScopeSk = List.of(shasthyaKormi(SK_ID, UNION_REMOVED));
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(List.of());
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(SK_ID), false, true))
                .thenReturn(outOfScopeSk);

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(skProgramOrganizerRepository, never()).saveAll(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects a selected user without the Shastiya Kormi role")
    void updateAdmin_rejectsUserWithoutShasthyaKormiRole() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of(SK_ID));
        User notAnSk = shasthyaKormi(SK_ID, UNION_KEPT);
        Role chwRole = TestDataProvider.getRole();
        chwRole.setId(40L);
        chwRole.setName(Constants.ROLE_CHP);
        notAnSk.setRoles(new HashSet<>(Set.of(chwRole)));
        List<User> wrongRole = List.of(notAnSk);
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(List.of());
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(SK_ID), false, true))
                .thenReturn(wrongRole);

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects an SK id that resolves to no active user")
    void updateAdmin_rejectsUnresolvedSkId() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of(SK_ID));
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(List.of());
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(SK_ID), false, true))
                .thenReturn(List.of());

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects an SK already mapped to another PO")
    void updateAdmin_rejectsSkMappedToAnotherProgramOrganizer() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of(SK_ID));
        List<User> inScopeSk = List.of(shasthyaKormi(SK_ID, UNION_KEPT));
        List<SkProgramOrganizer> mappedElsewhere = List.of(new SkProgramOrganizer(SK_ID, 999L));
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(List.of());
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(SK_ID), false, true))
                .thenReturn(inScopeSk);
        when(skProgramOrganizerRepository.findBySkIdInAndEffectiveToIsNull(List.of(SK_ID)))
                .thenReturn(mappedElsewhere);

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(skProgramOrganizerRepository, never()).saveAll(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin opens the marker row when a PO has none")
    void updateAdmin_opensMarkerRowWhenMissing() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of());
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(List.of());

        organizationService.updateAdmin(request);

        ArgumentCaptor<SkProgramOrganizer> captor = ArgumentCaptor.forClass(SkProgramOrganizer.class);
        verify(skProgramOrganizerRepository).saveAndFlush(captor.capture());
        assertNull(captor.getValue().getSkId());
        assertEquals(PO_ID, captor.getValue().getPoId());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin does not open a second marker row when one is already open")
    void updateAdmin_doesNotDuplicateMarkerRow() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of());
        List<SkProgramOrganizer> existingMarker = List.of(new SkProgramOrganizer(null, PO_ID));
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(existingMarker);

        organizationService.updateAdmin(request);

        verify(skProgramOrganizerRepository, never()).saveAndFlush(any(SkProgramOrganizer.class));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin tolerates a concurrent marker-row creation race rather than failing")
    void updateAdmin_toleratesConcurrentMarkerRowCreation() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of());
        when(skProgramOrganizerRepository.findByPoIdAndSkIdIsNullAndEffectiveToIsNull(PO_ID))
                .thenReturn(List.of());
        // Simulates losing the race: another thread's insert committed between the exists-check
        // above and this save, so the unique index on the marker row rejects this one.
        when(skProgramOrganizerRepository.saveAndFlush(any(SkProgramOrganizer.class)))
                .thenThrow(new DataIntegrityViolationException("uk_sk_po_unique_open_marker"));

        UserResponseDTO response = organizationService.updateAdmin(request);

        assertNotNull(response);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin writes no sk_po rows for a non-PO user")
    void updateAdmin_nonProgramOrganizerIsUntouched() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(null, Constants.ROLE_FIELD_ORGANIZER);

        // No exception even though skIds is absent: the contract applies to POs only.
        organizationService.updateAdmin(request);

        verify(skProgramOrganizerRepository, never()).save(any(SkProgramOrganizer.class));
        verify(skProgramOrganizerRepository, never()).saveAll(any());
        TestDataProvider.cleanUp();
    }

    // ------------------------------------------------------------------------------------
    // SK-side write path (UHIS-3774): the Program Organizer field on the SK form writes the same
    // sk_po rows as the PO form. Removing a union from the SK no longer blocks: the mapping is
    // kept while the PO still shares a union with the SK, and is closed otherwise.
    // ------------------------------------------------------------------------------------

    private static final long SK_USER_ID = 300L;
    private static final long SK_ROLE_ID = 39L;
    private static final long OTHER_PO_ID = 401L;

    /**
     * Stubs an "update SK 300" request with the given union selection - the SK previously held
     * {62, 63} - and the given Program Organizer.
     */
    private UserRequestDTO stubShasthyaKormiUpdate(List<Long> newVillageIds, Long programOrganizerId) {
        return stubShasthyaKormiUpdate(newVillageIds, programOrganizerId, Constants.ROLE_SHASTIYA_KORMI);
    }

    private UserRequestDTO stubShasthyaKormiUpdate(List<Long> newVillageIds, Long programOrganizerId,
            String roleName) {
        UserRequestDTO request = stubShasthyaKormiUpdateWithoutProgramOrganizerField(newVillageIds, roleName);
        request.setProgramOrganizerId(programOrganizerId);
        return request;
    }

    /**
     * An SK update whose request never sets {@code programOrganizerId}, as from a caller that does not
     * know the field.
     */
    private UserRequestDTO stubShasthyaKormiUpdateWithoutProgramOrganizerField(List<Long> newVillageIds,
            String roleName) {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(SK_USER_ID);
        request.setTenantId(1L);
        request.setRoleIds(List.of(SK_ROLE_ID));
        request.setSupervisorId(null);
        request.setVillageIds(newVillageIds);

        Role skRole = TestDataProvider.getRole();
        skRole.setId(SK_ROLE_ID);
        skRole.setName(roleName);
        Set<Role> roles = Set.of(skRole);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        Village keptUnion = villageWithId(UNION_KEPT);
        keptUnion.setChiefdomId(3L);
        if (Objects.nonNull(newVillageIds)) {
            when(villageRepository.findByIdInAndIsDeletedAndIsActive(newVillageIds, false, true))
                    .thenReturn(List.of(keptUnion));
        }

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(SK_USER_ID);
        existingUser.setFhirId("fhir-300");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));
        existingUser.setVillages(new ArrayList<>(List.of(keptUnion, villageWithId(UNION_REMOVED))));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        return request;
    }

    /**
     * An active user holding the given role and unions, standing in for a Program Organizer.
     */
    private User programOrganizerUser(long userId, String roleName, long... villageIds) {
        User programOrganizer = TestDataProvider.getUser();
        programOrganizer.setId(userId);
        Role role = TestDataProvider.getRole();
        role.setId(PO_ROLE_ID);
        role.setName(roleName);
        programOrganizer.setRoles(new HashSet<>(Set.of(role)));
        List<Village> villages = new ArrayList<>();
        for (long villageId : villageIds) {
            villages.add(villageWithId(villageId));
        }
        programOrganizer.setVillages(villages);
        return programOrganizer;
    }

    /**
     * SK 300 currently holds an open row to PO 58, who holds the given unions.
     */
    private SkProgramOrganizer stubOpenMappingToProgramOrganizer(long... poVillageIds) {
        SkProgramOrganizer mapping = new SkProgramOrganizer(SK_USER_ID, PO_ID);
        List<SkProgramOrganizer> openMappings = List.of(mapping);
        User programOrganizer = programOrganizerUser(PO_ID, Constants.ROLE_PROGRAM_ORGANIZER, poVillageIds);
        Optional<User> found = Optional.of(programOrganizer);
        when(skProgramOrganizerRepository.findBySkIdAndEffectiveToIsNull(SK_USER_ID)).thenReturn(openMappings);
        when(userRepository.findById(PO_ID)).thenReturn(found);
        return mapping;
    }

    /**
     * PO 401 resolves as an active, undeleted user with the given role and unions.
     */
    private void stubEligibleLookup(String roleName, long... poVillageIds) {
        List<User> found = List.of(programOrganizerUser(OTHER_PO_ID, roleName, poVillageIds));
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(OTHER_PO_ID), false, true)).thenReturn(found);
    }

    private void assertClosedAsUntag(SkProgramOrganizer mapping) {
        assertFalse(mapping.isActive());
        assertTrue(mapping.isDeleted());
        assertNotNull(mapping.getEffectiveTo());
        assertEquals(mapping.getEffectiveTo(), mapping.getDeletedAt());
    }

    @Test
    @DisplayName("SK form: a union removal keeps the PO while they still share a union")
    void updateAdmin_skForm_keepsMappingWhenProgramOrganizerStillSharesUnion() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // SK drops union 63; PO 58 holds 62, which the SK keeps.
        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), PO_ID);
        SkProgramOrganizer mapping = stubOpenMappingToProgramOrganizer(UNION_KEPT);

        UserResponseDTO response = organizationService.updateAdmin(request);

        assertNotNull(response);
        assertNull(mapping.getEffectiveTo());
        assertFalse(mapping.isDeleted());
        verify(skProgramOrganizerRepository, never()).saveAll(any());
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: a union removal that leaves no shared union clears the PO and still saves")
    void updateAdmin_skForm_clearsMappingWhenProgramOrganizerNoLongerSharesUnion() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // SK drops union 63, the only union PO 58 holds. Previously rejected; now the save goes
        // through and the mapping falls away.
        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), PO_ID);
        SkProgramOrganizer mapping = stubOpenMappingToProgramOrganizer(UNION_REMOVED);

        UserResponseDTO response = organizationService.updateAdmin(request);

        assertNotNull(response);
        assertClosedAsUntag(mapping);
        verify(userService).createUser(any(User.class), eq(false));
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: clearing the PO closes the open mapping")
    void updateAdmin_skForm_nullProgramOrganizer_closesOpenMapping() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT, UNION_REMOVED), null);
        SkProgramOrganizer mapping = stubOpenMappingToProgramOrganizer(UNION_KEPT);

        organizationService.updateAdmin(request);

        assertClosedAsUntag(mapping);
        verify(skProgramOrganizerRepository).saveAll(List.of(mapping));
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: clearing the PO with no open mapping writes nothing")
    void updateAdmin_skForm_nullProgramOrganizer_noOpenMapping_writesNothing() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), null);
        when(skProgramOrganizerRepository.findBySkIdAndEffectiveToIsNull(SK_USER_ID)).thenReturn(List.of());

        organizationService.updateAdmin(request);

        verify(skProgramOrganizerRepository, never()).saveAll(any());
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        verify(skProgramOrganizerRepository, never()).save(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK save without the programOrganizerId field keeps the open mapping")
    void updateAdmin_programOrganizerFieldAbsent_keepsOpenMapping() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdateWithoutProgramOrganizerField(
                List.of(UNION_KEPT, UNION_REMOVED), Constants.ROLE_SHASTIYA_KORMI);
        SkProgramOrganizer mapping = stubOpenMappingToProgramOrganizer(UNION_KEPT);

        organizationService.updateAdmin(request);

        assertFalse(request.isProgramOrganizerIdProvided());
        assertNull(mapping.getEffectiveTo());
        assertFalse(mapping.isDeleted());
        verify(skProgramOrganizerRepository, never()).saveAll(any());
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        verify(userRepository, never()).findByIdInAndIsDeletedAndIsActive(any(), anyBoolean(), anyBoolean());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK save without the programOrganizerId field still clears a PO that no longer shares a union")
    void updateAdmin_programOrganizerFieldAbsent_unionNarrowingStillClearsMapping() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // SK drops union 63, the only union PO 58 holds: the kept tag would break the shared-union rule.
        UserRequestDTO request = stubShasthyaKormiUpdateWithoutProgramOrganizerField(
                List.of(UNION_KEPT), Constants.ROLE_SHASTIYA_KORMI);
        SkProgramOrganizer mapping = stubOpenMappingToProgramOrganizer(UNION_REMOVED);

        organizationService.updateAdmin(request);

        assertClosedAsUntag(mapping);
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK save without the programOrganizerId field and no open mapping writes nothing")
    void updateAdmin_programOrganizerFieldAbsent_noOpenMapping_writesNothing() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdateWithoutProgramOrganizerField(
                List.of(UNION_KEPT), Constants.ROLE_SHASTIYA_KORMI);
        when(skProgramOrganizerRepository.findBySkIdAndEffectiveToIsNull(SK_USER_ID)).thenReturn(List.of());

        organizationService.updateAdmin(request);

        verify(skProgramOrganizerRepository, never()).saveAll(any());
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        verify(skProgramOrganizerRepository, never()).save(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: reassigning to another PO closes the old row, flushes, then opens the new one")
    void updateAdmin_skForm_reassignsToAnotherProgramOrganizer() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), OTHER_PO_ID);
        SkProgramOrganizer oldMapping = stubOpenMappingToProgramOrganizer(UNION_KEPT);
        stubEligibleLookup(Constants.ROLE_PROGRAM_ORGANIZER, UNION_KEPT);

        organizationService.updateAdmin(request);

        assertClosedAsUntag(oldMapping);
        // The close has to reach the database before the insert, or the insert collides with
        // uk_sk_po_unique_open_sk on the slot the close is freeing.
        var inOrder = inOrder(skProgramOrganizerRepository);
        inOrder.verify(skProgramOrganizerRepository).saveAll(List.of(oldMapping));
        inOrder.verify(skProgramOrganizerRepository).flush();
        inOrder.verify(skProgramOrganizerRepository).saveAndFlush(argThat(row ->
                Objects.equals(SK_USER_ID, row.getSkId()) && Objects.equals(OTHER_PO_ID, row.getPoId())
                        && Objects.isNull(row.getEffectiveTo())));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: tagging an unmapped SK opens one row")
    void updateAdmin_skForm_tagsUnmappedShasthyaKormi() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), OTHER_PO_ID);
        when(skProgramOrganizerRepository.findBySkIdAndEffectiveToIsNull(SK_USER_ID)).thenReturn(List.of());
        stubEligibleLookup(Constants.ROLE_PROGRAM_ORGANIZER, UNION_KEPT);

        organizationService.updateAdmin(request);

        verify(skProgramOrganizerRepository).saveAndFlush(argThat(row ->
                Objects.equals(SK_USER_ID, row.getSkId()) && Objects.equals(OTHER_PO_ID, row.getPoId())));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: a newly chosen PO that is inactive or deleted is rejected")
    void updateAdmin_skForm_rejectsInactiveProgramOrganizer() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), OTHER_PO_ID);
        SkProgramOrganizer oldMapping = stubOpenMappingToProgramOrganizer(UNION_KEPT);
        when(userRepository.findByIdInAndIsDeletedAndIsActive(List.of(OTHER_PO_ID), false, true))
                .thenReturn(List.of());

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        // Rejected before any write: the existing mapping is untouched.
        assertNull(oldMapping.getEffectiveTo());
        verify(skProgramOrganizerRepository, never()).saveAll(any());
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: a newly chosen user without the PO role is rejected, including an FO")
    void updateAdmin_skForm_rejectsUserWithoutProgramOrganizerRole() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), OTHER_PO_ID);
        when(skProgramOrganizerRepository.findBySkIdAndEffectiveToIsNull(SK_USER_ID)).thenReturn(List.of());
        stubEligibleLookup(Constants.ROLE_FIELD_ORGANIZER, UNION_KEPT);

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: a newly chosen PO who shares no union with the SK is rejected")
    void updateAdmin_skForm_rejectsProgramOrganizerOutsideShasthyaKormiUnions() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), OTHER_PO_ID);
        SkProgramOrganizer oldMapping = stubOpenMappingToProgramOrganizer(UNION_KEPT);
        stubEligibleLookup(Constants.ROLE_PROGRAM_ORGANIZER, UNION_REMOVED);

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        assertNull(oldMapping.getEffectiveTo());
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: with no union selection in the request, the SK's saved unions are used")
    void updateAdmin_skForm_villageIdsAbsent_validatesAgainstSavedUnions() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // The SK's saved unions are {62, 63}; PO 401 holds only 63. Accepted, because 63 is still
        // the SK's - the check is not skipped just because the request did not send unions.
        UserRequestDTO request = stubShasthyaKormiUpdate(null, OTHER_PO_ID);
        when(skProgramOrganizerRepository.findBySkIdAndEffectiveToIsNull(SK_USER_ID)).thenReturn(List.of());
        stubEligibleLookup(Constants.ROLE_PROGRAM_ORGANIZER, UNION_REMOVED);

        organizationService.updateAdmin(request);

        verify(skProgramOrganizerRepository).saveAndFlush(argThat(row ->
                Objects.equals(SK_USER_ID, row.getSkId()) && Objects.equals(OTHER_PO_ID, row.getPoId())));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: the Program Organizer field is ignored for users without the SK role")
    void updateAdmin_skForm_ignoredForNonShasthyaKormi() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), OTHER_PO_ID, Constants.ROLE_CHP);

        UserResponseDTO response = organizationService.updateAdmin(request);

        assertNotNull(response);
        verify(skProgramOrganizerRepository, never()).findBySkIdAndEffectiveToIsNull(SK_USER_ID);
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: creating an SK with a PO opens one row")
    void addAdmin_skForm_createWithProgramOrganizer_opensMapping() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.FALSE);

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(null);
        request.setTenantId(2L);
        request.setVillageIds(List.of(UNION_KEPT));
        request.setSupervisorId(null);
        request.setRoleIds(List.of(SK_ROLE_ID));
        request.setProgramOrganizerId(OTHER_PO_ID);

        Role skRole = new Role();
        skRole.setId(SK_ROLE_ID);
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        skRole.setSuiteAccessName(Constants.CLIENT_SPICE_MOBILE);
        Set<Role> roles = Set.of(skRole);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(organization);

        Village union = villageWithId(UNION_KEPT);
        union.setChiefdomId(3L);
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true))
                .thenReturn(List.of(union));

        UserRequestDTO fhirResponse = new UserRequestDTO();
        fhirResponse.setFhirId("fhir-sk-1");
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request)).thenReturn(fhirResponse);

        User savedUser = new User();
        savedUser.setId(SK_USER_ID);
        savedUser.setRoles(roles);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(savedUser);
        when(skProgramOrganizerRepository.findBySkIdAndEffectiveToIsNull(SK_USER_ID)).thenReturn(List.of());
        stubEligibleLookup(Constants.ROLE_PROGRAM_ORGANIZER, UNION_KEPT);

        organizationService.addAdmin(request);

        verify(skProgramOrganizerRepository).saveAndFlush(argThat(row ->
                Objects.equals(SK_USER_ID, row.getSkId()) && Objects.equals(OTHER_PO_ID, row.getPoId())));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects removing the PO role from an existing user")
    void updateAdmin_rejectsRemovingProgramOrganizerRole() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // Persisted as a PO; the request submits Field Organizer instead.
        UserRequestDTO request = stubProgramOrganizerUpdate(List.of());
        Role foRole = TestDataProvider.getRole();
        foRole.setId(PO_ROLE_ID);
        foRole.setName(Constants.ROLE_FIELD_ORGANIZER);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(Set.of(foRole));

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(userService, never()).createUser(any(User.class), eq(false));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects adding the PO role to an existing user")
    void updateAdmin_rejectsAddingProgramOrganizerRole() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // Persisted as a Field Organizer; the request submits Program Organizer.
        UserRequestDTO request = stubProgramOrganizerUpdate(List.of(), Constants.ROLE_FIELD_ORGANIZER);
        Role poRole = TestDataProvider.getRole();
        poRole.setId(PO_ROLE_ID);
        poRole.setName(Constants.ROLE_PROGRAM_ORGANIZER);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(Set.of(poRole));

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(userService, never()).createUser(any(User.class), eq(false));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects removing the SK role from an existing user")
    void updateAdmin_rejectsRemovingShasthyaKormiRole() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), null);
        Role chpRole = TestDataProvider.getRole();
        chpRole.setId(SK_ROLE_ID);
        chpRole.setName(Constants.ROLE_CHP);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(Set.of(chpRole));

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(userService, never()).createUser(any(User.class), eq(false));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects adding the SK role to an existing user")
    void updateAdmin_rejectsAddingShasthyaKormiRole() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubShasthyaKormiUpdate(List.of(UNION_KEPT), null, Constants.ROLE_CHP);
        Role skRole = TestDataProvider.getRole();
        skRole.setId(SK_ROLE_ID);
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(Set.of(skRole));

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(userService, never()).createUser(any(User.class), eq(false));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin allows an update that keeps the PO role")
    void updateAdmin_allowsUpdateThatKeepsProgramOrganizerRole() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerUpdate(List.of());

        UserResponseDTO response = organizationService.updateAdmin(request);

        assertNotNull(response);
        TestDataProvider.cleanUp();
    }

    /**
     * Stubs "attach existing PO {@code PO_ID} to a second health facility" - addAdmin called with
     * the user's id but a target tenant (org 2) the user does not already belong to (their current
     * org is 1). This exercises addAdminUser's existing-user branch (mapExistingUser with
     * isUpdate=false), a different call site of validateImmutableRole than updateAdmin's edit-flow
     * tests above, and one the PR review flagged as untested.
     */
    private UserRequestDTO stubProgramOrganizerAddedToSecondFacility(String requestRoleName) {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(PO_ID);
        request.setTenantId(2L);
        request.setRoleIds(List.of(PO_ROLE_ID));
        request.setSupervisorId(null);
        request.setVillageIds(List.of(UNION_KEPT));

        Role requestRole = TestDataProvider.getRole();
        requestRole.setId(PO_ROLE_ID);
        requestRole.setName(requestRoleName);

        Organization secondFacility = TestDataProvider.getOrganization();
        secondFacility.setId(2L);

        Organization currentFacility = TestDataProvider.getOrganization();
        currentFacility.setId(1L);

        Role poRole = TestDataProvider.getRole();
        poRole.setId(PO_ROLE_ID);
        poRole.setName(Constants.ROLE_PROGRAM_ORGANIZER);

        Village keptUnion = villageWithId(UNION_KEPT);
        keptUnion.setChiefdomId(3L);
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true))
                .thenReturn(List.of(keptUnion));

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(PO_ID);
        existingUser.setFhirId("fhir-58");
        // Already a PO at facility 1, not yet at facility 2 - a real "second facility" attach, not
        // the already-a-member case mapExistingUser rejects separately.
        existingUser.setOrganizations(new HashSet<>(Set.of(currentFacility)));
        existingUser.setRoles(new HashSet<>(Set.of(poRole)));
        existingUser.setVillages(new ArrayList<>(List.of(keptUnion)));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(Set.of(requestRole));
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(secondFacility);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        return request;
    }

    @Test
    @DisplayName("addAdmin rejects removing the PO role when attaching an existing user to a second facility")
    void addAdmin_existingUserSecondFacility_rejectsRemovingProgramOrganizerRole() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = stubProgramOrganizerAddedToSecondFacility(Constants.ROLE_FIELD_ORGANIZER);

        assertThrows(BadRequestException.class, () -> organizationService.addAdmin(request));

        verify(userService, never()).createUser(any(User.class), eq(false));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("SK form: an existing tagged SK added to another facility keeps the SK's PO")
    void addAdmin_existingShasthyaKormiSecondFacility_keepsProgramOrganizer() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.FALSE);

        // SK 300 works at facility 1 and is tagged to PO 58. The add-existing-user flow attaches
        // the SK to facility 2 and, as the web form does, sends the SK's current PO back.
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(SK_USER_ID);
        request.setTenantId(2L);
        request.setRoleIds(List.of(SK_ROLE_ID));
        request.setSupervisorId(null);
        request.setVillageIds(List.of(UNION_KEPT));
        request.setProgramOrganizerId(PO_ID);

        Role skRole = TestDataProvider.getRole();
        skRole.setId(SK_ROLE_ID);
        skRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        Set<Role> roles = Set.of(skRole);

        Organization currentFacility = TestDataProvider.getOrganization();
        currentFacility.setId(1L);
        Organization secondFacility = TestDataProvider.getOrganization();
        secondFacility.setId(2L);

        Village keptUnion = villageWithId(UNION_KEPT);
        keptUnion.setChiefdomId(3L);
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true))
                .thenReturn(List.of(keptUnion));

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(SK_USER_ID);
        existingUser.setFhirId("fhir-300");
        existingUser.setOrganizations(new HashSet<>(Set.of(currentFacility)));
        existingUser.setRoles(new HashSet<>(roles));
        existingUser.setVillages(new ArrayList<>(List.of(keptUnion)));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(secondFacility);
        when(userService.getUserByIdNotDeleted(SK_USER_ID)).thenReturn(existingUser);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        SkProgramOrganizer mapping = stubOpenMappingToProgramOrganizer(UNION_KEPT);

        organizationService.addAdmin(request);

        // The existing user is updated, not created, and the open row to PO 58 is left as it is:
        // not closed, and no second row opened.
        verify(userService).createUser(any(User.class), eq(false));
        assertNull(mapping.getEffectiveTo());
        assertFalse(mapping.isDeleted());
        assertTrue(mapping.isActive());
        verify(skProgramOrganizerRepository, never()).saveAll(any());
        verify(skProgramOrganizerRepository, never()).saveAndFlush(any());
        verify(userRepository, never()).findByIdInAndIsDeletedAndIsActive(List.of(PO_ID), false, true);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin requires at least one union for FO")
    void addAdmin_fieldOrganizer_requiresUnion() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setTenantId(2L);
        request.setVillageIds(Collections.emptyList());
        request.setRoleIds(List.of(39L));

        Role foRole = new Role();
        foRole.setId(39L);
        foRole.setName(Constants.ROLE_FIELD_ORGANIZER);
        foRole.setSuiteAccessName(Constants.CLIENT_SPICE_MOBILE);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(Set.of(foRole));

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(organization);

        assertThrows(BadRequestException.class, () -> organizationService.addAdmin(request));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin allows FO unions across multiple upazilas")
    void addAdmin_fieldOrganizer_allowsMultiUpazilaUnions() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.FALSE);

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(null);
        request.setTenantId(2L);
        request.setVillageIds(List.of(72L, 73L));
        request.setSupervisorId(null);
        request.setRoleIds(List.of(39L));

        Role foRole = new Role();
        foRole.setId(39L);
        foRole.setName(Constants.ROLE_FIELD_ORGANIZER);
        foRole.setSuiteAccessName(Constants.CLIENT_SPICE_MOBILE);
        Set<Role> roles = Set.of(foRole);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(organization);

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
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true))
                .thenReturn(List.of(village1, village2));

        UserRequestDTO fhirResponse = new UserRequestDTO();
        fhirResponse.setFhirId("fhir-fo-1");
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request)).thenReturn(fhirResponse);

        User savedUser = new User();
        savedUser.setId(202L);
        savedUser.setRoles(roles);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(savedUser);

        Organization chiefdomOrg1 = new Organization();
        chiefdomOrg1.setId(1003L);
        Organization chiefdomOrg2 = new Organization();
        chiefdomOrg2.setId(1004L);
        Organization districtOrg1 = new Organization();
        districtOrg1.setId(2001L);
        Organization districtOrg2 = new Organization();
        districtOrg2.setId(2002L);
        when(organizationRepository.findByFormNameAndFormDataIdAndIsDeletedFalseAndIsActiveTrue(Constants.FORM_NAME_CHIEFDOM, 3L))
                .thenReturn(chiefdomOrg1);
        when(organizationRepository.findByFormNameAndFormDataIdAndIsDeletedFalseAndIsActiveTrue(Constants.FORM_NAME_CHIEFDOM, 4L))
                .thenReturn(chiefdomOrg2);
        when(organizationRepository.findByFormNameAndFormDataIdAndIsDeletedFalseAndIsActiveTrue(Constants.FORM_NAME_DISTRICT, 1L))
                .thenReturn(districtOrg1);
        when(organizationRepository.findByFormNameAndFormDataIdAndIsDeletedFalseAndIsActiveTrue(Constants.FORM_NAME_DISTRICT, 2L))
                .thenReturn(districtOrg2);
        when(userService.saveUser(any(User.class))).thenReturn(savedUser);

        UserResponseDTO userDetails = new UserResponseDTO();
        VillageDTO villageDTO1 = new VillageDTO();
        villageDTO1.setId(72L);
        villageDTO1.setDistrictId(1L);
        villageDTO1.setChiefdomId(3L);
        villageDTO1.setCountryId(1L);
        VillageDTO villageDTO2 = new VillageDTO();
        villageDTO2.setId(73L);
        villageDTO2.setDistrictId(2L);
        villageDTO2.setChiefdomId(4L);
        villageDTO2.setCountryId(1L);
        userDetails.setVillages(List.of(villageDTO1, villageDTO2));
        when(userService.getUserDetails(202L, true)).thenReturn(userDetails);

        doNothing().when(geoEnrichmentUtil).enrichFromVillages(any(UserResponseDTO.class));

        UserResponseDTO response = organizationService.addAdmin(request);

        assertNotNull(response);
        verify(organizationRepository)
                .findByFormNameAndFormDataIdAndIsDeletedFalseAndIsActiveTrue(Constants.FORM_NAME_CHIEFDOM, 3L);
        verify(organizationRepository)
                .findByFormNameAndFormDataIdAndIsDeletedFalseAndIsActiveTrue(Constants.FORM_NAME_CHIEFDOM, 4L);
        verify(organizationRepository)
                .findByFormNameAndFormDataIdAndIsDeletedFalseAndIsActiveTrue(Constants.FORM_NAME_DISTRICT, 1L);
        verify(organizationRepository)
                .findByFormNameAndFormDataIdAndIsDeletedFalseAndIsActiveTrue(Constants.FORM_NAME_DISTRICT, 2L);
        verify(userService, atLeastOnce()).saveUser(any(User.class));

        TestDataProvider.cleanUp();
    }

    /**
     * Makes the logged-in caller a SUPER_ADMIN so the UHIS-2850 delete guard in
     * {@code removeAdmin} lets the request through. The repository stub is set too, so the caller
     * stays authorised even after a later {@code TestDataProvider.getStaticMock()} replaces the
     * user context with a role-less one.
     */
    private void mockSuperAdminCaller() {
        TestDataProvider.setUserContextDTO(buildCallerContext(Constants.ROLE_SUPER_ADMIN));
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(anyLong(), any()))
                .thenReturn(Boolean.TRUE);
    }

    private void useNonAreaManagerCaller() {
        UserContextHolder.setUserDto(buildCallerContext(Constants.ROLE_SUPER_ADMIN));
    }

    private UserContextDTO buildCallerContext(String... roleNames) {
        UserContextDTO caller = new UserContextDTO();
        caller.setId(TestConstants.ONE);
        caller.setTenantId(TestConstants.ONE);
        caller.setIsSuperUser(Boolean.FALSE);
        caller.setRoles(Arrays.stream(roleNames).map(roleName -> {
            Role role = new Role();
            role.setName(roleName);
            return role;
        }).toList());
        return caller;
    }

    @Test
    void testRemoveAdmin() {
        TestDataProvider.init();
        mockSuperAdminCaller();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(1l));
        List<Organization> organization = List.of(TestDataProvider.getOrganization());

        when(organizationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.removeAdmin(request));
        when(organizationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds())).thenReturn(organization);
        UserResponseDTO response = new UserResponseDTO();
        when(userService.deleteOrganizationUser(request)).thenReturn(response);
        UserResponseDTO mockResponse = organizationService.removeAdmin(request);

        Assertions.assertNotNull(mockResponse);

        request.setTenantIds(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.removeAdmin(request));

        Role role = TestDataProvider.getRole();
        User user = TestDataProvider.getUser();
        user.setRoles(Set.of(role));
        ReflectionTestUtils.setField(organizationService,"supersetEnable",Boolean.TRUE);
        user.setInsightId(TestConstants.TEN);
        user.setInsightUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setReportUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setFhirId(TestConstants.PARENT_ID);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        when(userService.saveUser(user)).thenReturn(user);
        TestDataProvider.getStaticMock();
        when(fhirServiceApiInterface.deleteUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(),
                user.getFhirId())).thenReturn(null);
        Map<String, Object> hashMap = new HashMap<>();
        hashMap.put("access_token", new Object());
        ResponseEntity<Map<String, Object>> responses = new ResponseEntity<>(hashMap, HttpStatus.CREATED);
        when(supersetUserURIInterface.supersetLogin(any())).thenReturn(responses);
        when(supersetUserURIInterface.supersetDelete(any(),any())).thenReturn(responses);

        mockResponse = organizationService.removeAdmin(request);
        Assertions.assertNotNull(mockResponse);

        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> organizationService.removeAdmin(request));
        TestDataProvider.cleanUp();
    }

    /**
     * UHIS-2850: user deletion is restricted to super users server-side. AREA_MANAGER is in
     * {@code Constants.WEB_BYPASS_ROLES}, so it skips the api_role_permission check and would
     * otherwise reach the delete endpoint even though spice_web hides the action.
     */
    @Test
    void testRemoveAdminIsForbiddenForNonSuperCaller() {
        TestDataProvider.init();
        TestDataProvider.setUserContextDTO(buildCallerContext(Constants.ROLE_AREA_MANAGER));
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(anyLong(), any()))
                .thenReturn(Boolean.FALSE);
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(1L));

        assertThrows(ForbiddenException.class, () -> organizationService.removeAdmin(request));

        verify(userService, never()).deleteOrganizationUser(any(SearchRequestDTO.class));
        verify(organizationRepository, never()).findByIdInAndIsDeletedFalseAndIsActiveTrue(any());
        TestDataProvider.cleanUp();
    }

    /**
     * The super admin deletion branch (no tenantIds) must be guarded too, not just the
     * organization-user branch.
     */
    @Test
    void testRemoveSuperAdminIsForbiddenForNonSuperCaller() {
        TestDataProvider.init();
        TestDataProvider.setUserContextDTO(buildCallerContext(Constants.ROLE_HEALTH_FACILITY_ADMIN));
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(anyLong(), any()))
                .thenReturn(Boolean.FALSE);
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(null);

        assertThrows(ForbiddenException.class, () -> organizationService.removeAdmin(request));

        verify(userService, never()).getUserByIdNotDeleted(anyLong());
        TestDataProvider.cleanUp();
    }

    @Test
    void testRemoveAdminIsForbiddenWithoutUserContext() {
        TestDataProvider.init();
        TestDataProvider.setUserContextDTO(null);
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(1L));

        assertThrows(ForbiddenException.class, () -> organizationService.removeAdmin(request));

        verify(userService, never()).deleteOrganizationUser(any(SearchRequestDTO.class));
        TestDataProvider.cleanUp();
    }

    /**
     * UHIS-3577: Area Managers may only view health facilities in their assigned area. AREA_MANAGER
     * is in {@code Constants.WEB_BYPASS_ROLES}, so it skips the api_role_permission check and would
     * otherwise reach create/delete even though spice_web hides those actions.
     */
    @Test
    void testCreateHealthFacilityIsForbiddenForAreaManager() {
        TestDataProvider.init();
        TestDataProvider.setUserContextDTO(buildCallerContext(Constants.ROLE_AREA_MANAGER));
        try {
            HealthFacilityAndUserRequestDTO request = TestDataProvider.getHealthFacilityAndUserRequestDTOWithInsightID();

            assertThrows(ForbiddenException.class, () -> organizationService.createHealthFacility(request));

            verify(organizationRepository, never()).save(any(Organization.class));
            verify(adminServiceApiInterface, never()).createHealthFacility(any(), any(), any(), any());
        } finally {
            TestDataProvider.cleanUp();
        }
    }

    @Test
    void testDeleteHealthFacilityIsForbiddenForAreaManager() {
        TestDataProvider.init();
        TestDataProvider.setUserContextDTO(buildCallerContext(Constants.ROLE_AREA_MANAGER));
        try {
            SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();

            assertThrows(ForbiddenException.class, () -> organizationService.deleteHealthFacility(request));

            verify(organizationRepository, never()).save(any(Organization.class));
            verify(adminServiceApiInterface, never()).deleteHealthFacility(any(), any(), any(), any());
        } finally {
            TestDataProvider.cleanUp();
        }
    }

    @Test
    void testUpdateHealthFacilityIsForbiddenForAreaManager() {
        TestDataProvider.init();
        TestDataProvider.setUserContextDTO(buildCallerContext(Constants.ROLE_AREA_MANAGER));
        try {
            HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
            request.setTenantId(1L);

            assertThrows(ForbiddenException.class, () -> organizationService.updateHealthFacility(request));

            verify(organizationRepository, never()).findById(anyLong());
            verify(organizationRepository, never()).save(any(Organization.class));
        } finally {
            TestDataProvider.cleanUp();
        }
    }

    @Test
    void testRemoveAdminIsAllowedForSuperUser() {
        TestDataProvider.init();
        UserContextDTO caller = buildCallerContext(Constants.ROLE_SUPER_USER);
        TestDataProvider.setUserContextDTO(caller);
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(1L));
        List<Organization> organizations = List.of(TestDataProvider.getOrganization());
        when(organizationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds()))
                .thenReturn(organizations);
        when(userService.deleteOrganizationUser(request)).thenReturn(new UserResponseDTO());

        assertNotNull(organizationService.removeAdmin(request));

        verify(userService).deleteOrganizationUser(request);
        TestDataProvider.cleanUp();
    }

    /**
     * The token's roles can be absent or stale, so a caller whose super role is only visible in the
     * database must still be allowed through.
     */
    @Test
    void testRemoveAdminIsAllowedWhenSuperRoleOnlyInDatabase() {
        TestDataProvider.init();
        UserContextDTO caller = buildCallerContext();
        TestDataProvider.setUserContextDTO(caller);
        when(userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                TestConstants.ONE, List.of(Constants.ROLE_SUPER_ADMIN, Constants.ROLE_SUPER_USER)))
                .thenReturn(Boolean.TRUE);
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(1L));
        List<Organization> organizations = List.of(TestDataProvider.getOrganization());
        when(organizationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds()))
                .thenReturn(organizations);
        when(userService.deleteOrganizationUser(request)).thenReturn(new UserResponseDTO());

        assertNotNull(organizationService.removeAdmin(request));

        verify(userService).deleteOrganizationUser(request);
        TestDataProvider.cleanUp();
    }

   // @Test
    void testRemoveAdmin_throwsException() {
        TestDataProvider.init();
        mockSuperAdminCaller();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(1l));
        List<Organization> organization = List.of(TestDataProvider.getOrganization());

        when(organizationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.removeAdmin(request));
        when(organizationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds())).thenReturn(organization);
        UserResponseDTO response = new UserResponseDTO();
        when(userService.deleteOrganizationUser(request)).thenReturn(response);
        UserResponseDTO mockResponse = organizationService.removeAdmin(request);

        Assertions.assertNotNull(mockResponse);

        request.setTenantIds(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.removeAdmin(request));

        Role role = TestDataProvider.getRole();
        User user = TestDataProvider.getUser();
        user.setRoles(Set.of(role));
        ReflectionTestUtils.setField(organizationService,"supersetEnable",Boolean.TRUE);
        user.setInsightId(TestConstants.TEN);
        user.setInsightUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setReportUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setFhirId(TestConstants.PARENT_ID);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        when(userService.saveUser(user)).thenReturn(user);
        TestDataProvider.getStaticMock();
        when(fhirServiceApiInterface.deleteUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(),
                user.getFhirId())).thenReturn(null);

        when(supersetUserURIInterface.supersetLogin(any())).thenThrow(SpiceValidation.class);
        assertThrows(SpiceValidation.class, () -> organizationService.removeAdmin(request));

        when(supersetUserURIInterface.supersetDelete(any(),any())).thenReturn(null);
        assertThrows(SpiceValidation.class, () -> organizationService.removeAdmin(request));

        mockResponse = organizationService.removeAdmin(request);
        Assertions.assertNotNull(mockResponse);

        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> organizationService.removeAdmin(request));
        TestDataProvider.cleanUp();
    }



    @Test
    void testUpdateAdmin() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        Organization organization = TestDataProvider.getOrganization();
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);
        User supervisor = TestDataProvider.getUser();
        when(userService.getUserById(TestConstants.ONE)).thenReturn(supervisor);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(null);
        assertThrows(SpiceValidation.class, () -> organizationService.updateAdmin(request));
        UserResponseDTO response = new UserResponseDTO();

        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        request.setVillageIds(List.of(1l));
        List<Village> villages = List.of(TestDataProvider.getVillage());
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true)).thenReturn(villages);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        when(userService.createUser(user, false)).thenReturn(user);
//        UserResponseDTO mockResponse = organizationService.updateAdmin(request);
//        Assertions.assertNotNull(mockResponse);
        assertThrows(SpiceValidation.class, () -> organizationService.updateAdmin(request));

        request.setSupervisorId(1L);
        user.setFhirId("1");
        when(userService.createUser(user, false)).thenReturn(user);
        UserResponseDTO mockResponse = organizationService.updateAdmin(request);
        Assertions.assertNotNull(mockResponse);

        role.setName(Constants.ROLE_SUPER_ADMIN);
        roles = Set.of(role);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        mockResponse = organizationService.updateAdmin(request);
        Assertions.assertNotNull(mockResponse);
        UserSupervisor userSupervisor = new UserSupervisor(1l, 3l);
//        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(user.getId())).thenReturn(userSupervisor);


        Role chwRole = TestDataProvider.getRole();
        chwRole.setName(Constants.ROLE_CHP);
        user.getRoles().add(chwRole);
        user.setVillages(villages);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        when(userService.getUserByVillageIds(Set.of(1l), user.getId())).thenReturn(List.of(user));

        mockResponse = organizationService.updateAdmin(request);
        Assertions.assertNotNull(mockResponse);

        TestDataProvider.cleanUp();
    }

    @Test
    void testUpdateAdmin_If() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        Organization organization = TestDataProvider.getOrganization();
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
       // role.setSuiteAccessName(Constants.CLIENT_INSIGHTS);
        Set<Role> roles = Set.of(role);
        request.setInsightUserOrganizationIds(List.of(TestConstants.ONE));
        request.setReportUserOrganizationIds(List.of(TestConstants.ONE));
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.TRUE);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(null);
        assertThrows(SpiceValidation.class, () -> organizationService.updateAdmin(request));
        UserResponseDTO response = new UserResponseDTO();

        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        request.setVillageIds(List.of(1l));
        List<Village> villages = List.of(TestDataProvider.getVillage());
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true)).thenReturn(villages);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        when(userService.createUser(user, false)).thenReturn(user);
//        UserResponseDTO mockResponse = organizationService.updateAdmin(request);
//        Assertions.assertNotNull(mockResponse);
        assertThrows(SpiceValidation.class, () -> organizationService.updateAdmin(request));

        request.setSupervisorId(1L);
        user.setFhirId("1");
        User supervisor = TestDataProvider.getUser();
        when(userService.getUserById(TestConstants.ONE)).thenReturn(supervisor);
        when(userService.createUser(user, false)).thenReturn(user);
        UserResponseDTO mockResponse = organizationService.updateAdmin(request);
        Assertions.assertNotNull(mockResponse);

        role.setName(Constants.ROLE_SUPER_ADMIN);
        //role.setSuiteAccessName(Constants.CLIENT_INSIGHTS);
        roles = Set.of(role);
        SupersetLoginRequestDTO supersetLoginRequestDTO = new SupersetLoginRequestDTO();
        supersetLoginRequestDTO.setUsername(TestConstants.USER_NAME);
        supersetLoginRequestDTO.setPassword(TestConstants.PASSWORD);
        supersetLoginRequestDTO.setRefresh(Boolean.TRUE);
        supersetLoginRequestDTO.setProvider(Constants.SUPERSET_LOGIN_PROVIDER_NAME);
        ResponseEntity<Map<String, Object>> response1 = new ResponseEntity<>(new HashMap<>(), HttpStatus.OK);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(supersetUserURIInterface.supersetLogin(supersetLoginRequestDTO)).thenReturn(response1);
        Assertions.assertNotNull(mockResponse);
        UserSupervisor userSupervisor = new UserSupervisor(1l, 3l);
//        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(user.getId())).thenReturn(userSupervisor);
        mockResponse = organizationService.updateAdmin(request);


        Role chwRole = TestDataProvider.getRole();
        chwRole.setName(Constants.ROLE_CHP);
        user.getRoles().add(chwRole);
        user.setVillages(villages);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        when(userService.getUserByVillageIds(Set.of(1l), user.getId())).thenReturn(List.of(user));

        mockResponse = organizationService.updateAdmin(request);
        Assertions.assertNotNull(mockResponse);

        TestDataProvider.cleanUp();
    }

    @Test
    void updateAdmin_whenUsernameIsNull_skipsUsernameLookup() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setUsername(null);
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setUsername("current.user");
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        when(userService.getUserDetails(existingUser.getId(), true)).thenReturn(new UserResponseDTO());

        organizationService.updateAdmin(request);

        verify(userRepository, never()).findByUsernameIgnoreCaseAndIsDeletedFalse(anyString());
        TestDataProvider.cleanUp();
    }

    @Test
    void updateAdmin_whenUsernameOnlyDiffersByCase_doesNotCheckDuplicate() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setUsername("TaRuN123");
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setUsername("tarun123");
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        when(userService.getUserDetails(existingUser.getId(), true)).thenReturn(new UserResponseDTO());

        organizationService.updateAdmin(request);

        verify(userRepository, never()).findByUsernameIgnoreCaseAndIsDeletedFalse(anyString());
        assertEquals("tarun123", existingUser.getUsername());
        TestDataProvider.cleanUp();
    }

    @Test
    void updateAdmin_whenUsernameChangesToUniqueValue_normalizesAndUpdates() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setUsername("Tarun123New");
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setUsername("tarun123");
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse("tarun123new")).thenReturn(null);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        when(userService.getUserDetails(existingUser.getId(), true)).thenReturn(new UserResponseDTO());

        organizationService.updateAdmin(request);

        verify(userRepository).findByUsernameIgnoreCaseAndIsDeletedFalse("tarun123new");
        verify(fhirServiceApiInterface).updateUser(any(), any(), any(),
                argThat(dto -> "tarun123new".equals(dto.getUsername())));
        assertEquals("tarun123new", existingUser.getUsername());
        assertEquals("tarun123new", request.getUsername());
        TestDataProvider.cleanUp();
    }

    @Test
    void updateAdmin_whenUsernameChangesToExistingUser_throwsSpiceValidation2002() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setUsername("duplicateUser");
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setUsername("tarun123");
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));

        User duplicate = TestDataProvider.getUser();
        duplicate.setId(99L);
        duplicate.setUsername("duplicateuser");

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse("duplicateuser")).thenReturn(duplicate);

        assertThrows(SpiceValidation.class, () -> organizationService.updateAdmin(request));
        verify(userService, never()).createUser(any(User.class), eq(false));
        TestDataProvider.cleanUp();
    }

    @Test
    void updateAdmin_whenUsernameChanges_normalizedUsernameIsPersisted() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setUsername("NewUser123");
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setUsername("olduser");
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse("newuser123")).thenReturn(null);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        when(userService.getUserDetails(existingUser.getId(), true)).thenReturn(new UserResponseDTO());

        organizationService.updateAdmin(request);

        assertEquals("newuser123", existingUser.getUsername());
        assertEquals("newuser123", request.getUsername());
        verify(userRepository).findByUsernameIgnoreCaseAndIsDeletedFalse("newuser123");
        verify(fhirServiceApiInterface).updateUser(any(), any(), any(),
                argThat(dto -> "newuser123".equals(dto.getUsername())));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("When tenantId changes on updateAdmin, user tenant and organizations are replaced")
    void updateAdmin_whenTenantIdChanges_replacesTenantAndOrganization() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(20L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        Organization oldOrganization = TestDataProvider.getOrganization();
        oldOrganization.setId(10L);

        Organization newOrganization = TestDataProvider.getOrganization();
        newOrganization.setId(20L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setTenantId(10L);
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(oldOrganization)));
        existingUser.setRoles(new HashSet<>(roles));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(newOrganization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        when(userService.getUserDetails(existingUser.getId(), true)).thenReturn(new UserResponseDTO());

        organizationService.updateAdmin(request);

        verify(userService).createUser(argThat(user ->
                Objects.equals(20L, user.getTenantId())
                        && user.getOrganizations() != null
                        && user.getOrganizations().size() == 1
                        && user.getOrganizations().stream().anyMatch(org -> Objects.equals(20L, org.getId()))
                        && user.getOrganizations().stream().noneMatch(org -> Objects.equals(10L, org.getId()))),
                eq(false));
        assertEquals(20L, existingUser.getTenantId());
        assertEquals(1, existingUser.getOrganizations().size());
        assertTrue(existingUser.getOrganizations().stream().anyMatch(org -> Objects.equals(20L, org.getId())));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects NURSE role when facility is not Upazila Health Complex or General Hospital")
    void updateAdmin_whenNurseRoleWithWrongFacilityType_throwsBadRequestException() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setTenantId(1L);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_NURSE);
        Set<Role> roles = Set.of(role);

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.COMMUNITY_CLINIC);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.updateAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(organizationRepository, never()).findByIdAndIsDeletedFalse(anyLong());
    }

    @Test
    @DisplayName("updateAdmin rejects CHCP role when facility is not Community Clinic")
    void updateAdmin_whenChcpRoleWithWrongFacilityType_throwsBadRequestException() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setTenantId(1L);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHCP);
        Set<Role> roles = Set.of(role);

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.UPAZILA_HEALTH_COMPLEX);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.updateAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(organizationRepository, never()).findByIdAndIsDeletedFalse(anyLong());
    }

    @Test
    @DisplayName("updateAdmin rejects NURSE or CHCP role when no active health facility exists for tenant")
    void updateAdmin_whenRestrictedRoleAndNoHealthFacility_throwsBadRequestException() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setTenantId(1L);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_NURSE);
        Set<Role> roles = Set.of(role);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(null);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.updateAdmin(request));

        assertEquals(21011, exception.getCode());
    }

    @Test
    @DisplayName("updateAdmin allows NURSE role when facility type is Upazila Health Complex")
    void updateAdmin_whenNurseRoleWithUpazilaHealthComplex_succeeds() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_NURSE);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.UPAZILA_HEALTH_COMPLEX);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        when(userService.getUserDetails(existingUser.getId(), true)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = organizationService.updateAdmin(request);

        assertNotNull(response);
        verify(healthFacilityRepository).findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin allows NURSE role when facility type is General Hospital")
    void updateAdmin_whenNurseRoleWithGeneralHospital_succeeds() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_NURSE);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.GENERAL_HOSPITAL);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        when(userService.getUserDetails(existingUser.getId(), true)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = organizationService.updateAdmin(request);

        assertNotNull(response);
        verify(healthFacilityRepository).findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin allows CHCP role when facility type is Community Clinic")
    void updateAdmin_whenChcpRoleWithCommunityClinic_succeeds() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHCP);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.COMMUNITY_CLINIC);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        when(userService.getUserDetails(existingUser.getId(), true)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = organizationService.updateAdmin(request);

        assertNotNull(response);
        verify(healthFacilityRepository).findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin skips facility type validation for unrestricted roles")
    void updateAdmin_whenUnrestrictedRole_skipsHealthFacilityLookup() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(58L);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User existingUser = TestDataProvider.getUser();
        existingUser.setId(58L);
        existingUser.setFhirId("fhir-58");
        existingUser.setOrganizations(new HashSet<>(Set.of(organization)));
        existingUser.setRoles(new HashSet<>(roles));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(existingUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(false))).thenReturn(existingUser);
        when(userService.getUserDetails(existingUser.getId(), true)).thenReturn(new UserResponseDTO());

        organizationService.updateAdmin(request);

        verify(healthFacilityRepository, never()).findByTenantIdAndIsDeletedFalseAndIsActiveTrue(anyLong());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin rejects NURSE role when facility is not Upazila Health Complex or General Hospital")
    void addAdmin_whenNurseRoleWithWrongFacilityType_throwsBadRequestException() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setTenantId(1L);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_NURSE);
        Set<Role> roles = Set.of(role);

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.COMMUNITY_CLINIC);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.addAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(organizationRepository, never()).findByIdAndIsDeletedFalse(anyLong());
    }

    @Test
    @DisplayName("addAdmin rejects CHCP role when facility is not Community Clinic")
    void addAdmin_whenChcpRoleWithWrongFacilityType_throwsBadRequestException() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setTenantId(1L);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHCP);
        Set<Role> roles = Set.of(role);

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.UPAZILA_HEALTH_COMPLEX);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.addAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(organizationRepository, never()).findByIdAndIsDeletedFalse(anyLong());
    }

    @Test
    @DisplayName("addAdmin rejects NURSE or CHCP role when no active health facility exists for tenant")
    void addAdmin_whenRestrictedRoleAndNoHealthFacility_throwsBadRequestException() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setTenantId(1L);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_NURSE);
        Set<Role> roles = Set.of(role);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(null);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.addAdmin(request));

        assertEquals(21011, exception.getCode());
    }

    @Test
    @DisplayName("addAdmin allows NURSE role when facility type is Upazila Health Complex")
    void addAdmin_whenNurseRoleWithUpazilaHealthComplex_succeeds() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(null);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_NURSE);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User user = TestDataProvider.getUser();
        user.setId(58L);
        user.setFhirId("fhir-58");
        user.setOrganizations(new HashSet<>(Set.of(organization)));
        user.setRoles(new HashSet<>(roles));

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.UPAZILA_HEALTH_COMPLEX);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        request.setFhirId("fhir-58");
        when(fhirServiceApiInterface.createUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(user);
        when(userService.getUserDetails(user.getId(), true)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = organizationService.addAdmin(request);

        assertNotNull(response);
        verify(healthFacilityRepository).findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin with includeShasthyaShebikas=false skips Shebika enrichment of the response")
    void addAdmin_whenIncludeShasthyaShebikasFalse_passesFlagToGetUserDetails() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(null);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_NURSE);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User user = TestDataProvider.getUser();
        user.setId(58L);
        user.setFhirId("fhir-58");
        user.setOrganizations(new HashSet<>(Set.of(organization)));
        user.setRoles(new HashSet<>(roles));

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.GENERAL_HOSPITAL);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        request.setFhirId("fhir-58");
        when(fhirServiceApiInterface.createUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(user);
        UserResponseDTO details = new UserResponseDTO();
        details.setId(user.getId());
        when(userService.getUserDetails(user.getId(), false)).thenReturn(details);

        UserResponseDTO response = organizationService.addAdmin(request, false);

        assertEquals(user.getId(), response.getId());
        verify(userService).getUserDetails(user.getId(), false);
        verify(userService, never()).getUserDetails(user.getId(), true);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin allows NURSE role when facility type is General Hospital")
    void addAdmin_whenNurseRoleWithGeneralHospital_succeeds() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(null);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_NURSE);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User user = TestDataProvider.getUser();
        user.setId(58L);
        user.setFhirId("fhir-58");
        user.setOrganizations(new HashSet<>(Set.of(organization)));
        user.setRoles(new HashSet<>(roles));

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.GENERAL_HOSPITAL);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        request.setFhirId("fhir-58");
        when(fhirServiceApiInterface.createUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(user);
        when(userService.getUserDetails(user.getId(), true)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = organizationService.addAdmin(request);

        assertNotNull(response);
        verify(healthFacilityRepository).findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin allows CHCP role when facility type is Community Clinic")
    void addAdmin_whenChcpRoleWithCommunityClinic_succeeds() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(null);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHCP);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User user = TestDataProvider.getUser();
        user.setId(58L);
        user.setFhirId("fhir-58");
        user.setOrganizations(new HashSet<>(Set.of(organization)));
        user.setRoles(new HashSet<>(roles));

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        healthFacility.setType(Constants.COMMUNITY_CLINIC);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId()))
                .thenReturn(healthFacility);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        request.setFhirId("fhir-58");
        when(fhirServiceApiInterface.createUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(user);
        when(userService.getUserDetails(user.getId(), true)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = organizationService.addAdmin(request);

        assertNotNull(response);
        verify(healthFacilityRepository).findByTenantIdAndIsDeletedFalseAndIsActiveTrue(request.getTenantId());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin skips facility type validation for unrestricted roles")
    void addAdmin_whenUnrestrictedRole_skipsHealthFacilityLookup() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(null);
        request.setTenantId(1L);
        request.setRoleIds(List.of(1L));
        request.setSupervisorId(null);

        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        User user = TestDataProvider.getUser();
        user.setId(58L);
        user.setFhirId("fhir-58");
        user.setOrganizations(new HashSet<>(Set.of(organization)));
        user.setRoles(new HashSet<>(roles));

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        request.setFhirId("fhir-58");
        when(fhirServiceApiInterface.createUser(any(), any(), any(), any())).thenReturn(request);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(user);
        when(userService.getUserDetails(user.getId(), true)).thenReturn(new UserResponseDTO());

        organizationService.addAdmin(request);

        verify(healthFacilityRepository, never()).findByTenantIdAndIsDeletedFalseAndIsActiveTrue(anyLong());
        TestDataProvider.cleanUp();
    }

    @Test
    void updateOrganization() {
        OrganizationDTO organizationDTO = TestDataProvider.getOrganizationDTO();
        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.findByIdAndIsDeletedFalse(organizationDTO.getId())).thenReturn(organization);
        when(organizationRepository.save(organization)).thenReturn(organization);

        Long organizationId = organizationService.updateOrganization(organizationDTO);
        assertNotNull(organizationId);
    }

    @Test
    void getOrganization() {
        Long id = 1l;
        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.findByIdAndIsDeletedFalse(id)).thenReturn(organization);

        Organization response = organizationService.getOrganization(id);
        assertNotNull(response);

        organization = null;
        when(organizationRepository.findByIdAndIsDeletedFalse(id)).thenReturn(organization);
        assertThrows(DataNotFoundException.class, () -> organizationService.getOrganization(id));

    }

    @Test
    void getChildOrganization() {
        Long id = 1l;
        List<Organization> organizations = List.of(TestDataProvider.getOrganization());

        when(organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(id)).thenReturn(organizations);
        List<Organization> response = organizationService.getChildOrganization(id);
        assertNotNull(response);
        organizations = null;

        when(organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(id)).thenReturn(organizations);
        assertThrows(DataNotFoundException.class, () -> organizationService.getChildOrganization(id));

    }

    @Test
    void deleteOrganization() {
        Long id = 1l;
        Organization organization = TestDataProvider.getOrganization();
        List<Organization> organizations = new ArrayList<>();
        organizations.add(TestDataProvider.getOrganization());
        List<Organization> childOrganization = new ArrayList<>();
        childOrganization.add(TestDataProvider.getOrganization());
        childOrganization.add(TestDataProvider.getOrganization());

        when(organizationRepository.findByIdAndIsDeletedFalse(id)).thenReturn(organization);
        when(organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(id)).thenReturn(organizations);
        when(organizationRepository.saveAll(childOrganization)).thenReturn(childOrganization);

        organizationService.deleteOrganization(id);
    }

    @Test
    void deleteHealthFacility() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        try {
            SearchRequestDTO request = new SearchRequestDTO();
            Organization organization = TestDataProvider.getOrganization();

            assertThrows(BadRequestException.class, () -> organizationService.deleteHealthFacility(request));
            request.setId(1l);
            assertThrows(BadRequestException.class, () -> organizationService.deleteHealthFacility(request));
            request.setTenantId(2l);
            when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
            when(organizationRepository.save(organization)).thenReturn(organization);
            ResponseEntity<String> responseEntity = new ResponseEntity<String>("1l", HttpStatus.CREATED);
            doReturn(responseEntity).when(adminServiceApiInterface).deleteHealthFacility(any(), any(), any(), eq(request));
            doNothing().when(userService).deleteOrganizationUsers(request);
            organizationService.deleteHealthFacility(request);
            assertEquals(Boolean.FALSE, organization.isActive(), "Organization active status should be false");
            assertEquals(Boolean.TRUE, organization.isDeleted(), "Organization deleted status should be true");
        } finally {
            TestDataProvider.cleanUp();
        }
    }

    @Test
    void deleteHealthFacilityThrowExceptionWhenOrganizationNotPresent() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        try {
            SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
            when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(null);
            assertThrows(DataNotFoundException.class, () -> organizationService.deleteHealthFacility(request));
        } finally {
            TestDataProvider.cleanUp();
        }
    }

    @Test
    void updateHealthFacility() {
        useNonAreaManagerCaller();
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setLinkedSupervisorIds(List.of(1L));
        Organization organization = TestDataProvider.getOrganization();

        when(organizationRepository.findById(request.getTenantId())).thenReturn(Optional.of(organization));

        organizationService.updateHealthFacility(request);

        request.setParentTenantId(1L);
        when(organizationRepository.findById(request.getTenantId())).thenReturn(Optional.of(organization));

        organizationService.updateHealthFacility(request);

    }

    @Test
    void updateHealthFacilityThrowDataConflictExceptionWhenNameIsDuplicate() {
        useNonAreaManagerCaller();
        Organization currentOrg = TestDataProvider.getOrganization();
        currentOrg.setId(1L);
        currentOrg.setFormName(Constants.FORM_NAME_HEALTH_FACILITY);
        currentOrg.setName("Clinic A");

        Organization otherOrg = TestDataProvider.getOrganization();
        otherOrg.setId(2L);
        otherOrg.setFormName(Constants.FORM_NAME_HEALTH_FACILITY);
        otherOrg.setName("Other Facility");

        when(organizationRepository.findById(1L)).thenReturn(Optional.of(currentOrg));
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(
                "Other Facility", Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(otherOrg);

        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setName("Other Facility");

        assertThrows(DataConflictException.class, () -> organizationService.updateHealthFacility(request));
    }

    @Test
    void updateHealthFacilityWhenNameUnchangedNoException() {
        useNonAreaManagerCaller();
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);
        organization.setFormName(Constants.FORM_NAME_HEALTH_FACILITY);
        organization.setName("Clinic A");

        when(organizationRepository.findById(1L)).thenReturn(Optional.of(organization));

        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setName("clinic a");

        organizationService.updateHealthFacility(request);

        verify(organizationRepository).save(organization);
    }

    @Test
    void updateHealthFacility_facilityOutsideScope_isForbiddenBeforeAnythingIsWritten() {
        useNonAreaManagerCaller();
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setName("Renamed");
        doThrow(new ForbiddenException(1001)).when(geoScopeService).assertTenantInScope(1L);

        assertThrows(ForbiddenException.class, () -> organizationService.updateHealthFacility(request));
        verify(organizationRepository, never()).findById(any());
        verify(organizationRepository, never()).save(any());
    }

    @Test
    void updateHealthFacility_newParentOutsideScope_isForbiddenBeforeAnythingIsWritten() {
        useNonAreaManagerCaller();
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);
        organization.setFormName(Constants.FORM_NAME_HEALTH_FACILITY);
        organization.setParentOrganizationId(20L);
        when(organizationRepository.findById(1L)).thenReturn(Optional.of(organization));
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setParentTenantId(30L);
        doThrow(new ForbiddenException(1001)).when(geoScopeService).assertTenantInScope(30L);

        assertThrows(ForbiddenException.class, () -> organizationService.updateHealthFacility(request));
        verify(geoScopeService).assertTenantInScope(1L);
        verify(organizationRepository, never()).save(any());
    }

    @Test
    void updateHealthFacility_unchangedParent_isNotCheckedAgain() {
        useNonAreaManagerCaller();
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);
        organization.setFormName(Constants.FORM_NAME_HEALTH_FACILITY);
        organization.setName("Clinic A");
        organization.setParentOrganizationId(20L);
        when(organizationRepository.findById(1L)).thenReturn(Optional.of(organization));
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setName("Clinic A");
        request.setParentTenantId(20L);

        organizationService.updateHealthFacility(request);

        verify(geoScopeService).assertTenantInScope(1L);
        verify(geoScopeService, never()).assertTenantInScope(20L);
        verify(organizationRepository).save(organization);
    }

    @Test
    void getOrganizationByIdForCaller_checksTheOrganizationBeforeReturningIt() {
        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.getOrganizationById(7L)).thenReturn(organization);

        assertEquals(organization, organizationService.getOrganizationByIdForCaller(7L));
        verify(geoScopeService).assertOrganizationReadable(7L);
    }

    @Test
    void getOrganizationByIdForCaller_organizationOutsideScope_isForbidden() {
        doThrow(new ForbiddenException(1001)).when(geoScopeService).assertOrganizationReadable(7L);

        assertThrows(ForbiddenException.class, () -> organizationService.getOrganizationByIdForCaller(7L));
        verify(organizationRepository, never()).getOrganizationById(7L);
    }

    @Test
    void updateHealthFacility_throwsWhenOrganizationNotFound() {
        useNonAreaManagerCaller();
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(999L);
        when(organizationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(DataNotFoundException.class, () -> organizationService.updateHealthFacility(request));
        verify(organizationRepository, never()).save(any());
    }

    @Test
    void updateHealthFacility_nameEffectivelyChanged_updatesName() {
        useNonAreaManagerCaller();
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);
        organization.setFormName(Constants.FORM_NAME_HEALTH_FACILITY);
        organization.setName("Old Name");

        when(organizationRepository.findById(1L)).thenReturn(Optional.of(organization));
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(
                "New Name", Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(null);

        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setName("New Name");

        organizationService.updateHealthFacility(request);

        assertEquals("New Name", organization.getName());
        verify(organizationRepository).save(organization);
    }

    @Test
    void updateHealthFacility_parentTenantIdDifferent_updatesParent() {
        useNonAreaManagerCaller();
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);
        organization.setParentOrganizationId(null);

        when(organizationRepository.findById(1L)).thenReturn(Optional.of(organization));

        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setParentTenantId(2L);

        organizationService.updateHealthFacility(request);

        assertEquals(Long.valueOf(2L), organization.getParentOrganizationId());
        verify(organizationRepository).save(organization);
    }

    @Test
    void updateHealthFacility_linkedSupervisorIds_callsAddOrganizationForUsers() {
        useNonAreaManagerCaller();
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);

        when(organizationRepository.findById(1L)).thenReturn(Optional.of(organization));

        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setLinkedSupervisorIds(List.of(10L, 20L));

        organizationService.updateHealthFacility(request);

        verify(userService).addOrganizationForUsers(List.of(10L, 20L), organization, request.getAppTypes());
        verify(organizationRepository).save(organization);
    }

    @Test
    void getOrganizations() {
        //Given
        String formName = Constants.FORM_NAME;
        List<Organization> expectedOrganizations = List.of(new Organization(), new Organization());

        //when
        when(organizationRepository.getOrganizationsByFormName(formName)).thenReturn(expectedOrganizations);

        //then
        List<Organization> actualOrganizations = organizationService.getOrganizations(formName);

        assertNotNull(actualOrganizations);
        assertEquals(expectedOrganizations.size(), actualOrganizations.size());
        assertEquals(expectedOrganizations, actualOrganizations);
    }

    @Test
    void toVerifyValidateParentOrganization() {
        //given
        User user = TestDataProvider.getUser();

        //then
        assertThrows(DataNotAcceptableException.class, () -> {
            organizationService
                    .validateParentOrganization(TestConstants.ONE, user);
        });
    }

    @Test
    void testValidateParentOrganization() {
        //given
        User user = TestDataProvider.getUser();

        //then
        organizationService.validateParentOrganization(TestConstants.FIVE, user);
    }

    @Test
    @DisplayName("Throw data conflict exception when name is already exist")
    void validateOrganizationThrowDataConflictExceptionWhenNameIsDuplicate() {
        Organization org = TestDataProvider.getOrganization();
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(org.getName(), org.getFormName(), false, true)).thenReturn(org);
        assertThrows(DataConflictException.class, () -> organizationService.validateOrganization(org.getName(), org.getFormName()));
    }

    @Test
    @DisplayName("Get the organization when requested id is valid")
    void getOrganizationByIdReturnOrganizationWhenIdIsValid() {
        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.getOrganizationById(organization.getId())).thenReturn(organization);
        Organization response = organizationService.getOrganizationById(organization.getId());
        assertNotNull(response, "Organization should not return null");
    }

    @Test
    @DisplayName("Throw data conflict exception when chiefdom name is already exist")
    void createChiefdomThrowDataConflictExceptionWhenNameIsDuplicate() {
        Organization org = TestDataProvider.getOrganization();
        Chiefdom chiefdom = TestDataProvider.getChiefdom();
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(chiefdom.getName(), Constants.FORM_NAME_CHIEFDOM, false, true)).thenReturn(org);
        assertThrows(DataConflictException.class, () -> organizationService.validateOrganization(chiefdom.getName(), Constants.FORM_NAME_CHIEFDOM));
    }

    @Test
    void createChiefdomWhenRequestIsValid() {
        ChiefdomRequestDTO request = TestDataProvider.getChiefdomRequestDto();
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(), Constants.FORM_NAME_CHIEFDOM, false, true)).thenReturn(null);
        List<UserRequestDTO> users = request.getUsers();
        doNothing().when(userService).validateUsers(users);
        Role role = TestDataProvider.getRole();
        when(roleService.getRoleByName(Constants.ROLE_REGION_ADMIN)).thenReturn(role);
        Organization organization = new Organization(Constants.FORM_NAME_CHIEFDOM, request.getName(), request.getTenantId());
        organization.setSequence(Constants.LONG_ZERO);
        when(organizationRepository.save(organization)).thenReturn(organization);
        Chiefdom chiefdom = TestDataProvider.getChiefdom();
        chiefdom.setId(1L);
        UserRequestDTO userFhirDTO = request.getUsers().get(0);
        userFhirDTO.setFhirId(Constants.STRING_FIVE);

        ResponseEntity<Chiefdom> responseEntity = new ResponseEntity<>(chiefdom, HttpStatus.CREATED);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        when(adminServiceApiInterface.createChiefdom(CommonUtil.getAuthToken(),
                UserContextHolder.getUserDto().getClient()
                , request)).thenReturn(responseEntity);
        when(organizationRepository.save(any())).thenReturn(organization);
        List<Long> roleIds = List.of(1l);
        Map<Long, Role> roles = Map.of(1l, role);
        when(roleService.getRoleMap(roleIds)).thenReturn(roles);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(),
                userFhirDTO)).thenReturn(userFhirDTO);
        organizationService.createChiefdom(request);
        TestDataProvider.cleanUp();
        verify(userService).validateUsers(request.getUsers());
        verify(userService).createUsers(anyList());
    }


    @Test
    void createDistrictWhenRequestIsValid() {
        DistrictRequestDTO request = TestDataProvider.getDistrictRequestDTO();
        when(organizationRepository.findByNameIgnoreCaseAndFormName(request.getName(), Constants.FORM_NAME_DISTRICT)).thenReturn(null);

        List<UserRequestDTO> users = request.getUsers();
        doNothing().when(userService).validateUsers(users);
        Role role = TestDataProvider.getRole();
        when(roleService.getRoleByName(Constants.ROLE_REGION_ADMIN)).thenReturn(role);
        Organization organization = new Organization(Constants.FORM_NAME_DISTRICT, request.getName(), request.getTenantId());
        organization.setSequence(Constants.LONG_ZERO);
        when(organizationRepository.save(organization)).thenReturn(organization);
        District district = TestDataProvider.getDistrict();
        district.setId(1L);
        UserRequestDTO userFhirDTO = request.getUsers().get(0);
        userFhirDTO.setFhirId(Constants.STRING_FIVE);

        ResponseEntity<District> responseEntity = new ResponseEntity<>(district, HttpStatus.CREATED);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        when(adminServiceApiInterface.createDistrict(CommonUtil.getAuthToken(),
                UserContextHolder.getUserDto().getClient()
                , request)).thenReturn(responseEntity);
        when(organizationRepository.save(any())).thenReturn(organization);
        List<Long> roleIds = List.of(1l);
        Map<Long, Role> roles = Map.of(1l, role);
        when(roleService.getRoleMap(roleIds)).thenReturn(roles);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(),
                userFhirDTO)).thenReturn(userFhirDTO);
        organizationService.createDistrict(request);
        TestDataProvider.cleanUp();
        verify(userService).validateUsers(request.getUsers());
        verify(userService).createUsers(anyList());
    }

    @Test
    void createDistrict_throwsException() {
        DistrictRequestDTO districtRequestDTO = TestDataProvider.getDistrictRequestDTO();
        Organization org = TestDataProvider.getOrganization();
                when(organizationRepository.findByNameIgnoreCaseAndFormName(districtRequestDTO.getName(), Constants.FORM_NAME_DISTRICT)).thenReturn(org);
//        doThrow(new DataConflictException()).when(organizationRepository).findByNameIgnoreCaseAndFormName(districtRequestDTO.getName(), Constants.FORM_NAME_DISTRICT);
        assertThrows(DataConflictException.class, () -> organizationService.createDistrict(districtRequestDTO));
//        organizationService.createDistrict(districtRequestDTO);
    }

    @Test
    void updateHealthFacility_throwsBadRequestWhenTenantIdMissing() {
        useNonAreaManagerCaller();
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(null);

        assertThrows(BadRequestException.class, () -> organizationService.updateHealthFacility(request));
    }

    @Test
    void updateHealthFacility_throwsDataNotFoundWhenOrganizationMissing() {
        useNonAreaManagerCaller();
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);

        when(organizationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(DataNotFoundException.class, () -> organizationService.updateHealthFacility(request));
    }

    @Test
    void isFacilityNameUnique_throwsDataNotAcceptableWhenNameNullOrBlank() {
        assertThrows(DataNotAcceptableException.class, () -> organizationService.isFacilityNameUnique(null, null));
        assertThrows(DataNotAcceptableException.class, () -> organizationService.isFacilityNameUnique("   ", null));
    }

    @Test
    void isFacilityNameUnique_returnsTrueWhenNoOrganizationFound() {
        String name = "Clinic A";
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(
                name.trim(), Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(null);

        assertTrue(organizationService.isFacilityNameUnique(name, null));
    }

    @Test
    void isFacilityNameUnique_returnsTrueWhenSameTenantId() {
        String name = "Clinic A";
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(5L);

        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(
                name.trim(), Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(organization);

        assertTrue(organizationService.isFacilityNameUnique("  Clinic A  ", 5L));
    }

    @Test
    void isFacilityNameUnique_returnsFalseWhenDifferentTenantId() {
        String name = "Clinic A";
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(5L);

        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(
                name.trim(), Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(organization);

        assertFalse(organizationService.isFacilityNameUnique(name, 10L));
    }

    @Test
    void isPostalCodeUnique_throwsDataNotAcceptableWhenNullOrBlank() {
        assertThrows(DataNotAcceptableException.class, () -> organizationService.isPostalCodeUnique(null, null));
        assertThrows(DataNotAcceptableException.class, () -> organizationService.isPostalCodeUnique("   ", null));
    }

    @Test
    void isPostalCodeUnique_throwsDataNotAcceptableWhenUserDtoNull() {
        try (MockedStatic<UserContextHolder> mocked = mockStatic(UserContextHolder.class)) {
            mocked.when(UserContextHolder::getUserDto).thenReturn(null);
            assertThrows(DataNotAcceptableException.class,
                    () -> organizationService.isPostalCodeUnique("12345", null));
        }
    }

    @Test
    void isPostalCodeUnique_returnsTrueWhenAdminReturnsTrue() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.checkPostalCodeUnique(any(), any(), any(), eq("12345"), eq(1L)))
                .thenReturn(true);
        assertTrue(organizationService.isPostalCodeUnique("  12345  ", 1L));
        TestDataProvider.cleanUp();
    }

    @Test
    void isPostalCodeUnique_returnsFalseWhenAdminReturnsFalse() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.checkPostalCodeUnique(any(), any(), any(), eq("12345"), eq(null)))
                .thenReturn(false);
        assertFalse(organizationService.isPostalCodeUnique("12345", null));
        TestDataProvider.cleanUp();
    }

    @Test
    void isFacilityNameUnique_returnsFalseWhenExcludeTenantIdNullAndOrgExists() {
        String name = "Clinic A";
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(5L);
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(
                name.trim(), Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(organization);

        assertFalse(organizationService.isFacilityNameUnique(name, null));
    }

    @Test
    void updateHealthFacility_nameNotUpdatedWhenRequestNameNull() {
        useNonAreaManagerCaller();
        Organization organization = TestDataProvider.getOrganization();
        organization.setId(1L);
        organization.setFormName(Constants.FORM_NAME_HEALTH_FACILITY);
        organization.setName("Clinic A");

        when(organizationRepository.findById(1L)).thenReturn(Optional.of(organization));

        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setName(null);

        organizationService.updateHealthFacility(request);

        verify(organizationRepository).save(organization);
        assertEquals("Clinic A", organization.getName());
    }

    @Test
    void activateOrDeactivateOrganization() {
        List<Long> formdataIdList = Arrays.asList(1L, 2L);
        boolean doActivate = false;
        List<String> fhirIds = Arrays.asList("fhirId1", "fhirId2");
        Organization org1 = TestDataProvider.getOrganization();
        org1.setId(1L);
        org1.setActive(true);

        Organization org2 = TestDataProvider.getOrganization();
        org2.setId(2L);
        org2.setActive(true);

        Set<Organization> existingOrganizations = new HashSet<>(Arrays.asList(org1, org2));
        List<Organization> organizations = new ArrayList<>(existingOrganizations);
        when(organizationRepository.findByIsDeletedFalseAndIsActiveAndIdIn(true, formdataIdList))
                .thenReturn(existingOrganizations);
        when(organizationRepository.saveAll(any())).thenReturn(organizations);

        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        doNothing().when(fhirServiceApiInterface).activateDeactivateOrganization(anyString(), anyString(), anyList(), anyBoolean());
        Boolean result = organizationService.activateOrDeactivateOrganization(formdataIdList, doActivate, fhirIds);
        TestDataProvider.cleanUp();
        assertTrue(result);
        verify(organizationRepository).findByIsDeletedFalseAndIsActiveAndIdIn(true, formdataIdList);
    }

    @Test
    void activateOrDeactivateOrganization_false() {
        List<Long> formdataIdList = null;
        boolean doActivate = false;
        List<String> fhirIds = Arrays.asList("fhirId1", "fhirId2");
        Boolean result = organizationService.activateOrDeactivateOrganization(formdataIdList, doActivate, fhirIds);
        Assertions.assertFalse(result);
    }

    @Test
    void getChildOrganizations() {
        Long tenantId = TestConstants.TWO;
        String formName = Constants.COUNTRY;
        List<Organization> childOrgs = List.of(TestDataProvider.getOrganization());

        //when
        when(organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(tenantId)).thenReturn(childOrgs);

        //then
        Map<String, List<Long>> response = organizationService.getChildOrganizations(tenantId, formName);
        assertNotNull(response);
    }

    @Test
    void getChildOrganizations_District() {
        Long tenantId = TestConstants.TWO;
        String formName = Constants.DISTRICT;
        List<Organization> childOrgs = List.of(TestDataProvider.getOrganization());

        //when
        when(organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(tenantId)).thenReturn(childOrgs);

        //then
        Map<String, List<Long>> response = organizationService.getChildOrganizations(tenantId, formName);
        assertNotNull(response);
    }

    @Test
    void getChildOrganizations_CHIEFDOM() {
        Long tenantId = TestConstants.TWO;
        String formName = Constants.CHIEFDOM;
        List<Organization> childOrgs = List.of(TestDataProvider.getOrganization());

        //when
        when(organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(tenantId)).thenReturn(childOrgs);

        //then
        Map<String, List<Long>> response = organizationService.getChildOrganizations(tenantId, formName);
        assertNotNull(response);
    }

    @Test
    void testUpdateCountryDisplayValues() {
        // given
        UpdateDisplayValuesRequestDTO request = new UpdateDisplayValuesRequestDTO();
        request.setId(1L);
        request.setDisplayValues(Map.of("key", "value"));
        Country country = TestDataProvider.getCountry();
        SuccessMessage<Country> successMessage = new SuccessMessage<>(true, "Success", country, null, 200, null);
        ResponseEntity<SuccessMessage<Country>> responseEntity = new ResponseEntity<>(successMessage, HttpStatus.OK);

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // when
        doReturn(responseEntity).when(adminServiceApiInterface).updateCountryDisplayValues(any(), any(), any(), eq(request));
        when(modelMapper.map(any(), eq(Country.class))).thenReturn(country);

        // then
        Country result = organizationService.updateCountryDisplayValues(request);
        TestDataProvider.cleanUp();
        assertNotNull(result);
        assertEquals(country.getName(), result.getName());
    }

    @Test
    void testUpdateCountryDisplayValues_Failure() {
        // given
        UpdateDisplayValuesRequestDTO request = new UpdateDisplayValuesRequestDTO();
        request.setId(1L);
        request.setDisplayValues(Map.of("key", "value"));
        ResponseEntity<SuccessMessage<Country>> responseEntity = ResponseEntity.ok().build();

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // when
        doReturn(responseEntity).when(adminServiceApiInterface).updateCountryDisplayValues(any(), any(), any(), eq(request));

        // then
        assertThrows(DataNotFoundException.class, () -> organizationService.updateCountryDisplayValues(request));
        TestDataProvider.cleanUp();
    }

    @Test
    void testUpdateCountryDisplayValues_EntityNull_Failure() {
        // given
        UpdateDisplayValuesRequestDTO request = new UpdateDisplayValuesRequestDTO();
        request.setId(1L);
        request.setDisplayValues(Map.of("key", "value"));
        SuccessMessage<Country> successMessage = new SuccessMessage<Country>(true, "Success", null, null, 200, null);
        successMessage.setEntity(null);
        ResponseEntity<SuccessMessage<Country>> responseEntity = new ResponseEntity<>(successMessage, HttpStatus.OK);

        TestDataProvider.init();
        TestDataProvider.getStaticMock();

        // when
        doReturn(responseEntity).when(adminServiceApiInterface).updateCountryDisplayValues(any(), any(), any(), eq(request));

        // then
        assertThrows(DataNotFoundException.class, () -> organizationService.updateCountryDisplayValues(request));
        TestDataProvider.cleanUp();
    }

    @Test
    void mapUserConvertsUsernameToLowerCase() {
        //given
        UserRequestDTO requestDTO = TestDataProvider.getUserRequestDTO();
        requestDTO.setUsername("TestUser@Example.COM");
        requestDTO.setEmail("TestUser@Example.COM");
        Organization organization = TestDataProvider.getOrganization();
        Role role = TestDataProvider.getRole();
        Set<Role> roles = Set.of(role);

        when(modelMapper.map(requestDTO, User.class)).thenAnswer(invocation -> {
            User u = new User();
            u.setUsername(requestDTO.getUsername());
            u.setEmail(requestDTO.getEmail());
            return u;
        });

        //when
        User result = invokeMapUser(requestDTO, organization, roles);

        //then
        assertEquals("testuser@example.com", result.getUsername());
        assertEquals("testuser@example.com", result.getEmail());
    }

    @Test
    void mapUserHandlesAlreadyLowercaseValues() {
        //given
        UserRequestDTO requestDTO = TestDataProvider.getUserRequestDTO();
        requestDTO.setUsername("alreadylowercase@test.com");
        requestDTO.setEmail("alreadylowercase@test.com");
        Organization organization = TestDataProvider.getOrganization();
        Role role = TestDataProvider.getRole();
        Set<Role> roles = Set.of(role);

        when(modelMapper.map(requestDTO, User.class)).thenAnswer(invocation -> {
            User u = new User();
            u.setUsername(requestDTO.getUsername());
            u.setEmail(requestDTO.getEmail());
            return u;
        });

        //when
        User result = invokeMapUser(requestDTO, organization, roles);

        //then
        assertEquals("alreadylowercase@test.com", result.getUsername());
        assertEquals("alreadylowercase@test.com", result.getEmail());
    }

    @Test
    void mapUserHandlesNullUsernameAndEmail() {
        //given
        UserRequestDTO requestDTO = TestDataProvider.getUserRequestDTO();
        requestDTO.setUsername(null);
        requestDTO.setEmail(null);
        Organization organization = TestDataProvider.getOrganization();
        Role role = TestDataProvider.getRole();
        Set<Role> roles = Set.of(role);

        //when
        User result = invokeMapUser(requestDTO, organization, roles);

        //then
        assertNull(result.getUsername());
        assertNull(result.getEmail());
    }

    @Test
    void mapUserCreatesInactiveUserWhenExplicitlyRequested() {
        UserRequestDTO requestDTO = TestDataProvider.getUserRequestDTO();
        requestDTO.setIsActive(Boolean.FALSE);
        Organization organization = TestDataProvider.getOrganization();
        Set<Role> roles = Set.of(TestDataProvider.getRole());

        User result = invokeMapUser(requestDTO, organization, roles);

        assertFalse(result.isActive());
    }

    @Test
    void mapUserDefaultsToActiveWhenStatusIsOmitted() {
        UserRequestDTO requestDTO = TestDataProvider.getUserRequestDTO();
        requestDTO.setIsActive(null);
        Organization organization = TestDataProvider.getOrganization();
        Set<Role> roles = Set.of(TestDataProvider.getRole());

        User result = invokeMapUser(requestDTO, organization, roles);

        assertTrue(result.isActive());
    }

    private User invokeMapUser(UserRequestDTO request, Organization organization, Set<Role> roles) {
        return ReflectionTestUtils.invokeMethod(organizationService, "mapUser", request, organization, roles);
    }

    @Test
    void deactivateAdmin_withoutTenants_callsTheRemoteServicesBeforeTheUserIsSaved() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(null);
        User user = TestDataProvider.getUser();
        user.setActive(true);
        when(userService.getUserById(request.getId())).thenReturn(user);
        when(userService.saveUser(user)).thenReturn(user);

        UserResponseDTO response = organizationService.deactivateAdmin(request);

        Assertions.assertNotNull(response);
        Assertions.assertFalse(user.isActive());
        org.mockito.InOrder inOrder = org.mockito.Mockito.inOrder(userService);
        inOrder.verify(userService).deleteUserTokenByUserName(user.getUsername(), user.getId());
        inOrder.verify(userService).saveUser(user);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deactivateAdmin without tenants: a DSO is checked against the target user first (UHIS-3796)")
    void deactivateAdmin_withoutTenants_dsoTargetRefused_deactivatesNothing() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(null);
        ForbiddenException refusal = new ForbiddenException(1001);
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        doThrow(refusal).when(geoScopeService).assertUserAccessible(request.getId());

        assertThrows(ForbiddenException.class, () -> organizationService.deactivateAdmin(request));

        verify(userService, never()).deleteUserTokenByUserName(any(), any());
        verify(userService, never()).saveUser(any(User.class));
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("deactivateAdmin without tenants: other callers keep today's behaviour (UHIS-3796)")
    void deactivateAdmin_withoutTenants_otherCaller_noTargetCheck() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(null);
        User user = TestDataProvider.getUser();
        when(userService.getUserById(request.getId())).thenReturn(user);
        when(userService.saveUser(user)).thenReturn(user);

        organizationService.deactivateAdmin(request);

        verify(geoScopeService, never()).assertUserAccessible(any());
        TestDataProvider.cleanUp();
    }

    @Test
    void removeAdmin_withoutTenants_clearsTheInsightAndReportOrganizationsAndSavesTheDeletedUser() {
        TestDataProvider.init();
        mockSuperAdminCaller();
        TestDataProvider.getStaticMock();
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of());
        User user = TestDataProvider.getUser();
        user.setInsightUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setReportUserOrganization(new ArrayList<>(List.of(TestDataProvider.getOrganization())));
        user.setFhirId(TestConstants.PARENT_ID);
        when(userService.getUserByIdNotDeleted(request.getId())).thenReturn(user);
        when(userService.saveUser(user)).thenReturn(user);

        UserResponseDTO response = organizationService.removeAdmin(request);

        Assertions.assertNotNull(response);
        Assertions.assertTrue(user.isDeleted());
        Assertions.assertTrue(user.getInsightUserOrganization().isEmpty());
        Assertions.assertTrue(user.getReportUserOrganization().isEmpty());
        org.mockito.InOrder inOrder = org.mockito.Mockito.inOrder(fhirServiceApiInterface, userService);
        inOrder.verify(fhirServiceApiInterface).deleteUser(any(), any(), any(), eq(TestConstants.PARENT_ID));
        inOrder.verify(userService).saveUser(user);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin saves a multi-district admin's divisions and districts as sent, with no division check (UHIS-3794)")
    void addAdmin_multiDistrictAdmin_savesDivisionsAndDistrictsWithoutDivisionCheck() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.FALSE);

        // Division is only a picker on the form (Product, 2026-12-10): access comes from the districts
        // (geo_scope_level DISTRICT), so a district outside the selected divisions (20) is not rejected.
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(null);
        request.setTenantId(2L);
        request.setSupervisorId(null);
        request.setRoleIds(List.of(46L));
        request.setVillageIds(null);
        request.setDivisionIds(List.of(1L));
        request.setDistrictIds(List.of(10L, 20L));

        Role multiDistrictAdmin = new Role();
        multiDistrictAdmin.setId(46L);
        multiDistrictAdmin.setName("MULTI_DISTRICT_ADMIN");
        multiDistrictAdmin.setSuiteAccessName("admin");
        multiDistrictAdmin.setGeoScopeLevel("DISTRICT");
        Set<Role> roles = Set.of(multiDistrictAdmin);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(organization);

        UserRequestDTO fhirResponse = new UserRequestDTO();
        fhirResponse.setFhirId("fhir-mda-1");
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request)).thenReturn(fhirResponse);

        User savedUser = new User();
        savedUser.setId(303L);
        savedUser.setRoles(roles);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(savedUser);

        organizationService.addAdmin(request);

        verify(userService).createUser(any(User.class), eq(true));
        verify(userService).setDivisionsForUser(303L, List.of(1L));
        verify(userService).setDistrictsForUser(303L, List.of(10L, 20L));
        verifyNoInteractions(districtRepository);
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin: a role the DSO may not assign is refused before anything is written (UHIS-3796)")
    void addAdmin_roleNotAssignableByCaller_rejectedBeforeAnyWrite() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(null);
        Set<Role> roles = stubRole(request, Constants.ROLE_HO, "DISTRICT");
        BadRequestException refusal = new BadRequestException(21011, "You are not allowed to assign the HO role");
        doThrow(refusal).when(multiDistrictAdminUserPolicy).assertRolesAssignable(roles, null);

        assertThrows(BadRequestException.class, () -> organizationService.addAdmin(request));

        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setDistrictsForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin: the role check gets the user being updated and stops the update (UHIS-3796)")
    void updateAdmin_roleNotAssignableByCaller_rejectedBeforeAnyWrite() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(55L);
        Set<Role> roles = stubRole(request, Constants.ROLE_SUPER_ADMIN, "NONE");
        BadRequestException refusal = new BadRequestException(21011, "You are not allowed to assign the SUPER_ADMIN role");
        doThrow(refusal).when(multiDistrictAdminUserPolicy).assertRolesAssignable(roles, 55L);

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).getUserByIdNotDeleted(anyLong());
        TestDataProvider.cleanUp();
    }

    private UserRequestDTO districtScopedRequest(Long id) {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        request.setId(id);
        request.setTenantId(2L);
        request.setSupervisorId(null);
        request.setRoleIds(List.of(46L));
        request.setVillageIds(null);
        request.setDivisionIds(List.of(1L));
        request.setDistrictIds(List.of(10L));
        return request;
    }

    private void stubDistrictScopedRole(UserRequestDTO request, String geoScopeLevel) {
        stubRole(request, "MULTI_DISTRICT_ADMIN", geoScopeLevel);
    }

    private Set<Role> stubRole(UserRequestDTO request, String roleName, String geoScopeLevel) {
        Role role = new Role();
        role.setId(46L);
        role.setName(roleName);
        role.setSuiteAccessName("admin");
        role.setGeoScopeLevel(geoScopeLevel);
        Set<Role> roles = Set.of(role);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        return roles;
    }

    @Test
    @DisplayName("addAdmin rejects a DISTRICT-scoped role with no districts and creates nothing (UHIS-3794)")
    void addAdmin_districtScopedRole_noDistricts_rejectedBeforeAnyWrite() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(null);
        request.setDistrictIds(List.of());
        stubDistrictScopedRole(request, "DISTRICT");

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.addAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setDivisionsForUser(anyLong(), any());
        verify(userService, never()).setDistrictsForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin treats a district list holding only nulls as empty for a DISTRICT-scoped role (UHIS-3794)")
    void addAdmin_districtScopedRole_onlyNullDistricts_rejected() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(null);
        request.setDistrictIds(java.util.Arrays.asList((Long) null));
        stubDistrictScopedRole(request, "DISTRICT");

        assertThrows(BadRequestException.class, () -> organizationService.addAdmin(request));

        verify(userService, never()).createUser(any(User.class), anyBoolean());
        TestDataProvider.cleanUp();
    }

    @ParameterizedTest
    @ValueSource(strings = {"upazila", "union", "healthFacility"})
    @DisplayName("addAdmin rejects upazila, union or facility tagging for a DISTRICT-scoped role (UHIS-3794)")
    void addAdmin_districtScopedRole_finerTagging_rejectedBeforeAnyWrite(String tagging) {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(null);
        switch (tagging) {
            case "upazila" -> request.setChiefdomIds(List.of(5L));
            case "union" -> request.setVillageIds(List.of(7L));
            default -> request.setHealthFacilityId(11L);
        }
        stubDistrictScopedRole(request, "DISTRICT");

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.addAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setDistrictsForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects a DISTRICT-scoped role with no districts and writes nothing (UHIS-3794)")
    void updateAdmin_districtScopedRole_noDistricts_rejectedBeforeAnyWrite() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(303L);
        request.setDistrictIds(null);
        stubDistrictScopedRole(request, "DISTRICT");

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(userService, never()).getUserByIdNotDeleted(anyLong());
        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setDistrictsForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("updateAdmin rejects upazila tagging for a DISTRICT-scoped role (UHIS-3794)")
    void updateAdmin_districtScopedRole_upazilaTagging_rejected() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(303L);
        request.setChiefdomIds(List.of(5L));
        stubDistrictScopedRole(request, "DISTRICT");

        assertThrows(BadRequestException.class, () -> organizationService.updateAdmin(request));

        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setUpazilasForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("The DISTRICT-scope rules do not apply to a role with another geo scope level (UHIS-3794)")
    void addAdmin_nonDistrictScopedRole_noDistricts_notRejectedByDistrictRule() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.FALSE);
        UserRequestDTO request = districtScopedRequest(null);
        request.setDistrictIds(null);
        request.setDivisionIds(null);
        stubDistrictScopedRole(request, "NONE");

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(organization);
        UserRequestDTO fhirResponse = new UserRequestDTO();
        fhirResponse.setFhirId("fhir-none-1");
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request)).thenReturn(fhirResponse);
        User savedUser = new User();
        savedUser.setId(304L);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(savedUser);

        organizationService.addAdmin(request);

        verify(userService).createUser(any(User.class), eq(true));
        TestDataProvider.cleanUp();
    }

    // HO and Divisional Manager are DISTRICT-scoped too (V2026_12_02_000), so the same rules apply to them.
    // This is intended (UHIS-3794 review, 2026-12-11).

    @ParameterizedTest
    @ValueSource(strings = {"HO", "DIVISIONAL_MANAGER"})
    @DisplayName("addAdmin rejects an HO or Divisional Manager with no districts and creates nothing (UHIS-3794)")
    void addAdmin_hoOrDivisionalManager_noDistricts_rejectedBeforeAnyWrite(String roleName) {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(null);
        request.setDivisionIds(null);
        request.setDistrictIds(List.of());
        stubRole(request, roleName, "DISTRICT");

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.addAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setDistrictsForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    // UHIS-3896: both telecounselor roles are DISTRICT-scoped (V2026_12_15_001), so the UHIS-3794 save rule
    // applies to them. Division stays on the form only to narrow the District list.

    @ParameterizedTest
    @ValueSource(strings = {"TECHNICAL_TELECOUNSELOR", "NON_TECHNICAL_TELECOUNSELOR"})
    @DisplayName("addAdmin rejects a telecounselor with a division but no district and creates nothing (UHIS-3896)")
    void addAdmin_telecounselor_divisionWithoutDistrict_rejectedBeforeAnyWrite(String roleName) {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(null);
        request.setDivisionIds(List.of(1L));
        request.setDistrictIds(List.of());
        stubRole(request, roleName, "DISTRICT");

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.addAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setDivisionsForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    @ParameterizedTest
    @ValueSource(strings = {"upazila", "union", "healthFacility"})
    @DisplayName("updateAdmin rejects upazila, union or facility tagging for a telecounselor and writes nothing (UHIS-3896)")
    void updateAdmin_telecounselor_finerTagging_rejectedBeforeAnyWrite(String tagging) {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(303L);
        switch (tagging) {
            case "upazila" -> request.setChiefdomIds(List.of(5L));
            case "union" -> request.setVillageIds(List.of(7L));
            default -> request.setHealthFacilityId(11L);
        }
        stubRole(request, "TECHNICAL_TELECOUNSELOR", "DISTRICT");

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.updateAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setDistrictsForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    @Test
    @DisplayName("addAdmin saves a telecounselor tagged to a division and one of its districts, as the web form sends it (UHIS-3896)")
    void addAdmin_telecounselor_divisionAndDistrict_saved() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.FALSE);
        UserRequestDTO request = districtScopedRequest(null);
        request.setDivisionIds(List.of(1L));
        request.setDistrictIds(List.of(10L));
        Set<Role> roles = stubRole(request, "TECHNICAL_TELECOUNSELOR", "DISTRICT");

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(organization);
        UserRequestDTO fhirResponse = new UserRequestDTO();
        fhirResponse.setFhirId("fhir-tc-1");
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request)).thenReturn(fhirResponse);
        User savedUser = new User();
        savedUser.setId(307L);
        savedUser.setRoles(roles);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(savedUser);

        organizationService.addAdmin(request);

        verify(userService).createUser(any(User.class), eq(true));
        verify(userService).setDivisionsForUser(307L, List.of(1L));
        verify(userService).setDistrictsForUser(307L, List.of(10L));
        TestDataProvider.cleanUp();
    }

    private static Branch branch(Long id, Long districtId) {
        Branch branch = new Branch();
        branch.setId(id);
        branch.setDistrictId(districtId);
        return branch;
    }

    @Test
    @DisplayName("addAdmin saves a Divisional Manager whose branches are inside the selected districts (UHIS-3955)")
    void addAdmin_divisionalManager_branchesInsideDistricts_saved() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.FALSE);
        UserRequestDTO request = districtScopedRequest(null);
        request.setDivisionIds(null);
        request.setDistrictIds(List.of(10L, 20L));
        request.setBranchIds(List.of(9L, 8L));
        Set<Role> roles = stubRole(request, "DIVISIONAL_MANAGER", "DISTRICT");
        List<Branch> branches = List.of(branch(9L, 10L), branch(8L, 20L));
        when(branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(Set.of(9L, 8L))).thenReturn(branches);

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(organization);
        UserRequestDTO fhirResponse = new UserRequestDTO();
        fhirResponse.setFhirId("fhir-dm-branches");
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request)).thenReturn(fhirResponse);
        User savedUser = new User();
        savedUser.setId(306L);
        savedUser.setRoles(roles);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(savedUser);

        organizationService.addAdmin(request);

        verify(userService).createUser(any(User.class), eq(true));
        verify(userService).setDistrictsForUser(306L, List.of(10L, 20L));
        verify(userService).setBranchesForUser(306L, List.of(9L, 8L));
        TestDataProvider.cleanUp();
    }

    @ParameterizedTest
    @ValueSource(strings = {"HO", "DIVISIONAL_MANAGER", "MULTI_DISTRICT_ADMIN"})
    @DisplayName("addAdmin rejects a branch in another district for any DISTRICT-scoped role and creates nothing (UHIS-3955)")
    void addAdmin_districtScopedRole_branchOutsideDistricts_rejectedBeforeAnyWrite(String roleName) {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(null);
        request.setDistrictIds(List.of(10L));
        request.setBranchIds(List.of(9L, 8L));
        stubRole(request, roleName, "DISTRICT");
        List<Branch> branches = List.of(branch(9L, 10L), branch(8L, 99L));
        when(branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(Set.of(9L, 8L))).thenReturn(branches);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.addAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setBranchesForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    @ParameterizedTest
    @ValueSource(strings = {"HO", "DIVISIONAL_MANAGER"})
    @DisplayName("updateAdmin rejects a branch that does not exist or is deleted, and writes nothing (UHIS-3955)")
    void updateAdmin_districtScopedRole_unknownBranch_rejectedBeforeAnyWrite(String roleName) {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = districtScopedRequest(303L);
        request.setDivisionIds(null);
        request.setBranchIds(List.of(9L));
        stubRole(request, roleName, "DISTRICT");
        when(branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(Set.of(9L))).thenReturn(List.of());

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> organizationService.updateAdmin(request));

        assertEquals(21011, exception.getCode());
        verify(userService, never()).getUserByIdNotDeleted(anyLong());
        verify(userService, never()).createUser(any(User.class), anyBoolean());
        verify(userService, never()).setBranchesForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }

    @ParameterizedTest
    @ValueSource(strings = {"HO", "DIVISIONAL_MANAGER"})
    @DisplayName("addAdmin saves an HO or Divisional Manager with districts and no divisions (UHIS-3794)")
    void addAdmin_hoOrDivisionalManager_districtsWithoutDivisions_saved(String roleName) {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        ReflectionTestUtils.setField(organizationService, "supersetEnable", Boolean.FALSE);
        // HO and Divisional Manager pick districts directly on the web form; no division is sent.
        UserRequestDTO request = districtScopedRequest(null);
        request.setDivisionIds(null);
        request.setDistrictIds(List.of(10L, 20L));
        Set<Role> roles = stubRole(request, roleName, "DISTRICT");

        Organization organization = TestDataProvider.getOrganization();
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(2L)).thenReturn(organization);
        UserRequestDTO fhirResponse = new UserRequestDTO();
        fhirResponse.setFhirId("fhir-" + roleName);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request)).thenReturn(fhirResponse);
        User savedUser = new User();
        savedUser.setId(305L);
        savedUser.setRoles(roles);
        when(userService.createUser(any(User.class), eq(true))).thenReturn(savedUser);

        organizationService.addAdmin(request);

        verify(userService).createUser(any(User.class), eq(true));
        verify(userService).setDistrictsForUser(305L, List.of(10L, 20L));
        verify(userService, never()).setDivisionsForUser(anyLong(), any());
        TestDataProvider.cleanUp();
    }
}
