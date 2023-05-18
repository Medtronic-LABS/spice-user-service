package com.mdtlabs.coreplatform.userservice.service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.CfrUserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.RoleDTO;
import com.mdtlabs.coreplatform.common.model.dto.cfr.SiteListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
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
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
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

import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;
import java.security.Key;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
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

   // @Test
    void testValidateUser() {
        //given
        RequestDTO requestData = TestDataProvider.getRequestDTO();
        User user = TestDataProvider.getUser();
        UserListDTO userDTO = TestDataProvider.getUserListDTO();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_ACCOUNT_ADMIN);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        userDTO.setRoles(roles);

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

   // @Test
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
                searchRequestDTO.getUserType(), pageable)).thenReturn(null);

        //then
        ResponseListDTO responseListDTO = userService.searchUser(searchRequestDTO);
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
        ResponseListDTO responseListDTO = userService.searchUser(searchRequestDTO);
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
        UserListDTO userListDTO = TestDataProvider.getUserListDTO();

        //when
        TestDataProvider.getStaticMockValidation(TestConstants.SEARCH_TERM);
        when(organizationService.getOrganizationById(TestConstants.ONE)).thenReturn(organization);

        when(organizationService.getChildOrganizations(TestConstants.ONE, organization.getFormName()))
                .thenReturn(childIds);
        when(userRepository.searchUsersByTenantIds(List.of(TestConstants.ONE, TestConstants.TWO, TestConstants.ONE),
                TestConstants.SEARCH_TERM,
                searchRequestDTO.getUserType(), pageable)).thenReturn(users);
        when(modelMapper.map(users.stream().toList(),
                new com.google.common.reflect.TypeToken<List<UserListDTO>>(){}.getType())).thenReturn(userListDTO);

        //then
        ResponseListDTO responseListDTO = userService.searchUser(searchRequestDTO);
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
        UserOrganizationDTO userOrganizationDTO = TestDataProvider.getUserOrganizationDTO();

        //when
        TestDataProvider.getStaticMockValidation(TestConstants.SEARCH_TERM);
        when(organizationService.getOrganizationById(TestConstants.ONE)).thenReturn(organization);
        when(organizationService.getChildOrganizations(TestConstants.ONE, organization.getFormName()))
                .thenReturn(childIds);
        when(userRepository.getLockedUsers(TestConstants.SEARCH_TERM, List.of(TestConstants.ONE, TestConstants.TWO,
                TestConstants.ONE), pageable)).thenReturn(users);
        when(modelMapper.map(users,
                new com.google.common.reflect.TypeToken<List<UserOrganizationDTO>>(){}.getType()))
                .thenReturn(List.of(userOrganizationDTO));
        when(userRepository.getLockedUsersCount(TestConstants.SEARCH_TERM,
                List.of(TestConstants.ONE, TestConstants.TWO, TestConstants.ONE))).thenReturn(Constants.ONE);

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
        UserOrganizationDTO userOrganizationDTO = TestDataProvider.getUserOrganizationDTO();

        //when
        TestDataProvider.getStaticMockValidation(TestConstants.SEARCH_TERM);
        when(userRepository.getBlockedUsers(TestConstants.SEARCH_TERM, pageable)).thenReturn(users);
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
    void testGetUserListEmpty() {
        //given
        CfrRequestDTO emptyCfrRequestDTO = new CfrRequestDTO();

        //then
        assertThrows(BadRequestException.class, () -> userService.getUserList(emptyCfrRequestDTO));
    }

    @Test
    void testGetUserList() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        Map<String, Object> userMap = TestDataProvider.getUserMap();
        Page<Map<String, Object>> users = new PageImpl<>(List.of(userMap));
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN, Sort.by(Constants.UPDATED_AT)
                .descending());
        //when
        when(userRepository.findUsers(cfrRequestDTO.getCountryId(), cfrRequestDTO.getSearchTerm().strip()
                .toLowerCase(), pageable)).thenReturn(users);
        //then
        Map<String, Object> actualResult = userService.getUserList(cfrRequestDTO);
        assertFalse(actualResult.isEmpty());

        //given
        userMap.replace("applicationName", Constants.EMPTY);
        users = new PageImpl<>(List.of(userMap));
        //when
        when(userRepository.findUsers(cfrRequestDTO.getCountryId(), cfrRequestDTO.getSearchTerm().strip()
                .toLowerCase(), pageable)).thenReturn(users);
        //then
        actualResult = userService.getUserList(cfrRequestDTO);
        assertFalse(actualResult.isEmpty());

        //given
        User user = new User();
        user.setRoles(Set.of());
        userMap.replace("user", user);
        users = new PageImpl<>(List.of(userMap));
        //when
        when(userRepository.findUsers(cfrRequestDTO.getCountryId(), cfrRequestDTO.getSearchTerm().strip()
                .toLowerCase(), pageable)).thenReturn(users);
        //then
        actualResult = userService.getUserList(cfrRequestDTO);
        assertFalse(actualResult.isEmpty());

        //given
        cfrRequestDTO.setSearchTerm(null);
        userMap.remove("applicationName");
        users = new PageImpl<>(List.of(userMap));
        //when
        when(userRepository.findUsers(cfrRequestDTO.getCountryId(), null, pageable)).thenReturn(users);
        //then
        actualResult = userService.getUserList(cfrRequestDTO);
        assertFalse(actualResult.isEmpty());

        //given
        cfrRequestDTO.setSearchTerm(Constants.EMPTY);
        userMap.remove("user");
        Page<Map<String, Object>> emptyUsers = new PageImpl<>(List.of(userMap));
        //when
        when(userRepository.findUsers(cfrRequestDTO.getCountryId(), null, pageable)).thenReturn(emptyUsers);
        //then
        actualResult = userService.getUserList(cfrRequestDTO);
        List<CfrUserListDTO> resultData = (List<CfrUserListDTO>) actualResult.get(Constants.DATA);
        assertFalse(resultData.isEmpty());
    }

    @Test
    void testGetUserListByRegion() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        Map<String, Object> userMap = TestDataProvider.getUserMap();
        userMap.replace("applicationName", Constants.REGION);
        Page<Map<String, Object>> users = new PageImpl<>(List.of(userMap));
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN, Sort.by(Constants.UPDATED_AT)
                .descending());

        //when
        when(userRepository.findUsers(cfrRequestDTO.getCountryId(), cfrRequestDTO.getSearchTerm().strip()
                .toLowerCase(), pageable)).thenReturn(users);

        //then
        Map<String, Object> actualResult = userService.getUserList(cfrRequestDTO);
        assertFalse(actualResult.isEmpty());
    }

    @Test
    void testGetUserListByAccount() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        Map<String, Object> userMap = TestDataProvider.getUserMap();
        userMap.replace("applicationName", Constants.ACCOUNT);
        Page<Map<String, Object>> users = new PageImpl<>(List.of(userMap));
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN, Sort.by(Constants.UPDATED_AT)
                .descending());

        //when
        when(userRepository.findUsers(cfrRequestDTO.getCountryId(), cfrRequestDTO.getSearchTerm().strip()
                .toLowerCase(), pageable)).thenReturn(users);

        //then
        Map<String, Object> actualResult = userService.getUserList(cfrRequestDTO);
        assertFalse(actualResult.isEmpty());
    }

    @Test
    void testGetUserListByOperatingUnit() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        Map<String, Object> userMap = TestDataProvider.getUserMap();
        userMap.replace("applicationName", Constants.OPERATING_UNIT);
        Page<Map<String, Object>> users = new PageImpl<>(List.of(userMap));
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN, Sort.by(Constants.UPDATED_AT)
                .descending());

        //when
        when(userRepository.findUsers(cfrRequestDTO.getCountryId(), cfrRequestDTO.getSearchTerm().strip()
                .toLowerCase(), pageable)).thenReturn(users);

        //then
        Map<String, Object> actualResult = userService.getUserList(cfrRequestDTO);
        assertFalse(actualResult.isEmpty());
    }

    @Test
    void testGetUserListBySite() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        Map<String, Object> userMap = TestDataProvider.getUserMap();
        userMap.replace("applicationName", Constants.SITE);
        Page<Map<String, Object>> users = new PageImpl<>(List.of(userMap));
        Pageable pageable = PageRequest.of(Constants.ZERO, TestConstants.TEN, Sort.by(Constants.UPDATED_AT)
                .descending());

        //when
        when(userRepository.findUsers(cfrRequestDTO.getCountryId(), cfrRequestDTO.getSearchTerm().strip()
                .toLowerCase(), pageable)).thenReturn(users);

        //then
        Map<String, Object> actualResult = userService.getUserList(cfrRequestDTO);
        assertFalse(actualResult.isEmpty());
    }

    @Test
    void testGetSiteList() {
        //given
        CfrRequestDTO emptyCfrRequestDTO = new CfrRequestDTO();
        //then
        assertThrows(BadRequestException.class, () -> userService.getSiteList(emptyCfrRequestDTO));

        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        List<Map<String, Object>> emptySiteList = new ArrayList<>();
        //when
        when(userRepository.findSiteListByUserId(cfrRequestDTO.getId())).thenReturn(emptySiteList);
        //then
        List<SiteListDTO> actualResult = userService.getSiteList(cfrRequestDTO);
        assertNull(actualResult);
    }

    @Test
    void testAssignRoleEmpty() {
        //given
        CfrRequestDTO emptyCfrRequestDTO = new CfrRequestDTO();
        //then
        assertThrows(BadRequestException.class, () -> userService.assignRole(emptyCfrRequestDTO));

        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        String roleName = Constants.ROLE_EMR_REGION_ADMIN;
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(roleName);
        Set<Role> roles = TestDataProvider.getRolesSet();
        roles.add(role);
        user.setRoles(roles);
        Map<String, Object> userApplication = Map.of("user", user,
                "applicationName", TestConstants.APPLICATION_NAME);
        //when
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(roleName)).thenReturn(role);
        when(userRepository.save(user)).thenReturn(user);
        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void testAssignEMRRegionAdminRole() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        String roleName = Constants.ROLE_EMR_REGION_ADMIN;
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(roleName);
        Set<Role> roles = TestDataProvider.getRolesSet();
        roles.add(role);
        user.setRoles(roles);
        Map<String, Object> userApplication = Map.of("user", user, "applicationName", Constants.REGION);

        //when
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(roleName)).thenReturn(role);
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void testAssignEMRAccountAdminRole() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        String roleName = Constants.ROLE_EMR_ACCOUNT_ADMIN;
        role.setName(roleName);
        Set<Role> roles = TestDataProvider.getRolesSet();
        roles.add(role);
        user.setRoles(roles);
        Map<String, Object> userApplication = Map.of("user", user, "applicationName", Constants.ACCOUNT);

        //when
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(roleName)).thenReturn(role);
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void testAssignEMROperatingUnitAdminRole() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        String roleName = Constants.ROLE_EMR_OPERATING_UNIT_ADMIN;
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(roleName);
        Set<Role> roles = TestDataProvider.getRolesSet();
        roles.add(role);
        user.setRoles(roles);
        Map<String, Object> userApplication = Map.of("user", user, "applicationName", Constants.OPERATING_UNIT);

        //when
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(roleName)).thenReturn(role);
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void testAssignEMRSiteAdminRole() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        String roleName = Constants.ROLE_EMR_SITE_ADMIN;
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(roleName);
        Set<Role> roles = TestDataProvider.getRolesSet();
        roles.add(role);
        user.setRoles(roles);
        Map<String, Object> userApplication = Map.of("user", user, "applicationName", Constants.SITE);
        //when
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(roleName)).thenReturn(role);
        when(organizationService.getOrganizationsByIds(List.of(TestConstants.ONE)))
                .thenReturn(TestDataProvider.getAllOrganization());
        when(userRepository.save(user)).thenReturn(user);
        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);

        //given
        cfrRequestDTO.setSiteTenants(null);
        //when
        when(organizationService.getOrganizationsByIds(new ArrayList<>()))
                .thenReturn(TestDataProvider.getAllOrganization());
        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void testAssignEMRQuicksightAdminRole() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        cfrRequestDTO.setIsQuicksightRoleAssign(Constants.BOOLEAN_TRUE);
        String roleName = Constants.ROLE_EMR_QUICKSIGHT_ADMIN;
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(roleName);
        Set<Role> roles = TestDataProvider.getRolesSet();
        roles.add(role);
        user.setRoles(roles);
        Map<String, Object> userApplication = Map.of("user", user, "applicationName",
                TestConstants.APPLICATION_NAME);
        TestDataProvider.init();

        //when
        TestDataProvider.getStaticMock();
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(roleName)).thenReturn(role);
        when(userRepository.save(user)).thenReturn(user);
        when(cfrApiInterface.registerQuicksightUserByUsername(TestConstants.TOKEN,
                TestConstants.ONE, user.getUsername())).thenReturn(new ResponseEntity<>(HttpStatus.OK));

        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);
        TestDataProvider.cleanUp();
    }

    @Test
    void testRemoveEMRQuicksightAdminRole() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        cfrRequestDTO.setIsQuicksightRoleRemove(Constants.BOOLEAN_TRUE);
        String roleName = Constants.ROLE_EMR_QUICKSIGHT_ADMIN;
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(roleName);
        Set<Role> roles = TestDataProvider.getRolesSet();
        roles.add(role);
        user.setRoles(roles);
        Map<String, Object> userApplication = Map.of("user", user, "applicationName",
                TestConstants.APPLICATION_NAME);
        TestDataProvider.init();
        //when
        TestDataProvider.getStaticMock();
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(roleName)).thenReturn(role);
        when(userRepository.save(user)).thenReturn(user);
        when(cfrApiInterface.registerQuicksightUserByUsername(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), user.getUsername()))
                .thenReturn(new ResponseEntity<>(HttpStatus.OK));
        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);

        //given
        roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        userApplication = Map.of("user", user, "applicationName", TestConstants.APPLICATION_NAME);
        //when
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(roleName)).thenReturn(role);
        when(userRepository.save(user)).thenReturn(user);
        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);
        TestDataProvider.cleanUp();
    }

    @Test
    void testRemoveRole() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        cfrRequestDTO.setIsRoleRemoved(Boolean.TRUE);
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(Constants.ROLE_EMR_REGION_ADMIN);
        Set<Role> roles = TestDataProvider.getRolesSet();
        roles.add(role);
        user.setRoles(roles);
        Map<String, Object> userApplication = Map.of("user", user, "applicationName", Constants.REGION);
        //when
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(Constants.ROLE_EMR_REGION_ADMIN)).thenReturn(role);
        when(userRepository.save(user)).thenReturn(user);
        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);

        //given
        roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);
        userApplication = Map.of("user", user, "applicationName", Constants.REGION);
        //when
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(Constants.ROLE_EMR_REGION_ADMIN)).thenReturn(role);
        when(userRepository.save(user)).thenReturn(user);
        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);
    }

    @Test
    void testRemoveEMRSiteAdminRole() {
        //given
        CfrRequestDTO cfrRequestDTO = TestDataProvider.getCfrRequestDTO();
        cfrRequestDTO.setSiteTenants(null);
        cfrRequestDTO.setRemovedSites(List.of(TestConstants.ONE));
        String roleName = Constants.ROLE_EMR_SITE_ADMIN;
        User user = TestDataProvider.getUser();
        Role role = TestDataProvider.getRole();
        role.setName(roleName);
        Set<Role> roles = TestDataProvider.getRolesSet();
        roles.add(role);
        user.setRoles(roles);
        Map<String, Object> userApplication = Map.of("user", user, "applicationName", Constants.SITE);

        //when
        when(userRepository.findUserAndOrganizationByUserId(cfrRequestDTO.getId())).thenReturn(userApplication);
        when(roleService.getRoleByName(roleName)).thenReturn(role);
        when(organizationService.getOrganizationsByIds(List.of(TestConstants.ONE)))
                .thenReturn(TestDataProvider.getAllOrganization());
        when(userRepository.save(user)).thenReturn(user);

        //then
        userService.assignRole(cfrRequestDTO);
        verify(userRepository, atLeastOnce()).save(user);
    }
}