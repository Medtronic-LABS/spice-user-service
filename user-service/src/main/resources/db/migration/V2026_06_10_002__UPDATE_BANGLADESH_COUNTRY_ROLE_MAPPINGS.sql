-- Remove obsolete Bangladesh country_role mappings and add Nurse / Report Admin mappings.

-- Remove: (10, District Admin), (11, Upazilla Admin), (19, Health Facility Admin), (34, Community Health Worker)
DELETE FROM public.country_role cr
USING (
    VALUES
        (10::bigint, 'District Admin'::varchar),
        (11::bigint, 'Upazilla Admin'::varchar),
        (19::bigint, 'Health Facility Admin'::varchar),
        (34::bigint, 'Community Health Worker'::varchar)
) AS obsolete(role_id, display_name)
WHERE cr.role_id = obsolete.role_id
  AND cr.display_name = obsolete.display_name;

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
    SELECT *
    FROM (
        VALUES
            (26::bigint, 'Nurse'::varchar),
            (18::bigint, 'Report Admin'::varchar)
    ) AS v(role_id, display_name)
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
