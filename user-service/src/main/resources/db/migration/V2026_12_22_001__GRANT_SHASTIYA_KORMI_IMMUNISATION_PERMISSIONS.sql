-- ============================================================================================================
-- UHIS-4054: give SHASTIYA_KORMI (SK) the spice-service immunisation APIs again, for Leapwell.
--
-- Leapwell runs mobile app v1.1.3 (UHIS-3912), which still calls these four APIs from the immunisation screen.
-- UHIS-2084 removed the spice-service endpoints and V2026_09_03_001 deleted their rows; UHIS-4054 restores the
-- endpoints. Hops are checked with the caller's role, so SK also needs the fhir-mapper call behind each one
-- (these never had a row):
--   spice-service  POST /immunisation/list            -> fhir-mapper POST /immunisation/list
--   spice-service  POST /immunisation/create          -> fhir-mapper POST /immunisation/create
--   spice-service  POST /immunisation/detail          -> fhir-mapper POST /immunisation/detail
--   spice-service  POST /immunisation/summary-create  -> fhir-mapper POST /immunisation/create-summary
-- SK only (confirmed for UHIS-4054).
--
-- If a row already exists, even soft-deleted, its roles are merged and it is re-activated. Idempotent.
-- The services cache the permissions in Redis for up to an hour (key api_permission): flush after deploy.
--
-- Rollback:
--   DELETE FROM public.api_role_permission
--   WHERE "method" = 'POST' AND (service_name, api) IN (
--       ('SPICE_SERVICE', '/immunisation/list'), ('SPICE_SERVICE', '/immunisation/create'),
--       ('SPICE_SERVICE', '/immunisation/detail'), ('SPICE_SERVICE', '/immunisation/summary-create'),
--       ('FHIR_MAPPER_SERVICE', '/immunisation/list'), ('FHIR_MAPPER_SERVICE', '/immunisation/create'),
--       ('FHIR_MAPPER_SERVICE', '/immunisation/detail'), ('FHIR_MAPPER_SERVICE', '/immunisation/create-summary'));
-- ============================================================================================================
INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    ('POST', '/immunisation/list', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE',
     1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/immunisation/create', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE',
     1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/immunisation/detail', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE',
     1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/immunisation/summary-create', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE',
     1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/immunisation/list', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE',
     1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/immunisation/create', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE',
     1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/immunisation/detail', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE',
     1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/immunisation/create-summary', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE',
     1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;
