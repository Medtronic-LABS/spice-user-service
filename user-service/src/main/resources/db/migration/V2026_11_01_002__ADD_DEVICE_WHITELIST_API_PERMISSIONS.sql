-- UHIS-3229: device whitelist admin API. Idempotent. Roles are also checked in code (see DeviceBindingAdminService).
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'POST', '/user/device-whitelist', ARRAY['SUPER_ADMIN', 'SUPER_USER']::varchar[], 'USER_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = 'POST' AND p.api = '/user/device-whitelist' AND p.service_name = 'USER_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'GET', '/user/device-whitelist', ARRAY['SUPER_ADMIN', 'SUPER_USER']::varchar[], 'USER_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = 'GET' AND p.api = '/user/device-whitelist' AND p.service_name = 'USER_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'PUT', '/user/device-whitelist/*', ARRAY['SUPER_ADMIN', 'SUPER_USER']::varchar[], 'USER_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = 'PUT' AND p.api = '/user/device-whitelist/*' AND p.service_name = 'USER_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);
