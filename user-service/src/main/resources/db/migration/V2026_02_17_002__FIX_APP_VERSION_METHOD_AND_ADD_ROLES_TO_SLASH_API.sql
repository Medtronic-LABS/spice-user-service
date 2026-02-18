-- Migration script:
--   1. Fix /static-data/app-version method from GET to POST
--   2. Add SHASTIYA_KORMI and REGION_ADMIN roles to all rows where api = '/'

-- ============================================================
-- 1. Fix /static-data/app-version: change method from GET to POST
-- ============================================================
UPDATE api_role_permission
SET "method" = 'POST',
    updated_at = CURRENT_TIMESTAMP
WHERE api = '/static-data/app-version'
  AND "method" = 'GET'
  AND is_deleted = false;

-- ============================================================
-- 2. Append SHASTIYA_KORMI to rows where api = '/'
--    (only if not already present)
-- ============================================================
UPDATE api_role_permission
SET roles = array_append(roles, 'SHASTIYA_KORMI'),
    updated_at = CURRENT_TIMESTAMP
WHERE api = '/'
  AND is_deleted = false
  AND NOT ('SHASTIYA_KORMI' = ANY(roles));

-- ============================================================
-- 3. Append REGION_ADMIN to rows where api = '/'
--    (only if not already present)
-- ============================================================
UPDATE api_role_permission
SET roles = array_append(roles, 'REGION_ADMIN'),
    updated_at = CURRENT_TIMESTAMP
WHERE api = '/'
  AND is_deleted = false
  AND NOT ('REGION_ADMIN' = ANY(roles));
