-- UHIS-3796 (epic UHIS-3578): take MULTI_DISTRICT_ADMIN ("DSO") off PUT /organization/update (USER_SERVICE), which
-- V2026_12_13_000 granted along with HO's other rows.
--
-- OrganizationServiceImpl.updateOrganization writes every non-null field of the request onto any organization by id,
-- with no location check, so the grant let a DSO change a district, upazila or facility outside its districts by
-- calling user-service directly. No DSO flow needs it: its only callers are admin-service district update and
-- upazila (chiefdom) update, and the DSO holds neither (/district/update is not granted, PUT /chiefdom/update is
-- denied on purpose). Health Facility edit uses POST /organization/update-healthfacility, which stays granted and is
-- location-checked in user-service.
--
-- A new migration rather than an edit of V2026_12_13_000, which has already run on dev.
-- Only MULTI_DISTRICT_ADMIN is removed; the row and every other role on it (HO and others) are untouched.
-- Idempotent: running it again changes nothing.
-- Flush the Redis API-permission cache ("api_permission") after deploy.

UPDATE public.api_role_permission
SET roles = array_remove(roles, 'MULTI_DISTRICT_ADMIN'::varchar),
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
WHERE "method" = 'PUT'
  AND api = '/organization/update'
  AND service_name = 'USER_SERVICE'
  AND 'MULTI_DISTRICT_ADMIN' = ANY(roles);
