-- Update menu column for SHASTIYA_KORMI role; insert if the row does not exist

INSERT INTO public.menu (role_name, menu, meta, is_active, is_deleted, app_types, created_at, updated_at)
SELECT
    'SHASTIYA_KORMI',
    '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}, {"name": "DASHBOARD", "type": "main", "order": 3, "displayValue": "ড্যাশবোর্ডকারীা"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 4, "displayValue": "সেবা গ্রহণকারীা"}]'::jsonb,
    ARRAY['Symptoms'],
    true,
    false,
    ARRAY['COMMUNITY'],
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM public.menu WHERE role_name = 'SHASTIYA_KORMI'
);

UPDATE public.menu
SET menu = '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}, {"name": "DASHBOARD", "type": "main", "order": 3, "displayValue": "ড্যাশবোর্ডকারীা"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 4, "displayValue": "সেবা গ্রহণকারীা"}]'::jsonb
WHERE role_name = 'SHASTIYA_KORMI';
