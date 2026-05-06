-- Update SHASTIYA_KORMI menu display, add my patients
UPDATE public.menu
SET menu = '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "খানার তালিকা"}, {"name": "DASHBOARD", "type": "main", "order": 2, "displayValue": "ড্যাশবোর্ড"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 3, "displayValue": "সেবা গ্রহীতা"}, {"name": "MY PATIENTS", "type": "main", "order": 4, "displayValue": "রোগীর তালিকা"}]'::jsonb
WHERE role_name = 'SHASTIYA_KORMI';
