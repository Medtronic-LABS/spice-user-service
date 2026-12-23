-- Workflow Builder V1: the Child List move of V2026_12_16_101 (RMNCH -> Pregnancy Outcome) applies only while the
-- Workflow Builder is on (CONFIG_VERSION_ENABLED). With the builder off, phones get the lists as before the builder.
--
-- How: the moved values go into a server-only "whenBuilderOn" block of each manifest; spice-service uses that block
-- in place of the manifest's own values only while the builder is on, and never sends it to phones
-- (FacilityManifestFilter). The plain values go back to what they were before V2026_12_16_101:
--   1. RMNCH lists CHILDREN_UNDER_TWO_YEARS again (first, as seeded); whenBuilderOn.listFilters = the list without it.
--   2. Pregnancy Outcome lists nothing again; whenBuilderOn.listFilters = ["CHILDREN_UNDER_TWO_YEARS"].
--      Its "Pregnancy outcome" service item (Edit Health Facility checkbox) and roles stay: they only matter with the
--      builder on, and with an empty list there is nothing for the SK role to see.
-- With the builder on, phones get exactly what they got after V2026_12_16_101.
-- listFilters are sent to phones, so manifest_version goes up by one for each changed manifest.
-- Each step runs only on a manifest that V2026_12_16_101 changed and that has no whenBuilderOn yet, so a rerun
-- changes nothing.

-- 1. RMNCH.
UPDATE public.clinical_workflow_manifest m
SET manifest         = jsonb_set(
        m.manifest || jsonb_build_object('whenBuilderOn', jsonb_build_object('listFilters', m.manifest -> 'listFilters')),
        '{listFilters}', '["CHILDREN_UNDER_TWO_YEARS"]'::jsonb || (m.manifest -> 'listFilters')),
    manifest_version = COALESCE(m.manifest_version, 0) + 1,
    updated_by       = 1,
    updated_at       = CURRENT_TIMESTAMP
WHERE m.manifest ->> 'slug' = 'rmnch'
  AND m.is_deleted = false
  AND NOT m.manifest ? 'whenBuilderOn'
  AND jsonb_typeof(m.manifest -> 'listFilters') = 'array'
  AND NOT m.manifest -> 'listFilters' @> '["CHILDREN_UNDER_TWO_YEARS"]'::jsonb
  AND EXISTS (SELECT 1 FROM public.clinical_workflow_manifest p
              WHERE p.manifest ->> 'slug' = 'pregnancyOutcome' AND p.is_deleted = false
                AND p.manifest -> 'listFilters' @> '["CHILDREN_UNDER_TWO_YEARS"]'::jsonb);

-- 2. Pregnancy Outcome.
UPDATE public.clinical_workflow_manifest m
SET manifest         = jsonb_set(
        m.manifest || jsonb_build_object('whenBuilderOn', jsonb_build_object('listFilters', m.manifest -> 'listFilters')),
        '{listFilters}', (
            SELECT COALESCE(jsonb_agg(f ORDER BY ord), '[]'::jsonb)
            FROM jsonb_array_elements(m.manifest -> 'listFilters') WITH ORDINALITY AS t(f, ord)
            WHERE f <> '"CHILDREN_UNDER_TWO_YEARS"'::jsonb)),
    manifest_version = COALESCE(m.manifest_version, 0) + 1,
    updated_by       = 1,
    updated_at       = CURRENT_TIMESTAMP
WHERE m.manifest ->> 'slug' = 'pregnancyOutcome'
  AND m.is_deleted = false
  AND NOT m.manifest ? 'whenBuilderOn'
  AND jsonb_typeof(m.manifest -> 'listFilters') = 'array'
  AND m.manifest -> 'listFilters' @> '["CHILDREN_UNDER_TWO_YEARS"]'::jsonb;
