-- CFR_SERVICE API permissions (moved from cfr-service Flyway; single source of truth in platform DB).
-- Idempotent: safe to re-run.
-- OPEN_URI GET /health-check for CFR_SERVICE: see V2026_04_05_001__ADD_HEALTH_CHECK_OPEN_URI.sql

-- Root slash permissions (merge roles with any existing row)
WITH desired_permissions AS (
    SELECT *
    FROM (
        VALUES
            ('POST', '/', ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[], 'CFR_SERVICE'),
            ('GET',  '/', ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[], 'CFR_SERVICE')
    ) AS t(method, api, roles, service_name)
),
inserted AS (
    INSERT INTO public.api_role_permission (
        method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at
    )
    SELECT
        d.method,
        d.api,
        d.roles,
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
    )
    RETURNING id
)
UPDATE public.api_role_permission a
SET roles = (
        SELECT ARRAY(
            SELECT DISTINCT role_name
            FROM unnest(COALESCE(a.roles, ARRAY[]::VARCHAR[]) || d.roles) AS role_name
            ORDER BY role_name
        )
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

-- CFR report + analytics APIs (including SS and SK report)
WITH cfr_api_permissions AS (
    SELECT *
    FROM (
        VALUES
            ('POST', '/reports/ss-report/view',   ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reports/ss-report/export', ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reports/sk-report/view',   ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reports/sk-report/export', ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/report/list',              ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/report/hf-report',         ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/region/list',              ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/health-facility/list',     ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/user/supervisors-chw-list',ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/user/phu-chw-list',        ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/screened-patient-list',      ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/screened-patients-download', ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/enrolled-patient-list',       ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/enrolled-patients-download', ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/assessed-patient-list',      ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/assessed-patients-download', ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/daily-register',             ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/permanent-register',         ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/MOH',                        ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/MOH-connect',                ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/list',                       ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/prescription-report-list',   ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/prescription-list',          ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/user-performance-report',    ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/user-performance-download',  ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[]),
            ('POST', '/reporting-analytics/patient-status-report',      ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN','REPORT_SUPER_ADMIN','HF4_REPORT_USER','PEER_SUPERVISOR']::VARCHAR[])
    ) AS t(method, api, roles)
),
inserted AS (
    INSERT INTO public.api_role_permission (
        method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at
    )
    SELECT
        c.method,
        c.api,
        c.roles,
        'API_PERMISSION',
        'CFR_SERVICE',
        TRUE,
        FALSE,
        1,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    FROM cfr_api_permissions c
    WHERE NOT EXISTS (
        SELECT 1
        FROM public.api_role_permission a
        WHERE a.method = c.method
          AND a.api = c.api
          AND a.service_name = 'CFR_SERVICE'
          AND a.type = 'API_PERMISSION'
          AND a.is_deleted = FALSE
    )
    RETURNING id
)
UPDATE public.api_role_permission a
SET roles = (
        SELECT ARRAY(
            SELECT DISTINCT role_name
            FROM unnest(COALESCE(a.roles, ARRAY[]::VARCHAR[]) || c.roles) AS role_name
            ORDER BY role_name
        )
    ),
    is_active = TRUE,
    is_deleted = FALSE,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM cfr_api_permissions c
WHERE a.method = c.method
  AND a.api = c.api
  AND a.service_name = 'CFR_SERVICE'
  AND a.type = 'API_PERMISSION';
