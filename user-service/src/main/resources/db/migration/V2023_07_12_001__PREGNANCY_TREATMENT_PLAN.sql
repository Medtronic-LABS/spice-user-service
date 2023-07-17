INSERT INTO public.frequency_type(
	type, culture_id, culture_value, created_by, updated_by, created_at, updated_at, is_active, is_deleted, display_order)
	VALUES ('CHO Check', 1, 'CHO Check Frequency', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false, 5);
	
ALTER TABLE public.patient_treatment_plan
ADD COLUMN cho_check_frequency character varying;
    
ALTER TABLE public.patient_pregnancy_details
ADD COLUMN is_danger_symptom boolean;