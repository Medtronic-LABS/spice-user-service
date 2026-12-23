-- UHIS-4018: CHCP is logged out ("Session expired") when opening a patient in the mobile Dispense flow, and PO / FO
-- are logged out by internal calls behind login, patient search, follow-up sync and Contact Support.
--
-- Since UHIS-3586 these roles no longer bypass api_role_permission. Internal calls are checked with the caller's
-- own role, and the mobile app treats any 401 as an expired session.
--
--   CHCP, Dispense -> open patient   POST /spice-service/patient/patientDetails   (only REGION_ADMIN, CHW, NURSE) -> 401
--                                    POST /fhir-mapper/patient/patientDetails      (internal call, missing CHCP)
--     fill-prescription/list and refill-prescription/history allow CHCP, but their fhir-mapper call
--     (dispense-prescription/list, /history) looks up the medicines with
--                                    POST /admin-service/medication/search-by-ids  (missing CHCP) -> 401
--     fill-prescription/update and its fhir-mapper call already allow CHCP.
--
--   CHCP, login form-data           POST /spice-service/static-data/form-data already allows CHCP, but the
--                                   admin calls inside it did not. Any one of them is a 401, shown as
--                                   "Session expired" before the patient screen opens:
--                                     POST /workflow-customization/static-data/get-list
--                                     POST /clinical-workflow/get-all-workflows
--                                     POST /clinical-workflow/get-workflows
--                                     POST /country-customization/static-data/get-list/*
--                                   The follow-up download then calls POST /spice-service/follow-up/criteria,
--                                   which also rejected CHCP.
--
--   CHCP, patient search (to pick the patient to dispense)
--                                   POST /spice-service/patient/search -> POST /admin-service/healthfacility/villages/id
--                                   (facility villages for the search scope) and POST /fhir-mapper/patient/search,
--                                   both missing CHCP. PO / FO scope by their own villages and do not make the admin call.
--
--   PO / FO internal calls (each entry point already allows PO and FO):
--     static-data/form-data (login)   -> POST /admin-service/workflow-customization/static-data/get-list
--                                        POST /admin-service/clinical-workflow/get-all-workflows
--                                        POST /admin-service/clinical-workflow/get-workflows
--                                        POST /admin-service/country-customization/static-data/get-list/*
--     patient/search (online search)  -> POST /fhir-mapper/patient/search
--     offline-sync/follow-ups         -> POST /spice-service/follow-up/criteria
--     user/support (Contact Support)  -> POST /admin-service/healthfacility-by-id/*
--
-- Adds the roles to the existing live rows only. It never brings back a soft-deleted row (UHIS-3587).
-- Safe to re-run.
--
-- Rollback (only if this change must be undone):
--   UPDATE public.api_role_permission
--   SET roles = array_remove(roles, 'CHCP'), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND (service_name, "method", api) IN
--     (('SPICE_SERVICE', 'POST', '/patient/patientDetails'),
--      ('FHIR_MAPPER_SERVICE', 'POST', '/patient/patientDetails'),
--      ('ADMIN_SERVICE', 'POST', '/workflow-customization/static-data/get-list'),
--      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-all-workflows'),
--      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-workflows'),
--      ('ADMIN_SERVICE', 'POST', '/country-customization/static-data/get-list/*'),
--      ('SPICE_SERVICE', 'POST', '/follow-up/criteria'),
--      ('FHIR_MAPPER_SERVICE', 'POST', '/patient/search'),
--      ('ADMIN_SERVICE', 'POST', '/healthfacility/villages/id'),
--      ('ADMIN_SERVICE', 'POST', '/medication/search-by-ids'));
--   UPDATE public.api_role_permission
--   SET roles = array_remove(array_remove(roles, 'PO'), 'FO'), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND (service_name, "method", api) IN
--     (('ADMIN_SERVICE', 'POST', '/workflow-customization/static-data/get-list'),
--      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-all-workflows'),
--      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-workflows'),
--      ('ADMIN_SERVICE', 'POST', '/country-customization/static-data/get-list/*'),
--      ('FHIR_MAPPER_SERVICE', 'POST', '/patient/search'),
--      ('SPICE_SERVICE', 'POST', '/follow-up/criteria'),
--      ('ADMIN_SERVICE', 'POST', '/healthfacility-by-id/*'));
-- After a data change here, flush the Redis api_permission cache (or wait up to 1 hour).

UPDATE public.api_role_permission
SET roles = array_append(COALESCE(roles, ARRAY[]::varchar[]), 'CHCP'),
    updated_at = CURRENT_TIMESTAMP
WHERE "type" = 'API_PERMISSION'
  AND is_deleted = false
  AND NOT ('CHCP' = ANY (COALESCE(roles, ARRAY[]::varchar[])))
  AND (service_name, "method", api) IN (
      ('SPICE_SERVICE', 'POST', '/patient/patientDetails'),
      ('FHIR_MAPPER_SERVICE', 'POST', '/patient/patientDetails'),
      ('ADMIN_SERVICE', 'POST', '/workflow-customization/static-data/get-list'),
      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-all-workflows'),
      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-workflows'),
      ('ADMIN_SERVICE', 'POST', '/country-customization/static-data/get-list/*'),
      ('SPICE_SERVICE', 'POST', '/follow-up/criteria'),
      ('FHIR_MAPPER_SERVICE', 'POST', '/patient/search'),
      ('ADMIN_SERVICE', 'POST', '/healthfacility/villages/id'),
      ('ADMIN_SERVICE', 'POST', '/medication/search-by-ids'));

UPDATE public.api_role_permission
SET roles = array_append(COALESCE(roles, ARRAY[]::varchar[]), 'PO'),
    updated_at = CURRENT_TIMESTAMP
WHERE "type" = 'API_PERMISSION'
  AND is_deleted = false
  AND NOT ('PO' = ANY (COALESCE(roles, ARRAY[]::varchar[])))
  AND (service_name, "method", api) IN (
      ('ADMIN_SERVICE', 'POST', '/workflow-customization/static-data/get-list'),
      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-all-workflows'),
      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-workflows'),
      ('ADMIN_SERVICE', 'POST', '/country-customization/static-data/get-list/*'),
      ('FHIR_MAPPER_SERVICE', 'POST', '/patient/search'),
      ('SPICE_SERVICE', 'POST', '/follow-up/criteria'),
      ('ADMIN_SERVICE', 'POST', '/healthfacility-by-id/*'));

UPDATE public.api_role_permission
SET roles = array_append(COALESCE(roles, ARRAY[]::varchar[]), 'FO'),
    updated_at = CURRENT_TIMESTAMP
WHERE "type" = 'API_PERMISSION'
  AND is_deleted = false
  AND NOT ('FO' = ANY (COALESCE(roles, ARRAY[]::varchar[])))
  AND (service_name, "method", api) IN (
      ('ADMIN_SERVICE', 'POST', '/workflow-customization/static-data/get-list'),
      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-all-workflows'),
      ('ADMIN_SERVICE', 'POST', '/clinical-workflow/get-workflows'),
      ('ADMIN_SERVICE', 'POST', '/country-customization/static-data/get-list/*'),
      ('FHIR_MAPPER_SERVICE', 'POST', '/patient/search'),
      ('SPICE_SERVICE', 'POST', '/follow-up/criteria'),
      ('ADMIN_SERVICE', 'POST', '/healthfacility-by-id/*'));
