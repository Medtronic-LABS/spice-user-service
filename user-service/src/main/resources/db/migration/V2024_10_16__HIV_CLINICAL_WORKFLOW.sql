-- Add HIV in clinical workflow
INSERT INTO clinical_workflow ("name",module_type,workflow_name,display_order,conditions,country_id,created_by,updated_by,created_at,updated_at,is_active,is_deleted,is_default,is_ncd_workflow,view_screens,group_name) VALUES
	 ('HIV','clinical','hiv',8,NULL,2,1,1,'2024-08-05 15:14:06.656','2024-08-05 15:14:06.656',true,false,false,true,'{Screening}',NULL);
