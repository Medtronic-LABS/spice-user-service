package com.mdtlabs.coreplatform.userservice.service.geoscope;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScope;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScopeResolver;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Branch;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;
import com.mdtlabs.coreplatform.userservice.repository.BranchRepository;
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.DistrictRepository;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDistrictRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDivisionRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserGeoScopeRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.repository.VillageRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GeoScopeServiceTest {

    @InjectMocks
    private GeoScopeServiceImpl geoScopeService;

    @Mock
    com.mdtlabs.coreplatform.userservice.service.geoscope.MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy;

    @Mock
    private UserChiefdomRepository userChiefdomRepository;

    @Mock
    private UserDistrictRepository userDistrictRepository;

    @Mock
    private UserDivisionRepository userDivisionRepository;

    @Mock
    private ChiefdomRepository chiefdomRepository;

    @Mock
    private DistrictRepository districtRepository;

    @Mock
    private UserGeoScopeRepository userGeoScopeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private VillageRepository villageRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    private MockedStatic<UserContextHolder> userContextHolderMock;

    @BeforeEach
    void setUp() {
        userContextHolderMock = Mockito.mockStatic(UserContextHolder.class);
        when(userRepository.findActiveGeoScopeLevelsByUserId(anyLong())).thenReturn(List.of());
    }

    @AfterEach
    void tearDown() {
        userContextHolderMock.close();
    }

    @Test
    void resolveForCurrentUser_returnsUnrestrictedForNonScopedRole() {
        UserContextDTO user = userWithRole(Constants.ROLE_SUPER_ADMIN);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);

        GeoScope scope = geoScopeService.resolveForCurrentUser();

        assertFalse(scope.isGeoScoped());
    }

    @Test
    void resolveForCurrentUser_returnsAreaManagerScopeFromUserChiefdom() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        GeoScope scope = geoScopeService.resolveForCurrentUser();

        assertTrue(scope.isGeoScoped());
        assertEquals(GeoScope.ScopeType.CHIEFDOM, scope.getScopeType());
        assertEquals(List.of(4L), scope.getChiefdomIds());
        assertEquals(List.of(1L), scope.getDistrictIds());
    }

    @Test
    void resolveForCurrentUser_returnsDivisionalManagerScopeFromUserDistrict() {
        UserContextDTO user = userWithRole(Constants.ROLE_DIVISIONAL_MANAGER);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L));

        GeoScope scope = geoScopeService.resolveForCurrentUser();

        assertTrue(scope.isGeoScoped());
        assertEquals(GeoScope.ScopeType.DISTRICT, scope.getScopeType());
        assertEquals(List.of(1L), scope.getDistrictIds());
    }

    @Test
    void resolveForCurrentUser_returnsHeadOfficeScopeFromUserDistrict() {
        UserContextDTO user = userWithRole(Constants.ROLE_HO);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L, 2L));

        GeoScope scope = geoScopeService.resolveForCurrentUser();

        assertTrue(scope.isGeoScoped());
        assertEquals(GeoScope.ScopeType.DISTRICT, scope.getScopeType());
        assertEquals(List.of(1L, 2L), scope.getDistrictIds());
    }

    /**
     * No seeded role uses DIVISION after UHIS-3896, but the level is kept for a future role that needs
     * whole divisions, so its resolution is still covered here with a role that exists only in this test.
     */
    @Test
    void resolveForCurrentUser_returnsDivisionScopeFromUserDivision() {
        UserContextDTO user = userWithRoleAtLevel("FUTURE_DIVISION_ROLE", GeoScopeResolver.LEVEL_DIVISION);
        District assignedDistrict = new District();
        assignedDistrict.setId(1L);
        assignedDistrict.setDivisionId(7L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDivisionRepository.findDivisionIdsByUserId(1L)).thenReturn(List.of(7L));
        when(districtRepository.findActiveDistrictsByDivisionIdIn(List.of(7L)))
                .thenReturn(List.of(assignedDistrict));

        GeoScope scope = geoScopeService.resolveForCurrentUser();

        assertTrue(scope.isGeoScoped());
        assertEquals(GeoScope.ScopeType.DIVISION, scope.getScopeType());
        assertEquals(List.of(7L), scope.getDivisionIds());
        assertEquals(List.of(1L), scope.getDistrictIds());
    }

    /**
     * UHIS-3896 acceptance criteria: a telecounselor tagged to a division (e.g. Dhaka) and one of its
     * districts (e.g. Gazipur) sees only that district, never every district in the division.
     */
    @Test
    void resolveForCurrentUser_telecounselorIsScopedToAssignedDistrictsNotWholeDivision() {
        UserContextDTO user = userWithRole(Constants.ROLE_TECHNICAL_TELECOUNSELOR);
        List<District> dhakaDistricts = List.of(buildDistrict(1L, 7L), buildDistrict(2L, 7L), buildDistrict(3L, 7L));
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDivisionRepository.findDivisionIdsByUserId(1L)).thenReturn(List.of(7L));
        when(districtRepository.findActiveDistrictsByDivisionIdIn(List.of(7L))).thenReturn(dhakaDistricts);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(2L));

        GeoScope scope = geoScopeService.resolveForCurrentUser();

        assertEquals(GeoScope.ScopeType.DISTRICT, scope.getScopeType());
        assertEquals(List.of(2L), scope.getDistrictIds());
        assertTrue(scope.getDivisionIds().isEmpty());
        verify(userDivisionRepository, never()).findDivisionIdsByUserId(anyLong());
    }

    /**
     * UHIS-3896 acceptance criteria: a non-technical telecounselor with a division but no district has
     * no access, instead of the whole division it had under DIVISION scope.
     */
    @Test
    void resolveForCurrentUser_telecounselorWithDivisionButNoDistrictHasNoAccess() {
        UserContextDTO user = userWithRole(Constants.ROLE_NON_TECHNICAL_TELECOUNSELOR);
        List<District> divisionDistricts = List.of(buildDistrict(1L, 7L));
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDivisionRepository.findDivisionIdsByUserId(1L)).thenReturn(List.of(7L));
        when(districtRepository.findActiveDistrictsByDivisionIdIn(List.of(7L))).thenReturn(divisionDistricts);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of());

        assertTrue(geoScopeService.isGeoScopedWithNoAccess());

        SearchRequestDTO request = new SearchRequestDTO();
        geoScopeService.applyUserListScope(request);
        assertEquals(List.of(-1L), request.getDistrictIds());
    }

    /**
     * UHIS-3896: no re-login is needed. A session started before the migration still carries DIVISION
     * for the telecounselor role in its token; the database now says DISTRICT, and DISTRICT wins.
     */
    @Test
    void resolveForCurrentUser_staleDivisionInTokenIsOverriddenByDistrictInDatabase() {
        UserContextDTO user = userWithRoleAtLevel(Constants.ROLE_TECHNICAL_TELECOUNSELOR,
                GeoScopeResolver.LEVEL_DIVISION);
        List<District> divisionDistricts = List.of(buildDistrict(1L, 7L), buildDistrict(2L, 7L));
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userRepository.findActiveGeoScopeLevelsByUserId(1L))
                .thenReturn(List.of(GeoScopeResolver.LEVEL_DISTRICT));
        when(userDivisionRepository.findDivisionIdsByUserId(1L)).thenReturn(List.of(7L));
        when(districtRepository.findActiveDistrictsByDivisionIdIn(List.of(7L))).thenReturn(divisionDistricts);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(2L));

        GeoScope scope = geoScopeService.resolveForCurrentUser();

        assertEquals(GeoScope.ScopeType.DISTRICT, scope.getScopeType());
        assertEquals(List.of(2L), scope.getDistrictIds());
    }

    /**
     * UHIS-3593 acceptance criteria: a role created through seed data only (geo_scope_level +
     * user_division rows), never referenced by name anywhere in this class or GeoScopeResolver,
     * must still get filtered correctly - purely from its geo_scope_level.
     */
    @Test
    void resolveForCurrentUser_scopesBrandNewSeedOnlyDivisionRoleWithNoCodeChange() {
        UserContextDTO user = new UserContextDTO();
        user.setId(1L);
        Role seedOnlyRole = new Role();
        seedOnlyRole.setName("DSO_TEST_SEED_ONLY_ROLE");
        seedOnlyRole.setGeoScopeLevel(GeoScopeResolver.LEVEL_DIVISION);
        user.setRoles(List.of(seedOnlyRole));
        District assignedDistrict = new District();
        assignedDistrict.setId(5L);
        assignedDistrict.setDivisionId(9L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDivisionRepository.findDivisionIdsByUserId(1L)).thenReturn(List.of(9L));
        when(districtRepository.findActiveDistrictsByDivisionIdIn(List.of(9L)))
                .thenReturn(List.of(assignedDistrict));

        SearchRequestDTO request = new SearchRequestDTO();
        geoScopeService.applyUserListScope(request);

        assertEquals(List.of(5L), request.getDistrictIds());
    }

    /**
     * UHIS-3593 P1 fix: a session created before this role's geoScopeLevel existed carries the
     * role with a null level (not missing from the token - the role name is still there). Before
     * the fix this was silently treated as unrestricted (fail-open). The database fallback must
     * kick in even though the role name is present in the token.
     */
    @Test
    void resolveForCurrentUser_staleTokenRolePresentWithNullLevel_fallsBackToDatabase() {
        UserContextDTO user = new UserContextDTO();
        user.setId(1L);
        Role staleAreaManagerRole = new Role();
        staleAreaManagerRole.setName(Constants.ROLE_AREA_MANAGER);
        staleAreaManagerRole.setGeoScopeLevel(null);
        user.setRoles(List.of(staleAreaManagerRole));
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userRepository.findActiveGeoScopeLevelsByUserId(1L))
                .thenReturn(List.of(GeoScopeResolver.LEVEL_CHIEFDOM));
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        GeoScope scope = geoScopeService.resolveForCurrentUser();

        assertTrue(scope.isGeoScoped());
        assertEquals(GeoScope.ScopeType.CHIEFDOM, scope.getScopeType());
        assertEquals(List.of(4L), scope.getChiefdomIds());
    }

    /**
     * UHIS-3593 P1 fix: a role granted after the session started is missing from the token
     * entirely (not just null-leveled). The database fallback is driven by the user's current DB
     * state, not by a hardcoded role-name list, so this also works for any role - not just
     * AM/DM/HO.
     */
    @Test
    void resolveForCurrentUser_roleMissingFromTokenEntirely_fallsBackToDatabaseForAnyRole() {
        UserContextDTO user = new UserContextDTO();
        user.setId(1L);
        user.setRoles(List.of());
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userRepository.findActiveGeoScopeLevelsByUserId(1L))
                .thenReturn(List.of(GeoScopeResolver.LEVEL_DISTRICT));
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L, 2L));

        GeoScope scope = geoScopeService.resolveForCurrentUser();

        assertTrue(scope.isGeoScoped());
        assertEquals(GeoScope.ScopeType.DISTRICT, scope.getScopeType());
        assertEquals(List.of(1L, 2L), scope.getDistrictIds());
    }

    @Test
    void assertDistrictAndChiefdomAccessible_allowsInScopeAreaManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        geoScopeService.assertDistrictAndChiefdomAccessible(1L, 4L);
    }

    @Test
    void assertDistrictAndChiefdomAccessible_rejectsOutOfScopeChiefdomForAreaManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        assertThrows(ForbiddenException.class,
                () -> geoScopeService.assertDistrictAndChiefdomAccessible(1L, 99L));
    }

    @Test
    void applyUserListScope_setsAllowedChiefdomsForAreaManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        SearchRequestDTO request = new SearchRequestDTO();
        geoScopeService.applyUserListScope(request);

        assertEquals(List.of(4L), request.getChiefdomIds());
    }

    @Test
    void applyUserListScope_setsAllowedDistrictsForDivisionalManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_DIVISIONAL_MANAGER);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L, 2L));

        SearchRequestDTO request = new SearchRequestDTO();
        geoScopeService.applyUserListScope(request);

        assertEquals(List.of(1L, 2L), request.getDistrictIds());
    }

    @Test
    void applyUserListScope_setsAllowedDistrictsForHeadOffice() {
        UserContextDTO user = userWithRole(Constants.ROLE_HO);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L, 2L));

        SearchRequestDTO request = new SearchRequestDTO();
        geoScopeService.applyUserListScope(request);

        assertEquals(List.of(1L, 2L), request.getDistrictIds());
    }

    @Test
    void applyUserListScope_rejectsOutOfScopeDistrictForDivisionalManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_DIVISIONAL_MANAGER);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L, 2L));

        SearchRequestDTO request = new SearchRequestDTO();
        request.setDistrictIds(List.of(99L));

        assertThrows(ForbiddenException.class, () -> geoScopeService.applyUserListScope(request));
    }

    @Test
    void applyUserListScope_rejectsOutOfScopeDistrictForAreaManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        SearchRequestDTO request = new SearchRequestDTO();
        request.setDistrictIds(List.of(99L));

        assertThrows(ForbiddenException.class, () -> geoScopeService.applyUserListScope(request));
    }

    @Test
    void applyUserListScope_rejectsOutOfScopeChiefdomForAreaManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        SearchRequestDTO request = new SearchRequestDTO();
        request.setChiefdomIds(List.of(999L));

        assertThrows(ForbiddenException.class, () -> geoScopeService.applyUserListScope(request));
    }

    @Test
    void assertDistrictAndChiefdomAccessible_allowsInScopeHeadOffice() {
        UserContextDTO user = userWithRole(Constants.ROLE_HO);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L));

        geoScopeService.assertDistrictAndChiefdomAccessible(1L, null);
    }

    @Test
    void isUserInScope_returnsTrueForUnrestrictedUser() {
        UserContextDTO user = userWithRole(Constants.ROLE_SUPER_ADMIN);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);

        assertTrue(geoScopeService.isUserInScope(10L));
    }

    @Test
    void isUserInScope_returnsFalseForOutOfScopeAreaManagerTarget() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));
        when(userGeoScopeRepository.findUserGeoIds(10L)).thenReturn(List.<Object[]>of(new Object[]{1L, 99L}));

        assertFalse(geoScopeService.isUserInScope(10L));
    }

    @Test
    void assertUserAccessible_allowsUserInAreaManagerScope() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));
        when(userGeoScopeRepository.findUserGeoIds(10L)).thenReturn(List.<Object[]>of(new Object[]{1L, 4L}));

        geoScopeService.assertUserAccessible(10L);
    }

    @Test
    void assertUserAccessible_rejectsUserOutsideAreaManagerScope() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));
        when(userGeoScopeRepository.findUserGeoIds(10L)).thenReturn(List.<Object[]>of(new Object[]{1L, 99L}));

        assertThrows(ForbiddenException.class, () -> geoScopeService.assertUserAccessible(10L));
    }

    @Test
    void assertUserAccessible_inScopeUser_alsoAsksTheMultiDistrictAdminPolicy() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));
        when(userGeoScopeRepository.findUserGeoIds(10L)).thenReturn(List.<Object[]>of(new Object[]{1L, 4L}));
        doThrow(new ForbiddenException(1001)).when(multiDistrictAdminUserPolicy).assertUserManageable(10L);

        assertThrows(ForbiddenException.class, () -> geoScopeService.assertUserAccessible(10L));
    }

    @Test
    void assertUserAccessible_outOfScopeUser_isRefusedBeforeThePolicyIsAsked() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));
        when(userGeoScopeRepository.findUserGeoIds(10L)).thenReturn(List.<Object[]>of(new Object[]{1L, 99L}));

        assertThrows(ForbiddenException.class, () -> geoScopeService.assertUserAccessible(10L));
        verifyNoInteractions(multiDistrictAdminUserPolicy);
    }

    @Test
    void assertUserRequestInScope_validatesVillageAssignments() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        Village village = new Village();
        village.setDistrictId(1L);
        village.setChiefdomId(4L);
        UserRequestDTO request = new UserRequestDTO();
        request.setVillages(List.of(village));

        geoScopeService.assertUserRequestInScope(request);
    }

    @Test
    void assertUserRequestInScope_rejectsOutOfScopeTenant() {
        UserContextDTO user = userWithRole(Constants.ROLE_DIVISIONAL_MANAGER);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L));

        Organization organization = new Organization();
        organization.setFormName(Constants.FORM_NAME_DISTRICT);
        organization.setFormDataId(99L);
        when(organizationRepository.findByIdAndIsDeletedFalse(5L)).thenReturn(organization);

        UserRequestDTO request = new UserRequestDTO();
        request.setTenantId(5L);

        assertThrows(ForbiddenException.class, () -> geoScopeService.assertUserRequestInScope(request));
    }

    @Test
    void assertUserRequestInScope_validatesBranchAssignments() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        Branch branch = new Branch();
        branch.setDistrictId(1L);
        branch.setChiefdomId(4L);
        when(branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(Set.of(7L))).thenReturn(List.of(branch));

        UserRequestDTO request = new UserRequestDTO();
        request.setBranchIds(List.of(7L));

        geoScopeService.assertUserRequestInScope(request);
    }

    @Test
    void isGeoScopedWithNoAccess_returnsTrueWhenAreaManagerHasNoChiefdoms() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of());

        assertTrue(geoScopeService.isGeoScopedWithNoAccess());
    }

    /**
     * UHIS-3593: geoScopeLevel set here (not read anywhere else in this file) is what
     * GeoScopeResolver actually keys off now, instead of the role name.
     */
    private UserContextDTO userWithRole(String roleName) {
        return userWithRoleAtLevel(roleName, geoScopeLevelFor(roleName));
    }

    private UserContextDTO userWithRoleAtLevel(String roleName, String geoScopeLevel) {
        UserContextDTO user = new UserContextDTO();
        user.setId(1L);
        Role role = new Role();
        role.setName(roleName);
        role.setGeoScopeLevel(geoScopeLevel);
        user.setRoles(List.of(role));
        return user;
    }

    private District buildDistrict(Long id, Long divisionId) {
        District district = new District();
        district.setId(id);
        district.setDivisionId(divisionId);
        return district;
    }

    private String geoScopeLevelFor(String roleName) {
        if (Constants.ROLE_AREA_MANAGER.equals(roleName)) {
            return GeoScopeResolver.LEVEL_CHIEFDOM;
        }
        if (Constants.ROLE_DIVISIONAL_MANAGER.equals(roleName) || Constants.ROLE_HO.equals(roleName)
                || Constants.ROLE_TECHNICAL_TELECOUNSELOR.equals(roleName)
                || Constants.ROLE_NON_TECHNICAL_TELECOUNSELOR.equals(roleName)) {
            return GeoScopeResolver.LEVEL_DISTRICT;
        }
        return null;
    }

    private Chiefdom buildChiefdom(Long id, Long districtId) {
        Chiefdom chiefdom = new Chiefdom();
        chiefdom.setId(id);
        chiefdom.setDistrictId(districtId);
        return chiefdom;
    }

    // ---- UHIS-3796: assertTenantInScope and filterUsersInScope ----

    private void loginAsDivisionalManagerOfDistrict1() {
        UserContextDTO user = userWithRole(Constants.ROLE_DIVISIONAL_MANAGER);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L));
    }

    private static Organization organization(Long id, String formName, Long formDataId) {
        Organization organization = new Organization();
        organization.setId(id);
        organization.setFormName(formName);
        organization.setFormDataId(formDataId);
        return organization;
    }

    @Test
    void assertTenantInScope_unscopedCallerAlwaysPasses() {
        UserContextDTO user = userWithRole(Constants.ROLE_SUPER_ADMIN);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);

        assertDoesNotThrow(() -> geoScopeService.assertTenantInScope(null));
        verifyNoInteractions(organizationRepository);
    }

    @Test
    void assertTenantInScope_inactiveFacilityInScope_passes() {
        loginAsDivisionalManagerOfDistrict1();
        Organization facility = organization(50L, Constants.FORM_NAME_HEALTH_FACILITY, 7L);
        when(organizationRepository.findByIdAndIsDeletedFalse(50L)).thenReturn(facility);
        List<Object[]> geo = new java.util.ArrayList<>();
        geo.add(new Object[] {1L, 4L});
        when(userGeoScopeRepository.findHealthFacilityGeoInAnyState(7L)).thenReturn(geo);

        assertDoesNotThrow(() -> geoScopeService.assertTenantInScope(50L));
    }

    @Test
    void assertTenantInScope_facilityInAnotherDistrict_isForbidden() {
        loginAsDivisionalManagerOfDistrict1();
        Organization facility = organization(50L, Constants.FORM_NAME_HEALTH_FACILITY, 7L);
        when(organizationRepository.findByIdAndIsDeletedFalse(50L)).thenReturn(facility);
        List<Object[]> geo = new java.util.ArrayList<>();
        geo.add(new Object[] {2L, 8L});
        when(userGeoScopeRepository.findHealthFacilityGeoInAnyState(7L)).thenReturn(geo);

        assertThrows(ForbiddenException.class, () -> geoScopeService.assertTenantInScope(50L));
    }

    @Test
    void assertTenantInScope_missingUnknownOrCountryTenant_isForbiddenForAScopedCaller() {
        loginAsDivisionalManagerOfDistrict1();
        Organization country = organization(60L, "country", 1L);
        when(organizationRepository.findByIdAndIsDeletedFalse(60L)).thenReturn(country);

        assertThrows(ForbiddenException.class, () -> geoScopeService.assertTenantInScope(null));
        assertThrows(ForbiddenException.class, () -> geoScopeService.assertTenantInScope(99L));
        assertThrows(ForbiddenException.class, () -> geoScopeService.assertTenantInScope(60L));
    }

    @Test
    void filterUsersInScope_unscopedCallerSeesEveryone() {
        UserContextDTO user = userWithRole(Constants.ROLE_SUPER_ADMIN);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);

        assertEquals(java.util.Set.of(5L, 6L), geoScopeService.filterUsersInScope(List.of(5L, 6L)));
    }

    @Test
    void filterUsersInScope_keepsUsersInTheCallersDistrictsOnly_andForADsoOnlyManageableOnes() {
        loginAsDivisionalManagerOfDistrict1();
        List<Object[]> inDistrict1 = new java.util.ArrayList<>();
        inDistrict1.add(new Object[] {1L, null});
        List<Object[]> inDistrict2 = new java.util.ArrayList<>();
        inDistrict2.add(new Object[] {2L, null});
        when(userGeoScopeRepository.findUserGeoIds(5L)).thenReturn(inDistrict1);
        when(userGeoScopeRepository.findUserGeoIds(6L)).thenReturn(inDistrict2);
        when(userGeoScopeRepository.findUserGeoIds(7L)).thenReturn(inDistrict1);

        assertEquals(java.util.Set.of(5L, 7L), geoScopeService.filterUsersInScope(List.of(5L, 6L, 7L)));

        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        when(multiDistrictAdminUserPolicy.isUserManageable(5L)).thenReturn(true);
        when(multiDistrictAdminUserPolicy.isUserManageable(7L)).thenReturn(false);

        assertEquals(java.util.Set.of(5L), geoScopeService.filterUsersInScope(List.of(5L, 6L, 7L)));
    }

    @Test
    void filterUsersInArea_checksLocationOnly_evenForADso() {
        loginAsDivisionalManagerOfDistrict1();
        List<Object[]> inDistrict1 = new java.util.ArrayList<>();
        inDistrict1.add(new Object[] {1L, null});
        List<Object[]> inDistrict2 = new java.util.ArrayList<>();
        inDistrict2.add(new Object[] {2L, null});
        when(userGeoScopeRepository.findUserGeoIds(5L)).thenReturn(inDistrict1);
        when(userGeoScopeRepository.findUserGeoIds(6L)).thenReturn(inDistrict2);
        when(userGeoScopeRepository.findUserGeoIds(7L)).thenReturn(inDistrict1);

        assertEquals(java.util.Set.of(5L, 7L), geoScopeService.filterUsersInArea(List.of(5L, 6L, 7L)));
        verify(multiDistrictAdminUserPolicy, never()).appliesToCurrentUser();
        verify(multiDistrictAdminUserPolicy, never()).isUserManageable(anyLong());
    }

    @Test
    void assertOrganizationReadable_notADso_isANoOp() {
        loginAsDivisionalManagerOfDistrict1();
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(false);

        assertDoesNotThrow(() -> geoScopeService.assertOrganizationReadable(50L));
        verifyNoInteractions(organizationRepository);
    }

    @Test
    void assertOrganizationReadable_dsoMayReadTheCountryAndAnUnknownId() {
        loginAsDivisionalManagerOfDistrict1();
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        Organization country = organization(60L, Constants.FORM_NAME_COUNTRY, 1L);
        when(organizationRepository.findByIdAndIsDeletedFalse(60L)).thenReturn(country);

        assertDoesNotThrow(() -> geoScopeService.assertOrganizationReadable(60L));
        assertDoesNotThrow(() -> geoScopeService.assertOrganizationReadable(99L));
    }

    @Test
    void assertOrganizationReadable_dsoAndFacilityElsewhere_isForbidden_butItsOwnIsReadable() {
        loginAsDivisionalManagerOfDistrict1();
        when(multiDistrictAdminUserPolicy.appliesToCurrentUser()).thenReturn(true);
        Organization facilityElsewhere = organization(50L, Constants.FORM_NAME_HEALTH_FACILITY, 7L);
        Organization ownFacility = organization(51L, Constants.FORM_NAME_HEALTH_FACILITY, 8L);
        when(organizationRepository.findByIdAndIsDeletedFalse(50L)).thenReturn(facilityElsewhere);
        when(organizationRepository.findByIdAndIsDeletedFalse(51L)).thenReturn(ownFacility);
        List<Object[]> elsewhere = new java.util.ArrayList<>();
        elsewhere.add(new Object[] {2L, 9L});
        List<Object[]> own = new java.util.ArrayList<>();
        own.add(new Object[] {1L, 4L});
        when(userGeoScopeRepository.findHealthFacilityGeoInAnyState(7L)).thenReturn(elsewhere);
        when(userGeoScopeRepository.findHealthFacilityGeoInAnyState(8L)).thenReturn(own);

        assertThrows(ForbiddenException.class, () -> geoScopeService.assertOrganizationReadable(50L));
        assertDoesNotThrow(() -> geoScopeService.assertOrganizationReadable(51L));
    }
}