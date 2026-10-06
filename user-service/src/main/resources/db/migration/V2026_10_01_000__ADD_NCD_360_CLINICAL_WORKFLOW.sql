-- V2026_10_01_000__ADD_NCD_360_CLINICAL_WORKFLOW.sql
-- Purpose: Add "NCD 360" workflow to clinical_workflow table (UHIS-2512).
-- It is a facility classification, selected per health facility on the Workflows step:
-- linked = NCD-360 facility, not linked = Non-NCD 360 facility.
-- conditions is NULL so the mobile app never renders it as an assessment tile, and
-- is_read_only is false so web does not force it on for every COMMUNITY facility.
-- Idempotent: Safe to run multiple times without creating duplicates.

WITH actor AS (
    SELECT COALESCE(
        (
            SELECT id
            FROM public."user"
            WHERE lower(username) = lower('superuser@test.com')
              AND is_deleted = false
            ORDER BY id
            LIMIT 1
        ),
        1
    ) AS actor_id
)
INSERT INTO public.clinical_workflow (
    name,
    module_type,
    workflow_name,
    display_order,
    conditions,
    country_id,
    created_by,
    updated_by,
    created_at,
    updated_at,
    is_active,
    is_deleted,
    group_name,
    app_types,
    is_read_only,
    view_screens,
    json_display_values,
    has_initial_value,
    display_values
)
SELECT
    'NCD 360',
    'clinical',
    'ncd_360',
    15::BIGINT,
    NULL::jsonb,
    NULL::BIGINT,
    actor.actor_id,
    actor.actor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false,
    NULL::VARCHAR,
    ARRAY['COMMUNITY']::VARCHAR[],
    false,
    NULL::VARCHAR[],
    NULL,
    true,
    NULL::jsonb
FROM actor
WHERE NOT EXISTS (
    SELECT 1 FROM public.clinical_workflow WHERE workflow_name = 'ncd_360'
);
