-- Seed Bangladesh designations for SPICE roles used in add-user flows.
-- This is idempotent and only inserts missing country-role designation mappings.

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
), role_seed AS (
    SELECT
        r.id AS role_id,
        COALESCE(
            NULLIF(BTRIM(r.display_name), ''),
            INITCAP(REPLACE(LOWER(r.name), '_', ' '))
        ) AS designation_name
    FROM public."role" r
    WHERE r.group_name = 'SPICE'
      AND r.is_active = true
      AND r.is_deleted = false
      AND r.name NOT IN ('SUPER_USER', 'JOB_USER')
)
INSERT INTO public.designation
    (name, country_id, role_id, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT
    role_seed.designation_name,
    bd.country_id,
    role_seed.role_id,
    actor.actor_id,
    actor.actor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false
FROM role_seed
CROSS JOIN bd
CROSS JOIN actor
WHERE NOT EXISTS (
    SELECT 1
    FROM public.designation d
    WHERE d.country_id = bd.country_id
      AND d.role_id = role_seed.role_id
      AND d.is_deleted = false
);
