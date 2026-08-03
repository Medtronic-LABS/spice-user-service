-- ============================
-- 1. Add Menu for TECHNICAL_TELECOUNSELOR role
-- ============================

INSERT INTO public.menu (role_name, menu, meta, meta_forms, json_display_values, created_by, updated_by, created_at,
                         updated_at, is_active, is_deleted, country_id, app_types)
VALUES ('TECHNICAL_TELECOUNSELOR',
        '[{"name": "TELE SUPPORT", "type": "main", "order": 1, "displayValue": "টেলি সাপোর্ট"}]',
        NULL, NULL, NULL, 1, 1, '2026-08-03 00:00:00.000', '2026-08-03 00:00:00.000', true, false, 1, '{COMMUNITY}')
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
-- 2. Add Menu for NON_TECHNICAL_TELECOUNSELOR role
-- ============================

INSERT INTO public.menu (role_name, menu, meta, meta_forms, json_display_values, created_by, updated_by, created_at,
                         updated_at, is_active, is_deleted, country_id, app_types)
VALUES ('NON_TECHNICAL_TELECOUNSELOR',
        '[{"name": "TELE SUPPORT", "type": "main", "order": 1, "displayValue": "টেলি সাপোর্ট"}]',
        NULL, NULL, NULL, 1, 1, '2026-08-03 00:00:00.000', '2026-08-03 00:00:00.000', true, false, 1, '{COMMUNITY}')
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
