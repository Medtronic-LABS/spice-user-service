INSERT INTO public.role(
	name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
	VALUES ('SITE_ADMIN', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false);

update api_role_permission set roles = CONCAT(roles, ',SITE_ADMIN')
where api = '/user/profile';