-- Allows Program Organizers to retrieve the dashboard totals for the SK and SS
-- selected in the PO dashboard filter. Idempotent to support existing deployments.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT
    'POST',
    '/screening/po-dashboard-count',
    ARRAY['PO']::varchar[],
    'SPICE_SERVICE',
    'API_PERMISSION',
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false
WHERE NOT EXISTS (
    SELECT 1
    FROM public.api_role_permission
    WHERE method = 'POST'
      AND api = '/screening/po-dashboard-count'
      AND service_name = 'SPICE_SERVICE'
      AND type = 'API_PERMISSION'
      AND is_deleted = false
);

UPDATE public.api_role_permission
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(roles, ARRAY[]::varchar[]) || ARRAY['PO']::varchar[]) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE method = 'POST'
  AND api = '/screening/po-dashboard-count'
  AND service_name = 'SPICE_SERVICE'
  AND type = 'API_PERMISSION';
