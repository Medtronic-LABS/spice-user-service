-- UHIS-3229: device binding (one SK account <-> one Android device). Expand-only and idempotent.
-- The binding itself lives in device_details (one active row per user); see V2026_11_01_001.

CREATE TABLE IF NOT EXISTS public.device_whitelist (
    id          BIGSERIAL PRIMARY KEY,
    device_id   VARCHAR(128) NOT NULL,
    description VARCHAR(255),
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by  VARCHAR(100),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_device_whitelist_device UNIQUE (device_id)
);

-- Audit rows deliberately have no foreign keys: rejected attempts may name unknown users, and the
-- trail must outlive changes to users.
CREATE TABLE IF NOT EXISTS public.device_mapping_audit (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT,
    device_id    VARCHAR(128),
    action       VARCHAR(50) NOT NULL,
    performed_by VARCHAR(100),
    created_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remarks      VARCHAR(500)
);

CREATE INDEX IF NOT EXISTS idx_device_mapping_audit_user_created
    ON public.device_mapping_audit (user_id, created_at);
CREATE INDEX IF NOT EXISTS idx_device_mapping_audit_device
    ON public.device_mapping_audit (device_id);
