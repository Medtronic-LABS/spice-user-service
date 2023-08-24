package com.mdtlabs.coreplatform.userservice.service;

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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.exception.InvalidPathException;
import com.mdtlabs.coreplatform.common.model.entity.Site;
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
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.exception.Validation;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrUserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.RoleDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.SiteListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CultureRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.PaginateDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserSuperAdminDto;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.repository.TimezoneRepository;
import com.mdtlabs.coreplatform.common.service.UserTokenService;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.DateUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.userservice.CfrApiInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.service.impl.OrganizationServiceImpl;
import com.mdtlabs.coreplatform.userservice.service.impl.UserServiceImpl;
import com.mdtlabs.coreplatform.userservice.util.TestConstants;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;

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
class UserServiceTest {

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

    @Mock
    private DateUtil dateUtil;

    @Mock
    private CfrApiInterface cfrApiInterface;

    private static MockedStatic<CommonUtil> commonUtil;
    private static MockedStatic<UserSelectedTenantContextHolder> userSelectedTenantContextHolder;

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
    void toVerifyAddUser() {
        //given
        User user = new User();
        user.setId(TestConstants.ZERO);
        user.setRoles(TestDataProvider.getRolesSet());
        user.setUsername(TestConstants.USER_NAME);

        //when
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(user.getUsername())).thenReturn(null);
        when(userRepository.save(user)).thenReturn(user);
        when(userRepository.getUserByUsername(TestConstants.USER_NAME, Boolean.TRUE)).thenReturn(null);

        //then
        User userResponse = userService.addUser(user);
        Assertions.assertEquals(user.getUsername(), userResponse.getUsername());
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
        User newUser = null;
        User existingUser = TestDataProvider.getUser();
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setEmail(" ");
        CommonRequestDTO commonRequestDTO = new CommonRequestDTO();
        Map<String, String> userInfo = new HashMap<>();

        //when
        when(userRepository.findByIdAndIsDeletedFalse(TestConstants.TWO)).thenReturn(newUser);
        when(userRepository.findByIdAndIsDeletedFalse(TestConstants.FIVE)).thenReturn(existingUser);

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
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.changeSiteUserPassword(null, TestConstants.PASSWORD);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.changeSiteUserPassword(TestConstants.ONE, null);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.changeSiteUserPassword(TestConstants.TWO, TestConstants.PASSWORD);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.changeSiteUserPassword(TestConstants.FIVE, TestConstants.PASSWORD);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.resetUserPassword(TestConstants.TOKEN, userInfo);
        });
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.setUserPassword(TestConstants.TOKEN, userInfo);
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

        //when
        when(cfrApiInterface.deleteQuickSightUser(TestConstants.TOKEN, TestConstants.ONE,
                user.getUsername())).thenReturn(TestDataProvider.getDeleteResponse());

        //then
        boolean deletedUsers = userService.deleteUserById(TestConstants.ONE);
        TestDataProvider.cleanUp();
        Assertions.assertEquals(Boolean.TRUE, deletedUsers);
        Assertions.assertNull(deletedUser);
    }

    @Test
    void testDeleteUserByIdQuickSightException() {
        //given
        User user = TestDataProvider.getUser();
        user.setRoles(Set.of(TestDataProvider.getEMRQuickSightAdminRole(), TestDataProvider.getRole()));
        User deletedUser = null;
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(userRepository.getUserById(user.getId(), Boolean.TRUE)).thenReturn(user);
        doNothing().when(userTokenService).deleteUserTokenByUserName(user.getUsername(), user.getId());
        when(userRepository.save(user)).thenReturn(deletedUser);
        when(cfrApiInterface.deleteQuickSightUser(TestConstants.TOKEN, TestConstants.ONE,
                user.getUsername())).thenThrow(SpiceValidation.class);

        //then
        assertThrows(SpiceValidation.class, () -> userService.deleteUserById(TestConstants.ONE));
        TestDataProvider.cleanUp();
    }

    @Test
    void testDeleteUserByIdUserRolesNullException() {
        //given
        MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);
        UserDTO userDTO = TestDataProvider.getUserDTO();
        userDTO.setRoles(null);
        userContextHolder.when(UserContextHolder::getUserDto).thenReturn(userDTO);

        //then
        assertThrows(SpiceValidation.class, () -> userService.deleteUserById(Constants.ONE));
        userContextHolder.close();
    }

    @Test
    void testDeleteUserByIdUserNullException() {
        //given
        User user = TestDataProvider.getUser();
        user.setRoles(Set.of(TestDataProvider.getEMRQuickSightAdminRole(), TestDataProvider.getRole()));
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(userRepository.getUserById(user.getId(), Boolean.TRUE)).thenReturn(null);
        Assertions.assertEquals(Boolean.FALSE, userService.deleteUserById(Constants.ONE));

        //then
        TestDataProvider.cleanUp();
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
    void testGetUserDetailsById() {
        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.getUserDetailsById(TestConstants.ONE)).thenReturn(user);

        //then
        User response = userService.getUserDetailsById(TestConstants.ONE);
        Assertions.assertEquals(TestConstants.FIRST_NAME, response.getFirstName());
        Assertions.assertNotNull(response);
    }

    @Test
    void testGetUserDetailsByIdWithNull() {
        //when
        when(userRepository.getUserDetailsById(TestConstants.ONE)).thenReturn(null);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            userService.getUserDetailsById(TestConstants.ONE);
        });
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
        when(userRepository.findUsersByTenantIds(tenantIds, Boolean.TRUE)).thenReturn(users);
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
        when(userRepository.findUsersByTenantIds(tenantIds, Boolean.TRUE)).thenReturn(null);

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
        when(userRepository.getUserByUsername(TestConstants.USER_NAME, Boolean.TRUE)).thenReturn(null);

        //then
        Boolean booleanResponse = userService.forgotPassword(TestConstants.USER_NAME, null, Boolean.TRUE,
                Constants.SPICE);
        Assertions.assertEquals(Boolean.TRUE, booleanResponse);
    }

    @Test
    void BadCredentialsException() {
        //given
        User user = new User();
        user.setId(TestConstants.ONE);
        user.setPassword(TestConstants.PASSWORD);
        user.setFirstName(TestConstants.FIRST_NAME);
        user.setLastName(TestConstants.LAST_NAME);
        user.setPhoneNumber(TestConstants.PHONE_NUMBER);
        user.setUsername(TestConstants.USER_NAME);
        user.setForgetPasswordCount(Constants.ONE);
        user.setForgetPasswordTime(new Date());
        user.setInvalidLoginAttempts(Constants.ONE);
        user.setTenantId(TestConstants.FIVE);
        user.setCountryCode(TestConstants.COUNTRY_CODE);
        user.setIsBlocked(Boolean.TRUE);
        Date forgotPasswordTime = DateUtil.formatDate(user.getForgetPasswordTime());
        Date currentDate = DateUtil.formatDate(new Date());
        long getDateDiffInMinutes = DateUtil.getDateDiffInMinutes(forgotPasswordTime, currentDate);
        ReflectionTestUtils.setField(userService, "forgotPasswordtimeLimitInMinutes", 99999999);
        //when
        when(userRepository.save(user)).thenReturn(user);

        //then
        assertThrows(BadCredentialsException.class, () -> {
            userService.forgotPassword(TestConstants.USER_NAME, user, Boolean.TRUE, Constants.SPICE);
        });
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
        User user = new User();
        user.setId(TestConstants.ONE);
        user.setPassword(TestConstants.PASSWORD);
        Map<String, String> userInfo = new HashMap<>();
        userInfo.put(FieldConstants.PASSWORD, TestConstants.PASSWORD);

        //when
        when(userRepository.findByIdAndIsActiveTrue(commonRequestDTO.getId())).thenReturn(null);
        when(userRepository.findByForgetPasswordToken(TestConstants.TOKEN)).thenReturn(null);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            userService
                    .deleteOrganizationUser(commonRequestDTO);
        });
        assertThrows(DataNotFoundException.class, () -> {
            userService.resetUserPassword(TestConstants.TOKEN, userInfo);
        });
    }

    @Test
    void testSetUserPassword() {
        //given
        Map<String, String> userInfo = new HashMap<>();
        userInfo.put(FieldConstants.PASSWORD, TestConstants.PASSWORD);

        //when
        when(userRepository.findByForgetPasswordToken(TestConstants.TOKEN)).thenReturn(null);

        //then
        assertThrows(DataNotFoundException.class, () -> {
            userService.setUserPassword(TestConstants.TOKEN, userInfo);
        });
    }

    @Test
    void testValidateUser() {
        //given
        RequestDTO requestData = TestDataProvider.getRequestDTO();
        requestData.setIgnoreTenantId(TestConstants.ONE);
        User user = TestDataProvider.getUser();
        UserListDTO userDTO = TestDataProvider.getUserListDTO();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_ACCOUNT_ADMIN);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        userDTO.setRoles(roles);
        UserDTO loggedUserDTO = TestDataProvider.getUserDTO();
        loggedUserDTO.setId(TestConstants.ONE);
        loggedUserDTO.setRoles(Set.of(TestDataProvider.getRole()));
        loggedUserDTO.setIsSuperUser(Boolean.FALSE);
        loggedUserDTO.setTenantId(TestConstants.ONE);
        MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);

        //when
        userContextHolder.when(UserContextHolder::getUserDto).thenReturn(loggedUserDTO);
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        when(modelMapper.map(user, UserListDTO.class)).thenReturn(userDTO);
        //then
        UserListDTO userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse .getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(user);

        //given
        requestData.setIgnoreTenantId(null);
        requestData.setParentOrganizationId(TestConstants.ONE);
        //then
        userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse.getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(user);
        userContextHolder.close();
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
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_ACCOUNT_ADMIN);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        UserListDTO userDTO = TestDataProvider.getUserListDTO();
        userDTO.setRoles(roles);
        UserDTO loggedUserDTO = TestDataProvider.getUserDTO();
        loggedUserDTO.setId(TestConstants.ONE);
        loggedUserDTO.setRoles(Set.of(TestDataProvider.getRole()));
        loggedUserDTO.setIsSuperUser(Boolean.FALSE);
        loggedUserDTO.setTenantId(TestConstants.ONE);
        MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);

        //when
        userContextHolder.when(UserContextHolder::getUserDto).thenReturn(loggedUserDTO);
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        doNothing().when(organizationService).validateParentOrganization(TestConstants.ONE, user);
        when(modelMapper.map(user, UserListDTO.class)).thenReturn(userDTO);

        //then
        UserListDTO userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse.getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(requestData);
        userContextHolder.close();
    }

    @Test
    void checkDataConflictException() {
        //given
        RequestDTO requestData = new RequestDTO();
        requestData.setUserId(TestConstants.ONE);
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setNewPassword(TestConstants.PASSWORD);
        User user = TestDataProvider.getUser();
        UserDTO userDTO = TestDataProvider.getUserDTO();
        //when
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);
        //then
        assertNotNull(requestData);
        assertThrows(DataConflictException.class, () -> userService.validateUser(requestData));

        //given
        requestData.setParentOrganizationId(5L);
        requestData.setIgnoreTenantId(TestConstants.ONE);
        //then
        assertNotNull(requestData);
        assertThrows(DataConflictException.class, () -> userService.validateUser(requestData));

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
        when(userRepository.findUsersByTenantIds(tenantIds, Boolean.TRUE)).thenReturn(users);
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
        when(userRepository.findUsersByTenantIds(tenantIds, Boolean.TRUE)).thenReturn(users);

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
     void testUnlockUser() {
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
     void unlockUserExceptions() {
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

    @Test
    void testChangeSiteUserPassword() {
        //given
        Organization organization = new Organization();
        organization.setId(TestConstants.ONE);
        organization.setFormName(Constants.SITE);
        User user = new User();
        user.setId(TestConstants.ONE);
        user.setPassword(TestConstants.PASSWORD);
        user.setOrganizations(Set.of(organization));

        //when
        when(userRepository.findByIdAndIsDeletedFalse(TestConstants.ONE)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.changeSiteUserPassword(TestConstants.ONE, TestConstants.PASSWORD);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void testCreateSuperAdmin() {
        //given
        User user = new User();
        user.setUsername(TestConstants.USER_NAME);
        List<User> userList = new ArrayList<User>();
        userList.add(user);
        List<String> requestUsers = new ArrayList<String>();
        requestUsers.add(TestConstants.USER_NAME);
        Role role = TestDataProvider.getRole();

        //when
        when(roleService.getRolesByName(List.of(Constants.ROLE_SUPER_ADMIN))).thenReturn(Set.of(role));
        when(userRepository.saveAll(userList)).thenReturn(userList);
        when(userRepository.getUserByUsername(TestConstants.USER_NAME, Boolean.TRUE)).thenReturn(null);

        //then
        userService.createSuperAdmin( userList);
        verify(userRepository, atLeastOnce()).saveAll(userList);
    }

    @Test
    void testSearchUser() {
        //given
        TestDataProvider.init();
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDTO();
        searchRequestDTO.setUserType("user");
        Organization organization = TestDataProvider.getOrganization();
        Map<String, List<Long>> childIds = TestDataProvider.getChildIds();
        List<User> usersList = TestDataProvider.getUsers();
        Page<User> users = new PageImpl<>(usersList);
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN,
                Sort.by(Constants.UPDATED_AT).descending());
        UserListDTO userListDTO = TestDataProvider.getUserListDTO();

        //when
        TestDataProvider.getStaticMockValidation(TestConstants.SEARCH_TERM);
        when(organizationService.getOrganizationById(TestConstants.ONE)).thenReturn(organization);
        when(organizationService.getChildOrganizations(TestConstants.ONE, organization.getFormName()))
                .thenReturn(childIds);
        when(userRepository.searchUsersByTenantIds(List.of(TestConstants.ONE), TestConstants.SEARCH_TERM,
                searchRequestDTO.getUserType(), null, pageable)).thenReturn(null);

        //then
        ResponseListDTO<UserListDTO> responseListDTO = userService.searchUser(searchRequestDTO);
        TestDataProvider.cleanUp();
        assertNotNull(responseListDTO);
    }

    @Test
    void toVerifySearchUser() {
        //given
        TestDataProvider.init();
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDTO();

        //when
        TestDataProvider.getStaticMockValidationFalse(TestConstants.SEARCH_TERM);

        //then
        ResponseListDTO<UserListDTO> responseListDTO = userService.searchUser(searchRequestDTO);
        TestDataProvider.cleanUp();
        assertNotNull(responseListDTO);
    }

    @Test
    void searchUser() {
        //given
        TestDataProvider.init();
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDTO();
        searchRequestDTO.setUserType("user");
        Organization organization = TestDataProvider.getOrganization();
        Map<String, List<Long>> childIds = TestDataProvider.getChildIds();
        List<User> usersList = TestDataProvider.getUsers();
        Page<User> users = new PageImpl<>(usersList);
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN,
                Sort.by(Constants.UPDATED_AT).descending());
        List<UserListDTO> userListDTO = List.of(TestDataProvider.getUserListDTO());

        //when
        TestDataProvider.getStaticMockValidation(TestConstants.SEARCH_TERM);
        when(organizationService.getOrganizationById(TestConstants.ONE)).thenReturn(organization);

        when(organizationService.getChildOrganizations(TestConstants.ONE, organization.getFormName()))
                .thenReturn(childIds);
        when(userRepository.searchUsersByTenantIds(List.of(TestConstants.ONE, TestConstants.TWO, TestConstants.ONE),
                TestConstants.SEARCH_TERM,
                searchRequestDTO.getUserType(), null, pageable)).thenReturn(users);
        when(modelMapper.map(users.stream().toList(),
                new com.google.common.reflect.TypeToken<List<UserListDTO>>(){}.getType())).thenReturn(userListDTO);

        //then
        ResponseListDTO<UserListDTO> responseListDTO = userService.searchUser(searchRequestDTO);
        TestDataProvider.cleanUp();
        assertNotNull(responseListDTO);
    }

    @Test
    void testGetLockedUsers() {
        //given
        TestDataProvider.init();
        RequestDTO requestObject = TestDataProvider.getRequestDTO();
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN,
                Sort.by(Constants.UPDATED_AT).descending());
        Organization organization = TestDataProvider.getOrganization();
        Map<String, List<Long>> childIds = TestDataProvider.getChildIds();
        List<User> users = TestDataProvider.getUsers();
        Page<User> userPage = new PageImpl<>(users);
        UserOrganizationDTO userOrganizationDTO = TestDataProvider.getUserOrganizationDTO();

        //when
        TestDataProvider.getStaticMockValidation(TestConstants.SEARCH_TERM);
        when(organizationService.getOrganizationById(TestConstants.ONE)).thenReturn(organization);
        when(organizationService.getChildOrganizations(TestConstants.ONE, organization.getFormName()))
                .thenReturn(childIds);
        when(userRepository.getLockedUsers(TestConstants.SEARCH_TERM, List.of(TestConstants.ONE, TestConstants.TWO,
                TestConstants.ONE), pageable)).thenReturn(userPage);
        when(modelMapper.map(users,
                new com.google.common.reflect.TypeToken<List<UserOrganizationDTO>>(){}.getType()))
                .thenReturn(List.of(userOrganizationDTO));

        //then
        Map<String, Object> responseMap = userService.getLockedUsers(requestObject);
        TestDataProvider.cleanUp();
        Assertions.assertNotNull(responseMap);
    }

    @Test
    void toVerifyLockedUsers() {
        //given
        TestDataProvider.init();
        RequestDTO requestObject = TestDataProvider.getRequestDTO();

        //when
        TestDataProvider.getStaticMockValidationFalse(TestConstants.SEARCH_TERM);

        //then
        Map<String, Object> responseMap = userService.getLockedUsers(requestObject);
        TestDataProvider.cleanUp();
        Assertions.assertNotNull(responseMap);
    }

    @Test
    void getLockedUsers() {
        //given
        TestDataProvider.init();
        RequestDTO requestDTO = new RequestDTO();
        requestDTO.setSearchTerm(TestConstants.SEARCH_TERM);
        requestDTO.setUserId(TestConstants.ONE);
        requestDTO.setEmail(TestConstants.USER_NAME);
        requestDTO.setNewPassword(TestConstants.PASSWORD);
        Pageable pageable = PageRequest.of(Constants.ZERO,
                TestConstants.TEN, Sort.by(Constants.UPDATED_AT).descending());
        List<User> users = TestDataProvider.getUsers();
        Page<User> userPage = new PageImpl<>(users);
        UserOrganizationDTO userOrganizationDTO = TestDataProvider.getUserOrganizationDTO();

        //when
        TestDataProvider.getStaticMockValidation(TestConstants.SEARCH_TERM);
        when(userRepository.getBlockedUsers(TestConstants.SEARCH_TERM, pageable)).thenReturn(userPage);
        when(userRepository.getBlockedUsersCount(TestConstants.SEARCH_TERM)).thenReturn(Constants.ONE);
        when(modelMapper.map(users,
                new com.google.common.reflect.TypeToken<List<UserOrganizationDTO>>(){}.getType()))
                .thenReturn(List.of(userOrganizationDTO));

        //then
        Map<String, Object> responseMap = userService.getLockedUsers(requestDTO);
        TestDataProvider.cleanUp();
        Assertions.assertNotNull(responseMap);
    }

    @Test
    void testGetUserRolesByUserId() {
        //given
        Long userId = TestConstants.ONE;
        Set<Role> roles = TestDataProvider.getRolesSet();
        RoleDTO roleDTO = new RoleDTO();
        roleDTO.setId(TestDataProvider.getRole().getId());
        roleDTO.setName(TestDataProvider.getRole().getName());
        roleDTO.setCreatedAt(TestDataProvider.getRole().getCreatedAt());
        roleDTO.setUpdatedAt(TestDataProvider.getRole().getUpdatedAt());
        List<RoleDTO> rolesDTOs = List.of(roleDTO);

        //when
        when(userRepository.findRolesById(userId)).thenReturn(roles);

        //then
        List<RoleDTO> actualRoles = userService.getUserRolesByUserId(userId);
        assertFalse(actualRoles.isEmpty());
        assertEquals(rolesDTOs, actualRoles);
    }

    @Test
    void testGetUserRolesByUserIdEmpty() {
        //given
        Long userId = TestConstants.ONE;
        Set<Role> emptyRoles = new HashSet<>();

        //when
        when(userRepository.findRolesById(userId)).thenReturn(emptyRoles);

        //then
        List<RoleDTO> actualRoles = userService.getUserRolesByUserId(userId);
        assertTrue(actualRoles.isEmpty());
    }

    @Test
    void testGetUserList() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        Map<String, Object> userListMap = TestDataProvider.getUsersMap();
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(cfrApiInterface.getUserList(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                cfrRequestDTO)).thenReturn(new ResponseEntity<>(userListMap, HttpStatus.OK));

        //then
        Map<String, Object> actual = userService.getUserList(cfrRequestDTO);
        assertEquals(userListMap, actual);
        TestDataProvider.cleanUp();
    }

    @Test
    void testGetSiteList() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        List<SiteListDTO> siteListDTOs = TestDataProvider.getSiteListDTOs();
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(cfrApiInterface.getSiteList(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                cfrRequestDTO)).thenReturn(new ResponseEntity<>(siteListDTOs, HttpStatus.OK));

        //then
        userService.getSiteList(cfrRequestDTO);
        List<SiteListDTO> actual = cfrApiInterface.getSiteList(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), cfrRequestDTO).getBody();
        assertEquals(siteListDTOs, actual);
        TestDataProvider.cleanUp();
    }

    @Test
    void testAssignRole() {
        //given
        CfrRequestDTO cfrRequestDTO = new CfrRequestDTO();
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        doNothing().when(cfrApiInterface).assignRole(TestConstants.TOKEN, TestConstants.ONE,
                cfrRequestDTO);

        //then
        userService.assignRole(cfrRequestDTO);
        verify(cfrApiInterface, atLeastOnce()).assignRole(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), cfrRequestDTO);
        TestDataProvider.cleanUp();
    }

    @Test
    void addUsers() {
        //given
        List<User> users = TestDataProvider.getUsers();
        List<String> userNames = null;
        //when
        when(userRepository.saveAll(users)).thenReturn(users);
        //then
        userService.addUsers(users, userNames);
        verify(userRepository, atLeastOnce()).saveAll(users);

        //given
        userNames = List.of(TestConstants.NAME);
        //then
        userService.addUsers(users, userNames);
        verify(userRepository, atLeastOnce()).saveAll(users);

        //given
        userNames = List.of(TestConstants.USER_NAME);
        //then
        userService.addUsers(users, userNames);
        verify(userRepository, atLeastOnce()).saveAll(users);
    }

    @Test
    void updateCulture() {
        //given
        CultureRequestDTO requestDTO = TestDataProvider.getCultureRequestDTO();
        User user = TestDataProvider.getUser();
        user.setCultureId(requestDTO.getCultureId());

        //when
        when(userRepository.findById(requestDTO.getUserId())).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.updateCulture(requestDTO);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void updatePasswordTest() {
        //given
        RequestDTO request = TestDataProvider.getRequestDTO();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        request.setOldPassword("testOldPassword");
        request.setNewPassword("testNewPassword");
        request.setUsername(TestConstants.USER_NAME);
        User user = TestDataProvider.getUser();
        user.setPassword("testOldPassword");
        //when
        when(userRepository.getUserByUsername(request.getUsername(), Boolean.TRUE)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        //then
        userService.changeAdminPassword(request);
        verify(userRepository, atLeastOnce()).save(user);
        TestDataProvider.cleanUp();
    }

    @Test
    void updatePasswordNullTest() {
        //given
        RequestDTO request = TestDataProvider.getRequestDTO();
        //then
        request.setOldPassword("testOldPassword");
        request.setNewPassword("testNewPassword");
        request.setUsername(null);
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.changeAdminPassword(request);
        });

        //then
        request.setOldPassword("testOldPassword");
        request.setNewPassword(null);
        request.setUsername("username");
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.changeAdminPassword(request);
        });

        //then
        request.setOldPassword(null);
        request.setNewPassword("testNewPassword");
        request.setUsername("username");
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.changeAdminPassword(request);
        });
    }

    @Test
    void updatePasswordUserNullTest() {
        //given
        RequestDTO request = TestDataProvider.getRequestDTO();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        request.setOldPassword("testOldPassword");
        request.setNewPassword("testNewPassword");
        request.setUsername(TestConstants.USER_NAME);
        //when
        when(userRepository.getUserByUsername(request.getUsername(), Boolean.TRUE)).thenReturn(null);
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.changeAdminPassword(request);
        });
        TestDataProvider.cleanUp();
    }

    @Test
    void updatePasswordMismatchUsername() {
        //given
        RequestDTO request = TestDataProvider.getRequestDTO();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        request.setOldPassword("testOldPassword");
        request.setNewPassword("testNewPassword");
        request.setUsername("Test");
        //when
        when(userRepository.getUserByUsername(request.getUsername(), Boolean.TRUE)).thenReturn(null);
        assertThrows(Validation.class, () -> {
            userService.changeAdminPassword(request);
        });
        TestDataProvider.cleanUp();
    }

    @Test
    void updatePasswordUserPasswordTest() {
        //given
        RequestDTO request = TestDataProvider.getRequestDTO();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        request.setOldPassword("testOldPassword");
        request.setNewPassword("testNewPassword");
        request.setUsername(TestConstants.USER_NAME);
        User user = TestDataProvider.getUser();
        user.setPassword("test1OldPassword");
        //when
        when(userRepository.getUserByUsername(request.getUsername(), Boolean.TRUE)).thenReturn(user);
        assertThrows(DataConflictException.class, () -> {
            userService.changeAdminPassword(request);
        });
        TestDataProvider.cleanUp();
    }

    @Test
    void updatePasswordUserNewPasswordTest() {
        //given
        RequestDTO request = TestDataProvider.getRequestDTO();
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        request.setOldPassword("testOldPassword");
        request.setNewPassword("testOldPassword");
        request.setUsername(TestConstants.USER_NAME);
        User user = TestDataProvider.getUser();
        user.setPassword("testOldPassword");
        //when
        when(userRepository.getUserByUsername(request.getUsername(), Boolean.TRUE)).thenReturn(user);
        assertThrows(SpiceValidation.class, () -> {
            userService.changeAdminPassword(request);
        });
        TestDataProvider.cleanUp();
    }

    @Test
    void testSiteAdminLockedUsers() {
        //given
        RequestDTO requestDTO = TestDataProvider.getRequestDTO();
        requestDTO.setSearchTerm("");
        requestDTO.setRoleType(Constants.ROLE_SITE_ADMIN);
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN,
                Sort.by(Constants.UPDATED_AT).descending());

        UserDTO userDTO = TestDataProvider.getUserDTO();
        userDTO.setId(20l);

        User user = TestDataProvider.getUser();
        user.setId(20l);
        Organization organization = TestDataProvider.getOrganization();
        user.setOrganizations(Set.of(organization));
        user.setTimezone(new Timezone());
        List<Long> ids = user.getOrganizations().stream().map(org -> org.getId()).toList();
        UserListDTO userList = TestDataProvider.getUserListDTO(user);
        List<User> users = TestDataProvider.getUsers();
        Page<User> userPage = new PageImpl<>(users);
        List<UserOrganizationDTO> userOrganizationDTO = TestDataProvider.getUsersOrganizationDTO(users);
        long tenantId = TestConstants.ONE;
        String token = TestConstants.TOKEN;

        //when
        MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);
        userContextHolder.when(UserContextHolder::getUserDto).thenReturn(userDTO);
        commonUtil = mockStatic(CommonUtil.class);
        commonUtil.when(CommonUtil::getAuthToken).thenReturn(token);
        userSelectedTenantContextHolder = mockStatic(UserSelectedTenantContextHolder.class);
        userSelectedTenantContextHolder.when(UserSelectedTenantContextHolder::get).thenReturn(tenantId);
        when(CommonUtil.isValidSearchData(requestDTO.getSearchTerm(), Constants.USER_SEARCH_TERM)).thenReturn(true);
        when(modelMapper.getConfiguration()).thenReturn(new InheritingConfiguration());
        when(userRepository.getUserById(userDTO.getId(), Constants.BOOLEAN_TRUE)).thenReturn(user);
        when(modelMapper.map(user, UserListDTO.class)).thenReturn(userList);
        when(userRepository.getLockedUsers(requestDTO.getSearchTerm(), ids, pageable)).thenReturn(userPage);
        when(modelMapper.map(userPage.stream().toList(), new com.google.common.reflect.TypeToken<List<UserOrganizationDTO>>() {
        }.getType())).thenReturn(userOrganizationDTO);

        //then
        Map<String, Object> responseMap = userService.getLockedUsers(requestDTO);
        assertEquals(1l, responseMap.get(Constants.COUNT));
        assertEquals(userOrganizationDTO, responseMap.get(Constants.DATA));
        commonUtil.close();
        userSelectedTenantContextHolder.close();
        userContextHolder.close();
    }

    @Test
    void testSearchSiteUser() {
        //given
        TestDataProvider.init();
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDTO();
        searchRequestDTO.setUserType("site");
        searchRequestDTO.setRoleType(Constants.SITE_USERS);
        Organization organization = TestDataProvider.getOrganization();
        Map<String, List<Long>> childIds = TestDataProvider.getChildIds();
        List<User> usersList = TestDataProvider.getUsers();
        Page<User> users = new PageImpl<>(usersList);
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN,
                Sort.by(Constants.UPDATED_AT).descending());
        UserListDTO userListDTO = TestDataProvider.getUserListDTO();

        //when
        TestDataProvider.getStaticMockValidation(TestConstants.SEARCH_TERM);
        when(organizationService.getOrganizationById(TestConstants.ONE)).thenReturn(organization);
        when(organizationService.getChildOrganizations(TestConstants.ONE, organization.getFormName()))
                .thenReturn(childIds);
        when(userRepository.searchSiteUsersByTenantIds(List.of(TestConstants.ONE, TestConstants.TWO, TestConstants.ONE), TestConstants.SEARCH_TERM,
                searchRequestDTO.getUserType(), Constants.ROLE_SITE_ADMIN, pageable)).thenReturn(users);

        when(modelMapper.map(users.stream().toList(), new TypeToken<List<UserListDTO>>() {
        }.getType())).thenReturn(List.of(userListDTO));

        //then
        ResponseListDTO<UserListDTO> responseListDTO = userService.searchUser(searchRequestDTO);
        System.out.println(responseListDTO);
        assertEquals(users.getTotalElements(), responseListDTO.getTotalCount());
        assertEquals(List.of(userListDTO), responseListDTO.getData());
        TestDataProvider.cleanUp();
        assertNotNull(responseListDTO);
    }

    @Test
    void testSearchSiteAdminUser() {
        //given
        TestDataProvider.init();
        SearchRequestDTO searchRequestDTO = TestDataProvider.getSearchRequestDTO();
        searchRequestDTO.setUserType("site");
        searchRequestDTO.setRoleType(Constants.ROLE_SITE_ADMIN);
        Organization organization = TestDataProvider.getOrganization();
        Map<String, List<Long>> childIds = TestDataProvider.getChildIds();
        List<User> usersList = TestDataProvider.getUsers();
        Page<User> users = new PageImpl<>(usersList);
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN,
                Sort.by(Constants.UPDATED_AT).descending());
        UserListDTO userListDTO = TestDataProvider.getUserListDTO();

        //when
        TestDataProvider.getStaticMockValidation(TestConstants.SEARCH_TERM);
        when(organizationService.getOrganizationById(TestConstants.ONE)).thenReturn(organization);
        when(organizationService.getChildOrganizations(TestConstants.ONE, organization.getFormName()))
                .thenReturn(childIds);
        when(userRepository.searchUsersByTenantIds(List.of(TestConstants.ONE, TestConstants.TWO, TestConstants.ONE), TestConstants.SEARCH_TERM,
                searchRequestDTO.getUserType(), searchRequestDTO.getRoleType(), pageable)).thenReturn(users);

        when(modelMapper.map(users.stream().toList(), new TypeToken<List<UserListDTO>>() {
        }.getType())).thenReturn(List.of(userListDTO));

        //then
        ResponseListDTO<UserListDTO> responseListDTO = userService.searchUser(searchRequestDTO);
        assertEquals(users.getTotalElements(), responseListDTO.getTotalCount());
        assertEquals(List.of(userListDTO), responseListDTO.getData());
        TestDataProvider.cleanUp();
        assertNotNull(responseListDTO);
    }

    @Test
    void testDeleteDefaultOrganizationUser() {
        //given
        CommonRequestDTO commonRequestDTO = TestDataProvider.getCommonRequestDTO();
        commonRequestDTO.setTenantId(5l);
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.findByIdAndIsActiveTrue(commonRequestDTO.getId())).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        //then
        Boolean booleanResponse = userService.deleteOrganizationUser(commonRequestDTO);
        Assertions.assertEquals(Boolean.TRUE, booleanResponse);
    }

    @Test
    void toVerifySiteAdminValidateUser() {
        //given
        RequestDTO requestData = new RequestDTO();
        requestData.setUserId(TestConstants.ONE);
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setNewPassword(TestConstants.PASSWORD);
        requestData.setParentOrganizationId(TestConstants.FIVE);
        requestData.setIgnoreTenantId(TestConstants.ZERO);
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_ACCOUNT_ADMIN);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        UserListDTO userDTO = TestDataProvider.getUserListDTO();
        userDTO.setRoles(roles);
        UserDTO loggedUserDTO = TestDataProvider.getUserDTO();
        loggedUserDTO.setId(TestConstants.ONE);
        Role loggedUserRole = TestDataProvider.getRole();
        loggedUserRole.setName(Constants.ROLE_SITE_ADMIN);
        loggedUserDTO.setRoles(Set.of(loggedUserRole));
        loggedUserDTO.setIsSuperUser(Boolean.FALSE);
        loggedUserDTO.setTenantId(TestConstants.ONE);
        MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);

        //when
        userContextHolder.when(UserContextHolder::getUserDto).thenReturn(loggedUserDTO);
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        doNothing().when(organizationService).validateParentOrganization(TestConstants.ONE, user);
        when(modelMapper.map(user, UserListDTO.class)).thenReturn(userDTO);


        //then
        UserListDTO userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(userDTO.getFirstName(), userDTOResponse.getFirstName());
        Assertions.assertEquals(user.getUsername(), userDTO.getUsername());
        assertNotNull(requestData);
        userContextHolder.close();
    }

    @Test
    void toVerifySiteAdminValidateUserException() {
        //given
        RequestDTO requestData = new RequestDTO();
        requestData.setUserId(TestConstants.ONE);
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setNewPassword(TestConstants.PASSWORD);
        requestData.setParentOrganizationId(TestConstants.FIVE);
        requestData.setIgnoreTenantId(TestConstants.ZERO);
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_SITE_ADMIN);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        UserListDTO userDTO = TestDataProvider.getUserListDTO();
        userDTO.setRoles(roles);
        UserDTO loggedUserDTO = TestDataProvider.getUserDTO();
        loggedUserDTO.setId(TestConstants.ONE);
        Role loggedUserRole = TestDataProvider.getRole();
        loggedUserRole.setName(Constants.ROLE_SITE_ADMIN);
        loggedUserDTO.setRoles(Set.of(loggedUserRole));
        loggedUserDTO.setIsSuperUser(Boolean.FALSE);
        loggedUserDTO.setTenantId(TestConstants.ONE);
        MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);

        //when
        userContextHolder.when(UserContextHolder::getUserDto).thenReturn(loggedUserDTO);
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(requestData.getEmail()))
                .thenReturn(user);
        doNothing().when(organizationService).validateParentOrganization(TestConstants.ONE, user);
        when(modelMapper.map(user, UserListDTO.class)).thenReturn(userDTO);


        //then
        assertThrows(InvalidPathException.class, () -> {
            userService.validateUser(requestData);
        });
        userContextHolder.close();
    }

}