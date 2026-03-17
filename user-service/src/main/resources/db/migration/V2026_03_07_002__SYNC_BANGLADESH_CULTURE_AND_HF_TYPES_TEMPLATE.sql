-- Align Bangladesh template language dropdown master data with spice_uhis_db_v2.sql.
-- health_facility_type seeding is centralized in:
-- V2026_02_04_000_1__CREATE_BANGLADESH_TEMPLATE_MASTER_DATA.sql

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
        (1, 'English', 'en', ARRAY['COMMUNITY']::varchar[]),
        (2, 'বাংলা (Bangla)', 'bn', ARRAY['COMMUNITY']::varchar[])
    ) AS t(id, name, code, app_types)
)
INSERT INTO public.culture
    (id, name, code, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types)
SELECT
    t.id,
    t.name,
    t.code,
    true,
    false,
    actor.actor_id,
    actor.actor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    t.app_types
FROM template t
CROSS JOIN actor
ON CONFLICT (id) DO UPDATE
SET name = EXCLUDED.name,
    code = EXCLUDED.code,
    app_types = EXCLUDED.app_types,
    is_active = true,
    is_deleted = false,
    updated_by = EXCLUDED.updated_by,
    updated_at = CURRENT_TIMESTAMP;

SELECT setval(
    pg_get_serial_sequence('public.culture', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.culture), 1),
    true
);
