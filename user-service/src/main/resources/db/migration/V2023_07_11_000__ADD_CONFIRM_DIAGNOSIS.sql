ALTER TABLE patient_pregnancy_details ADD COLUMN confirm_diagnosis VARCHAR[];
ALTER TABLE public.patient_psychology ADD is_script_updated bool NULL;  
ALTER TABLE public.patient_current_medication ADD is_script_updated bool NULL;  
INSERT INTO public.api_role_permission ("method",api,roles,ref_id) VALUES
     ('PATCH','/patient/pregnancy-anc-risk/update','HEALTH_SCREENER,HEALTH_COACH,NUTRITIONIST,LAB_TECHNICIAN,PHARMACIST,HRIO,PROVIDER,NURSE,PHYSICIAN_PRESCRIBER,COUNSELOR',NULL);