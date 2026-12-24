package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.crypto.RSAEncrypter;
import com.nimbusds.jwt.EncryptedJWT;
import com.nimbusds.jwt.JWTClaimsSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.authservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.security.InternalAssertionService;

/**
 * UHIS-3588: validates real encrypted login tokens. Review P1-1 / P3-2: the role flags that reach
 * downstream services, for a token issued before the flags existed and for one issued after.
 * Review P2-2: tokens from a newer build with fields this build doesn't know still parse.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthenticationValidationRoleFlagsTest {

    private static KeyPair keyPair;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ListOperations<String, String> listOperations;

    @Mock
    private InternalAssertionService internalAssertionService;

    @Mock
    private RoleRepository roleRepository;

    private AuthenticationValidation authenticationValidation;

    @BeforeAll
    static void generateKeys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keyPair = generator.generateKeyPair();
    }

    @BeforeEach
    void setUp() {
        authenticationValidation = new AuthenticationValidation(redisTemplate, null, internalAssertionService,
                new RoleFlagBackfill(roleRepository));
        ReflectionTestUtils.setField(authenticationValidation, "privateRsaKey", keyPair.getPrivate());
        ReflectionTestUtils.setField(authenticationValidation, "authTokenLimit", 60L);
        when(redisTemplate.opsForList()).thenReturn(listOperations);
        when(listOperations.range(anyString(), anyLong(), anyLong())).thenReturn(List.of("session"));
        when(internalAssertionService.mint(any())).thenReturn("assertion");

        Role he = new Role();
        he.setId(5L);
        he.setName("HE");
        he.setChiefdomScoped(true);
        Role tc = new Role();
        tc.setId(9L);
        tc.setName("NON_TECHNICAL_TELECOUNSELOR");
        tc.setTelecounselor(true);
        when(roleRepository.getActiveRoles()).thenReturn(List.of(he, tc));
    }

    private static String token(Map<String, Object> role) throws Exception {
        return token(role, Map.of());
    }

    private static String token(Map<String, Object> role, Map<String, Object> extraUserData) throws Exception {
        Map<String, Object> userData = new HashMap<>(extraUserData);
        userData.put("id", 100);
        userData.put("username", "he.user");
        userData.put("roles", List.of(role));
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .claim(Constants.USER_DATA, userData)
                .claim(Constants.TENANT_IDS_CLAIM, List.of(1L))
                .build();
        EncryptedJWT jwt = new EncryptedJWT(new JWEHeader(JWEAlgorithm.RSA_OAEP_256, EncryptionMethod.A128GCM), claims);
        jwt.encrypt(new RSAEncrypter((RSAPublicKey) keyPair.getPublic()));
        return jwt.serialize();
    }

    private RoleDTO onlyRole(ContextsDTO contexts) {
        return contexts.getUserDetail().getRoles().get(0);
    }

    @Test
    void preFlagToken_heGetsChiefdomScopeFromRoleTable() throws Exception {
        String token = token(Map.of("id", 5, "name", "HE"));

        ContextsDTO contexts = authenticationValidation.validateAspect(Constants.BEARER + token, Constants.CLIENT_WEB, null);

        RoleDTO role = onlyRole(contexts);
        assertTrue(role.isChiefdomScoped());
        assertFalse(role.isTelecounselor());
        assertFalse(role.isNonCommunity());
        assertFalse(role.isHierarchyVisibilityScoped());
        // The session is still extended as before.
        verify(redisTemplate).expire(Constants.SPICE + Constants.COLON + Constants.LOGIN + Constants.COLON
                + "he.user" + Constants.COLON + token, 60L, TimeUnit.MINUTES);
        // The internal assertion is minted from the filled-in user, so downstream hops see the flags too.
        verify(internalAssertionService).mint(org.mockito.ArgumentMatchers.argThat(
                user -> user.getRoles().get(0).isChiefdomScoped()));
    }

    @Test
    void preFlagToken_telecounselorGetsFlagFromRoleTable() throws Exception {
        String token = token(Map.of("id", 9, "name", "NON_TECHNICAL_TELECOUNSELOR"));

        ContextsDTO contexts = authenticationValidation.validateAspect(Constants.BEARER + token, Constants.CLIENT_WEB, null);

        assertTrue(onlyRole(contexts).isTelecounselor());
        assertFalse(onlyRole(contexts).isChiefdomScoped());
    }

    @Test
    void tokenWithFlags_usesTokenValuesWithoutQueryingRoleTable() throws Exception {
        String token = token(Map.of("id", 5, "name", "HE", "chiefdomScoped", true, "nonCommunity", false,
                "telecounselor", false, "hierarchyVisibilityScoped", false, "teleSupport", false));

        ContextsDTO contexts = authenticationValidation.validateAspect(Constants.BEARER + token, Constants.CLIENT_WEB, null);

        assertTrue(onlyRole(contexts).isChiefdomScoped());
        verify(roleRepository, never()).getActiveRoles();
    }

    // UHIS-3588 (review P2-2): a token from a newer build can carry fields this build doesn't know.
    // Both token readers in auth-service must ignore them instead of failing.

    @Test
    void validateAspect_ignoresFieldsAddedByANewerBuild() throws Exception {
        String token = token(Map.of("id", 5, "name", "HE", "chiefdomScoped", true, "nonCommunity", false,
                "telecounselor", false, "hierarchyVisibilityScoped", false, "teleSupport", false, "someFutureRoleFlag", true),
                Map.of("someFutureField", "x"));

        ContextsDTO contexts = authenticationValidation.validateAspect(Constants.BEARER + token, Constants.CLIENT_WEB, null);

        assertTrue(onlyRole(contexts).isChiefdomScoped());
        org.junit.jupiter.api.Assertions.assertEquals("he.user", contexts.getUserDetail().getUsername());
    }

    @Test
    void logoutGetUserDetails_ignoresFieldsAddedByANewerBuild() throws Exception {
        String token = token(Map.of("id", 5, "name", "HE", "someFutureRoleFlag", true), Map.of("someFutureField", "x"));
        LogoutSuccess logoutSuccess = new LogoutSuccess();
        ReflectionTestUtils.setField(logoutSuccess, "privateRsaKey", keyPair.getPrivate());

        com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO user =
                ReflectionTestUtils.invokeMethod(logoutSuccess, "getUserDetails", token);

        org.junit.jupiter.api.Assertions.assertEquals("he.user", user.getUsername());
        org.junit.jupiter.api.Assertions.assertEquals("HE", user.getRoles().get(0).getName());
    }
}
