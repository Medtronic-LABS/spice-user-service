-- Migration script to insert Area Manager, Divisional Manager, PO, FO roles (Phase 1: Branch/AM/DM implementation)
-- app_types aligned with SHASTIYA_KORMI role (V2026_02_10_004): '{COMMUNITY}'

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'AREA_MANAGER', 15, 'Area Manager', 'web', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'AREA_MANAGER');

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'DIVISIONAL_MANAGER', 12, 'Divisional Manager', 'web', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'DIVISIONAL_MANAGER');

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'PO', 40, 'Program Organizer', 'mob', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'PO');

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'FO', 40, 'Field Organizer', 'mob', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'FO');
