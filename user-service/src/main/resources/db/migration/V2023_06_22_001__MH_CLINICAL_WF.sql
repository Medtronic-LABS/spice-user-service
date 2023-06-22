INSERT INTO public.clinical_workflow(
	 name, workflow, module_type, view_screens, country_id, tenant_id, is_default, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
	VALUES ('Suicide Screener', 'suicideScreener', 'clinical', null, null, null, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false);

 INSERT INTO public.clinical_workflow(
	 name, workflow, module_type, view_screens, country_id, tenant_id, is_default, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
	VALUES ('Substance Abuse', 'substanceAbuse', 'clinical', null, null, null, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false);