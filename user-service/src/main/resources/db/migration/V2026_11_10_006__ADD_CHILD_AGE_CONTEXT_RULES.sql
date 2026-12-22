-- UHIS-3411: gives the child visit form's age-banded fields a contextRule on ageMonths so an admin can edit the bands.
-- The values are the bands the app had built in (age in whole months), so nothing changes until someone edits one:
--   childFeedLast24Hrs <= 18 (configured visible, hidden over 18) | hrsBreastFed <= 3 | monthAdditionalFeedGiven 7-11
--   childBreastFeeding, additionalFood24Hrs, dewormingMedicine > 11 | receivedVaccine > 18
-- A field that already has a contextRule is left alone, so an admin edit survives a re-run. The row's updated_at moves so
-- handsets see a new form version. Idempotent.
WITH rules(field_id, rule) AS (
    VALUES
        ('childFeedLast24Hrs', '{"context":"ageMonths","lessThanOrEqual":18,"whenUnknown":"show"}'::jsonb),
        ('hrsBreastFed', '{"context":"ageMonths","lessThanOrEqual":3,"whenUnknown":"hide"}'::jsonb),
        ('monthAdditionalFeedGiven', '{"context":"ageMonths","greaterThan":6,"lessThanOrEqual":11,"whenUnknown":"hide"}'::jsonb),
        ('childBreastFeeding', '{"context":"ageMonths","greaterThan":11,"whenUnknown":"hide"}'::jsonb),
        ('additionalFood24Hrs', '{"context":"ageMonths","greaterThan":11,"whenUnknown":"hide"}'::jsonb),
        ('dewormingMedicine', '{"context":"ageMonths","greaterThan":11,"whenUnknown":"hide"}'::jsonb),
        ('receivedVaccine', '{"context":"ageMonths","greaterThan":18,"whenUnknown":"hide"}'::jsonb)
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
WHERE fm.form_type = 'pncChild'
  AND fm.is_deleted = false
  AND jsonb_typeof(fm.form_input::jsonb -> 'formLayout') = 'array'
  AND EXISTS (
      SELECT 1
      FROM jsonb_array_elements(fm.form_input::jsonb -> 'formLayout') AS e(entry)
      JOIN rules r ON r.field_id = e.entry ->> 'id'
      WHERE NOT (e.entry ? 'contextRule')
  );
