ALTER TABLE public.mental_health ADD COLUMN suicide_screener jsonb;

ALTER TABLE public.mental_health ADD COLUMN suicidal_ideation character varying;

ALTER TABLE public.mental_health ADD COLUMN substance_abuse jsonb;

ALTER TABLE public.mental_health ADD COLUMN cage_aid integer;

ALTER TABLE public.patient_tracker ADD COLUMN suicidal_ideation character varying;

ALTER TABLE public.patient_tracker ADD COLUMN cage_aid integer;