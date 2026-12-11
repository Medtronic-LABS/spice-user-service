-- UHIS-3586 follow-up: API permissions for the data-migration scripts and SimpleApp uploads.
--
-- With the MOBILE_APP_ROLES / WEB_BYPASS_ROLES bypass retired, every role needs an explicit
-- api_role_permission row for each API it calls, including the internal hops a service makes on
-- the user's behalf. An audit of the data-migration team's scripts (each call traced to the role
-- the script logs in as, plus the internal hops those requests make) found these calls covered
-- only by the bypass:
--   - SUPER_ADMIN (migration account and web admin): admin-service master-data lists, facility
--     user add/update/remove/deactivate, health facility create (and its admin-service and
--     fhir-mapper hops), user-service user validation/details/password, offline-sync monitor
--     GETs, spice-service /static-data/meta-data.
--   - CHCP / FO / PO: patient register, update and confirm-diagnosis at spice-service and at the
--     fhir-mapper/admin-service hops they make; member-details' /user/by-fhir-ids enrichment hop.
--   - NURSE: member-details and its hops, offline-sync create/member-assessment-history, the
--     medical-review hops (anc-pregnancy/create, get-patient-vitals), static-data's user-villages
--     and peer-supervisor hops.
--   - SHASTIYA_KORMI: fhir-mapper /patient/register, offline-sync get-hh-data-by-referenceIds and
--     member-assessment-history.
--   - SUPER_ADMIN on fhir-mapper /spice-link/* (admin-service SpiceFhirLookup, UHIS-2857 uploads).
--   - NURSE on spice-service /patient/member-assessment-history (offline-service's
--     /offline-sync/member-assessment-history hop).
--   - NOTIFICATION_SERVICE had no API rows at all, so every one of the 12 roles is now denied there.
--     Outbound calls carry the caller's identity (internal assertion), so: email template + create
--     for all 12 (user creation by SUPER_ADMIN/HO/DM/AM via /healthfacility/user-add, which otherwise
--     silently skips the set-password email; /user/support for the 8 mobile roles, which otherwise
--     fails); in-app create and SMS template/send for SHASTIYA_KORMI (CBS and red-risk notifications
--     from /assessment/create, /bp-log-create, /glucose-log-create; the offline-sync path runs as
--     the job user and is unaffected).
-- Internal hops that the code only makes for other roles (HE-only /data/villages-by-chiefdom-ids,
-- SK-only GET /shasthya-shebika/by-shasthya-kormi-id/*, FO/PO-only POST
-- /shasthya-shebika/by-shasthya-kormi-id, NCD-only /data/villages/*) are deliberately not granted.
--
-- 59 rows, 103 role grants. Idempotent: each row is inserted or, if it already exists, has
-- the listed roles unioned into its existing roles. No role is ever removed.

INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    -- ADMIN_SERVICE
    ('POST', '/branch/list-by-region-filters', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/branch/list-by-unions', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/chiefdom-list', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/clinical-workflow/list', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/country/list', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/district/sub-villages-list', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/district/villages-list', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/healthfacility/create', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/healthfacility/list-full', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/healthfacility/user-deactivate', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/healthfacility/user-remove', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('PUT', '/healthfacility/user-update', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/healthfacility/verify', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/healthfacility/villages-list', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/healthfacility/{tenantId:[0-9]+}', ARRAY['CHCP', 'FO', 'PO']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/lab-test-customization/get-by-unique-name', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/shasthya-shebika/kormi-with-shebikas', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/sub-villages-list', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/villages-list', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    -- USER_SERVICE
    ('POST', '/organization/create-healthfacility', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/organization/deactivate-user', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/organization/remove-user', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/by-fhir-ids', ARRAY['NURSE', 'CHCP', 'FO', 'PO']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/change-user-password', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/details/*', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/peer-supervisor/*', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/peer-supervisors', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/shasthya-kormi-by-village-ids', ARRAY['FO', 'PO']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/user-villages/*', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/validate-phonenumber', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/validate-user', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    -- SPICE_SERVICE
    ('POST', '/medical-review/confirm-diagnosis/update', ARRAY['CHCP', 'FO', 'PO']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patient/member-assessment-history', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patient/member-details', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patient/register', ARRAY['CHCP', 'FO', 'PO']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patient/update', ARRAY['CHCP', 'FO', 'PO']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/static-data/meta-data', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    -- FHIR_MAPPER_SERVICE
    ('POST', '/medical-review/anc-pregnancy/create', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/medical-review/confirm-diagnosis/update', ARRAY['CHCP', 'FO', 'PO']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/organization/create', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patient/get-patient-vitals', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patient/member-assessment-history', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patient/register', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patient/update', ARRAY['CHCP', 'FO', 'PO']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/patient/update-signature', ARRAY['CHCP', 'FO', 'PO']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/spice-link/live-organizations', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/spice-link/patients-by-base-entity-id', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    -- OFFLINE_SERVICE
    ('GET', '/offline-sync/count', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'OFFLINE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/offline-sync/create', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'OFFLINE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/offline-sync/get-hh-data-by-referenceIds', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'OFFLINE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('GET', '/offline-sync/latest-status', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'OFFLINE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/offline-sync/member-assessment-history', ARRAY['NURSE', 'SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'OFFLINE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('GET', '/offline-sync/next-status/*', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'OFFLINE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('GET', '/offline-sync/summary', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'OFFLINE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    -- NOTIFICATION_SERVICE
    ('POST', '/email/create', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER', 'NURSE', 'CHCP', 'FO', 'PO', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[], 'API_PERMISSION', 'NOTIFICATION_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('GET', '/email/email-type/*/*', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER', 'NURSE', 'CHCP', 'FO', 'PO', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[], 'API_PERMISSION', 'NOTIFICATION_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/inapp-notification/create', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'NOTIFICATION_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('GET', '/sms/get-sms-template-values/*', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'NOTIFICATION_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/sms/save-outboundsms', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'NOTIFICATION_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;
