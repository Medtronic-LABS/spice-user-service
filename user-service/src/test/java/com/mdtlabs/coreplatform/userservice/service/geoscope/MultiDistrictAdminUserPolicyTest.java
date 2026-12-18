package com.mdtlabs.coreplatform.userservice.service.geoscope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScopeResolver;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.userservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class MultiDistrictAdminUserPolicyTest {

    private static final Long CALLER_ID = 1L;
    private static final Long TARGET_ID = 10L;
    private static final String DSO = MultiDistrictAdminUserPolicy.ROLE_MULTI_DISTRICT_ADMIN;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private MultiDistrictAdminUserPolicy policy;

    private MockedStatic<UserContextHolder> userContextHolderMock;

    @BeforeEach
    void setUp() {
        userContextHolderMock = Mockito.mockStatic(UserContextHolder.class);
    }

    @AfterEach
    void tearDown() {
        userContextHolderMock.close();
    }

    // --- who the policy applies to ---

    @Test
    void appliesToCurrentUser_dsoRoleInToken_isTrueWithoutADatabaseCall() {
        loggedInAs(DSO);

        assertTrue(policy.appliesToCurrentUser());
        verify(userRepository, never()).existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(anyLong(), anyString());
    }

    @Test
    void appliesToCurrentUser_roleGrantedAfterLogin_isReadFromTheDatabase() {
        loggedInAs(Constants.ROLE_AREA_MANAGER);
        when(userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(CALLER_ID, DSO)).thenReturn(true);

        assertTrue(policy.appliesToCurrentUser());
    }

    @Test
    void appliesToCurrentUser_otherRole_isFalse() {
        loggedInAs(Constants.ROLE_HO);

        assertFalse(policy.appliesToCurrentUser());
    }

    @Test
    void appliesToCurrentUser_noLoggedInUser_isFalse() {
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(null);

        assertFalse(policy.appliesToCurrentUser());
    }

    // --- create and update: assignable roles ---

    @Test
    void assertRolesAssignable_otherCaller_isNotRestricted() {
        loggedInAs(Constants.ROLE_HO);

        policy.assertRolesAssignable(Set.of(role(1L, Constants.ROLE_HO, "SPICE")), null);

        verify(userRepository, never()).findRolesByUserId(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"SHASTIYA_KORMI", "PO", "FO", "AREA_MANAGER", "DIVISIONAL_MANAGER", "NURSE", "CHCP", "HE",
            "TECHNICAL_TELECOUNSELOR", "NON_TECHNICAL_TELECOUNSELOR"})
    void assertRolesAssignable_dsoCreatingAnAssignableRole_isAllowed(String roleName) {
        loggedInAs(DSO);

        policy.assertRolesAssignable(Set.of(role(2L, roleName, "SPICE")), null);
    }

    @ParameterizedTest
    @ValueSource(strings = {"HO", "MULTI_DISTRICT_ADMIN", "SUPER_ADMIN", "REGION_ADMIN", "CFR_REGION_ADMIN"})
    void assertRolesAssignable_dsoCreatingAnotherRole_isRejected(String roleName) {
        loggedInAs(DSO);
        Set<Role> roles = Set.of(role(3L, roleName, "SPICE"));

        BadRequestException error = assertThrows(BadRequestException.class,
                () -> policy.assertRolesAssignable(roles, null));
        assertTrue(error.getMessage().contains(roleName), error.getMessage());
    }

    @Test
    void assertRolesAssignable_dsoAddingReportAdminOnCreate_isRejected() {
        loggedInAs(DSO);
        Set<Role> roles = Set.of(role(2L, Constants.ROLE_AREA_MANAGER, "SPICE"), reportAdmin());

        assertThrows(BadRequestException.class, () -> policy.assertRolesAssignable(roles, null));
    }

    @Test
    void assertRolesAssignable_divisionScopedTelecounselor_isRejectedUntilItMovesToDistrict() {
        loggedInAs(DSO);
        Role divisionTc = role(4L, Constants.ROLE_TECHNICAL_TELECOUNSELOR, "SPICE");
        divisionTc.setGeoScopeLevel(GeoScopeResolver.LEVEL_DIVISION);
        Role districtTc = role(5L, Constants.ROLE_NON_TECHNICAL_TELECOUNSELOR, "SPICE");
        districtTc.setGeoScopeLevel(GeoScopeResolver.LEVEL_DISTRICT);

        Set<Role> divisionRoles = Set.of(divisionTc);
        assertThrows(BadRequestException.class, () -> policy.assertRolesAssignable(divisionRoles, null));
        policy.assertRolesAssignable(Set.of(districtTc), null);
    }

    @Test
    void assertRolesAssignable_dsoUpdateKeepingTheUsersReportAdmin_isAllowed() {
        loggedInAs(DSO);
        Role areaManager = role(2L, Constants.ROLE_AREA_MANAGER, "SPICE");
        List<Role> current = List.of(areaManager, reportAdmin());
        Set<Role> requested = Set.of(areaManager, reportAdmin());
        when(userRepository.findRolesByUserId(TARGET_ID)).thenReturn(current);

        policy.assertRolesAssignable(requested, TARGET_ID);
    }

    @Test
    void assertRolesAssignable_dsoUpdateAddingReportAdmin_isRejected() {
        loggedInAs(DSO);
        Role areaManager = role(2L, Constants.ROLE_AREA_MANAGER, "SPICE");
        when(userRepository.findRolesByUserId(TARGET_ID)).thenReturn(List.of(areaManager));
        Set<Role> requested = Set.of(areaManager, reportAdmin());

        assertThrows(BadRequestException.class, () -> policy.assertRolesAssignable(requested, TARGET_ID));
    }

    @Test
    void assertRolesAssignable_dsoUpdateLeavingOnlyReportAdmin_isRejected() {
        loggedInAs(DSO);
        List<Role> current = List.of(role(2L, Constants.ROLE_AREA_MANAGER, "SPICE"), reportAdmin());
        Set<Role> requested = Set.of(reportAdmin());
        when(userRepository.findRolesByUserId(TARGET_ID)).thenReturn(current);

        assertThrows(BadRequestException.class, () -> policy.assertRolesAssignable(requested, TARGET_ID));
    }

    // --- see and change: target users ---

    @Test
    void assertUserManageable_otherCaller_isNotRestricted() {
        loggedInAs(Constants.ROLE_HO);

        policy.assertUserManageable(TARGET_ID);

        verify(userRepository, never()).findRolesByUserId(any());
    }

    @Test
    void assertUserManageable_dsoOwnAccount_isAllowed() {
        loggedInAs(DSO);

        policy.assertUserManageable(CALLER_ID);

        verify(userRepository, never()).findRolesByUserId(any());
    }

    @Test
    void assertUserManageable_assignableRoleWithReportAdmin_isAllowed() {
        loggedInAs(DSO);
        List<Role> current = List.of(role(2L, Constants.ROLE_DIVISIONAL_MANAGER, "SPICE"), reportAdmin());
        when(userRepository.findRolesByUserId(TARGET_ID)).thenReturn(current);

        policy.assertUserManageable(TARGET_ID);
    }

    @Test
    void assertUserManageable_hoUser_isForbidden() {
        assertTargetForbidden(List.of(role(6L, Constants.ROLE_HO, "SPICE"), reportAdmin()));
    }

    @Test
    void assertUserManageable_otherDso_isForbidden() {
        assertTargetForbidden(List.of(role(7L, DSO, "SPICE"), reportAdmin()));
    }

    @Test
    void assertUserManageable_reportOnlyUser_isForbidden() {
        assertTargetForbidden(List.of(reportAdmin()));
    }

    @Test
    void assertUserManageable_assignableRoleWithAnAdminRole_isForbidden() {
        assertTargetForbidden(List.of(role(2L, Constants.ROLE_SHASTIYA_KORMI, "SPICE"),
                role(8L, Constants.ROLE_SUPER_ADMIN, "SPICE")));
    }

    @Test
    void assertUserManageable_userWithNoRoles_isForbidden() {
        assertTargetForbidden(List.of());
    }

    // --- user list ---

    @Test
    void visibleRoleNames_noFilter_givesEveryAssignableRole() {
        assertEquals(MultiDistrictAdminUserPolicy.ASSIGNABLE_ROLE_NAMES, new HashSet<>(policy.visibleRoleNames(null)));
        assertEquals(MultiDistrictAdminUserPolicy.ASSIGNABLE_ROLE_NAMES,
                new HashSet<>(policy.visibleRoleNames(List.of())));
    }

    @Test
    void visibleRoleNames_filter_keepsOnlyAssignableRoles() {
        List<String> visible = policy.visibleRoleNames(List.of(Constants.ROLE_HO, Constants.ROLE_AREA_MANAGER,
                Constants.ROLE_SUPER_ADMIN, Constants.ROLE_NURSE));

        assertEquals(List.of(Constants.ROLE_AREA_MANAGER, Constants.ROLE_NURSE), visible);
    }

    @Test
    void hiddenRoleNames_areEveryRoleThatIsNeitherAssignableNorAReportRole() {
        List<Role> allRoles = List.of(
                role(1L, Constants.ROLE_AREA_MANAGER, "SPICE"),
                role(2L, Constants.ROLE_HO, "SPICE"),
                role(3L, DSO, "SPICE"),
                role(4L, Constants.ROLE_SUPER_ADMIN, "SPICE"),
                role(5L, "INSIGHTS_USER", "INSIGHTS"),
                reportAdmin());
        when(roleRepository.findAll()).thenReturn(allRoles);

        assertEquals(Set.of(Constants.ROLE_HO, DSO, Constants.ROLE_SUPER_ADMIN, "INSIGHTS_USER"),
                new HashSet<>(policy.hiddenRoleNames()));
    }

    @Test
    void isUserManageable_matchesAssertUserManageableWithoutThrowing() {
        loggedInAs(Constants.ROLE_HO);
        assertTrue(policy.isUserManageable(TARGET_ID));

        loggedInAs(DSO);
        assertTrue(policy.isUserManageable(CALLER_ID));
        List<Role> manageable = List.of(role(2L, Constants.ROLE_DIVISIONAL_MANAGER, "SPICE"), reportAdmin());
        List<Role> headOffice = List.of(role(6L, Constants.ROLE_HO, "SPICE"));
        when(userRepository.findRolesByUserId(TARGET_ID)).thenReturn(manageable);
        assertTrue(policy.isUserManageable(TARGET_ID));
        when(userRepository.findRolesByUserId(TARGET_ID)).thenReturn(headOffice);
        assertFalse(policy.isUserManageable(TARGET_ID));
    }

    private void assertTargetForbidden(List<Role> targetRoles) {
        loggedInAs(DSO);
        when(userRepository.findRolesByUserId(TARGET_ID)).thenReturn(targetRoles);

        assertThrows(ForbiddenException.class, () -> policy.assertUserManageable(TARGET_ID));
    }

    private void loggedInAs(String roleName) {
        Role role = role(50L, roleName, "SPICE");
        UserContextDTO user = new UserContextDTO();
        user.setId(CALLER_ID);
        user.setRoles(List.of(role));
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
    }

    private static Role reportAdmin() {
        return role(99L, "REPORT_ADMIN", Constants.GROUP_NAME_REPORTS);
    }

    private static Role role(Long id, String name, String groupName) {
        Role role = new Role();
        role.setId(id);
        role.setName(name);
        role.setGroupName(groupName);
        return role;
    }
}
