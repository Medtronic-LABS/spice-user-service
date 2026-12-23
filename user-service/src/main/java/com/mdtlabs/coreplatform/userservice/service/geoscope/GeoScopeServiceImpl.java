package com.mdtlabs.coreplatform.userservice.service.geoscope;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScope;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScopeResolver;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Branch;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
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

/**
 * Resolves allowed district/chiefdom IDs for AM/DM/HO from {@code user_chiefdom} and {@code user_district}.
 */
@Service
public class GeoScopeServiceImpl implements GeoScopeService {

    private static final int FORBIDDEN_ERROR_CODE = 1001;

    private final UserChiefdomRepository userChiefdomRepository;
    private final UserDistrictRepository userDistrictRepository;
    private final UserDivisionRepository userDivisionRepository;
    private final ChiefdomRepository chiefdomRepository;
    private final DistrictRepository districtRepository;
    private final UserGeoScopeRepository userGeoScopeRepository;
    private final UserRepository userRepository;
    private final VillageRepository villageRepository;
    private final BranchRepository branchRepository;
    private final OrganizationRepository organizationRepository;
    private final MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy;

    public GeoScopeServiceImpl(UserChiefdomRepository userChiefdomRepository,
                               UserDistrictRepository userDistrictRepository,
                               UserDivisionRepository userDivisionRepository,
                               ChiefdomRepository chiefdomRepository,
                               DistrictRepository districtRepository,
                               UserGeoScopeRepository userGeoScopeRepository,
                               UserRepository userRepository,
                               VillageRepository villageRepository,
                               BranchRepository branchRepository,
                               OrganizationRepository organizationRepository,
                               MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy) {
        this.userChiefdomRepository = userChiefdomRepository;
        this.userDistrictRepository = userDistrictRepository;
        this.userDivisionRepository = userDivisionRepository;
        this.chiefdomRepository = chiefdomRepository;
        this.districtRepository = districtRepository;
        this.userGeoScopeRepository = userGeoScopeRepository;
        this.userRepository = userRepository;
        this.villageRepository = villageRepository;
        this.branchRepository = branchRepository;
        this.organizationRepository = organizationRepository;
        this.multiDistrictAdminUserPolicy = multiDistrictAdminUserPolicy;
    }

    @Override
    public GeoScope resolveForCurrentUser() {
        UserContextDTO user = UserContextHolder.getUserDto();
        if (user == null || user.getId() == null) {
            return GeoScope.unrestricted();
        }
        List<RoleDTO> roles = effectiveRoles(user);
        return GeoScopeResolver.resolve(roles,
                () -> userChiefdomRepository.findChiefdomIdsByUserId(user.getId()),
                this::deriveDistrictIdsFromChiefdoms,
                () -> userDistrictRepository.findDistrictIdsByUserId(user.getId()),
                () -> userDivisionRepository.findDivisionIdsByUserId(user.getId()),
                this::deriveDistrictIdsFromDivisions);
    }

    /**
     * The token's {@code geoScopeLevel} can be missing entirely (a role granted after the session
     * started) or present-but-null (a session that started before this role's level existed in the
     * token at all - a pre-deploy session). Either way, trusting only the token here means those
     * roles are silently treated as unscoped (unrestricted) instead of falling back to the
     * database, which is a fail-open regression. So this always cross-checks the user's current
     * active roles' real {@code geo_scope_level} values in the database and adds any level not
     * already reflected in the token; {@link GeoScopeResolver} just takes the highest level found
     * across all entries, so an extra correct entry alongside a stale/null one is enough to fix it.
     * This also works for any role (not just AM/DM/HO) purely from seed data, with no name list.
     */
    private List<RoleDTO> effectiveRoles(UserContextDTO user) {
        List<RoleDTO> roles = new ArrayList<>(user.getRoles() == null ? List.of() : user.getRoles());
        for (String geoScopeLevel : userRepository.findActiveGeoScopeLevelsByUserId(user.getId())) {
            RoleDTO fallbackRole = new RoleDTO();
            fallbackRole.setGeoScopeLevel(geoScopeLevel);
            roles.add(fallbackRole);
        }
        return roles;
    }

    @Override
    public boolean isGeoScopedWithNoAccess() {
        return resolveForCurrentUser().hasNoAccess();
    }

    @Override
    public void assertDistrictAndChiefdomAccessible(Long districtId, Long chiefdomId) {
        assertDistrictAndChiefdomAccessible(districtId, chiefdomId, resolveForCurrentUser());
    }

    @Override
    public void applyUserListScope(SearchRequestDTO request) {
        GeoScope scope = resolveForCurrentUser();
        if (!scope.isGeoScoped()) {
            return;
        }
        if (scope.hasNoAccess()) {
            request.setDistrictIds(List.of(-1L));
            request.setChiefdomIds(List.of(-1L));
            return;
        }
        if (scope.getScopeType() == GeoScope.ScopeType.CHIEFDOM) {
            applyChiefdomScopedListScope(request, scope);
        } else {
            applyDistrictScopedListScope(request, scope);
        }
    }

    @Override
    public void assertUserAccessible(Long userId) {
        if (userId == null) {
            return;
        }
        GeoScope scope = resolveForCurrentUser();
        if (!scope.isGeoScoped()) {
            return;
        }
        if (scope.hasNoAccess()) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
        if (!isUserInScope(userId, scope)) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
        // A DSO also needs the user's roles to be ones it may manage (UHIS-3796); no-op for other roles.
        multiDistrictAdminUserPolicy.assertUserManageable(userId);
    }

    @Override
    public boolean isUserInScope(Long userId) {
        if (userId == null) {
            return false;
        }
        GeoScope scope = resolveForCurrentUser();
        if (!scope.isGeoScoped()) {
            return true;
        }
        if (scope.hasNoAccess()) {
            return false;
        }
        return isUserInScope(userId, scope);
    }

    @Override
    public void assertUserRequestInScope(UserRequestDTO request) {
        if (request == null) {
            return;
        }
        GeoScope scope = resolveForCurrentUser();
        if (!scope.isGeoScoped()) {
            return;
        }
        if (scope.hasNoAccess()) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
        if (request.getId() != null) {
            assertUserAccessible(request.getId());
        }
        assertIdsAccessible(request.getDistrictIds(), request.getChiefdomIds(), scope);
        assertVillageIdsAccessible(request.getVillageIds(), request.getVillages(), scope);
        assertBranchIdsAccessible(request.getBranchIds(), scope);
        assertTenantAccessible(request.getTenantId(), scope);
    }

    private void assertDistrictAndChiefdomAccessible(Long districtId, Long chiefdomId, GeoScope scope) {
        if (!scope.isGeoScoped()) {
            return;
        }
        if (scope.hasNoAccess()) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
        if (scope.getScopeType() == GeoScope.ScopeType.CHIEFDOM) {
            if (chiefdomId == null || !scope.getChiefdomIds().contains(chiefdomId)) {
                throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
            }
            if (districtId != null && !scope.getDistrictIds().contains(districtId)) {
                throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
            }
            return;
        }
        if (districtId == null || !scope.getDistrictIds().contains(districtId)) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
    }

    private void applyChiefdomScopedListScope(SearchRequestDTO request, GeoScope scope) {
        request.setChiefdomIds(mergeFilterIds(request.getChiefdomIds(), scope.getChiefdomIds()));
        if (request.getDistrictIds() != null && !request.getDistrictIds().isEmpty()) {
            request.setDistrictIds(mergeFilterIds(request.getDistrictIds(), scope.getDistrictIds()));
        }
    }

    private void applyDistrictScopedListScope(SearchRequestDTO request, GeoScope scope) {
        request.setDistrictIds(mergeFilterIds(request.getDistrictIds(), scope.getDistrictIds()));
        if (request.getChiefdomIds() != null && !request.getChiefdomIds().isEmpty()) {
            List<Long> allowedChiefdomIds = findChiefdomIdsInDistricts(scope.getDistrictIds());
            request.setChiefdomIds(mergeFilterIds(request.getChiefdomIds(), allowedChiefdomIds));
        }
    }

    private List<Long> mergeFilterIds(List<Long> requested, List<Long> allowed) {
        if (allowed == null || allowed.isEmpty()) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
        if (requested == null || requested.isEmpty()) {
            return new ArrayList<>(allowed);
        }
        Set<Long> allowedSet = new HashSet<>(allowed);
        Set<Long> requestedSet = new HashSet<>(requested);
        if (!allowedSet.containsAll(requestedSet)) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
        return requested.stream().filter(allowedSet::contains).distinct().toList();
    }

    private boolean isUserInScope(Long userId, GeoScope scope) {
        List<Object[]> geoRows = userGeoScopeRepository.findUserGeoIds(userId);
        if (geoRows == null || geoRows.isEmpty()) {
            return false;
        }
        Set<Long> districtIds = new HashSet<>();
        Set<Long> chiefdomIds = new HashSet<>();
        for (Object[] row : geoRows) {
            if (row[0] != null) {
                districtIds.add(((Number) row[0]).longValue());
            }
            if (row[1] != null) {
                chiefdomIds.add(((Number) row[1]).longValue());
            }
        }
        if (scope.getScopeType() == GeoScope.ScopeType.CHIEFDOM) {
            return chiefdomIds.stream().anyMatch(scope.getChiefdomIds()::contains);
        }
        if (!districtIds.isEmpty()) {
            return districtIds.stream().anyMatch(scope.getDistrictIds()::contains);
        }
        return chiefdomIds.stream()
                .map(this::resolveDistrictIdForChiefdom)
                .filter(Objects::nonNull)
                .anyMatch(scope.getDistrictIds()::contains);
    }

    private void assertIdsAccessible(List<Long> districtIds, List<Long> chiefdomIds, GeoScope scope) {
        boolean chiefdomScoped = scope.getScopeType() == GeoScope.ScopeType.CHIEFDOM;
        if (districtIds != null) {
            for (Long districtId : districtIds) {
                if (districtId != null && !scope.getDistrictIds().contains(districtId)) {
                    throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
                }
            }
        }
        if (chiefdomIds != null) {
            for (Long chiefdomId : chiefdomIds) {
                if (chiefdomId != null && chiefdomScoped
                        && !scope.getChiefdomIds().contains(chiefdomId)) {
                    throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
                }
                if (chiefdomId != null && !chiefdomScoped) {
                    Long districtId = resolveDistrictIdForChiefdom(chiefdomId);
                    if (districtId == null || !scope.getDistrictIds().contains(districtId)) {
                        throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
                    }
                }
            }
        }
    }

    private void assertVillageIdsAccessible(List<Long> villageIds, List<Village> villages, GeoScope scope) {
        List<Village> resolvedVillages = villages;
        if ((resolvedVillages == null || resolvedVillages.isEmpty()) && villageIds != null && !villageIds.isEmpty()) {
            resolvedVillages = villageRepository.findByIdInAndIsDeletedAndIsActive(villageIds, false, true);
        }
        if (resolvedVillages == null || resolvedVillages.isEmpty()) {
            return;
        }
        for (Village village : resolvedVillages) {
            assertDistrictAndChiefdomAccessible(village.getDistrictId(), village.getChiefdomId(), scope);
        }
    }

    private void assertBranchIdsAccessible(List<Long> branchIds, GeoScope scope) {
        if (branchIds == null || branchIds.isEmpty()) {
            return;
        }
        List<Branch> branches = branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(new HashSet<>(branchIds));
        for (Branch branch : branches) {
            assertDistrictAndChiefdomAccessible(branch.getDistrictId(), branch.getChiefdomId(), scope);
        }
    }

    @Override
    public void assertTenantInScope(Long tenantId) {
        GeoScope scope = resolveForCurrentUser();
        if (!scope.isGeoScoped()) {
            return;
        }
        if (scope.hasNoAccess() || tenantId == null) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(tenantId);
        if (organization == null) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
        Long districtId = null;
        Long chiefdomId = null;
        if (Constants.FORM_NAME_DISTRICT.equals(organization.getFormName())) {
            districtId = organization.getFormDataId();
        } else if (Constants.FORM_NAME_CHIEFDOM.equals(organization.getFormName())) {
            chiefdomId = organization.getFormDataId();
            districtId = resolveDistrictIdForChiefdom(chiefdomId);
        } else if (Constants.FORM_NAME_HEALTH_FACILITY.equals(organization.getFormName())) {
            List<Object[]> hfGeo = userGeoScopeRepository.findHealthFacilityGeoInAnyState(organization.getFormDataId());
            if (hfGeo != null && !hfGeo.isEmpty() && hfGeo.get(0) != null) {
                Object[] row = hfGeo.get(0);
                districtId = row[0] != null ? ((Number) row[0]).longValue() : null;
                chiefdomId = row[1] != null ? ((Number) row[1]).longValue() : null;
            }
        }
        // a country or other organization above the caller's area, or one with no resolvable location
        if (districtId == null && chiefdomId == null) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
        assertDistrictAndChiefdomAccessible(districtId, chiefdomId, scope);
    }

    @Override
    public Set<Long> filterUsersInScope(Collection<Long> userIds) {
        return filterUsers(userIds, true);
    }

    @Override
    public Set<Long> filterUsersInArea(Collection<Long> userIds) {
        return filterUsers(userIds, false);
    }

    @Override
    public void assertOrganizationReadable(Long organizationId) {
        if (organizationId == null || !multiDistrictAdminUserPolicy.appliesToCurrentUser()) {
            return;
        }
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(organizationId);
        if (organization == null || Constants.FORM_NAME_COUNTRY.equals(organization.getFormName())) {
            return;
        }
        assertTenantInScope(organizationId);
    }

    /**
     * The ids of {@code userIds} the current user may see; {@code checkManageableRoles} adds the DSO's role rule
     * to the location check.
     */
    private Set<Long> filterUsers(Collection<Long> userIds, boolean checkManageableRoles) {
        Set<Long> visible = new LinkedHashSet<>();
        if (userIds == null || userIds.isEmpty()) {
            return visible;
        }
        GeoScope scope = resolveForCurrentUser();
        if (!scope.isGeoScoped()) {
            userIds.stream().filter(Objects::nonNull).forEach(visible::add);
            return visible;
        }
        if (scope.hasNoAccess()) {
            return visible;
        }
        boolean isMultiDistrictAdmin = checkManageableRoles && multiDistrictAdminUserPolicy.appliesToCurrentUser();
        for (Long userId : userIds) {
            if (userId != null && isUserInScope(userId, scope)
                    && (!isMultiDistrictAdmin || multiDistrictAdminUserPolicy.isUserManageable(userId))) {
                visible.add(userId);
            }
        }
        return visible;
    }

    private void assertTenantAccessible(Long tenantId, GeoScope scope) {
        if (tenantId == null) {
            return;
        }
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(tenantId);
        if (organization == null) {
            return;
        }
        Long districtId = null;
        Long chiefdomId = null;
        if (Constants.FORM_NAME_DISTRICT.equals(organization.getFormName())) {
            districtId = organization.getFormDataId();
        } else if (Constants.FORM_NAME_CHIEFDOM.equals(organization.getFormName())) {
            chiefdomId = organization.getFormDataId();
            districtId = resolveDistrictIdForChiefdom(chiefdomId);
        } else if (Constants.FORM_NAME_HEALTH_FACILITY.equals(organization.getFormName())) {
            List<Object[]> hfGeo = userGeoScopeRepository.findHealthFacilityGeo(organization.getFormDataId());
            if (hfGeo != null && !hfGeo.isEmpty() && hfGeo.get(0) != null) {
                Object[] row = hfGeo.get(0);
                if (row[0] != null) {
                    districtId = ((Number) row[0]).longValue();
                }
                if (row[1] != null) {
                    chiefdomId = ((Number) row[1]).longValue();
                }
            }
        }
        if (districtId != null || chiefdomId != null) {
            assertDistrictAndChiefdomAccessible(districtId, chiefdomId, scope);
        }
    }

    private Long resolveDistrictIdForChiefdom(Long chiefdomId) {
        if (chiefdomId == null) {
            return null;
        }
        return chiefdomRepository.findById(chiefdomId)
                .map(Chiefdom::getDistrictId)
                .orElse(null);
    }

    private List<Long> deriveDistrictIdsFromChiefdoms(List<Long> chiefdomIds) {
        if (chiefdomIds == null || chiefdomIds.isEmpty()) {
            return List.of();
        }
        return chiefdomRepository.findAllById(chiefdomIds).stream()
                .map(Chiefdom::getDistrictId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private List<Long> deriveDistrictIdsFromDivisions(List<Long> divisionIds) {
        if (divisionIds == null || divisionIds.isEmpty()) {
            return List.of();
        }
        return districtRepository.findActiveDistrictsByDivisionIdIn(divisionIds).stream()
                .map(District::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private List<Long> findChiefdomIdsInDistricts(List<Long> districtIds) {
        if (districtIds == null || districtIds.isEmpty()) {
            return List.of();
        }
        return chiefdomRepository.findActiveChiefdomsByDistrictIdIn(districtIds).stream()
                .map(Chiefdom::getId)
                .distinct()
                .collect(Collectors.toList());
    }

}
