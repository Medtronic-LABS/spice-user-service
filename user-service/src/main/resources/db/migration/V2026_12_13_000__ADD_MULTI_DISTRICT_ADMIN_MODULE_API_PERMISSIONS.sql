-- UHIS-3796 (epic UHIS-3578): per-module api_role_permission rows for the MULTI_DISTRICT_ADMIN role ("DSO" in
-- Bangladesh). V2026_12_11_003 granted the base set (login, portal, geo filters); this adds the screens in the DSO
-- side menu: Region, Branch, Lab/Imaging, Medication, Health Facility and Users.
--
-- The set is HO's current rows, except:
--   * no GET or DELETE /user/device-mapping/* (Device Whitelisting stays closed);
--   * no PUT /chiefdom/update (location master data stays with Super Admin);
--   * plus Branch list/view/create/update (no DELETE /branch/*), and read-only Medication and Lab Test rows;
--   * plus two internal hops HO does not hold either (V2026_12_16_007 adds them to HO): FHIR POST /user/create
--     (/healthfacility/user-add -> /organization/add-user) and POST /healthfacility-by-id/*
--     (/healthfacility/deactivate -> /user/deactivate-healthfacility-user). Without them both flows return 401.
-- Medication and Lab Test writes, Failed Sync, Sync Health and /user/device-whitelist are not granted. A user who is
-- both MULTI_DISTRICT_ADMIN and REPORT_ADMIN gets none of them either: REPORT_ADMIN holds none of those rows.
--
-- The rows only open the endpoints. Limiting the data to the user's districts is each service's job (GeoScope), not
-- these rows'.
-- An endpoint with no matching row is denied by AuthenticationFilter, so inserting a row that grants only this role
-- does not change any other role's access.
--
-- 99 rows. Additive and idempotent: each row is inserted or, if it already exists, has MULTI_DISTRICT_ADMIN unioned
-- into its roles. A soft-deleted row is revived with this role only. No live grant is ever removed.
-- Flush the Redis API-permission cache ("api_permission") after deploy.

WITH desired_permissions (method, api, service_name) AS (
    VALUES
    -- Branch: list, view, create, update. No delete.
    ('POST',  '/branch/create',                               'ADMIN_SERVICE'),
    ('POST',  '/branch/list',                                 'ADMIN_SERVICE'),
    ('POST',  '/branch/list-by-region-filters',               'ADMIN_SERVICE'),
    ('GET',   '/branch/list-by-user',                         'ADMIN_SERVICE'),
    ('PUT',   '/branch/update',                               'ADMIN_SERVICE'),
    ('GET',   '/branch/{id}',                                 'ADMIN_SERVICE'),
    -- Medication: view only (no create, update, remove).
    ('GET',   '/category/list',                               'ADMIN_SERVICE'),
    ('POST',  '/medication/classification-list',              'ADMIN_SERVICE'),
    ('POST',  '/medication/details',                          'ADMIN_SERVICE'),
    ('POST',  '/medication/dosageform-list',                  'ADMIN_SERVICE'),
    ('POST',  '/medication/group-list',                       'ADMIN_SERVICE'),
    ('POST',  '/medication/list',                             'ADMIN_SERVICE'),
    -- Lab Test: view only (no create, update, delete).
    ('POST',  '/lab-test-customization/get-by-unique-name',   'ADMIN_SERVICE'),
    ('POST',  '/lab-test-customization/list',                 'ADMIN_SERVICE'),
    ('GET',   '/unit/list/*',                                 'ADMIN_SERVICE'),
    -- Region, location look-ups and Health Facility (same as HO, without PUT /chiefdom/update).
    ('POST',  '/chiefdom-list',                               'ADMIN_SERVICE'),
    ('POST',  '/chiefdom/all',                                'ADMIN_SERVICE'),
    ('POST',  '/chiefdom/details',                            'ADMIN_SERVICE'),
    ('POST',  '/clinical-workflow/list',                      'ADMIN_SERVICE'),
    ('POST',  '/community-units',                             'ADMIN_SERVICE'),
    ('POST',  '/country-codes',                               'ADMIN_SERVICE'),
    ('POST',  '/country/details',                             'ADMIN_SERVICE'),
    ('POST',  '/cultures',                                    'ADMIN_SERVICE'),
    ('GET',   '/designation/list/*',                          'ADMIN_SERVICE'),
    ('POST',  '/district-list',                               'ADMIN_SERVICE'),
    ('POST',  '/district/deactivate-list',                    'ADMIN_SERVICE'),
    ('POST',  '/district/details',                            'ADMIN_SERVICE'),
    ('POST',  '/district/district-list',                      'ADMIN_SERVICE'),
    ('POST',  '/healthfacility-by-id/*',                      'ADMIN_SERVICE'),
    ('GET',   '/healthfacility-types-by-country/*',           'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/activate',                     'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/check-postal-code-unique',     'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/create',                       'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/deactivate',                   'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/details',                      'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/list',                         'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/list-cities',                  'ADMIN_SERVICE'),
    ('PUT',   '/healthfacility/update',                       'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/user-activate',                'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/user-add',                     'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/user-deactivate',              'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/user-remove',                  'ADMIN_SERVICE'),
    ('PUT',   '/healthfacility/user-update',                  'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/validate',                     'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/verify',                       'ADMIN_SERVICE'),
    ('POST',  '/healthfacility/villages-list',                'ADMIN_SERVICE'),
    ('POST',  '/program-organizers/by-village-ids',           'ADMIN_SERVICE'),
    ('POST',  '/region-details',                              'ADMIN_SERVICE'),
    ('POST',  '/region-details/download-file',                'ADMIN_SERVICE'),
    ('POST',  '/region-details/upload-file',                  'ADMIN_SERVICE'),
    ('POST',  '/shasthya-kormi/link-status',                  'ADMIN_SERVICE'),
    ('POST',  '/shasthya-shebika/by-shasthya-kormi-id',       'ADMIN_SERVICE'),
    ('POST',  '/sub-villages-list',                           'ADMIN_SERVICE'),
    ('POST',  '/terms-and-conditions/details',                'ADMIN_SERVICE'),
    ('POST',  '/villages-list',                               'ADMIN_SERVICE'),
    -- Users and health facility writes in user-service (same as HO, without /user/device-mapping/*).
    ('POST',  '/organization/add-user',                       'USER_SERVICE'),
    ('GET',   '/organization/check-facility-name-unique',     'USER_SERVICE'),
    ('GET',   '/organization/check-postal-code-unique',       'USER_SERVICE'),
    ('POST',  '/organization/create-healthfacility',          'USER_SERVICE'),
    ('POST',  '/organization/deactivate-user',                'USER_SERVICE'),
    ('GET',   '/organization/details',                        'USER_SERVICE'),
    ('GET',   '/organization/details/*',                      'USER_SERVICE'),
    ('POST',  '/organization/remove-user',                    'USER_SERVICE'),
    ('PUT',   '/organization/update',                         'USER_SERVICE'),
    ('POST',  '/organization/update-healthfacility',          'USER_SERVICE'),
    ('POST',  '/organization/update-user',                    'USER_SERVICE'),
    ('POST',  '/user/activate-healthfacility-user',           'USER_SERVICE'),
    ('POST',  '/user/activate-user',                          'USER_SERVICE'),
    ('POST',  '/user/admin-users',                            'USER_SERVICE'),
    ('POST',  '/user/change-password',                        'USER_SERVICE'),
    ('POST',  '/user/change-user-password',                   'USER_SERVICE'),
    ('POST',  '/user/deactivate-healthfacility-user',         'USER_SERVICE'),
    ('POST',  '/user/details/*',                              'USER_SERVICE'),
    ('POST',  '/user/get-by-tenants',                         'USER_SERVICE'),
    ('POST',  '/user/locked-users',                           'USER_SERVICE'),
    ('POST',  '/user/peer-supervisors',                       'USER_SERVICE'),
    ('POST',  '/user/peer-supervisors/chw-list',              'USER_SERVICE'),
    ('POST',  '/user/program-organizers-by-village-ids',      'USER_SERVICE'),
    ('POST',  '/user/reassign-chw',                           'USER_SERVICE'),
    ('POST',  '/user/shasthya-kormi/link-status',             'USER_SERVICE'),
    ('POST',  '/user/tenant-peer-supervisors',                'USER_SERVICE'),
    ('POST',  '/user/terms-and-conditions/update',            'USER_SERVICE'),
    ('POST',  '/user/unlock',                                 'USER_SERVICE'),
    ('POST',  '/user/update',                                 'USER_SERVICE'),
    ('POST',  '/user/validate-peer-supervisors',              'USER_SERVICE'),
    ('POST',  '/user/validate-phonenumber',                   'USER_SERVICE'),
    ('POST',  '/user/validate-user',                          'USER_SERVICE'),
    -- Internal calls made with the user's token, and shared portal endpoints (same as HO).
    ('POST',  '/logout',                                      'AUTH_SERVICE'),
    ('POST',  '/organization/create',                         'FHIR_MAPPER_SERVICE'),
    ('POST',  '/organization/update',                         'FHIR_MAPPER_SERVICE'),
    ('POST',  '/user/create',                                 'FHIR_MAPPER_SERVICE'),
    ('POST',  '/user/delete',                                 'FHIR_MAPPER_SERVICE'),
    ('POST',  '/user/update',                                 'FHIR_MAPPER_SERVICE'),
    ('POST',  '/users/delete',                                'FHIR_MAPPER_SERVICE'),
    ('POST',  '/email/create',                                'NOTIFICATION_SERVICE'),
    ('GET',   '/email/email-type/*/*',                        'NOTIFICATION_SERVICE'),
    ('GET',   '/meta/get-ss-prefix',                          'SPICE_SERVICE'),
    ('POST',  '/static-data/menu',                            'SPICE_SERVICE'),
    ('GET',   '/timezone',                                    'SPICE_SERVICE')
)
INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT d.method, d.api, ARRAY['MULTI_DISTRICT_ADMIN']::varchar[], 'API_PERMISSION', d.service_name,
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM desired_permissions d
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    -- A soft-deleted row is revived with this role only, so no other role's old grant comes back with it.
    roles = CASE
        WHEN public.api_role_permission.is_deleted THEN EXCLUDED.roles
        ELSE (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
                                                  || EXCLUDED.roles)))
    END,
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP;
