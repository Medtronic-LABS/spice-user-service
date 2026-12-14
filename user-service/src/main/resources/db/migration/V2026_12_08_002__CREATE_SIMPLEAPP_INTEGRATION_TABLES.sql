-- ============================================================================================================
-- UHIS-3461: UHIS <-> SimpleApp integration - every table of the integration, in the user-service database
-- ------------------------------------------------------------------------------------------------------------
-- Owned by user-service's Flyway. Used by:
--   * simple-app-service - captures FHIR changes into the outbox (fhir-server's FHIR Subscriptions call its hook; a periodic
--                     sweep catches what a hook missed) and delivers them (worker); every FHIR read and the Subscription
--                     writes go through fhir-mapper, never fhir-server's database. Keeps the patient
--                     and facility identity maps; reads the district gate and cutoff; runs the backfill, SPICE link, SPICE
--                     facility link and facility registration jobs. It connects with DATABASE_URL (this database, as
--                     user-service does) and never migrates it. fhir-server itself is not changed and does not use these tables.
--   * admin-service - the operator APIs under /simpleapp-integration (district gate and cutoff, backfill requests, SPICE
--                     patient / facility link uploads, facility registration). Same database as user-service. Its API
--                     permissions are in V2026_12_01_001__ADD_SIMPLEAPP_INTEGRATION_API_PERMISSIONS.sql.
-- See docs/architecture/UHIS-3461-SimpleApp-UHIS-Technical-Design-Document.md.
--
-- Sections:
--   1. Outbox
--   2. Patient identity map
--   3. Facility identity map (with the manual SimpleApp registration status)
--   4. District: go-live gate and migration cutoff
--   5. Backfill runs
--
-- SPICE uploads have no tables of their own: a live upload writes its result for every SPICE patient / site straight into
-- the identity map of section 2 / 3 (matched = VALIDATED at once, unmatched = INVALID with the reason in error_code; source
-- SPICE_LINK, partition_id = district) and a dry run writes nothing. There is no separate approval step; who ran an upload
-- is in audit_log (SPICE_LINK_LOADED / SPICE_FACILITY_LOADED).
--
-- Audit: there are no integration audit tables. Operator decisions and facility mapping changes are written to the shared
-- audit_log table (V2026_08_01_001__CREATE_AUDIT_LOG_TABLE.sql), entity SimpleAppDistrict (gate and cutoff),
-- SimpleAppFacilityIdentityMap (facility mapping and registration) or IntegrationOutbox (manual reprocess). Patient mapping
-- changes are not audited: the map row keeps its source and times, and audit_log who ran the district's SPICE patient
-- upload.
--
-- Rollback (manual; nothing outside these tables references them), in this order:
--   DROP TABLE IF EXISTS simple_app_integration_backfill_run,
--     simple_app_district, simple_app_facility_identity_map, simple_app_patient_identity_map,
--     simple_app_integration_outbox;
-- ============================================================================================================

-- ------------------------------------------------------------------------------------------------------------
-- 1. Outbox: one row per FHIR resource to synchronise, coalesced to its latest version (unique on resource_type +
--    resource_id; an enqueue only moves resource_version forward). Status values (IntegrationOutboxStatus):
--      PENDING      waiting to be claimed (a retry is PENDING with a future next_retry_at)
--      PROCESSING   claimed by a worker; claimed_by / lease_expires_at are set
--      SUCCESS      the version in resource_version was delivered
--      FAILED       terminal failure; needs an operator
--      BLOCKED      waits for a prerequisite (mapping, district gate, cutoff, SPICE export, ...)
--      UNCONFIRMED  may have been applied by SimpleApp but the answer was lost: never resent automatically
--      EXCLUDED     migrated history (created at or before its district's cutoff): never sent, never retried
--    dispatch_started_at marks a row handed to the synchronisation component; an expired lease WITH it means the
--    outcome is unknown, WITHOUT it the row never reached SimpleApp.
--    dispatched_version (UHIS-3105) is the version handed to SimpleApp. An enqueue moves resource_version forward even
--    while the row is UNCONFIRMED, so this column keeps the version whose request may have been applied apart from a
--    newer queued version: confirming the row cannot record as delivered a version never sent. Set when the worker
--    starts the request (with dispatch_started_at), kept when the outcome is unknown (UNCONFIRMED), cleared by every
--    other outcome and when an UNCONFIRMED row is reconciled or reprocessed. NULL until a request is started.
--    Written only by simple-integration-service's IntegrationOutboxRepository (admin-service only moves BLOCKED rows,
--    which never carry it). Column sizes follow HAPI's.
-- ------------------------------------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS simple_app_integration_outbox (
    outbox_id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    resource_type       character varying(100) NOT NULL,
    resource_id         character varying(64)  NOT NULL,
    resource_version    bigint                 NOT NULL,
    status              character varying(20)  NOT NULL DEFAULT 'PENDING',
    retry_count         integer                NOT NULL DEFAULT 0,
    next_retry_at       timestamp with time zone NOT NULL DEFAULT now(),
    claimed_by          character varying(200),
    lease_expires_at    timestamp with time zone,
    last_error          text,
    created_at          timestamp with time zone NOT NULL DEFAULT now(),
    updated_at          timestamp with time zone NOT NULL DEFAULT now(),
    dispatch_started_at timestamp with time zone,
    -- The version handed to SimpleApp. NULL until a request is started.
    dispatched_version  bigint,
    -- The FHIR partition (district code; 0 = default) the resource is stored in, as the hook, the sweep or the backfill
    -- saw it: the worker reads the resource from that partition through fhir-mapper. NULL only for a row queued without it.
    partition_id        integer,
    CONSTRAINT simple_app_integration_outbox_resource_uq UNIQUE (resource_type, resource_id),
    CONSTRAINT simple_app_integration_outbox_partition_nonneg CHECK (partition_id IS NULL OR partition_id >= 0),
    CONSTRAINT simple_app_integration_outbox_version_positive CHECK (resource_version >= 1),
    CONSTRAINT simple_app_integration_outbox_retry_count_nonneg CHECK (retry_count >= 0),
    CONSTRAINT simple_app_integration_outbox_status_valid
        CHECK (status IN ('PENDING', 'PROCESSING', 'SUCCESS', 'FAILED', 'BLOCKED', 'UNCONFIRMED', 'EXCLUDED')),
    -- A claim is all-or-nothing: PROCESSING rows carry owner + lease, others carry neither.
    CONSTRAINT simple_app_integration_outbox_claim_consistent CHECK (
        (status = 'PROCESSING' AND claimed_by IS NOT NULL AND lease_expires_at IS NOT NULL)
        OR (status <> 'PROCESSING' AND claimed_by IS NULL AND lease_expires_at IS NULL)),
    -- A dispatch marker only makes sense while the row is claimed.
    CONSTRAINT simple_app_integration_outbox_dispatch_consistent CHECK (dispatch_started_at IS NULL OR status = 'PROCESSING'),
    -- Only an in-flight (PROCESSING) or in-doubt (UNCONFIRMED) row carries it, and never ahead of the queued version.
    CONSTRAINT simple_app_integration_outbox_dispatched_version_consistent CHECK (
        dispatched_version IS NULL
        OR (status IN ('PROCESSING', 'UNCONFIRMED') AND dispatched_version >= 1 AND dispatched_version <= resource_version))
);

-- Worker poll: next due PENDING rows, oldest deadline first.
CREATE INDEX IF NOT EXISTS simple_app_integration_outbox_due_idx
    ON simple_app_integration_outbox (next_retry_at) WHERE status = 'PENDING';
-- Lease recovery: PROCESSING rows whose worker died.
CREATE INDEX IF NOT EXISTS simple_app_integration_outbox_lease_idx
    ON simple_app_integration_outbox (lease_expires_at) WHERE status = 'PROCESSING';
-- Recovery of abandoned in-flight rows (expired lease + marker).
CREATE INDEX IF NOT EXISTS simple_app_integration_outbox_dispatch_idx
    ON simple_app_integration_outbox (lease_expires_at) WHERE status = 'PROCESSING' AND dispatch_started_at IS NOT NULL;
-- The investigation queue: rows that need a person.
CREATE INDEX IF NOT EXISTS simple_app_integration_outbox_attention_idx
    ON simple_app_integration_outbox (status, updated_at) WHERE status IN ('FAILED', 'BLOCKED', 'UNCONFIRMED');

-- ------------------------------------------------------------------------------------------------------------
-- 2. Patient identity map: UHIS Patient (uhis_fhir_id) <-> SPICE 1.0 legacy id <-> the id SimpleApp knows.
--    mapping_status: CANDIDATE (never used to synchronise), VALIDATED / CORRECTED (the active mapping), INVALID
--    (error_code says why), SUPERSEDED (history). Synchronisation status lives on the outbox only.
--    Active (VALIDATED/CORRECTED) mappings are unique per UHIS patient, per SimpleApp id and per SPICE legacy id.
--    source: SPICE_LINK (written by a SPICE patient upload), FIRST_TIME_CREATION (created in SimpleApp by UHIS), OPERATOR.
--    A live SPICE patient upload (not a dry run) keeps at most one open row per SPICE patient and district (partition_id +
--    spice_legacy_fhir_id): matched = written CANDIDATE and VALIDATED at once (a refusal = INVALID / CONFLICT); not matched = INVALID with
--    error_code NO_UHIS_PATIENT / MULTIPLE_MATCHES / CONFLICT, or SPICE_PUSH_FAILED (SPICE could not push the patient:
--    UHIS never sends it or its records). uhis_fhir_id is empty only on such an INVALID row whose patient was not found.
--    A new upload updates the open row; an active mapping is never changed by an upload (that needs a correction).
-- ------------------------------------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS simple_app_patient_identity_map (
    mapping_id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    uhis_fhir_id          character varying(100),
    spice_legacy_fhir_id  character varying(100),
    simpleapp_patient_id  character varying(100),
    mapping_status        character varying(20)  NOT NULL DEFAULT 'CANDIDATE',
    error_code            character varying(50),
    error_message         text,
    created_at            timestamp with time zone NOT NULL DEFAULT now(),
    updated_at            timestamp with time zone NOT NULL DEFAULT now(),
    source                character varying(30),
    partition_id          integer,
    CONSTRAINT simple_app_patient_identity_map_uhis_ref
        CHECK (uhis_fhir_id IS NULL OR uhis_fhir_id ~ '^Patient/[^/[:space:]]+$'),
    -- Only an INVALID (or SUPERSEDED) row may lack the UHIS patient: a SPICE patient that matched none.
    CONSTRAINT simple_app_patient_identity_map_uhis_required
        CHECK (uhis_fhir_id IS NOT NULL OR mapping_status IN ('INVALID', 'SUPERSEDED')),
    CONSTRAINT simple_app_patient_identity_map_partition_nonneg CHECK (partition_id IS NULL OR partition_id >= 0),
    CONSTRAINT simple_app_patient_identity_map_status_valid
        CHECK (mapping_status IN ('CANDIDATE', 'VALIDATED', 'CORRECTED', 'INVALID', 'SUPERSEDED')),
    CONSTRAINT simple_app_patient_identity_map_legacy_not_blank
        CHECK (spice_legacy_fhir_id IS NULL OR btrim(spice_legacy_fhir_id) <> ''),
    CONSTRAINT simple_app_patient_identity_map_simpleapp_not_blank
        CHECK (simpleapp_patient_id IS NULL OR btrim(simpleapp_patient_id) <> ''),
    -- An active mapping is complete by definition.
    CONSTRAINT simple_app_patient_identity_map_active_complete
        CHECK (mapping_status NOT IN ('VALIDATED', 'CORRECTED') OR simpleapp_patient_id IS NOT NULL),
    -- An invalid mapping always says why.
    CONSTRAINT simple_app_patient_identity_map_invalid_has_code
        CHECK (mapping_status <> 'INVALID' OR error_code IS NOT NULL),
    CONSTRAINT simple_app_patient_identity_map_source_valid
        CHECK (source IS NULL OR source IN ('SPICE_LINK', 'FIRST_TIME_CREATION', 'OPERATOR'))
);

CREATE UNIQUE INDEX IF NOT EXISTS simple_app_patient_identity_map_active_uhis_uq
    ON simple_app_patient_identity_map (uhis_fhir_id) WHERE mapping_status IN ('VALIDATED', 'CORRECTED');
CREATE UNIQUE INDEX IF NOT EXISTS simple_app_patient_identity_map_active_simpleapp_uq
    ON simple_app_patient_identity_map (simpleapp_patient_id) WHERE mapping_status IN ('VALIDATED', 'CORRECTED');
CREATE UNIQUE INDEX IF NOT EXISTS simple_app_patient_identity_map_active_legacy_uq
    ON simple_app_patient_identity_map (spice_legacy_fhir_id)
    WHERE mapping_status IN ('VALIDATED', 'CORRECTED') AND spice_legacy_fhir_id IS NOT NULL;
-- Loading the same candidate twice changes nothing.
CREATE UNIQUE INDEX IF NOT EXISTS simple_app_patient_identity_map_candidate_uq
    ON simple_app_patient_identity_map (uhis_fhir_id, simpleapp_patient_id) WHERE mapping_status = 'CANDIDATE';
CREATE INDEX IF NOT EXISTS simple_app_patient_identity_map_uhis_idx
    ON simple_app_patient_identity_map (uhis_fhir_id);
CREATE INDEX IF NOT EXISTS simple_app_patient_identity_map_legacy_idx
    ON simple_app_patient_identity_map (spice_legacy_fhir_id) WHERE spice_legacy_fhir_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS simple_app_patient_identity_map_simpleapp_idx
    ON simple_app_patient_identity_map (simpleapp_patient_id) WHERE simpleapp_patient_id IS NOT NULL;
-- One open (CANDIDATE / INVALID) row per SPICE patient and district from the SPICE uploads: a new upload updates it.
CREATE UNIQUE INDEX IF NOT EXISTS simple_app_patient_identity_map_spice_open_uq
    ON simple_app_patient_identity_map (partition_id, spice_legacy_fhir_id)
    WHERE source = 'SPICE_LINK' AND mapping_status IN ('CANDIDATE', 'INVALID');
-- A district's SPICE rows, for its report.
CREATE INDEX IF NOT EXISTS simple_app_patient_identity_map_partition_idx
    ON simple_app_patient_identity_map (partition_id, mapping_status) WHERE partition_id IS NOT NULL;

-- ------------------------------------------------------------------------------------------------------------
-- 3. Facility identity map: UHIS Organization <-> SPICE 1.0 organisation id <-> SimpleApp facility id. Same state
--    machine as the patient map. identity_confirmed_version: the highest Organization version covered by the
--    confirmation.
--    SimpleApp has no facility API, so a facility is registered in SimpleApp's dashboard by hand. The registration
--    columns record that step (same values as SPICE's simple_app_status):
--      FAILURE  not registered in SimpleApp yet. admin-service adds this pending row (CANDIDATE, no SimpleApp facility
--               id) when a health facility with a FHIR Organization is created. It is never used to synchronise. A SPICE
--               facility link upload that matches the facility puts its ids on this same row.
--      SUCCESS  registered in SimpleApp: an operator gave the SimpleApp facility id (admin-service registration API).
--               simple-app-service's facility registration job validates the row (VALIDATED), or marks it INVALID with
--               error_code REGISTRATION_REFUSED.
--    At most one open (CANDIDATE) registration row per facility; when the facility's mapping becomes active another
--    way, simple-app-service supersedes it. Existing facilities are not backfilled: the registration API adds a row for a
--    facility that has none.
--    A live SPICE facility upload (not a dry run; source SPICE_LINK, partition_id = district) keeps at most one open row per
--    SPICE site's organisation id (spice_legacy_fhir_id) and district: matched = written CANDIDATE (on the facility's pending
--    registration row when it has one) and VALIDATED at once (a refusal = INVALID / CONFLICT); not matched = INVALID with
--    error_code NO_MATCH / MULTIPLE_MATCHES / NO_UHIS_ORGANIZATION / CONFLICT. uhis_fhir_id is empty only on such an INVALID
--    row whose facility was not found. An active mapping is never changed by an upload.
-- ------------------------------------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS simple_app_facility_identity_map (
    mapping_id                    bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    uhis_fhir_id                  character varying(100),
    spice_legacy_fhir_id          character varying(100),
    simpleapp_facility_id         character varying(100),
    mapping_status                character varying(20)  NOT NULL DEFAULT 'CANDIDATE',
    identity_confirmed_version    bigint,
    error_code                    character varying(50),
    error_message                 text,
    created_at                    timestamp with time zone NOT NULL DEFAULT now(),
    updated_at                    timestamp with time zone NOT NULL DEFAULT now(),
    simpleapp_registration_status character varying(30),
    registration_updated_by       character varying(200),
    registration_reason           text,
    registration_updated_at       timestamp with time zone,
    source                        character varying(30),
    partition_id                  integer,
    CONSTRAINT simple_app_facility_identity_map_uhis_ref
        CHECK (uhis_fhir_id IS NULL OR uhis_fhir_id ~ '^Organization/[^/[:space:]]+$'),
    -- Only an INVALID (or SUPERSEDED) row may lack the UHIS facility: a SPICE site that matched none.
    CONSTRAINT simple_app_facility_identity_map_uhis_required
        CHECK (uhis_fhir_id IS NOT NULL OR mapping_status IN ('INVALID', 'SUPERSEDED')),
    -- source: SPICE_LINK (a SPICE facility upload); empty for a registration or an operator's mapping.
    CONSTRAINT simple_app_facility_identity_map_source_valid CHECK (source IS NULL OR source IN ('SPICE_LINK')),
    CONSTRAINT simple_app_facility_identity_map_partition_nonneg CHECK (partition_id IS NULL OR partition_id >= 0),
    CONSTRAINT simple_app_facility_identity_map_status_valid
        CHECK (mapping_status IN ('CANDIDATE', 'VALIDATED', 'CORRECTED', 'INVALID', 'SUPERSEDED')),
    CONSTRAINT simple_app_facility_identity_map_legacy_not_blank
        CHECK (spice_legacy_fhir_id IS NULL OR btrim(spice_legacy_fhir_id) <> ''),
    CONSTRAINT simple_app_facility_identity_map_simpleapp_not_blank
        CHECK (simpleapp_facility_id IS NULL OR btrim(simpleapp_facility_id) <> ''),
    CONSTRAINT simple_app_facility_identity_map_version_positive
        CHECK (identity_confirmed_version IS NULL OR identity_confirmed_version >= 1),
    CONSTRAINT simple_app_facility_identity_map_active_complete
        CHECK (mapping_status NOT IN ('VALIDATED', 'CORRECTED') OR simpleapp_facility_id IS NOT NULL),
    CONSTRAINT simple_app_facility_identity_map_invalid_has_code
        CHECK (mapping_status <> 'INVALID' OR error_code IS NOT NULL),
    CONSTRAINT simple_app_facility_identity_map_registration_status_valid
        CHECK (simpleapp_registration_status IS NULL
            OR simpleapp_registration_status IN ('FAILURE', 'SUCCESS')),
    CONSTRAINT simple_app_facility_identity_map_registration_has_id
        CHECK (simpleapp_registration_status IS DISTINCT FROM 'SUCCESS' OR simpleapp_facility_id IS NOT NULL)
);

CREATE UNIQUE INDEX IF NOT EXISTS simple_app_facility_identity_map_active_uhis_uq
    ON simple_app_facility_identity_map (uhis_fhir_id) WHERE mapping_status IN ('VALIDATED', 'CORRECTED');
CREATE UNIQUE INDEX IF NOT EXISTS simple_app_facility_identity_map_active_simpleapp_uq
    ON simple_app_facility_identity_map (simpleapp_facility_id) WHERE mapping_status IN ('VALIDATED', 'CORRECTED');
CREATE UNIQUE INDEX IF NOT EXISTS simple_app_facility_identity_map_active_legacy_uq
    ON simple_app_facility_identity_map (spice_legacy_fhir_id)
    WHERE mapping_status IN ('VALIDATED', 'CORRECTED') AND spice_legacy_fhir_id IS NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS simple_app_facility_identity_map_candidate_uq
    ON simple_app_facility_identity_map (uhis_fhir_id, simpleapp_facility_id) WHERE mapping_status = 'CANDIDATE';
-- One open registration row per facility.
CREATE UNIQUE INDEX IF NOT EXISTS simple_app_facility_identity_map_open_registration_uq
    ON simple_app_facility_identity_map (uhis_fhir_id)
    WHERE mapping_status = 'CANDIDATE' AND simpleapp_registration_status IS NOT NULL;
CREATE INDEX IF NOT EXISTS simple_app_facility_identity_map_uhis_idx
    ON simple_app_facility_identity_map (uhis_fhir_id);
CREATE INDEX IF NOT EXISTS simple_app_facility_identity_map_legacy_idx
    ON simple_app_facility_identity_map (spice_legacy_fhir_id) WHERE spice_legacy_fhir_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS simple_app_facility_identity_map_simpleapp_idx
    ON simple_app_facility_identity_map (simpleapp_facility_id) WHERE simpleapp_facility_id IS NOT NULL;
-- One open (CANDIDATE / INVALID) row per SPICE site organisation and district from the SPICE uploads.
CREATE UNIQUE INDEX IF NOT EXISTS simple_app_facility_identity_map_spice_open_uq
    ON simple_app_facility_identity_map (partition_id, spice_legacy_fhir_id)
    WHERE source = 'SPICE_LINK' AND mapping_status IN ('CANDIDATE', 'INVALID');
CREATE INDEX IF NOT EXISTS simple_app_facility_identity_map_partition_idx
    ON simple_app_facility_identity_map (partition_id, mapping_status) WHERE partition_id IS NOT NULL;

-- ------------------------------------------------------------------------------------------------------------
-- 4. District: one row per FHIR partition (= district code) with its go-live gate and its migration cutoff. No row
--    counts as HOLD with no cutoff.
--      mode              HOLD / LIVE; NULL = no gate decision yet (counts as HOLD)
--      migration_cutoff  clinical data created at or before it is migrated history (EXCLUDED, never sent); it must be
--                        later than the end of the district's migration run. NULL = no cutoff yet (patients held)
--    Each part keeps its own actor, reason and change time; every change is also audited in audit_log.
-- ------------------------------------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS simple_app_district (
    partition_id       integer PRIMARY KEY,
    district_code      character varying(50),
    mode               character varying(10),
    mode_updated_by    character varying(200),
    mode_reason        text,
    mode_updated_at    timestamp with time zone,
    migration_cutoff   timestamp with time zone,
    cutoff_updated_by  character varying(200),
    cutoff_reason      text,
    cutoff_updated_at  timestamp with time zone,
    created_at         timestamp with time zone NOT NULL DEFAULT now(),
    CONSTRAINT simple_app_district_partition_nonneg CHECK (partition_id >= 0),
    CONSTRAINT simple_app_district_code_not_blank CHECK (district_code IS NULL OR btrim(district_code) <> ''),
    CONSTRAINT simple_app_district_mode_valid CHECK (mode IS NULL OR mode IN ('HOLD', 'LIVE')),
    CONSTRAINT simple_app_district_mode_complete CHECK (
        mode IS NULL OR (mode_updated_by IS NOT NULL AND btrim(mode_updated_by) <> '' AND mode_updated_at IS NOT NULL)),
    CONSTRAINT simple_app_district_cutoff_complete CHECK (
        migration_cutoff IS NULL OR (cutoff_updated_by IS NOT NULL AND btrim(cutoff_updated_by) <> ''
            AND cutoff_reason IS NOT NULL AND btrim(cutoff_reason) <> '' AND cutoff_updated_at IS NOT NULL)),
    CONSTRAINT simple_app_district_not_empty CHECK (mode IS NOT NULL OR migration_cutoff IS NOT NULL)
);

-- ------------------------------------------------------------------------------------------------------------
-- 5. Historical backfill: one run per request (admin-service POST /simpleapp-integration/backfills stores it REQUESTED
--    with its whole scope); simple-app-service's backfill job claims it (RUNNING, claimed_by), works through it in resumable
--    batches (checkpoint_*) and finishes it (COMPLETED / FAILED). max_batches limits one execution (0 = until done).
--    The checkpoint is where the scan stopped: partition (-1 = not started), resource type and last-updated time; the
--    resources are read page by page through fhir-mapper in that order.
-- ------------------------------------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS simple_app_integration_backfill_run (
    run_id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    status               character varying(12)  NOT NULL DEFAULT 'RUNNING',
    resource_types       text                   NOT NULL,
    partition_ids        text,
    updated_before       timestamp without time zone,
    batch_size           integer                NOT NULL,
    max_batches          integer                NOT NULL DEFAULT 0,
    checkpoint_partition integer                NOT NULL DEFAULT -1,
    checkpoint_type      character varying(100),
    checkpoint_updated   timestamp with time zone,
    scanned              bigint                 NOT NULL DEFAULT 0,
    skipped_deleted      bigint                 NOT NULL DEFAULT 0,
    skipped_invalid      bigint                 NOT NULL DEFAULT 0,
    skipped_baseline     bigint                 NOT NULL DEFAULT 0,
    skipped_no_cutoff    bigint                 NOT NULL DEFAULT 0,
    created_rows         bigint                 NOT NULL DEFAULT 0,
    advanced_rows        bigint                 NOT NULL DEFAULT 0,
    unchanged_rows       bigint                 NOT NULL DEFAULT 0,
    held_by_district     bigint                 NOT NULL DEFAULT 0,
    mapping_unresolved   bigint                 NOT NULL DEFAULT 0,
    batches              bigint                 NOT NULL DEFAULT 0,
    actor                character varying(200) NOT NULL,
    reason               text                   NOT NULL,
    claimed_by           character varying(200),
    last_error           text,
    started_at           timestamp with time zone NOT NULL DEFAULT now(),
    updated_at           timestamp with time zone NOT NULL DEFAULT now(),
    finished_at          timestamp with time zone,
    CONSTRAINT simple_app_integration_backfill_run_status_valid CHECK (status IN ('REQUESTED', 'RUNNING', 'COMPLETED', 'FAILED')),
    CONSTRAINT simple_app_integration_backfill_run_types_not_blank CHECK (btrim(resource_types) <> ''),
    CONSTRAINT simple_app_integration_backfill_run_batch_positive CHECK (batch_size >= 1),
    CONSTRAINT simple_app_integration_backfill_run_max_batches_nonneg CHECK (max_batches >= 0),
    CONSTRAINT simple_app_integration_backfill_run_counters_nonneg CHECK (
        scanned >= 0 AND skipped_deleted >= 0 AND skipped_invalid >= 0 AND created_rows >= 0 AND advanced_rows >= 0 AND unchanged_rows >= 0
        AND held_by_district >= 0 AND mapping_unresolved >= 0 AND batches >= 0),
    CONSTRAINT simple_app_integration_backfill_run_actor_not_blank CHECK (btrim(actor) <> ''),
    CONSTRAINT simple_app_integration_backfill_run_finished_consistent CHECK ((status = 'COMPLETED') = (finished_at IS NOT NULL))
);

CREATE INDEX IF NOT EXISTS simple_app_integration_backfill_run_unfinished_idx
    ON simple_app_integration_backfill_run (status) WHERE status <> 'COMPLETED';
