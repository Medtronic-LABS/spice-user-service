-- Device binding now uses device_details: one new row per login, only the latest row stays active.
-- Idempotent. App version columns identify which app build a user logged in with.
ALTER TABLE public.device_details ADD COLUMN IF NOT EXISTS app_version VARCHAR(50);
ALTER TABLE public.device_details ADD COLUMN IF NOT EXISTS version_code VARCHAR(50);

-- Start from a clean slate: every existing row is retired, devices bind again on the next login.
UPDATE public.device_details SET is_active = false, updated_at = CURRENT_TIMESTAMP WHERE is_active = true;

-- Not unique: a whitelisted device is shared by many users.
CREATE INDEX IF NOT EXISTS idx_device_details_active_user
    ON public.device_details (user_id) WHERE is_active AND NOT is_deleted;
CREATE INDEX IF NOT EXISTS idx_device_details_active_device
    ON public.device_details (device_id) WHERE is_active AND NOT is_deleted;
CREATE INDEX IF NOT EXISTS idx_device_details_ref_id
    ON public.device_details (ref_id);
