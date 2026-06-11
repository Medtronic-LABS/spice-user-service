-- For users with AREA_MANAGER or DIVISIONAL_MANAGER roles, replace "web" with "admin"
-- in suite_access while preserving all other access values.

WITH am_dm_roles AS (
    SELECT r.id AS role_id
    FROM public.role r
    WHERE r.name IN ('AREA_MANAGER', 'DIVISIONAL_MANAGER')
      AND r.is_deleted = false
      AND r.is_active = true
), am_dm_users AS (
    SELECT DISTINCT ur.user_id
    FROM public.user_role ur
    INNER JOIN am_dm_roles ON am_dm_roles.role_id = ur.role_id
)
UPDATE public."user" u
SET suite_access = array_replace(u.suite_access, 'web', 'admin'),
    updated_at = CURRENT_TIMESTAMP
FROM am_dm_users
WHERE u.id = am_dm_users.user_id
  AND u.is_deleted = false
  AND 'web' = ANY(u.suite_access);
