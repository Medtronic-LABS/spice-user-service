-- Keep exactly one household_member_registration form_meta row, aligned to dump canonical id=17.
-- This resolves duplicate form_type rows created by earlier seed/order combinations.

WITH canonical_source AS (
    SELECT
        fm.form_input,
        fm.created_by,
        fm.updated_by,
        fm.created_at,
        fm.updated_at,
        fm.app_types
    FROM public.form_meta fm
    WHERE lower(fm.form_type) = lower('household_member_registration')
    ORDER BY (fm.id = 17) DESC, fm.is_deleted ASC, fm.id ASC
    LIMIT 1
)
INSERT INTO public.form_meta (
    id, form_input, form_type, clinical_workflow_id, is_active, is_deleted,
    created_by, updated_by, created_at, updated_at, app_types
)
SELECT
    17,
    cs.form_input,
    'household_member_registration',
    NULL,
    true,
    false,
    cs.created_by,
    cs.updated_by,
    COALESCE(cs.created_at, CURRENT_TIMESTAMP),
    COALESCE(cs.updated_at, CURRENT_TIMESTAMP),
    COALESCE(cs.app_types, ARRAY['COMMUNITY']::varchar[])
FROM canonical_source cs
WHERE NOT EXISTS (
    SELECT 1
    FROM public.form_meta fm
    WHERE fm.id = 17
);

UPDATE public.form_meta
SET form_type = 'household_member_registration',
    clinical_workflow_id = NULL,
    is_active = true,
    is_deleted = false,
    app_types = ARRAY['COMMUNITY']::varchar[]
WHERE id = 17;

DELETE FROM public.form_meta
WHERE lower(form_type) = lower('household_member_registration')
  AND id <> 17;

