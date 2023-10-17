INSERT INTO api_role_permission(
	method, api, roles)
	VALUES ('POST', '/prescription/prediction', 'PROVIDER,PHYSICIAN_PRESCRIBER');