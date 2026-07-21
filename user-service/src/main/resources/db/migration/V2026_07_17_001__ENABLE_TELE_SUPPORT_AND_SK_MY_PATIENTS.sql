-- Enable TELE SUPPORT for NURSE and CHCP, and MY PATIENTS for SHASTIYA_KORMI (SK).
-- Only appends missing menu items; existing entries are left unchanged.

-- 1. Enable TELE SUPPORT for NURSE
UPDATE public.menu
SET menu = (
    SELECT COALESCE(jsonb_agg(elem ORDER BY (elem->>'order')::int), '[]'::jsonb)
    FROM (
        SELECT elem
        FROM jsonb_array_elements(menu) AS elem
        UNION ALL
        SELECT '{"name": "TELE SUPPORT", "type": "main", "order": 5, "displayValue": "টেলি সাপোর্ট"}'::jsonb
    ) AS combined(elem)
),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'NURSE'
  AND is_deleted = false
  AND NOT (menu @> '[{"name": "TELE SUPPORT"}]'::jsonb);

-- 2. Enable TELE SUPPORT for CHCP
UPDATE public.menu
SET menu = (
    SELECT COALESCE(jsonb_agg(elem ORDER BY (elem->>'order')::int), '[]'::jsonb)
    FROM (
        SELECT elem
        FROM jsonb_array_elements(menu) AS elem
        UNION ALL
        SELECT '{"name": "TELE SUPPORT", "type": "main", "order": 3, "displayValue": "টেলি সাপোর্ট"}'::jsonb
    ) AS combined(elem)
),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'CHCP'
  AND is_deleted = false
  AND NOT (menu @> '[{"name": "TELE SUPPORT"}]'::jsonb);

-- 3. Enable MY PATIENTS for SHASTIYA_KORMI (SK)
UPDATE public.menu
SET menu = (
    SELECT COALESCE(jsonb_agg(elem ORDER BY (elem->>'order')::int), '[]'::jsonb)
    FROM (
        SELECT elem
        FROM jsonb_array_elements(menu) AS elem
        UNION ALL
        SELECT '{"name": "MY PATIENTS", "type": "main", "order": 4, "displayValue": "রোগীর তালিকা"}'::jsonb
    ) AS combined(elem)
),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'SHASTIYA_KORMI'
  AND is_deleted = false
  AND NOT (menu @> '[{"name": "MY PATIENTS"}]'::jsonb);
