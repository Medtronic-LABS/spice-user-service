-- Registers the internal admin-service endpoint used to cascade-soft-delete a Shasthya
-- Kormi's (SK) Shasthya Shebikas (SS) and their sub-village assignments when the SK is
-- deleted. Called service-to-service from user-service's SK deletion flow. Idempotent.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT
    'PUT',
    '/shasthya-shebika/remove-by-shasthya-kormi-id/{id}',
    ARRAY['SUPER_ADMIN','REGION_ADMIN','SHASTIYA_KORMI']::varchar[],
    'ADMIN_SERVICE',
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
    WHERE method = 'PUT'
      AND api = '/shasthya-shebika/remove-by-shasthya-kormi-id/{id}'
      AND service_name = 'ADMIN_SERVICE'
      AND type = 'API_PERMISSION'
      AND is_deleted = false
);

UPDATE public.api_role_permission
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(roles, ARRAY[]::varchar[]) || ARRAY['SUPER_ADMIN','REGION_ADMIN','SHASTIYA_KORMI']::varchar[]) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE method = 'PUT'
  AND api = '/shasthya-shebika/remove-by-shasthya-kormi-id/{id}'
  AND service_name = 'ADMIN_SERVICE'
  AND type = 'API_PERMISSION';
