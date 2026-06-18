package com.mdtlabs.coreplatform.userservice.service.geoscope;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Branch;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;
import com.mdtlabs.coreplatform.userservice.repository.BranchRepository;
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDistrictRepository;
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
    private final ChiefdomRepository chiefdomRepository;
    private final UserGeoScopeRepository userGeoScopeRepository;
    private final UserRepository userRepository;
    private final VillageRepository villageRepository;
    private final BranchRepository branchRepository;
    private final OrganizationRepository organizationRepository;

    public GeoScopeServiceImpl(UserChiefdomRepository userChiefdomRepository,
                               UserDistrictRepository userDistrictRepository,
                               ChiefdomRepository chiefdomRepository,
                               UserGeoScopeRepository userGeoScopeRepository,
                               UserRepository userRepository,
                               VillageRepository villageRepository,
                               BranchRepository branchRepository,
                               OrganizationRepository organizationRepository) {
        this.userChiefdomRepository = userChiefdomRepository;
        this.userDistrictRepository = userDistrictRepository;
        this.chiefdomRepository = chiefdomRepository;
        this.userGeoScopeRepository = userGeoScopeRepository;
        this.userRepository = userRepository;
        this.villageRepository = villageRepository;
        this.branchRepository = branchRepository;
        this.organizationRepository = organizationRepository;
    }

    @Override
    public GeoScope resolveForCurrentUser() {
        UserContextDTO user = UserContextHolder.getUserDto();
        if (user == null || user.getId() == null) {
            return GeoScope.unrestricted();
        }
        if (hasRole(user, Constants.ROLE_AREA_MANAGER)
                || userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                        user.getId(), Constants.ROLE_AREA_MANAGER)) {
            List<Long> chiefdomIds = distinctIds(userChiefdomRepository.findChiefdomIdsByUserId(user.getId()));
            List<Long> districtIds = deriveDistrictIdsFromChiefdoms(chiefdomIds);
            return GeoScope.areaManager(chiefdomIds, districtIds);
        }
        if (hasRole(user, Constants.ROLE_DIVISIONAL_MANAGER)
                || userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                        user.getId(), Constants.ROLE_DIVISIONAL_MANAGER)) {
            List<Long> districtIds = distinctIds(userDistrictRepository.findDistrictIdsByUserId(user.getId()));
            return GeoScope.divisionalManager(districtIds);
        }
        if (hasRole(user, Constants.ROLE_HO)
                || userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                        user.getId(), Constants.ROLE_HO)) {
            List<Long> districtIds = distinctIds(userDistrictRepository.findDistrictIdsByUserId(user.getId()));
            return GeoScope.headOffice(districtIds);
        }
        return GeoScope.unrestricted();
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
        if (scope.getScopeType() == GeoScope.ScopeType.AREA_MANAGER) {
            applyAreaManagerListScope(request, scope);
        } else {
            applyDivisionalManagerListScope(request, scope);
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
        if (scope.getScopeType() == GeoScope.ScopeType.AREA_MANAGER) {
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

    private void applyAreaManagerListScope(SearchRequestDTO request, GeoScope scope) {
        request.setChiefdomIds(mergeFilterIds(request.getChiefdomIds(), scope.getChiefdomIds()));
        if (request.getDistrictIds() != null && !request.getDistrictIds().isEmpty()) {
            request.setDistrictIds(mergeFilterIds(request.getDistrictIds(), scope.getDistrictIds()));
        }
    }

    private void applyDivisionalManagerListScope(SearchRequestDTO request, GeoScope scope) {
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
        if (scope.getScopeType() == GeoScope.ScopeType.AREA_MANAGER) {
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
        if (districtIds != null) {
            for (Long districtId : districtIds) {
                if (districtId != null && scope.isDistrictScoped()
                        && !scope.getDistrictIds().contains(districtId)) {
                    throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
                }
                if (districtId != null && scope.getScopeType() == GeoScope.ScopeType.AREA_MANAGER
                        && !scope.getDistrictIds().contains(districtId)) {
                    throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
                }
            }
        }
        if (chiefdomIds != null) {
            for (Long chiefdomId : chiefdomIds) {
                if (chiefdomId != null && scope.getScopeType() == GeoScope.ScopeType.AREA_MANAGER
                        && !scope.getChiefdomIds().contains(chiefdomId)) {
                    throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
                }
                if (chiefdomId != null && scope.isDistrictScoped()) {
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

    private List<Long> findChiefdomIdsInDistricts(List<Long> districtIds) {
        if (districtIds == null || districtIds.isEmpty()) {
            return List.of();
        }
        return chiefdomRepository.findActiveChiefdomsByDistrictIdIn(districtIds).stream()
                .map(Chiefdom::getId)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<Long> distinctIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream().filter(Objects::nonNull).distinct().toList();
    }

    private boolean hasRole(UserContextDTO user, String roleName) {
        List<RoleDTO> roles = user.getRoles();
        if (roles == null || roles.isEmpty()) {
            return false;
        }
        return roles.stream().anyMatch(role -> roleName.equals(role.getName()));
    }
}
