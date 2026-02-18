-- Migration script to insert country_role entry for Bangladesh and CHW role
-- Display name: SHASTIYA_KORMI

INSERT INTO public.country_role
(country_id, role_id, display_name, created_by, updated_by, is_active, is_deleted)
SELECT 
    (SELECT id FROM public.country WHERE name = 'Bangladesh' AND is_deleted = false LIMIT 1),
    (SELECT id FROM public."role" WHERE name = 'CHW' AND is_deleted = false LIMIT 1),
    'SHASTIYA_KORMI',
    1,
    1,
    true,
    false
WHERE NOT EXISTS (
    SELECT 1 FROM public.country_role 
    WHERE country_id = (SELECT id FROM public.country WHERE name = 'Bangladesh' AND is_deleted = false LIMIT 1)
    AND role_id = (SELECT id FROM public."role" WHERE name = 'CHW' AND is_deleted = false LIMIT 1)
);
