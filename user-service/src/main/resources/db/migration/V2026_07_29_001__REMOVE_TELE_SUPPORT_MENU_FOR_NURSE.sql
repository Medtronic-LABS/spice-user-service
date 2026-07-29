-- Remove TELE SUPPORT menu item for the NURSE role
UPDATE public.menu
SET menu = (
    SELECT COALESCE(jsonb_agg(elem ORDER BY (elem->>'order')::int), '[]'::jsonb)
    FROM jsonb_array_elements(menu) AS elem
    WHERE elem->>'name' <> 'TELE SUPPORT'
),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'NURSE'
  AND is_deleted = false
  AND menu @> '[{"name": "TELE SUPPORT"}]'::jsonb;
