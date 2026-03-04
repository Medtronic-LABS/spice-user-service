-- Migration script to insert API role permissions for Branch and AM/DM (Phase 1: Branch/AM/DM implementation)

-- Branch CRUD (Admin Service)
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES
  ('POST', '/branch/create', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('PUT', '/branch/update', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('POST', '/branch/list', '{SUPER_ADMIN,AREA_MANAGER,DIVISIONAL_MANAGER}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('GET', '/branch/{id}', '{SUPER_ADMIN,AREA_MANAGER,DIVISIONAL_MANAGER}', 'ADMIN_SERVICE', 'API_PERMISSION');

-- Branch list for dropdowns (filtered by user's branches for AM/DM)
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES
  ('POST', '/branch/list-by-user', '{SUPER_ADMIN,AREA_MANAGER,DIVISIONAL_MANAGER}', 'ADMIN_SERVICE', 'API_PERMISSION');

-- User branch and district assignment (User Service)
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES
  ('POST', '/user/update-branches', '{SUPER_ADMIN}', 'USER_SERVICE', 'API_PERMISSION'),
  ('POST', '/user/update-districts', '{SUPER_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
