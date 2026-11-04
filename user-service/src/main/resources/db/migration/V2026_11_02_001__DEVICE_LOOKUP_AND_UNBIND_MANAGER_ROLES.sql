-- UHIS-3229: device lookup (GET) and unbind (DELETE) are also open to area and divisional managers.
-- Idempotent. The service additionally checks the role in code (see DeviceBindingAdminService), because
-- AuthenticationFilter lets some roles bypass api_role_permission.
UPDATE public.api_role_permission
SET roles = ARRAY['SUPER_ADMIN', 'SUPER_USER', 'AREA_MANAGER', 'DIVISIONAL_MANAGER']::varchar[],
    updated_at = CURRENT_TIMESTAMP
WHERE method = 'DELETE'
  AND api = '/user/device-mapping/*'
  AND service_name = 'USER_SERVICE'
  AND type = 'API_PERMISSION'
  AND is_deleted = false;

INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'GET', '/user/device-mapping/*',
       ARRAY['SUPER_ADMIN', 'SUPER_USER', 'AREA_MANAGER', 'DIVISIONAL_MANAGER']::varchar[], 'USER_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = 'GET' AND p.api = '/user/device-mapping/*' AND p.service_name = 'USER_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);
