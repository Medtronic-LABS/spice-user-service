INSERT INTO api_role_permission(
    method, api, roles)
    VALUES ('POST', '/patient-labtest/prediction', 'PROVIDER,PHYSICIAN_PRESCRIBER');