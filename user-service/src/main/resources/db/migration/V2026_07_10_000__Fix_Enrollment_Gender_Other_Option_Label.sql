-- Fix enrollment form's gender question: third option was plural "Others" while the
-- sibling options ("Male"/"Female") and every other form in this codebase (e.g.
-- household_member_registration) use singular "Other". Scoped replace() is used
-- instead of a full form_input re-paste because the column is VARCHAR (not
-- json/jsonb), so jsonb_set is not viable without a risky full-blob round-trip.
UPDATE public.form_meta
SET form_input = replace(replace(form_input, '"name": "Others"', '"name": "Other"'),
                          '"id": "Others"', '"id": "Other"'),
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE id = 106
  AND lower(form_type) = lower('enrollment')
  AND is_deleted = false
  AND form_input LIKE '%"id": "Others"%';
