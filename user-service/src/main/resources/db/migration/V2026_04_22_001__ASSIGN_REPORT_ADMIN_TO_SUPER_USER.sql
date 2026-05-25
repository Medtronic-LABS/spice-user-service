-- Assigning Report Admin Role To Super User to access Reports Dashboard
INSERT INTO public.user_role (user_id, role_id)
SELECT u.id, r.id
FROM public."user" u
JOIN public.role r
  ON r.name = 'REPORT_ADMIN'
 AND r.is_deleted = false
 AND r.is_active = true
WHERE lower(u.username) = lower('superuser@test.com')
  AND u.is_deleted = false
  AND NOT EXISTS (
    SELECT 1
    FROM public.user_role ur
    WHERE ur.user_id = u.id
      AND ur.role_id = r.id
  );
