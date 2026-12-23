-- UHIS-3411: gives the ANC form's gestational-age show/hide fields a contextRule so an admin can edit the weeks in the
-- form builder. The values are the rules the app had built in, so nothing changes until someone edits one:
--   edema >= 12 | fundalHeight >= 24 | ultrasound, ancFromMedicalDoctor >= 28 | folic acid <= 12 (unknown: shown)
--   IFA and calcium > 12 (unknown: shown) | danger signs 12 <= 12 (unknown: shown), 13-27 and 28-40 (unknown: hidden)
-- A field that already has a contextRule is left alone, so an admin edit survives a re-run. Fields that are not in the
-- form (folicAcidProvided, ifaProvided, calciumProvided) are skipped. The row's updated_at moves so handsets see a new
-- form version. Idempotent.
WITH rules(field_id, rule) AS (
    VALUES
        ('edema', '{"context":"gestationalWeeks","greaterThanOrEqual":12,"whenUnknown":"hide"}'::jsonb),
        ('fundalHeight', '{"context":"gestationalWeeks","greaterThanOrEqual":24,"whenUnknown":"hide"}'::jsonb),
        ('ultrasound', '{"context":"gestationalWeeks","greaterThanOrEqual":28,"whenUnknown":"hide"}'::jsonb),
        ('ancFromMedicalDoctor', '{"context":"gestationalWeeks","greaterThanOrEqual":28,"whenUnknown":"hide"}'::jsonb),
        ('folicAcidTablets', '{"context":"gestationalWeeks","lessThanOrEqual":12,"whenUnknown":"show"}'::jsonb),
        ('folicAcidTotalConsumed', '{"context":"gestationalWeeks","lessThanOrEqual":12,"whenUnknown":"show"}'::jsonb),
        ('folicAcidProvided', '{"context":"gestationalWeeks","lessThanOrEqual":12,"whenUnknown":"show"}'::jsonb),
        ('ifaTablets', '{"context":"gestationalWeeks","greaterThan":12,"whenUnknown":"show"}'::jsonb),
        ('ifaTotalConsumed', '{"context":"gestationalWeeks","greaterThan":12,"whenUnknown":"show"}'::jsonb),
        ('ifaProvided', '{"context":"gestationalWeeks","greaterThan":12,"whenUnknown":"show"}'::jsonb),
        ('calciumTablets', '{"context":"gestationalWeeks","greaterThan":12,"whenUnknown":"show"}'::jsonb),
        ('calciumTotalConsumed', '{"context":"gestationalWeeks","greaterThan":12,"whenUnknown":"show"}'::jsonb),
        ('calciumProvided', '{"context":"gestationalWeeks","greaterThan":12,"whenUnknown":"show"}'::jsonb),
        ('dangerSignsExperienced12', '{"context":"gestationalWeeks","lessThanOrEqual":12,"whenUnknown":"show"}'::jsonb),
        ('dangerSignsExperienced13To27', '{"context":"gestationalWeeks","greaterThanOrEqual":13,"lessThanOrEqual":27,"whenUnknown":"hide"}'::jsonb),
        ('dangerSignsExperienced28To40', '{"context":"gestationalWeeks","greaterThanOrEqual":28,"lessThanOrEqual":40,"whenUnknown":"hide"}'::jsonb)
)
UPDATE public.form_meta fm
SET form_input = jsonb_set(
        fm.form_input::jsonb,
        '{formLayout}',
        (
            SELECT jsonb_agg(
                       CASE
                           WHEN r.field_id IS NOT NULL AND NOT (t.entry ? 'contextRule')
                               THEN t.entry || jsonb_build_object('contextRule', r.rule)
                           ELSE t.entry
                       END
                       ORDER BY t.ord)
            FROM jsonb_array_elements(fm.form_input::jsonb -> 'formLayout') WITH ORDINALITY AS t(entry, ord)
            LEFT JOIN rules r ON r.field_id = t.entry ->> 'id'
        )
    )::text,
    updated_at = CURRENT_TIMESTAMP
WHERE fm.form_type = 'anc'
  AND fm.is_deleted = false
  AND jsonb_typeof(fm.form_input::jsonb -> 'formLayout') = 'array'
  AND EXISTS (
      SELECT 1
      FROM jsonb_array_elements(fm.form_input::jsonb -> 'formLayout') AS e(entry)
      JOIN rules r ON r.field_id = e.entry ->> 'id'
      WHERE NOT (e.entry ? 'contextRule')
  );
