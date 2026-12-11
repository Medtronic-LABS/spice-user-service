-- UHIS-3794 (epic UHIS-3578): admin-suite side menu for the MULTI_DISTRICT_ADMIN role.
--
-- Region, Branch, Lab/Imaging Database, Medication Database, Health Facility, Users - the same six
-- region-scoped entries Super Admin starts from (V2026_03_17_004), in the same order. Lab and Medication
-- are view-only for this role; that is enforced by api_role_permission and the UI (UHIS-3796/3797), not here.
--
-- Deliberately absent: FAILED_SYNC, SYNC_HEALTH and WHITELIST_DEVICE. Those entries were only ever added
-- to SUPER_USER / SUPER_ADMIN (V2026_10_19_000, V2026_11_02_003), so omitting them here is what hides
-- Failed Sync and Device Whitelisting from this role.
--
-- country_id is NULL: the menu is served only to users holding this role (spice-service
-- MenuRepository.GET_MENU matches "country_id = :countryId OR country_id IS NULL"), and the role is mapped
-- to Bangladesh alone through country_role (V2026_12_11_001), so no country lookup is needed here.
--
-- Idempotent: updates the existing (role_name, country_id NULL) row, otherwise inserts one. There is no
-- unique index on menu; the NOT EXISTS guard on the INSERT is what keeps it to a single row on re-run.

WITH payload AS (
    SELECT
        '[{"BY_REGION":[{"name":"REGION","order":1,"route":"/region/:regionId/:tenantId","displayName":"Region"},{"name":"BRANCH","order":2,"route":"/region/:regionId/:tenantId/branch","displayName":"Branch"},{"name":"LAB_TEST_DATABASE_BY_REGION","order":3,"route":"/region/:regionId/:tenantId/lab-test","displayName":"Lab/Imaging Database"},{"name":"MEDICATION_DATABASE_BY_REGION","order":4,"route":"/region/:regionId/:tenantId/medication/list","displayName":"Medication Database"},{"name":"HEALTH_FACILITY_BY_REGION","order":5,"route":"/region/:regionId/:tenantId/health-facility","displayName":"Health Facility"},{"name":"USERS_BY_REGION","order":6,"route":"/region/:regionId/:tenantId/user","displayName":"Users"}]}]'::jsonb AS menu_json
), updated AS (
    UPDATE public.menu m
    SET menu = payload.menu_json,
        meta = NULL,
        meta_forms = NULL,
        app_types = ARRAY['COMMUNITY']::varchar[],
        is_active = true,
        is_deleted = false,
        updated_by = 1,
        updated_at = CURRENT_TIMESTAMP
    FROM payload
    WHERE m.role_name = 'MULTI_DISTRICT_ADMIN'
      AND m.country_id IS NULL
    RETURNING m.id
)
INSERT INTO public.menu
    (role_name, menu, meta, meta_forms, created_by, updated_by, created_at, updated_at,
     is_active, is_deleted, country_id, app_types, json_display_values)
SELECT
    'MULTI_DISTRICT_ADMIN',
    payload.menu_json,
    NULL,
    NULL,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false,
    NULL,
    ARRAY['COMMUNITY']::varchar[],
    NULL
FROM payload
WHERE NOT EXISTS (SELECT 1 FROM updated)
  AND NOT EXISTS (
    SELECT 1
    FROM public.menu m
    WHERE m.role_name = 'MULTI_DISTRICT_ADMIN'
      AND m.country_id IS NULL
);
