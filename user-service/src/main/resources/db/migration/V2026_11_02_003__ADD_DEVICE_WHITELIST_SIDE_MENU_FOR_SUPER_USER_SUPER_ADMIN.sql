-- Add a "Device Whitelist" side-menu entry (routes to /region/:regionId/:tenantId/whitelist-device) for the
-- SUPER_USER and SUPER_ADMIN roles only, matching the role check on the /user/device-whitelist APIs
-- (UHIS-3229). Appended to the end of every existing region-scoped menu group (BY_REGION,
-- BY_HEALTH_FACILITY, BY_BRANCH) the same way FAILED_SYNC was added in
-- V2026_10_19_000__ADD_FAILED_SYNC_SIDE_MENU_FOR_SUPER_USER_SUPER_ADMIN.sql.
-- Idempotent: each statement skips rows that already carry a WHITELIST_DEVICE entry in that group, and the
-- new item's order is computed from the group's current max order rather than a hardcoded number.

UPDATE public.menu m
SET
  menu = jsonb_set(
    m.menu,
    '{0,BY_REGION}',
    (m.menu->0->'BY_REGION') || jsonb_build_array(
      jsonb_build_object(
        'name', 'WHITELIST_DEVICE',
        'order', (SELECT COALESCE(MAX((e->>'order')::int), 0) + 1 FROM jsonb_array_elements(m.menu->0->'BY_REGION') e),
        'route', '/region/:regionId/:tenantId/whitelist-device',
        'displayName', 'Device Whitelist'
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
    SELECT 1 FROM jsonb_array_elements(m.menu->0->'BY_REGION') e WHERE e->>'name' = 'WHITELIST_DEVICE'
  );

UPDATE public.menu m
SET
  menu = jsonb_set(
    m.menu,
    '{0,BY_HEALTH_FACILITY}',
    (m.menu->0->'BY_HEALTH_FACILITY') || jsonb_build_array(
      jsonb_build_object(
        'name', 'WHITELIST_DEVICE',
        'order', (SELECT COALESCE(MAX((e->>'order')::int), 0) + 1 FROM jsonb_array_elements(m.menu->0->'BY_HEALTH_FACILITY') e),
        'route', '/region/:regionId/:tenantId/whitelist-device',
        'displayName', 'Device Whitelist'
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
    SELECT 1 FROM jsonb_array_elements(m.menu->0->'BY_HEALTH_FACILITY') e WHERE e->>'name' = 'WHITELIST_DEVICE'
  );

UPDATE public.menu m
SET
  menu = jsonb_set(
    m.menu,
    '{0,BY_BRANCH}',
    (m.menu->0->'BY_BRANCH') || jsonb_build_array(
      jsonb_build_object(
        'name', 'WHITELIST_DEVICE',
        'order', (SELECT COALESCE(MAX((e->>'order')::int), 0) + 1 FROM jsonb_array_elements(m.menu->0->'BY_BRANCH') e),
        'route', '/region/:regionId/:tenantId/whitelist-device',
        'displayName', 'Device Whitelist'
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
    SELECT 1 FROM jsonb_array_elements(m.menu->0->'BY_BRANCH') e WHERE e->>'name' = 'WHITELIST_DEVICE'
  );
