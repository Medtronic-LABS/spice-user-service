package com.mdtlabs.coreplatform.userservice.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.xml.bind.DatatypeConverter;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Jwts.SIG;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.MacAlgorithm;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.EmailDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserSuperAdminDto;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.EmailTemplate;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.util.DateUtil;
import com.mdtlabs.coreplatform.userservice.apiinterface.NotificationInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.service.impl.OrganizationServiceImpl;
import com.mdtlabs.coreplatform.userservice.service.impl.UserServiceImpl;
import com.mdtlabs.coreplatform.userservice.util.TestConstants;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    UserServiceImpl userService;

    @Mock
    UserRepository userRepository;

    @Mock
    NotificationInterface notificationApiInterface;

    @Mock
    OrganizationServiceImpl organizationService;

    @Mock
    UserMapper userMapper;

    @Mock
    RoleService roleService;

    @Test
    void testAddUser() {
        User userRequest = TestDataProvider.getUser();
        User mockUser = TestDataProvider.getUser();

        userRequest.setUsername(null);
        assertThrows(BadRequestException.class, () -> userService.createUser(userRequest, true));

        userRequest.setUsername(TestConstants.USER_NAME);
        userRequest.setRoles(null);
        assertThrows(BadRequestException.class, () -> userService.createUser(userRequest, true));

        userRequest.setRoles(new HashSet<>());
        assertThrows(BadRequestException.class, () -> userService.createUser(userRequest, true));

        userRequest.setRoles(Set.of(TestDataProvider.getRole()));
        userRequest.setPhoneNumber(null);
        assertThrows(BadRequestException.class, () -> userService.createUser(userRequest, true));
        userRequest.setPhoneNumber(TestConstants.PHONE_NUMBER);

        when(userRepository.getUserByUsernameOrPhoneNumber(userRequest.getUsername().toLowerCase(), userRequest.getPhoneNumber())).thenReturn(mockUser);
        assertThrows(SpiceValidation.class, () -> userService.createUser(userRequest, true));

        when(userRepository.getUserByUsernameOrPhoneNumber(userRequest.getUsername().toLowerCase(), userRequest.getPhoneNumber())).thenReturn(null);
        when(userRepository.save(userRequest)).thenReturn(mockUser);

        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        User userResponse = userService.createUser(userRequest, true);
        TestDataProvider.cleanUp();
        Assertions.assertNotNull(userResponse);
        // Assertions.assertEquals(mockUser, userResponse);
    }

    @Test
    void testForgotPassword() {
        ReflectionTestUtils.setField(userService, "forgotPasswordtimeLimitInMinutes", 60);
                ReflectionTestUtils.setField(userService, "forgotPasswordCountLimit", 5);

        //given
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.getUserByUsername(TestConstants.USER_NAME)).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE));

        user.setIsBlocked(true);
        when(userRepository.getUserByUsername(TestConstants.USER_NAME)).thenReturn(user);
        assertThrows(BadCredentialsException.class, () -> userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE));
        
        Boolean response = null;
        user.setIsBlocked(false);
        when(userRepository.getUserByUsername(TestConstants.USER_NAME)).thenReturn(user);
        response = userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE);

        user.setForgetPasswordCount(5);
        response = userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(Boolean.TRUE, response);

        user.setForgetPasswordCount(0);

        MacAlgorithm signatureAlgorithm = SIG.HS256;
        byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(Constants.AES_KEY_TOKEN);

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put(Constants.USERNAME, user.getUsername());
        JwtBuilder jwt = Jwts.builder().claims(userInfo).
        signWith(Keys.hmacShaKeyFor(apiKeySecretBytes),signatureAlgorithm).id(user.getId().toString()).expiration(DateUtil.addMinutesToCurrentDate(60)).issuedAt(new Date()).issuer(Constants.ISSUER);
        String token =  jwt.compact();
        when(userRepository.save(user)).thenReturn(user);
        response = userService.forgetPassword(TestConstants.USER_NAME, Constants.SPICE);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(Boolean.TRUE, response);
        //then
        // Boolean booleanResponse = userService.forgotPassword(TestConstants.USER_NAME, Constants.SPICE);
        // Assertions.assertEquals(Boolean.TRUE, booleanResponse);
    }

    @Test
    public void testSendEmailForUserCreation() {
        User user = new User();
        user.setUsername("testUser");
        String jweToken = "mockedJweToken";
        boolean isFromCreation = true;
        String appType = "mockedAppType";

        EmailTemplate emailTemplate = new EmailTemplate();
        emailTemplate.setSubject("Welcome to our platform");
        emailTemplate.setBody("Dear [USERNAME], welcome!");

        EmailDTO expectedEmailDto = new EmailDTO();
        expectedEmailDto.setSubject("Welcome to our platform");
        // Set other expected properties...

        ResponseEntity<EmailTemplate> emailTemplateResponse = ResponseEntity.ok(emailTemplate);
        when(notificationApiInterface.getEmailTemplate(any(), any())).thenReturn(emailTemplateResponse);

        userService.sendEmail(user, jweToken, isFromCreation, appType);

        verify(notificationApiInterface).getEmailTemplate(eq(Constants.NEW_USER_CREATION), eq(appType));
        // verify(notificationApiInterface).constructUserCreationEmail(eq(user), eq(jweToken), any(), eq(expectedEmailDto), eq(emailTemplate), eq(appType));
        // verify(notificationApiInterface).createOutBoundEmail(eq(expectedEmailDto));
    }

    @Test
    void verifyJwtToken() {
        String requestToken = "yhgeqwfsdvbdfv";
        User user = TestDataProvider.getUser();

        when(userRepository.findByForgetPasswordToken(requestToken)).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> userService.verifyJwtToken(requestToken));

        MacAlgorithm signatureAlgorithm = SIG.HS256;
        byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(Constants.AES_KEY_TOKEN);
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put(Constants.USERNAME, user.getUsername());
        JwtBuilder jwt = Jwts.builder().claims(userInfo).
        signWith(Keys.hmacShaKeyFor(apiKeySecretBytes),signatureAlgorithm).id(user.getId().toString()).expiration(DateUtil.addMinutesToCurrentDate(60)).issuedAt(new Date()).issuer(Constants.ISSUER);
        String token =  jwt.compact();
        user.setForgetPasswordToken(token);

        when(userRepository.findByForgetPasswordToken(requestToken)).thenReturn(user);

        User response = userService.verifyJwtToken(requestToken);
        Assertions.assertNotNull(response);

        jwt = Jwts.builder().claims(userInfo).
        signWith(Keys.hmacShaKeyFor(apiKeySecretBytes),signatureAlgorithm).id(user.getId().toString()).expiration(DateUtil.addMinutesToCurrentDate(-1)).issuedAt(new Date()).issuer(Constants.ISSUER);
        token =  jwt.compact();
        user.setForgetPasswordToken(token);
        assertThrows(ExpiredJwtException.class, () -> userService.verifyJwtToken(requestToken));
    }

    @Test
    void testUpdatePassword() {
        String requestToken = "yhgeqwfsdvbdfv";
        Map<String, String> userInfo = new HashMap<>();
        User user = TestDataProvider.getUser();
        assertThrows(DataNotAcceptableException.class, () -> userService.updatePassword(requestToken, userInfo));

        when(userRepository.findByForgetPasswordToken(requestToken)).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> userService.verifyJwtToken(requestToken));

        MacAlgorithm signatureAlgorithm = SIG.HS256;
        byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(Constants.AES_KEY_TOKEN);
        Map<String, Object> userInfos = new HashMap<>();
        userInfo.put(Constants.PASSWORD, "GHJKNC6789");
        JwtBuilder jwt = Jwts.builder().claims(userInfos).
        signWith(Keys.hmacShaKeyFor(apiKeySecretBytes),signatureAlgorithm).id(user.getId().toString()).expiration(DateUtil.addMinutesToCurrentDate(60)).issuedAt(new Date()).issuer(Constants.ISSUER);
        String token =  jwt.compact();
        user.setForgetPasswordToken(token);

        user.setPassword("GHJKNC6789");
        when(userRepository.findByForgetPasswordToken(requestToken)).thenReturn(user);
        assertThrows(SpiceValidation.class,() -> userService.updatePassword(requestToken, userInfo));

        user.setPassword(null);
        when(userRepository.findByForgetPasswordToken(requestToken)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        Boolean response =  userService.updatePassword(requestToken, userInfo);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(Boolean.TRUE, response);
    }

    @Test
    void testChangeSiteUserPassword() {
        Long userId1 = null;
        String newPassword1 = "kjhui8";
        assertThrows(DataNotAcceptableException.class, ()-> userService.changeSiteUserPassword(userId1, newPassword1));

        Long userId2 = 1l;
        String newPassword2 = null;
        assertThrows(DataNotAcceptableException.class, ()-> userService.changeSiteUserPassword(userId2, newPassword2));

        User user = TestDataProvider.getUser();
        String newPassword3 = "9876678";
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId2)).thenReturn(null);
        assertThrows(DataNotAcceptableException.class, ()-> userService.changeSiteUserPassword(userId2, newPassword3));

        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId2)).thenReturn(user);
        assertThrows(DataNotAcceptableException.class, ()-> userService.changeSiteUserPassword(userId2, newPassword3));
        user.getSuiteAccess().add("spice mobile");
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(userId2)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);

        Boolean response = userService.changeSiteUserPassword(userId2, newPassword3);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(Boolean.TRUE, response);
    }

    @Test
    void testValidateUsers() {
        List<String> usernames = List.of("testuser");
        List<String> phoneNumbers = List.of("9858482492");
        UserRequestDTO userRequest = TestDataProvider.getUserRequestDTO();
        List<UserRequestDTO> users = List.of(userRequest);

        userRequest.setUsername(null);

        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));

        userRequest.setUsername("testuser");
        userRequest.setPhoneNumber(null);
        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));

        userRequest.setPhoneNumber("fkek");
        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));

        userRequest.setPhoneNumber("9858482492");
        userRequest.setRoleIds(null);
        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));

        userRequest.setRoleIds(new ArrayList<>());
        assertThrows(BadRequestException.class, () -> userService.validateUsers(users));
        userRequest.setRoleIds(List.of(1l));

        List<User> users2 = List.of(TestDataProvider.getUser());

        when(userRepository.getUsersByUsernameOrPhoneNumber(usernames, phoneNumbers)).thenReturn(users2);
        assertThrows(SpiceValidation.class, () -> userService.validateUsers(users));
    }

    @Test
    void testGetUsersByIds() {
        List<Long> ids = List.of(1l);
        List<User> users = List.of(TestDataProvider.getUser());

        when(userRepository.findByIdInAndIsDeletedAndIsActive(ids, false, true)).thenReturn(users);
        List<User> response = userService.getUsersByIds(ids);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(users, response);

        when(userRepository.findByIdInAndIsDeletedAndIsActive(ids, false, true)).thenReturn(null);
        response = userService.getUsersByIds(ids);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(new ArrayList<>(), response);
    }

    @Test
    void testgetUserById() {
        Long id = 1l;
        User user = TestDataProvider.getUser();
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(id)).thenReturn(null);

        assertThrows(DataNotFoundException.class, () -> userService.getUserById(id));
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(id)).thenReturn(user);

        User response = userService.getUserById(id);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(user, response);
    }

    @Test
    void testupdateOrganizationUser() {
        UserRequestDTO request = TestDataProvider.getUserRequestDTO();
        assertThrows(DataNotAcceptableException.class, ()-> userService.updateOrganizationUser(request));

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
        SearchRequestDTO commonRequestDTO = TestDataProvider.getSearchRequestDTO();

        //when
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(commonRequestDTO.getId())).thenReturn(userToUnlock);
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
        SearchRequestDTO commonRequestDTO = TestDataProvider.getSearchRequestDTO();
        commonRequestDTO.setId(null);
        SearchRequestDTO secondCommonRequestDTO = TestDataProvider.getSearchRequestDTO();
        secondCommonRequestDTO.setId(TestConstants.TWO);
        SearchRequestDTO thirdCommonRequestDTO = TestDataProvider.getSearchRequestDTO();

        //when
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(TestConstants.TWO)).thenReturn(null);
        when(userRepository.findByIdAndIsDeletedFalseAndIsActiveTrue(thirdCommonRequestDTO.getId())).thenReturn(userToUnlock);

        //then
        assertThrows(DataNotAcceptableException.class, () -> userService.unlockUser(commonRequestDTO));
        assertThrows(DataNotFoundException.class, () -> userService.unlockUser(secondCommonRequestDTO));
        assertThrows(BadRequestException.class, () -> userService.unlockUser(thirdCommonRequestDTO));
    }

    @Test
    void toVerifySiteAdminValidateUser() {
        //given
        SearchRequestDTO requestData = new SearchRequestDTO();
        requestData.setEmail(TestConstants.USER_NAME);
        requestData.setChifedomTenantId(10l);
        requestData.setHealthFacilityTenantId(TestConstants.FIVE);
        User user = TestDataProvider.getUser();
        

        //when
        when(userRepository.getUserByUsername(requestData.getEmail().toLowerCase()))
                .thenReturn(user);
        //then
        UserResponseDTO userDTOResponse = userService.validateUser(requestData);
        assertNotNull(userDTOResponse);

        when(userRepository.getUserByUsername(requestData.getEmail().toLowerCase()))
                .thenReturn(null);

        userDTOResponse = userService.validateUser(requestData);
        Assertions.assertEquals(null, userDTOResponse);
    }

    @Test
    void toVerifySiteAdminValidateUserException() {
        //given
        SearchRequestDTO requestData = new SearchRequestDTO();
        requestData.setEmail(TestConstants.USER_NAME);
        
        User user = TestDataProvider.getUser();

        //when
        when(userRepository.getUserByUsername(requestData.getEmail().toLowerCase()))
                .thenReturn(user);

        //then
        assertThrows(DataConflictException.class, () -> {
            userService.validateUser(requestData);
        });
        requestData.setHealthFacilityId(1l);
        assertThrows(DataConflictException.class, () -> {
            userService.validateUser(requestData);
        });

        requestData.setHealthFacilityId(null);
        requestData.setChifedomTenantId(2l);
        assertThrows(DataNotAcceptableException.class, () -> {
            userService.validateUser(requestData);
        });
    }

    @Test
    void testUpdateSuperAdmin() {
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

    @Test
    void testCreateSuperAdmin() {
        //given
        User user = new User();
        user.setUsername(TestConstants.USER_NAME);
        Role role = TestDataProvider.getRole();

        List<UserRequestDTO> userRequestDTOs = List.of(TestDataProvider.getUserRequestDTO());
        List<User> userList = List.of(new ModelMapper().map(TestDataProvider.getUserRequestDTO(), User.class));
        userList.get(0).getRoles().add(role);
        userList.get(0).getSuiteAccess().add("Admin");

        //when
        when(roleService.getRolesByIds(userRequestDTOs.get(0).getRoleIds())).thenReturn(Set.of(role));
        when(userRepository.saveAll(userList)).thenReturn(userList);
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        //then
        userService.createSuperAdmin(userRequestDTOs);
        verify(userRepository, atLeastOnce()).saveAll(userList);
        TestDataProvider.cleanUp();
    }

    @Test
    void saveAllUsers() {
        List<User> users =  List.of(TestDataProvider.getUser());
        when(userRepository.saveAll(users)).thenReturn(users);
        userService.saveAllUsers(users);
        assertNotNull(users);
    }

    @Test
    void saveUser() {
        User user = TestDataProvider.getUser();
        when(userRepository.save(user)).thenReturn(user);
        userService.saveUser(user);
        assertNotNull(user);
    }
}
