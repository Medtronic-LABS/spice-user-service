-- UHIS-3593: replaces hardcoded AREA_MANAGER/DIVISIONAL_MANAGER/HO role-name checks in geo-scope
-- resolution with data on the role itself. geo_scope_level says how broad an area a role's
-- assignments (user_chiefdom/user_district/user_division) cover: NONE, DIVISION, DISTRICT or
-- CHIEFDOM. Backfilled from exactly what each of these three roles resolves to today (AM ->
-- CHIEFDOM via user_chiefdom; DM and HO -> DISTRICT via user_district, identical to each other in
-- every existing code path - confirmed by reading both GeoScopeServiceImpl classes in full).
-- DIVISION is not backfilled for anyone yet; no role uses it until UHIS-3580/3581 (DSO) lands.

ALTER TABLE public."role"
    ADD COLUMN IF NOT EXISTS geo_scope_level VARCHAR;

UPDATE public."role"
SET geo_scope_level = 'NONE'
WHERE geo_scope_level IS NULL;

ALTER TABLE public."role"
    ALTER COLUMN geo_scope_level SET DEFAULT 'NONE',
    ALTER COLUMN geo_scope_level SET NOT NULL;

UPDATE public."role"
SET geo_scope_level = 'CHIEFDOM'
WHERE "name" = 'AREA_MANAGER'
  AND is_deleted = false;

UPDATE public."role"
SET geo_scope_level = 'DISTRICT'
WHERE "name" IN ('DIVISIONAL_MANAGER', 'HO')
  AND is_deleted = false;
