-- Register GET /health-check as OPEN_URI per microservice so AuthenticationFilter allows
-- unauthenticated probes (load balancers, k8s, gateway health checks).
-- Idempotent: skips if an active OPEN_URI row already exists for that service.
--
-- After deploy: restart services or evict Redis hash key "open_uri" so OPEN_URI cache reloads
-- (see AuthenticationFilter.getOpenUri()).

INSERT INTO api_role_permission (
    method,
    api,
    roles,
    type,
    service_name,
    is_active,
    is_deleted,
    created_by,
    updated_by,
    created_at,
    updated_at
)
SELECT
    'GET',
    '/health-check',
    ARRAY[]::VARCHAR[],
    'OPEN_URI',
    v.service_name,
    true,
    false,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM (VALUES
    ('SPICE_SERVICE'),
    ('ADMIN_SERVICE'),
    ('USER_SERVICE'),
    ('AUTH_SERVICE'),
    ('OFFLINE_SERVICE'),
    ('FHIR_MAPPER_SERVICE'),
    ('CQL_SERVICE'),
    ('CFR_SERVICE'),
    ('NOTIFICATION_SERVICE'),
    ('CONNECT_SERVICE')
) AS v(service_name)
WHERE NOT EXISTS (
    SELECT 1
    FROM api_role_permission arp
    WHERE arp.method       = 'GET'
      AND arp.api          = '/health-check'
      AND arp.service_name = v.service_name
      AND arp.type         = 'OPEN_URI'
      AND arp.is_deleted   = false
);
