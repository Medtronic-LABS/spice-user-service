-- Migration script to insert API role permissions for SS management
-- These permissions control access to SS management endpoints

-- API role permissions for SS management
INSERT INTO public.api_role_permission
("method", api, roles, service_name, "type") VALUES
  ('POST', '/shasthya-shebika/create', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('PUT', '/shasthya-shebika/update', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('PUT', '/shasthya-shebika/remove', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('POST', '/shasthya-shebika/by-shasthya-kormi-id', '{SUPER_ADMIN,SHASTIYA_KORMI}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('GET', '/shasthya-shebika/{id}/sub-villages', '{SUPER_ADMIN,SHASTIYA_KORMI}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('GET', '/meta/get-ss-prefix', '{SUPER_ADMIN,SHASTIYA_KORMI}', 'SPICE_SERVICE', 'API_PERMISSION');

