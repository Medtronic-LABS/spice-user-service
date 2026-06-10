-- Set minAge to 420 months (35 years) for Eye Care and Cataract clinical workflows
UPDATE public.clinical_workflow
SET conditions = $$
[
  {
    "gender": "male",
    "maxAge": null,
    "minAge": 420,
    "moduleType": "assessment"
  },
  {
    "gender": "female",
    "maxAge": null,
    "minAge": 420,
    "moduleType": "assessment"
  }
]
$$::jsonb,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE name IN ('Eye Care', 'Cataract')
  AND is_deleted = false;

-- Set PO and FO menu meta to match SHASTIYA_KORMI (Symptoms, RiskAlgorithm)
UPDATE public.menu
SET meta = ARRAY['Symptoms', 'RiskAlgorithm']::varchar[],
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name IN ('PO', 'FO')
  AND is_deleted = false;
