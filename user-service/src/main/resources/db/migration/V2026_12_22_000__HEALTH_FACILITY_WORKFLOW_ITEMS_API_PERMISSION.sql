-- UHIS-4058: Create Health Facility shows the dashboard KPIs, service recipients and tele support items a new facility
-- can have, from GET /healthfacility/workflow-items (admin-service). Everyone who can create a facility needs it, so the
-- roles are copied from POST /healthfacility/create; without this row those roles get a 401 on the create page.
-- Matches only API paths, so it runs the same on every country's server. Idempotent: a second run merges the same roles.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT
    'GET',
    '/healthfacility/workflow-items',
    c.roles,
    c.service_name,
    c.type,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false
FROM public.api_role_permission c
WHERE c.method = 'POST'
  AND c.api = '/healthfacility/create'
  AND c.service_name = 'ADMIN_SERVICE'
  AND c.is_deleted = false
ON CONFLICT (api, service_name, method) DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;
