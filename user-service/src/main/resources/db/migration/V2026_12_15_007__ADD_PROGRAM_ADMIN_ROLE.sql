-- Workflow Builder V1 (UHIS-3850), PRD 6.1: the Program Administrator uses the admin portal to make V1 changes, translate, publish
-- and view history. Nothing else: no users, facilities, regions or Phase 1 settings.
--
-- Set up as a new role should be (Geo Scope session, 2026-12-15):
--   * Level 6, just below Super Admin (5): only Super Admin and Super User can create or see it, and it can be given
--     no admin role above it. It holds no user-management permission, so it creates nobody itself.
--   * geo_scope_level NONE, all four behaviour switches off: workflows are server-wide configuration (one server per
--     country), so the role works on no area data and needs no area. Set explicitly, not left to the defaults.
--   * Permissions start from nothing: the base set to sign in and load the portal (as tested on 12 Dec; without
--     POST /country/details a page refresh signs the user out), the side menu, the Workflows page and the Workflow
--     Builder APIs. The
--     builder keys workflow.view / edit / translate / publish follow from these API rows (WorkflowPermissionService).
--   * Admin suite, SPICE group, COMMUNITY app type, mapped to Bangladesh as "Program Administrator". Web only.
-- The web already sends this role to /workflows after sign-in (spice_web HOME_PAGE_BY_ROLE).
-- Idempotent. A row of this name left by an earlier local test is set back to these values.

-- 1. The role.
UPDATE public."role"
SET "level" = 6, display_name = 'Program Administrator', suite_access_name = 'admin', group_name = 'SPICE',
    app_types = '{COMMUNITY}', geo_scope_level = 'NONE', is_chiefdom_scoped = false, is_non_community = false,
    is_telecounselor = false, is_hierarchy_visibility_scoped = false, is_active = true, is_deleted = false,
    updated_by = 1, updated_at = CURRENT_TIMESTAMP
WHERE "name" = 'PROGRAM_ADMIN';

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, geo_scope_level,
 is_chiefdom_scoped, is_non_community, is_telecounselor, is_hierarchy_visibility_scoped, created_by, updated_by)
SELECT 'PROGRAM_ADMIN', 6, 'Program Administrator', 'admin', 'SPICE', true, false, '{COMMUNITY}', 'NONE',
       false, false, false, false, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'PROGRAM_ADMIN');

-- 2. Bangladesh: makes the role appear in /user/roles-list when a Super Admin creates a user.
WITH bd AS (
    SELECT id AS country_id FROM public.country WHERE region_code = 'BD' AND is_deleted = false ORDER BY id LIMIT 1
), r AS (
    SELECT id AS role_id FROM public."role" WHERE "name" = 'PROGRAM_ADMIN' AND is_deleted = false
)
INSERT INTO public.country_role (country_id, role_id, display_name, created_by, updated_by, is_active, is_deleted)
SELECT bd.country_id, r.role_id, 'Program Administrator', 1, 1, true, false
FROM bd, r
WHERE NOT EXISTS (SELECT 1 FROM public.country_role cr
                  WHERE cr.country_id = bd.country_id AND cr.role_id = r.role_id AND cr.is_deleted = false);

-- 3. Side menu: Workflows only, in each section the Super Admin menu has. Shown while the Workflow Builder is on.
WITH payload AS (
    SELECT '[{"BY_REGION":[{"name":"WORKFLOWS","order":1,"route":"/workflows","displayName":"Workflows"}]},{"BY_BRANCH":[{"name":"WORKFLOWS","order":1,"route":"/workflows","displayName":"Workflows"}]},{"BY_HEALTH_FACILITY":[{"name":"WORKFLOWS","order":1,"route":"/workflows","displayName":"Workflows"}]}]'::jsonb AS menu_json
), updated AS (
    UPDATE public.menu m
    SET menu = payload.menu_json, meta = NULL, meta_forms = NULL, app_types = ARRAY['COMMUNITY']::varchar[],
        is_active = true, is_deleted = false, updated_by = 1, updated_at = CURRENT_TIMESTAMP
    FROM payload
    WHERE m.role_name = 'PROGRAM_ADMIN' AND m.country_id IS NULL
    RETURNING m.id
)
INSERT INTO public.menu
    (role_name, menu, meta, meta_forms, created_by, updated_by, created_at, updated_at, is_active, is_deleted,
     country_id, app_types, json_display_values)
SELECT 'PROGRAM_ADMIN', payload.menu_json, NULL, NULL, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false,
       NULL, ARRAY['COMMUNITY']::varchar[], NULL
FROM payload
WHERE NOT EXISTS (SELECT 1 FROM updated)
  AND NOT EXISTS (SELECT 1 FROM public.menu m WHERE m.role_name = 'PROGRAM_ADMIN' AND m.country_id IS NULL);

-- 4. Permissions: sign-in base set, side menu, the Workflows page and every Workflow Builder API, nothing more. Appended to the
--    existing rows (the builder rows exist since Phase 1 / V1); a missing row is created for this role only.
WITH wanted AS (
    SELECT * FROM (VALUES
        ('POST',   '/user/profile',                                              'USER_SERVICE'),
        ('POST',   '/user/roles-list',                                           'USER_SERVICE'),
        ('POST',   '/country/list',                                              'ADMIN_SERVICE'),
        ('POST',   '/country/details',                                           'ADMIN_SERVICE'),
        ('POST',   '/static-data/menu',                                          'SPICE_SERVICE'),
        ('GET',    '/clinical-forms/workflows',                                  'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/permissions',                              'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows',                                'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows/{key}/draft',                    'SPICE_SERVICE'),
        ('DELETE', '/workflow-builder/workflows/{key}/draft',                    'SPICE_SERVICE'),
        ('PUT',    '/workflow-builder/workflows/{key}/details/draft',            'SPICE_SERVICE'),
        ('PUT',    '/workflow-builder/workflows/{key}/forms/{formType}/draft',   'SPICE_SERVICE'),
        ('POST',   '/workflow-builder/workflows/{key}/publish',                  'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows/{key}/translations',             'SPICE_SERVICE'),
        ('PUT',    '/workflow-builder/workflows/{key}/translations',             'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows/{key}/translations/export',      'SPICE_SERVICE'),
        ('POST',   '/workflow-builder/workflows/{key}/translations/import',      'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows/{key}/versions',                 'SPICE_SERVICE'),
        ('POST',   '/workflow-builder/workflows/{key}/versions/{version}/restore', 'SPICE_SERVICE')
    ) AS t(method, api, service_name)
)
UPDATE public.api_role_permission a
SET roles = ARRAY(SELECT DISTINCT x FROM unnest(COALESCE(a.roles, ARRAY[]::varchar[]) || ARRAY['PROGRAM_ADMIN']::varchar[]) x ORDER BY x),
    updated_by = 1, updated_at = CURRENT_TIMESTAMP
FROM wanted w
WHERE a.method = w.method AND a.api = w.api AND a.service_name = w.service_name AND a.is_deleted = false
  AND NOT ('PROGRAM_ADMIN' = ANY (COALESCE(a.roles, ARRAY[]::varchar[])));

WITH wanted AS (
    SELECT * FROM (VALUES
        ('POST',   '/user/profile',                                              'USER_SERVICE'),
        ('POST',   '/user/roles-list',                                           'USER_SERVICE'),
        ('POST',   '/country/list',                                              'ADMIN_SERVICE'),
        ('POST',   '/country/details',                                           'ADMIN_SERVICE'),
        ('POST',   '/static-data/menu',                                          'SPICE_SERVICE'),
        ('GET',    '/clinical-forms/workflows',                                  'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/permissions',                              'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows',                                'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows/{key}/draft',                    'SPICE_SERVICE'),
        ('DELETE', '/workflow-builder/workflows/{key}/draft',                    'SPICE_SERVICE'),
        ('PUT',    '/workflow-builder/workflows/{key}/details/draft',            'SPICE_SERVICE'),
        ('PUT',    '/workflow-builder/workflows/{key}/forms/{formType}/draft',   'SPICE_SERVICE'),
        ('POST',   '/workflow-builder/workflows/{key}/publish',                  'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows/{key}/translations',             'SPICE_SERVICE'),
        ('PUT',    '/workflow-builder/workflows/{key}/translations',             'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows/{key}/translations/export',      'SPICE_SERVICE'),
        ('POST',   '/workflow-builder/workflows/{key}/translations/import',      'SPICE_SERVICE'),
        ('GET',    '/workflow-builder/workflows/{key}/versions',                 'SPICE_SERVICE'),
        ('POST',   '/workflow-builder/workflows/{key}/versions/{version}/restore', 'SPICE_SERVICE')
    ) AS t(method, api, service_name)
)
INSERT INTO public.api_role_permission
    (method, api, roles, type, service_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at)
SELECT w.method, w.api, ARRAY['PROGRAM_ADMIN']::varchar[], 'API_PERMISSION', w.service_name, true, false, 1, 1,
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM wanted w
WHERE NOT EXISTS (SELECT 1 FROM public.api_role_permission a
                  WHERE a.method = w.method AND a.api = w.api AND a.service_name = w.service_name
                    AND a.is_deleted = false);
