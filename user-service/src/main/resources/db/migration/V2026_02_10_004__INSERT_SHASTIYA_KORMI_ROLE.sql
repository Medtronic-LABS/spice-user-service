-- Migration script to insert SHASTIYA_KORMI role
-- This role is for Shastiya Kormi (SK) users who manage Shasthya Shebika (SS) assignments

-- Insert SHASTIYA_KORMI role (if not exists)
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'SHASTIYA_KORMI', 40, 'Shastiya Kormi', 'mob', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (
    SELECT 1 FROM public."role" WHERE "name" = 'SHASTIYA_KORMI'
);

-- Ensure Bangladesh has a country_role mapping for SHASTIYA_KORMI.
WITH bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), sk AS (
    SELECT id AS role_id
    FROM public."role"
    WHERE "name" = 'SHASTIYA_KORMI'
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.country_role
    (country_id, role_id, display_name, created_by, updated_by, is_active, is_deleted)
SELECT
    bd.country_id,
    sk.role_id,
    'Shastiya Kormi',
    1,
    1,
    true,
    false
FROM bd, sk
WHERE NOT EXISTS (
    SELECT 1
    FROM public.country_role cr
    WHERE cr.country_id = bd.country_id
      AND cr.role_id = sk.role_id
      AND cr.is_deleted = false
);
