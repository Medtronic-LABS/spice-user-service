-- Member Transfer source-member search (spice-service) and the admin-service lookups it calls
-- on the caller's behalf, for Shasthya Kormi (SK). Idempotent.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT v.method, v.api, ARRAY['SHASTIYA_KORMI']::varchar[], v.service_name, 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM (VALUES
    ('GET',  '/member-transfer/member-list',        'SPICE_SERVICE'),
    ('GET',  '/regions/validate-hierarchy',         'ADMIN_SERVICE'),
    ('POST', '/shasthya-shebika/names-by-ids',      'ADMIN_SERVICE')
) AS v(method, api, service_name)
WHERE NOT EXISTS (
    SELECT 1
    FROM public.api_role_permission p
    WHERE p.method = v.method
      AND p.api = v.api
      AND p.service_name = v.service_name
      AND p.type = 'API_PERMISSION'
      AND p.is_deleted = false
);

UPDATE public.api_role_permission p
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(p.roles, ARRAY[]::varchar[]) || ARRAY['SHASTIYA_KORMI']::varchar[]) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE p.type = 'API_PERMISSION'
  AND (p.method, p.api, p.service_name) IN (
      ('GET',  '/member-transfer/member-list',   'SPICE_SERVICE'),
      ('GET',  '/regions/validate-hierarchy',    'ADMIN_SERVICE'),
      ('POST', '/shasthya-shebika/names-by-ids', 'ADMIN_SERVICE')
  );
