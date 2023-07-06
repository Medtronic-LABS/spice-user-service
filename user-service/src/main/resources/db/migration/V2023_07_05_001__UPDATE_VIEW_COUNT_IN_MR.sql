INSERT INTO public.api_role_permission(
	method, api, roles)
	VALUES ('PUT', 'medical-review/update-view-status', 'PROVIDER,PHYSICIAN_PRESCRIBER,COUNSELOR');