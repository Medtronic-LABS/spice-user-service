package com.mdtlabs.coreplatform.userservice.model;

import java.util.Date;

import lombok.Data;

/**
 * <p>
 * One remote resync request as returned by POST /user/resync/list (UHIS-3301).
 * </p>
 */
@Data
public class ResyncRequestDetailsDTO {

    private Long id;

    private Long userId;

    private String username;

    private String firstName;

    private String lastName;

    private String resyncToken;

    private String resyncScope;

    private boolean frozen;

    private boolean active;

    private Long createdBy;

    private Date createdAt;

    private Long updatedBy;

    private Date updatedAt;
}
