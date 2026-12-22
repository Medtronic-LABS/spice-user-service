-- UHIS-3213 (E4-3): per-workflow manifest, as its own table. It says what a workflow owns on the handset:
-- which roles see its tile, its dashboard cards (and their programme group) and its list filters.
--
-- A separate table, not columns on clinical_workflow: that entity lives in common-service, so a new column
-- would force a rebuild of every backend service and a change to the Feign DTO spice-service reads. The entity
-- for this table goes in spice-service (E4-4). Nothing reads it yet, so this migration changes no behaviour.
--
-- Seed = Appendix A of the Spike A page, keyed by clinical_workflow.workflow_name (no ids hardcoded).
-- Role codes: SK, FO_PO (field and program organizers), CHCP, NURSE. Card ids are the dashboard card keys
-- and filter names are the ServiceStaticFilter names used by the app. One intended difference from today:
-- other_services lists OTHER_SERVICES for SK only (Product removed it for FO/PO, 27 Oct 2026).
-- Not seeded: workflow 103 (confirm_diagnosis, a menu entry) and 105 (ncd_360, a marker). Workflow 104
-- "Communicable Diseases" is workflow_name other_services.
--
-- eye_care and cataract also list the four eye care and cataract KPI cards that uhis-dev added later
-- (total_presbyopia_positive, presbyopia_positive_ncd, presbyopia_positive_eye_care_only, cataract_identified).
--
-- Idempotent: the table is created if missing and a row is never overwritten, so later admin edits survive.
CREATE TABLE IF NOT EXISTS public.clinical_workflow_manifest (
    id                   serial PRIMARY KEY,
    clinical_workflow_id integer NOT NULL UNIQUE REFERENCES public.clinical_workflow (id),
    manifest             jsonb NOT NULL,
    manifest_version     integer NOT NULL DEFAULT 1,
    created_by           bigint,
    updated_by           bigint,
    created_at           timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at           timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    is_active            boolean DEFAULT true,
    is_deleted           boolean DEFAULT false
);

INSERT INTO public.clinical_workflow_manifest (clinical_workflow_id, manifest, manifest_version, created_by, updated_by)
SELECT cw.id, v.manifest::jsonb, 1, 1, 1
FROM (
    VALUES
        ('rmnch', '{"slug":"rmnch","roles":{"tile":["SK"],"dashboard":["SK"],"listFilters":["SK"]},"dashboard":{"group":"RMNCH","cardIds":["anc","pw_registered_within_3_months_anc","anc_3_plus","pnc_within_72_hours","pnc_after_72_hours","high_risk_pregnant_women","child_visit","household_registered"]},"listFilters":["CHILDREN_UNDER_TWO_YEARS","PREGNANT_WOMEN","EXTERNAL_PREGNANT_WOMEN","HIGH_RISK_PREGNANT_WOMEN","POSTNATAL_CARE_MOTHERS","EXPECTED_DELIVERIES","PENDING_DELIVERIES"]}'),
        ('family_planning', '{"slug":"family_planning","roles":{"tile":["SK"],"dashboard":["SK"],"listFilters":["SK"]},"dashboard":{"group":"RMNCH","cardIds":["family_planning"]},"listFilters":["FAMILY_PLANNING_COUNSELLING_ELIGIBLE"]}'),
        ('pwProfile', '{"slug":"pwProfile","roles":{"tile":["SK"],"dashboard":["SK"],"listFilters":["SK"]},"dashboard":{"group":"RMNCH","cardIds":["pregnant_women_registration"]},"listFilters":["PREGNANT_WOMEN"]}'),
        ('pregnancyOutcome', '{"slug":"pregnancyOutcome","roles":{"tile":["SK"],"dashboard":["SK"],"listFilters":[]},"dashboard":{"group":"RMNCH","cardIds":["pregnancy_outcome"]},"listFilters":[]}'),
        ('ncd', '{"slug":"ncd","roles":{"tile":["SK","FO_PO","CHCP","NURSE"],"dashboard":["SK","FO_PO","CHCP","NURSE"],"listFilters":["SK","FO_PO"]},"dashboard":{"group":"NCD","cardIds":["ncd_screening_first_service","ncd_referred_followup","ncd_follow_up_assessment","total_ncd_services","linked_to_care"]},"listFilters":["NCD_SERVICES"]}'),
        ('eye_care', '{"slug":"eye_care","roles":{"tile":["SK","FO_PO","NURSE"],"dashboard":["SK","FO_PO","NURSE"],"listFilters":["SK","FO_PO"]},"dashboard":{"group":"EYE","cardIds":["total_eye_screening","glasses_sold","total_presbyopia_positive","presbyopia_positive_ncd","presbyopia_positive_eye_care_only"]},"listFilters":["EYE_SCREENING"]}'),
        ('cataract', '{"slug":"cataract","roles":{"tile":["FO_PO"],"dashboard":["FO_PO"],"listFilters":["FO_PO"]},"dashboard":{"group":"EYE","cardIds":["cataract_screening","ncd_in_cataract_camp","referred_for_operation","cataract_identified"]},"listFilters":["CATARACT_SCREENING"]}'),
        ('other_services', '{"slug":"other_services","roles":{"tile":["SK"],"dashboard":["SK"],"listFilters":["SK"]},"dashboard":{"group":"CD","cardIds":["other_services"]},"listFilters":["OTHER_SERVICES"]}')
) AS v (workflow_name, manifest)
JOIN public.clinical_workflow cw ON cw.workflow_name = v.workflow_name AND cw.is_deleted = false
ON CONFLICT (clinical_workflow_id) DO NOTHING;

-- Workflow Builder V1, UHIS-3825 (WB1-B7, PRD UC-09): dashboard KPIs and service recipients on or off per health facility.
--
-- 1. health_facility_workflow_item: one row per facility that has something unchecked, with the keys of those items.
--    No row means everything is on, so every facility stays as it is today.
CREATE TABLE IF NOT EXISTS public.health_facility_workflow_item (
    id                 serial PRIMARY KEY,
    health_facility_id bigint NOT NULL UNIQUE,
    unselected_items   jsonb NOT NULL DEFAULT '[]'::jsonb,
    created_by         bigint,
    updated_by         bigint,
    created_at         timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at         timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    is_active          boolean DEFAULT true,
    is_deleted         boolean DEFAULT false
);

-- 2. Which items each workflow has (PRD "Workflow -> linked items mapping"), in its manifest as "linkedItems". "ids" are
--    the manifest's own dashboard card ids (KPI) or list filter names (SERVICE) that go when the item is unchecked.
--    The server reads this block and does not send it to phones, so manifest_version does not change. A new KPI or
--    service recipient is added here, without code.
--    Not listed: Pregnancy Outcome's service recipient (the app has no list for it) and tele support (a later step).
--    child_visit, household_registered and CHILDREN_UNDER_TWO_YEARS belong to no PRD item and follow the workflow only.
-- A manifest that already has the block is left alone, so a rerun changes nothing.
UPDATE public.clinical_workflow_manifest m
SET manifest   = jsonb_set(m.manifest, '{linkedItems}', v.items::jsonb),
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM (
    VALUES
        ('rmnch', '[
            {"key":"rmnch.kpi.anc","type":"KPI","name":"ANC services","ids":["anc","pw_registered_within_3_months_anc","anc_3_plus","high_risk_pregnant_women"]},
            {"key":"rmnch.kpi.pnc","type":"KPI","name":"PNC services","ids":["pnc_within_72_hours","pnc_after_72_hours"]},
            {"key":"rmnch.service.anc","type":"SERVICE","name":"ANC service","ids":["HIGH_RISK_PREGNANT_WOMEN","EXPECTED_DELIVERIES","PENDING_DELIVERIES"]},
            {"key":"rmnch.service.pnc","type":"SERVICE","name":"PNC services","ids":["POSTNATAL_CARE_MOTHERS"]},
            {"key":"rmnch.service.pregnancy_registration","type":"SERVICE","name":"Pregnancy registration","ids":["PREGNANT_WOMEN","EXTERNAL_PREGNANT_WOMEN"]}]'),
        ('pregnancyOutcome', '[
            {"key":"pregnancyOutcome.kpi","type":"KPI","name":"Pregnancy outcome","ids":["pregnancy_outcome"]}]'),
        ('pwProfile', '[
            {"key":"pwProfile.kpi","type":"KPI","name":"Pregnant woman registration","ids":["pregnant_women_registration"]},
            {"key":"pwProfile.service","type":"SERVICE","name":"Pregnant woman registration","ids":["PREGNANT_WOMEN"]}]'),
        ('family_planning', '[
            {"key":"family_planning.kpi","type":"KPI","name":"Family planning","ids":["family_planning"]},
            {"key":"family_planning.service","type":"SERVICE","name":"Family planning","ids":["FAMILY_PLANNING_COUNSELLING_ELIGIBLE"]}]'),
        ('ncd', '[
            {"key":"ncd.kpi.services","type":"KPI","name":"NCD services","ids":["ncd_screening_first_service","ncd_referred_followup","ncd_follow_up_assessment","total_ncd_services"]},
            {"key":"ncd.kpi.linkage","type":"KPI","name":"Linkage to care","ids":["linked_to_care"]},
            {"key":"ncd.service","type":"SERVICE","name":"NCD service","ids":["NCD_SERVICES"]}]'),
        ('eye_care', '[
            {"key":"eye_care.kpi","type":"KPI","name":"Eye care","ids":["total_eye_screening","glasses_sold","total_presbyopia_positive","presbyopia_positive_ncd","presbyopia_positive_eye_care_only"]},
            {"key":"eye_care.service","type":"SERVICE","name":"Eye care","ids":["EYE_SCREENING"]}]'),
        ('cataract', '[
            {"key":"cataract.kpi","type":"KPI","name":"Cataract services","ids":["cataract_screening","cataract_identified","ncd_in_cataract_camp","referred_for_operation"]},
            {"key":"cataract.service","type":"SERVICE","name":"Cataract service","ids":["CATARACT_SCREENING"]}]')
) AS v (workflow_name, items)
JOIN public.clinical_workflow cw ON cw.workflow_name = v.workflow_name AND cw.is_deleted = false
WHERE m.clinical_workflow_id = cw.id
  AND NOT m.manifest ? 'linkedItems';
