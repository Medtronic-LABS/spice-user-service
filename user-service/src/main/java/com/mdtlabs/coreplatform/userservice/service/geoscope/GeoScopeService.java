package com.mdtlabs.coreplatform.userservice.service.geoscope;

/**
 * Resolves and enforces geographic scope for Area Manager and Divisional Manager users.
 */
public interface GeoScopeService {

    GeoScope resolveForCurrentUser();

    void assertDistrictAndChiefdomAccessible(Long districtId, Long chiefdomId);
}
