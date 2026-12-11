-- UHIS-3586: grant explicit api_role_permission rows to the 12 roles currently exempted
-- by AuthenticationFilter.hasBypassAccess (MOBILE_APP_ROLES / WEB_BYPASS_ROLES), ahead of
-- retiring that bypass. Source: UHIS-3562 inventory pass2/missing_rows_by_role_v3.csv
-- (local-dev DB + static code scan, reviewer-decided). Each statement unions the new
-- roles into any existing row rather than overwriting its current roles.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('DELETE', '/user/device-mapping/*', ARRAY['HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('GET', '/category/list', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('GET', '/designation/list/*', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('GET', '/healthfacility-types-by-country/*', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('GET', '/call-register', ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('GET', '/meta/get-ss-prefix', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('GET', '/timezone', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('GET', '/organization/check-facility-name-unique', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('GET', '/organization/check-postal-code-unique', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('GET', '/user/device-mapping/*', ARRAY['HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('GET', '/user/tagged-chiefdoms', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('GET', '/user/tagged-districts', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/branch/list-by-region-filters', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/chiefdom-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/chiefdom/all', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/chiefdom/details', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/clinical-workflow/list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/community-units', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/country-codes', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/country/details', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/country/list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/cultures', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/district-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/district/deactivate-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/district/details', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/district/district-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/division/division-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/activate', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/deactivate', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/details', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/list-cities', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/user-activate', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/user-add', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/user-deactivate', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/user-remove', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/validate', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/healthfacility/villages-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/lab-test-customization/create', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/lab-test-customization/delete', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/lab-test-customization/list', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/lab-test-customization/update', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/lab-test-customization/validate', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medication/classification-list', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medication/create', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medication/dosageform-list', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medication/group-list', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medication/list', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medication/remove', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medication/search', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/medication/validate', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/program-organizers/by-village-ids', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/region-details', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/region-details/download-file', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/region-details/upload-file', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/shasthya-shebika/by-shasthya-kormi-id', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/sub-villages-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/terms-and-conditions/details', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/villages-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('POST', '/logout', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'AUTH_SERVICE', 1, 1,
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
('POST', '/offline-sync/create', ARRAY['CHCP', 'FO', 'PO'], 'API_PERMISSION', 'OFFLINE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/offline-sync/follow-ups', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'OFFLINE_SERVICE', 1, 1,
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
('POST', '/offline-sync/households', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'OFFLINE_SERVICE', 1, 1,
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
('POST', '/offline-sync/member-assessment-history', ARRAY['CHCP', 'FO', 'PO'], 'API_PERMISSION', 'OFFLINE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/offline-sync/members', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'OFFLINE_SERVICE', 1, 1,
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
('POST', '/offline-sync/status', ARRAY['CHCP', 'FO', 'PO'], 'API_PERMISSION', 'OFFLINE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/bplog/list', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/call-register', ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/devicedetails', ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'PO', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'PO', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/glucoselog/list', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/in-app-analytics/upload-file', ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'PO', 'SHASTIYA_KORMI', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'PO', 'SHASTIYA_KORMI', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/investigation/create', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/investigation/history-list', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/investigation/list', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/investigation/remove', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/medical-review/confirm-diagnosis/update', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/medical-review/create', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/patient/followup-list', ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/get-by-id', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/patient/list', ARRAY['CHCP'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/member-details', ARRAY['CHCP', 'FO', 'PO'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/patientDetails', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/patient/search', ARRAY['CHCP', 'FO', 'PO'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/update', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/patientvisit/create', ARRAY['CHCP', 'NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/fill-prescription/list', ARRAY['CHCP', 'NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/fill-prescription/update', ARRAY['CHCP', 'NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/list', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/prescription-request/prescribed-details', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/prescription-request/refill-prescription/history', ARRAY['CHCP', 'NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/screening/dashboard-count', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/static-data/app-version', ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'PO', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'PO', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/static-data/form-data', ARRAY['CHCP', 'FO', 'PO'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/static-data/menu', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
('POST', '/static-data/meta-data', ARRAY['CHCP', 'FO', 'PO'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/static-data/user-data', ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'PO', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'PO', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/tele-support/patient-record', ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/organization/create-healthfacility', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/admin-users', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/change-password', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/change-user-password', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/details/*', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/locked-users', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/peer-supervisors', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/peer-supervisors/chw-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/profile', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/reassign-chw', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/roles-list', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/support', ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'PO', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'PO', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/terms-and-conditions/update', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/unlock', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/update', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/update-culture', ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'PO', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'PO', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/validate-phonenumber', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('POST', '/user/validate-user', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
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
('PUT', '/chiefdom/update', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('PUT', '/healthfacility/update', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO', 'SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('PUT', '/healthfacility/user-update', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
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
('PUT', '/medication/update', ARRAY['SUPER_ADMIN'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('PUT', '/call-register', ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('PUT', '/medical-review/update-prescribed-facility', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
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
