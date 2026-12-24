package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.authservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;

/**
 * UHIS-3588: {@link RoleFlagBackfill} fills role flags only for tokens issued before the flags
 * existed, and never overrides flags a token already carries.
 */
@ExtendWith(MockitoExtension.class)
class RoleFlagBackfillTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Mock
    private RoleRepository roleRepository;

    private RoleFlagBackfill backfill;

    @BeforeEach
    void setUp() {
        backfill = new RoleFlagBackfill(roleRepository);
    }

    private static Role role(long id, String name) {
        Role role = new Role();
        role.setId(id);
        role.setName(name);
        return role;
    }

    private static JsonNode userData(Object... roles) {
        return MAPPER.valueToTree(Map.of("username", "user", "roles", List.of(roles)));
    }

    private static JsonNode firstRole(JsonNode userData) {
        return userData.path("roles").get(0);
    }

    @Test
    void fillMissingFlags_preFlagToken_takesFlagsFromRoleTable() {
        Role he = role(5L, "HE");
        he.setChiefdomScoped(true);
        Role tc = role(9L, "TECHNICAL_TELECOUNSELOR");
        tc.setTelecounselor(true);
        when(roleRepository.getActiveRoles()).thenReturn(List.of(he, tc));
        JsonNode data = userData(Map.of("id", 5, "name", "HE"), Map.of("id", 9, "name", "TECHNICAL_TELECOUNSELOR"));

        backfill.fillMissingFlags(data);

        JsonNode heNode = data.path("roles").get(0);
        assertTrue(heNode.path("chiefdomScoped").asBoolean());
        assertFalse(heNode.path("nonCommunity").asBoolean());
        assertFalse(heNode.path("telecounselor").asBoolean());
        assertFalse(heNode.path("hierarchyVisibilityScoped").asBoolean());
        JsonNode tcNode = data.path("roles").get(1);
        assertTrue(tcNode.path("telecounselor").asBoolean());
        assertFalse(tcNode.path("chiefdomScoped").asBoolean());
        // One role-table read for the whole token, not one per role.
        verify(roleRepository, times(1)).getActiveRoles();
    }

    @Test
    void fillMissingFlags_flagDrivenNotNameDriven() {
        Role newRole = role(42L, "SOME_NEW_ROLE");
        newRole.setNonCommunity(true);
        newRole.setHierarchyVisibilityScoped(true);
        newRole.setTeleSupport(true);
        when(roleRepository.getActiveRoles()).thenReturn(List.of(newRole));
        JsonNode data = userData(Map.of("id", 42, "name", "SOME_NEW_ROLE"));

        backfill.fillMissingFlags(data);

        assertTrue(firstRole(data).path("nonCommunity").asBoolean());
        assertTrue(firstRole(data).path("hierarchyVisibilityScoped").asBoolean());
        assertTrue(firstRole(data).path("teleSupport").asBoolean());
    }

    @Test
    void fillMissingFlags_tokenWithFlags_isLeftAsIsAndDoesNotQuery() {
        JsonNode data = userData(Map.of("id", 5, "name", "HE", "chiefdomScoped", false, "nonCommunity", false,
                "telecounselor", false, "hierarchyVisibilityScoped", false, "teleSupport", false));

        backfill.fillMissingFlags(data);

        assertFalse(firstRole(data).path("chiefdomScoped").asBoolean());
        verify(roleRepository, never()).getActiveRoles();
    }

    @Test
    void fillMissingFlags_unknownRole_flagsDefaultToFalse() {
        when(roleRepository.getActiveRoles()).thenReturn(List.of(role(1L, "OTHER")));
        JsonNode data = userData(Map.of("id", 77, "name", "DELETED_ROLE"));

        backfill.fillMissingFlags(data);

        assertTrue(firstRole(data).has("chiefdomScoped"));
        assertFalse(firstRole(data).path("chiefdomScoped").asBoolean());
        assertFalse(firstRole(data).path("telecounselor").asBoolean());
    }

    @Test
    void fillMissingFlags_noRoles_doesNothing() {
        backfill.fillMissingFlags(MAPPER.valueToTree(Map.of("username", "user")));
        backfill.fillMissingFlags(null);

        verify(roleRepository, never()).getActiveRoles();
    }

    @Test
    void fillMissingFlags_roleTableIsCachedBetweenRequests() {
        Role he = role(5L, "HE");
        he.setChiefdomScoped(true);
        when(roleRepository.getActiveRoles()).thenReturn(List.of(he));

        backfill.fillMissingFlags(userData(Map.of("id", 5, "name", "HE")));
        backfill.fillMissingFlags(userData(Map.of("id", 5, "name", "HE")));
        verify(roleRepository, times(1)).getActiveRoles();

        // Once the cache is older than the TTL it is reloaded.
        ReflectionTestUtils.setField(backfill, "roleCache", new java.util.concurrent.atomic.AtomicReference<>(
                new RoleFlagBackfill.RoleCache(Map.of(), System.currentTimeMillis() - RoleFlagBackfill.CACHE_TTL_MILLIS - 1)));
        backfill.fillMissingFlags(userData(Map.of("id", 5, "name", "HE")));
        verify(roleRepository, times(2)).getActiveRoles();
    }
}
