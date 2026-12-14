package com.mdtlabs.coreplatform.authservice.authenticationserver;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.authservice.repository.UserResyncRequestRepository;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResyncDetailsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserResyncRequest;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jwt.EncryptedJWT;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.interfaces.RSAPublicKey;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.authservice.AuthServiceConstants;
import com.mdtlabs.coreplatform.authservice.common.TestConstants;
import com.mdtlabs.coreplatform.authservice.common.TestDataProvider;
import com.mdtlabs.coreplatform.authservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.authservice.repository.UserRepository;
import com.mdtlabs.coreplatform.authservice.service.PersistentSessionService;
import com.mdtlabs.coreplatform.authservice.service.UserTokenService;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingException;
import com.mdtlabs.coreplatform.commonservice.common.devicebinding.DeviceBindingService;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.security.InternalAssertionService;

import jakarta.servlet.http.HttpServletResponse;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AuthenticationSuccessTest {

    @InjectMocks
    AuthenticationSuccess authenticationSuccess;

    @Mock
    private UserTokenService userTokenService;

    @Mock
    private PersistentSessionService persistentSessionService;

    @Mock
    private PersistentSessionCookies persistentSessionCookies;

    @Mock
    private RedisTemplate<String, Map<String, List<String>>> redisTemplate;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DistrictCodeResolver districtCodeResolver;

    @Mock
    private InternalAssertionService internalAssertionService;

    @Mock
    private UserResyncRequestRepository userResyncRequestRepository;

    @Mock
    private DeviceBindingService deviceBindingService;

    @TempDir
    Path tempDir;

    @Test
    void init() throws Exception {
        //given: a throwaway keypair generated for this test run, not the repo's committed key
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        Path keyFile = tempDir.resolve("public_key.der");
        Files.write(keyFile, keyPair.getPublic().getEncoded());
        ReflectionTestUtils.setField(authenticationSuccess, "publicKeyPath", keyFile.toString());

        //then
        authenticationSuccess.init();
        assertNotNull(ReflectionTestUtils.getField(authenticationSuccess, "publicRsaKey"));
    }

    @Test
    void catchInitException() {
        //given: a path that does not resolve to a key file
        ReflectionTestUtils.setField(authenticationSuccess, "publicKeyPath", tempDir.resolve("missing.der").toString());

        //then
        authenticationSuccess.init();
        assertNotNull(Boolean.TRUE);
    }

    private RSAPublicKey getRSAPublicKey() {
        return new RSAPublicKey() {
            @Override
            public BigInteger getPublicExponent() {
                return new BigInteger("65537");
            }

            @Override
            public String getAlgorithm() {
                return "RSA";
            }

            @Override
            public String getFormat() {
                return null;
            }

            @Override
            public byte[] getEncoded() {
                return null;
            }

            @Override
            public BigInteger getModulus() {
                return TestConstants.BIG_INTEGER;
            }
        };
    }

    private Authentication getAuth(String roleName) {
        return new Authentication() {
            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return null;
            }

            @Override
            public Object getCredentials() {
                return null;
            }

            @Override
            public Object getDetails() {
                return null;
            }

            @Override
            public Object getPrincipal() {
                User user = TestDataProvider.getUser();
                user.setRoles(Set.of(new Role(TestConstants.ONE, roleName)));
                return user;
            }

            @Override
            public boolean isAuthenticated() {
                return false;
            }

            @Override
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {

            }

            @Override
            public String getName() {
                return null;
            }
        };
    }

    private SecurityContext getSecurityContext(String userName) {
        return new SecurityContext() {
            @Override
            public Authentication getAuthentication() {
                return getAuth(userName);
            }

            @Override
            public void setAuthentication(Authentication authentication) {

            }
        };
    }

    @Test
    void onAuthenticationSuccess() {
        //given
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", getRSAPublicKey());
        ReflectionTestUtils.setField(authenticationSuccess , "authTokenLimit", 241l);
        MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class);
        securityContextHolder.when(SecurityContextHolder::getContext)
                .thenReturn(getSecurityContext(Constants.ROLE_SUPER_USER));
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_ADMIN);
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = getAuth(Constants.ROLE_SUPER_USER);
        User user = TestDataProvider.getUser();

        //when
        doNothing().when(userTokenService).saveUserToken(TestConstants.TOKEN, Constants.ROLE_SUPER_USER,
                Constants.CLIENT_ADMIN, TestConstants.ONE, TestConstants.APP_VERSION);

        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("spice web",new ArrayList<>());
        applicationRoles.get("spice web").add("SUPER_USER");
        applicationRoles.put("mob",List.of("SUPER_USER"));
        roleListRedis.add(applicationRoles);
        List<Role> roles = List.of(TestDataProvider.getRole());

        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, 0)).thenReturn(new ArrayList<>());
        when(roleRepository.getActiveRoles()).thenReturn(roles);
        when(operations.leftPush(Constants.ROLE_REDIS_KEY, roles)).thenReturn(TestConstants.ONE);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
        when(userRepository.getUserByUsername(user.getUsername(), true)).thenReturn(user);

        //then
        authenticationSuccess.onAuthenticationSuccess(httpServletRequest, httpServletResponse, authentication);
        assertNotNull(httpServletRequest);
        securityContextHolder.close();
    }

    /**
     * UHIS-3593 regression: assignUserRoleByClient rebuilds each role via Role's 5-arg
     * (id, name, level, suiteAccessName, appTypes) constructor, which predates geoScopeLevel and
     * silently dropped it - every geo-scoped role (AREA_MANAGER/DIVISIONAL_MANAGER/HO) would log in
     * with geoScopeLevel null, so every downstream GeoScopeResolver call would treat them as not
     * geo-scoped at all (unrestricted, country-wide access, not just "no narrower than before").
     * Caught live (not by any existing test) end-to-end via /region-details before this was added.
     * Calls the private method directly (no login/response plumbing needed to exercise it).
     */
    @Test
    void assignUserRoleByClient_preservesGeoScopeLevel() {
        //given
        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("mob", List.of("SUPER_USER"));
        roleListRedis.add(applicationRoles);
        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);

        Role role = new Role(TestConstants.ONE, Constants.ROLE_SUPER_USER, TestConstants.ONE);
        role.setGeoScopeLevel("CHIEFDOM");
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setRoles(List.of(role));

        //when
        UserContextDTO result = ReflectionTestUtils.invokeMethod(authenticationSuccess,
                "assignUserRoleByClient", Constants.CLIENT_SPICE_MOBILE, userContextDTO);

        //then
        assertEquals("CHIEFDOM", result.getRoles().get(0).getGeoScopeLevel());
    }

    private static final PendingDeviceBind PENDING = new PendingDeviceBind(1L, "user", "d101");

    /** Arranges a login that resolves its role for the mobile client; returns the request carrying a pending bind. */
    private MockHttpServletRequest arrangeMobileLogin(String roleName, MockedStatic<SecurityContextHolder> holder) {
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", getRSAPublicKey());
        ReflectionTestUtils.setField(authenticationSuccess, "authTokenLimit", 241L);
        holder.when(SecurityContextHolder::getContext).thenReturn(getSecurityContext(roleName));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(Constants.HEADER_CLIENT, "mob");
        request.setAttribute(PendingDeviceBind.REQUEST_ATTRIBUTE, PENDING);
        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("mob", List.of("SUPER_USER"));
        roleListRedis.add(applicationRoles);
        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
        when(roleRepository.getActiveRoles()).thenReturn(List.of(TestDataProvider.getRole()));
        when(userRepository.getUserByUsername(any(), eq(true))).thenReturn(TestDataProvider.getUser());
        return request;
    }

    @Test
    void deviceIsBoundAfterTheRoleForTheClientIsResolved() {
        try (MockedStatic<SecurityContextHolder> holder = mockStatic(SecurityContextHolder.class)) {
            MockHttpServletRequest request = arrangeMobileLogin(Constants.ROLE_SUPER_USER, holder);
            when(deviceBindingService.bind(1L, "user", "d101")).thenReturn(true);
            MockHttpServletResponse response = new MockHttpServletResponse();

            authenticationSuccess.onAuthenticationSuccess(request, response, getAuth(Constants.ROLE_SUPER_USER));

            verify(deviceBindingService).bind(1L, "user", "d101");
            verify(deviceBindingService, never()).releaseBinding(any(), any());
            assertEquals(200, response.getStatus());
        }
    }

    @Test
    void loginRejectedForItsRoleNeverBindsTheDevice() {
        try (MockedStatic<SecurityContextHolder> holder = mockStatic(SecurityContextHolder.class)) {
            // The user has a role that is not valid for the mobile client.
            MockHttpServletRequest request = arrangeMobileLogin("WEB_ONLY_ROLE", holder);

            assertThrows(BadCredentialsException.class, () -> authenticationSuccess
                    .onAuthenticationSuccess(request, new MockHttpServletResponse(), getAuth("WEB_ONLY_ROLE")));

            verifyNoInteractions(deviceBindingService);
        }
    }

    @Test
    void bindRejectedAtSuccessStageAnswers401WithCodeAndIssuesNoSession() {
        try (MockedStatic<SecurityContextHolder> holder = mockStatic(SecurityContextHolder.class)) {
            MockHttpServletRequest request = arrangeMobileLogin(Constants.ROLE_SUPER_USER, holder);
            when(deviceBindingService.bind(any(), any(), any())).thenThrow(new DeviceBindingException());
            MockHttpServletResponse response = new MockHttpServletResponse();

            authenticationSuccess.onAuthenticationSuccess(request, response, getAuth(Constants.ROLE_SUPER_USER));

            assertEquals(401, response.getStatus());
            assertTrue(response.getContentAsString().contains("\"code\":" + DeviceBindingException.CODE));
            verifyNoInteractions(userTokenService);
            assertNull(response.getHeader(Constants.AUTHORIZATION));
        } catch (java.io.UnsupportedEncodingException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @Test
    void sessionFailureAfterANewBindReleasesTheBinding() {
        try (MockedStatic<SecurityContextHolder> holder = mockStatic(SecurityContextHolder.class)) {
            MockHttpServletRequest request = arrangeMobileLogin(Constants.ROLE_SUPER_USER, holder);
            when(deviceBindingService.bind(1L, "user", "d101")).thenReturn(true);
            doThrow(new RedisConnectionFailureException("redis down")).when(userTokenService)
                    .saveUserToken(any(), any(), any(), anyLong(), any());

            assertThrows(RedisConnectionFailureException.class, () -> authenticationSuccess
                    .onAuthenticationSuccess(request, new MockHttpServletResponse(), getAuth(Constants.ROLE_SUPER_USER)));

            verify(deviceBindingService).releaseBinding(1L, "user");
        }
    }

    @Test
    void sessionFailureForAnAlreadyBoundDeviceKeepsTheBinding() {
        try (MockedStatic<SecurityContextHolder> holder = mockStatic(SecurityContextHolder.class)) {
            MockHttpServletRequest request = arrangeMobileLogin(Constants.ROLE_SUPER_USER, holder);
            when(deviceBindingService.bind(1L, "user", "d101")).thenReturn(false);
            doThrow(new RedisConnectionFailureException("redis down")).when(userTokenService)
                    .saveUserToken(any(), any(), any(), anyLong(), any());

            assertThrows(RedisConnectionFailureException.class, () -> authenticationSuccess
                    .onAuthenticationSuccess(request, new MockHttpServletResponse(), getAuth(Constants.ROLE_SUPER_USER)));

            verify(deviceBindingService, never()).releaseBinding(any(), any());
        }
    }

    @Test
    void loginWithoutPendingBindDoesNotTouchTheBindingService() {
        try (MockedStatic<SecurityContextHolder> holder = mockStatic(SecurityContextHolder.class)) {
            MockHttpServletRequest request = arrangeMobileLogin(Constants.ROLE_SUPER_USER, holder);
            request.removeAttribute(PendingDeviceBind.REQUEST_ATTRIBUTE);

            authenticationSuccess.onAuthenticationSuccess(request, new MockHttpServletResponse(),
                    getAuth(Constants.ROLE_SUPER_USER));

            verifyNoInteractions(deviceBindingService);
        }
    }

    @Test
    void onAuthenticationSuccess_mintsAndSetsInternalAssertionHeader() {
        //given
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", getRSAPublicKey());
        ReflectionTestUtils.setField(authenticationSuccess , "authTokenLimit", 241l);
        MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class);
        securityContextHolder.when(SecurityContextHolder::getContext)
                .thenReturn(getSecurityContext(Constants.ROLE_SUPER_USER));
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_ADMIN);
        MockHttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = getAuth(Constants.ROLE_SUPER_USER);
        User user = TestDataProvider.getUser();

        //when
        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("spice web",new ArrayList<>());
        applicationRoles.get("spice web").add("SUPER_USER");
        applicationRoles.put("mob",List.of("SUPER_USER"));
        roleListRedis.add(applicationRoles);
        List<Role> roles = List.of(TestDataProvider.getRole());

        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, 0)).thenReturn(new ArrayList<>());
        when(roleRepository.getActiveRoles()).thenReturn(roles);
        when(operations.leftPush(Constants.ROLE_REDIS_KEY, roles)).thenReturn(TestConstants.ONE);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
        when(userRepository.getUserByUsername(user.getUsername(), true)).thenReturn(user);
        when(internalAssertionService.mint(any())).thenReturn("minted-internal-assertion");

        //then
        authenticationSuccess.onAuthenticationSuccess(httpServletRequest, httpServletResponse, authentication);
        Assertions.assertEquals("minted-internal-assertion",
                httpServletResponse.getHeader(Constants.HEADER_INTERNAL_ASSERTION));

        // Regression check: AuthenticationFilter.setAuthenticationInSecurityContext only populates
        // Spring Security's own SecurityContext when the assertion's UserContextDTO has a non-null
        // authorization - without this, the internal-assertion fast path passes our own filter but a
        // downstream request is then rejected by Spring Security's AuthorizationFilter with a 401,
        // since it never sees an authenticated SecurityContext. That authorization must be a
        // placeholder, not the live bearer token: the assertion's claims are signed but not
        // encrypted, so embedding the real token would leak it to every downstream hop and any
        // header-capturing log/APM span for the assertion's TTL.
        org.mockito.ArgumentCaptor<UserContextDTO> mintedUserCaptor = org.mockito.ArgumentCaptor.forClass(UserContextDTO.class);
        verify(internalAssertionService).mint(mintedUserCaptor.capture());
        Assertions.assertNotNull(mintedUserCaptor.getValue().getAuthorization());
        Assertions.assertEquals(AuthServiceConstants.INTERNAL_ASSERTION_AUTH_PLACEHOLDER, mintedUserCaptor.getValue().getAuthorization());
        Assertions.assertNotEquals(httpServletResponse.getHeader(Constants.AUTHORIZATION), mintedUserCaptor.getValue().getAuthorization());
        securityContextHolder.close();
    }

    @Test
    void onAuthenticationSuccess_mintingFails_stillCompletesLoginWithoutInternalAssertionHeader() {
        //given: a minting failure must never break login - the caller just doesn't get an
        //X-Internal-Assertion header and falls back to full legacy auth on its next hop.
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", getRSAPublicKey());
        ReflectionTestUtils.setField(authenticationSuccess , "authTokenLimit", 241l);
        MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class);
        securityContextHolder.when(SecurityContextHolder::getContext)
                .thenReturn(getSecurityContext(Constants.ROLE_SUPER_USER));
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_ADMIN);
        MockHttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = getAuth(Constants.ROLE_SUPER_USER);
        User user = TestDataProvider.getUser();

        //when
        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("spice web",new ArrayList<>());
        applicationRoles.get("spice web").add("SUPER_USER");
        applicationRoles.put("mob",List.of("SUPER_USER"));
        roleListRedis.add(applicationRoles);
        List<Role> roles = List.of(TestDataProvider.getRole());

        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, 0)).thenReturn(new ArrayList<>());
        when(roleRepository.getActiveRoles()).thenReturn(roles);
        when(operations.leftPush(Constants.ROLE_REDIS_KEY, roles)).thenReturn(TestConstants.ONE);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
        when(userRepository.getUserByUsername(user.getUsername(), true)).thenReturn(user);
        when(internalAssertionService.mint(any())).thenThrow(new IllegalStateException("private key not configured"));

        //then
        authenticationSuccess.onAuthenticationSuccess(httpServletRequest, httpServletResponse, authentication);
        Assertions.assertNull(httpServletResponse.getHeader(Constants.HEADER_INTERNAL_ASSERTION));
        Assertions.assertNotNull(httpServletResponse.getHeader(Constants.AUTHORIZATION));
        securityContextHolder.close();
    }

    @Test
    void onAuthenticationSuccess_client() {
        //given
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", getRSAPublicKey());
        MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class);
        securityContextHolder.when(SecurityContextHolder::getContext)
                .thenReturn(getSecurityContext(Constants.ROLE_SUPER_USER));
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_WEB);
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = getAuth(Constants.ROLE_SUPER_USER);
        User user = TestDataProvider.getUser();

        //when
        doNothing().when(userTokenService).saveUserToken(TestConstants.TOKEN, Constants.ROLE_SUPER_USER,
                Constants.CLIENT_ADMIN, TestConstants.ONE, TestConstants.APP_VERSION);

        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("admin",new ArrayList<>());
        applicationRoles.get("admin").add("SUPER_USER");
        roleListRedis.add(applicationRoles);
        List<Role> roles = List.of(TestDataProvider.getRole());
        ReflectionTestUtils.setField(authenticationSuccess, "authTokenLimit", TestConstants.ONE);

        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, 0)).thenReturn(new ArrayList<>());
        when(roleRepository.getActiveRoles()).thenReturn(roles);
        when(operations.leftPush(Constants.ROLE_REDIS_KEY, roles)).thenReturn(TestConstants.ONE);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
        when(userRepository.getUserByUsername(user.getUsername(), true)).thenReturn(user);

        //then
        authenticationSuccess.onAuthenticationSuccess(httpServletRequest, httpServletResponse, authentication);
        assertNotNull(httpServletRequest);
        securityContextHolder.close();
    }

    @Test
    void onAuthenticationSuccess_client_environment() {
        //given
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", getRSAPublicKey());
        MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class);
        securityContextHolder.when(SecurityContextHolder::getContext)
                .thenReturn(getSecurityContext(Constants.ROLE_SUPER_USER));
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_WEB);
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = getAuth(Constants.ROLE_SUPER_USER);
        User user = TestDataProvider.getUser();

        //when
        doNothing().when(userTokenService).saveUserToken(TestConstants.TOKEN, Constants.ROLE_SUPER_USER,
                Constants.CLIENT_ADMIN, TestConstants.ONE, TestConstants.APP_VERSION);

        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("admin",new ArrayList<>());
        applicationRoles.get("admin").add("SUPER_USER");
        roleListRedis.add(applicationRoles);
        List<Role> roles = List.of(TestDataProvider.getRole());
        ReflectionTestUtils.setField(authenticationSuccess, "environment", Constants.DEV_ENVIRONMENT);
        ReflectionTestUtils.setField(authenticationSuccess, "authTokenLimit", TestConstants.ONE);
        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, 0)).thenReturn(new ArrayList<>());
        when(roleRepository.getActiveRoles()).thenReturn(roles);
        when(operations.leftPush(Constants.ROLE_REDIS_KEY, roles)).thenReturn(TestConstants.ONE);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
        when(userRepository.getUserByUsername(user.getUsername(), true)).thenReturn(user);

        //then
        authenticationSuccess.onAuthenticationSuccess(httpServletRequest, httpServletResponse, authentication);
        assertNotNull(httpServletRequest);
        securityContextHolder.close();
    }



    @Test
    void testOnAuthenticationSuccess() {
        //given
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", getRSAPublicKey());
        ReflectionTestUtils.setField(authenticationSuccess , "authTokenLimit", 241l);
        MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class);
        securityContextHolder.when(SecurityContextHolder::getContext)
                .thenReturn(getSecurityContext(Constants.ROLE_CFR_REPORT_ADMIN));
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_CFR);
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = getAuth(Constants.ROLE_CFR_REPORT_ADMIN);
        //when
        doNothing().when(userTokenService).saveUserToken(TestConstants.TOKEN, Constants.ROLE_CFR_REPORT_ADMIN,
                Constants.CLIENT_CFR, TestConstants.ONE, TestConstants.APP_VERSION);

        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("spice web",new ArrayList<>());
        applicationRoles.get("spice web").add("SUPER_USER");
        applicationRoles.put("cfr web", List.of("CFR_REPORT_ADMIN"));
        applicationRoles.put("mob", List.of("CFR_REPORT_ADMIN"));
        roleListRedis.add(applicationRoles);
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();

        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, 0)).thenReturn(new ArrayList<>());
        when(roleRepository.getActiveRoles()).thenReturn(roles);
        when(operations.leftPush(Constants.ROLE_REDIS_KEY, roles)).thenReturn(TestConstants.ONE);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
        when(userRepository.getUserByUsername(user.getUsername(), true)).thenReturn(user);

        //then
        authenticationSuccess.onAuthenticationSuccess(httpServletRequest, httpServletResponse, authentication);
        Assertions.assertEquals(Constants.CLIENT_CFR, httpServletRequest.getHeader(Constants.HEADER_CLIENT));

        //given
        securityContextHolder.when(SecurityContextHolder::getContext)
                .thenReturn(getSecurityContext(Constants.ROLE_REGION_ADMIN));
        Authentication finalAuthentication = getAuth(Constants.ROLE_REGION_ADMIN);
        //then
        Assertions.assertThrows(BadCredentialsException.class,
                () -> authenticationSuccess
                        .onAuthenticationSuccess(httpServletRequest, httpServletResponse, finalAuthentication));
        securityContextHolder.close();
    }

    @Test
    void verifyOnAuthenticationSuccess() {
        //given
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", getRSAPublicKey());
        ReflectionTestUtils.setField(authenticationSuccess , "authTokenLimit", 241l);
        MockedStatic<SecurityContextHolder> securityContextHolder = mockStatic(SecurityContextHolder.class);
        securityContextHolder.when(SecurityContextHolder::getContext)
                .thenReturn(getSecurityContext(Constants.ROLE_NURSE));
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_SPICE_MOBILE);
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = getAuth(Constants.ROLE_NURSE);

        //when
        doNothing().when(userTokenService).saveUserToken(TestConstants.TOKEN, Constants.ROLE_SUPER_USER,
                Constants.CLIENT_ADMIN, TestConstants.ONE, TestConstants.APP_VERSION);
        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("spice web",new ArrayList<>());
        applicationRoles.get("spice web").add("SUPER_USER");
        applicationRoles.put("cfr web", List.of("CFR_REPORT_ADMIN"));
        applicationRoles.put("spice mobile", List.of("NURSE"));
        applicationRoles.put("mob", List.of("NURSE"));

        roleListRedis.add(applicationRoles);
        List<Role> roles = List.of(TestDataProvider.getRole());
        User user = TestDataProvider.getUser();

        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, 0)).thenReturn(new ArrayList<>());
        when(roleRepository.getActiveRoles()).thenReturn(roles);
        when(operations.leftPush(Constants.ROLE_REDIS_KEY, roles)).thenReturn(TestConstants.ONE);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
        when(userRepository.getUserByUsername(user.getUsername(), true)).thenReturn(user);
        when(userRepository.getUserByPhonenumber(user.getUsername())).thenReturn(user);
        //then
        authenticationSuccess.onAuthenticationSuccess(httpServletRequest, httpServletResponse, authentication);
        assertNotNull(authentication);

        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(new ArrayList<>())
            .thenReturn(roleListRedis);
        authenticationSuccess.onAuthenticationSuccess(httpServletRequest, httpServletResponse, authentication);
        assertNotNull(authentication);
        securityContextHolder.close();
    }

    @Test
    void onAuthenticationSuccessException() {
        //given
        MockHttpServletRequest httpServletRequest = new MockHttpServletRequest();
        httpServletRequest.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_SPICE_WEB);
        HttpServletResponse httpServletResponse = new MockHttpServletResponse();
        Authentication authentication = getAuth(Constants.ROLE_SUPER_USER);

        //then
        authenticationSuccess.onAuthenticationSuccess(httpServletRequest, httpServletResponse, authentication);
        assertNotNull(Boolean.TRUE);
    }


    private MockHttpServletResponse webLogin(String rememberMe,
                                             PersistentSessionService.RotatedSession rotated) {
        when(persistentSessionCookies.sessionMarker())
                .thenReturn(org.springframework.http.ResponseCookie.from("AuthSession", "1").build());
        when(persistentSessionCookies.clearSessionMarker())
                .thenReturn(org.springframework.http.ResponseCookie.from("AuthSession", "").maxAge(0).build());
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", getRSAPublicKey());
        ReflectionTestUtils.setField(authenticationSuccess, "authTokenLimit", 240L);
        try (MockedStatic<SecurityContextHolder> holder = mockStatic(SecurityContextHolder.class)) {
            holder.when(SecurityContextHolder::getContext).thenReturn(getSecurityContext(Constants.ROLE_SUPER_USER));
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_WEB);
            if (null != rememberMe) {
                request.setParameter(AuthenticationSuccess.REMEMBER_ME_PARAMETER, rememberMe);
            }
            if (null != rotated) {
                request.setAttribute(AuthenticationSuccess.REFRESHED_SESSION_ATTRIBUTE, rotated);
            }
            MockHttpServletResponse response = new MockHttpServletResponse();
            User user = TestDataProvider.getUser();

            ListOperations operations = mock(ListOperations.class);
            List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
            Map<String, List<String>> applicationRoles = new HashMap<>();
            applicationRoles.put("admin", new ArrayList<>());
            applicationRoles.get("admin").add("SUPER_USER");
            roleListRedis.add(applicationRoles);
            when(redisTemplate.opsForList()).thenReturn(operations);
            when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, 0)).thenReturn(new ArrayList<>());
            when(roleRepository.getActiveRoles()).thenReturn(List.of(TestDataProvider.getRole()));
            when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
            when(userRepository.getUserByUsername(user.getUsername(), true)).thenReturn(user);

            authenticationSuccess.onAuthenticationSuccess(request, response, getAuth(Constants.ROLE_SUPER_USER));
            return response;
        }
    }

    private static String authCookieHeader(MockHttpServletResponse response) {
        return response.getHeaders(org.springframework.http.HttpHeaders.SET_COOKIE).stream()
                .filter(h -> h.startsWith(Constants.AUTH_COOKIE_NAME + "=")).findFirst().orElseThrow();
    }

    @Test
    void webLogin_rememberMe_issuesPersistentSessionAndKeepsAuthCookiePersistent() {
        when(persistentSessionService.isEnabled()).thenReturn(true);
        when(persistentSessionService.getLifetimeSeconds()).thenReturn(1209600L);
        when(persistentSessionService.issue(any(), any(), any(), any()))
                .thenReturn(new PersistentSessionService.IssuedSession("raw-token", new java.util.Date()));
        org.springframework.http.ResponseCookie remember = org.springframework.http.ResponseCookie
                .from("RememberMe", "raw-token").maxAge(1209600).build();
        when(persistentSessionCookies.issue("raw-token", 1209600L)).thenReturn(remember);

        MockHttpServletResponse response = webLogin("true", null);

        Assertions.assertTrue(authCookieHeader(response).contains("Max-Age=14400"));
        Assertions.assertTrue(response.getHeaders(org.springframework.http.HttpHeaders.SET_COOKIE).stream()
                .anyMatch(h -> h.startsWith("AuthSession=;") && h.contains("Max-Age=0")), "stale marker cleared");
        verify(persistentSessionService).issue(any(), eq(Constants.CLIENT_WEB), any(), any());
        Assertions.assertTrue(response.getHeaders(org.springframework.http.HttpHeaders.SET_COOKIE).stream()
                .anyMatch(h -> h.startsWith("RememberMe=raw-token")));
    }

    @Test
    void webLogin_rememberMeOff_authCookieIsSessionCookieAndNoPersistentSession() {
        when(persistentSessionService.isEnabled()).thenReturn(true);

        MockHttpServletResponse response = webLogin(null, null);

        String authCookie = authCookieHeader(response);
        Assertions.assertFalse(authCookie.contains("Max-Age"), authCookie);
        Assertions.assertFalse(authCookie.contains("Expires"), authCookie);
        verify(persistentSessionService, never()).issue(any(), any(), any(), any());
        Assertions.assertTrue(response.getHeaders(org.springframework.http.HttpHeaders.SET_COOKIE).stream()
                .noneMatch(h -> h.startsWith("RememberMe=")));
        Assertions.assertTrue(response.getHeaders(org.springframework.http.HttpHeaders.SET_COOKIE).stream()
                .anyMatch(h -> h.equals("AuthSession=1")), "session marker lets the filter keep AuthCookie session-only");
    }

    @Test
    void webLogin_featureDisabled_keepsLegacyPersistentAuthCookie() {
        when(persistentSessionService.isEnabled()).thenReturn(false);

        MockHttpServletResponse response = webLogin("true", null);

        Assertions.assertTrue(authCookieHeader(response).contains("Max-Age=14400"));
        verify(persistentSessionService, never()).issue(any(), any(), any(), any());
        Assertions.assertTrue(response.getHeaders(org.springframework.http.HttpHeaders.SET_COOKIE).stream()
                .noneMatch(h -> h.startsWith("AuthSession=")), "no marker when the feature is off");
    }

    @Test
    void refresh_usesRotatedTokenAndRemainingAbsoluteLifetime() {
        when(persistentSessionService.isEnabled()).thenReturn(true);
        java.util.Date expiresAt = new java.util.Date(System.currentTimeMillis() + 3_600_000L);
        PersistentSessionService.RotatedSession rotated =
                new PersistentSessionService.RotatedSession(1L, Constants.CLIENT_WEB, "rotated-token", expiresAt);
        org.mockito.ArgumentCaptor<Long> maxAge = org.mockito.ArgumentCaptor.forClass(Long.class);
        when(persistentSessionCookies.issue(eq("rotated-token"), maxAge.capture()))
                .thenReturn(org.springframework.http.ResponseCookie.from("RememberMe", "rotated-token").build());

        MockHttpServletResponse response = webLogin(null, rotated);

        Assertions.assertTrue(authCookieHeader(response).contains("Max-Age=14400"));
        verify(persistentSessionService, never()).issue(any(), any(), any(), any());
        verify(userRepository, never()).save(any());
        Assertions.assertTrue(maxAge.getValue() > 3_500 && maxAge.getValue() <= 3_600, "absolute expiry not extended");
    }

    // ---- UHIS-3301: resyncDetails on login --------------------------------------------------------

    /** What one login put in the response JSON and in the JWT USER_DATA claim. */
    private record LoginOutput(JsonNode body, UserContextDTO userData) {
    }

    /**
     * Runs one admin-client login with a freshly generated RSA key pair, so the issued JWT can be
     * decrypted and its USER_DATA claim read back.
     */
    private LoginOutput loginAndCapture() throws Exception {
        return loginAndCapture(Constants.ROLE_SHASTIYA_KORMI);
    }

    private LoginOutput loginAndCapture(String userRoleName) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", keyPair.getPublic());
        ReflectionTestUtils.setField(authenticationSuccess, "authTokenLimit", 241L);
        User user = TestDataProvider.getUser();
        user.setRoles(Set.of(new Role(TestConstants.ONE, userRoleName)));
        ListOperations operations = mock(ListOperations.class);
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("spice web", List.of("SUPER_USER", userRoleName));
        applicationRoles.put("mob", List.of("SUPER_USER", userRoleName));
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        roleListRedis.add(applicationRoles);
        when(redisTemplate.opsForList()).thenReturn(operations);
        when(roleRepository.getActiveRoles()).thenReturn(List.of(TestDataProvider.getRole()));
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);
        when(userRepository.getUserByUsername(user.getUsername(), true)).thenReturn(user);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_ADMIN);
        MockHttpServletResponse response = new MockHttpServletResponse();
        try (MockedStatic<SecurityContextHolder> holder = mockStatic(SecurityContextHolder.class)) {
            holder.when(SecurityContextHolder::getContext).thenReturn(getSecurityContext(userRoleName));
            authenticationSuccess.onAuthenticationSuccess(request, response, getAuth(userRoleName));
        }
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode body = objectMapper.readTree(response.getContentAsString());
        String authToken = response.getHeader(Constants.AUTHORIZATION);
        assertNotNull(authToken);
        EncryptedJWT jwt = EncryptedJWT.parse(authToken.substring(Constants.BEARER.length()));
        jwt.decrypt(new RSADecrypter(keyPair.getPrivate()));
        UserContextDTO userData = objectMapper.convertValue(jwt.getJWTClaimsSet().getClaim(Constants.USER_DATA),
                UserContextDTO.class);
        return new LoginOutput(body, userData);
    }

    private static UserResyncRequest resyncRequest(boolean frozen) {
        UserResyncRequest resyncRequest = new UserResyncRequest();
        resyncRequest.setUserId(TestConstants.ONE);
        resyncRequest.setResyncToken("1f0c8a2e-0000-4000-8000-000000000001");
        resyncRequest.setResyncScope("MEMBERS");
        resyncRequest.setFrozen(frozen);
        return resyncRequest;
    }

    @Test
    void loginWithoutActiveResyncRequestHasNoResyncDetails() throws Exception {
        when(userResyncRequestRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(any())).thenReturn(null);

        LoginOutput output = loginAndCapture();

        assertTrue(output.body().path("resyncDetails").isNull() || output.body().path("resyncDetails").isMissingNode());
        assertNull(output.userData().getResyncDetails());
    }

    @Test
    void loginCarriesActiveResyncRequestInBodyAndJwtClaim() throws Exception {
        when(userResyncRequestRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(any())).thenReturn(resyncRequest(true));

        LoginOutput output = loginAndCapture();

        JsonNode details = output.body().path("resyncDetails");
        assertEquals("1f0c8a2e-0000-4000-8000-000000000001", details.path("token").asText());
        assertEquals("MEMBERS", details.path("scope").asText());
        assertTrue(details.path("frozen").asBoolean());
        ResyncDetailsDTO claim = output.userData().getResyncDetails();
        assertNotNull(claim);
        assertEquals("1f0c8a2e-0000-4000-8000-000000000001", claim.getToken());
        assertEquals("MEMBERS", claim.getScope());
        assertTrue(claim.isFrozen());
    }

    @Test
    void frozenRowNeverFreezesNonSkUsers() throws Exception {
        for (String roleName : List.of(Constants.ROLE_NURSE, Constants.ROLE_PROGRAM_ORGANIZER,
                Constants.ROLE_FIELD_ORGANIZER)) {
            when(userResyncRequestRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(any()))
                    .thenReturn(resyncRequest(true));

            LoginOutput output = loginAndCapture(roleName);

            assertFalse(output.body().path("resyncDetails").path("frozen").asBoolean(), roleName);
            assertFalse(output.userData().getResyncDetails().isFrozen(), roleName);
        }
    }

    @Test
    void repeatedLoginsReturnTheSameResyncDetails() throws Exception {
        when(userResyncRequestRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(any())).thenReturn(resyncRequest(false));

        LoginOutput first = loginAndCapture();
        LoginOutput second = loginAndCapture();

        assertEquals(first.body().path("resyncDetails"), second.body().path("resyncDetails"));
        assertEquals(first.userData().getResyncDetails(), second.userData().getResyncDetails());
        assertFalse(second.userData().getResyncDetails().isFrozen());
    }

    /**
     * UHIS-3588 regression: assignUserRoleByClient rebuilds each role via Role's 5-arg
     * (id, name, level, suiteAccessName, appTypes) constructor, which predates the
     * chiefdomScoped/nonCommunity/telecounselor/hierarchyVisibilityScoped flags and silently
     * dropped them - every such role would log in with all four flags false, so every downstream
     * flag-driven check would treat the user as not having that behavior at all regardless of the
     * role's seeded flags. Same gap UHIS-3593 hit for geoScopeLevel in this exact method.
     * Caught live via a real login before this was added. Calls the private method directly (no
     * login/response plumbing needed to exercise it).
     */
    @Test
    void assignUserRoleByClient_preservesNewRoleScopeFlags() {
        //given
        ListOperations operations = mock(ListOperations.class);
        List<Map<String, List<String>>> roleListRedis = new ArrayList<>();
        Map<String, List<String>> applicationRoles = new HashMap<>();
        applicationRoles.put("mob", List.of("SUPER_USER"));
        roleListRedis.add(applicationRoles);
        when(redisTemplate.opsForList()).thenReturn(operations);
        when(operations.range(Constants.ROLE_REDIS_KEY, Constants.ZERO, Constants.ONE)).thenReturn(roleListRedis);

        Role role = new Role(TestConstants.ONE, Constants.ROLE_SUPER_USER, TestConstants.ONE);
        role.setChiefdomScoped(true);
        role.setNonCommunity(true);
        role.setTelecounselor(true);
        role.setHierarchyVisibilityScoped(true);
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setRoles(List.of(role));

        //when
        UserContextDTO result = ReflectionTestUtils.invokeMethod(authenticationSuccess,
                "assignUserRoleByClient", Constants.CLIENT_SPICE_MOBILE, userContextDTO);

        //then
        RoleDTO resultRole = result.getRoles().get(0);
        assertTrue(resultRole.isChiefdomScoped());
        assertTrue(resultRole.isNonCommunity());
        assertTrue(resultRole.isTelecounselor());
        assertTrue(resultRole.isHierarchyVisibilityScoped());
    }

    // ---- UHIS-3956: the web AuthCookie must stay under the browser's 4096-byte limit -------------

    /** The AuthCookie value exactly as onAuthenticationSuccess writes it: Base64 of the bearer token. */
    private String authCookieFor(Map<String, Object> userInfo) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();
        ReflectionTestUtils.setField(authenticationSuccess, "publicRsaKey", keyPair.getPublic());
        ReflectionTestUtils.setField(authenticationSuccess, "authTokenLimit", 241L);
        String token = ReflectionTestUtils.invokeMethod(authenticationSuccess, "authTokenCreation",
                TokenUserDataTest.multiRoleUser(), userInfo);
        return java.util.Base64.getEncoder().encodeToString(token.getBytes());
    }

    @Test
    void authCookieForMultiRoleUserStaysWellUnderBrowserLimit() throws Exception {
        String cookie = authCookieFor(TokenUserData.of(TokenUserDataTest.multiRoleUser()));
        int size = Constants.AUTH_COOKIE_NAME.length() + cookie.length();
        // Browsers drop a cookie over 4096 bytes (name + value); keep headroom for more roles/fields.
        assertTrue(size < 3800, "AuthCookie is " + size + " bytes for a 4-role user");
    }

    @Test
    @SuppressWarnings("unchecked")
    void trimmedTokenIsMuchSmallerThanTheUntrimmedOne() throws Exception {
        Map<String, Object> untrimmed = new ObjectMapper().convertValue(TokenUserDataTest.multiRoleUser(), Map.class);
        int before = authCookieFor(untrimmed).length();
        int after = authCookieFor(TokenUserData.of(TokenUserDataTest.multiRoleUser())).length();
        assertTrue(before - after > 800, "saved only " + (before - after) + " bytes (" + before + " -> " + after + ")");
    }
}
