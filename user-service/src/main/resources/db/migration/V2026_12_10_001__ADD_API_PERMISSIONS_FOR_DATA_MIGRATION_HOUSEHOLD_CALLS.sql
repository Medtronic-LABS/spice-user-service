-- UHIS-3586 follow-up: household API permissions for the data-migration scripts.
--
-- With the MOBILE_APP_ROLES bypass retired, these migration calls (missed by the audit behind
-- V2026_12_10_000) have no matching api_role_permission row:
--   - SHASTIYA_KORMI: POST /household/update and /household/update-member. The household fix
--     scripts (guardian links, Shasthya Shebika id, household head) log in as each SK.
--   - SHASTIYA_KORMI / FO / PO / NURSE / CHCP: POST /household/member/fhir-ids-by-national-ids.
--     The NCD and RMNCH patient scripts look members up by national id while logged in as the
--     original creator's role. Before this migration the endpoint had no row on either service.
-- spice-service forwards each call to the same path on fhir-mapper with the caller's identity,
-- so both services need the grant.
--
-- 6 rows, 14 role grants. Idempotent: each row is inserted or, if it already exists, has the
-- listed roles unioned into its existing roles. No role is ever removed.

INSERT INTO public.api_role_permission
    ("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    -- SPICE_SERVICE
    ('POST', '/household/update', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/household/update-member', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/household/member/fhir-ids-by-national-ids', ARRAY['SHASTIYA_KORMI', 'FO', 'PO', 'NURSE', 'CHCP']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    -- FHIR_MAPPER_SERVICE
    ('POST', '/household/update', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/household/update-member', ARRAY['SHASTIYA_KORMI']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false),
    ('POST', '/household/member/fhir-ids-by-national-ids', ARRAY['SHASTIYA_KORMI', 'FO', 'PO', 'NURSE', 'CHCP']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || EXCLUDED.roles))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;
