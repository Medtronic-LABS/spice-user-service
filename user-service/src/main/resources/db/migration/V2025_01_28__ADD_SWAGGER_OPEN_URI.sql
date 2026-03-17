-- Migration script to add Swagger/OpenAPI endpoints and auth endpoints as open URIs
-- This allows public access to API documentation and authentication endpoints without modifying code
-- Type: OPEN_URI means these endpoints don't require authentication

-- Add OpenAPI/Swagger endpoints for user-service
INSERT INTO api_role_permission (method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at)
VALUES 
    -- OpenAPI JSON endpoint
    ('GET', '/v3/api-docs', ARRAY[]::VARCHAR[], 'OPEN_URI', 'user-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    -- OpenAPI YAML endpoint
    ('GET', '/v3/api-docs.yaml', ARRAY[]::VARCHAR[], 'OPEN_URI', 'user-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    -- Swagger UI HTML
    ('GET', '/swagger-ui.html', ARRAY[]::VARCHAR[], 'OPEN_URI', 'user-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    -- Swagger UI resources
    ('GET', '/swagger-ui/', ARRAY[]::VARCHAR[], 'OPEN_URI', 'user-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    -- Swagger resources
    ('GET', '/swagger-resources', ARRAY[]::VARCHAR[], 'OPEN_URI', 'user-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    -- Webjars (static resources for Swagger UI)
    ('GET', '/webjars', ARRAY[]::VARCHAR[], 'OPEN_URI', 'user-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- Add authentication endpoints for auth-service (replaces hardcoded bypass in AuthenticationFilter)
INSERT INTO api_role_permission (method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at)
VALUES 
    -- Authentication endpoint
    ('POST', '/authenticate', ARRAY[]::VARCHAR[], 'OPEN_URI', 'AUTH_SERVICE', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    -- Session endpoint
    ('GET', '/session', ARRAY[]::VARCHAR[], 'OPEN_URI', 'auth-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    -- OpenAPI/Swagger endpoints for auth-service
    ('GET', '/v3/api-docs', ARRAY[]::VARCHAR[], 'OPEN_URI', 'auth-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('GET', '/v3/api-docs.yaml', ARRAY[]::VARCHAR[], 'OPEN_URI', 'auth-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('GET', '/swagger-ui.html', ARRAY[]::VARCHAR[], 'OPEN_URI', 'auth-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('GET', '/swagger-ui/', ARRAY[]::VARCHAR[], 'OPEN_URI', 'auth-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('GET', '/swagger-resources', ARRAY[]::VARCHAR[], 'OPEN_URI', 'auth-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('GET', '/webjars', ARRAY[]::VARCHAR[], 'OPEN_URI', 'auth-service', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- Note: After running this migration, restart the service to clear Redis cache
-- The AuthenticationFilter will automatically pick up these changes from the database
-- The hardcoded bypass for /authenticate and /session in AuthenticationFilter.java can now be removed

