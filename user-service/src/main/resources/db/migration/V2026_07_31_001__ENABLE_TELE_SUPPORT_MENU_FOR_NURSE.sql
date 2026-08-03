-- Enable TELE SUPPORT menu item for the NURSE role
-- Only appends the menu item if it is missing; existing entries are left unchanged.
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
