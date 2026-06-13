-- Rename MY PATIENTS menu label: "আমার রোগীরা" -> "রোগীর তালিকা"
UPDATE public.menu
SET menu = (
    SELECT jsonb_agg(
        CASE
            WHEN elem->>'name' = 'MY PATIENTS'
            THEN jsonb_set(elem, '{displayValue}', '"রোগীর তালিকা"'::jsonb)
            ELSE elem
        END
        ORDER BY (elem->>'order')::int
    )
    FROM jsonb_array_elements(menu) AS elem
),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name IN ('PO', 'FO', 'NURSE', 'CHCP')
  AND is_deleted = false
  AND menu @> '[{"name": "MY PATIENTS"}]'::jsonb;
