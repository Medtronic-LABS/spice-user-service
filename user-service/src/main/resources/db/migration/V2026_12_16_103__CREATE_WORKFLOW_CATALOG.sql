-- Workflow Builder V1: the workflows of the admin portal's Workflows screen are data, one row per workflow in their own
-- table (before: in code twice, spice-service WorkflowCatalog.DEFAULT and spice_web ROW_DEFS). Each country has its own
-- server, so these are the server's own rows; another country inserts its own in its own migration, and adding a
-- workflow later is one more row (a new migration; this one only inserts what is missing). Only the builder (web and
-- spice-service) reads the table; phones never do.
--
-- workflow_key         links the workflow to its versions (workflow_version): never change it
-- name, display_order  the name on the Workflows screen and the place in the list
-- form_types           its clinical forms (form_meta.form_type), in the order offered; a form is in one workflow only
-- view_only_forms      forms the builder neither shows nor changes (the summaries); they stay on the phone
-- view_only_sections   section ids the builder leaves out (Cataract's referral)
-- shown_as             what health workers see for it in the app (its tile); NULL for the registrations, which are no tile
-- tile_manifest        slug of the workflow manifest where its display name goes; tile_label: the label inside a manifest
--                      shared by several tiles (RMNCH: anc, pncMother, pncChild); NULL when the manifest is its own
-- visit_tabs           Step 2's visit tabs in order, [{"key", "name"}]; key = the code a form entry's "visit" mark uses
--                      (a question marked "visit": "FIRST", or a list such as ["V2", "V3"], is in those tabs only; an
--                      unmarked question is in every tab). NULL for a workflow without visits.
-- age_clinical_workflow, age_sub_module
--                      the stored age rows the builder edits (clinical_workflow name, optional sub-module); NULL = no
--                      editable ages. Workflows naming the same rows share one age rule on the phone (here ANC and PNC).
-- app_rules, app_inputs
--                      the read-only "App rules" text, written from the app's code. {key} is the value in force of that
--                      visit rule (GET /workflow-rules, shown as days), e.g. {postnatalWindowDays} or
--                      {ancRevisitDays.highRisk}; a rule that is only {childVisitSchedule} lists the schedule's age bands.
-- is_active             false = the workflow is not shown on the Workflows screen (nor edited through the builder); true =
--                      shown. Nothing is deleted, so it can be switched back on with one UPDATE.
CREATE TABLE IF NOT EXISTS public.workflow_catalog (
    id                    serial PRIMARY KEY,
    workflow_key          varchar   NOT NULL,
    name                  varchar   NOT NULL,
    display_order         integer   NOT NULL DEFAULT 0,
    form_types            varchar[] NOT NULL,
    view_only_forms       varchar[] NOT NULL DEFAULT ARRAY[]::varchar[],
    view_only_sections    varchar[] NOT NULL DEFAULT ARRAY[]::varchar[],
    shown_as              varchar,
    tile_manifest         varchar,
    tile_label            varchar,
    visit_tabs            jsonb,
    age_clinical_workflow varchar,
    age_sub_module        varchar,
    app_rules             varchar[] NOT NULL DEFAULT ARRAY[]::varchar[],
    app_inputs            varchar[] NOT NULL DEFAULT ARRAY[]::varchar[],
    created_by            bigint,
    updated_by            bigint,
    created_at            timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at            timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    is_active             boolean DEFAULT true,
    is_deleted            boolean DEFAULT false
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_workflow_catalog_key
    ON public.workflow_catalog (workflow_key) WHERE is_deleted = false;

-- Bangladesh's list, unchanged from the code: all 12 are inserted switched on (is_active = true). A workflow already
-- on the server is kept as it is. Safe to re-run.
INSERT INTO public.workflow_catalog
    (workflow_key, name, display_order, form_types, view_only_forms, view_only_sections, shown_as, tile_manifest,
     tile_label, visit_tabs, age_clinical_workflow, age_sub_module, app_rules, app_inputs, is_active, created_by,
     updated_by)
SELECT v.workflow_key, v.name, v.display_order, v.form_types, v.view_only_forms, v.view_only_sections, v.shown_as,
       v.tile_manifest, v.tile_label, v.visit_tabs, v.age_clinical_workflow, v.age_sub_module, v.app_rules,
       v.app_inputs, true, 1, 1
FROM (VALUES
    ('member-registration', 'Member registration', 1,
     ARRAY['household_member_registration', 'external_member_registration', 'registration']::varchar[],
     ARRAY[]::varchar[], ARRAY[]::varchar[],
     NULL, NULL, NULL,
     NULL::jsonb,
     NULL, NULL,
     ARRAY[]::varchar[],
     ARRAY[]::varchar[]),
    ('household-registration', 'Household registration', 2,
     ARRAY['household_registration']::varchar[],
     ARRAY[]::varchar[], ARRAY[]::varchar[],
     NULL, NULL, NULL,
     NULL::jsonb,
     NULL, NULL,
     ARRAY[]::varchar[],
     ARRAY[]::varchar[]),
    ('pw-registration', 'Pregnant woman registration', 3,
     ARRAY['pwProfile']::varchar[],
     ARRAY[]::varchar[], ARRAY[]::varchar[],
     'Pregnant Women Registration', 'pwProfile', NULL,
     NULL::jsonb,
     'pwProfile', NULL,
     ARRAY['Hidden if already done today.', 'Hidden once {postnatalWindowDays} have passed since the last period of an active pregnancy.', 'Hidden within {postnatalWindowDays} after delivery.']::varchar[],
     ARRAY['Days since last period', 'Delivery recorded; days since delivery', 'Done today; days since the last visit of this workflow; last visit high-risk']::varchar[]),
    ('anc', 'Antenatal care', 4,
     ARRAY['anc', 'rmnch_anc_summary']::varchar[],
     ARRAY['rmnch_anc_summary']::varchar[], ARRAY[]::varchar[],
     'ANC', 'rmnch', 'anc',
     '[{"key": "FIRST", "name": "ANC 1st visit"}, {"key": "FOLLOW_UP", "name": "ANC follow-up"}]'::jsonb,
     'rmnch', NULL,
     ARRAY['Shown only during an active pregnancy: a last period date is recorded, no delivery or abortion is recorded, and the due date is not more than {overdueGraceDays} ago.', 'Shown only once at least {lmpThresholdDays} have passed since the last period.', 'Hidden for {ancRevisitDays.normal} after an ANC visit, or {ancRevisitDays.highRisk} if that visit was high-risk.']::varchar[],
     ARRAY['Days since last period', 'Days since due date (EDD)', 'Abortion recorded', 'Done today; days since the last visit of this workflow; last visit high-risk']::varchar[]),
    ('pnc', 'Postnatal care', 5,
     ARRAY['pncMother', 'rmnch_pnc_summary']::varchar[],
     ARRAY['rmnch_pnc_summary']::varchar[], ARRAY[]::varchar[],
     'PNC', 'rmnch', 'pncMother',
     '[{"key": "FIRST", "name": "PNC 1st visit"}, {"key": "FOLLOW_UP", "name": "PNC follow-up"}]'::jsonb,
     'rmnch', NULL,
     ARRAY['Shown only within {postnatalWindowDays} after delivery.', 'Hidden for the rest of the day after a PNC visit.']::varchar[],
     ARRAY['Delivery recorded; days since delivery', 'Done today; days since the last visit of this workflow; last visit high-risk']::varchar[]),
    ('child', 'Child health visit', 6,
     ARRAY['pncChild']::varchar[],
     ARRAY[]::varchar[], ARRAY[]::varchar[],
     'Child Health', 'rmnch', 'pncChild',
     NULL::jsonb,
     NULL, NULL,
     ARRAY['Under 42 days old: hidden for the rest of the day after a visit.', 'From 42 days old: after a visit, the next one cannot be opened for 15 days.', '{childVisitSchedule}']::varchar[],
     ARRAY[]::varchar[]),
    ('pregnancy-outcome', 'Pregnancy outcome', 7,
     ARRAY['pregnancyOutcome']::varchar[],
     ARRAY[]::varchar[], ARRAY[]::varchar[],
     'Pregnancy Outcome', 'pregnancyOutcome', NULL,
     NULL::jsonb,
     'pregnancyOutcome', NULL,
     ARRAY['Hidden if already done today.', 'Hidden within {postnatalWindowDays} after delivery.']::varchar[],
     ARRAY['Delivery recorded; days since delivery', 'Done today; days since the last visit of this workflow; last visit high-risk']::varchar[]),
    ('family-planning', 'Family planning', 8,
     ARRAY['family_planning']::varchar[],
     ARRAY[]::varchar[], ARRAY[]::varchar[],
     'Family Planning', 'family_planning', NULL,
     NULL::jsonb,
     'family_planning', NULL,
     ARRAY['Shown only for married members.', 'Hidden for 15 days after a family planning service.', 'Hidden while pregnant: {postnatalWindowDays} or more since the last period, with no delivery recorded.']::varchar[],
     ARRAY['Days since last period', 'Delivery recorded; days since delivery', 'Done today; days since the last visit of this workflow; last visit high-risk', 'Marital status']::varchar[]),
    ('ncd', 'NCD', 9,
     ARRAY['ncd', 'ncd_summary', 'enrollment']::varchar[],
     ARRAY['ncd_summary']::varchar[], ARRAY[]::varchar[],
     'NCD', 'ncd', NULL,
     '[{"key": "FIRST", "name": "NCD screening"}, {"key": "FOLLOW_UP", "name": "NCD follow-up assessment"}]'::jsonb,
     'ncd', NULL,
     ARRAY['At most 2 a day, at least 2 hours apart.']::varchar[],
     ARRAY['Visits today; hours since the last visit']::varchar[]),
    ('eye-care', 'Eye Care', 10,
     ARRAY['eye_care']::varchar[],
     ARRAY[]::varchar[], ARRAY[]::varchar[],
     'Eye Care', 'eye_care', NULL,
     NULL::jsonb,
     'eye_care', NULL,
     ARRAY['At most 2 a day.']::varchar[],
     ARRAY['Visits today; hours since the last visit']::varchar[]),
    ('cataract', 'Cataract', 11,
     ARRAY['cataract']::varchar[],
     ARRAY[]::varchar[], ARRAY['referralInformation']::varchar[],
     'Cataract', 'cataract', NULL,
     NULL::jsonb,
     'cataract', NULL,
     ARRAY['At most 2 a day.']::varchar[],
     ARRAY['Visits today; hours since the last visit']::varchar[]),
    ('communicable', 'Communicable diseases', 12,
     ARRAY['other_services']::varchar[],
     ARRAY[]::varchar[], ARRAY[]::varchar[],
     'Communicable Diseases', 'other_services', NULL,
     NULL::jsonb,
     'other_services', NULL,
     ARRAY['Hidden for the rest of the day after a visit.']::varchar[],
     ARRAY[]::varchar[])
) AS v (workflow_key, name, display_order, form_types, view_only_forms, view_only_sections, shown_as, tile_manifest,
        tile_label, visit_tabs, age_clinical_workflow, age_sub_module, app_rules, app_inputs)
WHERE NOT EXISTS (SELECT 1 FROM public.workflow_catalog c WHERE c.workflow_key = v.workflow_key AND c.is_deleted = false);
