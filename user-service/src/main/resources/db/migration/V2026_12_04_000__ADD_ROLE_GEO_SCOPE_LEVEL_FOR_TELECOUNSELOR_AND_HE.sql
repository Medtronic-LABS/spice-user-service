-- UHIS-3593 follow-up: GeoScopeResolver/GeoScopeServiceImpl (user-service + admin-service) now
-- resolve DIVISION-level scope (user_division + district.division_id), closing the gap the
-- original V2026_12_02_000__ADD_ROLE_GEO_SCOPE_LEVEL.sql migration left open. Backfills the roles
-- that migration deliberately left at 'NONE':
--   - TECHNICAL_TELECOUNSELOR / NON_TECHNICAL_TELECOUNSELOR: the actual telecounselor roles
--     (Constants.TELECOUNSELOR_ROLES) - scoped to assigned divisions/districts per real
--     user_division/user_district assignment data.
--   - HE: not a telecounselor role (it's absent from Constants.TELECOUNSELOR_ROLES) - it's
--     chiefdom-scoped, grouped with Constants.CHIEFDOM_SCOPED_ROLES in spice-service, matching
--     AREA_MANAGER's existing CHIEFDOM precedent from V2026_12_02_000.

UPDATE public."role" SET geo_scope_level = 'DIVISION'
WHERE "name" IN ('TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR') AND is_deleted = false;

UPDATE public."role" SET geo_scope_level = 'CHIEFDOM'
WHERE "name" = 'HE' AND is_deleted = false;
