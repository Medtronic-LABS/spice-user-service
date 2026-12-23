-- Workflow Builder V1, PRD UC-09 step 6 and rule 1: tele support needs the NCD service recipient.
--
-- Each NCD tele support item (Referred, Overdue, Lost to follow-up, Missed visit) gets "dependsOn": "ncd.service".
-- Unchecking the NCD service at a facility then unchecks and greys out these items on the Edit Health Facility page,
-- the server saves them as unchecked too, and the facility's users get those tele support lists empty. A list is also
-- empty for a facility's users while NCD itself is off at that facility. The choice is about the facility's users,
-- never about which patients a list holds (Selva, 16 Dec 2026).
--
-- Which item needs which is configuration: another country sets "dependsOn" on its own items, no code change.
-- linkedItems is server-only (not sent to phones), so manifest_version does not change. Items that already have a
-- "dependsOn" are left alone, so a rerun changes nothing.
UPDATE public.clinical_workflow_manifest m
SET manifest   = jsonb_set(m.manifest, '{linkedItems}', (
        SELECT jsonb_agg(CASE
                   WHEN e ->> 'type' = 'TELE_SUPPORT' AND NOT e ? 'dependsOn'
                       THEN e || '{"dependsOn": "ncd.service"}'::jsonb
                   ELSE e END ORDER BY ord)
        FROM jsonb_array_elements(m.manifest -> 'linkedItems') WITH ORDINALITY AS t(e, ord))),
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM public.clinical_workflow cw
WHERE cw.id = m.clinical_workflow_id
  AND cw.workflow_name = 'ncd'
  AND cw.is_deleted = false
  AND jsonb_typeof(m.manifest -> 'linkedItems') = 'array'
  AND EXISTS (SELECT 1 FROM jsonb_array_elements(m.manifest -> 'linkedItems') e
              WHERE e ->> 'type' = 'TELE_SUPPORT' AND NOT e ? 'dependsOn');
