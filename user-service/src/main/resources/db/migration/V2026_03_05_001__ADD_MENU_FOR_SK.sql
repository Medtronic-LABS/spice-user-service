-- Add menu for SHASTIYA_KORMI role

INSERT INTO public.menu
(role_name, menu, meta, meta_forms, created_by, updated_by, created_at, updated_at, is_active, is_deleted, country_id, app_types, json_display_values)
SELECT 
    'SHASTIYA_KORMI',
    '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, 
      {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}]'::jsonb,
    '{Symptoms}',
    NULL,
    NULL,
    NULL,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false,
    2,
    '{COMMUNITY}',
    NULL
WHERE NOT EXISTS (
    SELECT 1 
    FROM public.menu 
    WHERE role_name = 'SHASTIYA_KORMI'
      AND country_id = 2
);
