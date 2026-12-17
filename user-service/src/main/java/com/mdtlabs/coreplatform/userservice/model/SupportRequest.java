package com.mdtlabs.coreplatform.userservice.model;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.TenantBaseEntity;

/**
 * <p>
 * One request a health worker sent to the support team (UHIS-3757), with or without app data.
 * Written only after any file is stored, so a failed upload leaves no row. Device info (model, OS, version) lives in
 * {@code device_details}, joined on (user_id, device_id); sync state is read from the uploaded DB.
 * </p>
 */
@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "support_request")
public class SupportRequest extends TenantBaseEntity {

    private static final long serialVersionUID = 1L;

    /** Unique short code shown to the health worker, e.g. {@code SR-7K4Q2M}. */
    @Column(name = "ticket_ref", nullable = false, updatable = false)
    private String ticketRef;

    /** Created by the app once per send and reused on retry; unique. */
    @Column(name = "request_id", nullable = false, updatable = false)
    private UUID requestId;

    /** The signed-in user, from the auth token. */
    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "health_facility_id", nullable = false, updatable = false)
    private Long healthFacilityId;

    /** From {@code X-Device-Id}, or the legacy {@code deviceId} header; lower-cased and trimmed. */
    @Column(name = "device_id", nullable = false, updatable = false)
    private String deviceId;

    @Column(name = "summary", nullable = false, updatable = false)
    private String summary;

    /** Storage key: {@code <support folder>/<username>_<requestId>.zip}; null when no app data was sent. */
    @Column(name = "object_key", updatable = false)
    private String objectKey;

    /** Size of the stored file; null when no app data was sent. */
    @Column(name = "size_bytes", updatable = false)
    private Long sizeBytes;
}
