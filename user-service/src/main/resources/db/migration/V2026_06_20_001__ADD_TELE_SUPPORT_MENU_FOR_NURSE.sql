-- ============================
-- Add TELE SUPPORT menu for NURSE role
-- ============================

UPDATE public.menu
SET menu = '[
  {
    "name": "CONFIRM DIAGNOSIS",
    "type": "main",
    "order": 2,
    "displayValue": "রোগ নিশ্চিতকরণ (নিবন্ধিত রোগী)"
  },
  {
    "name": "MY PATIENTS",
    "type": "main",
    "order": 3,
    "displayValue": "রোগীর তালিকা"
  },
  {
    "name": "DISPENSE",
    "type": "main",
    "order": 4,
    "displayValue": "বিতরণ"
  },
  {
    "name": "TELE SUPPORT",
    "type": "main",
    "order": 5,
    "displayValue": "টেলি সাপোর্ট"
  },
  {
    "name": "DASHBOARD",
    "type": "main",
    "order": 6,
    "displayValue": "ড্যাশবোর্ড"
  }
]'::jsonb,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE role_name = 'NURSE'
  AND is_deleted = false;
