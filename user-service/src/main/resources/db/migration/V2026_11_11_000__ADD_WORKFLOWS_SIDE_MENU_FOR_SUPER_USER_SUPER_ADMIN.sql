-- UHIS-3421 (WB1-2): adds a "Workflows" item to the left menu of SUPER_USER and SUPER_ADMIN, so the workflow admin
-- pages are visible by default instead of sitting in the user dropdown.
-- The item goes straight after Medication Database in each section the menu has (BY_REGION, BY_HEALTH_FACILITY,
-- BY_BRANCH); every item after it moves down by one. The route is global (/workflows), unlike the region-scoped items.
-- If a section has no Medication Database item the new item is added at the end.
-- Idempotent: a section that already has a WORKFLOWS item is left alone, and every menu row of the role is handled.
DO $$
DECLARE
    r        record;
    sec      text;
    arr      jsonb;
    cur      jsonb;
    after_at integer;
    merged   jsonb;
BEGIN
    FOR r IN
        SELECT id, menu
        FROM public.menu
        WHERE role_name IN ('SUPER_USER', 'SUPER_ADMIN')
          AND is_deleted = false
          AND menu IS NOT NULL
          AND jsonb_typeof(menu) = 'array'
          AND jsonb_array_length(menu) > 0
    LOOP
        cur := r.menu;
        FOREACH sec IN ARRAY ARRAY['BY_REGION', 'BY_HEALTH_FACILITY', 'BY_BRANCH']
        LOOP
            arr := cur -> 0 -> sec;
            CONTINUE WHEN arr IS NULL OR jsonb_typeof(arr) <> 'array';
            CONTINUE WHEN EXISTS (SELECT 1 FROM jsonb_array_elements(arr) e WHERE e ->> 'name' = 'WORKFLOWS');

            SELECT COALESCE(MAX((e ->> 'order')::int), 0) INTO after_at
            FROM jsonb_array_elements(arr) e
            WHERE e ->> 'name' = 'MEDICATION_DATABASE_BY_REGION';
            IF after_at = 0 THEN
                SELECT COALESCE(MAX((e ->> 'order')::int), 0) INTO after_at FROM jsonb_array_elements(arr) e;
            END IF;

            SELECT jsonb_agg(x ORDER BY (x ->> 'order')::int) INTO merged
            FROM (
                SELECT CASE WHEN (e ->> 'order')::int > after_at
                            THEN jsonb_set(e, '{order}', to_jsonb((e ->> 'order')::int + 1))
                            ELSE e END AS x
                FROM jsonb_array_elements(arr) e
                UNION ALL
                SELECT jsonb_build_object('name', 'WORKFLOWS', 'order', after_at + 1,
                                          'route', '/workflows', 'displayName', 'Workflows')
            ) s;

            cur := jsonb_set(cur, ARRAY['0', sec], merged);
        END LOOP;

        IF cur IS DISTINCT FROM r.menu THEN
            UPDATE public.menu SET menu = cur, updated_at = CURRENT_TIMESTAMP WHERE id = r.id;
        END IF;
    END LOOP;
END
$$;
