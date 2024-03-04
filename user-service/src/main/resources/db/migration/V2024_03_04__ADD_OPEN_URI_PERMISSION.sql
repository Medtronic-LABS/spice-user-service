INSERT INTO public.api_role_permission(method, api, service_name, type)
VALUES
('GET', '/health-check', 'SPICE_SERVICE', 'OPEN_URI'),
('GET', '/health-check', 'ADMIN_SERVICE', 'OPEN_URI'),
('GET', '/health-check', 'USER_SERVICE', 'OPEN_URI'),
('GET', '/health-check', 'AUTH_SERVICE', 'OPEN_URI'),
('GET', '/health-check', 'NOTIFICATION_SERVICE', 'OPEN_URI'),
('GET', '/health-check', 'OFFLINE_SERVICE', 'OPEN_URI'),
('GET', '/health-check', 'FHIR_MAPPER_SERVICE', 'OPEN_URI'),
('POST', '/authenticate', 'AUTH_SERVICE', 'OPEN_URI'),
('POST', '/email/create', 'NOTIFICATION_SERVICE', 'OPEN_URI'),
('GET', '/email/email-type', 'NOTIFICATION_SERVICE', 'OPEN_URI'),
('POST', '/sms/save-outboundsms', 'NOTIFICATION_SERVICE', 'OPEN_URI'),
('GET', '/sms/get-sms-template-values', 'NOTIFICATION_SERVICE', 'OPEN_URI'),
('POST', '/user/forgot-password', 'USER_SERVICE', 'OPEN_URI'),
('POST', '/user/update-password', 'USER_SERVICE', 'OPEN_URI'),
('POST', '/user/reset-password', 'USER_SERVICE', 'OPEN_URI');