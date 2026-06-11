package com.mdtlabs.coreplatform.userservice.service.geoscope;

import java.util.Collections;
import java.util.List;

import lombok.Getter;

/**
 * Resolved geographic scope for the current user (Area Manager or Divisional Manager).
 */
@Getter
public class GeoScope {

    public enum ScopeType {
        NONE,
        AREA_MANAGER,
        DIVISIONAL_MANAGER
    }

    private final ScopeType scopeType;
    private final List<Long> chiefdomIds;
    private final List<Long> districtIds;

    private GeoScope(ScopeType scopeType, List<Long> chiefdomIds, List<Long> districtIds) {
        this.scopeType = scopeType;
        this.chiefdomIds = chiefdomIds == null ? List.of() : List.copyOf(chiefdomIds);
        this.districtIds = districtIds == null ? List.of() : List.copyOf(districtIds);
    }

    public static GeoScope unrestricted() {
        return new GeoScope(ScopeType.NONE, Collections.emptyList(), Collections.emptyList());
    }

    public static GeoScope areaManager(List<Long> chiefdomIds, List<Long> districtIds) {
        return new GeoScope(ScopeType.AREA_MANAGER, chiefdomIds, districtIds);
    }

    public static GeoScope divisionalManager(List<Long> districtIds) {
        return new GeoScope(ScopeType.DIVISIONAL_MANAGER, Collections.emptyList(), districtIds);
    }

    public boolean isGeoScoped() {
        return scopeType != ScopeType.NONE;
    }

    public boolean hasNoAccess() {
        if (!isGeoScoped()) {
            return false;
        }
        return switch (scopeType) {
            case AREA_MANAGER -> chiefdomIds.isEmpty();
            case DIVISIONAL_MANAGER -> districtIds.isEmpty();
            default -> false;
        };
    }
}
