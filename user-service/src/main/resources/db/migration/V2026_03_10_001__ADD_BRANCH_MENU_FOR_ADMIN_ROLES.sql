-- Add BRANCH menu option (order 2) for SUPER_USER, REGION_ADMIN, SUPER_ADMIN.
-- Inserts the new item and shifts existing menu items with order >= 2 by one.
-- Idempotent: skips rows that already contain a BRANCH menu entry.

UPDATE public.menu m
SET
  menu = (
    SELECT jsonb_build_array(
      (m.menu->0)
        || jsonb_build_object(
            'BY_REGION', (
              SELECT jsonb_agg(gen ORDER BY sort_ord)
              FROM (
                SELECT e AS gen, (e->>'order')::int AS sort_ord
                FROM jsonb_array_elements(m.menu->0->'BY_REGION') AS e
                WHERE (e->>'order')::int < 2
                UNION ALL
                SELECT '{"name":"BRANCH","order":2,"route":"/region/:regionId/:tenantId/branch","displayName":"Branch"}'::jsonb, 2
                UNION ALL
                SELECT e || jsonb_build_object('order', (e->>'order')::int + 1), (e->>'order')::int + 1
                FROM jsonb_array_elements(m.menu->0->'BY_REGION') AS e
                WHERE (e->>'order')::int >= 2
              ) u
            ),
            'BY_HEALTH_FACILITY', (
              SELECT jsonb_agg(gen ORDER BY sort_ord)
              FROM (
                SELECT e AS gen, (e->>'order')::int AS sort_ord
                FROM jsonb_array_elements(m.menu->0->'BY_HEALTH_FACILITY') AS e
                WHERE (e->>'order')::int < 2
                UNION ALL
                SELECT '{"name":"BRANCH","order":2,"route":"/region/:regionId/:tenantId/branch","displayName":"Branch"}'::jsonb, 2
                UNION ALL
                SELECT e || jsonb_build_object('order', (e->>'order')::int + 1), (e->>'order')::int + 1
                FROM jsonb_array_elements(m.menu->0->'BY_HEALTH_FACILITY') AS e
                WHERE (e->>'order')::int >= 2
              ) u
            )
        )
    )
  ),
  updated_at = CURRENT_TIMESTAMP
WHERE m.role_name IN ('SUPER_USER', 'SUPER_ADMIN', 'REGION_ADMIN')
  AND m.is_deleted = false
  AND m.menu IS NOT NULL
  AND jsonb_array_length(m.menu) > 0
  AND m.menu->0 ? 'BY_REGION'
  AND m.menu->0 ? 'BY_HEALTH_FACILITY'
  AND NOT EXISTS (
    SELECT 1
    FROM jsonb_array_elements(m.menu->0->'BY_REGION') AS e
    WHERE e->>'name' = 'BRANCH'
  );
