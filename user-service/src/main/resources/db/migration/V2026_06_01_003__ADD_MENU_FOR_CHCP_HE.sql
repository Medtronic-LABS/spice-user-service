-- ============================
-- 1. Add Menu for CHCP role
-- ============================

INSERT INTO public.menu (role_name, menu, meta, meta_forms, json_display_values, created_by, updated_by, created_at,
                         updated_at, is_active, is_deleted, country_id, app_types)
VALUES ('CHCP',
        '[
{
    "name": "MY PATIENTS",
    "type": "main",
    "order": 1,
    "displayValue": "সেবা গ্রহীতা"
  },
  {
    "name": "DISPENSE",
    "type": "main",
    "order": 2,
    "displayValue": "বিতরণ"
  },
  {
    "name": "TELE SUPPORT",
    "type": "main",
    "order": 3,
    "displayValue": "টেলি সাপোর্ট"
  },
  {
    "name": "DASHBOARD",
    "type": "main",
    "order": 4,
    "displayValue": "ড্যাশবোর্ড"
  }
]',
        '{Symptoms,MedicalCompliance,Reasons,MetaData,DosageFrequency,DosageForm,unit,DosageFrequency,DosageForm,unit,Diagnosis,UnionFilter,VillageFilter}',
        NULL, NULL, 1, 1, '2026-03-26 11:34:04.208', '2026-03-26 11:34:04.208', true, false, 1, '{COMMUNITY}')
ON CONFLICT (role_name, country_id)
DO UPDATE
    SET
    menu = EXCLUDED.menu,
    meta = EXCLUDED.meta,
    meta_forms = EXCLUDED.meta_forms,
    json_display_values = EXCLUDED.json_display_values,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP,
    is_active = true,
    is_deleted = false,
    app_types = EXCLUDED.app_types;



-- ============================
-- 2. Add Menu for HE role
-- ============================

INSERT INTO public.menu (role_name, menu, meta, meta_forms, json_display_values, created_by, updated_by, created_at,
                         updated_at, is_active, is_deleted, country_id, app_types)
VALUES ('HE',
        '[{"name": "TELE SUPPORT", "type": "main", "order": 1, "displayValue": "টেলি সাপোর্ট"}]',
        NULL, NULL, NULL, 1, 1, '2026-03-26 11:34:04.208', '2026-03-26 11:34:04.208', true, false, 1, '{COMMUNITY}')
ON CONFLICT (role_name, country_id)
DO UPDATE
    SET
    menu = EXCLUDED.menu,
    meta = EXCLUDED.meta,
    meta_forms = EXCLUDED.meta_forms,
    json_display_values = EXCLUDED.json_display_values,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP,
    is_active = true,
    is_deleted = false,
    app_types = EXCLUDED.app_types;

