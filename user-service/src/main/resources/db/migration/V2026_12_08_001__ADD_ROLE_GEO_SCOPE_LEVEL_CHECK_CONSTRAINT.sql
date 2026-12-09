-- UHIS-3593 P2 fix: role.geo_scope_level had no constraint restricting it to the four values
-- GeoScopeResolver actually recognizes (NONE/DIVISION/DISTRICT/CHIEFDOM). A typo or bad data in
-- this column silently falls through GeoScopeResolver.highestGeoScopeLevel() - any unrecognized
-- value is treated the same as "no level", resolving to GeoScope.unrestricted(). A CHECK
-- constraint stops bad data from ever reaching that silent fail-open path.

ALTER TABLE public."role"
    ADD CONSTRAINT role_geo_scope_level_check
    CHECK (geo_scope_level IN ('NONE', 'DIVISION', 'DISTRICT', 'CHIEFDOM'));
