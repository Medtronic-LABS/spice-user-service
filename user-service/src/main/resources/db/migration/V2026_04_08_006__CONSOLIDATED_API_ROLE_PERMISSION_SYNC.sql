-- Consolidated API_ROLE_PERMISSION sync migration.

-- Idempotent: safe to run multiple times.

-- ============================================================
-- A) Full SPICE_SERVICE controller API map sync
-- ============================================================
WITH controller_api_map AS (
    SELECT *
    FROM (
        VALUES
            ('GET', '/devicedetails/get-by-refid/{refId}', 'SPICE_SERVICE'),
            ('GET', '/get-instructions', 'SPICE_SERVICE'),
            ('GET', '/household/{householdId}', 'SPICE_SERVICE'),
            ('GET', '/meta/get-ss-prefix', 'SPICE_SERVICE'),
            ('GET', '/static-data/get-meta-form', 'SPICE_SERVICE'),
            ('POST', '/anc-pregnancy/create', 'SPICE_SERVICE'),
            ('POST', '/anc-pregnancy/details', 'SPICE_SERVICE'),
            ('POST', '/assessment/bp-log-create', 'SPICE_SERVICE'),
            ('POST', '/assessment/create', 'SPICE_SERVICE'),
            ('POST', '/assessment/glucose-log-create', 'SPICE_SERVICE'),
            ('POST', '/birth-details', 'SPICE_SERVICE'),
            ('POST', '/birth-history', 'SPICE_SERVICE'),
            ('POST', '/bmi', 'SPICE_SERVICE'),
            ('POST', '/bmi-history', 'SPICE_SERVICE'),
            ('POST', '/bmi/create', 'SPICE_SERVICE'),
            ('POST', '/bp', 'SPICE_SERVICE'),
            ('POST', '/bp/create', 'SPICE_SERVICE'),
            ('POST', '/bplog/create', 'SPICE_SERVICE'),
            ('POST', '/bplog/list', 'SPICE_SERVICE'),
            ('POST', '/calculate-wgs', 'SPICE_SERVICE'),
            ('POST', '/community-profile/create', 'SPICE_SERVICE'),
            ('POST', '/community-profile/list', 'SPICE_SERVICE'),
            ('POST', '/community-profile/update', 'SPICE_SERVICE'),
            ('POST', '/confirm-diagnosis', 'SPICE_SERVICE'),
            ('POST', '/confirm-diagnosis/update', 'SPICE_SERVICE'),
            ('POST', '/count', 'SPICE_SERVICE'),
            ('POST', '/create', 'SPICE_SERVICE'),
            ('POST', '/delete', 'SPICE_SERVICE'),
            ('POST', '/diagnosis-details', 'SPICE_SERVICE'),
            ('POST', '/emtct-visit/create', 'SPICE_SERVICE'),
            ('POST', '/family-planning/create', 'SPICE_SERVICE'),
            ('POST', '/family-planning/details', 'SPICE_SERVICE'),
            ('POST', '/follow-up/create', 'SPICE_SERVICE'),
            ('POST', '/follow-up/criteria', 'SPICE_SERVICE'),
            ('POST', '/follow-up/list', 'SPICE_SERVICE'),
            ('POST', '/follow-up/ncd/list', 'SPICE_SERVICE'),
            ('POST', '/follow-up/ncd/update', 'SPICE_SERVICE'),
            ('POST', '/follow-up/offline/assessment-followups', 'SPICE_SERVICE'),
            ('POST', '/follow-up/offline/lost-to-followups', 'SPICE_SERVICE'),
            ('POST', '/follow-up/offline/medical-review-followups', 'SPICE_SERVICE'),
            ('POST', '/follow-up/offline/screening-followups', 'SPICE_SERVICE'),
            ('POST', '/follow-up/update', 'SPICE_SERVICE'),
            ('POST', '/get-by-id', 'SPICE_SERVICE'),
            ('POST', '/get-diagnosis-details', 'SPICE_SERVICE'),
            ('POST', '/glucoselog/create', 'SPICE_SERVICE'),
            ('POST', '/glucoselog/list', 'SPICE_SERVICE'),
            ('POST', '/height', 'SPICE_SERVICE'),
            ('POST', '/height/create', 'SPICE_SERVICE'),
            ('POST', '/history', 'SPICE_SERVICE'),
            ('POST', '/hiv/cd4-details', 'SPICE_SERVICE'),
            ('POST', '/hiv/medical-review/create', 'SPICE_SERVICE'),
            ('POST', '/hiv/medical-review/details', 'SPICE_SERVICE'),
            ('POST', '/hiv/opportunistic-infection-details', 'SPICE_SERVICE'),
            ('POST', '/hiv/screening/create', 'SPICE_SERVICE'),
            ('POST', '/hiv/screening/detail', 'SPICE_SERVICE'),
            ('POST', '/hiv/viral-load/list', 'SPICE_SERVICE'),
            ('POST', '/hiv/viral-load/recommendation', 'SPICE_SERVICE'),
            ('POST', '/household-member-link/create', 'SPICE_SERVICE'),
            ('POST', '/household-member-link/list', 'SPICE_SERVICE'),
            ('POST', '/household-member-link/update', 'SPICE_SERVICE'),
            ('POST', '/household-member-link/update-member', 'SPICE_SERVICE'),
            ('POST', '/household/create', 'SPICE_SERVICE'),
            ('POST', '/household/create-member', 'SPICE_SERVICE'),
            ('POST', '/household/list', 'SPICE_SERVICE'),
            ('POST', '/household/member/list', 'SPICE_SERVICE'),
            ('POST', '/household/member/update-signature', 'SPICE_SERVICE'),
            ('POST', '/household/update', 'SPICE_SERVICE'),
            ('POST', '/household/update-member', 'SPICE_SERVICE'),
            ('POST', '/iccm-general/create', 'SPICE_SERVICE'),
            ('POST', '/iccm-general/details', 'SPICE_SERVICE'),
            ('POST', '/iccm-under-2months/create', 'SPICE_SERVICE'),
            ('POST', '/iccm-under-2months/details', 'SPICE_SERVICE'),
            ('POST', '/iccm-under-5years/create', 'SPICE_SERVICE'),
            ('POST', '/iccm-under-5years/details', 'SPICE_SERVICE'),
            ('POST', '/immunisation/create', 'SPICE_SERVICE'),
            ('POST', '/immunisation/detail', 'SPICE_SERVICE'),
            ('POST', '/immunisation/list', 'SPICE_SERVICE'),
            ('POST', '/immunisation/summary-create', 'SPICE_SERVICE'),
            ('POST', '/in-app-analytics/upload-file', 'SPICE_SERVICE'),
            ('POST', '/investigation/create', 'SPICE_SERVICE'),
            ('POST', '/investigation/details', 'SPICE_SERVICE'),
            ('POST', '/investigation/history-list', 'SPICE_SERVICE'),
            ('POST', '/investigation/list', 'SPICE_SERVICE'),
            ('POST', '/investigation/prediction', 'SPICE_SERVICE'),
            ('POST', '/investigation/remove', 'SPICE_SERVICE'),
            ('POST', '/investigation/result/create', 'SPICE_SERVICE'),
            ('POST', '/investigation/review', 'SPICE_SERVICE'),
            ('POST', '/labour-mother-neonate/create', 'SPICE_SERVICE'),
            ('POST', '/labour-mother-neonate/details', 'SPICE_SERVICE'),
            ('POST', '/list', 'SPICE_SERVICE'),
            ('POST', '/medical-review/patient-psychology/create', 'SPICE_SERVICE'),
            ('POST', '/medical-review/patient-psychology/list', 'SPICE_SERVICE'),
            ('POST', '/medical-review/patient-psychology/remove', 'SPICE_SERVICE'),
            ('POST', '/member-assessment-history', 'SPICE_SERVICE'),
            ('POST', '/mentalhealth/condition-create', 'SPICE_SERVICE'),
            ('POST', '/mentalhealth/condition-details', 'SPICE_SERVICE'),
            ('POST', '/mentalhealth/create', 'SPICE_SERVICE'),
            ('POST', '/mentalhealth/details', 'SPICE_SERVICE'),
            ('POST', '/ncd/create', 'SPICE_SERVICE'),
            ('POST', '/ncd/date/update', 'SPICE_SERVICE'),
            ('POST', '/ncd/details', 'SPICE_SERVICE'),
            ('POST', '/ncd/history-list', 'SPICE_SERVICE'),
            ('POST', '/ncd/history-summary', 'SPICE_SERVICE'),
            ('POST', '/ncd/summary-create', 'SPICE_SERVICE'),
            ('POST', '/offline/list', 'SPICE_SERVICE'),
            ('POST', '/patient-lifestyle-details', 'SPICE_SERVICE'),
            ('POST', '/patient-nutrition-lifestyle/create', 'SPICE_SERVICE'),
            ('POST', '/patient-nutrition-lifestyle/list', 'SPICE_SERVICE'),
            ('POST', '/patient-nutrition-lifestyle/remove', 'SPICE_SERVICE'),
            ('POST', '/patient-status', 'SPICE_SERVICE'),
            ('POST', '/patient-status/create', 'SPICE_SERVICE'),
            ('POST', '/patient-status/details', 'SPICE_SERVICE'),
            ('POST', '/patient-transfer/create', 'SPICE_SERVICE'),
            ('POST', '/patient-transfer/list', 'SPICE_SERVICE'),
            ('POST', '/patient-transfer/notification-count', 'SPICE_SERVICE'),
            ('POST', '/patient-transfer/update', 'SPICE_SERVICE'),
            ('POST', '/patient-transfer/validate', 'SPICE_SERVICE'),
            ('POST', '/patient-treatment-plan/details', 'SPICE_SERVICE'),
            ('POST', '/patient-treatment-plan/update', 'SPICE_SERVICE'),
            ('POST', '/patient-type', 'SPICE_SERVICE'),
            ('POST', '/patient-type/create', 'SPICE_SERVICE'),
            ('POST', '/patient/register', 'SPICE_SERVICE'),
            ('POST', '/patient/validate', 'SPICE_SERVICE'),
            ('POST', '/patientDetails', 'SPICE_SERVICE'),
            ('POST', '/patientvisit/create', 'SPICE_SERVICE'),
            ('POST', '/pnc-child/create', 'SPICE_SERVICE'),
            ('POST', '/pnc-history', 'SPICE_SERVICE'),
            ('POST', '/pnc/create', 'SPICE_SERVICE'),
            ('POST', '/pnc/details', 'SPICE_SERVICE'),
            ('POST', '/pregnancy-details', 'SPICE_SERVICE'),
            ('POST', '/pregnancy/create', 'SPICE_SERVICE'),
            ('POST', '/pregnancy/details', 'SPICE_SERVICE'),
            ('POST', '/pregnancy/info', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/create', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/fill-prescription/list', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/fill-prescription/update', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/history-list', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/list', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/prediction', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/prescribed-details', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/refill-prescription/history', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/regimen-list', 'SPICE_SERVICE'),
            ('POST', '/prescription-request/remove', 'SPICE_SERVICE'),
            ('POST', '/referral-tickets', 'SPICE_SERVICE'),
            ('POST', '/referral-tickets/create', 'SPICE_SERVICE'),
            ('POST', '/referred-site-update', 'SPICE_SERVICE'),
            ('POST', '/report/chw-performance', 'SPICE_SERVICE'),
            ('POST', '/rx-buddy/create', 'SPICE_SERVICE'),
            ('POST', '/rx-buddy/list', 'SPICE_SERVICE'),
            ('POST', '/rx-buddy/update-followup', 'SPICE_SERVICE'),
            ('POST', '/screening/create', 'SPICE_SERVICE'),
            ('POST', '/screening/dashboard-count', 'SPICE_SERVICE'),
            ('POST', '/search', 'SPICE_SERVICE'),
            ('POST', '/static-data/app-version', 'SPICE_SERVICE'),
            ('POST', '/static-data/form-data', 'SPICE_SERVICE'),
            ('POST', '/static-data/frequencies', 'SPICE_SERVICE'),
            ('POST', '/static-data/menu', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/family-planning', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/hiv', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/iccm-abovefive', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/iccm-under-five-years', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/iccm-under-two-months', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/mother-delivery', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/mother-neonate-anc', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/mother-neonate-pnc-baby', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/mother-neonate-pnc-mother', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/tb', 'SPICE_SERVICE'),
            ('POST', '/static-data/meta-data/users-and-facilities', 'SPICE_SERVICE'),
            ('POST', '/static-data/ncd-medical-review', 'SPICE_SERVICE'),
            ('POST', '/static-data/set-meta-data-cache', 'SPICE_SERVICE'),
            ('POST', '/static-data/user-data', 'SPICE_SERVICE'),
            ('POST', '/summary-create', 'SPICE_SERVICE'),
            ('POST', '/tb/create', 'SPICE_SERVICE'),
            ('POST', '/tb/details', 'SPICE_SERVICE'),
            ('POST', '/treatment-details', 'SPICE_SERVICE'),
            ('POST', '/update', 'SPICE_SERVICE'),
            ('POST', '/update-deceased', 'SPICE_SERVICE'),
            ('POST', '/update-patient-status', 'SPICE_SERVICE'),
            ('POST', '/vital-details', 'SPICE_SERVICE'),
            ('POST', '/weight', 'SPICE_SERVICE'),
            ('POST', '/weight/create', 'SPICE_SERVICE'),
            ('POST', '/who-clinical-stage/create', 'SPICE_SERVICE'),
            ('PUT', '/medical-review/patient-psychology/update', 'SPICE_SERVICE'),
            ('PUT', '/patient-nutrition-lifestyle/update', 'SPICE_SERVICE'),
            ('PUT', '/pregnancy-anc-risk/update', 'SPICE_SERVICE'),
            ('PUT', '/update-view-status', 'SPICE_SERVICE')
    ) AS t(method, api, service_name)
),
desired_permissions AS (
    SELECT
        method,
        api,
        service_name,
        CASE
            WHEN api ILIKE '%/notification%' THEN ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI']::varchar[]
            WHEN api ILIKE '%/offline%' OR api ILIKE '%/fhir%' OR api ILIKE '%/static-data%' OR api ILIKE '%/offline-sync%'
                THEN ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI']::varchar[]
            ELSE ARRAY['REGION_ADMIN']::varchar[]
        END AS roles
    FROM controller_api_map
),
inserted AS (
    INSERT INTO public.api_role_permission
        (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
    SELECT
        d.method,
        d.api,
        d.roles,
        d.service_name,
        'API_PERMISSION',
        1,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        true,
        false
    FROM desired_permissions d
    WHERE NOT EXISTS (
        SELECT 1
        FROM public.api_role_permission a
        WHERE a.method = d.method
          AND a.api = d.api
          AND a.service_name = d.service_name
          AND a.type = 'API_PERMISSION'
          AND a.is_deleted = false
    )
    RETURNING id
)
UPDATE public.api_role_permission a
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(a.roles, ARRAY[]::varchar[]) || d.roles) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM desired_permissions d
WHERE a.method = d.method
  AND a.api = d.api
  AND a.service_name = d.service_name
  AND a.type = 'API_PERMISSION';

-- ============================================================
-- B) Normalized wildcard routes (USER_SERVICE + SPICE_SERVICE)
-- ============================================================
WITH controller_api_map AS (
    SELECT *
    FROM (
        VALUES
            ('POST', '/user/verify-token/*', 'USER_SERVICE'),
            ('POST', '/user/update-password/*', 'USER_SERVICE'),
            ('POST', '/user/details/*', 'USER_SERVICE'),
            ('PUT',  '/user/super-admin/remove/*', 'USER_SERVICE'),
            ('POST', '/user/reset-password/*', 'USER_SERVICE'),
            ('POST', '/user/user-villages/*', 'USER_SERVICE'),
            ('GET',  '/user/*/branches', 'USER_SERVICE'),
            ('GET',  '/user/*/districts', 'USER_SERVICE'),
            ('GET',  '/user/*/upazilas', 'USER_SERVICE'),
            ('POST', '/user/peer-supervisor/*', 'USER_SERVICE'),
            ('GET',  '/user/reset-password/sms/*', 'USER_SERVICE'),
            ('POST', '/user/*', 'USER_SERVICE'),
            ('GET',  '/organization/details/*', 'USER_SERVICE'),
            ('POST', '/organization/organizations-by-form-name/*', 'USER_SERVICE'),
            ('GET',  '/devicedetails/get-by-refid/*', 'SPICE_SERVICE'),
            ('GET',  '/household/*', 'SPICE_SERVICE')
    ) AS t(method, api, service_name)
),
desired_permissions AS (
    SELECT
        method,
        api,
        service_name,
        CASE
            WHEN api ILIKE '%/notification%' THEN ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI']::varchar[]
            WHEN api ILIKE '%/offline%' OR api ILIKE '%/fhir%' OR api ILIKE '%/static-data%' OR api ILIKE '%/offline-sync%'
                THEN ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI']::varchar[]
            WHEN service_name IN ('USER_SERVICE', 'SPICE_SERVICE', 'ADMIN_SERVICE')
                THEN ARRAY['REGION_ADMIN']::varchar[]
            ELSE ARRAY['REGION_ADMIN']::varchar[]
        END AS roles
    FROM controller_api_map
),
inserted AS (
    INSERT INTO public.api_role_permission
        (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
    SELECT
        d.method,
        d.api,
        d.roles,
        d.service_name,
        'API_PERMISSION',
        1,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        true,
        false
    FROM desired_permissions d
    WHERE NOT EXISTS (
        SELECT 1
        FROM public.api_role_permission a
        WHERE a.method = d.method
          AND a.api = d.api
          AND a.service_name = d.service_name
          AND a.type = 'API_PERMISSION'
          AND a.is_deleted = false
    )
    RETURNING id
)
UPDATE public.api_role_permission a
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(a.roles, ARRAY[]::varchar[]) || d.roles) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM desired_permissions d
WHERE a.method = d.method
  AND a.api = d.api
  AND a.service_name = d.service_name
  AND a.type = 'API_PERMISSION';

-- ============================================================
-- C) Full ADMIN_SERVICE controller API map sync
-- ============================================================
WITH controller_api_map AS (
    SELECT *
    FROM (
        VALUES
            ('DELETE', '/branch/*', 'ADMIN_SERVICE'),
            ('DELETE', '/country/user-remove', 'ADMIN_SERVICE'),
            ('DELETE', '/program/remove', 'ADMIN_SERVICE'),
            ('GET', '/api-role-permissions/*', 'ADMIN_SERVICE'),
            ('GET', '/branch/list-by-user', 'ADMIN_SERVICE'),
            ('GET', '/branch/*', 'ADMIN_SERVICE'),
            ('GET', '/by-shasthya-kormi-id/*', 'ADMIN_SERVICE'),
            ('GET', '/category/list', 'ADMIN_SERVICE'),
            ('GET', '/data/sub-villages/*', 'ADMIN_SERVICE'),
            ('GET', '/designation/list/*', 'ADMIN_SERVICE'),
            ('GET', '/healthfacility-types-by-country/*', 'ADMIN_SERVICE'),
            ('GET', '/sub-village/*', 'ADMIN_SERVICE'),
            ('GET', '/unit/list/*', 'ADMIN_SERVICE'),
            ('GET', '/village/*/sub-villages-list', 'ADMIN_SERVICE'),
            ('GET', '/*/sub-villages', 'ADMIN_SERVICE'),
            ('PATCH', '/program/update', 'ADMIN_SERVICE'),
            ('POST', '/branch/create', 'ADMIN_SERVICE'),
            ('POST', '/branch/list', 'ADMIN_SERVICE'),
            ('POST', '/branch/list-by-unions', 'ADMIN_SERVICE'),
            ('POST', '/by-shasthya-kormi-id', 'ADMIN_SERVICE'),
            ('POST', '/chiefdom-list', 'ADMIN_SERVICE'),
            ('POST', '/chiefdom/all', 'ADMIN_SERVICE'),
            ('POST', '/chiefdom/create', 'ADMIN_SERVICE'),
            ('POST', '/chiefdom/details', 'ADMIN_SERVICE'),
            ('POST', '/chiefdom/list', 'ADMIN_SERVICE'),
            ('POST', '/clinical-workflow/create', 'ADMIN_SERVICE'),
            ('POST', '/clinical-workflow/get-all-workflows', 'ADMIN_SERVICE'),
            ('POST', '/clinical-workflow/get-workflows', 'ADMIN_SERVICE'),
            ('POST', '/clinical-workflow/list', 'ADMIN_SERVICE'),
            ('POST', '/community-units', 'ADMIN_SERVICE'),
            ('POST', '/country-codes', 'ADMIN_SERVICE'),
            ('POST', '/country-customization/create', 'ADMIN_SERVICE'),
            ('POST', '/country-customization/details', 'ADMIN_SERVICE'),
            ('POST', '/country-customization/static-data/get-list/*', 'ADMIN_SERVICE'),
            ('POST', '/country/create', 'ADMIN_SERVICE'),
            ('POST', '/country/details', 'ADMIN_SERVICE'),
            ('POST', '/country/healthfacility-list', 'ADMIN_SERVICE'),
            ('POST', '/country/list', 'ADMIN_SERVICE'),
            ('POST', '/country/user-add', 'ADMIN_SERVICE'),
            ('POST', '/create', 'ADMIN_SERVICE'),
            ('POST', '/cultures', 'ADMIN_SERVICE'),
            ('POST', '/data/chiefdoms/*', 'ADMIN_SERVICE'),
            ('POST', '/data/districts/*', 'ADMIN_SERVICE'),
            ('POST', '/data/villages/*', 'ADMIN_SERVICE'),
            ('POST', '/district-list', 'ADMIN_SERVICE'),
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
            ('POST', '/healthfacilities-by-district-id', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility-by-id/*', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility-types', 'ADMIN_SERVICE'),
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
            ('POST', '/healthfacility/tenants-list', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/unlinked-villages-list', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/user-activate', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/user-add', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/user-deactivate', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/user-remove', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/validate', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/verify', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/villages-list', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/villages/id', 'ADMIN_SERVICE'),
            ('POST', '/healthfacility/*', 'ADMIN_SERVICE'),
            ('POST', '/kormi-with-shebikas', 'ADMIN_SERVICE'),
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
            ('POST', '/medication/list-by-group', 'ADMIN_SERVICE'),
            ('POST', '/medication/remove', 'ADMIN_SERVICE'),
            ('POST', '/medication/search', 'ADMIN_SERVICE'),
            ('POST', '/medication/search-by-ids', 'ADMIN_SERVICE'),
            ('POST', '/medication/validate', 'ADMIN_SERVICE'),
            ('POST', '/program/create', 'ADMIN_SERVICE'),
            ('POST', '/program/details', 'ADMIN_SERVICE'),
            ('POST', '/program/get-by-healthfacility-ids', 'ADMIN_SERVICE'),
            ('POST', '/program/list', 'ADMIN_SERVICE'),
            ('POST', '/region-customization/static-data/get-list/*', 'ADMIN_SERVICE'),
            ('POST', '/region-details', 'ADMIN_SERVICE'),
            ('POST', '/region-details/download-file', 'ADMIN_SERVICE'),
            ('POST', '/region-details/upload-file', 'ADMIN_SERVICE'),
            ('POST', '/sub-villages-by-ids', 'ADMIN_SERVICE'),
            ('POST', '/sub-villages-by-village-ids', 'ADMIN_SERVICE'),
            ('POST', '/sub-villages-list', 'ADMIN_SERVICE'),
            ('POST', '/terms-and-conditions/details', 'ADMIN_SERVICE'),
            ('POST', '/unlinked-sub-villages-list', 'ADMIN_SERVICE'),
            ('POST', '/unlinked-villages-list', 'ADMIN_SERVICE'),
            ('POST', '/village', 'ADMIN_SERVICE'),
            ('POST', '/village/household-sequence', 'ADMIN_SERVICE'),
            ('POST', '/village/member-sequence', 'ADMIN_SERVICE'),
            ('POST', '/villages-by-ids', 'ADMIN_SERVICE'),
            ('POST', '/villages-list', 'ADMIN_SERVICE'),
            ('POST', '/workflow-customization/create', 'ADMIN_SERVICE'),
            ('POST', '/workflow-customization/details', 'ADMIN_SERVICE'),
            ('POST', '/workflow-customization/static-data/get-list', 'ADMIN_SERVICE'),
            ('PUT', '/activate', 'ADMIN_SERVICE'),
            ('PUT', '/branch/update', 'ADMIN_SERVICE'),
            ('PUT', '/chiefdom/update', 'ADMIN_SERVICE'),
            ('PUT', '/clinical-workflow/remove', 'ADMIN_SERVICE'),
            ('PUT', '/clinical-workflow/update', 'ADMIN_SERVICE'),
            ('PUT', '/country-customization/update', 'ADMIN_SERVICE'),
            ('PUT', '/country-customization/update-display-values', 'ADMIN_SERVICE'),
            ('PUT', '/country/update', 'ADMIN_SERVICE'),
            ('PUT', '/country/user-update', 'ADMIN_SERVICE'),
            ('PUT', '/deactivate', 'ADMIN_SERVICE'),
            ('PUT', '/district/activate', 'ADMIN_SERVICE'),
            ('PUT', '/healthfacility/update', 'ADMIN_SERVICE'),
            ('PUT', '/healthfacility/user-update', 'ADMIN_SERVICE'),
            ('PUT', '/kormi-with-shebikas', 'ADMIN_SERVICE'),
            ('PUT', '/medication/update', 'ADMIN_SERVICE'),
            ('PUT', '/remove', 'ADMIN_SERVICE'),
            ('PUT', '/update/*', 'ADMIN_SERVICE'),
            ('PUT', '/workflow-customization/remove', 'ADMIN_SERVICE'),
            ('PUT', '/workflow-customization/update', 'ADMIN_SERVICE')
    ) AS t(method, api, service_name)
),
desired_permissions AS (
    SELECT
        method,
        api,
        service_name,
        CASE
            WHEN api ILIKE '%/notification%' THEN ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI']::varchar[]
            WHEN api ILIKE '%/offline%' OR api ILIKE '%/fhir%' OR api ILIKE '%/static-data%' OR api ILIKE '%/offline-sync%'
                THEN ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI']::varchar[]
            ELSE ARRAY['REGION_ADMIN']::varchar[]
        END AS roles
    FROM controller_api_map
),
inserted AS (
    INSERT INTO public.api_role_permission
        (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
    SELECT
        d.method,
        d.api,
        d.roles,
        d.service_name,
        'API_PERMISSION',
        1,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        true,
        false
    FROM desired_permissions d
    WHERE NOT EXISTS (
        SELECT 1
        FROM public.api_role_permission a
        WHERE a.method = d.method
          AND a.api = d.api
          AND a.service_name = d.service_name
          AND a.type = 'API_PERMISSION'
          AND a.is_deleted = false
    )
    RETURNING id
)
UPDATE public.api_role_permission a
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(a.roles, ARRAY[]::varchar[]) || d.roles) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM desired_permissions d
WHERE a.method = d.method
  AND a.api = d.api
  AND a.service_name = d.service_name
  AND a.type = 'API_PERMISSION';
