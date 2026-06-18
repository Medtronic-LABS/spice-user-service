-- Add admin suite side menu for Head Office (HO) role.
-- Enables navigation to Region, Health Facility, and Users when logged into the ADMIN suite.
-- Aligned with Area Manager / Divisional Manager menu (V2026_06_02_002).

WITH payload AS (
    SELECT
        '[{"BY_REGION":[{"name":"REGION","order":1,"route":"/region/:regionId/:tenantId","displayName":"Region"},{"name":"HEALTH_FACILITY_BY_REGION","order":2,"route":"/region/:regionId/:tenantId/health-facility","displayName":"Health Facility"},{"name":"USERS_BY_REGION","order":3,"route":"/region/:regionId/:tenantId/user","displayName":"Users"}]}]'::jsonb AS menu_json
), roles AS (
    SELECT unnest(ARRAY['HO']) AS role_name
), bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), su AS (
    SELECT id AS superuser_id
    FROM public."user"
    WHERE lower(username) = lower('superuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), updated AS (
    UPDATE public.menu m
    SET menu = payload.menu_json,
        meta = NULL,
        meta_forms = NULL,
        app_types = ARRAY['COMMUNITY']::varchar[],
        is_active = true,
        is_deleted = false,
        updated_by = su.superuser_id,
        updated_at = CURRENT_TIMESTAMP
    FROM payload, roles, bd, su
    WHERE m.role_name = roles.role_name
      AND m.country_id = bd.country_id
    RETURNING m.role_name, m.country_id
)
INSERT INTO public.menu
    (role_name, menu, meta, meta_forms, created_by, updated_by, created_at, updated_at,
     is_active, is_deleted, country_id, app_types, json_display_values)
SELECT
    roles.role_name,
    payload.menu_json,
    NULL,
    NULL,
    su.superuser_id,
    su.superuser_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false,
    bd.country_id,
    ARRAY['COMMUNITY']::varchar[],
    NULL
FROM roles, payload, bd, su
WHERE NOT EXISTS (
    SELECT 1
    FROM public.menu m
    WHERE m.role_name = roles.role_name
      AND m.country_id = bd.country_id
      AND m.is_deleted = false
);
