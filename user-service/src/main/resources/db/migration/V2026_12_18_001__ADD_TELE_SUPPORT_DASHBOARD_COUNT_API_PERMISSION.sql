-- ============================================================================================================
-- UHIS-3838: Tele Support dashboard KPIs for SK, CHCP, Nurse, HE and Telecounsellors.
--
-- Grants cfr-service POST /tele-support/dashboard-count (nginx: /cfr-service/tele-support/dashboard-count) to
-- the six Tele Support roles. Without this row the mobile roles get 401 ("No matching roles"), since UHIS-3586
-- they no longer bypass this table. The API only ever returns the caller's own KPIs.
--
-- If the row already exists, even soft-deleted, its roles are merged and it is re-activated. Idempotent.
-- cfr-service caches the permissions in Redis for up to an hour (key api_permission): flush after deploy.
--
-- Rollback:
--   DELETE FROM public.api_role_permission
--   WHERE service_name = 'CFR_SERVICE' AND "method" = 'POST' AND api = '/tele-support/dashboard-count';
-- ============================================================================================================
INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    ('POST', '/tele-support/dashboard-count',
     ARRAY['NURSE', 'HE', 'CHCP', 'SHASTIYA_KORMI', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[],
     'API_PERMISSION', 'CFR_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;
