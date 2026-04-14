    -- Insert Bangladesh COMMUNITY menus for FO and PO roles

    WITH bd AS (
        SELECT id AS country_id
        FROM public.country
        WHERE lower(name) = lower('Bangladesh')
          AND is_deleted = false
        ORDER BY id
        LIMIT 1
    ), roles AS (
        SELECT unnest(ARRAY['FO', 'PO']) AS role_name
    ), menu_payload AS (
        SELECT
            '[{"name":"DASHBOARD","type":"main","order":1,"displayValue":"ড্যাশবোর্ড"},
              {"name":"SERVICE RECIPIENT","type":"main","order":2,"displayValue":"সেবা গ্রহীতা"}]'::jsonb AS menu_json
    )
    INSERT INTO public.menu
        (role_name, menu, meta, meta_forms, created_by, updated_by, created_at, updated_at,
         is_active, is_deleted, country_id, app_types, json_display_values)
    SELECT
        roles.role_name,
        menu_payload.menu_json,
        NULL,
        NULL,
        NULL,
        NULL,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        true,
        false,
        bd.country_id,
        ARRAY['COMMUNITY']::varchar[],
        NULL
    FROM roles, menu_payload, bd
    WHERE NOT EXISTS (
        SELECT 1
        FROM public.menu m
        WHERE m.role_name = roles.role_name
          AND m.country_id = bd.country_id
          AND m.is_deleted = false
    );
