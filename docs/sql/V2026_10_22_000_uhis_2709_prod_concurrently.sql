-- UHIS-2709 (sub-task of UHIS-2708): prod hotfix for bhp_uhis_db_prod.
--
-- Run this on prod BEFORE deploying V2026_10_22_000__ADD_MISSING_INDEXES_UHIS_2709.sql.
-- No deploy is needed for this script itself: CREATE INDEX CONCURRENTLY takes no
-- table lock, so these can be created while the application is serving traffic.
--
-- Index names match the Flyway migration exactly, so once these exist the
-- migration's CREATE INDEX IF NOT EXISTS statements are no-ops on prod.
--
-- HOW TO RUN
--   psql "<bhp_uhis_db_prod connection string>" -f V2026_10_22_000_uhis_2709_prod_concurrently.sql
--
--   CONCURRENTLY cannot run inside a transaction block, so run this with psql's
--   default autocommit. Do NOT wrap it in BEGIN/COMMIT and do not use a client
--   that opens an implicit transaction (DBeaver/DataGrip default to one - switch
--   the session to autocommit first).
--
--   Each statement is independent; if one fails the rest still apply. A failed
--   CONCURRENTLY build leaves an INVALID index behind - see the cleanup query at
--   the bottom of this file.
--
--   CONNECT DIRECTLY TO POSTGRES, NOT THROUGH PGBOUNCER. Under transaction
--   pooling a CONCURRENTLY build can be cancelled mid-flight, which leaves an
--   INVALID index behind.
--
--   RUN OUTSIDE A DISTRICT-MIGRATION LOAD WINDOW. CREATE INDEX CONCURRENTLY
--   waits for every in-flight transaction touching the table to finish, so a
--   long-running migration transaction will stall it indefinitely.

-- Disable any statement_timeout / idle-in-transaction limit on the role or
-- server for this session. A large CONCURRENTLY build that trips a timeout is
-- cancelled and leaves an INVALID index. Session-level, so it works under
-- autocommit and does not need a transaction.
SET statement_timeout = 0;
SET idle_in_transaction_session_timeout = 0;

-- ---------------------------------------------------------------------------
-- STEP 1 - baseline. Capture this BEFORE creating the indexes, and keep the output.
-- ---------------------------------------------------------------------------
SELECT relname, seq_scan, seq_tup_read, idx_scan, n_live_tup, n_dead_tup
FROM pg_stat_user_tables ORDER BY seq_tup_read DESC LIMIT 20;

-- Table sizes, recorded as "Not verified" on UHIS-2708.
SELECT c.relname,
       pg_size_pretty(pg_total_relation_size(c.oid)) AS total_size,
       c.reltuples::bigint AS est_rows,
       (SELECT count(*) FROM pg_index i WHERE i.indrelid = c.oid) AS n_indexes
FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = 'public' AND c.relkind = 'r'
  AND c.relname IN ('health_facility_village', 'patient_status', 'red_risk_notification',
                    'sub_village', 'user', 'user_supervisor', 'user_organization',
                    'country_customization')
ORDER BY pg_total_relation_size(c.oid) DESC;

-- ---------------------------------------------------------------------------
-- STEP 2 - create the indexes.
-- ---------------------------------------------------------------------------
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_hf_village_hf              ON health_facility_village (health_facility_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_hf_village_village         ON health_facility_village (village_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_patient_status_member      ON patient_status (member_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_red_risk_patient_status    ON red_risk_notification (patient_id, status);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_sub_village_village        ON sub_village (village_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_user_fhir_id               ON "user" (fhir_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_user_supervisor_user       ON user_supervisor (user_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_user_supervisor_supervisor ON user_supervisor (supervisor_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_user_org_user              ON user_organization (user_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_user_org_org               ON user_organization (organization_id);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_country_cust_country_cat   ON country_customization (country_id, category);
-- Matches Spring Data's ...IgnoreCase derived queries, which render as upper(username) = upper(?).
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_user_username_upper        ON "user" (upper(username));

ANALYZE health_facility_village;
ANALYZE patient_status;
ANALYZE sub_village;
ANALYZE "user";

-- ---------------------------------------------------------------------------
-- STEP 3 - verify. THIS IS THE RELEASE GATE.
--
-- Attach the output of both queries below to UHIS-2709 before any build
-- containing V2026_10_22_000__ADD_MISSING_INDEXES_UHIS_2709.sql is promoted to
-- prod. The Flyway migration's CREATE INDEX IF NOT EXISTS matches on NAME only:
-- an INVALID index left by a failed CONCURRENTLY build still has the name, so
-- the migration would skip it and report success while prod stays unindexed.
-- ---------------------------------------------------------------------------

-- 3a. Single-line gate. MUST return all_12_valid = true. Anything else blocks
--     the release - find the offending index with 3b and rebuild it.
SELECT count(*) FILTER (WHERE i.indisvalid) = 12 AS all_12_valid,
       count(*)                                  AS indexes_found,
       count(*) FILTER (WHERE NOT i.indisvalid)  AS invalid_indexes
FROM pg_index i
WHERE i.indexrelid::regclass::text IN (
    'idx_hf_village_hf', 'idx_hf_village_village', 'idx_patient_status_member',
    'idx_red_risk_patient_status', 'idx_sub_village_village', 'idx_user_fhir_id',
    'idx_user_supervisor_user', 'idx_user_supervisor_supervisor', 'idx_user_org_user',
    'idx_user_org_org', 'idx_country_cust_country_cat', 'idx_user_username_upper');

-- 3b. Per-index detail. Expect EXACTLY 12 rows, every one valid = true.
--     A missing index simply does not appear here, so count the rows.
SELECT i.indexrelid::regclass AS index_name,
       i.indrelid::regclass   AS table_name,
       i.indisvalid           AS valid
FROM pg_index i
WHERE i.indexrelid::regclass::text IN (
    'idx_hf_village_hf', 'idx_hf_village_village', 'idx_patient_status_member',
    'idx_red_risk_patient_status', 'idx_sub_village_village', 'idx_user_fhir_id',
    'idx_user_supervisor_user', 'idx_user_supervisor_supervisor', 'idx_user_org_user',
    'idx_user_org_org', 'idx_country_cust_country_cat', 'idx_user_username_upper')
ORDER BY 2, 1;

-- Cleanup for a failed CONCURRENTLY build: drop the INVALID index (also
-- CONCURRENTLY) and re-run that one statement.
--   SELECT indexrelid::regclass FROM pg_index WHERE NOT indisvalid;
--   DROP INDEX CONCURRENTLY <name>;

-- ---------------------------------------------------------------------------
-- STEP 4 (OPTIONAL - NOT part of this hotfix, deliberately left commented out)
--
-- UHIS-2709 asks to "consider" a primary key on health_facility_village
-- (health_facility_id, village_id) after de-duplicating. It is NOT included above
-- because:
--   * ADD PRIMARY KEY takes an ACCESS EXCLUSIVE lock and builds its index
--     non-concurrently, so it blocks all reads and writes on the table for the
--     duration - unlike everything in STEP 2, it is not a safe online change.
--   * the de-duplication is a data change on prod and needs its own review.
--   * idx_hf_village_hf / idx_hf_village_village already remove the sequential
--     scans, which is what "Done when" on the ticket asks for.
-- On local uhis_db this table had 2022 rows, 0 NULLs and 0 duplicate pairs.
-- Check prod first; if it is also clean, no de-duplication is needed and the PK
-- is a lock-window decision only.
--
-- -- 4a. How many duplicates are there on prod?
-- SELECT count(*) AS total_rows,
--        count(*) FILTER (WHERE health_facility_id IS NULL OR village_id IS NULL) AS null_rows,
--        (SELECT count(*) FROM (SELECT health_facility_id, village_id
--                               FROM health_facility_village
--                               GROUP BY 1,2 HAVING count(*) > 1) d) AS dup_pairs
-- FROM health_facility_village;
--
-- -- 4b. De-duplicate (only if 4a reports dup_pairs > 0). Review before running.
-- DELETE FROM health_facility_village a USING health_facility_village b
-- WHERE a.ctid > b.ctid
--   AND a.health_facility_id = b.health_facility_id
--   AND a.village_id = b.village_id;
--
-- -- 4c. Add the PK. Takes an ACCESS EXCLUSIVE lock - schedule a maintenance window.
-- --     Build the unique index concurrently first, then attach it, to keep the
-- --     lock window to the attach rather than the whole index build.
-- CREATE UNIQUE INDEX CONCURRENTLY IF NOT EXISTS health_facility_village_pkey
--     ON health_facility_village (health_facility_id, village_id);
-- ALTER TABLE health_facility_village
--     ADD CONSTRAINT health_facility_village_pkey
--     PRIMARY KEY USING INDEX health_facility_village_pkey;
--
-- Note: a PK would also give this table a replica identity. It is currently in
-- the logical replication publication spice_dev_lakehouse_publication without
-- one, which blocks replicated UPDATE/DELETE on it.

-- ---------------------------------------------------------------------------
-- STEP 5 - re-run during the next district migration load and compare with STEP 1.
-- Done when health_facility_village, patient_status and sub_village no longer
-- top seq_tup_read.
-- ---------------------------------------------------------------------------
-- SELECT relname, seq_scan, seq_tup_read, idx_scan, n_live_tup, n_dead_tup
-- FROM pg_stat_user_tables ORDER BY seq_tup_read DESC LIMIT 20;
