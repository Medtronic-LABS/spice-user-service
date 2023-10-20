package com.mdtlabs.coreplatform.userservice.controller;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.userservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.userservice.service.impl.RoleServiceImpl;
import com.mdtlabs.coreplatform.userservice.util.TestConstants;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.when;

/**
 * <p>
 *   Role Controller Test is used to test each method by providing
 *   fake value as input and verify the output value, which is
 *   expected.
 * </p>
 *
 * @author JohnKennedy created on Jan 25, 2023
 */
@ExtendWith(MockitoExtension.class)
class RoleControllerTest {

    @InjectMocks
    private RoleController roleController;

    @Mock
    private RoleServiceImpl roleService;

    @Mock
    private ModelMapper modelMapper;

    private Role role = TestDataProvider.getRole();

    @Test
    void testAddRole() {
        //given
        RoleDTO roleDTO = TestDataProvider.getRoleDTO();
        //when
        when(roleService.addRole(role)).thenReturn(role);
        when(modelMapper.map(roleDTO, Role.class)).thenReturn(role);

        //then
        SuccessResponse<Role> successResponse = roleController.addRole(roleDTO);
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
        Assertions.assertNotNull(role);
    }

    @Test
    void toVerifyAddRoleWithNull() {
        //given
        Role newRole = null;
        RoleDTO roleDTO = null;

        //when
        when(roleService.addRole(newRole)).thenReturn(newRole);
        when(modelMapper.map(roleDTO, Role.class)).thenReturn(newRole);

        //then
        SuccessResponse<Role> successResponse = roleController.addRole(roleDTO);
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
        Assertions.assertNull(newRole);
    }

    @Test
    void testGetAllRoles() {
        //given
        List<Role> roles = TestDataProvider.getRoles();

        //when
        when(roleService.getAllRoles()).thenReturn(roles);

        //then
        SuccessResponse<Role> successResponse = roleController.getAllRoles();
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    void toVerifyGetAllRolesWithNull() {
        //given
        List<Role> newRoles = Collections.emptyList();

        //when
        when(roleService.getAllRoles()).thenReturn(newRoles);

        //then
        SuccessResponse<Role> successResponse = roleController.getAllRoles();
        Assertions.assertEquals(Boolean.TRUE, newRoles.isEmpty());
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    void testUpdateRole() {
        //given
        RoleDTO roleDTO = TestDataProvider.getRoleDTO();
        role.setName(TestConstants.NAME);
        role.setLevel(TestConstants.LEVEL);
        roleDTO.setName(TestConstants.NAME);
        roleDTO.setLevel(TestConstants.LEVEL);

        //when
        when(roleService.updateRole(role)).thenReturn(role);
        when(modelMapper.map(roleDTO, Role.class)).thenReturn(role);

        //then
        SuccessResponse<Role> successResponse = roleController.updateRole(roleDTO);
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    void toVerifyUpdateRoleWithNull() {
        //given
        Role newRole = null;
        RoleDTO roleDTO = null;

        //when
        when(roleService.updateRole(newRole)).thenReturn(newRole);
        when(modelMapper.map(roleDTO, Role.class)).thenReturn(newRole);

        //then
        SuccessResponse<Role> successResponse = roleController.updateRole(roleDTO);
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    void testDeleteRoleById() {
        //given
        int updatedRole = Constants.ONE;

        //when
        when(roleService.deleteRoleById(TestConstants.ONE)).thenReturn(updatedRole);

        //then
        SuccessResponse<Role> successResponse = roleController.deleteRoleById(TestConstants.ONE);
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    void toVerifyDeleteRoleById() {
        //given
        int updatedRole = Constants.ZERO;

        //when
        when(roleService.deleteRoleById(TestConstants.ZERO)).thenReturn(updatedRole);

        //then
        SuccessResponse<Role> successResponse = roleController.deleteRoleById(TestConstants.ZERO);
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
    }

    @Test
    void testGetRoleById() {
        //when
        when(roleService.getRoleById(TestConstants.ONE)).thenReturn(role);

        //then
        SuccessResponse<Role> successResponse = roleController.getRoleById(TestConstants.ONE);
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
        Assertions.assertEquals(Constants.ROLE_SUPER_ADMIN, roleService.getRoleById(TestConstants.ONE).getName());
    }

    @Test
    void testGetRoleByName() {
        //when
        when(roleService.getRoleByName(Constants.ROLE_SUPER_ADMIN)).thenReturn(role);

        //then
        SuccessResponse<Role> successResponse = roleController.getRoleByName(Constants.ROLE_SUPER_ADMIN);
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
        Assertions.assertEquals(Constants.STRING_THREE, roleService.getRoleByName(Constants.ROLE_SUPER_ADMIN).getLevel());
    }

    @Test
    void testGetRolesByIds() {
        //given
        Set<Role> roleSet = new HashSet<>();
        List<Long> roleIds = new ArrayList<>();
        roleIds.add(role.getId());
        roleSet.add(role);

        //when
        when(roleService.getRolesByIds(roleIds)).thenReturn(roleSet);

        //then
        SuccessResponse<Set<Role>> successResponse = roleController.getRolesByIds(roleIds);
        Assertions.assertEquals(HttpStatus.OK, successResponse.getStatusCode());
        Assertions.assertEquals(roleService.getRolesByIds(roleIds).size(), roleSet.size());
    }
}
