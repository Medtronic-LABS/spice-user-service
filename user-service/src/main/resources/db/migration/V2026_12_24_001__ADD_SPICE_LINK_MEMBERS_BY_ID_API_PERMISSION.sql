-- SimpleApp patient linking (UHIS-2857): admin-service reads the UHIS members named by the migration's offline-sync records
-- through fhir-mapper POST /spice-link/members-by-id (SpiceFhirLookup), as the SUPER_ADMIN who uploads. Same role as the other
-- /spice-link calls (V2026_12_10_000); without this row the call is refused with 401. Read-only API, no table change.
--
-- Rollback: UPDATE public.api_role_permission SET is_active = false WHERE api = '/spice-link/members-by-id'
--           AND service_name = 'FHIR_MAPPER_SERVICE' AND "method" = 'POST';
INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    ('POST', '/spice-link/members-by-id', ARRAY['SUPER_ADMIN']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;
