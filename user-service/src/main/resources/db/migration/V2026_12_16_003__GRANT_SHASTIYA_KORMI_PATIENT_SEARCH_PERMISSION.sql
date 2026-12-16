-- ============================================================================================================
-- UHIS-3986: give SHASTIYA_KORMI (SK) back spice-service POST /patient/search and the two internal calls it
-- makes for a community user.
--
-- Leapwell calls /spice-service/patient/search logged in as an SK user, community search (requested by the
-- Leapwell team; keep these rows if SK permissions are trimmed again). UHIS-3592 (V2026_12_10_002, PR #1731)
-- removed SK from this row and from the admin-service hop below, so since the UHIS-3586 bypass retirement it
-- gets 401 ("No matching roles"). Hops are checked with the caller's role, so SK needs each row on the
-- community-search path (the default when appType is not NON_COMMUNITY):
--   spice-service  POST /patient/search              the app's call
--   admin-service  POST /healthfacility/villages/id  villages of the SK's facility (getCommunityUserVillageIds)
--   fhir-mapper    POST /patient/search              the FHIR search (SK never had it; only NURSE did)
-- Verified on the local stack: SK search 401 -> 200 with results, no refusal in any service.
--
-- Appends SK to the live rows only, once; existing roles are kept. Idempotent.
-- The services cache the permissions in Redis for up to an hour (key api_permission): flush after deploy.
--
-- Rollback:
--   UPDATE public.api_role_permission SET roles = array_remove(roles, 'SHASTIYA_KORMI'), updated_at = CURRENT_TIMESTAMP
--   WHERE (service_name, "method", api) IN (('SPICE_SERVICE', 'POST', '/patient/search'),
--       ('ADMIN_SERVICE', 'POST', '/healthfacility/villages/id'), ('FHIR_MAPPER_SERVICE', 'POST', '/patient/search'));
-- ============================================================================================================
UPDATE public.api_role_permission
SET roles = array_append(COALESCE(roles, ARRAY[]::varchar[]), 'SHASTIYA_KORMI'),
    updated_at = CURRENT_TIMESTAMP
WHERE "type" = 'API_PERMISSION'
  AND is_deleted = false
  AND NOT ('SHASTIYA_KORMI' = ANY (COALESCE(roles, ARRAY[]::varchar[])))
  AND (service_name, "method", api) IN (
      ('SPICE_SERVICE', 'POST', '/patient/search'),
      ('ADMIN_SERVICE', 'POST', '/healthfacility/villages/id'),
      ('FHIR_MAPPER_SERVICE', 'POST', '/patient/search')
  );
