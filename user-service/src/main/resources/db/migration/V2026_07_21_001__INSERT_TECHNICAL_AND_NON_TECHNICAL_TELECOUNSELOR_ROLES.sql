-- Insert Technical Telecounselor and Non-Technical Telecounselor roles (mobile SPICE community roles).

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'TECHNICAL_TELECOUNSELOR', 40, 'Technical Telecounselor', 'mob', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (
    SELECT 1 FROM public."role" WHERE "name" = 'TECHNICAL_TELECOUNSELOR'
);

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'NON_TECHNICAL_TELECOUNSELOR', 40, 'Non-Technical Telecounselor', 'mob', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (
    SELECT 1 FROM public."role" WHERE "name" = 'NON_TECHNICAL_TELECOUNSELOR'
);

-- Ensure Bangladesh has country_role mappings for Technical and Non-Technical Telecounselor (required for /user/roles-list).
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
    WHERE "name" IN ('TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR')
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
