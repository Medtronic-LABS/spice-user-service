-- UHIS-3586 follow-up: the first migration (V2026_12_01_000) granted the 12 formerly-bypassed
-- roles explicit api_role_permission rows for the APIs they call directly. Live end-to-end testing
-- after that migration found that those same top-level APIs internally forward the caller's own
-- bearer token to further, downstream APIs on other services - hops that previously rode through
-- for free on the now-retired MOBILE_APP_ROLES/WEB_BYPASS_ROLES bypass and have no explicit grant
-- of their own. This migration grants those downstream hops, found via a full call-graph audit of
-- all 12 roles' granted entry points across every service, followed by live end-to-end testing of
-- every mobile and web role's real call sequence (static-data/user-data, call-register,
-- followup-list, static-data/menu, healthfacility/list, user/admin-users, user/tagged-districts),
-- confirmed clean against the actual running stack (2026-12-03). Each statement unions the new
-- roles into any existing row rather than overwriting its current roles.


-- user-service: entry points + hops reached from other services' handlers, forwarding the caller's own token.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/organization/add-user', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/organization/update-user', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/organization/remove-user', ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/organization/deactivate-user', ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/activate-user', ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/tenant-peer-supervisors', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/organization/update-healthfacility', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/deactivate-healthfacility-user', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/activate-healthfacility-user', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/validate-peer-supervisors', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('GET', '/organization/details', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('GET', '/organization/details/*', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/get-by-tenants', ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('PUT', '/organization/update', ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/by-ids', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/user-villages/*', ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/peer-supervisor/*', ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

-- admin-service: hops reached from user-service/spice-service/fhir-mapper handlers, forwarding the caller's own token.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/healthfacility/check-postal-code-unique', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/healthfacility/verify', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/healthfacility/create', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/village/member-sequence', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/village', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/healthfacility/tenants-list', ARRAY['CHCP', 'FO', 'PO', 'NURSE', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'NURSE', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/data/chiefdoms-by-district-ids/*', ARRAY['NURSE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['NURSE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/region-customization/static-data/get-list/*', ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/villages-by-ids', ARRAY['CHCP', 'FO', 'PO', 'HE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'HE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/program/get-by-healthfacility-ids', ARRAY['CHCP', 'FO', 'PO', 'HE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'HE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/data/districts-by-ids/*', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/data/chiefdoms-by-ids/*', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/sub-villages-by-village-ids', ARRAY['FO', 'PO', 'CHCP', 'HE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['FO', 'PO', 'CHCP', 'HE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/healthfacility/chiefdom-list-by-ids', ARRAY['HE', 'FO', 'PO', 'CHCP', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'FO', 'PO', 'CHCP', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/healthfacility/district-list-by-ids', ARRAY['TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/data/villages-by-chiefdom-ids/*', ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/healthfacility/{tenantId:[0-9]+}', ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('GET', '/shasthya-shebika/by-shasthya-kormi-id/*', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/shasthya-shebika/by-shasthya-kormi-id', ARRAY['PO', 'FO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['PO', 'FO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

-- fhir-mapper: hops reached from admin-service/spice-service handlers, forwarding the caller's own token.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/organization/update', ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'HO', 'DIVISIONAL_MANAGER', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/organization/create', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/member/id', ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/pregnancy/info-by-member', ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/screening/fo-dashboard-count', ARRAY['FO'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['FO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/screening/po-dashboard-count', ARRAY['PO'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['PO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('GET', '/member-transfer/member-list', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

-- spice-service: hops reached from offline-service handlers, forwarding the caller's own token.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/member-assessment-history', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/offline/list', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/follow-up/criteria', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/list/v2', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/member/list/v2', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/follow-up/list/v2', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

-- cql-service: hop reached from offline-service's fetch-synced-data, forwarding the caller's own token.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/cql/anc-result/list', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'CQL_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;
