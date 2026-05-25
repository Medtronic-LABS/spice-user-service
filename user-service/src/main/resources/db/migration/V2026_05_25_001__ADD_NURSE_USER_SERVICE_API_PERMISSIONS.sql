-- NURSE calls user-service via spice Feign (e.g. POST /user/user-villages/{id}).
-- V2026_05_04_002 granted NURSE only on SPICE_SERVICE for these paths; user-service
-- AuthenticationFilter checks service_name = USER_SERVICE and returned 401.

UPDATE public.api_role_permission
SET roles = CASE
    WHEN NOT ('NURSE' = ANY(COALESCE(roles, ARRAY[]::VARCHAR[])))
        THEN array_append(roles, 'NURSE')
    ELSE roles
    END,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE service_name = 'USER_SERVICE'
  AND "method" = 'POST'
  AND api IN ('/user/user-villages/*', '/user/peer-supervisor/*');
