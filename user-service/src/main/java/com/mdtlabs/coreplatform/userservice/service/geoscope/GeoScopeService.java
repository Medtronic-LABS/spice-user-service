package com.mdtlabs.coreplatform.userservice.service.geoscope;

import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScope;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;

/**
 * Resolves and enforces geographic scope for Area Manager and Divisional Manager users.
 */
public interface GeoScopeService {

    GeoScope resolveForCurrentUser();

    boolean isGeoScopedWithNoAccess();

    void assertDistrictAndChiefdomAccessible(Long districtId, Long chiefdomId);

    void applyUserListScope(SearchRequestDTO request);

    void assertUserAccessible(Long userId);

    boolean isUserInScope(Long userId);

    void assertUserRequestInScope(UserRequestDTO request);
}
