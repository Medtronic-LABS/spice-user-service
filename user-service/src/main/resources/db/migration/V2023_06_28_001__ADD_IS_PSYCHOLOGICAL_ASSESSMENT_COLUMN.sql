-- Add is_psychological_assessment column in patient tracker table
ALTER TABLE public.patient_tracker ADD is_psychological_assessment bool default false;