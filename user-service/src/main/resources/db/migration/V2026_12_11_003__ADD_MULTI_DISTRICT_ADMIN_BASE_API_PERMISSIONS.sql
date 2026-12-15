-- UHIS-3794 (epic UHIS-3578): base api_role_permission rows for the MULTI_DISTRICT_ADMIN role.
--
-- This role is not in Constants.WEB_BYPASS_ROLES: Medication and Lab Test have to stay view-only, and Device
-- Whitelisting / Failed Sync have to stay closed, so every endpoint it may call is granted explicitly. Its
-- geo_scope_level (DISTRICT) is shared with HO and DM; what it may call is decided here, not by the scope.
--
-- This migration grants only the base set needed to log in, load the web portal and resolve the geo filters -
-- the same endpoints the report roles got in V2026_06_30_001. The per-module rows (Region, Branch, Health
-- Facility, Users, read-only Medication and Lab Test) belong to UHIS-3796.
--
-- Additive and idempotent: appends the role to an existing row's roles array, or inserts the row when missing.

WITH desired_permissions AS (
    SELECT *
    FROM (
        VALUES
            ('POST', '/user/profile',           'USER_SERVICE'),
            ('POST', '/user/roles-list',        'USER_SERVICE'),
            ('POST', '/user/tagged-users',      'USER_SERVICE'),
            ('GET',  '/user/tagged-branches',   'USER_SERVICE'),
            ('GET',  '/user/tagged-chiefdoms',  'USER_SERVICE'),
            ('GET',  '/user/tagged-districts',  'USER_SERVICE'),
            ('POST', '/country/list',           'ADMIN_SERVICE'),
            ('POST', '/division/division-list', 'ADMIN_SERVICE')
    ) AS t(method, api, service_name)
)
UPDATE public.api_role_permission a
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(a.roles, ARRAY[]::VARCHAR[]) || ARRAY['MULTI_DISTRICT_ADMIN']::VARCHAR[]) AS role_name
        ORDER BY role_name
    ),
    is_active = TRUE,
    is_deleted = FALSE,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM desired_permissions d
WHERE a.method = d.method
  AND a.api = d.api
  AND a.service_name = d.service_name
  AND a.type = 'API_PERMISSION';

WITH desired_permissions AS (
    SELECT *
    FROM (
        VALUES
            ('POST', '/user/profile',           'USER_SERVICE'),
            ('POST', '/user/roles-list',        'USER_SERVICE'),
            ('POST', '/user/tagged-users',      'USER_SERVICE'),
            ('GET',  '/user/tagged-branches',   'USER_SERVICE'),
            ('GET',  '/user/tagged-chiefdoms',  'USER_SERVICE'),
            ('GET',  '/user/tagged-districts',  'USER_SERVICE'),
            ('POST', '/country/list',           'ADMIN_SERVICE'),
            ('POST', '/division/division-list', 'ADMIN_SERVICE')
    ) AS t(method, api, service_name)
)
INSERT INTO public.api_role_permission (
    method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at
)
SELECT
    d.method,
    d.api,
    ARRAY['MULTI_DISTRICT_ADMIN']::VARCHAR[],
    'API_PERMISSION',
    d.service_name,
    TRUE,
    FALSE,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM desired_permissions d
WHERE NOT EXISTS (
    SELECT 1
    FROM public.api_role_permission a
    WHERE a.method = d.method
      AND a.api = d.api
      AND a.service_name = d.service_name
      AND a.type = 'API_PERMISSION'
      AND a.is_deleted = FALSE
);
