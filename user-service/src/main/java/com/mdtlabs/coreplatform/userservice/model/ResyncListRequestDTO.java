package com.mdtlabs.coreplatform.userservice.model;

import java.util.List;

import lombok.Data;

/**
 * <p>
 * Request body of POST /user/resync/list: lists remote resync requests (UHIS-3301), newest first.
 * </p>
 */
@Data
public class ResyncListRequestDTO {

    /**
     * Only these users' requests; null or empty lists every user's.
     */
    private List<Long> userIds;

    /**
     * True (default) for each user's current request only; false to include the history of
     * deactivated requests.
     */
    private boolean activeOnly = true;

    /**
     * True for frozen requests only, false for unfrozen only, null for both.
     */
    private Boolean frozen;

    private int skip;

    private int limit = 10;
}
