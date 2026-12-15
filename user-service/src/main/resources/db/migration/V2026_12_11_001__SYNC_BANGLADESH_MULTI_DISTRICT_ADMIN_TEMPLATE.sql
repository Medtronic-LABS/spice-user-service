-- UHIS-3794 (epic UHIS-3578): map MULTI_DISTRICT_ADMIN to Bangladesh, displayed as "DSO".
--
-- The country_role row is what makes the role appear in /user/roles-list, and it is the only place the
-- country-specific name "DSO" is stored. Bangladesh is identified by region_code 'BD', not by name.
-- On a database without Bangladesh (for example a fresh test database) this inserts nothing.
-- Idempotent.

WITH bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE region_code = 'BD'
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), role_map AS (
    SELECT id AS role_id
    FROM public."role"
    WHERE "name" = 'MULTI_DISTRICT_ADMIN'
      AND is_deleted = false
)
INSERT INTO public.country_role
    (country_id, role_id, display_name, created_by, updated_by, is_active, is_deleted)
SELECT bd.country_id, role_map.role_id, 'DSO', 1, 1, true, false
FROM bd, role_map
WHERE NOT EXISTS (
    SELECT 1
    FROM public.country_role cr
    WHERE cr.country_id = bd.country_id
      AND cr.role_id = role_map.role_id
      AND cr.is_deleted = false
);
