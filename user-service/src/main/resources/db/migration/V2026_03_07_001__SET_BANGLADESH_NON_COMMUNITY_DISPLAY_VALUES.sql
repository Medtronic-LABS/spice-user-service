-- Ensure Bangladesh carries non-community display value keys used by region template headers.
-- This keeps template headers aligned with Bangladesh hierarchy labels instead of generic County/Sub County.

WITH actor AS (
    SELECT COALESCE(
        (
            SELECT id
            FROM public."user"
            WHERE lower(username) = lower('superuser@test.com')
              AND is_deleted = false
            ORDER BY id
            LIMIT 1
        ),
        1
    ) AS actor_id
)
UPDATE public.country c
SET display_values = COALESCE(c.display_values, '{}'::jsonb)
                    || jsonb_build_object(
                        'county', jsonb_build_object('p', 'Districts', 's', 'District'),
                        'subCounty', jsonb_build_object('p', 'Upazilas', 's', 'Upazila')
                    ),
    updated_by = actor.actor_id,
    updated_at = CURRENT_TIMESTAMP
FROM actor
WHERE lower(c.name) = lower('Bangladesh')
  AND c.is_deleted = false;
