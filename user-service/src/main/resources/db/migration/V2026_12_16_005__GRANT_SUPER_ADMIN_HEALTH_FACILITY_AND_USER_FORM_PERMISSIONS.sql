-- UHIS-3986: Super Admin is logged out ("Session expired") when opening Health Facility or Add User.
--
-- UHIS-3586 removed Super Admin's bypass of the permission check, so every call now needs a SUPER_ADMIN
-- row. The calls below had none and returned 401, which spice_web treats as an expired session.
--   Health Facility list       GET  /admin-service/healthfacility-types-by-country/{countryId}
--   Health Facility form       GET  /user-service/organization/check-facility-name-unique
--                              GET  /user-service/organization/check-postal-code-unique
--                              POST /admin-service/healthfacility/check-postal-code-unique (internal call
--                                   made by the user-service postal-code check)
--                              POST /admin-service/healthfacility/list-cities
--   User and facility forms    GET  /admin-service/designation/list/{countryId}
--                              POST /admin-service/country-codes
--                              POST /admin-service/district-list
--   Edit user (internal call)  POST /fhir-mapper/user/update, called by user-service when a user is updated
--
-- Only adds SUPER_ADMIN to rows that already exist and are live. It never inserts a row and never
-- brings back a soft-deleted one (UHIS-3587). Safe to re-run.
--
-- Rollback (only if this change must be undone):
--   UPDATE public.api_role_permission SET roles = array_remove(roles, 'SUPER_ADMIN'), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND (service_name, "method", api) IN (<the nine rows below>);
-- After a data change here, flush the Redis api_permission cache (or wait up to 1 hour).

UPDATE public.api_role_permission
SET roles = array_append(COALESCE(roles, ARRAY[]::varchar[]), 'SUPER_ADMIN'),
    updated_at = CURRENT_TIMESTAMP
WHERE "type" = 'API_PERMISSION'
  AND is_deleted = false
  AND NOT ('SUPER_ADMIN' = ANY (COALESCE(roles, ARRAY[]::varchar[])))
  AND (service_name, "method", api) IN (
      ('ADMIN_SERVICE', 'GET', '/healthfacility-types-by-country/*'),
      ('USER_SERVICE', 'GET', '/organization/check-facility-name-unique'),
      ('USER_SERVICE', 'GET', '/organization/check-postal-code-unique'),
      ('ADMIN_SERVICE', 'POST', '/healthfacility/check-postal-code-unique'),
      ('ADMIN_SERVICE', 'POST', '/healthfacility/list-cities'),
      ('ADMIN_SERVICE', 'GET', '/designation/list/*'),
      ('ADMIN_SERVICE', 'POST', '/country-codes'),
      ('ADMIN_SERVICE', 'POST', '/district-list'),
      ('FHIR_MAPPER_SERVICE', 'POST', '/user/update')
  );
