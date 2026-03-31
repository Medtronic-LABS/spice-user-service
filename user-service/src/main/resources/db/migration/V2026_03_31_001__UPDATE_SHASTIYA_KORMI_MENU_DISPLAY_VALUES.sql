-- Update SHASTIYA_KORMI menu display values (Bangla labels)
UPDATE public.menu
SET menu = '[{"name": "HOUSEHOLDS", "type": "main", "order": 1, "displayValue": "খানার তালিকা"}, {"name": "DASHBOARD", "type": "main", "order": 2, "displayValue": "ড্যাশবোর্ড"}, {"name": "SERVICE RECIPIENT", "type": "main", "order": 3, "displayValue": "সেবা গ্রহীতা"}]'::jsonb
WHERE role_name = 'SHASTIYA_KORMI';
