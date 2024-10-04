package com.mdtlabs.coreplatform.userservice.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserSupervisor;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;
import com.mdtlabs.coreplatform.userservice.apiinterface.AdminServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.FhirServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserSupervisorRepository;
import com.mdtlabs.coreplatform.userservice.repository.VillageRepository;
import com.mdtlabs.coreplatform.userservice.service.impl.OrganizationServiceImpl;
import com.mdtlabs.coreplatform.userservice.util.TestConstants;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrganizationServiceTest {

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

    @Mock
    RedisTemplate<String, Map<Long, List<Long>>> redisTemplate;

    @Mock
    FhirServiceApiInterface fhirServiceApiInterface;

    @Mock UserSupervisorRepository userSupervisorRepository;
    
    @Mock
    UserRepository userRepository;

    @Mock
    ModelMapper modelMapper;


    @Test
    void testcreateHealthFacility() {
        Organization organization = TestDataProvider.getOrganization();
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(),Constants.FORM_NAME_HEALTH_FACILITY,  false, true)).thenReturn(organization);
        assertThrows(SpiceValidation.class, () -> organizationService.createHealthFacility(request));
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(),Constants.FORM_NAME_HEALTH_FACILITY, false, true)).thenReturn(null);
        doNothing().when(userService).validateUsers(request.getUsers());
        organization = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(), request.getTenantId());
        when(organizationRepository.save(organization)).thenReturn(organization);

        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        ResponseEntity<HealthFacility> responseEntity = new ResponseEntity<HealthFacility>(healthFacility, HttpStatus.CREATED);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.createHealthFacility(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(), request)).thenReturn(responseEntity);
        List<Long> roleIds = List.of(1l, 1l);
        Map<Long, Role> roles = Map.of(1l, TestDataProvider.getRole());
        when(roleService.getRoleMap(roleIds)).thenReturn(roles);
        doNothing().when(userService).addOrganizationForUsers(request.getLinkedSupervisorIds(), organization);
        when(fhirServiceApiInterface.createOrganization(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request)).thenReturn(request);
        when(fhirServiceApiInterface.createOrganization(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), UserContextHolder.getUserDto().getClient(), request)).thenReturn(request);
            when(adminServiceApiInterface.updateHealthFacility(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
        UserContextHolder.getUserDto().getClient(), request)).thenReturn(responseEntity);


        organizationService.createHealthFacility(request);

        request.getUsers().get(0).setId(1L);
        List<Long> existingUserIDS = List.of(1L);
        List<UserSupervisor> userSupervisors = null;
        User existingUser = TestDataProvider.getUser();
        Map<Long, User> existingUsersMap = Map.of(1L, existingUser);
        // List<User> 

        when(userService.getUsersByIdsAsMap(existingUserIDS)).thenReturn(existingUsersMap);
        when(userSupervisorRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(existingUserIDS)).thenReturn(userSupervisors);
        doNothing().when(userMapper).setExistingUser(request.getUsers().get(0), existingUser);
        organizationService.createHealthFacility(request);

        userSupervisors = new ArrayList<>();
        when(userSupervisorRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(existingUserIDS)).thenReturn(userSupervisors);
        organizationService.createHealthFacility(request);


        request.getUsers().get(0).setSupervisorId(2l);
        organizationService.createHealthFacility(request);

        userSupervisors = List.of(new UserSupervisor(1l, 3l ));
        when(userSupervisorRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(existingUserIDS)).thenReturn(userSupervisors);
        organizationService.createHealthFacility(request);

        request.getUsers().get(0).setSupervisorId(3l);
        organizationService.createHealthFacility(request);

        TestDataProvider.cleanUp();
    }

    @Test
    void testCreateRegion() {
        Organization organization = TestDataProvider.getOrganization();
        CountryRequestDTO request = TestDataProvider.getCountryRequestDTO();
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(),Constants.FORM_NAME_COUNTRY, false, true)).thenReturn(organization);
        assertThrows(SpiceValidation.class, () -> organizationService.createRegion(request));
        when(organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(request.getName(),Constants.FORM_NAME_COUNTRY, false, true)).thenReturn(null);
        doNothing().when(userService).validateUsers(request.getUsers());
        when(roleService.getRoleByName(Constants.ROLE_REGION_ADMIN)).thenReturn(TestDataProvider.getRole());
        organization = new Organization(Constants.FORM_NAME_COUNTRY, request.getName(), request.getTenantId());
        organization.setSequence(Constants.LONG_ZERO);
        when(organizationRepository.save(organization)).thenReturn(organization);
        Country country = TestDataProvider.getCountry();
        UserRequestDTO userFhirDTO = request.getUsers().getFirst();
        userFhirDTO.setFhirId(Constants.STRING_FIVE);

        ResponseEntity<Country> responseEntity = new ResponseEntity<Country>(country, HttpStatus.CREATED);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.createCountry(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), UserContextHolder.getUserDto().getClient(),
                request)).thenReturn(responseEntity);
        List<Long> roleIds = List.of(1l);
        Map<Long, Role> roles = Map.of(1l, TestDataProvider.getRole());
        when(roleService.getRoleMap(roleIds)).thenReturn(roles);
        Country response = organizationService.createRegion(request);
        TestDataProvider.cleanUp();
        assertEquals(response, country);
    }

 //   @Test
    void testaddAdmin() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.addAdmin(request));

        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        List<Long> roleIds =  List.of(1l);
        Role chwRole = TestDataProvider.getRole();
        chwRole.setName(Constants.ROLE_CHP);
        roles = Set.of(chwRole);
        request.setVillageIds(List.of(1l));
        when(roleService.getRolesByIds(roleIds)).thenReturn(roles);
        User user = new ModelMapper().map(request, User.class);
        user.getRoles().addAll(roles);
        user.setOrganizations(Set.of(TestDataProvider.getOrganization()));
        user.getSuiteAccess().add("Admin");
        when(userService.createUser(user, true)).thenReturn(user);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(request);
        when(userService.saveUser(user)).thenReturn(user);
        assertThrows(SpiceValidation.class, () ->organizationService.addAdmin(request));
        
        //when
        UserRequestDTO userFhirDTO = TestDataProvider.getUserRequestDTO();
        userFhirDTO.setFhirId("1");
        user.setFhirId(userFhirDTO.getFhirId());
        user.setVillages(List.of());
        request.setSupervisorId(1L);
        Set<Organization> organizations = new HashSet<Organization>();
        organization.setId(1L);
        organizations.add(organization);
        user.setOrganizations(organizations);
        when(userService.createUser(user, true)).thenReturn(user);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(userFhirDTO);
        when(userService.getUserById(request.getSupervisorId())).thenReturn(user);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getSupervisorId())).thenReturn(user);
        UserResponseDTO response = organizationService.addAdmin(request);
        assertNotNull(response);

        request.setVillageIds(List.of(1l));
        List<Village> villages = List.of(TestDataProvider.getVillage());
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true)).thenReturn(villages);
        user.setVillages(villages);

        response = organizationService.addAdmin(request);
        assertNotNull(response);

        UserSupervisor userSupervisor = new UserSupervisor(null, 2l);
        when(userSupervisorRepository.save(userSupervisor)).thenReturn(userSupervisor);
        request.setSupervisorId(2l);
        response = organizationService.addAdmin(request);
        assertNotNull(response);

        User existinguser = TestDataProvider.getUser();
        existinguser.setId(1l);
        request.setId(1l);
        when(userService.getUserById(request.getId())).thenReturn(existinguser);
        when(userService.createUser(existinguser, false)).thenReturn(existinguser);
        doNothing().when(userMapper).setExistingUser(request, existinguser, organization);
        when(userService.saveUser(existinguser)).thenReturn(existinguser);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(),CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(request);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(request.getId())).thenReturn(userSupervisor);

        response = organizationService.addAdmin(request);
        assertNotNull(response);

        request.setSupervisorId(3L);
        response = organizationService.addAdmin(request);
        assertNotNull(response);

        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(request.getId())).thenReturn(userSupervisor);
        response = organizationService.addAdmin(request);
        assertNotNull(response);

        Assertions.assertNotNull(response);

        
        //when
        request.setId(3L);
        when(userService.getUserById(request.getId())).thenReturn(user);
        assertThrows(SpiceValidation.class, () ->organizationService.addAdmin(request));
        
        //when
        organization.setId(2L);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(userService.getUserById(request.getId())).thenReturn(user);
        assertThrows(SpiceValidation.class, () ->organizationService.addAdmin(request));

        userFhirDTO.setFhirId("1");
        user.setFhirId(userFhirDTO.getFhirId());
        user.setVillages(List.of());
        request.setSupervisorId(1L);
        Organization userOrganization = TestDataProvider.getOrganization();
        Set<Organization> userOrganizations = new HashSet<>();
        userOrganization.setId(4L);
        userOrganizations.add(userOrganization);
        user.setOrganizations(userOrganizations);
        when(userService.createUser(user, false)).thenReturn(user);
        when(fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(), request)).thenReturn(userFhirDTO);
        when(userService.getUserById(request.getSupervisorId())).thenReturn(user);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(request.getSupervisorId())).thenReturn(user);
        request.setId(3L);
        when(userService.getUserById(request.getId())).thenReturn(user);
        userSupervisor = new UserSupervisor(1l, 6l);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(user.getId()))
                .thenReturn(userSupervisor);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        UserResponseDTO userResponse = organizationService.addAdmin(request);
        Assertions.assertNotNull(userResponse);

        Role userRole = TestDataProvider.getRole();
        userRole.setName(Constants.ROLE_SUPER_ADMIN);
        Set<Role> userRoles = Set.of(userRole);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(userRoles);
        Assertions.assertNotNull(organizationService.addAdmin(request));
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);

        TestDataProvider.cleanUp();

    }

    @Test
    void testremoveAdmin() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        request.setTenantIds(List.of(1l));
        List<Organization> organization = List.of(TestDataProvider.getOrganization());

        when(organizationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.removeAdmin(request));
        when(organizationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds())).thenReturn(organization);
        UserResponseDTO response = new UserResponseDTO();
        when(userService.deleteOrganizationUser(request)).thenReturn(response);
        UserResponseDTO mockResponse = organizationService.removeAdmin(request);

        Assertions.assertNotNull(mockResponse);
        
        request.setTenantIds(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.removeAdmin(request));
        
        Role role = TestDataProvider.getRole();
        User user = TestDataProvider.getUser();
        user.setRoles(Set.of(role));
        when(userService.getUserById(request.getId())).thenReturn(user);
        when(userService.saveUser(user)).thenReturn(user);
        
        mockResponse = organizationService.removeAdmin(request);
        Assertions.assertNotNull(mockResponse);
        
        role.setName(Constants.ROLE_CHP);
        user.setRoles(Set.of(role));
        when(userService.getUserById(request.getId())).thenReturn(user);
        
        assertThrows(SpiceValidation.class, () -> organizationService.removeAdmin(request));
        
    }

   // @Test
    void testUpdateAdmin() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        Organization organization = TestDataProvider.getOrganization();
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_CHP);
        Set<Role> roles = Set.of(role);

        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(userService.getUserById(request.getId())).thenReturn(user);
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(null);
        assertThrows(DataNotFoundException.class, () -> organizationService.updateAdmin(request));
        UserResponseDTO response = new UserResponseDTO();

        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        request.setVillageIds(List.of(1l));
        List<Village> villages = List.of(TestDataProvider.getVillage());
        when(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true)).thenReturn(villages);
        when(userService.getUserById(request.getId())).thenReturn(user);
        when(userService.createUser(user, false)).thenReturn(user);
//        UserResponseDTO mockResponse = organizationService.updateAdmin(request);
//        Assertions.assertNotNull(mockResponse);
        assertThrows(SpiceValidation.class, () -> organizationService.updateAdmin(request));
        
        request.setSupervisorId(1L);
        user.setFhirId("1");
        when(userService.createUser(user, false)).thenReturn(user);
        UserResponseDTO mockResponse = organizationService.updateAdmin(request);
        Assertions.assertNotNull(mockResponse);
        
        role.setName(Constants.ROLE_SUPER_ADMIN);
        roles = Set.of(role);
        
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        
        mockResponse = organizationService.updateAdmin(request);
        Assertions.assertNotNull(mockResponse);
        
        UserSupervisor userSupervisor = new UserSupervisor(1l, 3l);
        when(userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(user.getId()))
            .thenReturn(userSupervisor);
        
        Role chwRole = TestDataProvider.getRole();
        chwRole.setName(Constants.ROLE_CHP);
        user.getRoles().add(chwRole);
        user.setVillages(villages);
        when(roleService.getRolesByIds(request.getRoleIds())).thenReturn(roles);
        when(userService.getUserById(request.getId())).thenReturn(user);
        when(userService.getUserByVillageIds(Set.of(1l), user.getId())).thenReturn(List.of(user));
        
        mockResponse = organizationService.updateAdmin(request);
        Assertions.assertNotNull(mockResponse);
        
        TestDataProvider.cleanUp();
    }

    @Test
    void updateOrganization() {
        OrganizationDTO organizationDTO = TestDataProvider.getOrganizationDTO();
        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.findByIdAndIsDeletedFalse(organizationDTO.getId())).thenReturn(organization);
        when(organizationRepository.save(organization)).thenReturn(organization);

        Long organizationId = organizationService.updateOrganization(organizationDTO);
        assertNotNull(organizationId);
    }

    @Test
    void getOrganization() {
        Long id = 1l;
        Organization organization = TestDataProvider.getOrganization();
        when(organizationRepository.findByIdAndIsDeletedFalse(id)).thenReturn(organization);
        
        Organization response = organizationService.getOrganization(id);
        assertNotNull(response);

        organization = null;
        when(organizationRepository.findByIdAndIsDeletedFalse(id)).thenReturn(organization);
        assertThrows(DataNotFoundException.class, () -> organizationService.getOrganization(id));

    }

    @Test 
    void getChildOrganization() {
        Long id = 1l;
        List<Organization> organizations = List.of(TestDataProvider.getOrganization());
        
        when(organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(id)).thenReturn(organizations);
        List<Organization> response = organizationService.getChildOrganization(id);
        assertNotNull(response);
        organizations = null;

        when(organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(id)).thenReturn(organizations);
        assertThrows(DataNotFoundException.class, () -> organizationService.getChildOrganization(id));

    }

    @Test
    void deleteOrganization() {
        Long id = 1l;
        Organization organization = TestDataProvider.getOrganization();
        List<Organization> organizations = new ArrayList<>();
        organizations.add(TestDataProvider.getOrganization());
        List<Organization> childOrganization = new ArrayList<>();
        childOrganization.add(TestDataProvider.getOrganization());
        childOrganization.add(TestDataProvider.getOrganization());

        when(organizationRepository.findByIdAndIsDeletedFalse(id)).thenReturn(organization);
        when(organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(id)).thenReturn(organizations);
        when(organizationRepository.saveAll(childOrganization)).thenReturn(childOrganization);

        organizationService.deleteOrganization(id);
    }

    @Test
    void deleteHealthFacility() {
        SearchRequestDTO request = new SearchRequestDTO();
        Organization organization = TestDataProvider.getOrganization();
        
        assertThrows(BadRequestException.class, () -> organizationService.deleteHealthFacility(request));
        request.setId(1l);
        assertThrows(BadRequestException.class, () -> organizationService.deleteHealthFacility(request));
        request.setTenantId(2l);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId())).thenReturn(organization);
        when(organizationRepository.save(organization)).thenReturn(organization);
        ResponseEntity<String> responseEntity = new ResponseEntity<String>("1l", HttpStatus.CREATED);

        when(adminServiceApiInterface.deleteHealthFacility(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(), request)).thenReturn(responseEntity);
        doNothing().when(userService).deleteOrganizationUsers(request);

        organizationService.deleteHealthFacility(request);

        TestDataProvider.cleanUp();
    }
    
    @Test
    void updateHealthFacility() {
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        request.setTenantId(1L);
        request.setLinkedSupervisorIds(List.of(1L));
        Organization organization = TestDataProvider.getOrganization();
        
        when(organizationRepository.findById(request.getTenantId())).thenReturn(Optional.of(organization));
        
        organizationService.updateHealthFacility(request);
        
        request.setParentTenantId(1L);
        when(organizationRepository.findById(request.getTenantId())).thenReturn(Optional.of(organization));
        
        organizationService.updateHealthFacility(request);
        
    }

    @Test
    void getOrganizations() {
        //Given
        String formName = Constants.FORM_NAME;
        List<Organization> expectedOrganizations = List.of(new Organization(), new Organization());

        //when
        when(organizationRepository.getOrganizationsByFormName(formName)).thenReturn(expectedOrganizations);

        //then
        List<Organization> actualOrganizations = organizationService.getOrganizations(formName);

        assertNotNull(actualOrganizations);
        assertEquals(expectedOrganizations.size(), actualOrganizations.size());
        assertEquals(expectedOrganizations, actualOrganizations);
    }

    @Test
    void toVerifyValidateParentOrganization() {
        //given
        User user = TestDataProvider.getUser();

        //then
        assertThrows(DataNotAcceptableException.class, () -> {organizationService
                .validateParentOrganization(TestConstants.ONE, user);});
    }

    @Test
    void testValidateParentOrganization() {
        //given
        User user = TestDataProvider.getUser();

        //then
        organizationService.validateParentOrganization(TestConstants.FIVE, user);
    }
}
