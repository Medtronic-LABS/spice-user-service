INSERT INTO public.clinical_workflow(
	name, module_type, workflow_name, display_order, country_id,conditions, app_types, is_default)
	VALUES ( 'HIV', 'clinical', 'HIV', 12, 1,'[{"moduleType": "medicalreview"}]',  '{COMMUNITY}', false);
