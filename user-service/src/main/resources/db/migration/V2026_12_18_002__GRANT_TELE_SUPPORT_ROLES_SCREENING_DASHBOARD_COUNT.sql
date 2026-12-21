-- ============================================================================================================
-- UHIS-3838: Tele Support dashboard KPIs for SK, CHCP, Nurse, HE and Telecounsellors.
--
-- The app reads the Tele Support KPIs from spice-service POST /screening/dashboard-count, which forwards the
-- same user to fhir-mapper POST /screening/dashboard-count and to cfr-service /tele-support/dashboard-count
-- (granted in V2026_12_18_001). Both /screening/dashboard-count rows must therefore allow the six Tele Support
-- roles; without them the role gets 401 ("No matching roles"), since UHIS-3586 mobile roles no longer bypass
-- this table. Before this migration the SPICE_SERVICE row lacked SHASTIYA_KORMI, HE, CHCP and both
-- Telecounsellors, and the FHIR_MAPPER_SERVICE row lacked HE, CHCP and both Telecounsellors.
--
-- Roles are merged into the existing rows; no role is removed. A row that does not exist is created with the
-- six roles. An existing row's is_active / is_deleted are left as they are. Idempotent.
-- spice-service and fhir-mapper cache the permissions in Redis for up to an hour (key api_permission): flush
-- after deploy.
--
-- Rollback (removes only the roles this migration can have added; NURSE and SHASTIYA_KORMI were already on
-- the FHIR_MAPPER_SERVICE row, NURSE on the SPICE_SERVICE row):
--   UPDATE public.api_role_permission
--   SET roles = ARRAY(SELECT r FROM unnest(roles) AS r
--                     WHERE r NOT IN ('HE', 'CHCP', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR')),
--       updated_at = CURRENT_TIMESTAMP
--   WHERE "method" = 'POST' AND api = '/screening/dashboard-count'
--     AND service_name IN ('SPICE_SERVICE', 'FHIR_MAPPER_SERVICE');
--   UPDATE public.api_role_permission
--   SET roles = array_remove(roles, 'SHASTIYA_KORMI'), updated_at = CURRENT_TIMESTAMP
--   WHERE "method" = 'POST' AND api = '/screening/dashboard-count' AND service_name = 'SPICE_SERVICE';
-- ============================================================================================================
INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    ('POST', '/screening/dashboard-count',
     ARRAY['NURSE', 'HE', 'CHCP', 'SHASTIYA_KORMI', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[],
     'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/screening/dashboard-count',
     ARRAY['NURSE', 'HE', 'CHCP', 'SHASTIYA_KORMI', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[],
     'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
    updated_at = CURRENT_TIMESTAMP;
