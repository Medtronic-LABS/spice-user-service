-- Migration: Add forgot-password flow endpoints as OPEN_URI for user-service
--
-- Problem: /user/forgot-password, /user/verify-token, and /user/reset-password are
-- unauthenticated public endpoints but were never registered as OPEN_URI in
-- api_role_permission. V2026_02_17_001 incorrectly inserted them as API_PERMISSION
-- (role-gated) with wrong HTTP methods, causing a 401 for unauthenticated callers.
--
-- Fix:
--   1. INSERT the three endpoints as OPEN_URI so AuthenticationFilter bypasses auth.
--   2. CORRECT the method values in the existing API_PERMISSION rows from V2026_02_17_001.
--
-- Notes:
--   - service_name = 'USER_SERVICE' must match Constants.USER_SERVICE used by
--     SecurityConfiguration: authenticationFilter.setServiceName(Constants.USER_SERVICE)
--   - AuthenticationFilter.isOpenUri() matches via String.contains(), so stored URIs must
--     be stable path prefixes WITHOUT path-variable placeholders (e.g. /user/forgot-password,
--     not /user/forgot-password/{username}/{appType}), otherwise the contains() check
--     would fail against the real request URI (which has actual values, not {placeholders}).
--   - api_role_permission has no unique constraint on (method, api, service_name), so
--     idempotency is enforced via WHERE NOT EXISTS.
--   - After deploying: restart user-service to evict the Redis OPEN_URI cache
--     (key: OPEN_URI_KEY in AuthenticationFilter.getOpenUri()).

-- ============================================================
-- 1. INSERT OPEN_URI rows for the password-reset flow
--    Controller: UserController (all three are @PostMapping)
-- ============================================================
INSERT INTO api_role_permission (method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at)
SELECT v.method, v.api, ARRAY[]::VARCHAR[], 'OPEN_URI', 'USER_SERVICE', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM (VALUES
    ('POST', '/user/forgot-password'),
    ('POST', '/user/verify-token'),
    ('POST', '/user/reset-password'),
    ('GET',  '/user/reset-password/sms')
) AS v(method, api)
WHERE NOT EXISTS (
    SELECT 1
    FROM   api_role_permission arp
    WHERE  arp.method       = v.method
      AND  arp.api          = v.api
      AND  arp.service_name = 'USER_SERVICE'
      AND  arp.type         = 'OPEN_URI'
      AND  arp.is_deleted   = false
);

-- ============================================================
-- 2. CORRECT HTTP methods on the API_PERMISSION rows that were
--    inserted with wrong methods by V2026_02_17_001.
--    These rows are used for role-based permission checks for
--    authenticated users; wrong methods cause lookup misses.
-- ============================================================

-- forgot-password: was GET with wrong path format, should be POST
UPDATE api_role_permission
SET    method     = 'POST',
       api        = '/user/forgot-password/{username}/{appType}',
       updated_at = CURRENT_TIMESTAMP,
       updated_by = 1
WHERE  api          = '/user/forgot-password/{email}/{client}'
  AND  service_name = 'USER_SERVICE'
  AND  type         = 'API_PERMISSION'
  AND  is_deleted   = false;

-- verify-token: was GET, should be POST
UPDATE api_role_permission
SET    method     = 'POST',
       updated_at = CURRENT_TIMESTAMP,
       updated_by = 1
WHERE  api          = '/user/verify-token/{token}'
  AND  service_name = 'USER_SERVICE'
  AND  type         = 'API_PERMISSION'
  AND  method       = 'GET'
  AND  is_deleted   = false;

-- reset-password: was PUT, should be POST
UPDATE api_role_permission
SET    method     = 'POST',
       updated_at = CURRENT_TIMESTAMP,
       updated_by = 1
WHERE  api          = '/user/reset-password/{token}'
  AND  service_name = 'USER_SERVICE'
  AND  type         = 'API_PERMISSION'
  AND  method       = 'PUT'
  AND  is_deleted   = false;
