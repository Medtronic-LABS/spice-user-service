-- The rows the backend needs to run, applied after the baseline schema. Everything else is opt-in seed data.
-- Roles: the code looks SUPER_USER and JOB_USER up by name and gives both of them full API access.
-- Open URIs: endpoints each service answers without a login (health checks, token check and refresh,
-- password reset). Without them auth-service treats its own /authenticate as protected and calls itself.
-- The two accounts themselves are created at first run, not here.
INSERT INTO public.role (name, level, display_name, suite_access_name, group_name, created_by, updated_by, app_types)
VALUES ('SUPER_USER', 1, 'Super user', 'admin', 'SPICE', 1, 1, '{COMMUNITY}'),
       ('JOB_USER', 2, 'Job user', 'job', 'SPICE', 1, 1, '{COMMUNITY}');

INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/health', NULL, 'OPEN_URI', 'ADMIN_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/info', NULL, 'OPEN_URI', 'ADMIN_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'ADMIN_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/health', NULL, 'OPEN_URI', 'AUTH_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/info', NULL, 'OPEN_URI', 'AUTH_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('POST', '/authenticate', '{}', 'OPEN_URI', 'AUTH_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'AUTH_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('POST', '/refresh', '{}', 'OPEN_URI', 'AUTH_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/health', NULL, 'OPEN_URI', 'CFR_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/info', NULL, 'OPEN_URI', 'CFR_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'CFR_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'CONNECT_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/health', NULL, 'OPEN_URI', 'CQL_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/info', NULL, 'OPEN_URI', 'CQL_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'CQL_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/health', NULL, 'OPEN_URI', 'FHIR_MAPPER_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/info', NULL, 'OPEN_URI', 'FHIR_MAPPER_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'FHIR_MAPPER_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/health', NULL, 'OPEN_URI', 'NOTIFICATION_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/info', NULL, 'OPEN_URI', 'NOTIFICATION_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'NOTIFICATION_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/health', NULL, 'OPEN_URI', 'OFFLINE_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/info', NULL, 'OPEN_URI', 'OFFLINE_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'OFFLINE_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/health', NULL, 'OPEN_URI', 'SPICE_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/info', NULL, 'OPEN_URI', 'SPICE_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'SPICE_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/health', NULL, 'OPEN_URI', 'USER_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/actuator/info', NULL, 'OPEN_URI', 'USER_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/health-check', '{}', 'OPEN_URI', 'USER_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('POST', '/user/forgot-password', '{}', 'OPEN_URI', 'USER_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('POST', '/user/reset-password', '{}', 'OPEN_URI', 'USER_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('GET', '/user/reset-password/sms', '{}', 'OPEN_URI', 'USER_SERVICE', 1, 1);
INSERT INTO public.api_role_permission (method, api, roles, type, service_name, created_by, updated_by) VALUES ('POST', '/user/verify-token', '{}', 'OPEN_URI', 'USER_SERVICE', 1, 1);
