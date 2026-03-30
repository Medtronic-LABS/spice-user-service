-- Update menu column for SHASTIYA_KORMI role with revised values
UPDATE public.menu
SET menu = '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "গৃহস্থালিসমূহ"}, {"name": "DASHBOARD", "type": "main", "order": 2, "displayValue": "ড্যাশবোর্ডকারীা"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 3, "displayValue": "সেবা গ্রহণকারীা"}]'::jsonb
WHERE role_name = 'SHASTIYA_KORMI';
