package com.mdtlabs.coreplatform.userservice.service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PaginateDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserSuperAdminDto;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.repository.TimezoneRepository;
import com.mdtlabs.coreplatform.common.service.UserTokenService;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.service.impl.OrganizationServiceImpl;
import com.mdtlabs.coreplatform.userservice.service.impl.UserServiceImpl;
import com.mdtlabs.coreplatform.userservice.util.TestConstants;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.modelmapper.internal.InheritingConfiguration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * <p>
 * User Service Test is used to test each method by providing
 * fake value as input and verify the output value, which is
 * expected.
 * </p>
 *
 * @author JohnKennedy created on Feb 09, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UserServiceTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TimezoneRepository timezoneRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private RoleService roleService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private OrganizationServiceImpl organizationService;

    @Mock
    private UserTokenService userTokenService;

    @Test
    void testAddUser() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.save(user)).thenReturn(user);

        //then
        User userResponse = userService.addUser(user);
        Assertions.assertEquals(TestConstants.FIRST_NAME, userResponse.getFirstName());
    }

    @Test
    void checkNull() {
        //given
        User user = new User();

        //when
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(user.getUsername())).thenReturn(null);

        //then
        assertThrows(SpiceValidation.class, () -> {
            userService.addUser(user);
        });
    }

    @Test
    void testGetUsers() {
        //given
        ReflectionTestUtils.setField(userService, TestConstants.GRID_DISPLAY_VALUE, TestConstants.TEN);
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN);
        List<User> usersList = TestDataProvider.getUsers();
        Page<User> users = new PageImpl<>(usersList);

        //when
        when(userRepository.getUsers(Boolean.TRUE, pageable)).thenReturn(users);

        //then
        List<User> actualUsers = userService.getUsers(Constants.ONE);
        assertNotNull(actualUsers);
        assertFalse(actualUsers.isEmpty());
        assertEquals(usersList.get(Constants.ZERO), actualUsers.get(Constants.ZERO));
    }

    @Test
    void testGetUsersWithNull() {
        //given
        ReflectionTestUtils.setField(userService, TestConstants.GRID_DISPLAY_VALUE, TestConstants.TEN);
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN);

        //when
        when(userRepository.getUsers(Boolean.TRUE, pageable)).thenReturn(null);

        //then
        List<User> actualUsers = userService.getUsers(Constants.ONE);
        assertNotNull(actualUsers);
        assertTrue(actualUsers.isEmpty());
    }

    @Test
    void SpiceValidation() {
        //given
        Role role = TestDataProvider.getRole();
        User user = new User();
        user.setId(0L);
        user.setPassword(TestConstants.PASSWORD);
        user.setFirstName(TestConstants.FIRST_NAME);
        user.setRoles(Set.of(role));

        //when
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(user.getUsername())).thenReturn(user);

        //then
        assertThrows(SpiceValidation.class, () -> {
            userService.addUser(user);
        });
    }

    @Test
    void testUpdateUser() {
        //given
        User user = TestDataProvider.getUser();
        User existingUser = user;
        existingUser.setFirstName(user.getFirstName());
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(userRepository.getUserById(TestConstants.ONE, Boolean.TRUE)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(existingUser);

        //then
        User userResponse = userService.updateUser(user);
        TestDataProvider.cleanUp();
        Assertions.assertEquals(TestConstants.ONE, userResponse.getId());
        assertNotNull(user);
    }

    @Test
    void toVerifyUpdateUser() {
        //given
        User user = new User();
        user.setId(TestConstants.TWO);
        user.setPassword(TestConstants.PASSWORD);
        user.setFirstName(TestConstants.FIRST_NAME);
        user.setLastName(TestConstants.LAST_NAME);
        user.setPhoneNumber(TestConstants.PHONE_NUMBER);
        user.setUsername(TestConstants.USER_NAME);
        TestDataProvider.init();

        //when
        when(userRepository.getUserById(TestConstants.TWO, Boolean.TRUE)).thenReturn(user);
        TestDataProvider.getStaticMock();

        //then
        assertThrows(SpiceValidation.class, () -> {
            userService.updateUser(user);
        });
        assertNotNull(user);
        TestDataProvider.cleanUp();
    }

    @Test
    void testDataNotAcceptableException() {
        //given
        User user = new User();
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setEmail(" ");
        CommonRequestDTO commonRequestDTO = new CommonRequestDTO();

        //then
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.updateUser(user);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.getSuperAdminById(null);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.validateUser(requestDTO);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.deleteOrganizationUser(commonRequestDTO);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.updateOrganizationUser(user, Boolean.FALSE,
                    Boolean.FALSE);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.removeSuperAdmin(null);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.updateSuperAdmin(null);
        });
    }

    @Test
    void testDeleteUserById() {
        //given
        User user = TestDataProvider.getUser();
        User deletedUser = null;
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(userRepository.getUserById(user.getId(), Boolean.TRUE)).thenReturn(user);
        doNothing().when(userTokenService).deleteUserTokenByUserName(user.getUsername(), user.getId());
        when(userRepository.save(user)).thenReturn(deletedUser);

        //then
        boolean deletedUsers = userService.deleteUserById(TestConstants.ONE);
        TestDataProvider.cleanUp();
        Assertions.assertEquals(Boolean.TRUE, deletedUsers);
        Assertions.assertNull(deletedUser);
    }

    @Test
    void testGetUserById() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.getUserById(user.getId(), Boolean.TRUE)).thenReturn(user);

        //then
        User userResponse = userService.getUserById(user.getId());
        Assertions.assertEquals(TestConstants.FIRST_NAME, userResponse.getFirstName());
    }

    @Test
    void testGetUserByUserName() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.getUserByUsername(user.getUsername(), Boolean.TRUE)).thenReturn(user);

        //then
        User userResponse = userService.getUserByUsername(user.getUsername());
        Assertions.assertEquals(TestConstants.FIRST_NAME, userResponse.getFirstName());
    }

    @Test
    void testGetUserByTenantIds() {
        //given
        List<Long> tenantIds = TestDataProvider.getTenantIds();
        List<User> users = TestDataProvider.getUsers();
        List<UserDTO> userDTOS = TestDataProvider.getUserDTOS();

        //when
        when(userRepository.findUsersByTenantIds(tenantIds)).thenReturn(users);
        when(modelMapper.map(users, new TypeToken<List<UserOrganizationDTO>>() {
        }.getType())).thenReturn(userDTOS);

        //then
        List<UserOrganizationDTO> responses = userService.getUsersByTenantIds(tenantIds);
        Assertions.assertEquals(users.size(), responses.size());
        Assertions.assertFalse(users.isEmpty());
    }

    @Test
    void testGetUserByTenantIdsWithNull() {
        //given
        List<Long> tenantIds = TestDataProvider.getTenantIds();

        //when
        when(userRepository.findUsersByTenantIds(tenantIds)).thenReturn(null);

        //then
        List<UserOrganizationDTO> responses = userService.getUsersByTenantIds(tenantIds);
        assertNull(responses);
    }

    @Test
    void testValidateUsers() {
        //given
        List<String> newUserEmails = new ArrayList<>();
        List<User> users = TestDataProvider.getUsers();

        //when
        when(userRepository.findByUsernameInAndIsDeletedFalse(newUserEmails)).thenReturn(users);

        //then
        assertThrows(DataConflictException.class, () -> {
            userService.validateUsers(newUserEmails);
        });
    }

    @Test
    void testForgotPassword() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.getUserByUsername(TestConstants.USER_NAME, Boolean.TRUE)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        //then
        Boolean booleanResponse = userService.forgotPassword(TestConstants.USER_NAME, user, Boolean.TRUE);
        Assertions.assertEquals(Boolean.TRUE, booleanResponse);
        assertNotNull(user);
    }

    @Test
    void testForgotPasswordException() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.getUserByUsername(TestConstants.USER_NAME, Boolean.TRUE)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        //then
        Boolean booleanResponse = userService.forgotPassword(TestConstants.USER_NAME, user, Boolean.TRUE);
        Assertions.assertEquals(Boolean.TRUE, booleanResponse);
        assertNotNull(user);
    }

    @Test
    void testGetTotalSize() {
        //given
        List<User> users = TestDataProvider.getUsers();

        //when
        when(userRepository.getUsers(Boolean.TRUE)).thenReturn(users);

        //then
        int totalSize = userService.getTotalSize();
        Assertions.assertEquals(users.size(), totalSize);
    }

    @Test
    void testLoadUserByUserName() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.getUserByUsername(TestConstants.USER_NAME, Boolean.TRUE)).thenReturn(user);

        //then
        UserDetails userDetails = userService.loadUserByUsername(TestConstants.USER_NAME);
        Assertions.assertEquals(user.getUsername(), userDetails.getUsername());
    }

    @Test
    void testGetSuperAdminUsers() {
        //given
        Role role = new Role();
        role.setId(TestConstants.ONE);
        role.setName(Constants.ROLE_SUPER_ADMIN);
        role.setLevel(TestConstants.LEVEL);
        List<User> usersList = TestDataProvider.getUsers();
        PaginateDTO paginateDTO = TestDataProvider.getPaginateDTO();
        Pageable pageable = Pagination.setPagination(paginateDTO.getSkip(), paginateDTO.getLimit(),
                Constants.UPDATED_AT, Constants.BOOLEAN_FALSE);
        Page<User> users = new PageImpl<>(usersList);

        //when
        when(roleService.getRoleByName(Constants.ROLE_SUPER_ADMIN)).thenReturn(role);
        when(userRepository.searchSuperAdminUsersWithPagination(role.getId(), paginateDTO.getSearchTerm(),
                pageable)).thenReturn(users);
        when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());

        //then
        Map<String, Object> superAdminResponse = userService.getSuperAdminUsers(paginateDTO);
        Assertions.assertEquals(Constants.TWO, superAdminResponse.size());
        assertNotNull(role);
    }

    @Test
    void toVerifyGetSuperAdminUsers() {
        //given
        PaginateDTO paginateDTO = TestDataProvider.getPaginateDTO();

        //when
        when(roleService.getRoleByName(Constants.ROLE_SUPER_ADMIN)).thenReturn(null);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            userService.getSuperAdminUsers(paginateDTO);
        });
    }

    @Test
    void testRemoveSuperAdmin() {
        //given
        User user = TestDataProvider.getUser();
        user.setDeleted(Boolean.FALSE);

        //when
        when(userRepository.findById(TestConstants.ONE)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.removeSuperAdmin(TestConstants.ONE);
        verify(userRepository, atLeastOnce()).findById(TestConstants.ONE);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void toVerifyRemoveSuperAdmin() {
        //given
        User user = TestDataProvider.getUser();
        user.setDeleted(Boolean.TRUE);

        //when
        when(userRepository.findById(TestConstants.ONE)).thenReturn(Optional.of(user));

        //then
        assertThrows(DataConflictException.class, () -> {
            userService.removeSuperAdmin(TestConstants.ONE);
        });
    }

    @Test
    void testUpdateSuperAdmin() {
        //given
        User user = TestDataProvider.getUser();
        UserSuperAdminDto userSuperAdminDto = TestDataProvider.getUserSuperAdminDto();
        userSuperAdminDto.setTimezoneId(TestConstants.ONE);
        Timezone timezone = TestDataProvider.getTimezone();

        //when
        when(userRepository.findById(userSuperAdminDto.getId())).thenReturn(Optional.of(user));
        when(userMapper.setSuperAdminUser(userSuperAdminDto, user)).thenReturn(user);
        when(timezoneRepository.findById(userSuperAdminDto.getId())).thenReturn(Optional.of(timezone));
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.updateSuperAdmin(userSuperAdminDto);
        verify(userRepository, atLeastOnce()).findById(userSuperAdminDto.getId());
        verify(userMapper, atLeastOnce()).setSuperAdminUser(userSuperAdminDto, user);
        verify(timezoneRepository, atLeastOnce()).findById(userSuperAdminDto.getId());
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void toVerifyUpdateSuperAdmin() {
        //given
        User user = TestDataProvider.getUser();
        UserSuperAdminDto userSuperAdminDto = TestDataProvider.getUserSuperAdminDto();

        //when
        when(userRepository.findById(userSuperAdminDto.getId())).thenReturn(Optional.of(user));
        when(userMapper.setSuperAdminUser(userSuperAdminDto, user)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.updateSuperAdmin(userSuperAdminDto);
        verify(userRepository, atLeastOnce()).findById(userSuperAdminDto.getId());
        verify(userMapper, atLeastOnce()).setSuperAdminUser(userSuperAdminDto, user);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void testUpdateOrganizationUser(boolean isSiteUser) {
        //given
        Timezone timezone = new Timezone();
        timezone.setId(TestConstants.ONE);
        User user = TestDataProvider.getUser();
        User existingUser = new User();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_RED_RISK_USER);
        user.setTimezone(timezone);

        //when
        when(roleService.getRoleByName(Constants.ROLE_RED_RISK_USER)).thenReturn(role);
        when(userRepository.findByIdAndTenantIdAndIsActiveTrue(user.getId(),
                user.getTenantId())).thenReturn(existingUser);
        doNothing().when(userMapper).setExistingUser(user, existingUser);
        when(userRepository.save(existingUser)).thenReturn(user);

        //then
        User userResponse = userService.updateOrganizationUser(user, isSiteUser, Boolean.TRUE);
        Assertions.assertEquals(user.getFirstName(), userResponse.getFirstName());
        assertNotNull(user);
    }

    @Test
    void testUpdateOrganizationUserWithNull() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.findByIdAndTenantIdAndIsActiveTrue(user.getId(),
                user.getTenantId())).thenReturn(null);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            userService
                    .updateOrganizationUser(user, Boolean.FALSE, Boolean.FALSE);
        });
    }

    @Test
    void testDeleteOrganizationUser() {
        //given
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO();
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.findByIdAndIsActiveTrue(commonRequestDTO.getId())).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        //then
        Boolean booleanResponse = userService.deleteOrganizationUser(commonRequestDTO);
        Assertions.assertEquals(Boolean.TRUE, booleanResponse);
    }

    @Test
    void checkDataNotFoundException() {
        //given
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO();

        //when
        when(userRepository.findByIdAndIsActiveTrue(commonRequestDTO.getId())).thenReturn(null);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            userService
                    .deleteOrganizationUser(commonRequestDTO);
        });
    }

    @Test
    void testValidateUser() {
        //given
        RequestDTO requestData = TestDataProvider.getRequestDTO();
        User user = TestDataProvider.getUser();
        UserListDTO userDTO = TestDataProvider.getUserListDTO();

        //when
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        when(modelMapper.map(user, UserListDTO.class)).thenReturn(userDTO);

        //then
        UserListDTO userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse .getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(user);
    }

    @Test
    void testValidateUserWithNull() {
        //given
        RequestDTO requestData = TestDataProvider.getRequestDTO();
        User user = null;

        //when
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);

        //then
        UserListDTO userDTO = userService.validateUser(requestData);
        Assertions.assertNull(userDTO);
    }

    @Test
    void toVerifyValidateUser() {
        //given
        RequestDTO requestData = new RequestDTO();
        requestData.setUserId(TestConstants.ONE);
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setNewPassword(TestConstants.PASSWORD);
        requestData.setParentOrganizationId(TestConstants.FIVE);
        requestData.setIgnoreTenantId(TestConstants.ZERO);
        User user = TestDataProvider.getUser();
        UserListDTO userDTO = TestDataProvider.getUserListDTO();

        //when
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        doNothing().when(organizationService).validateParentOrganization(TestConstants.ONE, user);
        when(modelMapper.map(user, UserListDTO.class)).thenReturn(userDTO);

        //then
        UserListDTO userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse.getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(requestData);
    }

    @Test
    void checkDataConflictException() {
        //given
        RequestDTO requestData = new RequestDTO();
        requestData.setUserId(TestConstants.ONE);
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setNewPassword(TestConstants.PASSWORD);
        requestData.setParentOrganizationId(5L);
        requestData.setIgnoreTenantId(TestConstants.ONE);
        User user = TestDataProvider.getUser();
        UserDTO userDTO = TestDataProvider.getUserDTO();

        //when
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        //then
        assertNotNull(requestData);
        assertThrows(DataConflictException.class, () -> {
            userService.validateUser(requestData);
        });
    }

    @Test
    void testGetUserBySearchTermAndTenantId() {
        //given
        List<User> users = TestDataProvider.getUsers();

        //when
        when(userRepository.findUserBySerchTermAndTenantId(TestConstants.SEARCH_TERM,
                TestConstants.ONE)).thenReturn(users);

        //then
        List<User> responses = userService.getUserBySearchTermAndTenantId(TestConstants.ONE,
                TestConstants.SEARCH_TERM);
        Assertions.assertEquals(users.size(), responses.size());
    }

    @Test
    void testGetSuperAdminById() {
        //given
        UserSuperAdminDto userSuperAdminDto = TestDataProvider.getUserSuperAdminDto();
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.findById(TestConstants.ONE)).thenReturn(Optional.of(user));
        when(modelMapper.map(user, UserSuperAdminDto.class)).thenReturn(userSuperAdminDto);

        //then
        UserSuperAdminDto superAdminDto = userService.getSuperAdminById(TestConstants.ONE);
        Assertions.assertEquals(user.getFirstName(), superAdminDto.getFirstName());
        assertNotNull(user);
    }

    @Test
    void testActivateDeactivateUser() {
        //given
        List<Long> tenantIds = TestDataProvider.getTenantIds();
        List<User> users = TestDataProvider.getUsers();

        //when
        when(userRepository.findUsersByTenantIds(tenantIds)).thenReturn(users);
        when(userRepository.saveAll(users)).thenReturn(users);

        //then
        Boolean booleanResponse = userService.activateDeactivateUser(tenantIds, Boolean.TRUE);
        Assertions.assertEquals(Boolean.TRUE, booleanResponse);
        Assertions.assertFalse(tenantIds.isEmpty());
    }

    @Test
    void toVerifyActivateDeactivateUser() {
        //given
        List<User> users = new ArrayList<>();
        List<Long> tenantIds = TestDataProvider.getTenantIds();

        //when
        when(userRepository.findUsersByTenantIds(tenantIds)).thenReturn(users);

        //then
        Boolean booleanResponse = userService.activateDeactivateUser(tenantIds, Boolean.FALSE);
        Assertions.assertEquals(Boolean.TRUE, booleanResponse.booleanValue());
        assertTrue(users.isEmpty());
        Assertions.assertFalse(tenantIds.isEmpty());
    }

    @Test
    void testGetUserByIds() {
        //given
        Set<Long> ids = TestDataProvider.getUserIds();
        List<User> users = TestDataProvider.getUsers();

        //when
        when(userRepository.findByIdIn(ids)).thenReturn(users);

        //then
        Map<Long, User> userIds = userService.getUserByIds(ids);
        Assertions.assertEquals(users.size(), userIds.size());
    }

    @Test
    void testGetUserByRoleName() {
        //given
        List<User> users = TestDataProvider.getUsers();

        //when
        when(userRepository.getUsersByRoleName(TestConstants.ROLE_NAME)).thenReturn(users);

        //then
        List<User> userList = userService.getUserByRoleName(TestConstants.ROLE_NAME);
        Assertions.assertEquals(users.size(), userList.size());
    }

    @Test
    void testGetUserListByRole() {
        //given
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO();
        commonRequestDTO.setSearchTerm(Constants.EMPTY);
        CommonRequestDTO secondCommonRequestDTO = TestDataProvider.getCommonRequestDTO();
        secondCommonRequestDTO.setRoleNames(List.of(Constants.ROLE_PROVIDER));
        List<String> roleNames = Arrays.asList(Constants.ROLE_PROVIDER, Constants.ROLE_PHYSICIAN_PRESCRIBER);
        Set<Role> roles = TestDataProvider.getRolesSet();
        List<User> users = TestDataProvider.getUsers();

        //when
        when(roleService.getRolesByName(roleNames)).thenReturn(roles);
        when(roleService.getRolesByName(List.of(Constants.ROLE_PROVIDER))).thenReturn(roles);
        when(userRepository.findUsersByRoleIdS(List.of(TestConstants.ONE),
                1L, Constants.EMPTY)).thenReturn(users);

        //then
        List<User> actualUsers = userService.getUserListByRole(commonRequestDTO);
        assertNotNull(actualUsers);
        assertEquals(users.size(), actualUsers.size());
        assertFalse(actualUsers.isEmpty());
        assertEquals(users.get(Constants.ZERO), actualUsers.get(Constants.ZERO));
    }

    @Test
    public void testUnlockUser() {
        //given
        User userToUnlock = TestDataProvider.getUser();
        userToUnlock.setIsBlocked(Boolean.TRUE);
        User user = TestDataProvider.getUser();
        user.setIsBlocked(Constants.BOOLEAN_FALSE);
        user.setInvalidLoginAttempts(Constants.ZERO);
        user.setActive(Constants.BOOLEAN_TRUE);
        user.setBlockedDate(null);
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO();

        //when
        when(userRepository.findByIdAndIsDeletedFalse(commonRequestDTO.getId())).thenReturn(userToUnlock);
        when(userRepository.save(user)).thenReturn(user);

        //then
        Boolean isUserUnlocked = userService.unlockUser(commonRequestDTO);
        assertNotNull(isUserUnlocked);
    }

    @Test
    public void unlockUserExceptions() {
        //given
        User userToUnlock = TestDataProvider.getUser();
        userToUnlock.setIsBlocked(Boolean.FALSE);
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO();
        commonRequestDTO.setId(null);
        CommonRequestDTO secondCommonRequestDTO = TestDataProvider.getCommonRequestDTO();
        secondCommonRequestDTO.setId(TestConstants.TWO);
        CommonRequestDTO thirdCommonRequestDTO = TestDataProvider.getCommonRequestDTO();

        //when
        when(userRepository.findByIdAndIsDeletedFalse(TestConstants.TWO)).thenReturn(null);
        when(userRepository.findByIdAndIsDeletedFalse(thirdCommonRequestDTO.getId())).thenReturn(userToUnlock);

        //then
        assertThrows(DataNotAcceptableException.class, () -> userService.unlockUser(commonRequestDTO));
        assertThrows(DataNotFoundException.class, () -> userService.unlockUser(secondCommonRequestDTO));
        assertThrows(BadRequestException.class, () -> userService.unlockUser(thirdCommonRequestDTO));
    }
}