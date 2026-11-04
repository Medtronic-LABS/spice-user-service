package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import lombok.Data;

/**
 * <p>
 * Request body of PUT /user/resync: freezes or releases the given users' active resync
 * request in place, keeping its token, and optionally changes its scope (UHIS-3301).
 * </p>
 */
@Data
public class ResyncFreezeRequestDTO {

    private List<Long> userIds;

    /**
     * True to freeze the users' active resync request, false to release it.
     */
    private boolean freeze;

    /**
     * Optional new scope for the users' active resync request (one of {@link ResyncScope}). Missing
     * or blank keeps the current scope; an unknown name is rejected.
     */
    private String scope;

    /**
     * On release, drop the users' pre-generated first-sync slices, so the reset is not served a
     * slice built during the fix. Set false where slices aren't generated.
     */
    private boolean clearPreSyncFiles = true;
}
