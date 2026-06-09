-- Add Region to Area Manager and Divisional Manager admin side menu (idempotent update).

UPDATE public.menu m
SET menu = '[{"BY_REGION":[{"name":"REGION","order":1,"route":"/region/:regionId/:tenantId","displayName":"Region"},{"name":"HEALTH_FACILITY_BY_REGION","order":2,"route":"/region/:regionId/:tenantId/health-facility","displayName":"Health Facility"},{"name":"USERS_BY_REGION","order":3,"route":"/region/:regionId/:tenantId/user","displayName":"Users"}]}]'::jsonb,
    updated_at = CURRENT_TIMESTAMP
WHERE m.role_name IN ('AREA_MANAGER', 'DIVISIONAL_MANAGER')
  AND m.is_deleted = false;
