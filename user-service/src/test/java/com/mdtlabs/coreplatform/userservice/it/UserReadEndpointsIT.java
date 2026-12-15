package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;

/**
 * <p>
 * T-USR-1 / T-USR-3 (read side): every user-service read endpoint that maps {@code User}/{@code Role} entities must
 * return the roles, organizations, villages and report privileges while {@code spring.jpa.open-in-view} is
 * {@code false}.
 * </p>
 */
class UserReadEndpointsIT extends AbstractUserServiceIT {

    private long orgA;
    private long orgB;
    private long village1;
    private long village2;
    private long skId;
    private long poId;
    private long chaId;
    private long skUsername;
    private String skName;
    private String poName;
    private String chaName;
    private long amId;

    @BeforeEach
    void seed() {
        long suffix = System.nanoTime();
        orgA = data.organization("IT Facility A " + suffix, suffix % 100000);
        orgB = data.organization("IT Facility B " + suffix, suffix % 100000 + 1);
        village1 = data.village("IT Village 1 " + suffix);
        village2 = data.village("IT Village 2 " + suffix);
        data.reportPrivileges(UserItData.ROLE_SK, List.of(UserItData.REPORT_PRIVILEGE_A, UserItData.REPORT_PRIVILEGE_B));
        data.reportPrivileges(UserItData.ROLE_AREA_MANAGER, List.of(UserItData.REPORT_PRIVILEGE_A));

        skName = "it.sk." + suffix;
        skId = data.user(skName, orgA, true);
        data.role(skId, UserItData.ROLE_SK);
        data.role(skId, UserItData.ROLE_CHW);
        data.organizations(skId, orgA, orgB);
        data.insightOrganization(skId, orgA);
        data.reportOrganization(skId, orgB);
        data.villages(skId, village1, village2);

        poName = "it.po." + suffix;
        poId = data.user(poName, orgA, true);
        data.role(poId, UserItData.ROLE_PO);
        data.organizations(poId, orgA);
        data.villages(poId, village1);

        chaName = "it.cha." + suffix;
        chaId = data.user(chaName, orgA, true);
        data.role(chaId, UserItData.ROLE_CHA);
        data.organizations(chaId, orgA);
        data.supervisor(skId, chaId, orgA);

        amId = data.user("it.am." + suffix, orgA, true);
        data.role(amId, UserItData.ROLE_AREA_MANAGER);
        data.organizations(amId, orgA);
    }

    private static List<String> names(JsonNode array, String field) {
        List<String> values = new ArrayList<>();
        array.forEach(node -> values.add(node.get(field).asText()));
        return values;
    }

    private static void assertUserResponse(JsonNode user) {
        assertTrue(names(user.get("roles"), "name").contains(Constants.ROLE_SHASTIYA_KORMI), "roles: " + user);
        assertEquals(2, user.get("organizations").size(), "organizations: " + user);
        assertEquals(2, user.get("villages").size(), "villages: " + user);
        assertEquals(1, user.get("insightUserOrganization").size(), "insight organizations: " + user);
        assertEquals(1, user.get("reportUserOrganization").size(), "report organizations: " + user);
    }

    private static void assertReportPrivileges(JsonNode roles) {
        JsonNode skRole = null;
        for (JsonNode role : roles) {
            if (Constants.ROLE_SHASTIYA_KORMI.equals(role.get("name").asText())) {
                skRole = role;
            }
        }
        assertTrue(skRole != null, "SK role missing from " + roles);
        assertEquals(Set.of(UserItData.REPORT_PRIVILEGE_A, UserItData.REPORT_PRIVILEGE_B),
                Set.of(skRole.get("reportPrivileges").get(0).asText(), skRole.get("reportPrivileges").get(1).asText()));
    }

    private SearchRequestDTO tenantRequest() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setTenantId(orgA);
        request.setTenantIds(List.of(orgA));
        return request;
    }

    @Test
    void userProfile() throws Exception {
        asSuperUser(Constants.CLIENT_SPICE_MOBILE);
        com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder.getUserDto().setId(skId);
        JsonNode entity = post("/user/profile", Map.of()).get("entity");
        assertUserResponse(entity);
        assertReportPrivileges(entity.get("roles"));
        assertEquals(Set.of(UserItData.REPORT_PRIVILEGE_A, UserItData.REPORT_PRIVILEGE_B),
                Set.of(entity.get("reportPrivileges").get(0).asText(), entity.get("reportPrivileges").get(1).asText()));
    }

    @Test
    void userDetailsAndUserById() throws Exception {
        JsonNode details = post("/user/details/" + skId, Map.of()).get("entity");
        assertUserResponse(details);
        assertReportPrivileges(details.get("roles"));
        assertEquals(chaId, details.get("supervisor").get("id").asLong());
        assertFalse(details.get("supervisor").get("organizations").isEmpty());

        JsonNode user = post("/user/" + skId, Map.of());
        assertUserResponse(user);
        assertReportPrivileges(user.get("roles"));
    }

    @Test
    void validateUser() throws Exception {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setUsername(skName);
        request.setIgnoreTenantId(-1L);
        JsonNode user = post("/user/validate-user", request).get("entity");
        assertUserResponse(user);

        request.setAppTypes(List.of(Constants.APP_TYPE_COMMUNITY));
        request.setTenantId(-1L);
        assertUserResponse(post("/user/validate-user", request).get("entity"));
    }

    @Test
    void villageIdsAndUserVillages() throws Exception {
        JsonNode ids = post("/user/village-ids/" + skId, Map.of());
        assertEquals(Set.of(village1, village2), Set.of(ids.get(0).asLong(), ids.get(1).asLong()));
        assertEquals(2, ids.size());

        JsonNode user = post("/user/user-villages/" + skId, Map.of());
        assertUserResponse(user);
        assertReportPrivileges(user.get("roles"));
    }

    private static Set<Long> longs(JsonNode array) {
        Set<Long> values = new HashSet<>();
        array.forEach(node -> values.add(node.asLong()));
        return values;
    }

    private Set<Long> userVillageIds(long userId) throws Exception {
        Set<Long> values = new HashSet<>();
        post("/user/user-villages/" + userId, Map.of()).get("villages").forEach(node -> values.add(node.get("id").asLong()));
        return values;
    }

    @Test
    void villageIdsExcludeAssignmentEndedByTrigger() throws Exception {
        long suffix = System.nanoTime();
        long villageA = data.village("IT Village A " + suffix);
        long villageB = data.village("IT Village B " + suffix);
        long villageC = data.village("IT Village C " + suffix);
        long userId = data.user("it.ended.trigger." + suffix, orgA, true);
        data.role(userId, UserItData.ROLE_PO);
        data.organizations(userId, orgA);
        data.villages(userId, villageA, villageB, villageC);

        // the BEFORE DELETE trigger turns this delete into a closed (is_active=false, is_deleted=true) history row
        jdbc.update("delete from user_village where user_id = ? and village_id = ?", userId, villageB);

        JsonNode ids = post("/user/village-ids/" + userId, Map.of());
        assertEquals(Set.of(villageA, villageC), longs(ids), "village ids: " + ids);
        assertEquals(2, ids.size(), "village ids: " + ids);
        assertEquals(longs(ids), userVillageIds(userId));
    }

    @Test
    void villageIdsExcludeExistingEndedHistoryRow() throws Exception {
        long suffix = System.nanoTime();
        long active1 = data.village("IT Village Active 1 " + suffix);
        long ended = data.village("IT Village Ended " + suffix);
        long active2 = data.village("IT Village Active 2 " + suffix);
        long userId = data.user("it.ended.history." + suffix, orgA, true);
        data.role(userId, UserItData.ROLE_PO);
        data.organizations(userId, orgA);
        data.villages(userId, active1, active2);
        data.endedVillage(userId, ended);

        JsonNode ids = post("/user/village-ids/" + userId, Map.of());
        assertEquals(Set.of(active1, active2), longs(ids), "village ids: " + ids);
        assertEquals(2, ids.size(), "village ids: " + ids);
        assertFalse(longs(ids).contains(ended), "ended village returned: " + ids);
    }

    @Test
    void usersByIds() throws Exception {
        JsonNode users = post("/user/by-ids", List.of(skId, poId));
        assertEquals(2, users.size());
        for (JsonNode user : users) {
            assertFalse(user.get("roles").isEmpty(), "roles: " + user);
            assertFalse(user.get("villages").isEmpty(), "villages: " + user);
            assertFalse(user.get("organizations").isEmpty(), "organizations: " + user);
        }
        assertReportPrivileges(users.get(0).get("roles").size() == 2 ? users.get(0).get("roles") : users.get(1).get("roles"));
    }

    @Test
    void shasthyaKormiAndProgramOrganizerByVillagesAndLinkStatus() throws Exception {
        JsonNode sk = post("/user/shasthya-kormi-by-village-ids", List.of(village1, village2));
        assertEquals(1, sk.size());
        assertEquals(2, sk.get(0).get("villages").size());

        // The SK form's Program Organizer field: POs who share a union with the SK.
        JsonNode po = post("/user/program-organizers-by-village-ids", List.of(village1));
        assertEquals(1, po.size());
        JsonNode option = po.get(0);
        assertEquals(poId, option.get("id").asLong());
        assertTrue(option.hasNonNull("firstName"), "firstName missing: " + option);
        // The lean contract: id and name only, no contact details or unions.
        for (String leaked : List.of("phoneNumber", "email", "username", "gender", "villages")) {
            assertFalse(option.has(leaked), leaked + " leaked: " + option);
        }

        // The PO form's Shasthya Kormi picker: which SKs are available in its unions.
        JsonNode candidates = post("/user/shasthya-kormi/link-status", List.of(village1, village2));
        assertEquals(1, candidates.size());
        JsonNode candidate = candidates.get(0);
        assertEquals(skId, candidate.get("id").asLong());
        // isLinked, not "linked": Jackson strips the is-prefix unless @JsonProperty says otherwise,
        // and this assertion is what catches that regression.
        assertTrue(candidate.has("isLinked"), "isLinked missing: " + candidate);
        assertFalse(candidate.get("isLinked").asBoolean(), "unexpected mapping: " + candidate);
        // Present and null rather than omitted - no @JsonInclude(NON_NULL) on the DTO.
        assertTrue(candidate.has("linkedPoId"), "linkedPoId omitted: " + candidate);
        assertTrue(candidate.get("linkedPoId").isNull(), "linkedPoId: " + candidate);
        // The lean contract: no villages, no username.
        assertFalse(candidate.has("villages"), "villages leaked: " + candidate);
        assertFalse(candidate.has("username"), "username leaked: " + candidate);
    }

    @Test
    void usersByRoleName() throws Exception {
        JsonNode users = postRaw("/user/get-by-rolename", Constants.ROLE_SHASTIYA_KORMI);
        JsonNode sk = null;
        for (JsonNode user : users) {
            if (user.get("id").asLong() == skId) {
                sk = user;
            }
        }
        assertTrue(sk != null, "SK user missing from " + users);
        assertUserResponse(sk);
        assertReportPrivileges(sk.get("roles"));
    }

    @Test
    void usersByTenantsAndMobileUsers() throws Exception {
        JsonNode users = post("/user/get-by-tenants", tenantRequest());
        JsonNode sk = findById(users, skId);
        assertEquals(2, sk.get("roles").size());
        assertEquals(2, sk.get("organizations").size());
        assertEquals(1, sk.get("insightUserOrganization").size());
        assertEquals(1, sk.get("reportUserOrganization").size());
        assertReportPrivileges(sk.get("roles"));

        asSuperUser(Constants.CLIENT_SPICE_MOBILE);
        JsonNode mobile = post("/user/mobile-users", Map.of());
        JsonNode mobileSk = findById(mobile.get("entityList"), skId);
        assertEquals(2, mobileSk.get("organizations").size());
        assertEquals(1, mobileSk.get("reportUserOrganization").size());
        assertReportPrivileges(mobileSk.get("roles"));
    }

    @Test
    void peerSupervisors() throws Exception {
        JsonNode byTenant = post("/user/tenant-peer-supervisors", tenantRequest());
        JsonNode cha = findById(byTenant, chaId);
        assertFalse(cha.get("roles").isEmpty());
        assertFalse(cha.get("organizations").isEmpty());

        JsonNode peer = post("/user/peer-supervisors", tenantRequest()).get("entity");
        assertFalse(findById(peer, chaId).get("roles").isEmpty());

        JsonNode supervisor = post("/user/peer-supervisor/" + skId, Map.of());
        assertEquals(chaId, supervisor.get("id").asLong());
        assertFalse(supervisor.get("roles").isEmpty());
        assertFalse(supervisor.get("organizations").isEmpty());
    }

    @Test
    void rolesList() throws Exception {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setCountryId(UserItData.COUNTRY_ID);
        JsonNode groups = post("/user/roles-list", request).get("entity");
        JsonNode spice = groups.get("SPICE");
        assertFalse(spice.isEmpty());
        JsonNode sk = null;
        for (JsonNode role : spice) {
            if (Constants.ROLE_SHASTIYA_KORMI.equals(role.get("name").asText())) {
                sk = role;
            }
        }
        assertTrue(sk != null, "SK role missing from " + spice);
        assertEquals("Shastiya Kormi", sk.get("displayName").asText());
        assertEquals(2, sk.get("reportPrivileges").size());
    }

    @Test
    void lockedUsersForHealthFacilityAdmin() throws Exception {
        long locked = data.user("it.locked." + System.nanoTime(), orgA, true);
        jdbc.update("update \"user\" set is_blocked = true where id = ?", locked);
        data.organizations(locked, orgA);
        data.role(locked, UserItData.ROLE_CHA);
        asSuperUser(Constants.CLIENT_WEB);
        com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder.getUserDto().setId(amId);
        SearchRequestDTO request = new SearchRequestDTO();
        request.setRoleType(Constants.ROLE_HEALTH_FACILITY_ADMIN);
        request.setSearchTerm("it.");
        request.setTenantId(orgA);
        JsonNode users = post("/user/locked-users", request);
        assertEquals(locked, findById(users.get("entityList"), locked).get("id").asLong());
    }

    private static JsonNode findById(JsonNode array, long id) {
        for (JsonNode node : array) {
            if (node.get("id").asLong() == id) {
                return node;
            }
        }
        throw new AssertionError("user " + id + " not in " + array);
    }
}
