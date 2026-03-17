-- Align Bangladesh template clinical workflow master data with spice_uhis_db_v2.sql.
-- This ensures HF creation can select both COMMUNITY and NON_COMMUNITY workflows.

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
), template AS (
    SELECT *
    FROM (VALUES
        (
            4::BIGINT,
            'RMNCH'::VARCHAR,
            'clinical'::VARCHAR,
            'rmnch'::VARCHAR,
            2::BIGINT,
            '[{"gender":"male","maxAge":25,"minAge":0,"subModule":"childhoodVisit","moduleType":"assessment"},{"gender":"female","maxAge":25,"minAge":0,"subModule":"childhoodVisit","moduleType":"assessment"},{"gender":"female","maxAge":588,"minAge":168,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            NULL::VARCHAR[],
            NULL::jsonb,
            true
        ),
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
        (
            21::BIGINT,
            'NCD'::VARCHAR,
            'clinical'::VARCHAR,
            'ncd'::VARCHAR,
            11::BIGINT,
            '[{"gender":"male","maxAge":null,"minAge":null,"moduleType":"assessment"},{"gender":"female","maxAge":null,"minAge":null,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            NULL::VARCHAR[],
            '{"bn":"এনসিডি"}'::jsonb,
            true
        ),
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
        (
            100::BIGINT,
            'Family Planning'::VARCHAR,
            'clinical'::VARCHAR,
            'family_planning'::VARCHAR,
            6::BIGINT,
            '[{"gender":"female","minAge":168,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            NULL::VARCHAR[],
            '{"bn":"পরিবার পরিকল্পনা"}'::jsonb,
            true
        ),
        (
            101::BIGINT,
            'PW Profile'::VARCHAR,
            'clinical'::VARCHAR,
            'pwProfile'::VARCHAR,
            7::BIGINT,
            '[{"gender":"female","minAge":168,"moduleType":"assessment"}]'::jsonb,
            NULL::BIGINT,
            NULL::VARCHAR,
            ARRAY['COMMUNITY']::VARCHAR[],
            false,
            ARRAY[]::VARCHAR[],
            '{"bn":"গর্ভবতী প্রোফাইল"}'::jsonb,
            true
        ),
        (
            102::BIGINT,
            'Pregnency Outcome'::VARCHAR,
            'clinical'::VARCHAR,
            'pregnencyOutcome'::VARCHAR,
            10::BIGINT,
            '[{"gender":"female","minAge":168,"moduleType":"assessment"}]'::jsonb,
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
INSERT INTO public.clinical_workflow
    (id, name, module_type, workflow_name, display_order, conditions, country_id,
     created_by, updated_by, created_at, updated_at, is_active, is_deleted, group_name,
     app_types, is_read_only, view_screens, json_display_values, has_initial_value, display_values)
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
FROM template t
CROSS JOIN actor
ON CONFLICT (id) DO UPDATE
SET name = EXCLUDED.name,
    module_type = EXCLUDED.module_type,
    workflow_name = EXCLUDED.workflow_name,
    display_order = EXCLUDED.display_order,
    conditions = EXCLUDED.conditions,
    country_id = EXCLUDED.country_id,
    app_types = EXCLUDED.app_types,
    is_read_only = EXCLUDED.is_read_only,
    view_screens = EXCLUDED.view_screens,
    has_initial_value = EXCLUDED.has_initial_value,
    display_values = EXCLUDED.display_values,
    is_active = true,
    is_deleted = false,
    updated_by = EXCLUDED.updated_by,
    updated_at = CURRENT_TIMESTAMP;

SELECT setval(
    pg_get_serial_sequence('public.clinical_workflow', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.clinical_workflow), 1),
    true
);
