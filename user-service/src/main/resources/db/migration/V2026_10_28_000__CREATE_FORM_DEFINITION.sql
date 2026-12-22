-- UHIS-3238 (E3-6): versioned form definition, created empty (Tech Spec F5).
--
-- Phase 3 will publish forms into it and Phase 4 will add the draft step in the UI, so `status` and `version`
-- exist from the start and neither phase needs a schema change. Nothing reads or writes this table in Phase 1.
--
-- clinical_workflow_id and country_id are nullable (a form for every workflow or country), so uniqueness is
-- enforced on coalesce(..., 0), the same way as uq_menu_role_country_app_types. A plain UNIQUE would let
-- duplicate null-country rows through.
--
-- Idempotent: the table and index are created only if missing.
CREATE TABLE IF NOT EXISTS public.form_definition (
    id                   serial PRIMARY KEY,
    form_type            varchar NOT NULL,
    clinical_workflow_id bigint REFERENCES public.clinical_workflow (id),
    country_id           bigint REFERENCES public.country (id),
    version              integer NOT NULL DEFAULT 1,
    status               varchar NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    form_input           text,
    hash                 varchar,
    published_by         bigint,
    published_at         timestamp with time zone,
    created_by           bigint,
    updated_by           bigint,
    created_at           timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at           timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    is_active            boolean DEFAULT true,
    is_deleted           boolean DEFAULT false
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_form_definition_form_workflow_country_version
    ON public.form_definition (form_type, coalesce(clinical_workflow_id, 0), coalesce(country_id, 0), version);

-- Workflow Builder V1 (UHIS-3819..3828): draft, publish, versions, history, display name, eligibility, translations
-- and permissions, added to this Phase 1 migration. It uses only Phase 1 tables (Tech Spec F5 and 7.3); no table is added.
--
--  * public.form_definition (above) keeps every version of every form: at most one DRAFT, exactly
--    one PUBLISHED (what form_meta holds, so what phones get) and any number of ARCHIVED. A workflow's own version
--    (which form versions it is made of, its display name, eligibility, reviewed translations, change list, who
--    published it when) is one more row of the same table with form type 'workflow:<key>', e.g. 'workflow:anc'.
--    Phones never get those rows: /static-data/form-data reads only a workflow's form types.
--  * Who did what is in public.audit_log (Phase 1): the audit listener records every form_definition write.
--  * Access: public.api_role_permission (Phase 1). A role holds a builder permission when it may call its API:
--      workflow.view       GET  /workflow-builder/workflows
--      workflow.edit       PUT  /workflow-builder/workflows/{key}/forms/{formType}/draft
--      workflow.translate  PUT  /workflow-builder/workflows/{key}/translations
--      workflow.publish    POST /workflow-builder/workflows/{key}/publish
--    Super users hold all four (checked in spice-service). SUPER_ADMIN is given every builder API, so the
--    administrators who use the portal today keep the same access.
--  * The builder is switched on with the Phase 1 switch CONFIG_VERSION_ENABLED: a publish reaches running phones by
--    raising config:version.
--
-- Idempotent.

-- One draft and one live row per form (and per workflow), even when two saves arrive at the same moment.
CREATE UNIQUE INDEX IF NOT EXISTS uq_form_definition_one_draft
    ON public.form_definition (form_type, coalesce(clinical_workflow_id, 0), coalesce(country_id, 0))
    WHERE status = 'DRAFT' AND is_deleted = false;

CREATE UNIQUE INDEX IF NOT EXISTS uq_form_definition_one_published
    ON public.form_definition (form_type, coalesce(clinical_workflow_id, 0), coalesce(country_id, 0))
    WHERE status = 'PUBLISHED' AND is_deleted = false;

INSERT INTO public.api_role_permission
    (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
SELECT v.method, v.api, ARRAY['SUPER_ADMIN']::varchar[], 'SPICE_SERVICE', 'API_PERMISSION', 1, 1,
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false
FROM (VALUES ('GET', '/clinical-forms/workflows'),
             ('GET', '/workflow-builder/permissions'),
             ('GET', '/workflow-builder/workflows'),
             ('GET', '/workflow-builder/workflows/{key}/draft'),
             ('PUT', '/workflow-builder/workflows/{key}/forms/{formType}/draft'),
             ('PUT', '/workflow-builder/workflows/{key}/details/draft'),
             ('DELETE', '/workflow-builder/workflows/{key}/draft'),
             ('POST', '/workflow-builder/workflows/{key}/publish'),
             ('GET', '/workflow-builder/workflows/{key}/versions'),
             ('POST', '/workflow-builder/workflows/{key}/versions/{version}/restore'),
             ('GET', '/workflow-builder/workflows/{key}/translations'),
             ('PUT', '/workflow-builder/workflows/{key}/translations'),
             ('GET', '/workflow-builder/workflows/{key}/translations/export'),
             ('POST', '/workflow-builder/workflows/{key}/translations/import')) AS v(method, api)
WHERE NOT EXISTS (
    SELECT 1
    FROM public.api_role_permission p
    WHERE p.method = v.method
      AND p.api = v.api
      AND p.service_name = 'SPICE_SERVICE'
      AND p.type = 'API_PERMISSION'
      AND p.is_deleted = false
);

-- The Workflows screen's list (GET /clinical-forms/workflows, the same with the builder on or off) is the table
-- workflow_catalog (V2026_12_16_103__CREATE_WORKFLOW_CATALOG.sql), not a form_definition row.
