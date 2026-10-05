-- The PO/FO dashboard count APIs (fhir-mapper) resolve a practitioner's team through two user-service
-- lookups: the practitioner's assigned villages and the Shasthya Kormis in those villages. Grant them
-- to PO and FO explicitly so the dashboards do not depend on PO/FO being in MOBILE_APP_ROLES (which
-- bypasses the API role check). Idempotent to support existing deployments.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT
    'POST',
    lookup.api,
    ARRAY['PO', 'FO']::varchar[],
    'USER_SERVICE',
    'API_PERMISSION',
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false
FROM (VALUES
    ('/user/village-ids/*'),
    ('/user/shasthya-kormi-by-village-ids')
) AS lookup(api)
WHERE NOT EXISTS (
    SELECT 1
    FROM public.api_role_permission
    WHERE method = 'POST'
      AND api = lookup.api
      AND service_name = 'USER_SERVICE'
      AND type = 'API_PERMISSION'
      AND is_deleted = false
);

UPDATE public.api_role_permission
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(roles, ARRAY[]::varchar[]) || ARRAY['PO', 'FO']::varchar[]) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE method = 'POST'
  AND api IN ('/user/village-ids/*', '/user/shasthya-kormi-by-village-ids')
  AND service_name = 'USER_SERVICE'
  AND type = 'API_PERMISSION';
