-- Migration script to insert API permission for user upazila assignment (Phase 1: Branch/AM/DM implementation)
-- Used for Area Manager only.

INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES
  ('POST', '/user/update-upazilas', '{SUPER_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
