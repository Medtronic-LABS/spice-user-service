package com.mdtlabs.coreplatform.userservice.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.ArgumentMatchers.eq;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.CommonRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResponseListDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaKormiUserSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserFhirSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.SuccessMessage;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserSuperAdminDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserBranchDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserChiefdomDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDistrictDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserOrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ChiefdomSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DistrictSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserVillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.VillageDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.userservice.message.SuccessResponse;
import com.mdtlabs.coreplatform.userservice.model.UserBranchUpdateRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UserChiefdomUpdateRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UpazilaDTO;
import com.mdtlabs.coreplatform.userservice.model.DistrictDTO;
import com.mdtlabs.coreplatform.userservice.model.UserDistrictUpdateRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.BranchUsersReportRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UserRoleSummaryDTO;
import com.mdtlabs.coreplatform.userservice.service.RoleService;
import com.mdtlabs.coreplatform.userservice.service.UserService;
import com.mdtlabs.coreplatform.userservice.util.GeoEnrichmentUtil;
import com.mdtlabs.coreplatform.userservice.util.TestConstants;
import com.mdtlabs.coreplatform.userservice.util.TestDataProvider;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UserControllerTest {

    @InjectMocks
    private UserController userController;

    @Mock
    private UserService userService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private RoleService roleService;

    @Mock
    private GeoEnrichmentUtil geoEnrichmentUtil;

    private List<User> users = TestDataProvider.getUsers();

    @BeforeEach
    void setUp() {
        // Not a constructor argument of the controller, so @InjectMocks does not set it.
        ReflectionTestUtils.setField(userController, "modelMapper", modelMapper);
    }

    @Test
    void getUserProfileById() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        User user = new User();

//        when(userService.getUserById(UserContextHolder.getUserDto().getId())).thenReturn(user);
        SuccessResponse<UserResponseDTO> response = userController.getUserProfileById();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        TestDataProvider.cleanUp();

        response = userController.getUserProfileById();
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void createUser() {
        UserDTO request = new UserDTO();
        User user = new User();

//        when(userService.createUser(user, true)).thenReturn(user);
//        SuccessResponse<UserDTO> response = userController.createUser(request);
//        assertNotNull(response);
//        assertEquals(response.getStatusCode(), HttpStatus.CREATED);


        when(userService.createUser(user, true)).thenReturn(null);
        SuccessResponse<UserDTO> response = userController.createUser(request);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.BAD_REQUEST);

    }

    @Test
    void forgotPasswordValidation() {
        String username = "";
        String appType = "";

        when(userService.forgetPassword(username, appType, null, Constants.CLIENT_ADMIN)).thenReturn(true);
        SuccessResponse<String> response = userController.forgotPasswordValidation(username, appType, Constants.CLIENT_ADMIN);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);


        when(userService.forgetPassword(username, appType, null, null)).thenReturn(false);
        response = userController.forgotPasswordValidation(username, appType,Constants.CLIENT_ADMIN);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        appType = Constants.CLIENT_SPICE_MOBILE;
        when(userService.forgetPassword(username, appType, null, Constants.CLIENT_ADMIN)).thenReturn(true);
        response = userController.forgotPasswordValidation(username, appType, Constants.CLIENT_ADMIN);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void verifyJwtToken() {
        User user = new User();
        String token = "";
        when(userService.verifyJwtToken(token)).thenReturn(user);
        SuccessResponse<Map<String, Object>> response = userController.verifyJwtToken(token);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void setUserPassword() {
        String token = "";
        Map<String, String> userInfo = new HashMap<>();
        when(userService.updatePassword(token, userInfo)).thenReturn(true);
        SuccessResponse<Boolean> response = userController.setUserPassword(token, userInfo);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void getUserById() {
        Long id = 1l;
        UserResponseDTO user = new UserResponseDTO();
        when(userService.getUserDetails(id, true)).thenReturn(user);

        SuccessResponse<UserResponseDTO> response = userController.getUserById(id, true);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void getUserById_WithoutShasthyaShebikas_PassesFlagToService() {
        Long id = 1l;
        when(userService.getUserDetails(id, false)).thenReturn(new UserResponseDTO());

        SuccessResponse<UserResponseDTO> response = userController.getUserById(id, false);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService).getUserDetails(id, false);
    }

    @Test
    void validateUser() {
        SearchRequestDTO request = new SearchRequestDTO();
        UserResponseDTO userResponse = new UserResponseDTO();
        when(userService.validateUser(request)).thenReturn(userResponse);

        SuccessResponse<UserResponseDTO> response = userController.validateUser(request);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void searchUser() {
        SearchRequestDTO request = new SearchRequestDTO();
        ResponseListDTO<UserResponseDTO> usersResponse = new ResponseListDTO<>();
        when(userService.getUsersByTenants(request)).thenReturn(usersResponse);

        SuccessResponse<UserResponseDTO> response = userController.searchUser(request);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);

        usersResponse.setTotalCount(0L);
        response = userController.searchUser(request);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);

        usersResponse.setTotalCount(1l);
        response = userController.searchUser(request);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);

    }

    @Test
    void getSuperAdminUsers() {
        SearchRequestDTO request = new SearchRequestDTO();
        ResponseListDTO<UserSuperAdminDto> usersResponse = new ResponseListDTO<>();

        when(userService.getSuperAdminUsers(request)).thenReturn(usersResponse);
        SuccessResponse<UserSuperAdminDto> response = userController.getSuperAdminUsers(request);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void removeSuperAdminRoleForUser() {
        Long id = 1l;
        doNothing().when(userService).removeSuperAdmin(id);

        SuccessResponse<String> response = userController.removeSuperAdminRoleForUser(id);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void updateSuperAdminUser() {
        UserSuperAdminDto request = new UserSuperAdminDto();
        doNothing().when(userService).updateSuperAdmin(request);

        SuccessResponse<String> response = userController.updateSuperAdminUser(request);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void unlockUser() {
        SearchRequestDTO requestDto = new SearchRequestDTO();

        when(userService.unlockUser(requestDto)).thenReturn(true);

        SuccessResponse<String> response = userController.unlockUser(requestDto);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void createSuperAdminUser() {
        List<UserRequestDTO> users = new ArrayList<>();
        doNothing().when(userService).createSuperAdmin(users);

        SuccessResponse<String> response = userController.createSuperAdminUser(users);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.CREATED);
    }

    @Test
    void resetUserPassword() {
        String token = "";
        Map<String, String> userInfo = new HashMap<>();
        Map<String, Object> map = new HashMap<>();

        when(userService.resetUserPassword(token, userInfo)).thenReturn(map);
        SuccessResponse<Map<String, Boolean>> response = userController.resetUserPassword(token, userInfo);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void getRolesMeta() {
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        Map<String, List<RoleResponseDTO>> roles = new HashMap<>();
        when(userService.getRoleGroupes(request)).thenReturn(roles);

        SuccessResponse<Map<String, List<RoleResponseDTO>>> response = userController.getRolesMeta(request);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    private void stubGetUserVillagesMapping(Long userId, User user, UserResponseDTO mapped) {
        when(userService.getUserResponseById(userId)).thenReturn(mapped);
    }

    @Test
    void getUserVillages() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        UserResponseDTO mapped = new UserResponseDTO();
        mapped.setId(userId);
        stubGetUserVillagesMapping(userId, user, mapped);
        doNothing().when(geoEnrichmentUtil).enrichFromVillages(any());
        doNothing().when(geoEnrichmentUtil).enrichFromUserAssignments(anyList());

        ResponseEntity<UserResponseDTO> response = userController.getUserVillages(userId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getUserResponseById(userId);
        verify(userService, never()).getUpazilasByUserId(any());
        verify(userService, never()).getDistrictsByUserId(any());
        verify(geoEnrichmentUtil).enrichFromVillages(any(UserResponseDTO.class));
        verify(geoEnrichmentUtil).enrichFromUserAssignments(anyList());
    }

    @Test
    void getUserVillageIds_returnsDistinctNonNullVillageIds() {
        Long userId = 159L;
        when(userService.getUserVillageIds(userId)).thenReturn(List.of(10L, 20L));

        ResponseEntity<List<Long>> response = userController.getUserVillageIds(userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(10L, 20L), response.getBody());
        verify(userService).getUserVillageIds(userId);
    }

    @Test
    void getUserVillageIds_noVillages_returnsEmptyList() {
        Long userId = 159L;
        when(userService.getUserVillageIds(userId)).thenReturn(new ArrayList<>());

        ResponseEntity<List<Long>> response = userController.getUserVillageIds(userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getUserVillages_enrichesChiefdomsAndDistricts() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        UserResponseDTO mapped = new UserResponseDTO();
        mapped.setId(userId);
        stubGetUserVillagesMapping(userId, user, mapped);
        doNothing().when(geoEnrichmentUtil).enrichFromVillages(any());
        doAnswer(invocation -> {
            List<UserResponseDTO> responses = invocation.getArgument(0);
            UserResponseDTO dto = responses.get(0);
            ChiefdomSummaryDTO chiefdom = new ChiefdomSummaryDTO();
            chiefdom.setId(7L);
            chiefdom.setName("Test Chiefdom");
            dto.setChiefdoms(List.of(chiefdom));
            DistrictSummaryDTO district = new DistrictSummaryDTO();
            district.setId(3L);
            district.setName("Test District");
            dto.setDistricts(List.of(district));
            return null;
        }).when(geoEnrichmentUtil).enrichFromUserAssignments(anyList());

        ResponseEntity<UserResponseDTO> response = userController.getUserVillages(userId);

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getChiefdoms());
        Assertions.assertEquals(1, response.getBody().getChiefdoms().size());
        Assertions.assertEquals(7L, response.getBody().getChiefdoms().get(0).getId());
        assertNotNull(response.getBody().getDistricts());
        Assertions.assertEquals(1, response.getBody().getDistricts().size());
        Assertions.assertEquals(3L, response.getBody().getDistricts().get(0).getId());
        verify(geoEnrichmentUtil).enrichFromUserAssignments(anyList());
    }

    @Test
    void getUserVillages_noAssignments_leavesGeoUnset() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        UserResponseDTO mapped = new UserResponseDTO();
        mapped.setId(userId);
        stubGetUserVillagesMapping(userId, user, mapped);
        doNothing().when(geoEnrichmentUtil).enrichFromVillages(any());
        doNothing().when(geoEnrichmentUtil).enrichFromUserAssignments(anyList());

        ResponseEntity<UserResponseDTO> response = userController.getUserVillages(userId);

        assertNotNull(response.getBody());
        Assertions.assertNull(response.getBody().getChiefdoms());
        Assertions.assertNull(response.getBody().getDistricts());
    }

    @Test
    void getUsersByFhirIds() {
        UserFhirSummaryDTO summary = new UserFhirSummaryDTO();
        summary.setFhirId("496426");
        summary.setFirstName("John");
        summary.setLastName("Doe");
        summary.setRoleName("Shasthya Kormi");
        when(userService.getUsersByFhirIds(List.of("496426"))).thenReturn(List.of(summary));

        ResponseEntity<List<UserFhirSummaryDTO>> response = userController.getUsersByFhirIds(List.of("496426"));

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals("John", response.getBody().get(0).getFirstName());
        assertEquals("Doe", response.getBody().get(0).getLastName());
        assertEquals("Shasthya Kormi", response.getBody().get(0).getRoleName());
        verify(userService).getUsersByFhirIds(List.of("496426"));
    }

    @Test
    void getUsersByIds() {
        List<Long> ids = List.of(75L, 76L);
        List<User> userEntities = List.of(new User(), new User());
        UserResponseDTO dto1 = new UserResponseDTO();
        dto1.setId(75L);
        UserResponseDTO dto2 = new UserResponseDTO();
        dto2.setId(76L);
        when(userService.getUserResponsesByIds(ids)).thenReturn(List.of(dto1, dto2));

        ResponseEntity<List<UserResponseDTO>> response = userController.getUsersByIds(ids);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        verify(userService).getUserResponsesByIds(ids);
    }

    @Test
    void getUsersByIds_returnsEmpty_whenInputEmpty() {
        ResponseEntity<List<UserResponseDTO>> response = userController.getUsersByIds(List.of());

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(userService, never()).getUsersByIds(any());
    }

    @Test
    void getShasthyaKormiUsersByVillageIds() {
        TestDataProvider.init();
        TestDataProvider.getStaticMock();
        List<Long> villageIds = List.of(1L, 2L);
        when(userService.getShasthyaKormiUsersByVillageIds(villageIds, TestConstants.ONE))
                .thenReturn(Collections.emptyList());

        ResponseEntity<List<ShasthyaKormiUserSummaryDTO>> response = userController.getShasthyaKormiUsersByVillageIds(villageIds);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(userService).getShasthyaKormiUsersByVillageIds(eq(villageIds), eq(TestConstants.ONE));
        TestDataProvider.cleanUp();
    }

    @Test
    void validatePhoneNumberForUser() {
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        doNothing().when(userService).phoneNumberValidation(requestDTO);

        SuccessResponse<Boolean> response = userController.validatePhoneNumberForUser(requestDTO);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void getPeerSupervisors() {
        SearchRequestDTO request = new SearchRequestDTO();
        List<UserResponseDTO> userResponses = new ArrayList<>();
        when(userService.getPeerSupervisor(request)).thenReturn(userResponses);

        SuccessResponse<UserResponseDTO> response = userController.getPeerSupervisors(request);
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

    }

    @Test
    void getPeerSupervisorsByTenant() {
        SearchRequestDTO request = new SearchRequestDTO();
        List<UserResponseDTO> userResponses = new ArrayList<>();
        when(userService.getPeerSupervisorByTenants(request)).thenReturn(userResponses);

        ResponseEntity<List<UserResponseDTO>> response = userController.getPeerSupervisorsByTenant(request);
        assertNotNull(response);
        assertEquals(response.getStatusCode(), HttpStatus.OK);

    }

    @Test
    void shouldReturnAllMobileUsersWhenExist() {
        List<UserResponseDTO> mockUsers = new ArrayList<>();
        UserResponseDTO mockUser = new UserResponseDTO();
        mockUsers.add(mockUser);

        when(userService.getAllMobileUsers()).thenReturn(mockUsers);

        SuccessResponse<UserResponseDTO> response = userController.getAllMobileUsers();

        verify(userService, times(1)).getAllMobileUsers();
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void shouldReturnEmptyListWhenNoMobileUsersExist() {
        when(userService.getAllMobileUsers()).thenReturn(Collections.emptyList());

        SuccessResponse<UserResponseDTO> response = userController.getAllMobileUsers();

        verify(userService, times(1)).getAllMobileUsers();
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    void userProfileUpdate() {
        UserRequestDTO userRequestDTO = new UserRequestDTO();
        User user = TestDataProvider.getUser();
        
        when(userService.userProfileUpdate(userRequestDTO)).thenReturn(user);
        
        SuccessResponse<String> response = userController.userProfileUpdate(userRequestDTO);
        Assertions.assertEquals(response.getStatusCode(), HttpStatus.OK);
    }
    
    @Test
    void changePassword() {
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        
        doNothing().when(userService).changeOldToNewPassword(requestDTO);
        
        SuccessResponse<Boolean> response = userController.changePassword(requestDTO);
        
        Assertions.assertEquals(response.getStatusCode(), HttpStatus.OK);
    }
    
    @Test
    void changeSiteUserPassword() {
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        
        doNothing().when(userService).changeSiteUserPassword(requestDTO);
        
        SuccessResponse<Boolean> response = userController.changeSiteUserPassword(requestDTO);
        
        Assertions.assertEquals(response.getStatusCode(), HttpStatus.OK);
    }
    
    @Test
    void validatePeerSupervisors() {
        SearchRequestDTO requestDTO = new SearchRequestDTO();
        
        doNothing().when(userService).validatePeerSupervisors(requestDTO);
        
        ResponseEntity<Boolean> response = userController.validatePeerSupervisors(requestDTO);
        
        Assertions.assertEquals(response.getStatusCode(), HttpStatus.OK);
    }
    
    @Test
    void forgotPasswordSmsValidation() {
        String userName = TestConstants.USER_NAME;
        String appType = "appType";
        
        when(userService.forgetPassword(userName, appType, Constants.SMS, null)).thenReturn(true);
        
        SuccessResponse<String> response = userController.forgotPasswordSmsValidation(userName, null);
        
        Assertions.assertEquals(response.getStatusCode(), HttpStatus.OK);
        
    }
    

    @Test
    void testGetUserByRoleName() {
        //given
        List<UserResponseDTO> userResponseDTOs = TestDataProvider.getUserResponseDTOS();

        //when
        when(userService.getUserByRoleName(TestConstants.ROLE_NAME)).thenReturn(users);
        when(modelMapper.map(users, new TypeToken<List<UserResponseDTO>>() {
        }.getType())).thenReturn(userResponseDTOs);

        //then
        ResponseEntity<List<UserResponseDTO>> responseEntity = userController.getUserByRoleName(TestConstants.ROLE_NAME);
        Assertions.assertNotNull(users);
        Assertions.assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    @Test
    void toVerifyGetUserByRoleName() {
        //when
        when(userService.getUserByRoleName(TestConstants.ROLE_NAME)).thenReturn(null);

        //then
        ResponseEntity<List<UserResponseDTO>> responseEntity = userController.getUserByRoleName(TestConstants.ROLE_NAME);
        Assertions.assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }

    @Test
    void testGetUserByRoleNameIsEmpty() {
        //given
        List<User> userList = new ArrayList<>();

        //when
        when(userService.getUserByRoleName(TestConstants.ROLE_NAME)).thenReturn(userList);

        //then
        ResponseEntity<List<UserResponseDTO>> responseEntity = userController.getUserByRoleName(TestConstants.ROLE_NAME);
        Assertions.assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    }
    
    @Test
    void resetPasswordTest() {
        String url = TestConstants.URL;
        String originalUrl = TestConstants.ORIGINAL_URL;
        when(userService.getPasswordResetUrl(url)).thenReturn(originalUrl);

        ResponseEntity<Void> response = userController.resetPassword(url);

        Assertions.assertEquals(HttpStatus.FOUND,response.getStatusCode());

    }

    @Test
    void getPeerSupervisorLinkedUsersWithPaginationTest() {
        UserVillageDTO responseDto = TestDataProvider.getUserVillageDTO();
        when(userService.getUserVillagesOfPeerSupervisorWithPagination(TestDataProvider.getSearchRequestDTO())).thenReturn(List.of(responseDto));

        List<UserVillageDTO> response = userController.getPeerSupervisorLinkedUsersWithPagination(TestDataProvider.getSearchRequestDTO());

        Assertions.assertNotNull(response);
    }

    @Test
    void updateTermsAndConditionValue() {
        //when
        doNothing().when(userService).updateUserTermsAndConditionDetailsById();

        //then
        SuccessResponse<UserDTO> response = userController.updateTermsAndConditionValue();
        Assertions.assertNotNull(response);
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getUserListByRoleNames() {
        //given
        CommonRequestDTO requestDTO = new CommonRequestDTO();
        requestDTO.setRoleNames(List.of("PO", "CHW"));
        List<UserRoleSummaryDTO> response = List.of(new UserRoleSummaryDTO(1L, "Test User", "test.user", "PO"));

        //when
        when(userService.getUserListByRoleNames(requestDTO)).thenReturn(response);

        //then
        SuccessResponse<UserRoleSummaryDTO> result = userController.getUserListByRoleNames(requestDTO);
        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    void getLockedUsers() {
        //given
        SearchRequestDTO requestObject = TestDataProvider.getSearchRequestDTO();
        Map<String, Object> response = Map.of("Test", TestDataProvider.getUser());

        //when
        when(userService.getLockedUsers(requestObject)).thenReturn(response);

        //then
        SuccessResponse<UserOrganizationDTO> result = userController.getLockedUsers(requestObject);
        Assertions.assertNotNull(result);
    }

    @Test
    void activateDeactivateUser() {
        //given
        List<Long> tenantIds = List.of(TestConstants.ONE);

        //then
        ResponseEntity<Boolean> response = userController.activateDeactivateUser(tenantIds,Boolean.TRUE);

    }

    @Test
    void getUserByTenants() {
        //given
        SearchRequestDTO request = TestDataProvider.getSearchRequestDTO();
        List<UserResponseDTO> response = List.of(TestDataProvider.getUserResponseDTO());

        //when
        when(userService.getAllUsersByTenantId(request)).thenReturn(response);

        //then
        List<UserResponseDTO> result = userController.getUserByTenants(request);
        assertNotNull(result);

    }

    // --- Phase 3: Branch/AM/DM endpoints ---

    @Test
    void updateBranches_success() {
        UserBranchUpdateRequestDTO request = new UserBranchUpdateRequestDTO();
        request.setUserId(1L);
        request.setBranchIds(List.of(10L, 20L));
        doNothing().when(userService).setBranchesForUser(1L, request.getBranchIds());

        SuccessResponse<Boolean> response = userController.updateBranches(request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).setBranchesForUser(1L, request.getBranchIds());
    }

    @Test
    void updateBranches_throwsWhenUserIdNull() {
        UserBranchUpdateRequestDTO request = new UserBranchUpdateRequestDTO();
        request.setUserId(null);

        assertThrows(BadRequestException.class, () -> userController.updateBranches(request));
        verify(userService, times(0)).setBranchesForUser(any(), any());
    }

    @Test
    void getUserBranches() {
        Long userId = 1L;
        List<UserBranchDTO> branches = new ArrayList<>();
        when(userService.getBranchesByUserId(userId)).thenReturn(branches);

        SuccessResponse<List<UserBranchDTO>> response = userController.getUserBranches(userId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getBranchesByUserId(userId);
    }

    @Test
    void getUserBranchesByUserIds() {
        SearchRequestDTO request = new SearchRequestDTO();
        request.setUserIds(Set.of(1L, 2L));
        Map<Long, List<UserBranchDTO>> branchesByUser = new HashMap<>();
        UserBranchDTO user1Branch = new UserBranchDTO();
        user1Branch.setUserId(1L);
        user1Branch.setBranchId(101L);
        user1Branch.setBranchName("Branch 101");
        user1Branch.setBranchCode("B101");
        branchesByUser.put(1L, List.of(user1Branch));
        branchesByUser.put(2L, new ArrayList<>());
        when(userService.getBranchesByUserIds(request.getUserIds())).thenReturn(branchesByUser);

        SuccessResponse<Map<Long, List<UserBranchDTO>>> response = userController.getUserBranchesByUserIds(request);
        SuccessMessage<?> body = (SuccessMessage<?>) response.getBody();
        Map<?, ?> responseEntity = (Map<?, ?>) body.getEntity();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(body);
        assertNotNull(responseEntity);
        assertTrue(responseEntity.containsKey(1L));
        assertTrue(responseEntity.get(1L) instanceof List<?>);
        List<?> userBranches = (List<?>) responseEntity.get(1L);
        assertEquals(1, userBranches.size());
        assertTrue(userBranches.get(0) instanceof UserBranchDTO);
        UserBranchDTO firstBranch = (UserBranchDTO) userBranches.get(0);
        assertEquals("Branch 101", firstBranch.getBranchName());
        verify(userService, times(1)).getBranchesByUserIds(request.getUserIds());
    }

    @Test
    void updateDistricts_success() {
        UserDistrictUpdateRequestDTO request = new UserDistrictUpdateRequestDTO();
        request.setUserId(1L);
        request.setDistrictIds(List.of(5L, 6L));
        doNothing().when(userService).setDistrictsForUser(1L, request.getDistrictIds());

        SuccessResponse<Boolean> response = userController.updateDistricts(request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).setDistrictsForUser(1L, request.getDistrictIds());
    }

    @Test
    void updateDistricts_throwsWhenUserIdNull() {
        UserDistrictUpdateRequestDTO request = new UserDistrictUpdateRequestDTO();
        request.setUserId(null);

        assertThrows(BadRequestException.class, () -> userController.updateDistricts(request));
    }

    @Test
    void getUserDistricts() {
        Long userId = 1L;
        List<UserDistrictDTO> districts = new ArrayList<>();
        when(userService.getDistrictsByUserId(userId)).thenReturn(districts);

        SuccessResponse<List<UserDistrictDTO>> response = userController.getUserDistricts(userId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getDistrictsByUserId(userId);
    }

    @Test
    void getReportDistricts_success() {
        List<Long> divisionIds = List.of(2L);
        List<DistrictDTO> districts = new ArrayList<>();
        when(userService.getReportDistrictsForUser(divisionIds)).thenReturn(districts);

        SuccessResponse<List<DistrictDTO>> response = userController.getReportDistricts(divisionIds);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getReportDistrictsForUser(divisionIds);
    }

    @Test
    void getReportDistricts_successWhenDivisionIdOmitted() {
        List<DistrictDTO> districts = new ArrayList<>();
        when(userService.getReportDistrictsForUser(null)).thenReturn(districts);

        SuccessResponse<List<DistrictDTO>> response = userController.getReportDistricts(null);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getReportDistrictsForUser(null);
    }

    @Test
    void getReportUpazilas_success() {
        List<Long> districtIds = List.of(3L);
        List<UpazilaDTO> list = new ArrayList<>();
        when(userService.getReportUpazilasForUser(districtIds)).thenReturn(list);

        SuccessResponse<List<UpazilaDTO>> response = userController.getReportUpazilas(districtIds);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getReportUpazilasForUser(districtIds);
    }

    @Test
    void getReportUpazilas_throwsWhenDistrictIdMissing() {
        assertThrows(BadRequestException.class, () -> userController.getReportUpazilas(null));
        assertThrows(BadRequestException.class, () -> userController.getReportUpazilas(List.of()));
        verify(userService, never()).getReportUpazilasForUser(any());
    }

    @Test
    void getReportBranches_success() {
        Long chiefdomId = 4L;
        List<com.mdtlabs.coreplatform.commonservice.common.model.dto.BranchDTO> branches = new ArrayList<>();
        when(userService.getReportBranchesForUser(chiefdomId)).thenReturn(branches);

        SuccessResponse<List<com.mdtlabs.coreplatform.commonservice.common.model.dto.BranchDTO>> response =
                userController.getReportBranches(chiefdomId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getReportBranchesForUser(chiefdomId);
    }

    @Test
    void getReportBranches_throwsWhenChiefdomIdMissing() {
        assertThrows(BadRequestException.class, () -> userController.getReportBranches(null));
        verify(userService, never()).getReportBranchesForUser(any());
    }

    @Test
    void getUsersByBranchesAndRoles_success() {
        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        request.setBranchIds(List.of(1L, 2L, 3L));
        request.setUserRoles(List.of("PO", "FO", "SHASTIYA_KORMI"));
        List<UserRoleSummaryDTO> users = List.of(new UserRoleSummaryDTO(10L, "Test User", "test.user", "PO"));
        when(userService.getUsersByBranchesAndRoles(request)).thenReturn(users);

        SuccessResponse<UserRoleSummaryDTO> response = userController.getUsersByBranchesAndRoles(request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getUsersByBranchesAndRoles(request);
    }

    @Test
    void getUsersByBranchesAndRoles_throwsWhenBranchIdsMissing() {
        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        request.setBranchIds(Collections.emptyList());
        request.setUserRoles(List.of("PO"));

        assertThrows(BadRequestException.class, () -> userController.getUsersByBranchesAndRoles(request));
        verify(userService, never()).getUsersByBranchesAndRoles(any());
    }

    @Test
    void getUsersByBranchesAndRoles_throwsWhenUserRolesMissing() {
        BranchUsersReportRequestDTO request = new BranchUsersReportRequestDTO();
        request.setBranchIds(List.of(1L));
        request.setUserRoles(Collections.emptyList());

        assertThrows(BadRequestException.class, () -> userController.getUsersByBranchesAndRoles(request));
        verify(userService, never()).getUsersByBranchesAndRoles(any());
    }

    @Test
    void updateUpazilas_success() {
        UserChiefdomUpdateRequestDTO request = new UserChiefdomUpdateRequestDTO();
        request.setUserId(1L);
        request.setChiefdomIds(List.of(100L, 200L));
        doNothing().when(userService).setUpazilasForUser(1L, request.getChiefdomIds());

        SuccessResponse<Boolean> response = userController.updateUpazilas(request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).setUpazilasForUser(1L, request.getChiefdomIds());
    }

    @Test
    void updateUpazilas_throwsWhenUserIdNull() {
        UserChiefdomUpdateRequestDTO request = new UserChiefdomUpdateRequestDTO();
        request.setUserId(null);

        assertThrows(BadRequestException.class, () -> userController.updateUpazilas(request));
    }

    @Test
    void getUserUpazilas() {
        Long userId = 1L;
        List<UserChiefdomDTO> upazilas = new ArrayList<>();
        when(userService.getUpazilasByUserId(userId)).thenReturn(upazilas);

        SuccessResponse<List<UserChiefdomDTO>> response = userController.getUserUpazilas(userId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getUpazilasByUserId(userId);
    }

    @Test
    void requestResyncReturnsTokensPerUser() {
        com.mdtlabs.coreplatform.userservice.model.ResyncRequestDTO request =
                new com.mdtlabs.coreplatform.userservice.model.ResyncRequestDTO();
        when(userService.requestResync(request)).thenReturn(Map.of(123L, "token-123"));

        var response = userController.requestResync(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).requestResync(request);
    }

    @Test
    void updateResyncFreezeDelegatesToService() {
        com.mdtlabs.coreplatform.userservice.model.ResyncFreezeRequestDTO request =
                new com.mdtlabs.coreplatform.userservice.model.ResyncFreezeRequestDTO();
        when(userService.updateResyncFreeze(request)).thenReturn(Map.of(123L, "RELEASED", 456L, "NOT_FROZEN"));

        var response = userController.updateResyncFreeze(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).updateResyncFreeze(request);
    }

    @Test
    void updateResyncFreezeReportsNotFrozenWhenNothingChanged() {
        com.mdtlabs.coreplatform.userservice.model.ResyncFreezeRequestDTO request =
                new com.mdtlabs.coreplatform.userservice.model.ResyncFreezeRequestDTO();
        when(userService.updateResyncFreeze(request)).thenReturn(Map.of(123L, "NOT_FROZEN"));

        var response = userController.updateResyncFreeze(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).updateResyncFreeze(request);
    }

    @Test
    void getResyncRequestsReturnsPage() {
        var request = new com.mdtlabs.coreplatform.userservice.model.ResyncListRequestDTO();
        when(userService.getResyncRequests(request)).thenReturn(new com.mdtlabs.coreplatform.commonservice.common.model.dto
                .ResponseListDTO<>(List.of(new com.mdtlabs.coreplatform.userservice.model.ResyncRequestDetailsDTO()), 1L));

        var response = userController.getResyncRequests(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService, times(1)).getResyncRequests(request);
    }
}
