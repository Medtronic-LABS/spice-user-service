-- V2026_08_28_000__LINK_OTHER_SERVICES_TO_ALL_HEALTH_FACILITIES.sql
-- Purpose: clinical workflows are opt-in per health facility via
-- health_facility_clinical_workflow, so the "Other Services" workflow added in
-- V2026_08_25_000__ADD_OTHER_SERVICES_CLINICAL_WORKFLOW.sql was not visible to any
-- SK until a facility explicitly enabled it. Per UHIS-2108, Other Services must be
-- available to SK with no eligibility/config gate, so link it to every existing
-- active health facility here.
-- Idempotent: skips (health_facility_id, clinical_workflow_id) pairs that already exist,
-- and is a safe no-op if the other_services workflow row does not exist.

INSERT INTO public.health_facility_clinical_workflow (health_facility_id, clinical_workflow_id)
SELECT hf.id, cw.id
FROM public.health_facility hf
CROSS JOIN (
    SELECT id
    FROM public.clinical_workflow
    WHERE workflow_name = 'other_services'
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
