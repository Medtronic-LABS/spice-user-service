-- ============================================================================================================
-- UHIS-2857: admin-service SimpleApp outbox sync status (nginx: /admin-service/simpleapp-integration/outbox/sync-status):
-- read only, answers whether one UHIS record (body {resource_type, resource_id}) was SENT to SimpleApp, REJECTED,
-- BLOCKED, ... from its simple_app_integration_outbox row, or NOT_FOUND when it has none. For QA, support and
-- automation, without database access.
-- SUPER_ADMIN only (admin-service also checks the role itself, because field roles bypass this table). Idempotent.
-- admin-service caches the permissions in Redis for up to an hour (key API_PERMISSION).
-- Same shape as V2026_12_08_003__ADD_SIMPLEAPP_INTEGRATION_API_PERMISSIONS.sql.
--
-- Rollback:
--   DELETE FROM public.api_role_permission WHERE service_name = 'ADMIN_SERVICE' AND api = '/simpleapp-integration/outbox/sync-status';
-- ============================================================================================================
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT v.method, v.api, ARRAY['SUPER_ADMIN']::varchar[], 'ADMIN_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM (VALUES
    ('POST', '/simpleapp-integration/outbox/sync-status')
) AS v(method, api)
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = v.method AND p.api = v.api AND p.service_name = 'ADMIN_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);
