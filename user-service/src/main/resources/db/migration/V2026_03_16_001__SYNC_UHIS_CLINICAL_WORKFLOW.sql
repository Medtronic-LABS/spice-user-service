-- V2026_03_16_001__SYNC_UHIS_CLINICAL_WORKFLOW.sql
-- Purpose: Sync clinical_workflow table with UHIS database dump
-- (uhis_db_2026-03-16_01-00-01.dump) for Bangladesh.
-- Idempotent: Safe to run multiple times without creating duplicates.

-- Add display_values column if not exists (for older schemas)
ALTER TABLE IF EXISTS public.clinical_workflow
ADD COLUMN IF NOT EXISTS display_values JSONB;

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
), clinical_seed AS (
    SELECT *
    FROM (VALUES
        -- Diabetics (NON_COMMUNITY)
        (
            18::BIGINT,
            'Diabetics'::VARCHAR,
            'clinical'::VARCHAR,
            'glucoseLog'::VARCHAR,
            2::BIGINT,
            '[{"gender":"male","category":"ncd","groupName":"NCD","moduleType":"assessment"},{"gender":"female","category":"ncd","groupName":"NCD","moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            'ncd'::VARCHAR,
            ARRAY['NON_COMMUNITY']::VARCHAR[],
            true,
            NULL::VARCHAR[],
            NULL::jsonb,
            true
        ),
        -- Hypertension (NON_COMMUNITY)
        (
            19::BIGINT,
            'Hypertension'::VARCHAR,
            'clinical'::VARCHAR,
            'bpLog'::VARCHAR,
            1::BIGINT,
            '[{"gender":"male","category":"ncd","groupName":"NCD","moduleType":"assessment"},{"gender":"female","category":"ncd","groupName":"NCD","moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            'ncd'::VARCHAR,
            ARRAY['NON_COMMUNITY']::VARCHAR[],
            true,
            NULL::VARCHAR[],
            NULL::jsonb,
            true
        ),
        -- NCD (COMMUNITY)
        (
            21::BIGINT,
            'NCD'::VARCHAR,
            'clinical'::VARCHAR,
            'ncd'::VARCHAR,
            11::BIGINT,
            '[{"gender":"male","maxAge":1560,"minAge":360,"moduleType":"assessment"},{"gender":"female","maxAge":null,"minAge":null,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            NULL::VARCHAR[],
            '{"bn":"এনসিডি"}'::jsonb,
            true
        ),
        -- Eye Care (COMMUNITY)
        (
            22::BIGINT,
            'Eye Care'::VARCHAR,
            'clinical'::VARCHAR,
            'eye_care'::VARCHAR,
            12::BIGINT,
            '[{"gender":"male","maxAge":null,"minAge":null,"moduleType":"assessment"},{"gender":"female","maxAge":null,"minAge":null,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            NULL::VARCHAR[],
            '{"bn":"চোখের যত্ন"}'::jsonb,
            true
        ),
        -- Cataract (COMMUNITY)
        (
            23::BIGINT,
            'Cataract'::VARCHAR,
            'clinical'::VARCHAR,
            'cataract'::VARCHAR,
            13::BIGINT,
            '[{"gender":"male","maxAge":null,"minAge":null,"moduleType":"assessment"},{"gender":"female","maxAge":null,"minAge":null,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            NULL::VARCHAR[],
            '{"bn":"ছানি"}'::jsonb,
            true
        ),
        -- RMNCH (COMMUNITY)
        (
            4::BIGINT,
            'RMNCH'::VARCHAR,
            'clinical'::VARCHAR,
            'rmnch'::VARCHAR,
            2::BIGINT,
            '[{"gender":"male","maxAge":25,"minAge":0,"subModule":"childhoodVisit","moduleType":"assessment"},{"gender":"female","maxAge":25,"minAge":0,"subModule":"childhoodVisit","moduleType":"assessment"},{"gender":"female","maxAge":661,"minAge":168,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            NULL::VARCHAR[],
            NULL::jsonb,
            true
        ),
        -- Family Planning (COMMUNITY)
        (
            100::BIGINT,
            'Family Planning'::VARCHAR,
            'clinical'::VARCHAR,
            'family_planning'::VARCHAR,
            6::BIGINT,
            '[{"gender":"female","maxAge":661,"minAge":168,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            NULL::VARCHAR[],
            '{"bn":"পরিবার পরিকল্পনা"}'::jsonb,
            true
        ),
        -- PW Profile (COMMUNITY)
        (
            101::BIGINT,
            'PW Profile'::VARCHAR,
            'clinical'::VARCHAR,
            'pwProfile'::VARCHAR,
            7::BIGINT,
            '[{"gender":"female","maxAge":661,"minAge":168,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            ARRAY[]::VARCHAR[],
            '{"bn":"গর্ভবতী প্রোফাইল"}'::jsonb,
            true
        ),
        -- Pregnancy Outcome (COMMUNITY)
        (
            102::BIGINT,
            'Pregnancy Outcome'::VARCHAR,
            'clinical'::VARCHAR,
            'pregnancyOutcome'::VARCHAR,
            10::BIGINT,
            '[{"gender":"female","maxAge":661,"minAge":168,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            ARRAY[]::VARCHAR[],
            '{"bn":"গর্ভধারণের ফলাফল"}'::jsonb,
            true
        )
    ) AS t(
        id,
        name,
        module_type,
        workflow_name,
        display_order,
        conditions,
        country_id,
        group_name,
        app_types,
        is_read_only,
        view_screens,
        display_values,
        has_initial_value
    )
)
INSERT INTO public.clinical_workflow (
    id,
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
    t.id,
    t.name,
    t.module_type,
    t.workflow_name,
    t.display_order,
    t.conditions,
    t.country_id,
    actor.actor_id,
    actor.actor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false,
    t.group_name,
    t.app_types,
    t.is_read_only,
    t.view_screens,
    NULL,
    t.has_initial_value,
    t.display_values
FROM clinical_seed t
CROSS JOIN actor
ON CONFLICT (id) DO UPDATE
SET name             = EXCLUDED.name,
    module_type      = EXCLUDED.module_type,
    workflow_name    = EXCLUDED.workflow_name,
    display_order    = EXCLUDED.display_order,
    conditions       = EXCLUDED.conditions,
    country_id       = EXCLUDED.country_id,
    group_name       = EXCLUDED.group_name,
    app_types        = EXCLUDED.app_types,
    is_read_only     = EXCLUDED.is_read_only,
    view_screens     = EXCLUDED.view_screens,
    has_initial_value= EXCLUDED.has_initial_value,
    display_values   = EXCLUDED.display_values,
    is_active        = true,
    is_deleted       = false,
    updated_by       = EXCLUDED.updated_by,
    updated_at       = CURRENT_TIMESTAMP;

-- Reset sequence to max id
SELECT setval(
    pg_get_serial_sequence('public.clinical_workflow', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.clinical_workflow), 1),
    true
);
