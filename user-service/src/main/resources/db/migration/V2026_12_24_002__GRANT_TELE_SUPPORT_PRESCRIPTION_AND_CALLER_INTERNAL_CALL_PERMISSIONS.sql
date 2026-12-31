-- UHIS-4122: follow-up to UHIS-4110 (V2026_12_24_000). Since UHIS-3586 every internal call is checked with the
-- caller's own role, and these internal calls were missing roles that can reach them.
--
--   Prescriptions (not caught in spice: for a patient with prescriptions the whole response is a 401, which the
--   app shows as "Session expired"):
--     POST /spice-service/tele-support/patient-record   (HE, TECHNICAL_TELECOUNSELOR, NON_TECHNICAL_TELECOUNSELOR,
--                                                        CHCP, NURSE)
--       -> POST /fhir-mapper/prescription-request/list      community app type
--       -> POST /fhir-mapper/prescription-request/ncd-list  NCD app type, or a facility with both app types
--            -> POST /admin-service/medication/search-by-ids
--       -> POST /admin-service/medication/details-by-ids    medicine names
--     NURSE's own POST /spice-service/prescription-request/list and /prescribed-details also call
--     /admin-service/medication/details-by-ids.
--
--   Caller names (failure is swallowed in spice, "called by" name and role are just empty):
--     POST /spice-service/tele-support/patient-record, /follow-up/list, /follow-up/list/v2, /patient/member-details
--       -> POST /user-service/user/by-ids
--
--   Location names for TECHNICAL_TELECOUNSELOR and NON_TECHNICAL_TELECOUNSELOR (failure is swallowed in spice,
--   union, upazila and sub-village names are just empty):
--     POST /spice-service/tele-support/patient-record
--       -> POST /admin-service/villages-by-ids
--       -> POST /admin-service/sub-villages-by-village-ids
--
-- Adds the roles to the existing live rows only. It never brings back a soft-deleted row (UHIS-3587).
-- Safe to re-run.
--
-- After deploy, clear the Redis permission cache so the new roles apply at once. A plain "DEL api_permission" does
-- NOT work, because the key is stored in Java-serialized form. Use:
--   redis-cli EVAL "local n=0 for _,k in ipairs(redis.call('KEYS','*api_permission*')) do n=n+redis.call('DEL',k) end return n" 0
-- It should return 1 or more. Otherwise the cache expires on its own within one hour.
--
-- Rollback (only if this change must be undone):
--   UPDATE public.api_role_permission
--   SET roles = ARRAY(SELECT r FROM unnest(roles) r WHERE r <> ALL (ARRAY['HE', 'TECHNICAL_TELECOUNSELOR',
--               'NON_TECHNICAL_TELECOUNSELOR']::varchar[])), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND (service_name, "method", api) IN
--     (('FHIR_MAPPER_SERVICE', 'POST', '/prescription-request/list'),
--      ('FHIR_MAPPER_SERVICE', 'POST', '/prescription-request/ncd-list'),
--      ('ADMIN_SERVICE', 'POST', '/medication/details-by-ids'),
--      ('ADMIN_SERVICE', 'POST', '/medication/search-by-ids'),
--      ('USER_SERVICE', 'POST', '/user/by-ids'));
--   UPDATE public.api_role_permission
--   SET roles = array_remove(roles, 'CHCP'), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND (service_name, "method", api) IN
--     (('FHIR_MAPPER_SERVICE', 'POST', '/prescription-request/list'),
--      ('FHIR_MAPPER_SERVICE', 'POST', '/prescription-request/ncd-list'),
--      ('ADMIN_SERVICE', 'POST', '/medication/details-by-ids'),
--      ('USER_SERVICE', 'POST', '/user/by-ids'));
--   UPDATE public.api_role_permission
--   SET roles = array_remove(roles, 'NURSE'), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND (service_name, "method", api) IN
--     (('ADMIN_SERVICE', 'POST', '/medication/details-by-ids'),
--      ('ADMIN_SERVICE', 'POST', '/medication/search-by-ids'),
--      ('USER_SERVICE', 'POST', '/user/by-ids'));
--   UPDATE public.api_role_permission
--   SET roles = array_remove(array_remove(roles, 'PO'), 'FO'), updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND service_name = 'USER_SERVICE' AND "method" = 'POST' AND api = '/user/by-ids';
--   UPDATE public.api_role_permission
--   SET roles = array_remove(array_remove(roles, 'TECHNICAL_TELECOUNSELOR'), 'NON_TECHNICAL_TELECOUNSELOR'),
--       updated_at = CURRENT_TIMESTAMP
--   WHERE type = 'API_PERMISSION' AND service_name = 'ADMIN_SERVICE' AND "method" = 'POST'
--     AND api IN ('/villages-by-ids', '/sub-villages-by-village-ids');

UPDATE public.api_role_permission p
SET roles = ARRAY(
        SELECT DISTINCT unnest(COALESCE(p.roles, ARRAY[]::varchar[]) || g.roles)
    ),
    updated_at = CURRENT_TIMESTAMP
FROM (VALUES
    ('FHIR_MAPPER_SERVICE', '/prescription-request/list',
     ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'CHCP']::varchar[]),
    ('FHIR_MAPPER_SERVICE', '/prescription-request/ncd-list',
     ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'CHCP']::varchar[]),
    ('ADMIN_SERVICE', '/medication/details-by-ids',
     ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'CHCP', 'NURSE']::varchar[]),
    ('ADMIN_SERVICE', '/medication/search-by-ids',
     ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']::varchar[]),
    ('USER_SERVICE', '/user/by-ids',
     ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'CHCP', 'NURSE', 'PO', 'FO']::varchar[]),
    ('ADMIN_SERVICE', '/villages-by-ids',
     ARRAY['TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[]),
    ('ADMIN_SERVICE', '/sub-villages-by-village-ids',
     ARRAY['TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[])
) AS g(service_name, api, roles)
WHERE p."type" = 'API_PERMISSION'
  AND p.is_deleted = false
  AND p.service_name = g.service_name
  AND p."method" = 'POST'
  AND p.api = g.api
  AND NOT (g.roles <@ COALESCE(p.roles, ARRAY[]::varchar[]));
