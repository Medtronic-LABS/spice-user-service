-- Add assessment_tenant_id column in patient_symptom table
ALTER TABLE public.patient_symptom ADD assessment_tenant_id BIGINT;

-- Add assessment_tenant_id column in patient_assessment table
ALTER TABLE public.patient_assessment ADD assessment_tenant_id BIGINT;

-- Add assessment_tenant_id column in patient_medical_compliance table
ALTER TABLE public.patient_medical_compliance ADD assessment_tenant_id BIGINT;
