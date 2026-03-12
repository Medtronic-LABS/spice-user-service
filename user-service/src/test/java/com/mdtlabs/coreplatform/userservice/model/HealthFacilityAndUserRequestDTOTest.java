package com.mdtlabs.coreplatform.userservice.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Collections;
import java.util.List;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Culture;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Timezone;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * JUnit tests for {@link HealthFacilityAndUserRequestDTO}.
 */
class HealthFacilityAndUserRequestDTOTest {

    @Nested
    @DisplayName("getters and setters")
    class GettersAndSetters {

        @Test
        @DisplayName("all fields can be set and retrieved")
        void allFieldsCanBeSetAndRetrieved() {
            HealthFacilityAndUserRequestDTO dto = new HealthFacilityAndUserRequestDTO();
            District district = new District();
            Chiefdom chiefdom = new Chiefdom();
            Country country = new Country();
            Timezone timezone = new Timezone();
            Culture culture = new Culture();

            dto.setId(1L);
            dto.setName("Facility A");
            dto.setType("PHC");
            dto.setPhuFocalPersonName("Dr. Smith");
            dto.setPhuFocalPersonNumber("+1234567890");
            dto.setAddress("123 Main St");
            dto.setDistrict(district);
            dto.setChiefdom(chiefdom);
            dto.setCityName("City");
            dto.setLatitude("10.0");
            dto.setLongitude("20.0");
            dto.setPostalCode("10001");
            dto.setLanguage("en");
            dto.setLinkedVillageIds(List.of(1L, 2L));
            dto.setLinkedSupervisorIds(List.of(3L));
            dto.setParentTenantId(10L);
            dto.setTenantId(20L);
            dto.setFhirId("fhir-1");
            dto.setCountry(country);
            dto.setClinicalWorkflowIds(List.of(1L));
            dto.setCustomizedWorkflowIds(List.of(2L));
            dto.setTimezone(timezone);
            dto.setCommunityId(5L);
            dto.setCultureId(culture);
            dto.setAppTypes(List.of("web", "mobile"));

            assertEquals(1L, dto.getId());
            assertEquals("Facility A", dto.getName());
            assertEquals("PHC", dto.getType());
            assertEquals("Dr. Smith", dto.getPhuFocalPersonName());
            assertEquals("+1234567890", dto.getPhuFocalPersonNumber());
            assertEquals("123 Main St", dto.getAddress());
            assertEquals(district, dto.getDistrict());
            assertEquals(chiefdom, dto.getChiefdom());
            assertEquals("City", dto.getCityName());
            assertEquals("10.0", dto.getLatitude());
            assertEquals("20.0", dto.getLongitude());
            assertEquals("10001", dto.getPostalCode());
            assertEquals("en", dto.getLanguage());
            assertEquals(List.of(1L, 2L), dto.getLinkedVillageIds());
            assertEquals(List.of(3L), dto.getLinkedSupervisorIds());
            assertEquals(10L, dto.getParentTenantId());
            assertEquals(20L, dto.getTenantId());
            assertEquals("fhir-1", dto.getFhirId());
            assertEquals(country, dto.getCountry());
            assertEquals(List.of(1L), dto.getClinicalWorkflowIds());
            assertEquals(List.of(2L), dto.getCustomizedWorkflowIds());
            assertEquals(timezone, dto.getTimezone());
            assertEquals(5L, dto.getCommunityId());
            assertEquals(culture, dto.getCultureId());
            assertEquals(List.of("web", "mobile"), dto.getAppTypes());
        }
    }

    @Nested
    @DisplayName("getHealthFacility")
    class GetHealthFacility {

        @Test
        @DisplayName("maps all facility fields to HealthFacilityRequestDTO")
        void mapsAllFacilityFieldsToHealthFacilityRequestDTO() {
            District district = new District();
            Chiefdom chiefdom = new Chiefdom();
            Country country = new Country();
            Timezone timezone = new Timezone();
            Culture culture = new Culture();

            HealthFacilityAndUserRequestDTO dto = new HealthFacilityAndUserRequestDTO();
            dto.setId(1L);
            dto.setName("Test Facility");
            dto.setType("PHC");
            dto.setPhuFocalPersonName("Focal");
            dto.setPhuFocalPersonNumber("123");
            dto.setAddress("Addr");
            dto.setDistrict(district);
            dto.setChiefdom(chiefdom);
            dto.setCityName("City");
            dto.setLatitude("1.0");
            dto.setLongitude("2.0");
            dto.setPostalCode("PC");
            dto.setLanguage("en");
            dto.setLinkedVillageIds(List.of(1L));
            dto.setLinkedSupervisorIds(List.of(2L));
            dto.setParentTenantId(10L);
            dto.setTenantId(20L);
            dto.setFhirId("fhir-id");
            dto.setCountry(country);
            dto.setClinicalWorkflowIds(List.of(1L));
            dto.setCustomizedWorkflowIds(List.of(2L));
            dto.setTimezone(timezone);
            dto.setCommunityId(5L);
            dto.setCultureId(culture);
            dto.setAppTypes(List.of("web"));
            dto.setUsers(null);

            HealthFacilityRequestDTO result = dto.getHealthFacility();

            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals("Test Facility", result.getName());
            assertEquals("PHC", result.getType());
            assertEquals("Focal", result.getPhuFocalPersonName());
            assertEquals("123", result.getPhuFocalPersonNumber());
            assertEquals("Addr", result.getAddress());
            assertEquals(district, result.getDistrict());
            assertEquals(chiefdom, result.getChiefdom());
            assertEquals("City", result.getCityName());
            assertEquals("1.0", result.getLatitude());
            assertEquals("2.0", result.getLongitude());
            assertEquals("PC", result.getPostalCode());
            assertEquals("en", result.getLanguage());
            assertEquals(List.of(1L), result.getLinkedVillageIds());
            assertEquals(List.of(2L), result.getLinkedSupervisorIds());
            assertEquals(10L, result.getParentTenantId());
            assertEquals(20L, result.getTenantId());
            assertEquals("fhir-id", result.getFhirId());
            assertEquals(country, result.getCountry());
            assertEquals(List.of(1L), result.getClinicalWorkflowIds());
            assertEquals(List.of(2L), result.getCustomizedWorkflowIds());
            assertEquals(timezone, result.getTimezone());
            assertEquals(5L, result.getCommunityId());
            assertEquals(culture, result.getCultureId());
            assertEquals(List.of("web"), result.getAppTypes());
            assertNull(result.getUsers());
        }

        @Test
        @DisplayName("when users is null, health facility users remain null")
        void whenUsersIsNullThenHealthFacilityUsersRemainNull() {
            HealthFacilityAndUserRequestDTO dto = new HealthFacilityAndUserRequestDTO();
            dto.setName("Facility");
            dto.setUsers(null);

            HealthFacilityRequestDTO result = dto.getHealthFacility();

            assertNotNull(result);
            assertNull(result.getUsers());
        }

        @Test
        @DisplayName("when users is empty list, health facility users are empty")
        void whenUsersIsEmptyThenHealthFacilityUsersAreEmpty() {
            HealthFacilityAndUserRequestDTO dto = new HealthFacilityAndUserRequestDTO();
            dto.setName("Facility");
            dto.setUsers(Collections.emptyList());

            HealthFacilityRequestDTO result = dto.getHealthFacility();

            assertNotNull(result);
            assertNotNull(result.getUsers());
            assertEquals(0, result.getUsers().size());
        }

        @Test
        @DisplayName("maps users from UserWithSSRequestDTO to UserRequestDTO list")
        void mapsUsersFromUserWithSSToUserRequestDTOList() {
            UserRequestDTO user1 = new UserRequestDTO();
            user1.setUsername("user1");
            UserRequestDTO user2 = new UserRequestDTO();
            user2.setUsername("user2");

            UserWithSSRequestDTO wrapper1 = new UserWithSSRequestDTO();
            wrapper1.setUser(user1);
            UserWithSSRequestDTO wrapper2 = new UserWithSSRequestDTO();
            wrapper2.setUser(user2);

            HealthFacilityAndUserRequestDTO dto = new HealthFacilityAndUserRequestDTO();
            dto.setName("Facility");
            dto.setUsers(List.of(wrapper1, wrapper2));

            HealthFacilityRequestDTO result = dto.getHealthFacility();

            assertNotNull(result);
            assertNotNull(result.getUsers());
            assertEquals(2, result.getUsers().size());
            assertEquals("user1", result.getUsers().get(0).getUsername());
            assertEquals("user2", result.getUsers().get(1).getUsername());
        }

        @Test
        @DisplayName("filters out null user from UserWithSSRequestDTO list")
        void filtersOutNullUserFromUserWithSSList() {
            UserRequestDTO user = new UserRequestDTO();
            user.setUsername("valid");

            UserWithSSRequestDTO withUser = new UserWithSSRequestDTO();
            withUser.setUser(user);
            UserWithSSRequestDTO withNullUser = new UserWithSSRequestDTO();
            withNullUser.setUser(null);

            HealthFacilityAndUserRequestDTO dto = new HealthFacilityAndUserRequestDTO();
            dto.setName("Facility");
            dto.setUsers(List.of(withUser, withNullUser));

            HealthFacilityRequestDTO result = dto.getHealthFacility();

            assertNotNull(result);
            assertNotNull(result.getUsers());
            assertEquals(1, result.getUsers().size());
            assertEquals("valid", result.getUsers().get(0).getUsername());
        }
    }
}
