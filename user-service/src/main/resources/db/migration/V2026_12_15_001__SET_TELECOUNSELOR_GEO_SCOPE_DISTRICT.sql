-- UHIS-3896: move both telecounselor roles from DIVISION to DISTRICT geo scope.
--
-- Product decision (2026-12-10): a telecounselor's access is the districts selected when the user is
-- created. On the web form Division only narrows the District list and grants no access.
--
-- V2026_12_04_000 set these roles to DIVISION, which made the admin and user screens (GeoScopeResolver)
-- give a telecounselor every district in their divisions, while spice-service, fhir-mapper and
-- cfr-service already used only the assigned districts. DISTRICT makes every service agree.
--
-- Effects of DISTRICT, all existing behaviour for DISTRICT-scoped roles (DM, HO, MULTI_DISTRICT_ADMIN):
--   - GeoScopeResolver scopes a telecounselor to user_district only; with no district they get no access.
--   - The UHIS-3794 save rule (OrganizationServiceImpl.validateDistrictScopedGeoAssignments) now applies:
--     at least one district is required, and upazila, union and health facility tags are rejected.
--   - cfr-service SK reports: a telecounselor with no district gets no access instead of unrestricted.
--
-- No other service has to deploy first, and no re-login is needed: the level is also read from the
-- database on each request, and DISTRICT takes priority over a stale DIVISION in an old token.
-- After this migration no role uses DIVISION; the value is kept for a future role that needs it.
-- The comments in V2026_12_02_000 and V2026_12_04_000 are deliberately left as they are (changing an
-- applied migration changes its Flyway checksum).
--
-- Rollback (only if this change must be undone):
--   UPDATE public."role" SET geo_scope_level = 'DIVISION'
--   WHERE "name" IN ('TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR') AND is_deleted = false;
-- Note: tokens issued after this migration carry DISTRICT, and the resolver prefers DISTRICT over
-- DIVISION, so those sessions stay DISTRICT-scoped (less access, never more) until the user logs in again.

UPDATE public."role"
SET geo_scope_level = 'DISTRICT'
WHERE "name" IN ('TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR')
  AND is_deleted = false
  AND geo_scope_level IS DISTINCT FROM 'DISTRICT';
