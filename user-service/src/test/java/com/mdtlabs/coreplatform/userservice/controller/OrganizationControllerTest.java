package com.mdtlabs.coreplatform.userservice.controller;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ChiefdomRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DistrictOrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DistrictRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OrganizationDTO;
import com.mdtlabs.coreplatform.userservice.model.HealthFacilityAndUserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.SuccessMessage;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UpdateDisplayValuesRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.userservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.userservice.service.OrganizationService;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class OrganizationControllerTest {

    @InjectMocks
    OrganizationController organizationController;

    @Mock
    OrganizationService organizationService;

    @Mock
    ModelMapper modelMapper;

    @Test
    void createOrganization() {
        OrganizationDTO request = TestDataProvider.getOrganizationDTO();
        Organization organization = TestDataProvider.getOrganization();

        ResponseEntity<Organization> response = organizationController.createOrganization(request);
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void updateOrganization() {
        OrganizationDTO request = new OrganizationDTO();
        Long tenantId = 1l;
        when(organizationService.updateOrganization(request)).thenReturn(tenantId);

        ResponseEntity<Long> response = organizationController.updateOrganization(request);
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void getOrganization() {
        Long tenantId = 1l;
        Organization organization = new Organization();
        when(organizationService.getOrganization(tenantId)).thenReturn(organization);

        ResponseEntity<OrganizationDTO> response = organizationController.getOrganization(tenantId);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void deleteOrganization() {
        Long id = 1l;
        doNothing().when(organizationService).deleteOrganization(id);

        ResponseEntity<String> response = organizationController.deleteOrganization(id);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void addAdmin() {
        UserRequestDTO request = new UserRequestDTO();
        UserResponseDTO userResponse = new UserResponseDTO();

        when(organizationService.addAdmin(request, true)).thenReturn(userResponse);

        ResponseEntity<UserResponseDTO> response = organizationController.addAdmin(request, true);
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void addAdmin_WithoutShasthyaShebikas_PassesFlagToService() {
        UserRequestDTO request = new UserRequestDTO();
        UserResponseDTO userResponse = new UserResponseDTO();

        when(organizationService.addAdmin(request, false)).thenReturn(userResponse);

        ResponseEntity<UserResponseDTO> response = organizationController.addAdmin(request, false);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(userResponse, response.getBody());
        verify(organizationService).addAdmin(request, false);
    }

    @Test
    void updateAdmin() {
        UserRequestDTO request = new UserRequestDTO();
        UserResponseDTO userResponse = new UserResponseDTO();

        when(organizationService.updateAdmin(request, true)).thenReturn(userResponse);

        ResponseEntity<UserResponseDTO> response = organizationController.updateAdmin(request, true);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void updateAdmin_WithoutShasthyaShebikas_PassesFlagToService() {
        UserRequestDTO request = new UserRequestDTO();
        UserResponseDTO userResponse = new UserResponseDTO();

        when(organizationService.updateAdmin(request, false)).thenReturn(userResponse);

        ResponseEntity<UserResponseDTO> response = organizationController.updateAdmin(request, false);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(userResponse, response.getBody());
        verify(organizationService).updateAdmin(request, false);
    }

    @Test
    void deleteAdmin() {
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        UserResponseDTO userResponse = new UserResponseDTO();

        when(organizationService.removeAdmin(requestDTO)).thenReturn(userResponse);

        ResponseEntity<UserResponseDTO> response = organizationController.deleteAdmin(requestDTO);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void createCountry() {
        CountryRequestDTO requestDTO = new CountryRequestDTO();
        Country country = new Country();
        when(organizationService.createRegion(requestDTO)).thenReturn(country);

        SuccessResponse<Country> response = organizationController.createCountry(requestDTO);
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void createHealthFacility() {
        HealthFacilityAndUserRequestDTO requestDTO = new HealthFacilityAndUserRequestDTO();
        HealthFacility healthFacility = new HealthFacility();
        healthFacility.setId(121L);

        when(organizationService.createHealthFacility(requestDTO)).thenReturn(healthFacility);

        SuccessResponse<HealthFacility> response = organizationController.createHealthFacility(requestDTO);
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(healthFacility, ((SuccessMessage<?>) response.getBody()).getEntity());
    }

    @Test
    void deleteHealthFacility() {
        SearchRequestDTO request = new SearchRequestDTO();
        HealthFacility healthFacility = new HealthFacility();
        doNothing().when(organizationService).deleteHealthFacility(request);

        SuccessResponse<HealthFacility> response = organizationController.deleteHealthFacility(request);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void createDistrict() {
        DistrictRequestDTO districtRequestDTO = new DistrictRequestDTO();

        doNothing().when(organizationService).createDistrict(districtRequestDTO);

        SuccessResponse<DistrictOrganizationDTO> response = organizationController.createDistrict(districtRequestDTO);
        assertNotNull(response);
    }

    @Test
    void activateOrDeactivateOrganization() {
        List<Long> tenantIds = new ArrayList<>();
        List<String> fhirIds = new ArrayList<>();

        when(organizationService.activateOrDeactivateOrganization(tenantIds, true, fhirIds)).thenReturn(true);

        Boolean response = organizationController.activateOrDeactivateOrganization(tenantIds, true, fhirIds);
        assertNotNull(response);
    }

    @Test
    void createOperatingUnit() {
        ChiefdomRequestDTO chiefdomRequestDTO = new ChiefdomRequestDTO();

        doNothing().when(organizationService).createChiefdom(chiefdomRequestDTO);

        SuccessResponse<ChiefdomRequestDTO> response = organizationController.createOperatingUnit(chiefdomRequestDTO);
        assertNotNull(response);
    }

    @Test
    void udpateHealthFacilityOrganization() {
        HealthFacilityRequestDTO requestDTO = new HealthFacilityRequestDTO();
        HealthFacility healthFacility = new HealthFacility();

        doNothing().when(organizationService).updateHealthFacility(requestDTO);

        ResponseEntity<Boolean> response = organizationController.updateHealthFacilityOrganization(requestDTO);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getOrganizationsByFormName() {
        // given
        String formName = Constants.FORM_NAME;
        List<Organization> organizations = List.of(TestDataProvider.getOrganization());

        // when
        when(organizationService.getOrganizations(formName)).thenReturn(organizations);

        // then
        List<Organization> response = organizationController.getOrganizationsByFormName(formName);
        assertNotNull(response);
        assertEquals(organizations, response);
    }

    @Test
    void getOrganizationById() {
        Organization organization = TestDataProvider.getOrganization();
        long organizationId = 2L;
        when(organizationService.getOrganizationByIdForCaller(organizationId)).thenReturn(organization);
        ResponseEntity<Organization> response = organizationController.getOrganizationById(organizationId);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(organization, response.getBody());
    }

    @Test
    void updateCountryDisplayValues() {
        // given
        UpdateDisplayValuesRequestDTO request = new UpdateDisplayValuesRequestDTO();
        request.setId(1L);
        request.setDisplayValues(java.util.Map.of("key", "value"));
        Country country = new Country();
        country.setId(1L);

        // when
        when(organizationService.updateCountryDisplayValues(request)).thenReturn(country);

        // then
        SuccessResponse<Country> response = organizationController.updateCountryDisplayValues(request);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(country, ((com.mdtlabs.coreplatform.commonservice.common.SuccessMessage<Country>) response.getBody()).getEntity());
    }

    @Test
    void updateCountryDisplayValues_Failure() {
        // given
        UpdateDisplayValuesRequestDTO request = new UpdateDisplayValuesRequestDTO();
        request.setId(1L);
        request.setDisplayValues(java.util.Map.of("key", "value"));

        // when
        when(organizationService.updateCountryDisplayValues(request)).thenThrow(new DataNotFoundException(1001));

        // then
        assertThrows(DataNotFoundException.class, () -> organizationController.updateCountryDisplayValues(request));
    }

    @Test
    void checkFacilityNameUnique_returnsTrue() {
        String name = "Clinic A";
        Long tenantId = 1L;
        when(organizationService.isFacilityNameUnique(name, tenantId)).thenReturn(true);

        ResponseEntity<java.util.Map<String, Boolean>> response =
                organizationController.checkFacilityNameUnique(name, tenantId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.TRUE, response.getBody().get("unique"));
    }

    @Test
    void checkFacilityNameUnique_returnsFalse() {
        String name = "Clinic A";
        Long tenantId = null;
        when(organizationService.isFacilityNameUnique(name, tenantId)).thenReturn(false);

        ResponseEntity<java.util.Map<String, Boolean>> response =
                organizationController.checkFacilityNameUnique(name, tenantId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.FALSE, response.getBody().get("unique"));
    }

    @Test
    void checkPostalCodeUnique_returnsTrue() {
        String postalCode = "12345";
        Long tenantId = 1L;
        when(organizationService.isPostalCodeUnique(postalCode, tenantId)).thenReturn(true);

        ResponseEntity<java.util.Map<String, Boolean>> response =
                organizationController.checkPostalCodeUnique(postalCode, tenantId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.TRUE, response.getBody().get("unique"));
    }

    @Test
    void checkPostalCodeUnique_returnsFalse() {
        String postalCode = "12345";
        Long tenantId = null;
        when(organizationService.isPostalCodeUnique(postalCode, tenantId)).thenReturn(false);

        ResponseEntity<java.util.Map<String, Boolean>> response =
                organizationController.checkPostalCodeUnique(postalCode, tenantId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.FALSE, response.getBody().get("unique"));
    }
}
