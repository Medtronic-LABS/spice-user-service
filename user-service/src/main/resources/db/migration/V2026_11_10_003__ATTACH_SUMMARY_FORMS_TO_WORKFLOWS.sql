-- UHIS-3407 (Configurability Phase 3, wave 3): attach the three summary forms to their clinical workflows.
--
-- ncd_summary, rmnch_anc_summary and rmnch_pnc_summary were added by V2026_11_10_001 with no clinical workflow, so
-- the form-data API (which returns forms by the workflows enabled for the user's facility) never sent them to a
-- handset. Attached to their workflow they are sent with it: the NCD summary with NCD, the ANC and PNC summaries with
-- RMNCH. The app reads them only for a form switched to the server and otherwise keeps its bundled copy.
--
-- A row that already has a workflow, and a database without that workflow, are left alone. Safe to re-run.
-- To undo: UPDATE public.form_meta SET clinical_workflow_id = NULL WHERE form_type IN ('ncd_summary', 'rmnch_anc_summary', 'rmnch_pnc_summary');
UPDATE public.form_meta f
SET clinical_workflow_id = w.id,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM (VALUES ('ncd_summary', 'ncd'), ('rmnch_anc_summary', 'rmnch'), ('rmnch_pnc_summary', 'rmnch')) AS v(form_type, workflow_name),
     LATERAL (
         SELECT id
         FROM public.clinical_workflow
         WHERE workflow_name = v.workflow_name
           AND is_deleted = false
         ORDER BY id
         LIMIT 1
     ) AS w
WHERE f.form_type = v.form_type
  AND f.is_deleted = false
  AND f.clinical_workflow_id IS NULL;

-- UHIS-3854: brings the server copies of six clinical forms in line with the forms in the app (release uhis-1.11.0).
-- The server copies were taken from the app on 10 Nov 2026 (V2026_11_10_000 and _001); the app was corrected after that.
-- Kept here, not in _000/_001, because scripts/form-baseline/generate_migration.py rewrites those two files.
-- Health workers use the app's copies today, so without this the corrections are lost once the app reads its forms from
-- the server, and version 1 in the Workflow Builder is not what is in production.
--   national ID (three registration forms): at most 17 characters, number input
--   number of living children (family planning): at most 19
--   Bangla wording: "Female", "Sterilization (F)" and the blisters question of other services
-- Not touched: the 'enrollment' row (not one of the forms copied from the app).
-- A value is changed only while it is still the old one, so an admin edit is kept. The row's updated_at moves so handsets
-- see a new form version. Idempotent.
WITH attribute_fixes(form_type, field_id, attribute, old_value, new_value) AS (
    VALUES
        ('household_member_registration', 'national_id', 'inputType', '96'::jsonb, '3'::jsonb),
        ('household_member_registration', 'national_id', 'maxLength', NULL::jsonb, '17'::jsonb),
        ('external_member_registration', 'national_id', 'inputType', '96'::jsonb, '3'::jsonb),
        ('external_member_registration', 'national_id', 'maxLength', NULL::jsonb, '17'::jsonb),
        ('registration', 'identityValue', 'inputType', '96'::jsonb, '3'::jsonb),
        ('registration', 'identityValue', 'maxLength', NULL::jsonb, '17'::jsonb),
        ('family_planning', 'numberOfLivingChildren', 'maxValue', NULL::jsonb, '19'::jsonb),
        ('other_services', 'osQ4BlistersRashes', 'titleCulture', '"শরীরের উপরে মেঘতা ফোসকাড়ি বা লাল লাল দাগ/গাঁটা আছে কিনা।"'::jsonb, '"শরীরের উপরে মেসতা ফুসকুড়ি বা লাল লাল দাগ/গাঁটা আছে কিনা।"'::jsonb)
),
option_fixes(form_type, field_id, option_id, old_text, new_text) AS (
    VALUES
        ('household_member_registration', 'gender', 'female', 'মহিলা', 'নারী'),
        ('external_member_registration', 'gender', 'female', 'মহিলা', 'নারী'),
        ('registration', 'gender', 'Female', 'মহিলা', 'নারী'),
        ('family_planning', 'familyPlanningMethods', 'sterilizationFemale', 'মহিলা বন্ধ্যাকরণ', 'নারী বন্ধ্যাকরণ'),
        ('pncMother', 'familyPlanningMethods', 'sterilizationFemale', 'মহিলা বন্ধ্যাকরণ', 'নারী বন্ধ্যাকরণ')
),
entries AS (
    SELECT fm.id AS form_id, fm.form_type, t.entry, t.ord
    FROM public.form_meta fm
    CROSS JOIN LATERAL jsonb_array_elements(fm.form_input::jsonb -> 'formLayout') WITH ORDINALITY AS t(entry, ord)
    WHERE fm.is_deleted = false
      AND fm.form_type IN (SELECT form_type FROM attribute_fixes UNION SELECT form_type FROM option_fixes)
),
with_attributes AS (
    SELECT e.form_id, e.form_type, e.ord, e.entry AS old_entry,
           e.entry || COALESCE((
               SELECT jsonb_object_agg(a.attribute, a.new_value)
               FROM attribute_fixes a
               WHERE a.form_type = e.form_type
                 AND a.field_id = e.entry ->> 'id'
                 AND NULLIF(e.entry -> a.attribute, 'null'::jsonb) IS NOT DISTINCT FROM a.old_value
           ), '{}'::jsonb) AS entry
    FROM entries e
),
fixed AS (
    SELECT w.form_id, w.ord, w.old_entry,
           CASE
               WHEN EXISTS (SELECT 1 FROM option_fixes o WHERE o.form_type = w.form_type AND o.field_id = w.entry ->> 'id')
                    AND jsonb_typeof(w.entry -> 'optionsList') = 'array'
                    AND jsonb_array_length(w.entry -> 'optionsList') > 0
               THEN jsonb_set(w.entry, '{optionsList}', (
                   SELECT jsonb_agg(
                              CASE
                                  WHEN o.new_text IS NOT NULL
                                      THEN x.choice || jsonb_build_object('cultureValue', o.new_text)
                                  ELSE x.choice
                              END
                              ORDER BY x.pos)
                   FROM jsonb_array_elements(w.entry -> 'optionsList') WITH ORDINALITY AS x(choice, pos)
                   LEFT JOIN option_fixes o ON o.form_type = w.form_type
                       AND o.field_id = w.entry ->> 'id'
                       AND o.option_id = x.choice ->> 'id'
                       AND o.old_text = x.choice ->> 'cultureValue'
               ))
               ELSE w.entry
           END AS entry
    FROM with_attributes w
),
layouts AS (
    SELECT form_id, jsonb_agg(entry ORDER BY ord) AS layout
    FROM fixed
    GROUP BY form_id
    HAVING bool_or(entry IS DISTINCT FROM old_entry)
)
UPDATE public.form_meta fm
SET form_input = jsonb_set(fm.form_input::jsonb, '{formLayout}', l.layout)::text,
    updated_at = CURRENT_TIMESTAMP
FROM layouts l
WHERE fm.id = l.form_id;
