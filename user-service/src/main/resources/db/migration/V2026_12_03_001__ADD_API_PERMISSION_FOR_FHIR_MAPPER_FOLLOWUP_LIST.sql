-- UHIS-3586 follow-up: spice-service's /patient/followup-list (granted to HE, NON_TECHNICAL_TELECOUNSELOR,
-- NURSE, TECHNICAL_TELECOUNSELOR) forwards the caller's own bearer token to fhir-mapper's own
-- /patient/followup-list - a hidden internal hop that had zero api_role_permission rows, missed by
-- the earlier call-graph audit because fhir-mapper's own entry points don't include this path at all.
-- Found live via the QA automation role-permission suite (2026-12-03). Unions the new roles into any
-- existing row rather than overwriting its current roles.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/followup-list', ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE', 'TECHNICAL_TELECOUNSELOR']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;
