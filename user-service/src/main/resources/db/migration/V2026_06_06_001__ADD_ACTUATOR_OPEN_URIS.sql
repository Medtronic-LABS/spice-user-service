-- Expose /actuator/info and /actuator/health as open (unauthenticated) URIs
-- for all backend services so runtime version tracing works without a token.
-- The AuthenticationFilter in common-service reads this table to decide whether
-- a request needs authentication; Spring Actuator itself is on the classpath
-- via spring-boot-starter-actuator added to common-service.
INSERT INTO api_role_permission (method, api, type, service_name, is_active, is_deleted)
SELECT 'GET', api, 'OPEN_URI', svc, true, false
FROM (VALUES
    ('/actuator/info'),
    ('/actuator/health')
) AS apis(api)
CROSS JOIN (VALUES
    ('USER_SERVICE'),
    ('AUTH_SERVICE'),
    ('ADMIN_SERVICE'),
    ('SPICE_SERVICE'),
    ('CQL_SERVICE'),
    ('NOTIFICATION_SERVICE'),
    ('OFFLINE_SERVICE'),
    ('FHIR_MAPPER_SERVICE'),
    ('CFR_SERVICE')
) AS svcs(svc)
ON CONFLICT ON CONSTRAINT uq_api_role_permission DO NOTHING;
