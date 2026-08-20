-- Remove API role permissions for unused community profile, peer supervisor,
-- CHW performance, and user preference endpoints that were only used by the
-- Android community app.

DELETE FROM public.api_role_permission
WHERE (api, service_name) IN (
    ('/community-profile/create', 'SPICE_SERVICE'),
    ('/community-profile/update', 'SPICE_SERVICE'),
    ('/community-profile/get-community-profile', 'SPICE_SERVICE'),
    ('/report/chw-performance', 'SPICE_SERVICE'),
    ('/user/peer-supervisor/linked-chw', 'USER_SERVICE'),
    ('/user/preferences', 'USER_SERVICE'),
    ('/user/preferences/save', 'USER_SERVICE')
);
