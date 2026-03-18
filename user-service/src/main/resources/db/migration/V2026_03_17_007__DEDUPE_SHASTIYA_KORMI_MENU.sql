-- Keep exactly one SHASTIYA_KORMI menu row, aligned to dump canonical id=16.
-- Country is resolved by name ('Bangladesh') to avoid hard-coded country_id coupling.

WITH bangladesh AS (
    SELECT c.id AS country_id
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
), payload AS (
    SELECT
        16::bigint AS id,
        'SHASTIYA_KORMI'::varchar AS role_name,
        '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 3, "displayValue": "সেবা গ্রহণকারীা"}]'::jsonb AS menu,
        ARRAY['Symptoms']::varchar[] AS meta,
        NULL::varchar[] AS meta_forms,
        true AS is_active,
        false AS is_deleted,
        '2024-02-06 19:32:16.837+00'::timestamptz AS created_at,
        '2024-02-06 19:32:16.837+00'::timestamptz AS updated_at,
        ARRAY['COMMUNITY']::varchar[] AS app_types,
        NULL::jsonb AS json_display_values,
        b.country_id
    FROM bangladesh b
)
UPDATE public.menu m
SET role_name = p.role_name,
    menu = p.menu,
    meta = p.meta,
    meta_forms = p.meta_forms,
    is_active = p.is_active,
    is_deleted = p.is_deleted,
    country_id = p.country_id,
    app_types = p.app_types,
    json_display_values = p.json_display_values,
    created_at = p.created_at,
    updated_at = p.updated_at
FROM payload p
WHERE m.id = p.id;

WITH bangladesh AS (
    SELECT c.id AS country_id
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
), payload AS (
    SELECT
        16::bigint AS id,
        'SHASTIYA_KORMI'::varchar AS role_name,
        '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 3, "displayValue": "সেবা গ্রহণকারীা"}]'::jsonb AS menu,
        ARRAY['Symptoms']::varchar[] AS meta,
        NULL::varchar[] AS meta_forms,
        true AS is_active,
        false AS is_deleted,
        '2024-02-06 19:32:16.837+00'::timestamptz AS created_at,
        '2024-02-06 19:32:16.837+00'::timestamptz AS updated_at,
        ARRAY['COMMUNITY']::varchar[] AS app_types,
        NULL::jsonb AS json_display_values,
        b.country_id
    FROM bangladesh b
)
INSERT INTO public.menu (
    id, role_name, menu, meta, meta_forms, created_by, updated_by,
    created_at, updated_at, is_active, is_deleted, country_id, app_types, json_display_values
)
SELECT
    p.id, p.role_name, p.menu, p.meta, p.meta_forms, NULL, NULL,
    p.created_at, p.updated_at, p.is_active, p.is_deleted, p.country_id, p.app_types, p.json_display_values
FROM payload p
WHERE NOT EXISTS (
    SELECT 1
    FROM public.menu m
    WHERE m.id = p.id
);

DELETE FROM public.menu
WHERE lower(role_name) = lower('SHASTIYA_KORMI')
  AND id <> 16
  AND EXISTS (
      SELECT 1
      FROM public.country c
      WHERE lower(c.name) = lower('Bangladesh')
        AND c.is_deleted = false
  );
