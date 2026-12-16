-- UHIS-3986 (part 3): disabling a Health Facility logs Super Admin out with "Session expired".
--
-- Same cause as V2026_12_16_005/_006: UHIS-3586 removed Super Admin's bypass of the permission check.
--   Health Facility -> Disable   POST /admin-service/organization/update                  (works)
--                                POST /user-service/user/deactivate-healthfacility-user   (has SUPER_ADMIN)
--                                POST /admin-service/healthfacility-by-id/{id}  (internal call made by user-service;
--                                     no SUPER_ADMIN) -> 401, and spice_web treats any 401 as an expired session.
-- Found by the qa-automation web-access Super Admin regression ("disables the Health Facility it created").
--
-- Adds SUPER_ADMIN to the existing live row only. It never brings back a soft-deleted row (UHIS-3587).
-- Safe to re-run.
--
-- Rollback (only if this change must be undone):
--   UPDATE public.api_role_permission SET roles = array_remove(roles, 'SUPER_ADMIN'), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND service_name = 'ADMIN_SERVICE' AND "method" = 'POST'
--     AND api = '/healthfacility-by-id/*';
-- After a data change here, flush the Redis api_permission cache (or wait up to 1 hour).

UPDATE public.api_role_permission
SET roles = array_append(COALESCE(roles, ARRAY[]::varchar[]), 'SUPER_ADMIN'),
    updated_at = CURRENT_TIMESTAMP
WHERE "type" = 'API_PERMISSION'
  AND is_deleted = false
  AND NOT ('SUPER_ADMIN' = ANY (COALESCE(roles, ARRAY[]::varchar[])))
  AND service_name = 'ADMIN_SERVICE'
  AND "method" = 'POST'
  AND api = '/healthfacility-by-id/*';
