INSERT INTO public.api_role_permission(
	method, api, roles)
	VALUES ('POST', 'user/change-admin-password', 'REGION_ADMIN,ACCOUNT_ADMIN,OPERATING_UNIT_ADMIN,SUPER_ADMIN');