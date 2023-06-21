ALTER TABLE public.patient_diagnosis ADD COLUMN mental_health_diagnosis character varying[];

ALTER TABLE public.patient_diagnosis ADD COLUMN substance_disorder_diagnosis character varying[];

INSERT INTO public.diagnosis(name, description, display_order, type, gender, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
	VALUES ('Alcohol', 'Alcohol', 13, 'Substance Disorder', 'Both', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false);
	
INSERT INTO public.diagnosis(name, description, display_order, type, gender, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
	VALUES ('Tobacco', 'Tobacco', 14, 'Substance Disorder', 'Both', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false);