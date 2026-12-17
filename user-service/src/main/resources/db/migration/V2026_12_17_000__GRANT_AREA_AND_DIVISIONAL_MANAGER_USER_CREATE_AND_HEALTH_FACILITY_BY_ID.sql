-- UHIS-4003: Area Manager (AREA_MANAGER) and Divisional Manager (DIVISIONAL_MANAGER) are logged out ("Session
-- expired") when they add a user to a Health Facility or disable a Health Facility.
--
-- Since UHIS-3586 these roles no longer bypass api_role_permission. They hold the top-level endpoints and their
-- first internal call, but not the next internal call, which is checked with the caller's own role. That call
-- returns 401 and spice_web treats any 401 as an expired session.
--   Health Facility -> Add User     POST /admin-service/healthfacility/user-add      (has AM, DM)
--                                   POST /user-service/organization/add-user          (has AM, DM)
--                                   POST /fhir-mapper/user/create                     (missing AM, DM) -> 401
--   Health Facility -> Disable      POST /admin-service/healthfacility/deactivate     (has AM, DM)
--                                   POST /user-service/user/deactivate-healthfacility-user (has AM, DM)
--                                   POST /admin-service/healthfacility-by-id/{id}     (missing AM, DM) -> 401
--   (healthfacility-by-id is also called when a CHW user is deactivated from a Health Facility.)
-- Found by the qa-automation web-access regression (UHIS-3015 / UHIS-3016 suites).
-- HO gets the same two rows from UHIS-3796 (V2026_12_16_007), so it is not added here.
--
-- Adds the two roles to the existing live rows only. It never brings back a soft-deleted row (UHIS-3587).
-- Safe to re-run.
--
-- Rollback (only if this change must be undone):
--   UPDATE public.api_role_permission
--   SET roles = array_remove(array_remove(roles, 'AREA_MANAGER'), 'DIVISIONAL_MANAGER'), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND (service_name, "method", api) IN
--     (('FHIR_MAPPER_SERVICE', 'POST', '/user/create'), ('ADMIN_SERVICE', 'POST', '/healthfacility-by-id/*'));
-- After a data change here, flush the Redis api_permission cache (or wait up to 1 hour).

UPDATE public.api_role_permission
SET roles = array_append(COALESCE(roles, ARRAY[]::varchar[]), 'AREA_MANAGER'),
    updated_at = CURRENT_TIMESTAMP
WHERE "type" = 'API_PERMISSION'
  AND is_deleted = false
  AND NOT ('AREA_MANAGER' = ANY (COALESCE(roles, ARRAY[]::varchar[])))
  AND (service_name, "method", api) IN (
      ('FHIR_MAPPER_SERVICE', 'POST', '/user/create'),
      ('ADMIN_SERVICE', 'POST', '/healthfacility-by-id/*'));

UPDATE public.api_role_permission
SET roles = array_append(COALESCE(roles, ARRAY[]::varchar[]), 'DIVISIONAL_MANAGER'),
    updated_at = CURRENT_TIMESTAMP
WHERE "type" = 'API_PERMISSION'
  AND is_deleted = false
  AND NOT ('DIVISIONAL_MANAGER' = ANY (COALESCE(roles, ARRAY[]::varchar[])))
  AND (service_name, "method", api) IN (
      ('FHIR_MAPPER_SERVICE', 'POST', '/user/create'),
      ('ADMIN_SERVICE', 'POST', '/healthfacility-by-id/*'));
