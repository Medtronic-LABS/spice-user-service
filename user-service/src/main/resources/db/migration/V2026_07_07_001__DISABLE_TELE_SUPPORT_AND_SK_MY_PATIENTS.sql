-- Disable TELE SUPPORT for NURSE and CHCP (planned for later release)
UPDATE public.menu
SET menu = (
    SELECT COALESCE(jsonb_agg(elem ORDER BY (elem->>'order')::int), '[]'::jsonb)
    FROM jsonb_array_elements(menu) AS elem
    WHERE elem->>'name' <> 'TELE SUPPORT'
),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name IN ('NURSE', 'CHCP')
  AND is_deleted = false
  AND menu @> '[{"name": "TELE SUPPORT"}]'::jsonb;

-- Disable MY PATIENTS for SHASTIYA_KORMI (SK) (planned for later release)
UPDATE public.menu
SET menu = (
    SELECT COALESCE(jsonb_agg(elem ORDER BY (elem->>'order')::int), '[]'::jsonb)
    FROM jsonb_array_elements(menu) AS elem
    WHERE elem->>'name' <> 'MY PATIENTS'
),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'SHASTIYA_KORMI'
  AND is_deleted = false
  AND menu @> '[{"name": "MY PATIENTS"}]'::jsonb;
