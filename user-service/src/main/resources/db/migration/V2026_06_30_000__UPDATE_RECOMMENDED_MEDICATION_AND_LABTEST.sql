-- Mark client-provided medications as recommended
UPDATE public.medication
SET is_recommended = true, updated_at = NOW()
WHERE name IN (
    'Losartan',
    'Metformin',
    'Amlodipine',
    'Rosuvastatin',
    'Other',
    'Aspirin',
    'Gliclazide',
    'Hydrochlorothiazide'
);

-- Soft-delete Paracetamol 500mg (placeholder MED001 code, not in SNOMED requirement)
UPDATE public.medication
SET is_active = false, is_deleted = true, updated_at = NOW()
WHERE name = 'Paracetamol 500mg';

-- Mark client-provided lab tests as recommended
UPDATE public.lab_test_customization
SET is_recommended = true, updated_at = NOW()
WHERE test_name IN (
    'Eye Examination (Fundoscopy)',
    'Fasting Plasma Glucose',
    'HbA1c (Glycated hemoglobin)',
    'Oral Glucose Tolerance Test',
    'Other',
    'Pregnancy Test',
    'Random Plasma Glucose',
    'Serum Creatinine and Electrolyte',
    'Urine Ketones',
    'Urine Protein',
    'Lipids'
);

-- Soft-delete Blood Glucose (LOINC coded, not in SNOMED requirement)
UPDATE public.lab_test_customization
SET is_active = false, is_deleted = true, updated_at = NOW()
WHERE unique_name = 'bloodGlucose';

-- Normalize Lipids unique_name (auto-generated timestamp suffix → clean name)
UPDATE public.lab_test_customization
SET unique_name = 'lipids', updated_at = NOW()
WHERE unique_name = 'lipids1779863553457';
