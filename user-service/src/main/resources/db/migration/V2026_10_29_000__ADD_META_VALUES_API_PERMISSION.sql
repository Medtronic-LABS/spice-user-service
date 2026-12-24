-- UHIS-3247: registers the spice-service list value admin endpoints (/meta-values) for SUPER_ADMIN, so roles
-- that go through the permission filter are refused by default. The filter is bypassed for mobile roles,
-- AREA_MANAGER, DIVISIONAL_MANAGER, HO and SUPER_ADMIN, so the real access check is in spice-service
-- MetaValueAdminService. Idempotent.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT
    v.method,
    v.api,
    ARRAY['SUPER_ADMIN']::varchar[],
    'SPICE_SERVICE',
    'API_PERMISSION',
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false
FROM (VALUES ('GET', '/meta-values/categories'), ('GET', '/meta-values'),
             ('POST', '/meta-values'), ('PUT', '/meta-values/{id}')) AS v(method, api)
WHERE NOT EXISTS (
    SELECT 1
    FROM public.api_role_permission p
    WHERE p.method = v.method
      AND p.api = v.api
      AND p.service_name = 'SPICE_SERVICE'
      AND p.type = 'API_PERMISSION'
      AND p.is_deleted = false
);
