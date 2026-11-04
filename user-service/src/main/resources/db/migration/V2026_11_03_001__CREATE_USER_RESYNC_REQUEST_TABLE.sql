-- UHIS-3301: remote resync. Each row is one reset for a user's devices. Its token and scope make the
-- devices delete part of their synced data and download it again. While is_frozen is set, the user's
-- logins stop instead, so the data can be corrected first; the trigger sets it and the freeze-status
-- API switches it on the row itself. Saving a new row deactivates the user's previous one, so the
-- active row is the user's current state; every login returns it, and a device acts only when its
-- token differs from the last one it applied. Deliberately no tenant_id: auth-service reads the row
-- during login. Expand-only and idempotent.

CREATE TABLE IF NOT EXISTS public.user_resync_request (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL,
    resync_token VARCHAR(64),
    resync_scope VARCHAR(32),
    is_frozen    BOOLEAN     NOT NULL DEFAULT false,
    created_by   BIGINT,
    updated_by   BIGINT,
    created_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active    BOOLEAN DEFAULT true,
    is_deleted   BOOLEAN DEFAULT false,
    CONSTRAINT user_resync_request_user_fk FOREIGN KEY (user_id) REFERENCES public."user"(id)
);

-- At most one active row per user; also makes a second concurrent trigger for the same user fail
-- instead of leaving two active rows.
CREATE UNIQUE INDEX IF NOT EXISTS uq_user_resync_request_active
    ON public.user_resync_request (user_id)
    WHERE is_active = true AND is_deleted = false;

CREATE INDEX IF NOT EXISTS idx_user_resync_request_user
    ON public.user_resync_request (user_id);
