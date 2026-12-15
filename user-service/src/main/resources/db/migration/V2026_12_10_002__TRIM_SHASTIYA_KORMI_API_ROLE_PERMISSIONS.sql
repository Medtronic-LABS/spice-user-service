-- UHIS-3592: trim SHASTIYA_KORMI (SK) in api_role_permission to the rows it actually needs
-- (spice_mobile 1.9.0+ and the data_migration scripts that log in as SK).
--
-- SK was granted on hundreds of shared rows in bulk (V2026_02_17_001 and the cfr seeds) while it
-- still skipped the role check. With the bypass retired (UHIS-3586) those rows only keep admin,
-- web, cfr and user-admin endpoints open to SK. The keep/remove split was verified live on the
-- local stack with the bypass off and internal-hop role checks on (skip-role-check=false): SK
-- mobile replay with real request bodies, the QA SK suite and the data_migration SK calls all
-- pass on the trimmed set, and the endpoints listed below are denied to SK.
--
-- Deliberately kept for SK (not in the list below): the admin-service hops of
-- /static-data/form-data (workflow-customization, clinical-workflow, country-customization),
-- /healthfacility-by-id/* (hop of /user/support), the member-transfer rows per the ticket
-- (/regions/*, member-transfer/member-list and its hops /shasthya-shebika/names-by-ids and
-- /user/by-ids), the email rows used by /user/support, and admin-service POST /village and
-- /village/member-sequence (patient-id generation behind the data_migration
-- /patient/ncd-follow-up calls SK makes, granted in UHIS-3586 V2026_12_10_003).
--
-- 1. Remove SK from 285 rows:
--    ADMIN_SERVICE 146, AUTH_SERVICE 2, CFR_SERVICE 28, CQL_SERVICE 2, FHIR_MAPPER_SERVICE 5,
--    NOTIFICATION_SERVICE 3, OFFLINE_SERVICE 2, SPICE_SERVICE 59, USER_SERVICE 38.
--    This includes the 3 SK-only notification rows added by V2026_12_10_000 (in-app create, SMS
--    template, SMS save), which SK never reaches (offline sync runs as the job user), and the
--    two single-segment wildcards that silently opened other endpoints to SK: user-service
--    POST /user/* (/user/profile, /user/admin-users, /user/roles-list) and admin-service
--    POST /healthfacility/* (21 admin endpoints incl. create, delete, user-add, user-remove, list).
--    It also covers the fhir-mapper POST /users/activate-deactivate and
--    /organization/activate-deactivate hops, reached only from the user-service admin endpoints
--    /user/update-active-status and /organization/activate-deactivate, which SK loses here too.
--    A row left with no role is soft-deleted (is_active = false, is_deleted = true); its roles
--    column keeps the empty array.
-- 2. Add SK to 14 rows it needs (insert, or union SK into an existing row): the offline-sync
--    households/members/follow-ups and in-app-analytics upload the app calls, the household
--    update and national-id lookup calls of the data_migration scripts (spice-service and the
--    fhir-mapper hop), user-service POST /user/update-culture and /user/by-fhir-ids, and
--    admin-service POST /healthfacility/list-full (data_migration facility lookup) and
--    /healthfacility/chiefdom-list-by-ids (hop of /static-data/user-data at SK login). These
--    four were only reachable through the two removed wildcards.
--
-- Merge after UHIS-3586: Flyway runs here with out-of-order enabled, so a later-applied 3586
-- migration would re-add SK to the notification rows removed in step 1.
-- Flush the Redis API-permission cache ("api_permission") after deploy.
--
-- Rollback. Every row this migration changes is saved to api_role_permission_uhis3592_backup
-- first (rows it inserts are recorded with inserted = true). To undo, run the following, then
-- flush the cache (the last line lets this migration run again on a later deploy):
--   DELETE FROM public.api_role_permission p
--       USING public.api_role_permission_uhis3592_backup b WHERE p.id = b.id AND b.inserted;
--   UPDATE public.api_role_permission p
--       SET roles = b.roles, is_active = b.is_active, is_deleted = b.is_deleted, updated_at = b.updated_at
--       FROM public.api_role_permission_uhis3592_backup b WHERE p.id = b.id AND NOT b.inserted;
--   DROP TABLE public.api_role_permission_uhis3592_backup;
--   DELETE FROM flyway_schema_history WHERE version = '2026.12.10.002';
-- The backup table can be dropped once the trim is verified in production.

CREATE TABLE IF NOT EXISTS public.api_role_permission_uhis3592_backup (
    id INTEGER PRIMARY KEY,
    roles VARCHAR[],
    is_active BOOLEAN,
    is_deleted BOOLEAN,
    updated_at TIMESTAMPTZ,
    inserted BOOLEAN NOT NULL DEFAULT FALSE
);

-- 1. Remove SK.
WITH sk_remove ("method", api, service_name) AS (VALUES
    -- ADMIN_SERVICE
    ('GET', '/', 'ADMIN_SERVICE'),
    ('POST', '/', 'ADMIN_SERVICE'),
    ('PUT', '/', 'ADMIN_SERVICE'),
    ('GET', '/*/sub-villages', 'ADMIN_SERVICE'),
    ('PUT', '/activate', 'ADMIN_SERVICE'),
    ('GET', '/api-role-permissions/*', 'ADMIN_SERVICE'),
    ('DELETE', '/branch/*', 'ADMIN_SERVICE'),
    ('GET', '/branch/*', 'ADMIN_SERVICE'),
    ('POST', '/branch/create', 'ADMIN_SERVICE'),
    ('POST', '/branch/list', 'ADMIN_SERVICE'),
    ('POST', '/branch/list-by-unions', 'ADMIN_SERVICE'),
    ('GET', '/branch/list-by-user', 'ADMIN_SERVICE'),
    ('POST', '/branch/list-by-user', 'ADMIN_SERVICE'),
    ('PUT', '/branch/update', 'ADMIN_SERVICE'),
    ('GET', '/branch/{id}', 'ADMIN_SERVICE'),
    ('POST', '/by-shasthya-kormi-id', 'ADMIN_SERVICE'),
    ('GET', '/by-shasthya-kormi-id/*', 'ADMIN_SERVICE'),
    ('GET', '/category/list', 'ADMIN_SERVICE'),
    ('POST', '/chiefdom-list', 'ADMIN_SERVICE'),
    ('POST', '/chiefdom/all', 'ADMIN_SERVICE'),
    ('POST', '/chiefdom/create', 'ADMIN_SERVICE'),
    ('POST', '/chiefdom/details', 'ADMIN_SERVICE'),
    ('POST', '/chiefdom/list', 'ADMIN_SERVICE'),
    ('PUT', '/chiefdom/update', 'ADMIN_SERVICE'),
    ('POST', '/clinical-workflow/create', 'ADMIN_SERVICE'),
    ('POST', '/clinical-workflow/list', 'ADMIN_SERVICE'),
    ('PUT', '/clinical-workflow/remove', 'ADMIN_SERVICE'),
    ('PUT', '/clinical-workflow/update', 'ADMIN_SERVICE'),
    ('POST', '/community-units', 'ADMIN_SERVICE'),
    ('POST', '/country-codes', 'ADMIN_SERVICE'),
    ('POST', '/country-customization/create', 'ADMIN_SERVICE'),
    ('POST', '/country-customization/details', 'ADMIN_SERVICE'),
    ('PUT', '/country-customization/update', 'ADMIN_SERVICE'),
    ('PUT', '/country-customization/update-display-values', 'ADMIN_SERVICE'),
    ('POST', '/country/create', 'ADMIN_SERVICE'),
    ('POST', '/country/details', 'ADMIN_SERVICE'),
    ('POST', '/country/list', 'ADMIN_SERVICE'),
    ('PUT', '/country/update', 'ADMIN_SERVICE'),
    ('POST', '/country/user-add', 'ADMIN_SERVICE'),
    ('DELETE', '/country/user-remove', 'ADMIN_SERVICE'),
    ('PUT', '/country/user-update', 'ADMIN_SERVICE'),
    ('POST', '/create', 'ADMIN_SERVICE'),
    ('POST', '/cultures', 'ADMIN_SERVICE'),
    ('POST', '/data/chiefdoms/*', 'ADMIN_SERVICE'),
    ('POST', '/data/districts/*', 'ADMIN_SERVICE'),
    ('GET', '/data/sub-villages/*', 'ADMIN_SERVICE'),
    ('POST', '/data/villages/*', 'ADMIN_SERVICE'),
    ('PUT', '/deactivate', 'ADMIN_SERVICE'),
    ('GET', '/designation/list/*', 'ADMIN_SERVICE'),
    ('POST', '/district-list', 'ADMIN_SERVICE'),
    ('PUT', '/district/activate', 'ADMIN_SERVICE'),
    ('POST', '/district/create', 'ADMIN_SERVICE'),
    ('POST', '/district/deactivate', 'ADMIN_SERVICE'),
    ('POST', '/district/deactivate-list', 'ADMIN_SERVICE'),
    ('POST', '/district/details', 'ADMIN_SERVICE'),
    ('POST', '/district/district-list', 'ADMIN_SERVICE'),
    ('POST', '/district/list', 'ADMIN_SERVICE'),
    ('POST', '/district/update', 'ADMIN_SERVICE'),
    ('POST', '/district/villages-list', 'ADMIN_SERVICE'),
    ('POST', '/health-facility/all/*', 'ADMIN_SERVICE'),
    ('POST', '/health-facility/cfr-list', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility-types', 'ADMIN_SERVICE'),
    ('GET', '/healthfacility-types-by-country/*', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/*', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/activate', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/check-postal-code-unique', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/chiefdom-list/*', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/country-list/*', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/create', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/deactivate', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/delete', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/details', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/details-by-fhir-id', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/filter-list', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/list', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/list-cities', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/list/ids', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/unlinked-villages-list', 'ADMIN_SERVICE'),
    ('PUT', '/healthfacility/update', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/user-activate', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/user-add', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/user-deactivate', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/user-remove', 'ADMIN_SERVICE'),
    ('PUT', '/healthfacility/user-update', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/validate', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/verify', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/villages-list', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/villages/id', 'ADMIN_SERVICE'),
    ('POST', '/kormi-with-shebikas', 'ADMIN_SERVICE'),
    ('PUT', '/kormi-with-shebikas', 'ADMIN_SERVICE'),
    ('POST', '/lab-test-customization/create', 'ADMIN_SERVICE'),
    ('POST', '/lab-test-customization/delete', 'ADMIN_SERVICE'),
    ('POST', '/lab-test-customization/get-by-unique-name', 'ADMIN_SERVICE'),
    ('POST', '/lab-test-customization/list', 'ADMIN_SERVICE'),
    ('POST', '/lab-test-customization/search', 'ADMIN_SERVICE'),
    ('POST', '/lab-test-customization/update', 'ADMIN_SERVICE'),
    ('POST', '/lab-test-customization/validate', 'ADMIN_SERVICE'),
    ('POST', '/labtest/create', 'ADMIN_SERVICE'),
    ('POST', '/labtest/details', 'ADMIN_SERVICE'),
    ('POST', '/labtest/list', 'ADMIN_SERVICE'),
    ('POST', '/labtest/remove', 'ADMIN_SERVICE'),
    ('POST', '/labtest/update', 'ADMIN_SERVICE'),
    ('POST', '/medication/classification-list', 'ADMIN_SERVICE'),
    ('POST', '/medication/create', 'ADMIN_SERVICE'),
    ('POST', '/medication/details', 'ADMIN_SERVICE'),
    ('POST', '/medication/details-by-ids', 'ADMIN_SERVICE'),
    ('POST', '/medication/dosageform-list', 'ADMIN_SERVICE'),
    ('POST', '/medication/getByName', 'ADMIN_SERVICE'),
    ('POST', '/medication/group-list', 'ADMIN_SERVICE'),
    ('POST', '/medication/list', 'ADMIN_SERVICE'),
    ('POST', '/medication/remove', 'ADMIN_SERVICE'),
    ('POST', '/medication/search', 'ADMIN_SERVICE'),
    ('POST', '/medication/search-by-ids', 'ADMIN_SERVICE'),
    ('PUT', '/medication/update', 'ADMIN_SERVICE'),
    ('POST', '/medication/validate', 'ADMIN_SERVICE'),
    ('POST', '/program/create', 'ADMIN_SERVICE'),
    ('POST', '/program/details', 'ADMIN_SERVICE'),
    ('POST', '/program/list', 'ADMIN_SERVICE'),
    ('DELETE', '/program/remove', 'ADMIN_SERVICE'),
    ('PATCH', '/program/update', 'ADMIN_SERVICE'),
    ('POST', '/region-details', 'ADMIN_SERVICE'),
    ('POST', '/region-details/download-file', 'ADMIN_SERVICE'),
    ('POST', '/region-details/upload-file', 'ADMIN_SERVICE'),
    ('POST', '/region/download-file', 'ADMIN_SERVICE'),
    ('POST', '/region/upload-file', 'ADMIN_SERVICE'),
    ('PUT', '/remove', 'ADMIN_SERVICE'),
    ('POST', '/shasthya-shebika/by-shasthya-kormi-id', 'ADMIN_SERVICE'),
    ('POST', '/shasthya-shebika/create', 'ADMIN_SERVICE'),
    ('PUT', '/shasthya-shebika/remove', 'ADMIN_SERVICE'),
    ('PUT', '/shasthya-shebika/remove-by-shasthya-kormi-id/{id}', 'ADMIN_SERVICE'),
    ('PUT', '/shasthya-shebika/update', 'ADMIN_SERVICE'),
    ('GET', '/shasthya-shebika/{id}/sub-villages', 'ADMIN_SERVICE'),
    ('GET', '/sub-village/*', 'ADMIN_SERVICE'),
    ('POST', '/sub-villages-by-ids', 'ADMIN_SERVICE'),
    ('POST', '/terms-and-conditions/details', 'ADMIN_SERVICE'),
    ('GET', '/unit/list/*', 'ADMIN_SERVICE'),
    ('POST', '/unlinked-sub-villages-list', 'ADMIN_SERVICE'),
    ('POST', '/unlinked-villages-list', 'ADMIN_SERVICE'),
    ('PUT', '/update/*', 'ADMIN_SERVICE'),
    ('GET', '/village/*/sub-villages-list', 'ADMIN_SERVICE'),
    ('POST', '/village/household-sequence', 'ADMIN_SERVICE'),
    ('POST', '/villages-list', 'ADMIN_SERVICE'),
    ('POST', '/workflow-customization/create', 'ADMIN_SERVICE'),
    ('POST', '/workflow-customization/details', 'ADMIN_SERVICE'),
    ('PUT', '/workflow-customization/remove', 'ADMIN_SERVICE'),
    ('PUT', '/workflow-customization/update', 'ADMIN_SERVICE'),
    -- AUTH_SERVICE
    ('POST', '/', 'AUTH_SERVICE'),
    ('POST', '/session', 'AUTH_SERVICE'),
    -- CFR_SERVICE
    ('GET', '/', 'CFR_SERVICE'),
    ('POST', '/', 'CFR_SERVICE'),
    ('POST', '/health-facility/list', 'CFR_SERVICE'),
    ('POST', '/region/list', 'CFR_SERVICE'),
    ('POST', '/report/hf-report', 'CFR_SERVICE'),
    ('POST', '/report/list', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/MOH', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/MOH-connect', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/assessed-patient-list', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/assessed-patients-download', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/daily-register', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/enrolled-patient-list', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/enrolled-patients-download', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/list', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/patient-status-report', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/permanent-register', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/prescription-list', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/prescription-report-list', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/screened-patient-list', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/screened-patients-download', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/user-performance-download', 'CFR_SERVICE'),
    ('POST', '/reporting-analytics/user-performance-report', 'CFR_SERVICE'),
    ('POST', '/reports/sk-report/export', 'CFR_SERVICE'),
    ('POST', '/reports/sk-report/view', 'CFR_SERVICE'),
    ('POST', '/reports/ss-report/export', 'CFR_SERVICE'),
    ('POST', '/reports/ss-report/view', 'CFR_SERVICE'),
    ('POST', '/user/phu-chw-list', 'CFR_SERVICE'),
    ('POST', '/user/supervisors-chw-list', 'CFR_SERVICE'),
    -- CQL_SERVICE
    ('GET', '/', 'CQL_SERVICE'),
    ('POST', '/', 'CQL_SERVICE'),
    -- FHIR_MAPPER_SERVICE
    ('POST', '/', 'FHIR_MAPPER_SERVICE'),
    ('PUT', '/', 'FHIR_MAPPER_SERVICE'),
    ('POST', '/organization/activate-deactivate', 'FHIR_MAPPER_SERVICE'),
    ('POST', '/user/create', 'FHIR_MAPPER_SERVICE'),
    ('POST', '/users/activate-deactivate', 'FHIR_MAPPER_SERVICE'),
    -- NOTIFICATION_SERVICE
    ('POST', '/inapp-notification/create', 'NOTIFICATION_SERVICE'),
    ('GET', '/sms/get-sms-template-values/*', 'NOTIFICATION_SERVICE'),
    ('POST', '/sms/save-outboundsms', 'NOTIFICATION_SERVICE'),
    -- OFFLINE_SERVICE
    ('GET', '/', 'OFFLINE_SERVICE'),
    ('POST', '/', 'OFFLINE_SERVICE'),
    -- SPICE_SERVICE
    ('GET', '/', 'SPICE_SERVICE'),
    ('POST', '/', 'SPICE_SERVICE'),
    ('PUT', '/', 'SPICE_SERVICE'),
    ('POST', '/assessment/bp-log-create', 'SPICE_SERVICE'),
    ('POST', '/assessment/create', 'SPICE_SERVICE'),
    ('POST', '/bplog/list', 'SPICE_SERVICE'),
    ('POST', '/follow-up', 'SPICE_SERVICE'),
    ('POST', '/follow-up/ncd/list', 'SPICE_SERVICE'),
    ('POST', '/follow-up/ncd/update', 'SPICE_SERVICE'),
    ('POST', '/follow-up/offline/assessment-followups', 'SPICE_SERVICE'),
    ('POST', '/follow-up/offline/lost-to-followups', 'SPICE_SERVICE'),
    ('POST', '/follow-up/offline/medical-review-followups', 'SPICE_SERVICE'),
    ('POST', '/follow-up/offline/screening-followups', 'SPICE_SERVICE'),
    ('POST', '/glucoselog/create', 'SPICE_SERVICE'),
    ('POST', '/glucoselog/list', 'SPICE_SERVICE'),
    ('POST', '/household/create-member', 'SPICE_SERVICE'),
    ('POST', '/household/list', 'SPICE_SERVICE'),
    ('POST', '/investigation/create', 'SPICE_SERVICE'),
    ('POST', '/investigation/history-list', 'SPICE_SERVICE'),
    ('POST', '/investigation/list', 'SPICE_SERVICE'),
    ('POST', '/investigation/remove', 'SPICE_SERVICE'),
    ('POST', '/medical-review/birth-details', 'SPICE_SERVICE'),
    ('POST', '/medical-review/mother-neonate/summary-create', 'SPICE_SERVICE'),
    ('POST', '/medical-review/ncd/details', 'SPICE_SERVICE'),
    ('POST', '/medical-review/ncd/summary-create', 'SPICE_SERVICE'),
    ('POST', '/medical-review/patient-psychology/create', 'SPICE_SERVICE'),
    ('POST', '/medical-review/patient-psychology/list', 'SPICE_SERVICE'),
    ('POST', '/medical-review/patient-psychology/remove', 'SPICE_SERVICE'),
    ('POST', '/medical-review/patient-psychology/update', 'SPICE_SERVICE'),
    ('POST', '/medical-review/pnc-history', 'SPICE_SERVICE'),
    ('PUT', '/medical-review/update-prescribed-facility', 'SPICE_SERVICE'),
    ('GET', '/meta/get-ss-prefix', 'SPICE_SERVICE'),
    ('POST', '/offline/list', 'SPICE_SERVICE'),
    ('POST', '/patient-nutrition-lifestyle/create', 'SPICE_SERVICE'),
    ('POST', '/patient-nutrition-lifestyle/list', 'SPICE_SERVICE'),
    ('POST', '/patient-nutrition-lifestyle/remove', 'SPICE_SERVICE'),
    ('POST', '/patient-nutrition-lifestyle/update', 'SPICE_SERVICE'),
    ('POST', '/patient-treatment-plan/update', 'SPICE_SERVICE'),
    ('POST', '/patient/list', 'SPICE_SERVICE'),
    ('POST', '/patient/patientDetails', 'SPICE_SERVICE'),
    ('POST', '/patient/pregnancy/create', 'SPICE_SERVICE'),
    ('POST', '/patient/pregnancy/details', 'SPICE_SERVICE'),
    ('POST', '/patient/referral-tickets', 'SPICE_SERVICE'),
    ('POST', '/patient/search', 'SPICE_SERVICE'),
    ('POST', '/patient/validate', 'SPICE_SERVICE'),
    ('POST', '/patientvisit/create', 'SPICE_SERVICE'),
    ('POST', '/prescription-request/fill-prescription/list', 'SPICE_SERVICE'),
    ('POST', '/prescription-request/fill-prescription/update', 'SPICE_SERVICE'),
    ('POST', '/prescription-request/list', 'SPICE_SERVICE'),
    ('POST', '/prescription-request/prescribed-details', 'SPICE_SERVICE'),
    ('POST', '/prescription-request/refill-prescription/history', 'SPICE_SERVICE'),
    ('POST', '/screening/create', 'SPICE_SERVICE'),
    ('POST', '/screening/dashboard-count', 'SPICE_SERVICE'),
    ('POST', '/static-data/frequencies', 'SPICE_SERVICE'),
    ('GET', '/static-data/get-meta-form', 'SPICE_SERVICE'),
    ('POST', '/static-data/menu', 'SPICE_SERVICE'),
    ('POST', '/static-data/meta-data/tb', 'SPICE_SERVICE'),
    ('POST', '/static-data/meta-data/users-and-facilities', 'SPICE_SERVICE'),
    ('POST', '/static-data/set-meta-data-cache', 'SPICE_SERVICE'),
    -- USER_SERVICE
    ('GET', '/', 'USER_SERVICE'),
    ('POST', '/', 'USER_SERVICE'),
    ('POST', '/locked-users', 'USER_SERVICE'),
    ('POST', '/organization/activate-deactivate', 'USER_SERVICE'),
    ('POST', '/organization/create-chiefdom', 'USER_SERVICE'),
    ('POST', '/organization/create-country', 'USER_SERVICE'),
    ('POST', '/organization/create-district', 'USER_SERVICE'),
    ('GET', '/organization/details', 'USER_SERVICE'),
    ('GET', '/organization/details/*', 'USER_SERVICE'),
    ('POST', '/organization/organizations-by-form-name/*', 'USER_SERVICE'),
    ('PUT', '/organization/update', 'USER_SERVICE'),
    ('PUT', '/organization/update-country-display-values', 'USER_SERVICE'),
    ('POST', '/user/*', 'USER_SERVICE'),
    ('GET', '/user/*/branches', 'USER_SERVICE'),
    ('GET', '/user/*/districts', 'USER_SERVICE'),
    ('GET', '/user/*/upazilas', 'USER_SERVICE'),
    ('POST', '/user/admin-users', 'USER_SERVICE'),
    ('POST', '/user/details/*', 'USER_SERVICE'),
    ('POST', '/user/forgot-password/sms/{username}/{appType}', 'USER_SERVICE'),
    ('POST', '/user/forgot-password/{username}/{appType}', 'USER_SERVICE'),
    ('POST', '/user/get-by-tenants', 'USER_SERVICE'),
    ('POST', '/user/profile', 'USER_SERVICE'),
    ('POST', '/user/reset-password/*', 'USER_SERVICE'),
    ('GET', '/user/reset-password/sms/*', 'USER_SERVICE'),
    ('GET', '/user/reset-password/sms/{url}', 'USER_SERVICE'),
    ('POST', '/user/reset-password/{token}', 'USER_SERVICE'),
    ('POST', '/user/roles-list', 'USER_SERVICE'),
    ('PUT', '/user/super-admin/remove/*', 'USER_SERVICE'),
    ('PUT', '/user/terms-and-conditions/update', 'USER_SERVICE'),
    ('POST', '/user/update-active-status', 'USER_SERVICE'),
    ('POST', '/user/update-branches', 'USER_SERVICE'),
    ('PUT', '/user/update-culture', 'USER_SERVICE'),
    ('POST', '/user/update-districts', 'USER_SERVICE'),
    ('POST', '/user/update-password/*', 'USER_SERVICE'),
    ('POST', '/user/update-password/{token}', 'USER_SERVICE'),
    ('POST', '/user/update-upazilas', 'USER_SERVICE'),
    ('POST', '/user/verify-token/*', 'USER_SERVICE'),
    ('POST', '/user/verify-token/{token}', 'USER_SERVICE')
),
saved AS (
    INSERT INTO public.api_role_permission_uhis3592_backup (id, roles, is_active, is_deleted, updated_at)
    SELECT p.id, p.roles, p.is_active, p.is_deleted, p.updated_at
    FROM public.api_role_permission p
    JOIN sk_remove t ON t."method" = p."method" AND t.api = p.api AND t.service_name = p.service_name
    WHERE 'SHASTIYA_KORMI' = ANY (p.roles)
    ON CONFLICT (id) DO NOTHING
    RETURNING id
)
UPDATE public.api_role_permission p
SET roles = array_remove(p.roles, 'SHASTIYA_KORMI'),
    is_active = p.is_active AND cardinality(array_remove(p.roles, 'SHASTIYA_KORMI')) > 0,
    is_deleted = p.is_deleted OR cardinality(array_remove(p.roles, 'SHASTIYA_KORMI')) = 0,
    updated_at = CURRENT_TIMESTAMP
FROM saved s
WHERE p.id = s.id;

-- 2. Add SK.
WITH sk_add ("method", api, service_name) AS (VALUES
    -- ADMIN_SERVICE
    ('POST', '/healthfacility/chiefdom-list-by-ids', 'ADMIN_SERVICE'),
    ('POST', '/healthfacility/list-full', 'ADMIN_SERVICE'),
    -- FHIR_MAPPER_SERVICE
    ('POST', '/household/member/fhir-ids-by-national-ids', 'FHIR_MAPPER_SERVICE'),
    ('POST', '/household/update', 'FHIR_MAPPER_SERVICE'),
    ('POST', '/household/update-member', 'FHIR_MAPPER_SERVICE'),
    -- OFFLINE_SERVICE
    ('POST', '/offline-sync/follow-ups', 'OFFLINE_SERVICE'),
    ('POST', '/offline-sync/households', 'OFFLINE_SERVICE'),
    ('POST', '/offline-sync/members', 'OFFLINE_SERVICE'),
    -- SPICE_SERVICE
    ('POST', '/household/member/fhir-ids-by-national-ids', 'SPICE_SERVICE'),
    ('POST', '/household/update', 'SPICE_SERVICE'),
    ('POST', '/household/update-member', 'SPICE_SERVICE'),
    ('POST', '/in-app-analytics/upload-file', 'SPICE_SERVICE'),
    -- USER_SERVICE
    ('POST', '/user/by-fhir-ids', 'USER_SERVICE'),
    ('POST', '/user/update-culture', 'USER_SERVICE')
),
saved AS (
    INSERT INTO public.api_role_permission_uhis3592_backup (id, roles, is_active, is_deleted, updated_at)
    SELECT p.id, p.roles, p.is_active, p.is_deleted, p.updated_at
    FROM public.api_role_permission p
    JOIN sk_add t ON t."method" = p."method" AND t.api = p.api AND t.service_name = p.service_name
    WHERE NOT ('SHASTIYA_KORMI' = ANY (COALESCE(p.roles, ARRAY[]::varchar[])) AND p.is_active AND NOT p.is_deleted)
    ON CONFLICT (id) DO NOTHING
    RETURNING id
),
upserted AS (
    INSERT INTO public.api_role_permission
        ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
    SELECT t."method", t.api, ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', t.service_name,
           -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
    FROM sk_add t
    ON CONFLICT (api, service_name, "method") DO UPDATE SET
        roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
        is_active = true,
        is_deleted = false,
        updated_at = CURRENT_TIMESTAMP
    WHERE public.api_role_permission.id IN (SELECT id FROM saved)
    RETURNING id, (xmax = 0) AS inserted
)
INSERT INTO public.api_role_permission_uhis3592_backup (id, inserted)
SELECT id, true FROM upserted WHERE inserted
ON CONFLICT (id) DO NOTHING;
