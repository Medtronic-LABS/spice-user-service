-- UHIS-3832 (Workflow Builder V1, Step 2 visit tabs): marks the questions that the app shows on one visit only.
--
-- ANC, PNC (mother) and NCD use one form for every visit; the app hides some questions after the 1st visit, or before it,
-- in its own code (AssessmentRMNCHFragment, NCDAssessmentFragment). The PRD keeps those rules in the app in V1 (4.2,
-- out of scope #5) and asks for visit tabs in the builder (UC-04) and the visit in Translations (UC-05). So the builder
-- needs to know each question's visit: this adds "visit": "FIRST" or "FOLLOW_UP" to those questions, copied from the
-- app code. Every other question is asked on every visit and gets no mark.
--
-- The app does not read the mark (it reads forms into its own model and skips unknown keys), so nothing changes for
-- health workers. The builder's edit policy keeps the mark as it is. The tab names are in the builder's workflow list
-- (spice-service WorkflowCatalog, visitTabs).
--
-- Only a question without a mark is changed, so an existing mark is kept. updated_at is not moved: phones do not need
-- the form again for a key they ignore. Safe to re-run.
-- To undo: remove the "visit" key from the formLayout entries of anc, pncMother and ncd.
WITH marks(form_type, field_id, visit) AS (
    VALUES
        -- ANC: AssessmentRMNCHFragment.updateANCConditionalFieldVisibility
        ('anc', 'height', 'FIRST'),
        ('anc', 'bmi', 'FIRST'),
        ('anc', 'previousPregnancyComplications', 'FIRST'),
        -- PNC mother: AssessmentRMNCHFragment.managePncFormBasedOnPregnancyDetail
        ('pncMother', 'parity', 'FIRST'),
        ('pncMother', 'livingChildren', 'FIRST'),
        ('pncMother', 'htnPatient', 'FIRST'),
        ('pncMother', 'eclampsia', 'FIRST'),
        ('pncMother', 'dmPatient', 'FIRST'),
        ('pncMother', 'gdmPatient', 'FIRST'),
        -- NCD: NCDAssessmentFragment.onRenderingComplete
        ('ncd', 'diagnosedBP', 'FIRST'),
        ('ncd', 'diagnosedGlucose', 'FIRST'),
        ('ncd', 'isRegularSmoker', 'FIRST'),
        ('ncd', 'ncdSymptomsMedication', 'FOLLOW_UP')
),
entries AS (
    SELECT fm.id AS form_id, t.entry AS old_entry, t.ord,
           CASE
               WHEN m.visit IS NOT NULL AND NOT (t.entry ? 'visit')
                   THEN t.entry || jsonb_build_object('visit', m.visit)
               ELSE t.entry
           END AS entry
    FROM public.form_meta fm
    CROSS JOIN LATERAL jsonb_array_elements(fm.form_input::jsonb -> 'formLayout') WITH ORDINALITY AS t(entry, ord)
    LEFT JOIN marks m ON m.form_type = fm.form_type AND m.field_id = t.entry ->> 'id'
    WHERE fm.is_deleted = false
      AND fm.form_type IN (SELECT form_type FROM marks)
),
layouts AS (
    SELECT form_id, jsonb_agg(entry ORDER BY ord) AS layout
    FROM entries
    GROUP BY form_id
    HAVING bool_or(entry IS DISTINCT FROM old_entry)
)
UPDATE public.form_meta fm
SET form_input = jsonb_set(fm.form_input::jsonb, '{formLayout}', l.layout)::text
FROM layouts l
WHERE fm.id = l.form_id;
