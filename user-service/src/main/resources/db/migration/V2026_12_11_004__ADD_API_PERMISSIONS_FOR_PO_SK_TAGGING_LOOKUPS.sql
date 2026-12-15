-- UHIS-3774: API permissions for the two lookups behind Program Organizer (PO) <-> Shasthya Kormi (SK) tagging.
--
-- With the role-name bypass retired (UHIS-3586), only is_super_user / is_job_user accounts skip
-- api_role_permission, and the admin-service -> user-service Feign hop is role-checked with the caller's
-- token (app.internal-assertion.skip-role-check defaults to false). Each lookup therefore needs a row on
-- both hops:
--
--   SK form, Program Organizer dropdown (restored by UHIS-3774):
--     admin-service  POST /program-organizers/by-village-ids         had AREA_MANAGER, DIVISIONAL_MANAGER, HO only
--     user-service   POST /user/program-organizers-by-village-ids    no row; matched only POST /user/*
--   PO form, Shasthya Kormi picker (UHIS-3226, already merged):
--     admin-service  POST /shasthya-kormi/link-status                no row
--     user-service   POST /user/shasthya-kormi/link-status           no row (two segments, so POST /user/* does not match)
--
-- No role was allowed on both hops of either lookup, so every admin except a super user got 403.
--
-- Roles: the ones allowed to open the Health Facility user forms these lookups serve, i.e. the holders of
-- ADMIN_SERVICE POST /healthfacility/user-add: SUPER_ADMIN, REGION_ADMIN, DISTRICT_ADMIN, CHIEFDOM_ADMIN,
-- HEALTH_FACILITY_ADMIN (V2024_07_16__REGION) and AREA_MANAGER, DIVISIONAL_MANAGER, HO
-- (V2026_12_01_000__ADD_API_PERMISSIONS_FOR_RETIRED_BYPASS_ROLES).
--
-- Not granted here: MULTI_DISTRICT_ADMIN (DSO, UHIS-3794). DSO may create SK and PO users but is not in
-- the bypass, so it also needs these four rows to use either tagging form. Its per-module rows (Region,
-- Branch, Health Facility, Users) belong to UHIS-3796; add these four rows there, together with the
-- Health Facility user-form rows they depend on.
--
-- 4 rows, 32 role grants. Idempotent: each row is inserted or, if it already exists, has the listed roles
-- unioned into its existing roles. No role is ever removed.
-- Flush the Redis API-permission cache ("api_permission") after deploy.

INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    -- ADMIN_SERVICE
    ('POST', '/program-organizers/by-village-ids', ARRAY['SUPER_ADMIN', 'REGION_ADMIN', 'DISTRICT_ADMIN', 'CHIEFDOM_ADMIN', 'HEALTH_FACILITY_ADMIN', 'AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/shasthya-kormi/link-status', ARRAY['SUPER_ADMIN', 'REGION_ADMIN', 'DISTRICT_ADMIN', 'CHIEFDOM_ADMIN', 'HEALTH_FACILITY_ADMIN', 'AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']::varchar[], 'API_PERMISSION', 'ADMIN_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    -- USER_SERVICE
    ('POST', '/user/program-organizers-by-village-ids', ARRAY['SUPER_ADMIN', 'REGION_ADMIN', 'DISTRICT_ADMIN', 'CHIEFDOM_ADMIN', 'HEALTH_FACILITY_ADMIN', 'AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/user/shasthya-kormi/link-status', ARRAY['SUPER_ADMIN', 'REGION_ADMIN', 'DISTRICT_ADMIN', 'CHIEFDOM_ADMIN', 'HEALTH_FACILITY_ADMIN', 'AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']::varchar[], 'API_PERMISSION', 'USER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;
