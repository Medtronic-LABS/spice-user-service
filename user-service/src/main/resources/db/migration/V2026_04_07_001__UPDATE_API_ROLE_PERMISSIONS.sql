-- Idempotent API_ROLE_PERMISSION alignment migration
-- Applies role assignment rules and inserts missing API permission rows.

-- ============================================================
-- 1) Service-based role assignment rules (existing rows)
-- Rule 1: USER_SERVICE, SPICE_SERVICE, ADMIN_SERVICE => REGION_ADMIN
-- ============================================================
UPDATE public.api_role_permission arp
SET roles = array_append(COALESCE(arp.roles, ARRAY[]::varchar[]), 'REGION_ADMIN'),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE arp.type = 'API_PERMISSION'
  AND arp.is_deleted = false
  AND arp.service_name IN ('USER_SERVICE', 'SPICE_SERVICE', 'ADMIN_SERVICE')
  AND NOT ('REGION_ADMIN' = ANY(COALESCE(arp.roles, ARRAY[]::varchar[])));

-- ============================================================
-- 2) Service-based role assignment rules (existing rows)
-- Rule 2: OFFLINE_SERVICE, NOTIFICATION_SERVICE, FHIR_MAPPER_SERVICE => SHASTIYA_KORMI
-- ============================================================
UPDATE public.api_role_permission arp
SET roles = array_append(COALESCE(arp.roles, ARRAY[]::varchar[]), 'SHASTIYA_KORMI'),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE arp.type = 'API_PERMISSION'
  AND arp.is_deleted = false
  AND arp.service_name IN ('OFFLINE_SERVICE', 'NOTIFICATION_SERVICE', 'FHIR_MAPPER_SERVICE')
  AND NOT ('SHASTIYA_KORMI' = ANY(COALESCE(arp.roles, ARRAY[]::varchar[])));

-- ============================================================
-- 3) Pattern-based override (existing rows)
-- Rule 3: APIs containing /static-data or /offline-sync => SHASTIYA_KORMI
-- ============================================================
UPDATE public.api_role_permission arp
SET roles = array_append(COALESCE(arp.roles, ARRAY[]::varchar[]), 'SHASTIYA_KORMI'),
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE arp.type = 'API_PERMISSION'
  AND arp.is_deleted = false
  AND (
      arp.api ILIKE '%/static-data%'
      OR arp.api ILIKE '%/offline-sync%'
  )
  AND NOT ('SHASTIYA_KORMI' = ANY(COALESCE(arp.roles, ARRAY[]::varchar[])));

-- ============================================================
-- 4) Insert missing APIs identified from current controllers
--    in user-service / spice-service / admin-service.
--    (Only missing rows are inserted)
-- ============================================================
WITH desired_permissions AS (
    SELECT *
    FROM (
        VALUES
            -- USER_SERVICE
            ('POST', '/user/update-password/{token}', ARRAY['REGION_ADMIN']::varchar[], 'USER_SERVICE'),
            ('POST', '/user/forgot-password/sms/{username}/{appType}', ARRAY['REGION_ADMIN']::varchar[], 'USER_SERVICE'),
            ('GET',  '/user/reset-password/sms/{url}', ARRAY['REGION_ADMIN']::varchar[], 'USER_SERVICE'),
            ('PUT',  '/organization/update-country-display-values', ARRAY['REGION_ADMIN']::varchar[], 'USER_SERVICE'),

            -- SPICE_SERVICE
            ('POST', '/static-data/meta-data/users-and-facilities', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/community-profile/list', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/follow-up/create', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/follow-up/list', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/follow-up/update', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/follow-up/criteria', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/ncd/history-summary', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/household-member-link/create', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/household-member-link/list', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/household-member-link/update', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/household-member-link/update-member', ARRAY['REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),

            -- ADMIN_SERVICE
            ('POST', '/village/household-sequence', ARRAY['REGION_ADMIN']::varchar[], 'ADMIN_SERVICE'),
            ('POST', '/village/member-sequence', ARRAY['REGION_ADMIN']::varchar[], 'ADMIN_SERVICE'),
            ('POST', '/sub-villages-by-ids', ARRAY['REGION_ADMIN']::varchar[], 'ADMIN_SERVICE'),
            ('POST', '/sub-villages-by-village-ids', ARRAY['REGION_ADMIN']::varchar[], 'ADMIN_SERVICE'),
            ('POST', '/unlinked-sub-villages-list', ARRAY['REGION_ADMIN']::varchar[], 'ADMIN_SERVICE')
    ) AS t(method, api, roles, service_name)
), inserted AS (
    INSERT INTO public.api_role_permission
        (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
    SELECT
        d.method,
        d.api,
        d.roles,
        d.service_name,
        'API_PERMISSION',
        1,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        true,
        false
    FROM desired_permissions d
    WHERE NOT EXISTS (
        SELECT 1
        FROM public.api_role_permission a
        WHERE a.method = d.method
          AND a.api = d.api
          AND a.service_name = d.service_name
          AND a.type = 'API_PERMISSION'
          AND a.is_deleted = false
    )
    RETURNING id
)
UPDATE public.api_role_permission a
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(a.roles, ARRAY[]::varchar[]) || d.roles) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM desired_permissions d
WHERE a.method = d.method
  AND a.api = d.api
  AND a.service_name = d.service_name
  AND a.type = 'API_PERMISSION';
