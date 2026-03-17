-- Ensure Bangladesh template master data exists before Bangladesh-specific migrations.
-- Safe to run once via Flyway and re-runnable in cloned/template environments.

-- 1) Ensure Bangladesh country exists.
WITH actor AS (
    SELECT COALESCE(
        (SELECT id
         FROM public."user"
         WHERE lower(username) = lower('superuser@test.com')
           AND is_deleted = false
         ORDER BY id
         LIMIT 1),
        1
    ) AS actor_id
), insert_bd_with_id_1 AS (
    INSERT INTO public.country
        (id, name, phone_number_code, region_code, unit_measurement, tenant_id,
         created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, display_values)
    SELECT
        1,
        'Bangladesh',
        '880',
        'BD',
        NULL,
        NULL,
        actor.actor_id,
        actor.actor_id,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        true,
        false,
        ARRAY['COMMUNITY']::varchar[],
        '{"region":{"p":"Countries","s":"Country"},"district":{"p":"Districts","s":"District"},"chiefdom":{"p":"Upazilas","s":"Upazila"},"village":{"p":"Unions","s":"Union"},"subVillage":{"p":"Villages","s":"Village"},"healthFacility":{"p":"Health Facilities","s":"Health Facility"}}'::jsonb
    FROM actor
    WHERE NOT EXISTS (
        SELECT 1
        FROM public.country c
        WHERE lower(c.name) = lower('Bangladesh')
          AND c.is_deleted = false
    )
      AND NOT EXISTS (SELECT 1 FROM public.country)
      AND NOT EXISTS (SELECT 1 FROM public.country c WHERE c.id = 1)
    RETURNING id
), insert_bd_with_next_id AS (
    INSERT INTO public.country
        (name, phone_number_code, region_code, unit_measurement, tenant_id,
         created_by, updated_by, created_at, updated_at, is_active, is_deleted, app_types, display_values)
    SELECT
        'Bangladesh',
        '880',
        'BD',
        NULL,
        NULL,
        actor.actor_id,
        actor.actor_id,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        true,
        false,
        ARRAY['COMMUNITY']::varchar[],
        '{"region":{"p":"Countries","s":"Country"},"district":{"p":"Districts","s":"District"},"chiefdom":{"p":"Upazilas","s":"Upazila"},"village":{"p":"Unions","s":"Union"},"subVillage":{"p":"Villages","s":"Village"},"healthFacility":{"p":"Health Facilities","s":"Health Facility"}}'::jsonb
    FROM actor
    WHERE NOT EXISTS (
        SELECT 1
        FROM public.country c
        WHERE lower(c.name) = lower('Bangladesh')
          AND c.is_deleted = false
    )
      AND NOT EXISTS (SELECT 1 FROM insert_bd_with_id_1)
    RETURNING id
)
SELECT 1;

-- Keep Bangladesh fields in expected template state.
WITH actor AS (
    SELECT COALESCE(
        (SELECT id
         FROM public."user"
         WHERE lower(username) = lower('superuser@test.com')
           AND is_deleted = false
         ORDER BY id
         LIMIT 1),
        1
    ) AS actor_id
)
UPDATE public.country c
SET phone_number_code = '880',
    region_code = 'BD',
    app_types = ARRAY['COMMUNITY']::varchar[],
    display_values = COALESCE(
        c.display_values,
        '{"region":{"p":"Countries","s":"Country"},"district":{"p":"Districts","s":"District"},"chiefdom":{"p":"Upazilas","s":"Upazila"},"village":{"p":"Unions","s":"Union"},"subVillage":{"p":"Villages","s":"Village"},"healthFacility":{"p":"Health Facilities","s":"Health Facility"}}'::jsonb
    ),
    is_active = true,
    is_deleted = false,
    updated_by = actor.actor_id,
    updated_at = CURRENT_TIMESTAMP
FROM actor
WHERE lower(c.name) = lower('Bangladesh');

-- Align country sequence after explicit inserts (for id=1 bootstrap case).
SELECT setval(
    pg_get_serial_sequence('public.country', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.country), 1),
    true
);

-- Align organization sequence before inserts.
SELECT setval(
    pg_get_serial_sequence('public.organization', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.organization), 1),
    true
);

-- 2) Ensure Bangladesh country-level organization exists and is linked as tenant.
WITH actor AS (
    SELECT COALESCE(
        (SELECT id
         FROM public."user"
         WHERE lower(username) = lower('superuser@test.com')
           AND is_deleted = false
         ORDER BY id
         LIMIT 1),
        1
    ) AS actor_id
), bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.organization
    (form_data_id, name, sequence, form_name, parent_organization_id,
     created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT
    bd.country_id,
    'Bangladesh',
    0,
    'country',
    NULL,
    actor.actor_id,
    actor.actor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false
FROM bd, actor
WHERE NOT EXISTS (
    SELECT 1
    FROM public.organization o
    WHERE o.form_name = 'country'
      AND o.form_data_id = bd.country_id
      AND o.is_deleted = false
);

WITH actor AS (
    SELECT COALESCE(
        (SELECT id
         FROM public."user"
         WHERE lower(username) = lower('superuser@test.com')
           AND is_deleted = false
         ORDER BY id
         LIMIT 1),
        1
    ) AS actor_id
), bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), bd_org AS (
    SELECT o.id AS organization_id
    FROM public.organization o
    JOIN bd ON bd.country_id = o.form_data_id
    WHERE o.form_name = 'country'
      AND o.is_deleted = false
    ORDER BY o.id
    LIMIT 1
)
UPDATE public.country c
SET tenant_id = bd_org.organization_id,
    updated_by = actor.actor_id,
    updated_at = CURRENT_TIMESTAMP
FROM actor, bd, bd_org
WHERE c.id = bd.country_id
  AND c.tenant_id IS DISTINCT FROM bd_org.organization_id;

-- 3) Ensure CHW role exists (required by country_role Bangladesh mappings).
WITH actor AS (
    SELECT COALESCE(
        (SELECT id
         FROM public."user"
         WHERE lower(username) = lower('superuser@test.com')
           AND is_deleted = false
         ORDER BY id
         LIMIT 1),
        1
    ) AS actor_id
)
INSERT INTO public."role"
    ("name", "level", display_name, suite_access_name, group_name, app_types,
     created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT
    'CHW',
    40,
    'Community Health Worker',
    'mob',
    'SPICE',
    ARRAY['COMMUNITY']::varchar[],
    actor.actor_id,
    actor.actor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false
FROM actor
WHERE NOT EXISTS (
    SELECT 1
    FROM public."role" r
    WHERE r.name = 'CHW'
      AND r.is_deleted = false
);

-- 4) Remove previously inserted invalid mappings and ensure required Bangladesh country_role mappings.
DELETE FROM public.country_role
WHERE country_id IS NULL
   OR role_id IS NULL;

WITH actor AS (
    SELECT COALESCE(
        (SELECT id
         FROM public."user"
         WHERE lower(username) = lower('superuser@test.com')
           AND is_deleted = false
         ORDER BY id
         LIMIT 1),
        1
    ) AS actor_id
), bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), role_map AS (
    SELECT
        r.id AS role_id,
        r.name,
        CASE r.name
            WHEN 'SUPER_ADMIN' THEN 'Super Admin'
            WHEN 'REGION_ADMIN' THEN 'Region Admin'
            WHEN 'DISTRICT_ADMIN' THEN 'District Admin'
            WHEN 'CHIEFDOM_ADMIN' THEN 'Upazilla Admin'
            WHEN 'HEALTH_FACILITY_ADMIN' THEN 'Health Facility Admin'
            WHEN 'CHW' THEN 'Community Health Worker'
            ELSE COALESCE(r.display_name, r.name)
        END AS display_name
    FROM public."role" r
    WHERE r.name IN ('SUPER_ADMIN', 'REGION_ADMIN', 'DISTRICT_ADMIN', 'CHIEFDOM_ADMIN', 'HEALTH_FACILITY_ADMIN', 'CHW')
      AND r.is_active = true
      AND r.is_deleted = false
)
INSERT INTO public.country_role
    (country_id, role_id, display_name, is_active, is_deleted, created_by, updated_by, created_at, updated_at)
SELECT
    bd.country_id,
    role_map.role_id,
    role_map.display_name,
    true,
    false,
    actor.actor_id,
    actor.actor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM bd, role_map, actor
WHERE NOT EXISTS (
    SELECT 1
    FROM public.country_role cr
    WHERE cr.country_id = bd.country_id
      AND cr.role_id = role_map.role_id
      AND cr.is_deleted = false
);

-- Align country_role sequence after inserts.
SELECT setval(
    pg_get_serial_sequence('public.country_role', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.country_role), 1),
    true
);

-- 5) Ensure Bangladesh health facility types are available and linked.
ALTER TABLE IF EXISTS public.health_facility_type
ADD COLUMN IF NOT EXISTS country_id BIGINT;

-- Reset sequence to avoid duplicate key errors
SELECT setval(
    pg_get_serial_sequence('public.health_facility_type', 'id'),
    GREATEST((SELECT COALESCE(MAX(id), 1) FROM public.health_facility_type), 1),
    true
);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_schema = 'public'
          AND table_name = 'health_facility_type'
    )
    AND EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_schema = 'public'
          AND table_name = 'country'
    )
    AND NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_health_facility_type_country_id'
    ) THEN
        ALTER TABLE public.health_facility_type
            ADD CONSTRAINT fk_health_facility_type_country_id
            FOREIGN KEY (country_id) REFERENCES public.country(id);
    END IF;
END $$;

WITH actor AS (
    SELECT COALESCE(
        (SELECT id
         FROM public."user"
         WHERE lower(username) = lower('superuser@test.com')
           AND is_deleted = false
         ORDER BY id
         LIMIT 1),
        1
    ) AS actor_id
), bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.health_facility_type
    (name, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types, country_id)
SELECT
    v.name,
    true,
    false,
    actor.actor_id,
    actor.actor_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    v.app_types,
    bd.country_id
FROM (
    VALUES
        ('Community Clinic', ARRAY['COMMUNITY']::varchar[]),
        ('General Hospital', ARRAY['COMMUNITY']::varchar[]),
        ('Upazila Health Complex', ARRAY['COMMUNITY']::varchar[])
) AS v(name, app_types)
CROSS JOIN actor
CROSS JOIN bd
WHERE NOT EXISTS (
    SELECT 1
    FROM public.health_facility_type hft
    WHERE lower(hft.name) = lower(v.name)
      AND (hft.country_id = bd.country_id OR hft.country_id IS NULL)
      AND hft.is_deleted = false
);

WITH bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
UPDATE public.health_facility_type hft
SET country_id = bd.country_id,
    is_active = true,
    is_deleted = false
FROM bd
WHERE lower(hft.name) IN ('community clinic', 'general hospital', 'upazila health complex')
  AND (hft.country_id IS NULL OR hft.country_id = bd.country_id)
  AND hft.country_id IS DISTINCT FROM bd.country_id;
