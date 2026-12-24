-- ============================================================================================================
-- UHIS-3838: SHASTIYA_KORMI (SK) and CHCP must not use the dashboard-count APIs.
--
-- V2026_12_18_001 and V2026_12_18_002 granted SK and CHCP, along with the Nurse, HE and Telecounsellors:
--   * cfr-service         POST /tele-support/dashboard-count  (Tele Support KPIs)
--   * spice-service       POST /screening/dashboard-count     (the API the app calls)
--   * fhir-mapper-service POST /screening/dashboard-count     (called by spice-service with the same user)
-- This migration removes SHASTIYA_KORMI and CHCP from those three rows. After it, both roles get 401
-- ("No matching roles") on these APIs. Since UHIS-3586 mobile roles no longer bypass this table.
--
-- No app screen is affected. In the app only the Nurse dashboard calls /screening/dashboard-count. The SK and
-- CHCP DASHBOARD menu opens a different screen that does not call it.
--
-- A new migration rather than an edit of V2026_12_18_001 / 002, which are merged and have run on dev.
-- Only these two roles are removed; the rows and every other role on them stay as they are.
-- Idempotent: running it again changes nothing.
-- Flush the Redis API-permission cache ("api_permission") after deploy, or wait up to an hour.
--
-- Rollback:
--   UPDATE public.api_role_permission
--   SET roles = (SELECT ARRAY(SELECT DISTINCT unnest(roles || ARRAY['SHASTIYA_KORMI', 'CHCP']::varchar[]))),
--       updated_at = CURRENT_TIMESTAMP
--   WHERE "method" = 'POST'
--     AND ((api = '/tele-support/dashboard-count' AND service_name = 'CFR_SERVICE')
--       OR (api = '/screening/dashboard-count' AND service_name IN ('SPICE_SERVICE', 'FHIR_MAPPER_SERVICE')));
-- ============================================================================================================
UPDATE public.api_role_permission
SET roles = ARRAY(SELECT r FROM unnest(roles) AS r WHERE r NOT IN ('SHASTIYA_KORMI', 'CHCP'))::varchar[],
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE "method" = 'POST'
  AND ((api = '/tele-support/dashboard-count' AND service_name = 'CFR_SERVICE')
    OR (api = '/screening/dashboard-count' AND service_name IN ('SPICE_SERVICE', 'FHIR_MAPPER_SERVICE')))
  AND roles && ARRAY['SHASTIYA_KORMI', 'CHCP']::varchar[];
