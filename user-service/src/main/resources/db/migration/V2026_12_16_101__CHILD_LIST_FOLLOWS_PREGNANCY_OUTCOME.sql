-- Workflow Builder V1, PRD UC-09 "Workflow -> linked items mapping": Pregnancy Outcome's service recipient is the
-- Child List (under-2) (Selva, UHIS-3825, 16 Dec 2026).
--
-- The app shows a Services list while any enabled workflow's manifest lists it in "listFilters" for the user's role.
-- The Child List was listed by RMNCH, with no checkbox for it. It moves to Pregnancy Outcome:
--   1. RMNCH no longer lists CHILDREN_UNDER_TWO_YEARS.
--   2. Pregnancy Outcome lists it, for SK (as RMNCH did), and gets the linked item "Pregnancy outcome" (type SERVICE),
--      so Edit Health Facility shows a "Pregnancy outcome" checkbox under Service recipient. Ticked (the default), SKs
--      see the Child List as today; unticked, that facility's SKs do not.
-- Every facility has both workflows on today (local and QA), so no SK loses the list when this runs.
-- listFilters are sent to phones, so manifest_version goes up by one for each changed manifest; phones get it at their
-- next settings download. Each step changes a manifest only when it is not done yet, so a rerun changes nothing.

-- 1. RMNCH: drop the Child List.
UPDATE public.clinical_workflow_manifest m
SET manifest         = jsonb_set(m.manifest, '{listFilters}', (
        SELECT COALESCE(jsonb_agg(f ORDER BY ord), '[]'::jsonb)
        FROM jsonb_array_elements(m.manifest -> 'listFilters') WITH ORDINALITY AS t(f, ord)
        WHERE f <> '"CHILDREN_UNDER_TWO_YEARS"'::jsonb)),
    manifest_version = COALESCE(m.manifest_version, 0) + 1,
    updated_by       = 1,
    updated_at       = CURRENT_TIMESTAMP
WHERE m.manifest ->> 'slug' = 'rmnch'
  AND m.is_deleted = false
  AND jsonb_typeof(m.manifest -> 'listFilters') = 'array'
  AND m.manifest -> 'listFilters' @> '["CHILDREN_UNDER_TWO_YEARS"]'::jsonb
  AND EXISTS (SELECT 1 FROM public.clinical_workflow_manifest p
              WHERE p.manifest ->> 'slug' = 'pregnancyOutcome' AND p.is_deleted = false);

-- 2. Pregnancy Outcome: list it for SK, with its facility checkbox.
UPDATE public.clinical_workflow_manifest m
SET manifest         = jsonb_set(jsonb_set(jsonb_set(m.manifest,
        '{listFilters}', COALESCE(m.manifest -> 'listFilters', '[]'::jsonb) || '["CHILDREN_UNDER_TWO_YEARS"]'::jsonb),
        '{roles,listFilters}', CASE
            WHEN COALESCE(m.manifest -> 'roles' -> 'listFilters', '[]'::jsonb) @> '["SK"]'::jsonb
                THEN m.manifest -> 'roles' -> 'listFilters'
            ELSE COALESCE(m.manifest -> 'roles' -> 'listFilters', '[]'::jsonb) || '["SK"]'::jsonb END),
        '{linkedItems}', COALESCE(m.manifest -> 'linkedItems', '[]'::jsonb)
            || '[{"key":"pregnancyOutcome.service","type":"SERVICE","name":"Pregnancy outcome","ids":["CHILDREN_UNDER_TWO_YEARS"]}]'::jsonb),
    manifest_version = COALESCE(m.manifest_version, 0) + 1,
    updated_by       = 1,
    updated_at       = CURRENT_TIMESTAMP
WHERE m.manifest ->> 'slug' = 'pregnancyOutcome'
  AND m.is_deleted = false
  AND m.manifest ? 'roles'
  AND NOT COALESCE(m.manifest -> 'listFilters', '[]'::jsonb) @> '["CHILDREN_UNDER_TWO_YEARS"]'::jsonb;
