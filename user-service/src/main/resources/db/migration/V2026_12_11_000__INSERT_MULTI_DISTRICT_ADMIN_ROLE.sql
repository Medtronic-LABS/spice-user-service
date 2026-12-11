-- UHIS-3794 (epic UHIS-3578): insert the MULTI_DISTRICT_ADMIN role (shown as "DSO" in Bangladesh,
-- see V2026_12_11_001).
--
-- Level 11 sits between Head Office (10) and Divisional Manager (12). Role visibility/assignability is
-- "strictly lower privilege", i.e. a higher level number (RoleServiceImpl), so this role can be created by
-- Head Office and the super roles, and can itself be offered Divisional Manager (12), Area Manager (15) and
-- the mobile roles - but never HO, itself or the admin roles.
--
-- geo_scope_level is DISTRICT (Product, 2026-12-10): access is the assigned districts (user_district) and
-- everything below them; no districts means no access. Division is only a picker on the web form that narrows
-- the District list, and grants nothing. It is set explicitly because the column default is NONE, which would
-- mean no location limit at all.
--
-- Same suite/app type as Head Office: SPICE admin suite, COMMUNITY app type. Web-only.
-- Idempotent.

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types,
 geo_scope_level, created_by, updated_by)
SELECT 'MULTI_DISTRICT_ADMIN', 11, 'Multi-District Admin', 'admin', 'SPICE', true, false, '{COMMUNITY}',
       'DISTRICT', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'MULTI_DISTRICT_ADMIN');
