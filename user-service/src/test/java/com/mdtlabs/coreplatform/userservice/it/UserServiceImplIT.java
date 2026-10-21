package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.mdtlabs.coreplatform.commonservice.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.commonservice.common.exception.PartiallyCompletedException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.userservice.model.KormiWithShebikasRequestDTO;

/**
 * <p>
 * Regression for the new-user path of {@code POST /organization/create-healthfacility} with
 * {@code spring.jpa.open-in-view=false} (see {@link AbstractUserServiceIT}). {@code createHealthFacility} is not
 * transactional, so the {@code Organization} and the {@code Role}s it puts on a new {@code User} are detached by the time
 * {@code UserServiceImpl.createUsers} persists the user, and {@code User.organizations} / {@code User.roles} cascade
 * {@code PERSIST}. Before the fix every request with a new user failed with
 * {@code PersistentObjectException: detached entity passed to persist}. Each test asserts the database rows and the
 * calls to the (mocked) FHIR and admin services, not just the HTTP status.
 * </p>
 */
class UserServiceImplIT extends AbstractUserServiceIT {

    private static final String CREATE_HEALTH_FACILITY = "/organization/create-healthfacility";

    private static final String FHIR_ID_PREFIX = "it-fhir-";

    private static final long HEALTH_FACILITY_ID_OFFSET = 100L;

    private static final long PHONE_BASE = 8800000000L;

    private static final long PHONE_RANGE = 100000000L;

    private long parentOrg;

    private long healthFacilityId;

    @BeforeEach
    void seed() {
        long suffix = System.nanoTime();
        healthFacilityId = suffix % 1000000 + HEALTH_FACILITY_ID_OFFSET;
        parentOrg = data.organization("IT Parent " + suffix, healthFacilityId - HEALTH_FACILITY_ID_OFFSET);
        data.reportPrivileges(UserItData.ROLE_SK, List.of(UserItData.REPORT_PRIVILEGE_A, UserItData.REPORT_PRIVILEGE_B));
        // the FHIR stand-in echoes the request and gives every user a FHIR id, like fhir-mapper does
        when(fhirServiceApiInterface.createOrganization(any(), any(), any(), any())).thenAnswer(invocation -> {
            HealthFacilityRequestDTO fhirRequest = invocation.getArgument(3);
            fhirRequest.setFhirId("it-org-fhir");
            if (fhirRequest.getUsers() != null) {
                fhirRequest.getUsers().forEach(user -> user.setFhirId(FHIR_ID_PREFIX + user.getUsername()));
            }
            return fhirRequest;
        });
        HealthFacility created = new HealthFacility();
        created.setId(healthFacilityId);
        when(adminServiceApiInterface.createHealthFacility(any(), any(), any(), any())).thenReturn(ResponseEntity.ok(created));
    }

    private Map<String, Object> newUserRequest(String tag, long roleId) {
        long unique = System.nanoTime();
        Map<String, Object> user = new HashMap<>();
        user.put("username", "it.new." + tag + "." + unique);
        user.put("firstName", "It");
        user.put("lastName", tag);
        user.put("gender", "Male");
        user.put("phoneNumber", String.valueOf(PHONE_BASE + unique % PHONE_RANGE));
        user.put("countryCode", "880");
        user.put("email", "it.new." + tag + "." + unique + "@example.com");
        user.put("roleIds", List.of(roleId));
        return user;
    }

    private Map<String, Object> existingUserRequest(long userId, long roleId) {
        Map<String, Object> user = new HashMap<>();
        user.put("id", userId);
        user.put("username", jdbc.queryForObject("select username from \"user\" where id = ?", String.class, userId));
        user.put("roleIds", List.of(roleId));
        return user;
    }

    private Map<String, Object> facilityRequest(String name, List<Map<String, Object>> users) {
        Map<String, Object> request = new HashMap<>();
        request.put("name", name);
        request.put("parentTenantId", parentOrg);
        if (users != null) {
            request.put("users", users);
        }
        return request;
    }

    private String facilityName() {
        return "IT New Facility " + System.nanoTime();
    }

    private long organizationId(String name) {
        return jdbc.queryForObject("select id from organization where name = ?", Long.class, name);
    }

    private long userId(Map<String, Object> userRequest) {
        return jdbc.queryForObject("select id from \"user\" where username = ?", Long.class, userRequest.get("username"));
    }

    private Set<Long> rolesOf(long userId) {
        return new HashSet<>(jdbc.queryForList("select role_id from user_role where user_id = ?", Long.class, userId));
    }

    private Set<Long> organizationsOf(long userId) {
        return new HashSet<>(jdbc.queryForList("select organization_id from user_organization where user_id = ?", Long.class, userId));
    }

    private long newUser(long tenantId, long roleId) {
        long id = data.user("it.user." + System.nanoTime(), tenantId, true);
        data.role(id, roleId);
        data.organizations(id, tenantId);
        return id;
    }

    private void assertNewUserPersisted(Map<String, Object> userRequest, long newOrg, long roleId) {
        long id = userId(userRequest);
        assertEquals(Set.of(roleId), rolesOf(id));
        assertEquals(Set.of(newOrg), organizationsOf(id));
        assertEquals(newOrg, jdbc.queryForObject("select tenant_id from \"user\" where id = ?", Long.class, id));
        assertEquals(FHIR_ID_PREFIX + userRequest.get("username"),
                jdbc.queryForObject("select fhir_id from \"user\" where id = ?", String.class, id));
    }

    private void assertFacilityCreatedOnce(String name) {
        assertEquals(healthFacilityId, jdbc.queryForObject("select form_data_id from organization where name = ?", Long.class, name));
        verify(fhirServiceApiInterface, times(1)).createOrganization(any(), any(), any(), any());
        verify(adminServiceApiInterface, times(1)).createHealthFacility(any(), any(), any(), any());
    }

    private MvcResult send(Object body) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(CREATE_HEALTH_FACILITY)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body))).andReturn();
    }

    @Test
    void createHealthFacilityWithoutUsers() throws Exception {
        String name = facilityName();
        post(CREATE_HEALTH_FACILITY, facilityRequest(name, null));
        assertFacilityCreatedOnce(name);
        assertEquals(0L, data.count("select count(*) from user_organization where organization_id = ?", organizationId(name)));
    }

    @Test
    void createHealthFacilityWithNewSkUser() throws Exception {
        String name = facilityName();
        Map<String, Object> sk = newUserRequest("sk", UserItData.ROLE_SK);
        post(CREATE_HEALTH_FACILITY, facilityRequest(name, List.of(sk)));
        long newOrg = organizationId(name);
        assertFacilityCreatedOnce(name);
        assertNewUserPersisted(sk, newOrg, UserItData.ROLE_SK);
        assertEquals(1L, data.count("select count(*) from user_organization where organization_id = ?", newOrg));
    }

    @Test
    void createHealthFacilityWithNewNonSkUser() throws Exception {
        String name = facilityName();
        Map<String, Object> po = newUserRequest("po", UserItData.ROLE_PO);
        post(CREATE_HEALTH_FACILITY, facilityRequest(name, List.of(po)));
        assertFacilityCreatedOnce(name);
        assertNewUserPersisted(po, organizationId(name), UserItData.ROLE_PO);
    }

    @Test
    void createHealthFacilityWithTwoNewUsers() throws Exception {
        String name = facilityName();
        Map<String, Object> sk = newUserRequest("sk", UserItData.ROLE_SK);
        Map<String, Object> po = newUserRequest("po", UserItData.ROLE_PO);
        post(CREATE_HEALTH_FACILITY, facilityRequest(name, List.of(sk, po)));
        long newOrg = organizationId(name);
        assertFacilityCreatedOnce(name);
        assertNewUserPersisted(sk, newOrg, UserItData.ROLE_SK);
        assertNewUserPersisted(po, newOrg, UserItData.ROLE_PO);
        assertEquals(2L, data.count("select count(*) from user_organization where organization_id = ?", newOrg));
    }

    @Test
    void createHealthFacilityWithNewUserHoldingTwoRoles() throws Exception {
        String name = facilityName();
        Map<String, Object> user = newUserRequest("two", UserItData.ROLE_SK);
        user.put("roleIds", List.of(UserItData.ROLE_SK, UserItData.ROLE_PO));
        post(CREATE_HEALTH_FACILITY, facilityRequest(name, List.of(user)));
        long id = userId(user);
        assertEquals(Set.of(UserItData.ROLE_SK, UserItData.ROLE_PO), rolesOf(id));
        assertEquals(Set.of(organizationId(name)), organizationsOf(id));
    }

    @Test
    void createHealthFacilityWithNewUserLinkedToReportOrganization() throws Exception {
        String name = facilityName();
        Map<String, Object> user = newUserRequest("report", UserItData.ROLE_PO);
        user.put("reportUserOrganizationIds", List.of(parentOrg));
        post(CREATE_HEALTH_FACILITY, facilityRequest(name, List.of(user)));
        long id = userId(user);
        assertEquals(Set.of(organizationId(name)), organizationsOf(id));
        assertEquals(List.of(parentOrg),
                jdbc.queryForList("select organization_id from report_user_organization where user_id = ?", Long.class, id));
    }

    @Test
    void createHealthFacilityWithExistingUser() throws Exception {
        long existing = newUser(parentOrg, UserItData.ROLE_SK);
        String name = facilityName();
        post(CREATE_HEALTH_FACILITY, facilityRequest(name, List.of(existingUserRequest(existing, UserItData.ROLE_SK))));
        assertFacilityCreatedOnce(name);
        assertEquals(Set.of(parentOrg, organizationId(name)), organizationsOf(existing));
        assertEquals(Set.of(UserItData.ROLE_SK), rolesOf(existing));
    }

    @Test
    void createHealthFacilityWithNewAndExistingUsers() throws Exception {
        long existing = newUser(parentOrg, UserItData.ROLE_SK);
        String name = facilityName();
        Map<String, Object> created = newUserRequest("mixed", UserItData.ROLE_PO);
        post(CREATE_HEALTH_FACILITY, facilityRequest(name,
                List.of(existingUserRequest(existing, UserItData.ROLE_SK), created)));
        long newOrg = organizationId(name);
        assertFacilityCreatedOnce(name);
        assertEquals(Set.of(parentOrg, newOrg), organizationsOf(existing));
        assertNewUserPersisted(created, newOrg, UserItData.ROLE_PO);
    }

    @Test
    void createHealthFacilityWithNewUserAndLinkedSupervisor() throws Exception {
        long linked = newUser(parentOrg, UserItData.ROLE_CHA);
        String name = facilityName();
        Map<String, Object> sk = newUserRequest("sk", UserItData.ROLE_SK);
        Map<String, Object> request = facilityRequest(name, List.of(sk));
        request.put("linkedSupervisorIds", List.of(linked));
        post(CREATE_HEALTH_FACILITY, request);
        long newOrg = organizationId(name);
        assertNewUserPersisted(sk, newOrg, UserItData.ROLE_SK);
        assertEquals(Set.of(parentOrg, newOrg), organizationsOf(linked));
    }

    @Test
    void createHealthFacilityWithNewSkUserAndShebikas() throws Exception {
        String name = facilityName();
        long village = data.village("IT Village " + System.nanoTime());
        Map<String, Object> sk = newUserRequest("sk", UserItData.ROLE_SK);
        sk.put("shasthyaShebikas", List.of(Map.of("name", "IT Shebika", "ssId", "SS-" + System.nanoTime(),
                "phoneNumber", String.valueOf(PHONE_BASE + System.nanoTime() % PHONE_RANGE), "subVillageIds", List.of(village))));
        post(CREATE_HEALTH_FACILITY, facilityRequest(name, List.of(sk)));
        long newOrg = organizationId(name);
        assertNewUserPersisted(sk, newOrg, UserItData.ROLE_SK);
        ArgumentCaptor<KormiWithShebikasRequestDTO> kormi = ArgumentCaptor.forClass(KormiWithShebikasRequestDTO.class);
        verify(adminServiceApiInterface, times(1)).createOrUpdateKormiWithShebikas(any(), any(), any(), kormi.capture());
        assertEquals(userId(sk), kormi.getValue().getShasthyaKormi().getId());
        assertEquals(newOrg, kormi.getValue().getShasthyaKormi().getTenantId());
        assertEquals(1, kormi.getValue().getShasthyaShebikas().size());
        assertEquals(List.of(village), kormi.getValue().getShasthyaShebikas().get(0).getSubVillageIds());
    }

    @Test
    void shebikaFailureAfterUserCreationKeepsFacilityAndUser() throws Exception {
        String name = facilityName();
        Map<String, Object> sk = newUserRequest("sk", UserItData.ROLE_SK);
        sk.put("shasthyaShebikas", List.of(Map.of("name", "IT Shebika", "ssId", "SS-" + System.nanoTime())));
        doThrow(new IllegalStateException("admin-service down")).when(adminServiceApiInterface)
                .createOrUpdateKormiWithShebikas(any(), any(), any(), any());
        MvcResult result = send(facilityRequest(name, List.of(sk)));
        assertInstanceOf(PartiallyCompletedException.class, result.getResolvedException());
        long newOrg = organizationId(name);
        assertFacilityCreatedOnce(name);
        assertNewUserPersisted(sk, newOrg, UserItData.ROLE_SK);
    }

    /**
     * Documents the partial-failure behaviour: the organization is committed, then the FHIR and admin records are
     * created, and only then are the users persisted. When the user write fails the user transaction is rolled back,
     * but the organization (and the FHIR / admin records) stay behind, and a retry under the same name is refused.
     */
    @Test
    void userPersistenceFailureLeavesFacilityBehindAndRollsBackUsers() throws Exception {
        String name = facilityName();
        Map<String, Object> tooLongEmail = newUserRequest("long", UserItData.ROLE_SK);
        tooLongEmail.put("email", "a".repeat(300) + "@example.com");
        MvcResult failed = send(facilityRequest(name, List.of(tooLongEmail)));
        assertNotNull(failed.getResolvedException(), "the user write must fail");
        assertTrue(failed.getResolvedException().getMessage() == null
                || !failed.getResolvedException().getMessage().contains("detached entity"),
                "must fail on the data, not on a detached entity: " + failed.getResolvedException());
        assertFacilityCreatedOnce(name);
        assertEquals(0L, data.count("select count(*) from \"user\" where username = ?", tooLongEmail.get("username")));
        assertEquals(0L, data.count("select count(*) from user_organization where organization_id = ?", organizationId(name)));
        MvcResult retry = send(facilityRequest(name, new ArrayList<>(List.of(newUserRequest("retry", UserItData.ROLE_SK)))));
        assertInstanceOf(DataConflictException.class, retry.getResolvedException());
        assertEquals(1L, data.count("select count(*) from organization where name = ?", name));
    }
}
