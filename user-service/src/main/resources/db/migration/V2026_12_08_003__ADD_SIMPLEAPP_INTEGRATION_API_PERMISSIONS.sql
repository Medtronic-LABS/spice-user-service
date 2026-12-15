-- ============================================================================================================
-- UHIS-3461: admin-service SimpleApp integration operator APIs (nginx: /admin-service/simpleapp-integration/...).
-- SUPER_ADMIN only (admin-service also checks the role itself, because field roles bypass this table). Idempotent.
-- admin-service caches the permissions in Redis for up to an hour (key API_PERMISSION).
-- Tables: V2026_12_01_000__CREATE_SIMPLEAPP_INTEGRATION_TABLES.sql.
--
-- Rollback:
--   DELETE FROM public.api_role_permission WHERE service_name = 'ADMIN_SERVICE' AND api LIKE '/simpleapp-integration/%';
-- ============================================================================================================
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT v.method, v.api, ARRAY['SUPER_ADMIN']::varchar[], 'ADMIN_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM (VALUES
    -- District gate and migration cutoff
    ('GET',  '/simpleapp-integration/district-gates'),
    ('POST', '/simpleapp-integration/district-gates'),
    ('PUT',  '/simpleapp-integration/district-gates/{partitionId}'),
    -- Historical backfill requests
    ('POST', '/simpleapp-integration/backfills'),
    ('GET',  '/simpleapp-integration/backfills'),
    ('GET',  '/simpleapp-integration/backfills/{runId}'),
    -- SPICE patient link: upload (dry run or live) and the district's report
    ('POST', '/simpleapp-integration/spice-patients'),
    ('GET',  '/simpleapp-integration/spice-patients/{partitionId}'),
    -- SPICE facility mapping (same two) and the export of unmapped UHIS facilities
    ('POST', '/simpleapp-integration/spice-facilities'),
    ('GET',  '/simpleapp-integration/spice-facilities/{partitionId}'),
    ('GET',  '/simpleapp-integration/facilities/unmapped'),
    -- Manual SimpleApp registration of a UHIS facility
    ('PUT',  '/simpleapp-integration/facilities/{fhirId}/simpleapp-registration'),
    ('GET',  '/simpleapp-integration/facilities/{fhirId}/simpleapp-registration')
) AS v(method, api)
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = v.method AND p.api = v.api AND p.service_name = 'ADMIN_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);


-- ============================================================================================================
-- UHIS-3105: admin-service SimpleApp outbox bulk reprocess (nginx: /admin-service/simpleapp-integration/outbox/bulk-reprocess):
-- release parked outbox rows a page at a time, e.g. the rows a SimpleApp outage parked as UNCONFIRMED or FAILED.
-- SUPER_ADMIN only (admin-service also checks the role itself, because field roles bypass this table). Idempotent.
-- admin-service caches the permissions in Redis for up to an hour (key API_PERMISSION).
-- Same shape as V2026_12_07_001__ADD_SIMPLEAPP_OUTBOX_API_PERMISSIONS.sql.
--
-- Rollback:
--   DELETE FROM public.api_role_permission WHERE service_name = 'ADMIN_SERVICE' AND api = '/simpleapp-integration/outbox/bulk-reprocess';
-- ============================================================================================================
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT v.method, v.api, ARRAY['SUPER_ADMIN']::varchar[], 'ADMIN_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM (VALUES
    ('POST', '/simpleapp-integration/outbox/bulk-reprocess')
) AS v(method, api)
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = v.method AND p.api = v.api AND p.service_name = 'ADMIN_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);

-- ============================================================================================================
-- UHIS-3105: admin-service SimpleApp outbox operator API (nginx: /admin-service/simpleapp-integration/outbox/...):
-- look at one outbox row, reprocess a parked row, confirm the delivery of an UNCONFIRMED row.
-- SUPER_ADMIN only (admin-service also checks the role itself, because field roles bypass this table). Idempotent.
-- admin-service caches the permissions in Redis for up to an hour (key API_PERMISSION).
-- Same shape as V2026_12_01_001__ADD_SIMPLEAPP_INTEGRATION_API_PERMISSIONS.sql.
--
-- Rollback:
--   DELETE FROM public.api_role_permission WHERE service_name = 'ADMIN_SERVICE' AND api LIKE '/simpleapp-integration/outbox/%';
-- ============================================================================================================
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT v.method, v.api, ARRAY['SUPER_ADMIN']::varchar[], 'ADMIN_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM (VALUES
    ('GET',  '/simpleapp-integration/outbox/{outboxId}'),
    ('POST', '/simpleapp-integration/outbox/{outboxId}/reprocess'),
    ('POST', '/simpleapp-integration/outbox/{outboxId}/confirm-delivered')
) AS v(method, api)
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = v.method AND p.api = v.api AND p.service_name = 'ADMIN_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);
