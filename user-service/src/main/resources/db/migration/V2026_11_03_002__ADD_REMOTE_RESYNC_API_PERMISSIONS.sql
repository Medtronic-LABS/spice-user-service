-- UHIS-3301: remote resync APIs. Trigger (POST /user/resync) and freeze/release (PUT /user/resync)
-- are support actions (SUPER_ADMIN,
-- SUPER_USER). The pre-sync invalidation is called by user-service with the caller's token, so it
-- carries the same roles. The user-service endpoints also check the role in code, because
-- AuthenticationFilter lets some roles bypass api_role_permission. Idempotent.

INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'POST', '/user/resync',
       ARRAY['SUPER_ADMIN','SUPER_USER']::varchar[], 'USER_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = 'POST' AND p.api = '/user/resync' AND p.service_name = 'USER_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);

UPDATE public.api_role_permission
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(roles, ARRAY[]::varchar[]) || ARRAY['SUPER_ADMIN','SUPER_USER']::varchar[]) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE method = 'POST'
  AND api = '/user/resync'
  AND service_name = 'USER_SERVICE'
  AND type = 'API_PERMISSION'
  AND is_deleted = false;

INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'PUT', '/user/resync',
       ARRAY['SUPER_ADMIN','SUPER_USER']::varchar[], 'USER_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = 'PUT' AND p.api = '/user/resync' AND p.service_name = 'USER_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);

UPDATE public.api_role_permission
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(roles, ARRAY[]::varchar[]) || ARRAY['SUPER_ADMIN','SUPER_USER']::varchar[]) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE method = 'PUT'
  AND api = '/user/resync'
  AND service_name = 'USER_SERVICE'
  AND type = 'API_PERMISSION'
  AND is_deleted = false;

INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT 'POST', '/offline-sync/pre-sync/invalidate',
       ARRAY['SUPER_ADMIN','SUPER_USER']::varchar[], 'OFFLINE_SERVICE', 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = 'POST' AND p.api = '/offline-sync/pre-sync/invalidate' AND p.service_name = 'OFFLINE_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);

UPDATE public.api_role_permission
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(roles, ARRAY[]::varchar[]) || ARRAY['SUPER_ADMIN','SUPER_USER']::varchar[]) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE method = 'POST'
  AND api = '/offline-sync/pre-sync/invalidate'
  AND service_name = 'OFFLINE_SERVICE'
  AND type = 'API_PERMISSION'
  AND is_deleted = false;
