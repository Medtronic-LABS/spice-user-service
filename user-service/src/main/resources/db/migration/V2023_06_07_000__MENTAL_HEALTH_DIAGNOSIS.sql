ALTER TABLE public.patient_diagnosis ADD COLUMN is_mental_health_diagnosis boolean;

ALTER TABLE public.patient_diagnosis ADD COLUMN mental_health_disorder_type character varying;

ALTER TABLE public.patient_diagnosis ADD COLUMN mental_health_year_of_diagnosis integer;

ALTER TABLE public.patient_diagnosis ADD COLUMN mental_health_condition character varying;