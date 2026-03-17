-- Create/normalize Bangladesh region_admin and ensure admin menus are available.

-- 0) Seed baseline cultures from working snapshot (spice_uhis_db_v2.sql).
INSERT INTO public.culture
    (id, name, code, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types)
SELECT
    1, 'English', 'en', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, ARRAY['COMMUNITY']::varchar[]
WHERE NOT EXISTS (SELECT 1 FROM public.culture WHERE id = 1);

INSERT INTO public.culture
    (id, name, code, is_active, is_deleted, created_by, updated_by, created_at, updated_at, app_types)
SELECT
    2, 'বাংলা (Bangla)', 'bn', true, false, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, ARRAY['COMMUNITY']::varchar[]
WHERE NOT EXISTS (SELECT 1 FROM public.culture WHERE id = 2);

UPDATE public.culture
SET name = 'English',
    code = 'en',
    is_active = true,
    is_deleted = false,
    app_types = ARRAY['COMMUNITY']::varchar[],
    updated_at = CURRENT_TIMESTAMP
WHERE id = 1;

UPDATE public.culture
SET name = 'বাংলা (Bangla)',
    code = 'bn',
    is_active = true,
    is_deleted = false,
    app_types = ARRAY['COMMUNITY']::varchar[],
    updated_at = CURRENT_TIMESTAMP
WHERE id = 2
   OR lower(code) = lower('bg');

-- 1) Normalize superuser to Bangladesh and ensure SUPER_ADMIN mapping.
WITH bd AS (
    SELECT id AS country_id, tenant_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), su AS (
    SELECT id AS user_id
    FROM public."user"
    WHERE lower(username) = lower('superuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
UPDATE public."user" u
SET country_id = bd.country_id,
    tenant_id = bd.tenant_id,
    culture_id = COALESCE(
        (SELECT c.id
         FROM public.culture c
         WHERE lower(c.code) = lower('bn')
           AND c.is_deleted = false
         ORDER BY c.id
         LIMIT 1),
        u.culture_id
    ),
    is_active = true,
    is_deleted = false,
    updated_by = su.user_id,
    updated_at = CURRENT_TIMESTAMP
FROM bd, su
WHERE u.id = su.user_id;

WITH bd AS (
    SELECT tenant_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), su AS (
    SELECT id AS user_id
    FROM public."user"
    WHERE lower(username) = lower('superuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.user_organization (user_id, organization_id)
SELECT su.user_id, bd.tenant_id
FROM su, bd
WHERE bd.tenant_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1
    FROM public.user_organization uo
    WHERE uo.user_id = su.user_id
      AND uo.organization_id = bd.tenant_id
  );

WITH su AS (
    SELECT id AS user_id
    FROM public."user"
    WHERE lower(username) = lower('superuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), sa AS (
    SELECT id AS role_id
    FROM public.role
    WHERE name = 'SUPER_ADMIN'
      AND is_deleted = false
      AND is_active = true
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.user_role (user_id, role_id)
SELECT su.user_id, sa.role_id
FROM su, sa
WHERE NOT EXISTS (
    SELECT 1
    FROM public.user_role ur
    WHERE ur.user_id = su.user_id
      AND ur.role_id = sa.role_id
);

-- 2) Create/normalize region_admin user.
WITH su AS (
    SELECT id AS superuser_id, password, timezone_id, culture_id
    FROM public."user"
    WHERE lower(username) = lower('superuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), bd AS (
    SELECT c.id AS country_id, c.tenant_id, c.phone_number_code
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
), existing AS (
    SELECT id
    FROM public."user"
    WHERE lower(username) = lower('region_admin')
    ORDER BY id
    LIMIT 1
)
INSERT INTO public."user"
    (first_name, last_name, middle_name, gender, phone_number, address,
     username, password, is_blocked, blocked_date, country_code,
     forget_password_token, forget_password_time, forget_password_count,
     invalid_login_attempts, suite_access, invalid_login_time, invalid_reset_time,
     is_password_reset_enabled, password_reset_attempts,
     country_id, timezone_id, tenant_id, fhir_id,
     created_by, updated_by, created_at, updated_at, is_active, is_deleted,
     last_logged_in, forget_password_short_token, insight_id, community_unit_id,
     designation_id, is_terms_and_conditions_accepted, culture_id, email)
SELECT
    'Region',
    'Admin',
    NULL,
    NULL,
    '8800000001',
    NULL,
    'region_admin',
    su.password,
    false,
    NULL,
    bd.phone_number_code,
    NULL,
    NULL,
    0,
    0,
    ARRAY['admin']::varchar[],
    NULL,
    NULL,
    false,
    0,
    bd.country_id,
    su.timezone_id,
    bd.tenant_id,
    NULL,
    su.superuser_id,
    su.superuser_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    false,
    COALESCE(
        (SELECT c.id
         FROM public.culture c
         WHERE lower(c.code) = lower('bn')
           AND c.is_deleted = false
         ORDER BY c.id
         LIMIT 1),
        su.culture_id
    ),
    'region_admin@bangladesh.local'
FROM su, bd
WHERE NOT EXISTS (SELECT 1 FROM existing);

WITH su AS (
    SELECT id AS superuser_id, password, timezone_id, culture_id
    FROM public."user"
    WHERE lower(username) = lower('superuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), bd AS (
    SELECT c.id AS country_id, c.tenant_id, c.phone_number_code
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
)
UPDATE public."user" u
SET password = su.password,
    country_code = bd.phone_number_code,
    country_id = bd.country_id,
    tenant_id = bd.tenant_id,
    suite_access = ARRAY['admin']::varchar[],
    is_active = true,
    is_deleted = false,
    timezone_id = su.timezone_id,
    culture_id = COALESCE(
        (SELECT c.id
         FROM public.culture c
         WHERE lower(c.code) = lower('bn')
           AND c.is_deleted = false
         ORDER BY c.id
         LIMIT 1),
        su.culture_id
    ),
    updated_by = su.superuser_id,
    updated_at = CURRENT_TIMESTAMP,
    email = COALESCE(u.email, 'region_admin@bangladesh.local')
FROM su, bd
WHERE lower(u.username) = lower('region_admin');

WITH ra AS (
    SELECT id AS user_id
    FROM public."user"
    WHERE lower(username) = lower('region_admin')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), ra_role AS (
    SELECT id AS role_id
    FROM public.role
    WHERE name = 'REGION_ADMIN'
      AND is_deleted = false
      AND is_active = true
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.user_role (user_id, role_id)
SELECT ra.user_id, ra_role.role_id
FROM ra, ra_role
WHERE NOT EXISTS (
    SELECT 1
    FROM public.user_role ur
    WHERE ur.user_id = ra.user_id
      AND ur.role_id = ra_role.role_id
);

WITH bd AS (
    SELECT tenant_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), ra AS (
    SELECT id AS user_id
    FROM public."user"
    WHERE lower(username) = lower('region_admin')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.user_organization (user_id, organization_id)
SELECT ra.user_id, bd.tenant_id
FROM ra, bd
WHERE bd.tenant_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1
    FROM public.user_organization uo
    WHERE uo.user_id = ra.user_id
      AND uo.organization_id = bd.tenant_id
  );

-- 3) Create/normalize job_admin user (jobuser@test.com) and map JOB_USER role.
WITH su AS (
    SELECT id AS superuser_id, password, timezone_id, culture_id
    FROM public."user"
    WHERE lower(username) = lower('superuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), bd AS (
    SELECT c.id AS country_id, c.tenant_id, c.phone_number_code
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
), existing AS (
    SELECT id
    FROM public."user"
    WHERE lower(username) = lower('jobuser@test.com')
    ORDER BY id
    LIMIT 1
)
INSERT INTO public."user"
    (first_name, last_name, middle_name, gender, phone_number, address,
     username, password, is_blocked, blocked_date, country_code,
     forget_password_token, forget_password_time, forget_password_count,
     invalid_login_attempts, suite_access, invalid_login_time, invalid_reset_time,
     is_password_reset_enabled, password_reset_attempts,
     country_id, timezone_id, tenant_id, fhir_id,
     created_by, updated_by, created_at, updated_at, is_active, is_deleted,
     last_logged_in, forget_password_short_token, insight_id, community_unit_id,
     designation_id, is_terms_and_conditions_accepted, culture_id, email)
SELECT
    'Job',
    'Admin',
    NULL,
    NULL,
    '8800000002',
    NULL,
    'jobuser@test.com',
    su.password,
    false,
    NULL,
    bd.phone_number_code,
    NULL,
    NULL,
    0,
    0,
    ARRAY['job']::varchar[],
    NULL,
    NULL,
    false,
    0,
    bd.country_id,
    su.timezone_id,
    bd.tenant_id,
    NULL,
    su.superuser_id,
    su.superuser_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    false,
    COALESCE(
        (SELECT c.id
         FROM public.culture c
         WHERE lower(c.code) = lower('bn')
           AND c.is_deleted = false
         ORDER BY c.id
         LIMIT 1),
        su.culture_id
    ),
    'jobuser@test.com'
FROM su, bd
WHERE NOT EXISTS (SELECT 1 FROM existing);

WITH su AS (
    SELECT id AS superuser_id, password, timezone_id, culture_id
    FROM public."user"
    WHERE lower(username) = lower('superuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), bd AS (
    SELECT c.id AS country_id, c.tenant_id, c.phone_number_code
    FROM public.country c
    WHERE lower(c.name) = lower('Bangladesh')
      AND c.is_deleted = false
    ORDER BY c.id
    LIMIT 1
)
UPDATE public."user" u
SET password = su.password,
    country_code = bd.phone_number_code,
    country_id = bd.country_id,
    tenant_id = bd.tenant_id,
    suite_access = ARRAY['job']::varchar[],
    is_active = true,
    is_deleted = false,
    timezone_id = su.timezone_id,
    culture_id = COALESCE(
        (SELECT c.id
         FROM public.culture c
         WHERE lower(c.code) = lower('bn')
           AND c.is_deleted = false
         ORDER BY c.id
         LIMIT 1),
        su.culture_id
    ),
    updated_by = su.superuser_id,
    updated_at = CURRENT_TIMESTAMP,
    email = COALESCE(u.email, 'jobuser@test.com')
FROM su, bd
WHERE lower(u.username) = lower('jobuser@test.com');

WITH ju AS (
    SELECT id AS user_id
    FROM public."user"
    WHERE lower(username) = lower('jobuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), ju_role AS (
    SELECT id AS role_id
    FROM public.role
    WHERE name = 'JOB_USER'
      AND is_deleted = false
      AND is_active = true
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.user_role (user_id, role_id)
SELECT ju.user_id, ju_role.role_id
FROM ju, ju_role
WHERE NOT EXISTS (
    SELECT 1
    FROM public.user_role ur
    WHERE ur.user_id = ju.user_id
      AND ur.role_id = ju_role.role_id
);

WITH bd AS (
    SELECT tenant_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), ju AS (
    SELECT id AS user_id
    FROM public."user"
    WHERE lower(username) = lower('jobuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.user_organization (user_id, organization_id)
SELECT ju.user_id, bd.tenant_id
FROM ju, bd
WHERE bd.tenant_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1
    FROM public.user_organization uo
    WHERE uo.user_id = ju.user_id
      AND uo.organization_id = bd.tenant_id
  );

-- 4) Ensure Bangladesh admin menus exist and are non-empty for SUPER_USER, SUPER_ADMIN, REGION_ADMIN.
WITH payload AS (
    SELECT
        '[{"BY_REGION":[{"name":"REGION","order":1,"route":"/region/:regionId/:tenantId","displayName":"Region"},{"name":"LAB_TEST_DATABASE_BY_REGION","order":2,"route":"/region/:regionId/:tenantId/lab-test","displayName":"Lab/Imaging Database"},{"name":"MEDICATION_DATABASE_BY_REGION","order":3,"route":"/region/:regionId/:tenantId/medication/list","displayName":"Medication Database"},{"name":"HEALTH_FACILITY_BY_REGION","order":4,"route":"/region/:regionId/:tenantId/health-facility","displayName":"Health Facility"},{"name":"USERS_BY_REGION","order":5,"route":"/region/:regionId/:tenantId/user","displayName":"Users"}],"BY_HEALTH_FACILITY":[{"name":"REGION","order":1,"route":"/region/:regionId/:tenantId","displayName":"Region"},{"name":"LAB_TEST_DATABASE_BY_REGION","order":2,"route":"/region/:regionId/:tenantId/lab-test","displayName":"Lab/Imaging Database"},{"name":"MEDICATION_DATABASE_BY_REGION","order":3,"route":"/region/:regionId/:tenantId/medication/list","displayName":"Medication Database"},{"name":"HEALTH_FACILITY_BY_REGION","order":4,"route":"/region/:regionId/:tenantId/health-facility","displayName":"Health Facility"},{"name":"USERS_BY_REGION","order":5,"route":"/region/:regionId/:tenantId/user","displayName":"Users"}]}]'::jsonb AS menu_json
), roles AS (
    SELECT unnest(ARRAY['SUPER_USER', 'SUPER_ADMIN', 'REGION_ADMIN']) AS role_name
), bd AS (
    SELECT id AS country_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), su AS (
    SELECT id AS superuser_id
    FROM public."user"
    WHERE lower(username) = lower('superuser@test.com')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), updated AS (
    UPDATE public.menu m
    SET menu = payload.menu_json,
        meta = NULL,
        meta_forms = NULL,
        app_types = ARRAY['COMMUNITY']::varchar[],
        is_active = true,
        is_deleted = false,
        updated_by = su.superuser_id,
        updated_at = CURRENT_TIMESTAMP
    FROM payload, roles, bd, su
    WHERE m.role_name = roles.role_name
      AND m.country_id = bd.country_id
    RETURNING m.role_name, m.country_id
)
INSERT INTO public.menu
    (role_name, menu, meta, meta_forms, created_by, updated_by, created_at, updated_at,
     is_active, is_deleted, country_id, app_types, json_display_values)
SELECT
    roles.role_name,
    payload.menu_json,
    NULL,
    NULL,
    su.superuser_id,
    su.superuser_id,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    true,
    false,
    bd.country_id,
    ARRAY['COMMUNITY']::varchar[],
    NULL
FROM roles, payload, bd, su
WHERE NOT EXISTS (
    SELECT 1
    FROM public.menu m
    WHERE m.role_name = roles.role_name
      AND m.country_id = bd.country_id
      AND m.is_deleted = false
);
