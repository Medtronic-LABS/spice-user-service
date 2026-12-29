-- UHIS-4153: remove the medication import from V2026_03_12_000. Its codes are labelled SNOMED but are not
-- SNOMED concept IDs, and UHIS does not use them. The import is identified by its literal created_at date
-- and its shape (no workflow, resource, observation type or form).
DELETE FROM meta_code_details
WHERE created_at >= TIMESTAMPTZ '2025-03-06 00:00:00+00'
  AND created_at <  TIMESTAMPTZ '2025-03-07 00:00:00+00'
  AND workflow IS NULL
  AND resource IS NULL
  AND observation_type IS NULL
  AND form_data_id IS NULL
  AND codes::text LIKE '%http://snomed.info/sct%';
