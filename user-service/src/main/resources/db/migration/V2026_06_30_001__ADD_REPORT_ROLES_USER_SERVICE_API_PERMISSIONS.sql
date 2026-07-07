-- Grant report-suite roles access to USER_SERVICE and ADMIN_SERVICE endpoints used by reporting_web.
-- Fixes 401 when REPORT_ADMIN (and related roles) load the Reports app (e.g. POST /user/profile).

-- ============================================================
-- A) Merge report roles into existing API_PERMISSION rows
-- ============================================================
WITH report_roles AS (
    SELECT ARRAY[
        'REPORT_ADMIN',
        'FACILITY_REPORT_ADMIN',
        'REPORT_SUPER_ADMIN',
        'HF4_REPORT_USER',
        'PEER_SUPERVISOR'
    ]::VARCHAR[] AS roles
),
desired_permissions AS (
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
SET roles = (
        SELECT ARRAY(
            SELECT DISTINCT role_name
            FROM unnest(COALESCE(a.roles, ARRAY[]::VARCHAR[]) || r.roles) AS role_name
            ORDER BY role_name
        )
    ),
    is_active = TRUE,
    is_deleted = FALSE,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM desired_permissions d
CROSS JOIN report_roles r
WHERE a.method = d.method
  AND a.api = d.api
  AND a.service_name = d.service_name
  AND a.type = 'API_PERMISSION';

-- ============================================================
-- B) Insert report geo-filter endpoints when missing (no prior row)
-- ============================================================
WITH report_roles AS (
    SELECT ARRAY[
        'REPORT_ADMIN',
        'FACILITY_REPORT_ADMIN',
        'REPORT_SUPER_ADMIN',
        'HF4_REPORT_USER',
        'PEER_SUPERVISOR',
        'REGION_ADMIN',
        'SUPER_ADMIN',
        'DISTRICT_ADMIN',
        'CHIEFDOM_ADMIN',
        'HEALTH_FACILITY_ADMIN'
    ]::VARCHAR[] AS roles
),
missing_permissions AS (
    SELECT *
    FROM (
        VALUES
            ('POST', '/user/tagged-users',      'USER_SERVICE'),
            ('GET',  '/user/tagged-branches',   'USER_SERVICE'),
            ('GET',  '/user/tagged-chiefdoms',  'USER_SERVICE'),
            ('GET',  '/user/tagged-districts',  'USER_SERVICE'),
            ('POST', '/division/division-list', 'ADMIN_SERVICE')
    ) AS t(method, api, service_name)
)
INSERT INTO public.api_role_permission (
    method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at
)
SELECT
    m.method,
    m.api,
    r.roles,
    'API_PERMISSION',
    m.service_name,
    TRUE,
    FALSE,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM missing_permissions m
CROSS JOIN report_roles r
WHERE NOT EXISTS (
    SELECT 1
    FROM public.api_role_permission a
    WHERE a.method = m.method
      AND a.api = m.api
      AND a.service_name = m.service_name
      AND a.type = 'API_PERMISSION'
      AND a.is_deleted = FALSE
);
