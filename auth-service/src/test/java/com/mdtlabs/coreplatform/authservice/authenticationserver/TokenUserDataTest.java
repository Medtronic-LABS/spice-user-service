package com.mdtlabs.coreplatform.authservice.authenticationserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;

/**
 * UHIS-3956: the token copy of the user leaves out nulls, the country's UI labels and each role's
 * authority, and keeps everything token readers use (role flags, geoScopeLevel, ids).
 */
class TokenUserDataTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** A user shaped like superuser@test.com on uhis-dev: several roles and the Bangladesh country. */
    static UserContextDTO multiRoleUser() {
        UserContextDTO user = new UserContextDTO();
        user.setId(1L);
        user.setFirstName("Super");
        user.setLastName("User");
        user.setUsername("superuser@test.com");
        user.setEmail("superuser@test.com");
        user.setPhoneNumber("01700000000");
        user.setActive(true);
        user.setCurrentDate(1797247371326L);
        user.setTenantId(2L);
        user.setFhirId("536534");
        user.setCultureId(1L);
        user.setIsTermsAndConditionsAccepted(true);
        user.setOrganizationIds(Set.of(2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L));
        user.setSuiteAccess(Set.of("admin", "cfr", "spice web", "insights"));
        List<Role> roles = new ArrayList<>();
        roles.add(role(1L, "SUPER_USER", 1L, "admin", false, false, false, false, "NONE"));
        roles.add(role(2L, "SUPER_ADMIN", 1L, "admin", false, false, false, false, "NONE"));
        roles.add(role(3L, "REPORT_ADMIN", 2L, "cfr", false, false, false, false, "NONE"));
        roles.add(role(4L, "HO", 2L, "admin", false, false, false, true, "DISTRICT"));
        user.setRoles(roles);
        user.setCountry(bangladesh());
        return user;
    }

    private static Role role(long id, String name, long level, String suite, boolean chiefdom, boolean nonCommunity,
            boolean telecounselor, boolean hierarchy, String geo) {
        Role role = new Role();
        role.setId(id);
        role.setName(name);
        role.setLevel(level);
        role.setSuiteAccessName(suite);
        role.setChiefdomScoped(chiefdom);
        role.setNonCommunity(nonCommunity);
        role.setTelecounselor(telecounselor);
        role.setHierarchyVisibilityScoped(hierarchy);
        role.setGeoScopeLevel(geo);
        return role;
    }

    private static Country bangladesh() {
        Country country = new Country();
        country.setId(1L);
        country.setName("Bangladesh");
        country.setPhoneNumberCode("880");
        country.setRegionCode("BD");
        country.setAppTypes(List.of("COMMUNITY"));
        country.setTenantId(2L);
        Map<String, Object> labels = new LinkedHashMap<>();
        labels.put("chiefdom", Map.of("p", "Upazilas", "s", "Upazila"));
        labels.put("district", Map.of("p", "Districts", "s", "District"));
        labels.put("county", Map.of("p", "Districts", "s", "District"));
        labels.put("subCounty", Map.of("p", "Upazilas", "s", "Upazila"));
        labels.put("region", Map.of("p", "Countries", "s", "Country"));
        labels.put("village", Map.of("p", "Unions", "s", "Union"));
        labels.put("subVillage", Map.of("p", "Villages", "s", "Village"));
        labels.put("healthFacility", Map.of("p", "Health Facilities", "s", "Health Facility"));
        country.setDisplayValues(labels);
        return country;
    }

    @Test
    @SuppressWarnings("unchecked")
    void leavesOutNullsCountryLabelsAndRoleAuthority() throws Exception {
        Map<String, Object> userData = TokenUserData.of(multiRoleUser());

        String json = MAPPER.writeValueAsString(userData);
        assertFalse(json.contains(":null"), "no null values in the token");
        assertFalse(userData.containsKey("authorization"));
        assertFalse(userData.containsKey("cookie"));
        Map<String, Object> country = (Map<String, Object>) userData.get("country");
        assertFalse(country.containsKey("displayValues"));
        assertEquals(1L, ((Number) country.get("id")).longValue());
        assertEquals("Bangladesh", country.get("name"));
        for (Object role : (List<Object>) userData.get("roles")) {
            assertFalse(((Map<String, Object>) role).containsKey("authority"));
        }
    }

    @Test
    void tokenReadersStillGetRolesFlagsGeoScopeAndCountry() {
        // What AuthenticationValidation does with the claim: convert it back to a UserContextDTO.
        UserContextDTO parsed = MAPPER.convertValue(TokenUserData.of(multiRoleUser()), UserContextDTO.class);

        assertEquals("superuser@test.com", parsed.getUsername());
        assertEquals(4, parsed.getRoles().size());
        RoleDTO ho = parsed.getRoles().stream().filter(r -> "HO".equals(r.getName())).findFirst().orElseThrow();
        assertTrue(ho.isHierarchyVisibilityScoped());
        assertFalse(ho.isChiefdomScoped());
        assertEquals("DISTRICT", ho.getGeoScopeLevel());
        assertEquals(2L, ho.getLevel());
        assertEquals("admin", ho.getSuiteAccessName());
        assertEquals(1L, parsed.getCountry().getId());
        assertEquals("BD", parsed.getCountry().getRegionCode());
        assertEquals(10, parsed.getOrganizationIds().size());
        assertEquals(Boolean.TRUE, parsed.getIsTermsAndConditionsAccepted());
    }

    @Test
    @SuppressWarnings("unchecked")
    void keepsAllFourRoleFlagsSoRoleFlagBackfillIsNotNeeded() {
        Map<String, Object> userData = TokenUserData.of(multiRoleUser());
        for (Object role : (List<Object>) userData.get("roles")) {
            Map<String, Object> roleData = (Map<String, Object>) role;
            for (String flag : RoleFlagBackfill.FLAG_FIELDS) {
                assertNotNull(roleData.get(flag), flag + " must stay in the token");
            }
        }
    }

    @Test
    void doesNotChangeTheUserObject() {
        UserContextDTO user = multiRoleUser();
        TokenUserData.of(user);
        // The same object is written as the login response body, which keeps the country labels.
        assertNotNull(user.getCountry().getDisplayValues());
        assertEquals(8, user.getCountry().getDisplayValues().size());
    }
}
