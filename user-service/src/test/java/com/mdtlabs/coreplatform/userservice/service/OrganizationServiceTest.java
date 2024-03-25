package com.mdtlabs.coreplatform.userservice.service;

import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;
import com.mdtlabs.coreplatform.userservice.apiinterface.AdminServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.userservice.repository.VillageRepository;
import com.mdtlabs.coreplatform.userservice.service.impl.OrganizationServiceImpl;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class OrganizationServiceTest {

    @InjectMocks
    OrganizationServiceImpl organizationService;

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

    @Test
    void testcreateHealthFacility() {
        Organization organization = TestDataProvider.getOrganization();
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        when(organizationRepository.findByNameAndFormNameAndIsDeletedAndIsActive(request.getName(),Constants.FORM_NAME_HEALTH_FACILITY,  false, true)).thenReturn(organization);
        assertThrows(SpiceValidation.class, () -> organizationService.createHealthFacility(request));
        when(organizationRepository.findByNameAndFormNameAndIsDeletedAndIsActive(request.getName(),Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(null);
        doNothing().when(userService).validateUsers(request.getUsers());

        organization = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(), request.getTenantId());

        when(organizationRepository.save(organization)).thenReturn(organization);
        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        ResponseEntity<HealthFacility> responseEntity = new ResponseEntity<HealthFacility>(healthFacility, HttpStatus.CREATED);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.createHealthFacility(CommonUtil.getAuthToken(), UserContextHolder.getUserDto().getClient(), request)).thenReturn(responseEntity);
        List<Long> roleIds =  List.of(1l);
        Set<Role> roles = Set.of(TestDataProvider.getRole());
        when(roleService.getRolesByIds(roleIds)).thenReturn(roles);
        organizationService.createHealthFacility(request);  
        
        request.getUsers().get(0).setId(1L);
        List<Long> existingUserIDS = List.of(1L);
        Map<Long, User> existingUsers = Map.of(1L, TestDataProvider.getUser());
        roleIds =  List.of(1l);
        roles = Set.of(TestDataProvider.getRole());
        when(userService.getUsersByIdsAsMap(existingUserIDS)).thenReturn(existingUsers);
        organizationService.createHealthFacility(request);
    }

    @Test
    void testcreateRegion() {
        Organization organization = TestDataProvider.getOrganization();
        CountryRequestDTO request = TestDataProvider.getCountryRequestDTO();
        when(organizationRepository.findByNameAndFormNameAndIsDeletedAndIsActive(request.getName(),Constants.FORM_NAME_COUNTRY, false, true)).thenReturn(organization);
        assertThrows(SpiceValidation.class, () -> organizationService.createRegion(request));
        when(organizationRepository.findByNameAndFormNameAndIsDeletedAndIsActive(request.getName(),Constants.FORM_NAME_COUNTRY, false, true)).thenReturn(null);
        doNothing().when(userService).validateUsers(request.getUsers());

        organization = new Organization(Constants.FORM_NAME_COUNTRY, request.getName(), request.getTenantId());

        when(organizationRepository.save(organization)).thenReturn(organization);
        Country country = TestDataProvider.getCountry();
        ResponseEntity<Country> responseEntity = new ResponseEntity<Country>(country, HttpStatus.CREATED);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.createCountry(CommonUtil.getAuthToken(), UserContextHolder.getUserDto().getClient(), request)).thenReturn(responseEntity);
        List<Long> roleIds =  List.of(1l);
        Set<Role> roles = Set.of(TestDataProvider.getRole());
        when(roleService.getRolesByIds(roleIds)).thenReturn(roles);
        organizationService.createRegion(request);
    }

    @Test
    void testaddAdmin() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.addAdmin(request));

        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        List<Long> roleIds =  List.of(1l);
        Set<Role> roles = Set.of(TestDataProvider.getRole());
        when(roleService.getRolesByIds(roleIds)).thenReturn(roles);
        User user = new ModelMapper().map(request, User.class);
        user.getRoles().addAll(roles);
        user.getOrganizations().add(organization);
        user.getSuiteAccess().add("Admin");
        when(userService.createUser(user, true)).thenReturn(user);
        UserResponseDTO response = organizationService.addAdmin(request);
        Assertions.assertNotNull(response);

        request.setVillageIds(List.of(1l));
        List<Village> villages = List.of(TestDataProvider.getVillage());
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true)).thenReturn(villages);
        user.setVillages(villages);
        response = organizationService.addAdmin(request);
        Assertions.assertNotNull(response);
    }

    @Test
    void testremoveAdmin() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        Organization organization = TestDataProvider.getOrganization();

        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        assertThrows(DataNotFoundException.class, () -> organizationService.removeAdmin(request));
        UserResponseDTO response = new UserResponseDTO();
        when(userService.deleteOrganizationUser(request)).thenReturn(response);
        UserResponseDTO mockResponse = organizationService.removeAdmin(request);

        Assertions.assertNotNull(mockResponse);
    }

    @Test
    void testUpdateAdmin() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        Organization organization = TestDataProvider.getOrganization();
        User user = new User();

        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.updateAdmin(request));
        UserResponseDTO response = new UserResponseDTO();

        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        request.setVillageIds(List.of(1l));
        List<Village> villages = List.of(TestDataProvider.getVillage());
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true)).thenReturn(villages);
        when(userService.updateOrganizationUser(request)).thenReturn(user);

        UserResponseDTO mockResponse = organizationService.updateAdmin(request);
        Assertions.assertNotNull(mockResponse);
    }
}
