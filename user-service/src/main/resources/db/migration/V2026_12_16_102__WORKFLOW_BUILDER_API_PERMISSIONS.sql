-- Workflow Builder V1: the API permissions and side menu it needs, in one file (formerly three:
-- ..._12_15_100 config version, ..._12_15_003 builder switch for the customization page, ..._12_16_102 not for Super Admin).
-- Runs late on purpose: parts A and B copy roles from rows other migrations create, part C edits rows of
-- V2026_10_28_000 and V2026_12_15_007. Every part is idempotent and matches only role names and API paths, so it runs
-- the same on every country's server.

-- =====================================================================================================================
-- A. Config version for the app (UHIS-3199)
-- =====================================================================================================================
-- UHIS-3199: lets the app's roles call GET /static-data/config-version, the check for new configuration. Mobile roles
-- used to skip the permission filter; since UHIS-3586 every role needs its own row, and without this one the app gets
-- a 401 right after login and signs the health worker out.
-- The roles are copied from POST /static-data/user-data, which already returns the same version. Idempotent.
INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT
    'GET',
    '/static-data/config-version',
    u.roles,
    u.service_name,
    u.type,
    1,
    1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false
FROM public.api_role_permission u
WHERE u.method = 'POST'
  AND u.api = '/static-data/user-data'
  AND u.service_name = 'SPICE_SERVICE'
  AND u.is_deleted = false
ON CONFLICT (api, service_name, method) DO NOTHING;

-- =====================================================================================================================
-- B. Builder switch for the Workflow Customization page (UHIS-3852)
-- =====================================================================================================================
-- UHIS-3852: the Workflow Customization page hides Add and Delete while the Workflow Builder is on, so everyone who can
-- open that page must be able to ask whether it is on. Without this a Region Admin gets a 401 and is signed out.
-- GET /workflow-builder/permissions says only whether the builder is on and the caller's own builder permissions, so
-- this gives nobody access to the builder. The roles are those of the page's own list, POST /clinical-workflow/list.
-- Idempotent.
UPDATE public.api_role_permission p
SET roles = (SELECT array_agg(DISTINCT r ORDER BY r)::varchar[] FROM unnest(p.roles || l.roles) AS r),
    updated_at = CURRENT_TIMESTAMP
FROM public.api_role_permission l
WHERE p.method = 'GET'
  AND p.api = '/workflow-builder/permissions'
  AND p.service_name = 'SPICE_SERVICE'
  AND p.is_deleted = false
  AND l.method = 'POST'
  AND l.api = '/clinical-workflow/list'
  AND l.service_name = 'ADMIN_SERVICE'
  AND l.is_deleted = false
  AND NOT (p.roles @> l.roles);

-- =====================================================================================================================
-- C. The builder is the Program Administrator's, not the Super Admin's (UHIS-3850)
-- =====================================================================================================================
-- Workflow Builder V1 (UHIS-3850), decided with the PO on 2026-12-16: the builder belongs to the Program Administrator
-- (and the super user, who holds every builder permission in code). SUPER_ADMIN no longer uses it.
--   1. SUPER_ADMIN is taken out of every Workflow Builder API row and out of the Workflows list (GET
--      /clinical-forms/workflows). GET /workflow-builder/permissions stays open to it: it then answers with no
--      permission and the Workflows pages stay closed.
--   2. The Program Administrator may read the follow-up rules (GET /workflow-rules), shown read-only on the builder
--      screen. Saving them stays SUPER_ADMIN only, and is refused anyway while the builder is on.
--   3. The "Workflows" item leaves every SUPER_ADMIN side menu; the items below it move up one place.
-- Only role names are matched, so it runs the same on every country's server. Idempotent.

-- 1. Builder APIs and the Workflows list: no SUPER_ADMIN.
UPDATE public.api_role_permission a
SET roles = ARRAY(SELECT x FROM unnest(a.roles) x WHERE x <> 'SUPER_ADMIN' ORDER BY x),
    updated_by = 1, updated_at = CURRENT_TIMESTAMP
WHERE a.service_name = 'SPICE_SERVICE'
  AND a.is_deleted = false
  AND 'SUPER_ADMIN' = ANY (a.roles)
  AND (a.api LIKE '/workflow-builder/workflows%' OR (a.method = 'GET' AND a.api = '/clinical-forms/workflows'));

-- 2. The Program Administrator reads the follow-up rules.
UPDATE public.api_role_permission a
SET roles = ARRAY(SELECT DISTINCT x FROM unnest(COALESCE(a.roles, ARRAY[]::varchar[]) || ARRAY['PROGRAM_ADMIN']::varchar[]) x ORDER BY x),
    updated_by = 1, updated_at = CURRENT_TIMESTAMP
WHERE a.service_name = 'SPICE_SERVICE'
  AND a.is_deleted = false
  AND a.method = 'GET'
  AND a.api = '/workflow-rules'
  AND NOT ('PROGRAM_ADMIN' = ANY (COALESCE(a.roles, ARRAY[]::varchar[])));

-- 3. Side menu: the Workflows item leaves every SUPER_ADMIN menu row, in every section.
DO $$
DECLARE
    r       record;
    sec     text;
    arr     jsonb;
    cur     jsonb;
    gone_at integer;
    rest    jsonb;
BEGIN
    FOR r IN
        SELECT id, menu
        FROM public.menu
        WHERE role_name = 'SUPER_ADMIN'
          AND is_deleted = false
          AND menu IS NOT NULL
          AND jsonb_typeof(menu) = 'array'
          AND jsonb_array_length(menu) > 0
    LOOP
        cur := r.menu;
        FOR sec IN SELECT jsonb_object_keys(cur -> 0)
        LOOP
            arr := cur -> 0 -> sec;
            CONTINUE WHEN arr IS NULL OR jsonb_typeof(arr) <> 'array';
            SELECT MIN((e ->> 'order')::int) INTO gone_at
            FROM jsonb_array_elements(arr) e
            WHERE e ->> 'name' = 'WORKFLOWS';
            CONTINUE WHEN gone_at IS NULL;

            SELECT COALESCE(jsonb_agg(x ORDER BY (x ->> 'order')::int), '[]'::jsonb) INTO rest
            FROM (
                SELECT CASE WHEN (e ->> 'order')::int > gone_at
                            THEN jsonb_set(e, '{order}', to_jsonb((e ->> 'order')::int - 1))
                            ELSE e END AS x
                FROM jsonb_array_elements(arr) e
                WHERE e ->> 'name' <> 'WORKFLOWS'
            ) s;

            cur := jsonb_set(cur, ARRAY['0', sec], rest);
        END LOOP;

        IF cur IS DISTINCT FROM r.menu THEN
            UPDATE public.menu SET menu = cur, updated_by = 1, updated_at = CURRENT_TIMESTAMP WHERE id = r.id;
        END IF;
    END LOOP;
END
$$;
