-- Migration script to insert SHASTIYA_KORMI role
-- This role is for Shastiya Kormi (SK) users who manage Shasthya Shebika (SS) assignments

-- Insert SHASTIYA_KORMI role (if not exists)
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'SHASTIYA_KORMI', 40, 'Shastiya Kormi', 'mob', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (
    SELECT 1 FROM public."role" WHERE "name" = 'SHASTIYA_KORMI'
);

