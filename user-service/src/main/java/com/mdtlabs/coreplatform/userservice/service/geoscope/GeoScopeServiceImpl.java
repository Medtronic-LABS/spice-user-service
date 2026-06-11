package com.mdtlabs.coreplatform.userservice.service.geoscope;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.userservice.repository.ChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserChiefdomRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserDistrictRepository;

/**
 * Resolves allowed district/chiefdom IDs for AM/DM from {@code user_chiefdom} and {@code user_district}.
 */
@Service
public class GeoScopeServiceImpl implements GeoScopeService {

    private static final int FORBIDDEN_ERROR_CODE = 1001;

    private final UserChiefdomRepository userChiefdomRepository;
    private final UserDistrictRepository userDistrictRepository;
    private final ChiefdomRepository chiefdomRepository;

    public GeoScopeServiceImpl(UserChiefdomRepository userChiefdomRepository,
                               UserDistrictRepository userDistrictRepository,
                               ChiefdomRepository chiefdomRepository) {
        this.userChiefdomRepository = userChiefdomRepository;
        this.userDistrictRepository = userDistrictRepository;
        this.chiefdomRepository = chiefdomRepository;
    }

    @Override
    public GeoScope resolveForCurrentUser() {
        UserContextDTO user = UserContextHolder.getUserDto();
        if (user == null || user.getId() == null) {
            return GeoScope.unrestricted();
        }
        if (hasRole(user, Constants.ROLE_AREA_MANAGER)) {
            List<Long> chiefdomIds = distinctIds(userChiefdomRepository.findChiefdomIdsByUserId(user.getId()));
            List<Long> districtIds = deriveDistrictIdsFromChiefdoms(chiefdomIds);
            return GeoScope.areaManager(chiefdomIds, districtIds);
        }
        if (hasRole(user, Constants.ROLE_DIVISIONAL_MANAGER)) {
            List<Long> districtIds = distinctIds(userDistrictRepository.findDistrictIdsByUserId(user.getId()));
            return GeoScope.divisionalManager(districtIds);
        }
        return GeoScope.unrestricted();
    }

    @Override
    public void assertDistrictAndChiefdomAccessible(Long districtId, Long chiefdomId) {
        GeoScope scope = resolveForCurrentUser();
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
