-- UHIS-3586 follow-up: API permissions for the data_migration NCD register_and_reviews script.
--
-- register_and_reviews sends each patient to POST /spice-service/patient/ncd-follow-up, logged in
-- as the patient's enroller: FO, PO, NURSE, CHCP or SHASTIYA_KORMI. That endpoint had no
-- api_role_permission row, and several of the calls it makes with the caller's token were not
-- granted to every one of these roles. With the MOBILE_APP_ROLES bypass retired, all of them 401.
--
-- Call chain (verified live on the local stack with the bypass off, for each of the five roles, in
-- both register and enroll mode, with a review carrying BP, glucose, lab test, prescription and
-- next review date):
--   spice-service  POST /patient/ncd-follow-up
--     admin-service  POST /healthfacility/{tenantId}       (health facility of the request)
--     fhir-mapper    POST /patient/register
--       admin-service  POST /village, /village/member-sequence   (patient id generation)
--     per review:
--     fhir-mapper    POST /patientvisit/create
--     fhir-mapper    POST /assessment/create                      (BP and glucose logs)
--     fhir-mapper    POST /investigation/create                   (lab tests)
--     fhir-mapper    POST /prescription-request/ncd-update        (prescriptions)
--     fhir-mapper    POST /medical-review/ncd/create
--     fhir-mapper    POST /medical-review/ncd/date/update         (next medical review date)
-- Some of these rows already list some of the roles (and NURSE/SHASTIYA_KORMI reach
-- /healthfacility/{tenantId} through POST /healthfacility/*); all five roles are listed on every
-- row so the chain does not depend on another row's wildcard.
--
-- 11 rows, 55 role grants. Idempotent: each row is inserted or, if it already exists, has the
-- listed roles unioned into its existing roles. No role is ever removed.
-- Flush the Redis API-permission cache ("api_permission") after deploy.

INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    -- SPICE_SERVICE
    ('POST', '/patient/ncd-follow-up', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    -- ADMIN_SERVICE
    ('POST', '/healthfacility/{tenantId:[0-9]+}', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/village', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/village/member-sequence', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    -- FHIR_MAPPER_SERVICE
    ('POST', '/patient/register', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patientvisit/create', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/assessment/create', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/investigation/create', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/prescription-request/ncd-update', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/medical-review/ncd/create', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/medical-review/ncd/date/update', ARRAY['FO', 'PO', 'NURSE', 'CHCP', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;
