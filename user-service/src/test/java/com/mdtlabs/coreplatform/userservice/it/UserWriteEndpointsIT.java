package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.JsonNode;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;

/**
 * <p>
 * T-USR-2 / T-USR-3 (write side): the user-service write flows that touch {@code User.organizations}, {@code roles} and
 * the insight/report organizations must complete, persist their change and return a serialisable response while
 * {@code spring.jpa.open-in-view} is {@code false}. The database is asserted after each call.
 * </p>
 */
class UserWriteEndpointsIT extends AbstractUserServiceIT {

    private static final long ROLE_CHP = 7L;

    private long orgA;
    private long orgB;
    private long hfA;
    private long village1;
    private long village2;

    @BeforeEach
    void seed() {
        long suffix = System.nanoTime();
        hfA = suffix % 1000000;
        orgA = data.organization("IT Facility A " + suffix, hfA);
        orgB = data.organization("IT Facility B " + suffix, hfA + 1);
        village1 = data.village("IT Village 1 " + suffix);
        village2 = data.village("IT Village 2 " + suffix);
        data.reportPrivileges(UserItData.ROLE_SK, List.of(UserItData.REPORT_PRIVILEGE_A, UserItData.REPORT_PRIVILEGE_B));
        UserRequestDTO fhirUser = new UserRequestDTO();
        fhirUser.setFhirId("it-user-fhir");
        when(fhirServiceApiInterface.createUser(any(), any(), any(), any())).thenReturn(fhirUser);
        when(fhirServiceApiInterface.updateUser(any(), any(), any(), any())).thenReturn(fhirUser);
    }

    private long newUser(long tenantId, boolean active, long... roleIds) {
        long id = data.user("it.user." + System.nanoTime(), tenantId, active);
        for (long roleId : roleIds) {
            data.role(id, roleId);
        }
        return id;
    }

    private Set<Long> organizationsOf(long userId) {
        return new HashSet<>(jdbc.queryForList("select organization_id from user_organization where user_id = ?", Long.class, userId));
    }

    private Set<Long> villagesOf(long userId) {
        return new HashSet<>(jdbc.queryForList(
                "select village_id from user_village where user_id = ? and is_active = true and is_deleted = false", Long.class, userId));
    }

    private boolean isActive(long userId) {
        return jdbc.queryForObject("select is_active from \"user\" where id = ?", Boolean.class, userId);
    }

    private boolean isDeleted(long userId) {
        return jdbc.queryForObject("select is_deleted from \"user\" where id = ?", Boolean.class, userId);
    }

    private static void assertSkRoleWithPrivileges(JsonNode roles) {
        assertEquals(1, roles.size(), "roles: " + roles);
        assertEquals(Constants.ROLE_SHASTIYA_KORMI, roles.get(0).get("name").asText());
        assertEquals(Set.of(UserItData.REPORT_PRIVILEGE_A, UserItData.REPORT_PRIVILEGE_B),
                Set.of(roles.get(0).get("reportPrivileges").get(0).asText(), roles.get(0).get("reportPrivileges").get(1).asText()));
    }

    @Test
    void adminUsersCommunityBranch() throws Exception {
        long skId = newUser(orgA, true, UserItData.ROLE_SK);
        data.organizations(skId, orgA);
        SearchRequestDTO request = new SearchRequestDTO();
        request.setCountryId(UserItData.COUNTRY_ID);
        request.setTenantIds(List.of(orgA));
        request.setAppTypes(List.of(Constants.APP_TYPE_COMMUNITY));
        request.setSearchTerm("");
        request.setSkip(0);
        request.setLimit(10);
        JsonNode users = post("/user/admin-users", request).get("entityList");
        JsonNode sk = null;
        for (JsonNode user : users) {
            if (user.get("id").asLong() == skId) {
                sk = user;
            }
        }
        assertTrue(sk != null, "user missing from " + users);
        assertSkRoleWithPrivileges(sk.get("roles"));
        assertEquals(1, sk.get("organizations").size());
    }

    @Test
    void adminUsersDefaultBranch() throws Exception {
        long skId = newUser(orgA, true, UserItData.ROLE_SK);
        data.organizations(skId, orgA);
        SearchRequestDTO request = new SearchRequestDTO();
        request.setCountryId(UserItData.COUNTRY_ID);
        request.setTenantId(orgA);
        request.setSearchTerm("");
        request.setIsFacilityUsersOnly(false);
        request.setIsSiteUsers(true);
        request.setSkip(0);
        request.setLimit(10);
        JsonNode users = post("/user/admin-users", request).get("entityList");
        JsonNode sk = null;
        for (JsonNode user : users) {
            if (user.get("id").asLong() == skId) {
                sk = user;
            }
        }
        assertTrue(sk != null, "user missing from " + users);
        assertSkRoleWithPrivileges(sk.get("roles"));
    }

    @Test
    void activateUser() throws Exception {
        long skId = newUser(orgA, false, UserItData.ROLE_SK);
        data.organizations(skId, orgA);
        data.villages(skId, village2);
        UserRequestDTO request = new UserRequestDTO();
        request.setId(skId);
        request.setVillageIds(List.of(village1));
        request.setTenantId(orgA);
        request.setHealthFacilityId(hfA);
        JsonNode response = post("/user/activate-user", request);
        assertSkRoleWithPrivileges(response.get("roles"));
        assertTrue(isActive(skId));
        assertEquals(Set.of(village1), villagesOf(skId));
    }

    @Test
    void removeUserFromOrganization() throws Exception {
        long skId = newUser(orgA, true, UserItData.ROLE_SK);
        data.organizations(skId, orgA, orgB);
        data.villages(skId, village1);
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(skId);
        request.setTenantIds(List.of(orgA));
        request.setHealthFacilityLinkedVillages(List.of());
        JsonNode response = post("/organization/remove-user", request);
        assertSkRoleWithPrivileges(response.get("roles"));
        assertEquals(Set.of(orgB), organizationsOf(skId));
        assertEquals(orgB, jdbc.queryForObject("select tenant_id from \"user\" where id = ?", Long.class, skId));
        assertFalse(isDeleted(skId));
    }

    @Test
    void deactivateUserInOrganization() throws Exception {
        long skId = newUser(orgA, true, UserItData.ROLE_SK);
        data.organizations(skId, orgA, orgB);
        data.villages(skId, village1);
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(skId);
        request.setTenantIds(List.of(orgA));
        request.setHealthFacilityId(hfA);
        JsonNode response = post("/organization/deactivate-user", request);
        assertSkRoleWithPrivileges(response.get("roles"));
        assertFalse(isActive(skId));
        assertTrue(villagesOf(skId).isEmpty());
    }

    @Test
    void deactivateChwFromOneOfTwoFacilities() throws Exception {
        long chwId = newUser(orgA, true, UserItData.ROLE_CHW);
        data.organizations(chwId, orgA, orgB);
        data.villages(chwId, village1);
        HealthFacility healthFacility = new HealthFacility();
        healthFacility.setLinkedVillages(new ArrayList<>());
        when(adminServiceApiInterface.getHealthFacilityById(any(), any(), anyLong())).thenReturn(healthFacility);
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(chwId);
        request.setTenantIds(List.of(orgA));
        request.setHealthFacilityId(hfA);
        post("/organization/deactivate-user", request);
        assertEquals(Set.of(orgB), organizationsOf(chwId));
        assertEquals(1L, data.count("select count(*) from deactivated_healthfacility_users where health_facility_id = ?", hfA));
    }

    @Test
    void removeUserWithoutOrganizations() throws Exception {
        long userId = newUser(orgA, true, UserItData.ROLE_REPORT_ADMIN);
        jdbc.update("update \"user\" set fhir_id = 'it-fhir' where id = ?", userId);
        data.insightOrganization(userId, orgA);
        data.reportOrganization(userId, orgB);
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(userId);
        JsonNode response = post("/organization/remove-user", request);
        assertEquals(1, response.get("roles").size());
        assertTrue(isDeleted(userId));
        assertEquals(0L, data.count("select count(*) from insight_user_organization where user_id = ?", userId));
        assertEquals(0L, data.count("select count(*) from report_user_organization where user_id = ?", userId));
        verify(fhirServiceApiInterface).deleteUser(any(), any(), any(), anyString());
    }

    @Test
    void deactivateUserWithoutOrganizations() throws Exception {
        long userId = newUser(orgA, true, UserItData.ROLE_REPORT_ADMIN);
        data.insightOrganization(userId, orgA);
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(userId);
        JsonNode response = post("/organization/deactivate-user", request);
        assertEquals(1, response.get("roles").size());
        assertFalse(isActive(userId));
        assertEquals(1L, data.count("select count(*) from insight_user_organization where user_id = ?", userId));
    }

    @Test
    void reassignChw() throws Exception {
        long chw = newUser(orgA, true, UserItData.ROLE_CHW);
        data.organizations(chw, orgA, orgB);
        long newSupervisor = newUser(orgA, true, UserItData.ROLE_CHA);
        data.organizations(newSupervisor, orgA);
        long oldSupervisor = newUser(orgA, true, UserItData.ROLE_CHA);
        data.organizations(oldSupervisor, orgA);
        data.supervisor(chw, oldSupervisor, orgA);
        UserRequestDTO request = new UserRequestDTO();
        request.setDeactivateUserId(oldSupervisor);
        request.setReassignUserList(List.of(Map.of(Constants.CHW_ID, chw, Constants.PEER_SUPERVISOR_ID, newSupervisor)));
        post("/user/reassign-chw", request);
        assertEquals(Set.of(orgA, orgB), organizationsOf(newSupervisor));
        assertFalse(isActive(oldSupervisor));
        assertEquals(newSupervisor, jdbc.queryForObject(
                "select supervisor_id from user_supervisor where user_id = ? and is_active = true and is_deleted = false", Long.class, chw));
    }

    @Test
    void activateHealthFacilityUser() throws Exception {
        long skId = newUser(orgB, false, UserItData.ROLE_SK);
        data.organizations(skId, orgB);
        jdbc.update("insert into deactivated_healthfacility_users (health_facility_id, users, report_users, insight_users, "
                + "created_by, updated_by) values (?, ?::int8[], '{}', '{}', 1, 1)", hfA, "{" + skId + "}");
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(hfA);
        request.setTenantId(orgA);
        post("/user/activate-healthfacility-user", request);
        assertTrue(isActive(skId));
        assertEquals(Set.of(orgA, orgB), organizationsOf(skId));
        assertEquals(0, jdbc.queryForObject("select coalesce(cardinality(users), 0) from deactivated_healthfacility_users "
                + "where health_facility_id = ?", Integer.class, hfA));
    }

    @Test
    void deleteHealthFacilityUsers() throws Exception {
        long onlyHere = newUser(orgA, true, UserItData.ROLE_SK);
        jdbc.update("update \"user\" set fhir_id = 'it-fhir-only' where id = ?", onlyHere);
        data.organizations(onlyHere, orgA);
        long inBoth = newUser(orgA, true, UserItData.ROLE_SK);
        data.organizations(inBoth, orgA, orgB);
        when(adminServiceApiInterface.deleteHealthFacility(any(), any(), any(), any())).thenReturn(ResponseEntity.ok("it-hf-fhir"));
        SearchRequestDTO request = new SearchRequestDTO();
        request.setId(hfA);
        request.setTenantId(orgA);
        post("/organization/delete-healthfacility", request);
        assertTrue(isDeleted(onlyHere));
        assertFalse(isActive(onlyHere));
        assertEquals(Set.of(orgB), organizationsOf(inBoth));
        assertEquals(orgB, jdbc.queryForObject("select tenant_id from \"user\" where id = ?", Long.class, inBoth));
        verify(fhirServiceApiInterface).deleteUsers(any(), any(), any(), anyList());
    }

    @Test
    void updateHealthFacilityLinkedSupervisors() throws Exception {
        long linked = newUser(orgB, true, UserItData.ROLE_CHA);
        data.organizations(linked, orgB);
        long unlinkedInTwo = newUser(orgA, true, UserItData.ROLE_CHA);
        data.organizations(unlinkedInTwo, orgA, orgB);
        long unlinkedOnlyHere = newUser(orgA, true, UserItData.ROLE_CHA);
        data.organizations(unlinkedOnlyHere, orgA);
        HealthFacilityRequestDTO request = new HealthFacilityRequestDTO();
        request.setTenantId(orgA);
        request.setLinkedSupervisorIds(List.of(linked));
        post("/organization/update-healthfacility", request);
        assertEquals(Set.of(orgA, orgB), organizationsOf(linked));
        assertEquals(Set.of(orgB), organizationsOf(unlinkedInTwo));
        assertTrue(organizationsOf(unlinkedOnlyHere).isEmpty());
        assertTrue(isDeleted(unlinkedOnlyHere));
    }

    @Test
    void createHealthFacilityWithExistingUserAndLinkedSupervisor() throws Exception {
        long existing = newUser(orgB, true, UserItData.ROLE_SK);
        data.organizations(existing, orgB);
        long linked = newUser(orgB, true, UserItData.ROLE_CHA);
        data.organizations(linked, orgB);
        HealthFacilityRequestDTO fhirResponse = new HealthFacilityRequestDTO();
        fhirResponse.setFhirId("it-org-fhir");
        when(fhirServiceApiInterface.createOrganization(any(), any(), any(), any())).thenReturn(fhirResponse);
        HealthFacility created = new HealthFacility();
        created.setId(hfA + 100);
        when(adminServiceApiInterface.createHealthFacility(any(), any(), any(), any())).thenReturn(ResponseEntity.ok(created));
        String name = "IT New Facility " + System.nanoTime();
        UserRequestDTO existingRequest = new UserRequestDTO();
        existingRequest.setId(existing);
        existingRequest.setRoleIds(List.of(UserItData.ROLE_SK));
        existingRequest.setUsername(jdbc.queryForObject("select username from \"user\" where id = ?", String.class, existing));
        Map<String, Object> request = Map.of(
                "name", name,
                "parentTenantId", orgB,
                "linkedSupervisorIds", List.of(linked),
                "users", List.of(objectMapper.convertValue(existingRequest, Map.class)));
        post("/organization/create-healthfacility", request);
        long newOrg = jdbc.queryForObject("select id from organization where name = ?", Long.class, name);
        assertEquals(Set.of(orgB, newOrg), organizationsOf(existing));
        assertEquals(Set.of(orgB, newOrg), organizationsOf(linked));
        assertEquals(created.getId(), jdbc.queryForObject("select form_data_id from organization where id = ?", Long.class, newOrg));
    }

    @Test
    void updateUserReturnsRolesWithPrivileges() throws Exception {
        long skId = newUser(orgA, true, UserItData.ROLE_SK);
        data.organizations(skId, orgA);
        data.villages(skId, village1);
        UserRequestDTO request = new UserRequestDTO();
        request.setId(skId);
        request.setRoleIds(List.of(UserItData.ROLE_SK));
        request.setTenantId(orgA);
        request.setFirstName("Updated");
        request.setVillageIds(List.of(village1, village2));
        JsonNode response = post("/organization/update-user", request);
        assertSkRoleWithPrivileges(response.get("roles"));
        assertEquals(2, response.get("villages").size());
        assertEquals("Updated", jdbc.queryForObject("select first_name from \"user\" where id = ?", String.class, skId));
        assertEquals(Set.of(village1, village2), villagesOf(skId));
    }

    @Test
    void addUserReturnsRolesWithPrivileges() throws Exception {
        UserRequestDTO request = new UserRequestDTO();
        String username = "it.new." + System.nanoTime();
        request.setUsername(username);
        request.setFirstName("New");
        request.setLastName("User");
        request.setPhoneNumber(String.valueOf(System.nanoTime() % 1000000000L + 1000000000L));
        request.setCountryCode("880");
        request.setRoleIds(List.of(UserItData.ROLE_SK));
        request.setTenantId(orgA);
        request.setVillageIds(List.of(village1));
        JsonNode response = post("/organization/add-user", request);
        assertSkRoleWithPrivileges(response.get("roles"));
        long id = jdbc.queryForObject("select id from \"user\" where username = ?", Long.class, username);
        assertEquals(Set.of(orgA), organizationsOf(id));
        assertEquals(Set.of(village1), villagesOf(id));
    }
}
