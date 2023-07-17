update api_role_permission set roles = CONCAT(roles, ',COUNSELOR')
where roles like '%NUTRITIONIST%'
and api not like '/patient-lifestyle/*';

INSERT INTO api_role_permission
("method", api, roles, ref_id)
VALUES('POST', '/patient-psychology/create', 'COUNSELOR,PROVIDER,PHYSICIAN_PRESCRIBER', NULL);
INSERT INTO api_role_permission
("method", api, roles, ref_id)
VALUES('POST', '/patient-psychology/list', 'COUNSELOR,PROVIDER,PHYSICIAN_PRESCRIBER,NURSE', NULL);
INSERT INTO api_role_permission
("method", api, roles, ref_id)
VALUES('POST', '/patient-psychology/remove', 'COUNSELOR,PROVIDER,PHYSICIAN_PRESCRIBER', NULL);
INSERT INTO api_role_permission
("method", api, roles, ref_id)
VALUES('PUT', '/patient-psychology/update', 'COUNSELOR,PROVIDER,PHYSICIAN_PRESCRIBER', NULL);

ALTER TABLE public.red_risk_notification ADD is_script_updated bool NULL;
