-- Workflow Builder V1, PRD UC-09 "Workflow -> linked items mapping": tele support on or off per health facility.
--
-- NCD gets four more linked items, type TELE_SUPPORT, one per tele support list of the PRD: Referred, Overdue,
-- Lost to follow-up and Missed visit. Each item's "ids" are the follow-up list types it covers in
-- POST /spice-service/patient/followup-list (Nurse, HE and telecounselors). A facility that has an item unchecked is
-- left out of that list. Which lists exist, and which list types each covers, is configuration: change the items
-- here or in the manifest, no code change.
-- REFERRED is listed per union, not per facility, so it is emptied only when every facility of the chosen upazilas
-- (or the Nurse's own facility) has it unchecked.
--
-- linkedItems is server-only (not sent to phones), so manifest_version does not change. No facility has an item
-- unchecked yet, so every list stays as it is today. A manifest that already has tele support items is left alone.
UPDATE public.clinical_workflow_manifest m
SET manifest   = jsonb_set(m.manifest, '{linkedItems}', COALESCE(m.manifest -> 'linkedItems', '[]'::jsonb) || '[
        {"key":"ncd.telesupport.referred","type":"TELE_SUPPORT","name":"Referred","ids":["REFERRED"]},
        {"key":"ncd.telesupport.overdue","type":"TELE_SUPPORT","name":"Overdue","ids":["OVERDUE"]},
        {"key":"ncd.telesupport.ltf","type":"TELE_SUPPORT","name":"Lost to follow-up","ids":["LTF"]},
        {"key":"ncd.telesupport.missed_visit","type":"TELE_SUPPORT","name":"Missed visit","ids":["MISSED_VISIT"]}]'::jsonb),
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM public.clinical_workflow cw
WHERE cw.id = m.clinical_workflow_id
  AND cw.workflow_name = 'ncd'
  AND cw.is_deleted = false
  AND NOT EXISTS (SELECT 1 FROM jsonb_array_elements(COALESCE(m.manifest -> 'linkedItems', '[]'::jsonb)) e
                  WHERE e ->> 'type' = 'TELE_SUPPORT');
