-- ============================================================================================================
-- UHIS-4003: Tele Counsellor / Health Educator see "Session expired" while the Tele Support tabs load.
--
-- UHIS-3778 added cfr-service POST /patient/followup-list (nginx: /cfr-service/patient/followup-list). The
-- mobile app calls it instead of spice-service POST /patient/followup-list when the FOLLOW_UP_LIST_V2 feature
-- flag is on. It never got an api_role_permission row, and since UHIS-3586 mobile roles no longer bypass this
-- table, so cfr-service answers 401 ("No matching roles") and the app treats that as an expired session.
--
-- Grants the same roles as the spice-service row the app falls back to: HE, NURSE, TECHNICAL_TELECOUNSELOR,
-- NON_TECHNICAL_TELECOUNSELOR (the roles the app sends to this endpoint). If the row already exists, even
-- soft-deleted, its roles are merged and it is re-activated. Idempotent.
-- cfr-service caches the permissions in Redis for up to an hour (key api_permission): flush after deploy.
--
-- Rollback:
--   DELETE FROM public.api_role_permission
--   WHERE service_name = 'CFR_SERVICE' AND "method" = 'POST' AND api = '/patient/followup-list';
-- ============================================================================================================
INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    ('POST', '/patient/followup-list',
     ARRAY['HE', 'NURSE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[],
     'API_PERMISSION', 'CFR_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;
