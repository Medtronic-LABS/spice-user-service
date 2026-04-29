-- Follow-up consolidated API_ROLE_PERMISSION changes (idempotent).
--
-- 1) SHASTIYA_KORMI on all ADMIN_SERVICE and USER_SERVICE API_PERMISSION rows.
-- 2) POST /offline-sync/member-assessment-history for OFFLINE_SERVICE:
--    Roles are taken from an existing offline-sync row when possible; otherwise a safe default
--    so the INSERT always succeeds even if /offline-sync/fetch-synced-data is missing.

-- ============================================================
-- A) SHASTIYA_KORMI on ADMIN_SERVICE and USER_SERVICE
-- ============================================================

UPDATE public.api_role_permission arp
SET roles = array_append(COALESCE(arp.roles, ARRAY[]::varchar[]), 'SHASTIYA_KORMI'),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1,
    is_active = true,
    is_deleted = false
WHERE arp.type = 'API_PERMISSION'
  AND arp.service_name = 'ADMIN_SERVICE'
  AND arp.is_deleted = false
  AND NOT ('SHASTIYA_KORMI' = ANY(COALESCE(arp.roles, ARRAY[]::varchar[])));

UPDATE public.api_role_permission arp
SET roles = array_append(COALESCE(arp.roles, ARRAY[]::varchar[]), 'SHASTIYA_KORMI'),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1,
    is_active = true,
    is_deleted = false
WHERE arp.type = 'API_PERMISSION'
  AND arp.service_name = 'USER_SERVICE'
  AND arp.is_deleted = false
  AND NOT ('SHASTIYA_KORMI' = ANY(COALESCE(arp.roles, ARRAY[]::varchar[])));

-- ============================================================
-- B) POST /offline-sync/member-assessment-history (OFFLINE_SERVICE)
--    Insert uses roles from fetch-synced-data, else create, else default CHW + SHASTIYA_KORMI + REGION_ADMIN.
-- ============================================================

INSERT INTO public.api_role_permission
    (method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at)
SELECT
    'POST',
    '/offline-sync/member-assessment-history',
    COALESCE(
        (SELECT arp.roles
         FROM public.api_role_permission arp
         WHERE arp.method = 'POST'
           AND arp.api = '/offline-sync/fetch-synced-data'
           AND arp.service_name = 'OFFLINE_SERVICE'
           AND arp.type = 'API_PERMISSION'
           AND arp.is_deleted = false
         LIMIT 1),
        (SELECT arp.roles
         FROM public.api_role_permission arp
         WHERE arp.method = 'POST'
           AND arp.api = '/offline-sync/create'
           AND arp.service_name = 'OFFLINE_SERVICE'
           AND arp.type = 'API_PERMISSION'
           AND arp.is_deleted = false
         LIMIT 1),
        ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN']::varchar[]
    ),
    'API_PERMISSION',
    'OFFLINE_SERVICE',
    true,
    false,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM public.api_role_permission existing
    WHERE existing.method = 'POST'
      AND existing.api = '/offline-sync/member-assessment-history'
      AND existing.service_name = 'OFFLINE_SERVICE'
      AND existing.type = 'API_PERMISSION'
      AND existing.is_deleted = false
);

UPDATE public.api_role_permission arp
SET roles = array_append(COALESCE(arp.roles, ARRAY[]::varchar[]), 'SHASTIYA_KORMI'),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE arp.type = 'API_PERMISSION'
  AND arp.service_name = 'OFFLINE_SERVICE'
  AND arp.method = 'POST'
  AND arp.api = '/offline-sync/member-assessment-history'
  AND arp.is_deleted = false
  AND NOT ('SHASTIYA_KORMI' = ANY(COALESCE(arp.roles, ARRAY[]::varchar[])));
