-- V2026_03_16_003__SYNC_UHIS_MENU.sql
-- Purpose: Sync menu table with UHIS database dump
-- (uhis_db_2026-03-16_01-00-01.dump) for Bangladesh.
-- Idempotent: Safe to run multiple times without creating duplicates.

-- SHASTIYA_KORMI menu for Bangladesh (insert if not exists)
WITH bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.menu
(role_name, menu, meta, meta_forms, created_by, updated_by,
 created_at, updated_at, is_active, is_deleted, country_id,
 app_types, json_display_values)
SELECT 
    'SHASTIYA_KORMI',
    '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 3, "displayValue": "সেবা গ্রহণকারীা"}]'::jsonb,
    ARRAY['Symptoms']::varchar[],
    NULL,
    NULL,
    NULL,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false,
    bd.country_id,
    ARRAY['COMMUNITY']::varchar[],
    NULL
FROM bd
WHERE NOT EXISTS (
    SELECT 1
    FROM public.menu m
    WHERE m.role_name = 'SHASTIYA_KORMI'
      AND m.country_id = bd.country_id
);

-- CHW menu for Bangladesh (update if exists with different menu content)
WITH bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
UPDATE public.menu
SET menu = '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 3, "displayValue": "সেবা গ্রহণকারীা"}]'::jsonb,
    meta = ARRAY['Symptoms']::varchar[],
    updated_at = CURRENT_TIMESTAMP
WHERE role_name = 'CHW'
  AND (country_id = (SELECT country_id FROM bd) OR country_id IS NULL);

-- PEER_SUPERVISOR menu (ensure Symptoms meta is set)
WITH bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
UPDATE public.menu
SET meta = ARRAY['Symptoms']::varchar[],
    updated_at = CURRENT_TIMESTAMP
WHERE role_name = 'PEER_SUPERVISOR'
  AND (country_id = (SELECT country_id FROM bd) OR country_id IS NULL);
