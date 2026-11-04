-- UHIS-3229 review: enforce one-user-one-device in the database, so it holds under concurrent
-- logins and concurrent POST /devicedetails. Idempotent; safe to re-run.
--
-- 1. Normalise device ids (trim + lower-case): the application now compares and stores them that way.
UPDATE public.device_details
SET device_id = lower(btrim(device_id))
WHERE device_id IS NOT NULL AND device_id <> lower(btrim(device_id));

UPDATE public.device_whitelist w
SET device_id = lower(btrim(w.device_id)), updated_at = CURRENT_TIMESTAMP
WHERE w.device_id <> lower(btrim(w.device_id))
  AND NOT EXISTS (SELECT 1 FROM public.device_whitelist o
                  WHERE o.id <> w.id AND lower(btrim(o.device_id)) = lower(btrim(w.device_id)));

-- 2. An active row without a device id reads as "unbound" and would let the binding be moved: retire them.
UPDATE public.device_details
SET is_active = false, updated_at = CURRENT_TIMESTAMP
WHERE is_active AND NOT is_deleted AND (device_id IS NULL OR btrim(device_id) = '');

-- 3. Rows written after V2026_11_01_001 may already hold duplicates (several active rows per user, or one
--    device active for several users). Keep only the newest per user, then the newest per device, so the
--    unique indexes can be built. Deactivated rows are kept (reference-id lookups ignore the active flag).
UPDATE public.device_details d
SET is_active = false, updated_at = CURRENT_TIMESTAMP
WHERE d.is_active AND NOT d.is_deleted AND d.user_id IS NOT NULL
  AND EXISTS (SELECT 1 FROM public.device_details n
              WHERE n.user_id = d.user_id AND n.is_active AND NOT n.is_deleted AND n.id > d.id);

UPDATE public.device_details d
SET is_active = false, updated_at = CURRENT_TIMESTAMP
WHERE d.is_active AND NOT d.is_deleted AND d.device_id IS NOT NULL
  AND EXISTS (SELECT 1 FROM public.device_details n
              WHERE n.device_id = d.device_id AND n.is_active AND NOT n.is_deleted AND n.id > d.id);

-- 4. Uniqueness. Whitelisted devices write no device_details row, so both indexes are valid for them too.
--    The losing writer of a race gets a unique violation, which the services treat as a rejection.
CREATE UNIQUE INDEX IF NOT EXISTS uq_device_details_active_user
    ON public.device_details (user_id) WHERE is_active AND NOT is_deleted;
CREATE UNIQUE INDEX IF NOT EXISTS uq_device_details_active_device
    ON public.device_details (device_id) WHERE is_active AND NOT is_deleted;

-- The plain partial indexes from V2026_11_01_001 are now redundant.
DROP INDEX IF EXISTS public.idx_device_details_active_user;
DROP INDEX IF EXISTS public.idx_device_details_active_device;
