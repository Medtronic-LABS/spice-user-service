-- V2026_08_25_000__ADD_OTHER_SERVICES_CLINICAL_WORKFLOW.sql
-- Purpose: Add "Other Services" workflow to clinical_workflow table.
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
    'Other Services',
    'clinical',
    'other_services',
    14::BIGINT,
    '[{"gender":"male","moduleType":"assessment","maxAge":null,"minAge":0},{"gender":"female","moduleType":"assessment","maxAge":null,"minAge":0},{"gender":"Other","moduleType":"assessment","maxAge":null,"minAge":0}]'::jsonb,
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
    SELECT 1 FROM public.clinical_workflow WHERE workflow_name = 'other_services'
);
