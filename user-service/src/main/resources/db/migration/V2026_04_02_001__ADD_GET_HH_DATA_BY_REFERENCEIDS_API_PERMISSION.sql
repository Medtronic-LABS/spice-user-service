-- Add API permission for offline-service household/member reference lookup endpoint.
-- Mirrors roles from existing '/offline-sync/fetch-synced-data' permission row.

INSERT INTO api_role_permission
    (method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at)
SELECT
    'POST',
    '/offline-sync/get-hh-data-by-referenceIds',
    arp.roles,
    'API_PERMISSION',
    'OFFLINE_SERVICE',
    true,
    false,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM api_role_permission arp
WHERE arp.method = 'POST'
  AND arp.api = '/offline-sync/fetch-synced-data'
  AND arp.service_name = 'OFFLINE_SERVICE'
  AND arp.type = 'API_PERMISSION'
  AND arp.is_deleted = false
  AND NOT EXISTS (
      SELECT 1
      FROM api_role_permission existing
      WHERE existing.method = 'POST'
        AND existing.api = '/offline-sync/get-hh-data-by-referenceIds'
        AND existing.service_name = 'OFFLINE_SERVICE'
        AND existing.type = 'API_PERMISSION'
        AND existing.is_deleted = false
  );
