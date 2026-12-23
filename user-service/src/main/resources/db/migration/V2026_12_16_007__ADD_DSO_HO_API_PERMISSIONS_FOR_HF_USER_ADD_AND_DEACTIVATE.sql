-- UHIS-3796 (epic UHIS-3578): grant HO the two internal hops that /healthfacility/user-add and
-- /healthfacility/deactivate make with the caller's token. HO holds both top-level endpoints and their first hop,
-- but not these, so both flows returned 401 (the downstream service denies the call and the caller rethrows
-- FeignException.Unauthorized):
--   * POST /user/create (FHIR_MAPPER_SERVICE) - user-service OrganizationServiceImpl.assignFhirIdFromCreateUser,
--     on every new user from /healthfacility/user-add (-> /organization/add-user).
--   * POST /healthfacility-by-id/* (ADMIN_SERVICE) - user-service UserServiceImpl.deactivateHealthFacilityUser,
--     from /healthfacility/deactivate (-> /user/deactivate-healthfacility-user); also deactivateOrganizationUser
--     for CHW users from /healthfacility/user-deactivate.
-- MULTI_DISTRICT_ADMIN gets the same two rows in V2026_12_13_000.
--
-- Additive and idempotent: HO is unioned into each existing row's roles. A soft-deleted row is revived with HO
-- only, so no other role's old grant comes back with it. No live grant is removed.
-- Flush the Redis API-permission cache ("api_permission") after deploy.

WITH desired_permissions (method, api, service_name) AS (
    VALUES
    ('POST', '/user/create',            'FHIR_MAPPER_SERVICE'),
    ('POST', '/healthfacility-by-id/*', 'ADMIN_SERVICE')
)
INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT d.method, d.api, ARRAY['HO']::varchar[], 'API_PERMISSION', d.service_name,
       1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM desired_permissions d
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = CASE
        WHEN public.api_role_permission.is_deleted THEN EXCLUDED.roles
        ELSE (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
                                                  || EXCLUDED.roles)))
    END,
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP;
