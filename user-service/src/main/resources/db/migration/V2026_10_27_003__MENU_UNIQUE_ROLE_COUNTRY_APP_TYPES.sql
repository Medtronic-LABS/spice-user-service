-- UHIS-3208: one menu row per (role, country, app_types), so the menu write API (UHIS-3210)
-- can upsert without ambiguity. The existing uq_menu_role_country does not cover rows with
-- a NULL country_id (NULLs never collide in a unique index), so COALESCE maps them to 0.
-- Duplicates may be intentional per country, so this migration never deletes or rewrites a
-- row: if any exist it fails and lists them for a person to resolve first.
DO $$
DECLARE
    dup text;
BEGIN
    SELECT string_agg(format('%s / country %s / %s (ids %s)', role_name, c, app_types, ids), '; ')
    INTO dup
    FROM (
        SELECT role_name, COALESCE(country_id, 0) AS c, app_types::text AS app_types,
               string_agg(id::text, ',' ORDER BY id) AS ids
        FROM public.menu
        GROUP BY role_name, COALESCE(country_id, 0), app_types::text
        HAVING count(*) > 1
    ) d;

    IF dup IS NOT NULL THEN
        RAISE EXCEPTION 'Duplicate menu rows for (role, country, app_types), resolve before adding the unique index: %', dup;
    END IF;
END
$$;

CREATE UNIQUE INDEX IF NOT EXISTS uq_menu_role_country_app_types
    ON public.menu (role_name, COALESCE(country_id, 0), app_types);
