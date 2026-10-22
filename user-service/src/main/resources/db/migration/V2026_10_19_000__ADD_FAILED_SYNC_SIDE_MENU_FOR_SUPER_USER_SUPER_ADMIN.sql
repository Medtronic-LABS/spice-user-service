-- Add a "Failed Sync" side-menu entry (routes to /region/:regionId/:tenantId/failed-sync) for the
-- SUPER_USER and SUPER_ADMIN roles only. Appended to the end of every existing region-scoped menu
-- group (BY_REGION, BY_HEALTH_FACILITY, BY_BRANCH) so it shows up as a sibling link alongside
-- Branch/Health Facility/etc. wherever those groups are shown, the same way BRANCH was added in
-- V2026_03_10_001__ADD_BRANCH_MENU_FOR_ADMIN_ROLES.sql and V2026_03_12_001__ADD_BY_BRANCH_SIDE_MENU_CONFIG.sql.
-- Idempotent: each statement skips rows that already carry a FAILED_SYNC entry in that group, and the
-- new item's order is computed from the group's current max order rather than a hardcoded number, so
-- this is safe to run regardless of how many items already exist in the group.

UPDATE public.menu m
SET
  menu = jsonb_set(
    m.menu,
    '{0,BY_REGION}',
    (m.menu->0->'BY_REGION') || jsonb_build_array(
      jsonb_build_object(
        'name', 'FAILED_SYNC',
        'order', (SELECT COALESCE(MAX((e->>'order')::int), 0) + 1 FROM jsonb_array_elements(m.menu->0->'BY_REGION') e),
        'route', '/region/:regionId/:tenantId/failed-sync',
        'displayName', 'Failed Sync'
      )
    )
  ),
  updated_at = CURRENT_TIMESTAMP
WHERE m.role_name IN ('SUPER_USER', 'SUPER_ADMIN')
  AND m.is_deleted = false
  AND m.menu IS NOT NULL
  AND jsonb_array_length(m.menu) > 0
  AND m.menu->0 ? 'BY_REGION'
  AND NOT EXISTS (
    SELECT 1 FROM jsonb_array_elements(m.menu->0->'BY_REGION') e WHERE e->>'name' = 'FAILED_SYNC'
  );

UPDATE public.menu m
SET
  menu = jsonb_set(
    m.menu,
    '{0,BY_HEALTH_FACILITY}',
    (m.menu->0->'BY_HEALTH_FACILITY') || jsonb_build_array(
      jsonb_build_object(
        'name', 'FAILED_SYNC',
        'order', (SELECT COALESCE(MAX((e->>'order')::int), 0) + 1 FROM jsonb_array_elements(m.menu->0->'BY_HEALTH_FACILITY') e),
        'route', '/region/:regionId/:tenantId/failed-sync',
        'displayName', 'Failed Sync'
      )
    )
  ),
  updated_at = CURRENT_TIMESTAMP
WHERE m.role_name IN ('SUPER_USER', 'SUPER_ADMIN')
  AND m.is_deleted = false
  AND m.menu IS NOT NULL
  AND jsonb_array_length(m.menu) > 0
  AND m.menu->0 ? 'BY_HEALTH_FACILITY'
  AND NOT EXISTS (
    SELECT 1 FROM jsonb_array_elements(m.menu->0->'BY_HEALTH_FACILITY') e WHERE e->>'name' = 'FAILED_SYNC'
  );

UPDATE public.menu m
SET
  menu = jsonb_set(
    m.menu,
    '{0,BY_BRANCH}',
    (m.menu->0->'BY_BRANCH') || jsonb_build_array(
      jsonb_build_object(
        'name', 'FAILED_SYNC',
        'order', (SELECT COALESCE(MAX((e->>'order')::int), 0) + 1 FROM jsonb_array_elements(m.menu->0->'BY_BRANCH') e),
        'route', '/region/:regionId/:tenantId/failed-sync',
        'displayName', 'Failed Sync'
      )
    )
  ),
  updated_at = CURRENT_TIMESTAMP
WHERE m.role_name IN ('SUPER_USER', 'SUPER_ADMIN')
  AND m.is_deleted = false
  AND m.menu IS NOT NULL
  AND jsonb_array_length(m.menu) > 0
  AND m.menu->0 ? 'BY_BRANCH'
  AND NOT EXISTS (
    SELECT 1 FROM jsonb_array_elements(m.menu->0->'BY_BRANCH') e WHERE e->>'name' = 'FAILED_SYNC'
  );
