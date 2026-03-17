-- Migration script to insert country_role entry for Bangladesh and CHW role
-- Display name: Community Health Worker

WITH bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), chw AS (
    SELECT id AS role_id
    FROM public."role"
    WHERE name = 'CHW'
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.country_role
(country_id, role_id, display_name, created_by, updated_by, is_active, is_deleted)
SELECT 
    bd.country_id,
    chw.role_id,
    'Community Health Worker',
    1,
    1,
    true,
    false
FROM bd, chw
WHERE NOT EXISTS (
    SELECT 1 FROM public.country_role 
    WHERE country_id = bd.country_id
    AND role_id = chw.role_id
);
