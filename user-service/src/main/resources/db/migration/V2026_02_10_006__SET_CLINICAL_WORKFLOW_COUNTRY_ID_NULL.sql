-- Set country_id to NULL in clinical_workflow table
UPDATE clinical_workflow
SET country_id = NULL
WHERE country_id IS NOT NULL;
