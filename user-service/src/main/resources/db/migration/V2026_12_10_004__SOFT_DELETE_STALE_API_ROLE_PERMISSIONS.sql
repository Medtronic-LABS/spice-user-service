-- UHIS-3587 (phase 1): soft-delete stale api_role_permission rows - rows no request can match.
--
-- AuthenticationFilter (Ant patterns since uhis-1.9.0; a pattern without wildcards also covers its
-- sub-paths) only grants access when a row's pattern matches the request path. The 96 rows
-- below match no controller mapping in their service on uhis-dev, so they can never grant anything:
--   - most are method-level paths stored without their controller's base path (spice-service
--     /bp/create, /pnc/details, /update, ...; admin-service /create, /activate, /remove, ...;
--     user-service /locked-users, served at /user/locked-users), left over from the old substring
--     matcher (getRequestURI().contains(api)) that uhis-1.9.0 replaced;
--   - the rest name an endpoint that no longer exists or uses another HTTP method (admin-service
--     POST /branch/list-by-user is a GET, /region/*-file moved to /region-details/*, fhir-mapper
--     /investigation/details, user-service PUT /user/update-culture and
--     PUT /user/terms-and-conditions/update are served as POST only, on every branch). Permission
--     rows are matched per HTTP method, so a PUT row never grants the POST endpoint.
-- Rows per service: ADMIN_SERVICE 13, FHIR_MAPPER_SERVICE 1, SPICE_SERVICE 79, USER_SERVICE 3.
--
-- Deliberately NOT in this list (look stale on uhis-dev but are kept):
--   - the root '/' rows (V2026_03_05_004 template rows);
--   - admin-service /simpleapp-integration/* and fhir-mapper /spice-link/* (UHIS-2857, merged into
--     uhis-dev on 2026-12-14: admin-service serves its endpoints, fhir-mapper /spice-link is not
--     served yet but belongs to that work);
--   - admin-service POST /program-organizers/by-village-ids: live (VillageController has no base
--     path) and feeds the Program Organizer dropdown on the SK create/edit form;
--   - 13 spice-service rows still served by the sl-* / bd-dev controllers: /follow-up/ncd/list and
--     /update, /glucoselog/create, /screening/create, /patient/enrollment, and
--     /medical-review/patient-psychology/* and /patient-nutrition-lifestyle/* (POST create, list,
--     remove and PUT update; their POST update is dead everywhere and is in the list).
-- Rows that are only internal (service-to-service) hops are phase 2 of UHIS-3587, not this migration.
--
-- Merge after UHIS-3586: its V2026_12_07_000 re-activates fhir-mapper POST /investigation/details
-- with ON CONFLICT DO UPDATE, and Flyway runs here with out-of-order enabled.
-- Flush the Redis API-permission cache ("api_permission") after deploy.
--
-- Rollback. Every row this migration changes is saved to api_role_permission_uhis3587_backup first.
-- To undo, run the following, then flush the cache. Run the last line (DELETE FROM
-- flyway_schema_history) only if this migration should apply again: while a user-service image that
-- contains this file is deployed, the next restart re-applies it.
--   UPDATE public.api_role_permission p
--       SET is_active = b.is_active, is_deleted = b.is_deleted, updated_at = b.updated_at
--       FROM public.api_role_permission_uhis3587_backup b WHERE p.id = b.id;
--   DROP TABLE public.api_role_permission_uhis3587_backup;
--   DELETE FROM flyway_schema_history WHERE version = '2026.12.10.004';
-- The backup table can be dropped once this is verified in production.

CREATE TABLE IF NOT EXISTS public.api_role_permission_uhis3587_backup (
    id INTEGER PRIMARY KEY,
    is_active BOOLEAN,
    is_deleted BOOLEAN,
    updated_at TIMESTAMPTZ
);

WITH stale ("method", api, service_name) AS (VALUES
    -- ADMIN_SERVICE
    ('GET', '/*/sub-villages', 'ADMIN_SERVICE'),
    ('PUT', '/activate', 'ADMIN_SERVICE'),
    ('POST', '/branch/list-by-user', 'ADMIN_SERVICE'),
    ('POST', '/by-shasthya-kormi-id', 'ADMIN_SERVICE'),
    ('GET', '/by-shasthya-kormi-id/*', 'ADMIN_SERVICE'),
    ('POST', '/create', 'ADMIN_SERVICE'),
    ('PUT', '/deactivate', 'ADMIN_SERVICE'),
    ('POST', '/kormi-with-shebikas', 'ADMIN_SERVICE'),
    ('PUT', '/kormi-with-shebikas', 'ADMIN_SERVICE'),
    ('POST', '/region/download-file', 'ADMIN_SERVICE'),
    ('POST', '/region/upload-file', 'ADMIN_SERVICE'),
    ('PUT', '/remove', 'ADMIN_SERVICE'),
    ('PUT', '/update/*', 'ADMIN_SERVICE'),
    -- FHIR_MAPPER_SERVICE
    ('POST', '/investigation/details', 'FHIR_MAPPER_SERVICE'),
    -- SPICE_SERVICE
    ('POST', '/anc-pregnancy/create', 'SPICE_SERVICE'),
    ('POST', '/anc-pregnancy/details', 'SPICE_SERVICE'),
    ('POST', '/birth-details', 'SPICE_SERVICE'),
    ('POST', '/birth-history', 'SPICE_SERVICE'),
    ('POST', '/bmi', 'SPICE_SERVICE'),
    ('POST', '/bmi-history', 'SPICE_SERVICE'),
    ('POST', '/bmi/create', 'SPICE_SERVICE'),
    ('POST', '/bp', 'SPICE_SERVICE'),
    ('POST', '/bp/create', 'SPICE_SERVICE'),
    ('POST', '/calculate-wgs', 'SPICE_SERVICE'),
    ('POST', '/confirm-diagnosis', 'SPICE_SERVICE'),
    ('POST', '/confirm-diagnosis/update', 'SPICE_SERVICE'),
    ('POST', '/count', 'SPICE_SERVICE'),
    ('POST', '/create', 'SPICE_SERVICE'),
    ('POST', '/delete', 'SPICE_SERVICE'),
    ('POST', '/diagnosis-details', 'SPICE_SERVICE'),
    ('POST', '/emtct-visit/create', 'SPICE_SERVICE'),
    ('POST', '/family-planning/create', 'SPICE_SERVICE'),
    ('POST', '/family-planning/details', 'SPICE_SERVICE'),
    ('POST', '/get-by-id', 'SPICE_SERVICE'),
    ('POST', '/get-diagnosis-details', 'SPICE_SERVICE'),
    ('GET', '/get-instructions', 'SPICE_SERVICE'),
    ('POST', '/height', 'SPICE_SERVICE'),
    ('POST', '/height/create', 'SPICE_SERVICE'),
    ('POST', '/history', 'SPICE_SERVICE'),
    ('POST', '/iccm-general/create', 'SPICE_SERVICE'),
    ('POST', '/iccm-general/details', 'SPICE_SERVICE'),
    ('POST', '/iccm-under-2months/create', 'SPICE_SERVICE'),
    ('POST', '/iccm-under-2months/details', 'SPICE_SERVICE'),
    ('POST', '/iccm-under-5years/create', 'SPICE_SERVICE'),
    ('POST', '/iccm-under-5years/details', 'SPICE_SERVICE'),
    ('POST', '/labour-mother-neonate/create', 'SPICE_SERVICE'),
    ('POST', '/labour-mother-neonate/details', 'SPICE_SERVICE'),
    ('POST', '/list', 'SPICE_SERVICE'),
    ('POST', '/medical-review/mother-neonate/summary-create', 'SPICE_SERVICE'),
    ('POST', '/medical-review/patient-psychology/update', 'SPICE_SERVICE'),
    ('POST', '/member-assessment-history', 'SPICE_SERVICE'),
    ('POST', '/ncd/create', 'SPICE_SERVICE'),
    ('POST', '/ncd/date/update', 'SPICE_SERVICE'),
    ('POST', '/ncd/details', 'SPICE_SERVICE'),
    ('POST', '/ncd/history-list', 'SPICE_SERVICE'),
    ('POST', '/ncd/history-summary', 'SPICE_SERVICE'),
    ('POST', '/ncd/summary-create', 'SPICE_SERVICE'),
    ('POST', '/offline/list', 'SPICE_SERVICE'),
    ('POST', '/patient-lifestyle-details', 'SPICE_SERVICE'),
    ('POST', '/patient-nutrition-lifestyle/update', 'SPICE_SERVICE'),
    ('POST', '/patient-status', 'SPICE_SERVICE'),
    ('POST', '/patient-status/create', 'SPICE_SERVICE'),
    ('POST', '/patient-status/details', 'SPICE_SERVICE'),
    ('POST', '/patient-type', 'SPICE_SERVICE'),
    ('POST', '/patient-type/create', 'SPICE_SERVICE'),
    ('POST', '/patientDetails', 'SPICE_SERVICE'),
    ('POST', '/pnc-child/create', 'SPICE_SERVICE'),
    ('POST', '/pnc-history', 'SPICE_SERVICE'),
    ('POST', '/pnc/create', 'SPICE_SERVICE'),
    ('POST', '/pnc/details', 'SPICE_SERVICE'),
    ('PUT', '/pregnancy-anc-risk/update', 'SPICE_SERVICE'),
    ('POST', '/pregnancy-details', 'SPICE_SERVICE'),
    ('POST', '/pregnancy/create', 'SPICE_SERVICE'),
    ('POST', '/pregnancy/details', 'SPICE_SERVICE'),
    ('POST', '/pregnancy/info', 'SPICE_SERVICE'),
    ('POST', '/referral-tickets', 'SPICE_SERVICE'),
    ('POST', '/referral-tickets/create', 'SPICE_SERVICE'),
    ('POST', '/referred-site-update', 'SPICE_SERVICE'),
    ('POST', '/search', 'SPICE_SERVICE'),
    ('POST', '/summary-create', 'SPICE_SERVICE'),
    ('POST', '/tb/create', 'SPICE_SERVICE'),
    ('POST', '/tb/details', 'SPICE_SERVICE'),
    ('POST', '/treatment-details', 'SPICE_SERVICE'),
    ('POST', '/update', 'SPICE_SERVICE'),
    ('POST', '/update-deceased', 'SPICE_SERVICE'),
    ('POST', '/update-patient-status', 'SPICE_SERVICE'),
    ('PUT', '/update-view-status', 'SPICE_SERVICE'),
    ('POST', '/user/peer-supervisor/*', 'SPICE_SERVICE'),
    ('POST', '/user/user-villages/*', 'SPICE_SERVICE'),
    ('POST', '/vital-details', 'SPICE_SERVICE'),
    ('POST', '/weight', 'SPICE_SERVICE'),
    ('POST', '/weight/create', 'SPICE_SERVICE'),
    ('POST', '/who-clinical-stage/create', 'SPICE_SERVICE'),
    -- USER_SERVICE
    ('POST', '/locked-users', 'USER_SERVICE'),
    ('PUT', '/user/terms-and-conditions/update', 'USER_SERVICE'),
    ('PUT', '/user/update-culture', 'USER_SERVICE')
), targets AS (
    SELECT p.id, p.is_active, p.is_deleted, p.updated_at
    FROM public.api_role_permission p
    JOIN stale s ON p."method" = s."method" AND p.api = s.api AND p.service_name = s.service_name
    WHERE p."type" = 'API_PERMISSION'
      AND NOT p.is_deleted
), saved AS (
    INSERT INTO public.api_role_permission_uhis3587_backup (id, is_active, is_deleted, updated_at)
    SELECT id, is_active, is_deleted, updated_at FROM targets
    ON CONFLICT (id) DO NOTHING
)
UPDATE public.api_role_permission p
SET is_active = false,
    is_deleted = true,
    updated_at = CURRENT_TIMESTAMP
FROM targets t
WHERE p.id = t.id;
