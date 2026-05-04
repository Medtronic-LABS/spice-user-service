-- Add GET '/' API permission for OFFLINE_SERVICE, aligned with existing POST '/' roles.
WITH desired_permission AS (
    SELECT
        'GET'::varchar AS method,
        '/'::varchar AS api,
        ARRAY[
            'CHW',
            'HEALTH_FACILITY_ADMIN',
            'SUPER_ADMIN',
            'PROVIDER',
            'CHA',
            'SECHN',
            'MCHA',
            'PEER_SUPERVISOR',
            'MID_WIFE',
            'LAB_ASSISTANT',
            'SRN',
            'SHASTIYA_KORMI',
            'REGION_ADMIN'
        ]::varchar[] AS roles,
        'OFFLINE_SERVICE'::varchar AS service_name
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
    FROM desired_permission d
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
SET roles = d.roles,
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM desired_permission d
WHERE a.method = d.method
  AND a.api = d.api
  AND a.service_name = d.service_name
  AND a.type = 'API_PERMISSION';
