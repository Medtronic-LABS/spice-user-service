-- Ensure Bangladesh country_role mappings exist for AM/DM/PO/FO roles.

WITH actor AS (
    SELECT COALESCE(
        (SELECT id
         FROM public."user"
         WHERE lower(username) = lower('superuser@test.com')
           AND is_deleted = false
         ORDER BY id
         LIMIT 1),
        1
    ) AS actor_id
), bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), role_map AS (
    SELECT
        r.id AS role_id,
        CASE r.name
            WHEN 'AREA_MANAGER' THEN 'Area Manager'
            WHEN 'DIVISIONAL_MANAGER' THEN 'Divisional Manager'
            WHEN 'PO' THEN 'Program Organizer'
            WHEN 'FO' THEN 'Field Organizer'
            ELSE COALESCE(r.display_name, r.name)
        END AS display_name
    FROM public."role" r
    WHERE r.name IN ('AREA_MANAGER', 'DIVISIONAL_MANAGER', 'PO', 'FO')
      AND r.is_active = true
      AND r.is_deleted = false
)
INSERT INTO public.country_role
    (country_id, role_id, display_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at)
SELECT
    bd.country_id,
    role_map.role_id,
    role_map.display_name,
    true,
    false,
    actor.actor_id,
    actor.actor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM bd, role_map, actor
WHERE NOT EXISTS (
    SELECT 1
    FROM public.country_role cr
    WHERE cr.country_id = bd.country_id
      AND cr.role_id = role_map.role_id
      AND cr.is_deleted = false
);
