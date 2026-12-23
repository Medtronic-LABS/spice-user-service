-- UHIS-3413: registers the spice-service risk band admin endpoints (/risk-bands) for SUPER_ADMIN. The real access check
-- is in spice-service RiskBandService (SUPER_ADMIN or a super user). Idempotent.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT v.method, v.api, ARRAY['SUPER_ADMIN']::varchar[], 'SPICE_SERVICE', 'API_PERMISSION', 1, 1,
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM (VALUES ('GET', '/risk-bands'), ('PUT', '/risk-bands/{domain}')) AS v(method, api)
WHERE NOT EXISTS (
    SELECT 1 FROM public.api_role_permission p
    WHERE p.method = v.method AND p.api = v.api AND p.service_name = 'SPICE_SERVICE'
      AND p.type = 'API_PERMISSION' AND p.is_deleted = false
);
