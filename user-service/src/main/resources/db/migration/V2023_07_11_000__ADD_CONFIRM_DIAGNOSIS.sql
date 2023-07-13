ALTER TABLE patient_pregnancy_details ADD COLUMN confirm_diagnosis VARCHAR[];
82: ALTER TABLE public.patient_psychology ADD is_script_updated bool NULL;  
82: ALTER TABLE public.patient_current_medication ADD is_script_updated bool NULL;  
INSERT INTO public.api_role_permission ("method",api,roles,ref_id) VALUES
     ('POST','/patient/pregnancy-anc-risk/update','PROVIDER,PHYSICIAN_PRESCRIBER',NULL);