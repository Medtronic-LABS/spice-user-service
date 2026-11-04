-- UHIS-3301: list remote resync requests (support view). Same roles as the trigger and freeze APIs;
-- the service also checks the role in code. Idempotent.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'POST', '/user/resync/list',
       ARRAY['SUPER_ADMIN','SUPER_USER']::varchar[], 'USER_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = 'POST' AND p.api = '/user/resync/list' AND p.service_name = 'USER_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);
