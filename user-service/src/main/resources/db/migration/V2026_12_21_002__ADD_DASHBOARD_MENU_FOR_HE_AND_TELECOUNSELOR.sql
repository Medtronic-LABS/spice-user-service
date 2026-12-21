-- ============================================================================================================
-- Telecounsellor KPI dashboard for HE and TC users (parent UHIS-3838).
--
-- Adds the DASHBOARD menu item to the HE and Telecounsellor app menus, after their existing items. The KPIs come
-- from spice-service POST /screening/dashboard-count, which V2026_12_18_002 already grants to these roles.
--
-- Appends to the menu instead of replacing it, and skips a menu that already has DASHBOARD. Idempotent.
--
-- Rollback:
--   UPDATE public.menu
--   SET menu = (SELECT jsonb_agg(item) FROM jsonb_array_elements(menu) AS item WHERE item ->> 'name' <> 'DASHBOARD'),
--       updated_at = CURRENT_TIMESTAMP
--   WHERE role_name IN ('HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR');
-- ============================================================================================================
UPDATE public.menu
SET menu = menu || jsonb_build_array(jsonb_build_object(
        'name', 'DASHBOARD',
        'type', 'main',
        'order', (SELECT COALESCE(MAX((item ->> 'order')::int), 0) + 1 FROM jsonb_array_elements(menu) AS item),
        'displayValue', 'ড্যাশবোর্ড')),
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE role_name IN ('HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR')
  AND NOT menu @> '[{"name": "DASHBOARD"}]'::jsonb;
