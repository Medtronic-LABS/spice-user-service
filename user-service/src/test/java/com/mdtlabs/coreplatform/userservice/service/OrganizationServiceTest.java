package com.mdtlabs.coreplatform.userservice.service;

import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.userservice.apiinterface.AdminServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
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

    @Test
    void testcreateHealthFacility() {
        Organization organization = TestDataProvider.getOrganization();
        HealthFacilityRequestDTO request = TestDataProvider.getHealthFacilityRequestDTO();
        when(organizationRepository.findByNameAndIsDeletedAndIsActive(request.getName(), false, true)).thenReturn(organization);
        assertThrows(SpiceValidation.class, () -> organizationService.createHealthFacility(request));
        when(organizationRepository.findByNameAndIsDeletedAndIsActive(request.getName(), false, true)).thenReturn(null);
        doNothing().when(userService).validateUsers(request.getUsers());

        organization = new Organization("healthfacility", request.getName(), request.getTenantId());

        when(organizationRepository.save(organization)).thenReturn(organization);
        HealthFacility healthFacility = TestDataProvider.getHealthFacility();
        ResponseEntity<HealthFacility> responseEntity = new ResponseEntity<HealthFacility>(healthFacility, HttpStatus.CREATED);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        when(adminServiceApiInterface.createHealthFacility(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), request)).thenReturn(responseEntity);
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

    
}
