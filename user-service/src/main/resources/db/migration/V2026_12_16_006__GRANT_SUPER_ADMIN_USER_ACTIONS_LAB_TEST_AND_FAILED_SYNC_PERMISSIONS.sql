-- UHIS-3986 (part 2): more calls that log Super Admin out with "Session expired".
--
-- Same cause as V2026_12_16_005: UHIS-3586 removed Super Admin's bypass of the permission check, and these
-- calls, all on screens the web shows to Super Admin, have no SUPER_ADMIN row. They return 401 and spice_web
-- treats any 401 as an expired session.
--   My Profile -> Save              POST /user-service/user/update
--   Users -> activate toggle        POST /admin-service/healthfacility/user-activate
--                                   POST /user-service/user/activate-user (internal call made by admin-service)
--   Users -> reassign CHW           POST /user-service/user/reassign-chw
--   Users -> offline sync details   POST /user-service/user/offline-sync-details      (no row existed)
--                                   POST /offline-service/offline-sync/user-log (internal call made by user-service;
--                                        no row existed)
--   Locked Users list / Unlock      POST /user-service/user/locked-users, POST /user-service/user/unlock
--   Lab/Imaging Database            GET  /admin-service/unit/list/{type}
--   Failed Sync / Sync Health       GET  /offline-service/offline-sync/failed          (no row existed)
--                                   GET  /offline-service/offline-sync/failed/recovered (no row existed)
--                                   POST /offline-service/offline-sync/failed/retry     (no row existed)
--                                   GET  /offline-service/offline-sync/health/users/{id} (no row existed)
--
-- Part 1 adds SUPER_ADMIN to rows that already exist and are live. It never brings back a soft-deleted row
-- (UHIS-3587). Part 2 inserts the six rows that never existed, for SUPER_ADMIN only, and skips any that
-- already exist in any state. Safe to re-run.
--
-- Rollback (only if this change must be undone):
--   UPDATE public.api_role_permission SET roles = array_remove(roles, 'SUPER_ADMIN'), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND (service_name, "method", api) IN (<the seven rows in part 1>);
--   DELETE FROM public.api_role_permission WHERE type = 'API_PERMISSION' AND roles = ARRAY['SUPER_ADMIN']::varchar[]
--     AND (service_name, "method", api) IN (<the six rows in part 2>);
-- After a data change here, flush the Redis api_permission cache (or wait up to 1 hour).

-- Part 1: existing rows
UPDATE public.api_role_permission
SET roles = array_append(COALESCE(roles, ARRAY[]::varchar[]), 'SUPER_ADMIN'),
    updated_at = CURRENT_TIMESTAMP
WHERE "type" = 'API_PERMISSION'
  AND is_deleted = false
  AND NOT ('SUPER_ADMIN' = ANY (COALESCE(roles, ARRAY[]::varchar[])))
  AND (service_name, "method", api) IN (
      ('USER_SERVICE', 'POST', '/user/update'),
      ('ADMIN_SERVICE', 'POST', '/healthfacility/user-activate'),
      ('USER_SERVICE', 'POST', '/user/activate-user'),
      ('USER_SERVICE', 'POST', '/user/reassign-chw'),
      ('USER_SERVICE', 'POST', '/user/locked-users'),
      ('USER_SERVICE', 'POST', '/user/unlock'),
      ('ADMIN_SERVICE', 'GET', '/unit/list/*')
  );

-- Part 2: rows that never existed
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT v.method, v.api, ARRAY['SUPER_ADMIN']::varchar[], v.service_name, 'API_PERMISSION',
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM (VALUES
    ('USER_SERVICE', 'POST', '/user/offline-sync-details'),
    ('OFFLINE_SERVICE', 'POST', '/offline-sync/user-log'),
    ('OFFLINE_SERVICE', 'GET', '/offline-sync/failed'),
    ('OFFLINE_SERVICE', 'GET', '/offline-sync/failed/recovered'),
    ('OFFLINE_SERVICE', 'POST', '/offline-sync/failed/retry'),
    ('OFFLINE_SERVICE', 'GET', '/offline-sync/health/users/*')
) AS v(service_name, method, api)
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.service_name = v.service_name AND p.method = v.method AND p.api = v.api
);
