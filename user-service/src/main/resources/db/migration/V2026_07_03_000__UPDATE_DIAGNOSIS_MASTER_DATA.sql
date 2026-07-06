-- Soft-delete Anxiety and Depression from the confirm-diagnosis picker.
-- Mirrors the existing soft-delete convention for Pre-Diabetes (id=11).
UPDATE public.diagnosis
SET is_active = false,
    is_deleted = true,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE value IN ('depression', 'anxiety');

-- Align Diabetes Mellitus Type 1/2 values with the dmType1/dmType2 keys already
-- used by the NCD enrollment form (form_meta id=106) and meta_code_details
-- (V2026_05_27_001), so confirm-diagnosis picks get proper SNOMED-backed display text
-- instead of falling back to a regex-generated name.
UPDATE public.diagnosis
SET value = 'dmType2',
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE value = 'diabetesMellitusType2';

UPDATE public.diagnosis
SET value = 'dmType1',
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE value = 'diabetesMellitusType1';
