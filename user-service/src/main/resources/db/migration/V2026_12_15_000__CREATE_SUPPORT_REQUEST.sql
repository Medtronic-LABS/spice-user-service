-- UHIS-3757: one row per request sent to the support team, with or without app data.
-- object_key and size_bytes are null when the health worker chose not to include app data.
-- Device info (model, OS, version) lives in device_details; join on (user_id, device_id).
-- Sync state (unsynced records, last sync) is read from the uploaded DB itself.
-- No read indexes yet: nothing reads this table. Add them with the first UI or API that does.
CREATE TABLE IF NOT EXISTS public.support_request (
    id                 BIGSERIAL PRIMARY KEY,
    ticket_ref         VARCHAR(20)   NOT NULL,
    request_id         UUID          NOT NULL,
    user_id            BIGINT        NOT NULL REFERENCES "user"(id),
    health_facility_id BIGINT        NOT NULL REFERENCES health_facility(id),
    tenant_id          BIGINT,
    device_id          VARCHAR(255)  NOT NULL,
    summary            VARCHAR(1000) NOT NULL,
    object_key         VARCHAR(500),
    size_bytes         BIGINT,
    created_by         BIGINT,
    updated_by         BIGINT,
    created_at         TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at         TIMESTAMP,
    is_active          BOOLEAN       NOT NULL DEFAULT true,
    is_deleted         BOOLEAN       NOT NULL DEFAULT false,
    CONSTRAINT uq_support_request_request_id UNIQUE (request_id),
    CONSTRAINT uq_support_request_ticket_ref UNIQUE (ticket_ref)
);
