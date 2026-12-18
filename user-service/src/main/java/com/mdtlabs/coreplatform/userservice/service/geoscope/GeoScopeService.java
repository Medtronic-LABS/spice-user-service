package com.mdtlabs.coreplatform.userservice.service.geoscope;

import java.util.Collection;
import java.util.Set;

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

    /**
     * UHIS-3796: throws {@code ForbiddenException} unless the organization {@code tenantId} (a district, upazila or
     * health facility, active or not) lies in the current user's scope. Stricter than the tenant check inside
     * {@link #assertUserRequestInScope}: for a geo-scoped user a missing tenant id, an unknown organization or one
     * whose location cannot be resolved is refused, not let through. Unscoped users always pass.
     */
    void assertTenantInScope(Long tenantId);

    /**
     * UHIS-3796: the ids of {@code userIds}, in their order, that the current user may see: inside its area and,
     * for a DSO, holding only roles it may manage. All of them for an unscoped user, none for a geo-scoped user
     * with no assignments. The scope is resolved once for the whole list.
     */
    Set<Long> filterUsersInScope(Collection<Long> userIds);

    /**
     * UHIS-3796: like {@link #filterUsersInScope}, but by location only: the ids of {@code userIds}, in their order,
     * that lie inside the current user's area, whatever their roles. For look-ups whose results a DSO may see but
     * not manage (for example the peer supervisors offered on a facility form). The scope is resolved once.
     */
    Set<Long> filterUsersInArea(Collection<Long> userIds);

    /**
     * UHIS-3796: for a DSO, throws {@code ForbiddenException} when organization {@code organizationId} is a district,
     * upazila or health facility outside its districts ({@link #assertTenantInScope}). The country organization is
     * readable: the district and upazila lists look it up by id. An unknown id passes, so the caller's own
     * not-found handling is unchanged. A no-op for every other role.
     */
    void assertOrganizationReadable(Long organizationId);
}
