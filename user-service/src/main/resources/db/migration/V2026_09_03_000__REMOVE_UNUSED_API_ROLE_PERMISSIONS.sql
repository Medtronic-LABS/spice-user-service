-- Remove API role permissions for endpoints confirmed unused by the Android app,
-- spice_web, and any cross-service caller (verified by audit):
--   POST /admin-service/medication/list-by-group
--   POST /admin-service/healthfacilities-by-district-id
--   POST /admin-service/country/healthfacility-list
--   POST /user-service/user/users-by-tenant-id
--   POST /user-service/user/role-user-list
--   POST /notification-service/inapp-notification/list
--   POST /notification-service/inapp-notification/clear
--   POST /offline-service/offline-sync/upload-signatures

DELETE FROM public.api_role_permission
WHERE (method, api, service_name) IN (
    ('POST', '/medication/list-by-group', 'ADMIN_SERVICE'),
    ('POST', '/healthfacilities-by-district-id', 'ADMIN_SERVICE'),
    ('POST', '/country/healthfacility-list', 'ADMIN_SERVICE'),
    ('POST', '/user/users-by-tenant-id', 'USER_SERVICE'),
    ('POST', '/user/role-user-list', 'USER_SERVICE'),
    ('POST', '/inapp-notification/list', 'NOTIFICATION_SERVICE'),
    ('POST', '/inapp-notification/clear', 'NOTIFICATION_SERVICE'),
    ('POST', '/offline-sync/upload-signatures', 'OFFLINE_SERVICE')
);
