package com.mdtlabs.coreplatform.userservice.service;


import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleResponseDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.userservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.userservice.service.impl.RoleServiceImpl;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RoleServiceTest {

    @InjectMocks
    RoleServiceImpl roleService;

    @Mock
    RoleRepository roleRepository;

    /**
     * Some tests put a Mockito mock {@link com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO}
     * into the thread-local {@link UserContextHolder}. Left there, every later test class in the same JVM that
     * builds an entity inside {@code when(...).thenReturn(...)} calls that mock from the {@code BaseEntity}
     * constructor and fails with {@code UnfinishedStubbingException} (seen in {@code UserServiceTest} whenever
     * the class order runs this class first).
     */
    @AfterEach
    void clearUserContext() {
        UserContextHolder.clear();
    }

    @Test
    void addRole() {
        Role role = TestDataProvider.getRole();
        when(roleRepository.save(role)).thenReturn(role);

        Role response = roleService.addRole(role);
        assertNotNull(response);
    }

    @Test
    void getUiPermissionKeys_delegatesToTheRepository() {
        List<String> keys = List.of("REGION_VIEW");
        when(roleRepository.findUiPermissionKeysByRoleNames(List.of("MULTI_DISTRICT_ADMIN"))).thenReturn(keys);

        org.junit.jupiter.api.Assertions.assertEquals(keys, roleService.getUiPermissionKeys(List.of("MULTI_DISTRICT_ADMIN")));
    }

    @Test
    void getUiPermissionKeys_noRoles_returnsEmptyWithoutAQuery() {
        org.junit.jupiter.api.Assertions.assertTrue(roleService.getUiPermissionKeys(List.of()).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(roleService.getUiPermissionKeys(null).isEmpty());
        org.mockito.Mockito.verify(roleRepository, org.mockito.Mockito.never()).findUiPermissionKeysByRoleNames(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void getAllRoles() {
        List<Role> roles = List.of(TestDataProvider.getRole());
        when(roleRepository.getAllRoles(Boolean.TRUE)).thenReturn(roles);

        List<Role> response = roleService.getAllRoles();
        assertNotNull(response);
    }

    @Test
    void updateRole() {
        Role role = TestDataProvider.getRole();
        when(roleRepository.save(role)).thenReturn(role);

        Role response = roleService.updateRole(role);
        assertNotNull(response);
    }

    @Test
    void getRoleById() {
        Long roleId = 1l;
        Role role = TestDataProvider.getRole();

        when(roleRepository.getRoleById(roleId)).thenReturn(role);
        Role response = roleService.getRoleById(roleId);
        assertNotNull(response);
    }

    @Test
    void getRolesByName() {
        List<String> name = new ArrayList<>();
        Set<Role> role = Set.of(TestDataProvider.getRole());

        when(roleRepository.findByIsDeletedFalseAndIsActiveTrueAndNameIn(name)).thenReturn(role);
        Set<Role> response = roleService.getRolesByName(name);

        assertNotNull(response);
    }

    @Test
    void getRoleByNameTest() {
        Role role = TestDataProvider.getRole();
        when(roleRepository.getRoleByName(Constants.ROLE_SUPER_ADMIN)).thenReturn(role);

        Role response = roleService.getRoleByName(Constants.ROLE_SUPER_ADMIN);
        assertNotNull(response);
    }

    @Test
    void getRolesByIds() {
        List<Long> ids = new ArrayList<>();
        Set<Role> role = Set.of(TestDataProvider.getRole());

        when(roleRepository.findByIsDeletedFalseAndIsActiveTrueAndIdIn(ids)).thenReturn(role);
        Set<Role> response = roleService.getRolesByIds(ids);
        assertNotNull(response);
    }

    @Test
    void getRoleGroups() {
        //given
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        Role role = TestDataProvider.getRole();
        role.setGroupName("");
        role.setLevel(2L);
        List<Role> roles = List.of(role);
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMocks();
        when(roleRepository.getAllRoles(Boolean.TRUE)).thenReturn(roles);
        when(roleRepository.getRolesByCountry(request.getCountryId(), 2L)).thenReturn(roles);


        //then
        Map<String, List<RoleResponseDTO>> response = roleService.getRoleGroups(request);
        TestDataProvider.cleanUp();
        assertNotNull(response);
    }


    @Test
    void getRoleGroupsThrowAnException() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        List<Role> roles = List.of(TestDataProvider.getRole());
        UserContextDTO userDto = mock(UserContextDTO.class);
        when(userDto.getRoles()).thenReturn(List.of());
        UserContextHolder.setUserDto(userDto);
        assertThrows(DataNotFoundException.class,()-> roleService.getRoleGroups(request));
    }

    @Test
    void deleteRoleById() {
        Role role = TestDataProvider.getRole();
        role.setActive(false);
        assertThrows(DataNotFoundException.class, () -> roleService.deleteRoleById(1L));
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        int response = roleService.deleteRoleById(1L);
        assertEquals(response, 1L);
    }

    @Test
    void getRoleMap() {
        List<Role> roles = List.of(TestDataProvider.getRole());

        when(roleRepository.findByIdIn(List.of(1L))).thenReturn(roles);

        assertNotNull(roleService.getRoleMap(List.of(1L)));
    }

    @Test
    @DisplayName("Get role when the requested name is valid")
    void getRoleByNameReturnRoleWhenRoleNameIsValid() {
        Role role = TestDataProvider.getRole();
        when(roleRepository.getRoleByName(any())).thenReturn(role);
        Role roleByName = roleService.getRoleByName(role.getName());
        assertNotNull(roleByName);
        assertEquals(role.getName(), roleByName.getName(), "Should be same name");
    }

    @Test
    @DisplayName("getLoggedUserDefaultAdminRole returns the caller's admin-suite role")
    void getLoggedUserDefaultAdminRole_returnsCallerAdminSuiteRole() {
        RoleDTO adminRole = new RoleDTO();
        adminRole.setName(Constants.ROLE_HO);
        adminRole.setLevel(10L);
        adminRole.setSuiteAccessName(Constants.CLIENT_ADMIN);
        RoleDTO mobileRole = new RoleDTO();
        mobileRole.setName(Constants.ROLE_SHASTIYA_KORMI);
        mobileRole.setSuiteAccessName(Constants.CLIENT_SPICE_MOBILE);
        UserContextDTO userDto = mock(UserContextDTO.class);
        when(userDto.getRoles()).thenReturn(List.of(mobileRole, adminRole));
        UserContextHolder.setUserDto(userDto);

        RoleDTO result = roleService.getLoggedUserDefaultAdminRole();

        assertNotNull(result);
        assertEquals(Constants.ROLE_HO, result.getName());
    }

    @Test
    @DisplayName("getRoleGroups maps the lazy role collections, so it must run in a read-only transaction")
    void getRoleGroups_runsInAReadOnlyTransaction() throws NoSuchMethodException {
        org.springframework.transaction.annotation.Transactional transactional = RoleServiceImpl.class
                .getMethod("getRoleGroups", SearchRequestDTO.class)
                .getAnnotation(org.springframework.transaction.annotation.Transactional.class);

        assertNotNull(transactional);
        org.junit.jupiter.api.Assertions.assertTrue(transactional.readOnly());
    }

}
