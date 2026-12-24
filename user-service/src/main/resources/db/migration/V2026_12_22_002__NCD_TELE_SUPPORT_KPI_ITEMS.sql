-- UHIS-4085 (Tele Support KPIs of UHIS-3841 SK and UHIS-3842 CHCP; Workflow Builder, PRD UC-09).
--
-- 1. The five Tele Support cards of the offline dashboard (tele_total_calls, tele_successful_calls,
--    tele_unsuccessful_calls, tele_avg_call_duration, tele_total_l2c) join the NCD workflow's dashboard cards. While
--    the Workflow Builder is on, the app shows a dashboard card only when a workflow of the user's facility lists it
--    in dashboard.cardIds for the user's role; without this the Tele Support tab is empty. NCD's dashboard roles
--    already include SK and CHCP. cardIds are sent to phones, so manifest_version goes up by one; phones get it at
--    their next sync.
--
-- 2. A facility item "Tele support KPIs" (ncd.kpi.telesupport), shown as a checkbox on Create and Edit Health Facility
--    under "KPIs in the dashboard". It needs the NCD service recipient, like the tele support lists
--    (dependsOn ncd.service). Unchecked, or with the NCD service unchecked, the five cards are left out of the
--    facility's dashboard cards, only while the Workflow Builder is on. A facility without a stored choice has every
--    item on, so nothing changes until an administrator unchecks one. linkedItems are server-only, so they do not
--    change manifest_version.
--
-- Matches the NCD manifest by slug and only adds what is not there yet, so a rerun changes nothing and it runs the
-- same on every country's server.

UPDATE public.clinical_workflow_manifest m
SET manifest         = jsonb_set(m.manifest, '{dashboard,cardIds}',
                                 COALESCE(m.manifest -> 'dashboard' -> 'cardIds', '[]'::jsonb) || jsonb_build_array(
                                         'tele_total_calls', 'tele_successful_calls', 'tele_unsuccessful_calls',
                                         'tele_avg_call_duration', 'tele_total_l2c')),
    manifest_version = COALESCE(m.manifest_version, 0) + 1,
    updated_by       = 1,
    updated_at       = CURRENT_TIMESTAMP
WHERE m.manifest ->> 'slug' = 'ncd'
  AND m.is_deleted = false
  AND m.manifest -> 'dashboard' IS NOT NULL
  AND NOT COALESCE(m.manifest -> 'dashboard' -> 'cardIds', '[]'::jsonb) @> '["tele_total_calls"]'::jsonb;

UPDATE public.clinical_workflow_manifest m
SET manifest   = jsonb_set(m.manifest, '{linkedItems}', COALESCE(m.manifest -> 'linkedItems', '[]'::jsonb) || jsonb_build_array(
        jsonb_build_object(
            'key', 'ncd.kpi.telesupport',
            'name', 'Tele support KPIs',
            'type', 'KPI',
            'dependsOn', 'ncd.service',
            'ids', jsonb_build_array('tele_total_calls', 'tele_successful_calls', 'tele_unsuccessful_calls',
                                     'tele_avg_call_duration', 'tele_total_l2c')))),
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE m.manifest ->> 'slug' = 'ncd'
  AND m.is_deleted = false
  AND NOT COALESCE(m.manifest -> 'linkedItems', '[]'::jsonb) @> '[{"key": "ncd.kpi.telesupport"}]'::jsonb;
