-- UHIS-3229: admin API to release a user's device binding. Idempotent.
-- NOTE: mobile roles (SK, HE, ...) and some web roles bypass api_role_permission in AuthenticationFilter,
-- so this row alone does not restrict the endpoint. The service additionally checks for
-- SUPER_ADMIN / SUPER_USER explicitly.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'DELETE', '/user/device-mapping/*', ARRAY['SUPER_ADMIN', 'SUPER_USER']::varchar[], 'USER_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
WHERE NOT EXISTS (
    SELECT 1
    FROM public.api_role_permission p
    WHERE p.method = 'DELETE'
      AND p.api = '/user/device-mapping/*'
      AND p.service_name = 'USER_SERVICE'
      AND p.type = 'API_PERMISSION'
      AND p.is_deleted = false
);
