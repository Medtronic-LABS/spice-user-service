package com.mdtlabs.coreplatform.userservice.service.geoscope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDistrictRepository;

@ExtendWith(MockitoExtension.class)
class GeoScopeServiceTest {

    @InjectMocks
    private GeoScopeServiceImpl geoScopeService;

    @Mock
    private UserChiefdomRepository userChiefdomRepository;

    @Mock
    private UserDistrictRepository userDistrictRepository;

    @Mock
    private ChiefdomRepository chiefdomRepository;

    private MockedStatic<UserContextHolder> userContextHolderMock;

    @BeforeEach
    void setUp() {
        userContextHolderMock = Mockito.mockStatic(UserContextHolder.class);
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
        assertEquals(GeoScope.ScopeType.AREA_MANAGER, scope.getScopeType());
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
        assertEquals(GeoScope.ScopeType.DIVISIONAL_MANAGER, scope.getScopeType());
        assertEquals(List.of(1L), scope.getDistrictIds());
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
    void assertDistrictAndChiefdomAccessible_rejectsOutOfScopeDistrictForAreaManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_AREA_MANAGER);
        Chiefdom assignedChiefdom = buildChiefdom(4L, 1L);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userChiefdomRepository.findChiefdomIdsByUserId(1L)).thenReturn(List.of(4L));
        when(chiefdomRepository.findAllById(List.of(4L))).thenReturn(List.of(assignedChiefdom));

        assertThrows(ForbiddenException.class,
                () -> geoScopeService.assertDistrictAndChiefdomAccessible(99L, 4L));
    }

    @Test
    void assertDistrictAndChiefdomAccessible_allowsInScopeDivisionalManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_DIVISIONAL_MANAGER);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L));

        geoScopeService.assertDistrictAndChiefdomAccessible(1L, 4L);
    }

    @Test
    void assertDistrictAndChiefdomAccessible_rejectsOutOfScopeDistrictForDivisionalManager() {
        UserContextDTO user = userWithRole(Constants.ROLE_DIVISIONAL_MANAGER);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);
        when(userDistrictRepository.findDistrictIdsByUserId(1L)).thenReturn(List.of(1L));

        assertThrows(ForbiddenException.class,
                () -> geoScopeService.assertDistrictAndChiefdomAccessible(99L, 4L));
    }

    @Test
    void assertDistrictAndChiefdomAccessible_doesNothingForUnrestrictedUser() {
        UserContextDTO user = userWithRole(Constants.ROLE_SUPER_ADMIN);
        userContextHolderMock.when(UserContextHolder::getUserDto).thenReturn(user);

        geoScopeService.assertDistrictAndChiefdomAccessible(99L, 99L);
    }

    private UserContextDTO userWithRole(String roleName) {
        UserContextDTO user = new UserContextDTO();
        user.setId(1L);
        Role role = new Role();
        role.setName(roleName);
        user.setRoles(List.of(role));
        return user;
    }

    private Chiefdom buildChiefdom(Long id, Long districtId) {
        Chiefdom chiefdom = new Chiefdom();
        chiefdom.setId(id);
        chiefdom.setDistrictId(districtId);
        return chiefdom;
    }
}
