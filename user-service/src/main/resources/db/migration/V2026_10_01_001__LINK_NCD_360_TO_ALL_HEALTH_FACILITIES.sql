-- V2026_10_01_001__LINK_NCD_360_TO_ALL_HEALTH_FACILITIES.sql
-- Purpose: clinical workflows are opt-in per health facility via
-- health_facility_clinical_workflow. Every existing facility is NCD-360 today (UHIS-2512),
-- so link the "NCD 360" workflow added in V2026_10_01_000__ADD_NCD_360_CLINICAL_WORKFLOW.sql
-- to every existing active health facility; admins untick it to mark a facility Non-NCD 360.
-- Idempotent: skips (health_facility_id, clinical_workflow_id) pairs that already exist,
-- and is a safe no-op if the ncd_360 workflow row does not exist.

INSERT INTO public.health_facility_clinical_workflow (health_facility_id, clinical_workflow_id)
SELECT hf.id, cw.id
FROM public.health_facility hf
CROSS JOIN (
    SELECT id
    FROM public.clinical_workflow
    WHERE workflow_name = 'ncd_360'
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
) cw
WHERE hf.is_deleted = false
  AND hf.is_active = true
  AND NOT EXISTS (
      SELECT 1
      FROM public.health_facility_clinical_workflow hfcw
      WHERE hfcw.health_facility_id = hf.id
        AND hfcw.clinical_workflow_id = cw.id
  );
