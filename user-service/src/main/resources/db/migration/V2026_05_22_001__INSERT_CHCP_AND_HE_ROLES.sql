-- Migration script to insert CHCP and HE roles
-- CHCP: Community Health Care Provider (mobile SPICE community role)
-- HE: Health Educator (mobile SPICE community role)

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'CHCP', 40, 'CHCP', 'mob', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (
    SELECT 1 FROM public."role" WHERE "name" = 'CHCP'
);

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'HE', 40, 'Health Educator', 'mob', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (
    SELECT 1 FROM public."role" WHERE "name" = 'HE'
);

-- Ensure Bangladesh has country_role mappings for CHCP and HE.
WITH bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), role_map AS (
    SELECT id AS role_id, display_name
    FROM public."role"
    WHERE "name" IN ('CHCP', 'HE')
      AND is_deleted = false
)
INSERT INTO public.country_role
    (country_id, role_id, display_name, created_by, updated_by, is_active, is_deleted)
SELECT
    bd.country_id,
    role_map.role_id,
    role_map.display_name,
    1,
    1,
    true,
    false
FROM bd, role_map
WHERE NOT EXISTS (
    SELECT 1
    FROM public.country_role cr
    WHERE cr.country_id = bd.country_id
      AND cr.role_id = role_map.role_id
      AND cr.is_deleted = false
);
