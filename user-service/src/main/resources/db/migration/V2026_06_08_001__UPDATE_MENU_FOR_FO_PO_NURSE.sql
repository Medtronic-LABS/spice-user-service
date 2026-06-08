-- ============================
-- 1. Update Menu for FO role
-- ============================

UPDATE public.menu
SET menu = '[{"name": "DASHBOARD", "type": "main", "order": 1, "displayValue": "ড্যাশবোর্ড"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}]'::jsonb,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'FO'
  AND is_deleted = false;


-- ============================
-- 2. Update Menu for PO role
-- ============================

UPDATE public.menu
SET menu = '[{"name": "DASHBOARD", "type": "main", "order": 1, "displayValue": "ড্যাশবোর্ড"}, {"name": "MY PATIENTS", "type": "main", "order": 2, "displayValue": "আমার রোগীরা"}]'::jsonb,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'PO'
  AND is_deleted = false;


-- ============================
-- 3. Update Menu for NURSE role
-- ============================


UPDATE public.menu
SET menu = '[{"name": "CONFIRM DIAGNOSIS", "type": "main", "order": 2, "displayValue": "রোগ নিশ্চিতকরণ (নিবন্ধিত রোগী)"}, {"name": "MY PATIENTS", "type": "main", "order": 3, "displayValue": "আমার রোগীরা"}, {"name": "DISPENSE", "type": "main", "order": 4, "displayValue": "বিতরণ"}, {"name": "DASHBOARD", "type": "main", "order": 5, "displayValue": "ড্যাশবোর্ড"}]'::jsonb,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'NURSE'
  AND is_deleted = false;


-- ============================
-- 4. Update Menu for CHCP role
-- ============================

UPDATE public.menu
SET menu = '[{"name": "MY PATIENTS", "type": "main", "order": 1, "displayValue": "আমার রোগীরা"}, {"name": "DISPENSE", "type": "main", "order": 2, "displayValue": "বিতরণ"}, {"name": "TELE SUPPORT", "type": "main", "order": 3, "displayValue": "টেলি সাপোর্ট"}, {"name": "DASHBOARD", "type": "main", "order": 4, "displayValue": "ড্যাশবোর্ড"}]'::jsonb,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'CHCP'
  AND is_deleted = false;
