-- Add BY_BRANCH to side menu configuration so that side menu items are displayed
-- for routes starting with /branch/* (same approach as /region/* -> BY_REGION and
-- /health-facility/* -> BY_HEALTH_FACILITY). Idempotent: only updates rows that
-- have BY_REGION and BY_HEALTH_FACILITY and do not already have BY_BRANCH.

UPDATE public.menu m
SET
    menu = jsonb_set(
            m.menu,
            '{0}',
            (m.menu->0) || '{"BY_BRANCH":[{"name":"REGION","order":1,"route":"/region/:regionId/:tenantId","displayName":"Region"},{"name":"BRANCH","order":2,"route":"/region/:regionId/:tenantId/branch","displayName":"Branch"},{"name":"LAB_TEST_DATABASE_BY_REGION","order":3,"route":"/region/:regionId/:tenantId/lab-test","displayName":"Lab/Imaging Database"},{"name":"MEDICATION_DATABASE_BY_REGION","order":4,"route":"/region/:regionId/:tenantId/medication/list","displayName":"Medication Database"},{"name":"HEALTH_FACILITY_BY_REGION","order":5,"route":"/region/:regionId/:tenantId/health-facility","displayName":"Health Facility"},{"name":"USERS_BY_REGION","order":6,"route":"/region/:regionId/:tenantId/user","displayName":"Users"}]}'::jsonb
           ),
    updated_at = CURRENT_TIMESTAMP
WHERE m.is_deleted = false
  AND m.role_name IN ('SUPER_USER', 'SUPER_ADMIN', 'REGION_ADMIN')
  AND m.menu IS NOT NULL
  AND jsonb_array_length(m.menu) > 0
  AND (m.menu->0) ? 'BY_REGION'
  AND (m.menu->0) ? 'BY_HEALTH_FACILITY'
  AND NOT ((m.menu->0) ? 'BY_BRANCH');
