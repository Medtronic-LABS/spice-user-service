-- Grants the new PUT /medical-review/update-prescribed-facility endpoint the same
-- roles already permitted to create prescriptions (/prescription-request/create).
-- Idempotent: safe to run multiple times.
INSERT INTO public.api_role_permission
    (method, api, roles, type, service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'PUT', '/medical-review/update-prescribed-facility', roles, 'API_PERMISSION', 'SPICE_SERVICE',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM public.api_role_permission
WHERE api = '/prescription-request/create' AND service_name = 'SPICE_SERVICE'
  AND type = 'API_PERMISSION' AND is_deleted = false
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
        SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP;
