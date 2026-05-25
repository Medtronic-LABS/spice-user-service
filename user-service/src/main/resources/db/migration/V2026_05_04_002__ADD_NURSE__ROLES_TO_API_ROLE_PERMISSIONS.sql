-- ================================================================
-- 0. Remove duplicate rows before unique constraint
--    (duplicates from V2024_07_16__REGION.sql)
-- ================================================================
DELETE FROM public.api_role_permission a
    USING public.api_role_permission b
WHERE a.id > b.id
  AND a.api = b.api
  AND a.service_name = b.service_name
  AND a."method" = b."method";

-- ================================================================
-- 1. Add NURSE role to all listed APIs (where not already present)
-- ================================================================
ALTER TABLE public.api_role_permission
    ADD CONSTRAINT uq_api_role_permission
        UNIQUE (api, service_name, "method");


INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES

-- ADMIN_SERVICE
('GET', '/data/division-list/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('GET', '/data/get-country/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/healthfacility/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/district/villages-list', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/villages-by-ids', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/district/sub-villages-list', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/data/districts-by-ids/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/data/chiefdoms-by-ids/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/region-customization/static-data/get-list/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/country-customization/static-data/get-list/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/workflow-customization/static-data/get-list', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/healthfacility/chiefdom-list/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/clinical-workflow/get-workflows', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/healthfacility/villages/id', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/healthfacility/country-list/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/sub-villages-by-village-ids', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/data/districts/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/data/chiefdoms/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/program/get-by-healthfacility-ids', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/data/villages/*', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/clinical-workflow/get-all-workflows', ARRAY['NURSE'], 'API_PERMISSION', 'ADMIN_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),

-- FHIR_MAPPER_SERVICE
('POST', '/patient/search', ARRAY['NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/list', ARRAY['NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/validate-identifier', ARRAY['NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/validate-duplicate-nudge', ARRAY['NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/register', ARRAY['NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),

-- SPICE_SERVICE
('POST', '/static-data/meta-data/tb', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/static-data/meta-data', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/validate-qr-code', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/validate-duplicate-nudge', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/enrollment', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/static-data/ncd-medical-review', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/devicedetails', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/search', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/list', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/static-data/user-data', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/static-data/form-data', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/patient/register', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/static-data/app-version', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/user/user-villages/*', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
('POST', '/user/peer-supervisor/*', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)

    ON CONFLICT (api, service_name, "method")
DO UPDATE
           SET
               roles = CASE
           WHEN NOT ('NURSE' = ANY(COALESCE(api_role_permission.roles, ARRAY[]::VARCHAR[])))
           THEN array_append(api_role_permission.roles, 'NURSE')
           ELSE api_role_permission.roles
END,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1;

-- ============================
-- 1. Add Menu for NURSE role
-- ============================
ALTER TABLE public.menu
    ADD CONSTRAINT uq_menu_role_country
        UNIQUE (role_name, country_id);

INSERT INTO public.menu (role_name, menu, meta, meta_forms, json_display_values, created_by, updated_by, created_at,
                         updated_at, is_active, is_deleted, country_id, app_types)
VALUES ('NURSE',
        '[{"name": "REGISTRATION", "type": "main", "order": 2, "displayValue": "রেজিস্ট্রেশন"}, {"name": "MY PATIENTS", "type": "main", "order": 3, "displayValue": "সেবা গ্রহীতা"}, {"name": "DISPENSE", "type": "main", "order": 4, "displayValue": "বিতরণ"}, {"name": "DASHBOARD", "type": "main", "order": 5, "displayValue": "ড্যাশবোর্ড"}]',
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