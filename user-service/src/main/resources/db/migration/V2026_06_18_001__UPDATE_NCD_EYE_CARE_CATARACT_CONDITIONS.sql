-- NCD (id 21): set minAge to 216 months, add Other gender
UPDATE public.clinical_workflow
SET conditions = $$
[
  {
    "gender": "male",
    "maxAge": null,
    "minAge": 216,
    "moduleType": "assessment"
  },
  {
    "gender": "female",
    "maxAge": null,
    "minAge": 216,
    "moduleType": "assessment"
  },
  {
    "gender": "Other",
    "maxAge": null,
    "minAge": 216,
    "moduleType": "assessment"
  }
]
$$::jsonb,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE id = 21
  AND is_deleted = false;

-- Eye Care (id 22) and Cataract (id 23): keep minAge 420, add Other gender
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
  },
  {
    "gender": "Other",
    "maxAge": null,
    "minAge": 420,
    "moduleType": "assessment"
  }
]
$$::jsonb,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE id IN (22, 23)
  AND is_deleted = false;
