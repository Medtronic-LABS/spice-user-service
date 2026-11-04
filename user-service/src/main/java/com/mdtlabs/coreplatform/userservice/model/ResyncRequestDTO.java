package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import lombok.Data;

/**
 * <p>
 * Request body of POST /user/resync: makes the given users' devices delete the chosen part of their
 * synced data and download it again on their next login (UHIS-3301).
 * </p>
 */
@Data
public class ResyncRequestDTO {

    private List<Long> userIds;

    private ResyncScope scope;

    /**
     * Create the reset frozen: the users' logins stop until the freeze-status API releases it.
     * Always logs the users out.
     */
    private boolean freeze = false;

    /**
     * Log the users out now, instead of waiting for their auth tokens to expire.
     */
    private boolean revokeSession = true;

    /**
     * Drop the users' pre-generated first-sync slices. Set false where slices aren't generated, to
     * skip the call to offline-service. Ignored when freezing; the release clears them instead.
     */
    private boolean clearPreSyncFiles = true;
}
