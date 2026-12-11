-- UHIS-3586 follow-up: live end-to-end testing of offline-service's POST /offline-sync/fetch-synced-data
-- (the SK mobile app's sync flow) and the nurse edit-patient/direct-register flows found that the
-- UHIS-3586/3586-follow-up call-graph audit missed twelve API+service combinations still relying on
-- the retired MOBILE_APP_ROLES/WEB_BYPASS_ROLES bypass:
--   - POST /household/list/v2        @ FHIR_MAPPER_SERVICE (spice-service's own hop was already granted
--                                      CHCP/FO/PO/SHASTIYA_KORMI by V2026_12_03_000, but never forwarded
--                                      to the fhir-mapper hop that call makes internally)
--   - POST /household/member/list/v2 @ FHIR_MAPPER_SERVICE (same gap as above)
--   - POST /patient/pregnancy/info   @ SPICE_SERVICE and @ FHIR_MAPPER_SERVICE (no grant existed at
--                                      either hop - only the "-by-member" variant was covered)
--   - POST /assessment/referral-facility-types @ FHIR_MAPPER_SERVICE (internal-only hop, enrichment
--                                      for /follow-up/list; degrades gracefully but silently drops data
--                                      for every caller without this)
--   - POST /follow-up/list           @ SPICE_SERVICE (only had REGION_ADMIN; the mobile/offline-sync
--                                      callers use the plain variant, not /follow-up/list/v2)
--   - POST /patient/patientDetails   @ FHIR_MAPPER_SERVICE (spice-service's own hop already granted
--                                      REGION_ADMIN/SHASTIYA_KORMI/CHW/NURSE, never forwarded)
--   - POST /patient/update           @ FHIR_MAPPER_SERVICE (same gap as patientDetails)
--   - POST /screening/dashboard-count @ FHIR_MAPPER_SERVICE (same gap; distinct from the already-covered
--                                      /screening/fo-dashboard-count and /screening/po-dashboard-count)
--   - POST /patientvisit/create       @ FHIR_MAPPER_SERVICE (spice-service's own hop already granted
--                                      REGION_ADMIN/SHASTIYA_KORMI/CHW/CHCP/NURSE, never forwarded)
--   - POST /assessment/create         @ FHIR_MAPPER_SERVICE (zero rows for any role; SPICE_SERVICE
--                                      has CHW/REGION_ADMIN/SHASTIYA_KORMI but the nurse direct-register
--                                      medical-review step needs NURSE here too)
--   - POST /household/member/id       @ FHIR_MAPPER_SERVICE (had HE/TECHNICAL_TELECOUNSELOR/PO/CHCP/
--                                      NON_TECHNICAL_TELECOUNSELOR/FO/NURSE already - missing SHASTIYA_KORMI)
--   - POST /patient/member-details    @ SPICE_SERVICE (had CHCP/FO/PO - missing SHASTIYA_KORMI; currently
--                                      masked since spice-service itself isn't yet rebuilt on 3586, but
--                                      will break once it is, same as /patient/pregnancy/info above)
-- Confirmed live: all twelve produced "No matching roles found" / 401 against a genuinely-rebuilt
-- feature/uhis-3586 stack for user kaliganj_sk (role SHASTIYA_KORMI) and the nurse edit-patient/
-- direct-register smoke tests (role NURSE). Granted roles below match the existing sibling grant for
-- the same caller/fan-out at each API's nearest covered analogue (/household/list/v2's SPICE_SERVICE
-- grant, /follow-up/list/v2's SPICE_SERVICE grant, and - for the rest - the API's own existing
-- SPICE_SERVICE grant).

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/list/v2', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/member/list/v2', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/pregnancy/info', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/pregnancy/info', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/assessment/referral-facility-types', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/follow-up/list', ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHCP', 'FO', 'PO', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/patientDetails', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/update', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/screening/dashboard-count', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patientvisit/create', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/assessment/create', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/member/id', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/member-details', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

-- Full call-graph audit (2026-12-07): cross-referenced every endpoint spice-service's own
-- FhirServiceApiInterface calls (158 total) against FHIR_MAPPER_SERVICE's existing grants. 135 had
-- zero coverage for any role. The 30 below are the subset where an identically-named entry point is
-- already granted at SPICE_SERVICE - the same role set is granted here, matching the established
-- pattern confirmed correct for every endpoint fixed above (household/list/v2, patientDetails, etc.).
-- The remaining ~105 (no identically-named SPICE_SERVICE entry point, needing real call-graph tracing)
-- and the equivalent audit for admin-service/offline-service/user-service's own fhir-mapper calls are
-- still outstanding - see the follow-up migration once that tracing is complete.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/bplog/list', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/glucoselog/list', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/create', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/create-member', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/list', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/member/list', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/member/update-signature', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/update', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/update-member', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/investigation/create', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/investigation/details', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/investigation/history-list', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/investigation/list', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/investigation/remove', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medical-review/birth-details', ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medical-review/confirm-diagnosis/update', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medical-review/ncd/details', ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medical-review/ncd/summary-create', ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medical-review/pnc-history', ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/get-by-id', ARRAY['NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/member-assessment-history', ARRAY['SHASTIYA_KORMI', 'PO', 'CHCP', 'FO'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI', 'PO', 'CHCP', 'FO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/offline/list', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/pregnancy/create', ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/pregnancy/details', ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/referral-tickets', ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'SHASTIYA_KORMI', 'REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient-treatment-plan/update', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/validate', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/list', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/prescribed-details', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/screening/create', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;


-- Full call-graph audit, pass 2 (2026-12-07): resolution of the 108 spice-service -> fhir-mapper
-- endpoints that had no identically-named SPICE_SERVICE entry to copy from, plus admin-service /
-- offline-service / user-service's own direct fhir-mapper Feign calls.
--
-- Method: traced each remaining Feign method in FhirServiceApiInterface.java to its real
-- caller chain (service impl -> client-facing @RestController endpoint), then copied that
-- endpoint's EXISTING, already-working permission roles (SPICE_SERVICE / USER_SERVICE) onto a
-- new FHIR_MAPPER_SERVICE row for the internal fhir-mapper path. Where a feign call is reachable
-- from multiple client-facing endpoints, roles are the union across all confirmed entry points.
--
-- IMPORTANT CAVEAT found during this pass: a large majority of the 108 target endpoints' real
-- spice-service client-facing counterparts (e.g. POST /medical-review/bmi, /patient/create,
-- /patient/confirm-diagnosis, and ~60 others) have ZERO existing SPICE_SERVICE permission rows
-- themselves -- the api_role_permission table appears to carry stale path names from before an
-- earlier API restructuring (e.g. a row for bare "/patient-status" instead of the controller's
-- actual "/patient/patient-status", "/patient-lifestyle-details" instead of
-- "/medical-review/patient-lifestyle-details"). With no legitimate role source to copy, those
-- endpoints are intentionally NOT granted here (would be guessing) -- see the remediation report
-- for the full UNRESOLVED list. This is a separate, likely pre-existing SPICE_SERVICE-side gap,
-- out of scope for this pass.
--
-- admin-service's own FhirServiceApiInterface has only one actually-invoked method
-- (updateOrganization) and it already had FHIR_MAPPER_SERVICE coverage -- no new grant needed.
-- offline-service does not call fhir-mapper directly (only spice-service/admin-service/cql-service
-- Feign clients exist there), confirmed via repo-wide grep -- no audit needed for that service.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/assessment/bp-log/latest', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/screening/get-by-person-id', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/household/member/ids', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medical-review/height', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medical-review/weight', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI', 'HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/diagnosis-details', ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/get-diagnosis-details', ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/get-patient-vitals', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/ncd-list', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/ncd-patientDetails', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'TECHNICAL_TELECOUNSELOR', 'CHCP'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE', 'HE', 'NON_TECHNICAL_TELECOUNSELOR', 'TECHNICAL_TELECOUNSELOR', 'CHCP']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/ncd-search/list', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/referral-tickets/create', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/referral-tickets/update', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/update-deceased', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/update-signature', ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['CHW', 'REGION_ADMIN', 'SHASTIYA_KORMI', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/update-tb-status', ARRAY['REGION_ADMIN'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/dispense-prescription/history', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/dispense-prescription/list', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/dispense-prescription/update', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'CHCP', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/ncd-list', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/ncd-update', ARRAY['NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/prescribed-facility-history', ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'CHCP', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/prescription-request/update-prescribed-facility', ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['REGION_ADMIN', 'SHASTIYA_KORMI', 'CHW', 'NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/organization/activate-deactivate', ARRAY['SUPER_ADMIN', 'REGION_ADMIN', 'DISTRICT_ADMIN', 'CHIEFDOM_ADMIN', 'HEALTH_FACILITY_ADMIN', 'INSIGHTS_DEVELOPER', 'INSIGHTS_USER', 'INSIGHTS_SUPER_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'REGION_ADMIN', 'DISTRICT_ADMIN', 'CHIEFDOM_ADMIN', 'HEALTH_FACILITY_ADMIN', 'INSIGHTS_DEVELOPER', 'INSIGHTS_USER', 'INSIGHTS_SUPER_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/update', ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['AREA_MANAGER', 'DIVISIONAL_MANAGER', 'HO']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/delete', ARRAY['DIVISIONAL_MANAGER', 'HO', 'AREA_MANAGER'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['DIVISIONAL_MANAGER', 'HO', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/users/delete', ARRAY['SUPER_ADMIN', 'DIVISIONAL_MANAGER', 'HO', 'AREA_MANAGER'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'DIVISIONAL_MANAGER', 'HO', 'AREA_MANAGER']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/users/activate-deactivate', ARRAY['SUPER_ADMIN', 'REGION_ADMIN', 'DISTRICT_ADMIN', 'CHIEFDOM_ADMIN', 'HEALTH_FACILITY_ADMIN', 'INSIGHTS_DEVELOPER', 'INSIGHTS_USER', 'INSIGHTS_SUPER_ADMIN', 'SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SUPER_ADMIN', 'REGION_ADMIN', 'DISTRICT_ADMIN', 'CHIEFDOM_ADMIN', 'HEALTH_FACILITY_ADMIN', 'INSIGHTS_DEVELOPER', 'INSIGHTS_USER', 'INSIGHTS_SUPER_ADMIN', 'SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

-- Found via the broader QA smoke suite re-run (2026-12-07): /patient/pregnancy/info-by-member
-- @ FHIR_MAPPER_SERVICE was missing SHASTIYA_KORMI (had HE/TECHNICAL_TELECOUNSELOR/PO/CHCP/
-- NON_TECHNICAL_TELECOUNSELOR/FO/NURSE only) - the member-details flow's PW/ANC test uses the SK role.
INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/pregnancy/info-by-member', ARRAY['SHASTIYA_KORMI'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['SHASTIYA_KORMI']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

-- /medical-review/ncd/create: unlike most of the "IMPORTANT CAVEAT" bucket above, this one's real
-- spice-service controller path (@RequestMapping("/medical-review") + @PostMapping("/ncd/create")
-- in MedicalReviewController.java) exactly matches the fhir-mapper path - confirmed zero rows at
-- either hop, not a stale-path mismatch. Confirmed with the user (2026-12-07) that NURSE is the
-- role that uses this (nurse direct-register's medical-review-creation step, part of
-- auth_sync_Nurse_register_test.py's flow).
INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medical-review/ncd/create', ARRAY['NURSE'], 'API_PERMISSION', 'SPICE_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/medical-review/ncd/create', ARRAY['NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['NURSE']
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

-- /medical-review/ncd/date/update: same nurse direct-register flow as /medical-review/ncd/create above --
-- (MedicalReviewServiceImpl#createMedicalReview -> updateNCDAppointment, invoked whenever the request
-- includes nextMedicalReviewDate). Real controller path (@RequestMapping("/medical-review") +
-- @PostMapping("/ncd/date/update") in MedicalReviewController.java) exactly matches the fhir-mapper
-- path - confirmed zero rows at either hop. Confirmed with the user (2026-12-07) that NURSE uses this
-- flow (auth_sync_Nurse_register_test.py).
INSERT INTO public.api_role_permission
    (method, api, roles, type, service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    ('POST', '/medical-review/ncd/date/update', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'SPICE_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || ARRAY['NURSE']::varchar[]))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
    (method, api, roles, type, service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
    ('POST', '/medical-review/ncd/date/update', ARRAY['NURSE']::varchar[], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', -1, -1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE SET
    roles = (SELECT ARRAY(SELECT DISTINCT unnest(COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[]) || ARRAY['NURSE']::varchar[]))),
    is_active = true,
    is_deleted = false,
    updated_at = CURRENT_TIMESTAMP;
