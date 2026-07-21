-- Tele Support patient record API for NURSE and CHCP roles
INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/tele-support/patient-record', ARRAY['NURSE', 'CHCP'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['NURSE', 'CHCP']
        )
    )
),
updated_at = CURRENT_TIMESTAMP;
