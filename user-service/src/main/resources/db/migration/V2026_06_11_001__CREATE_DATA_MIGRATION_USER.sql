-- Create/normalize data_migration user (mirrors region_admin setup).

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
    WHERE lower(username) = lower('data_migration')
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
    'Data',
    'Migration',
    NULL,
    NULL,
    '8800000003',
    NULL,
    'data_migration',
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
    'datamigration@test.com'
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
    email = COALESCE(u.email, 'datamigration@test.com')
FROM su, bd
WHERE lower(u.username) = lower('data_migration');

WITH dm AS (
    SELECT id AS user_id
    FROM public."user"
    WHERE lower(username) = lower('data_migration')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), dm_role AS (
    SELECT id AS role_id
    FROM public.role
    WHERE name = 'SUPER_ADMIN'
      AND is_deleted = false
      AND is_active = true
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.user_role (user_id, role_id)
SELECT dm.user_id, dm_role.role_id
FROM dm, dm_role
WHERE NOT EXISTS (
    SELECT 1
    FROM public.user_role ur
    WHERE ur.user_id = dm.user_id
      AND ur.role_id = dm_role.role_id
);

WITH bd AS (
    SELECT tenant_id
    FROM public.country
    WHERE lower(name) = lower('Bangladesh')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
), dm AS (
    SELECT id AS user_id
    FROM public."user"
    WHERE lower(username) = lower('data_migration')
      AND is_deleted = false
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.user_organization (user_id, organization_id)
SELECT dm.user_id, bd.tenant_id
FROM dm, bd
WHERE bd.tenant_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1
    FROM public.user_organization uo
    WHERE uo.user_id = dm.user_id
      AND uo.organization_id = bd.tenant_id
  );
