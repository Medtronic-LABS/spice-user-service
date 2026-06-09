-- Change suite_access_name from web to admin for Area Manager and Divisional Manager roles
UPDATE public."role"
SET suite_access_name = 'admin'
WHERE name IN ('AREA_MANAGER', 'DIVISIONAL_MANAGER')
  AND suite_access_name = 'web'
  AND is_deleted = false;
