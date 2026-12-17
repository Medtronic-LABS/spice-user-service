package com.mdtlabs.coreplatform.userservice.model;

import java.util.UUID;

import lombok.Data;

/**
 * <p>
 * The {@code request} part of a multipart {@code POST /user/support} (UHIS-3757). The user comes
 * from the auth token and the device from the {@code X-Device-Id} header, never from this body.
 * </p>
 */
@Data
public class SupportDataRequestDTO {

    /** The facility the health worker works in; must belong to them. */
    private Long healthFacilityId;

    /** The health worker's note; required, at most 1,000 characters. */
    private String summary;

    /** Created by the app once per send and reused on retry, so a retry does not duplicate. */
    private UUID requestId;
}
