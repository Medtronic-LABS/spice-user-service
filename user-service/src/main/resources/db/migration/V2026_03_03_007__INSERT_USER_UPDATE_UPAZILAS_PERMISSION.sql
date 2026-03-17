-- Migration script to insert API permission for user upazila assignment (Phase 1: Branch/AM/DM implementation)
-- Used for Area Manager only.

WITH desired_permissions AS (
    SELECT *
    FROM (
        VALUES
            ('POST', '/user/update-upazilas', ARRAY['SUPER_ADMIN']::varchar[], 'USER_SERVICE')
    ) AS t(method, api, roles, service_name)
), inserted AS (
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
