-- UHIS-3190: prod pre-deploy for idx_offline_sync_stuck_in_progress on bhp_uhis_db_prod.
--
-- Run this on prod BEFORE deploying V2026_10_30_000__ADD_OFFLINE_SYNC_OUTBOX.sql.
-- No deploy is needed for this script itself: CREATE INDEX CONCURRENTLY takes a
-- SHARE UPDATE EXCLUSIVE lock, which does not block the offline_sync insert/update
-- path. The Flyway statement is a plain CREATE INDEX and would take SHARE for a
-- full scan of offline_sync.
--
-- Index name and predicate match the Flyway migration exactly, so once this index
-- is valid the migration's CREATE INDEX IF NOT EXISTS is a no-op on prod.
-- The new offline_sync_outbox table and its indexes are not in this script: that
-- table is created empty by the same migration.
--
-- HOW TO RUN
--   psql "<bhp_uhis_db_prod connection string>" -f V2026_10_30_000_uhis_3190_prod_concurrently.sql
--
--   CONCURRENTLY cannot run inside a transaction block, so run this with psql's
--   default autocommit. Do NOT wrap it in BEGIN/COMMIT and do not use a client
--   that opens an implicit transaction (DBeaver/DataGrip default to one - switch
--   the session to autocommit first).
--
--   A failed CONCURRENTLY build leaves an INVALID index behind - see the cleanup
--   query at the bottom of this file. IF NOT EXISTS matches on name only, so an
--   INVALID index would make the later Flyway migration skip the build.
--
--   CONNECT DIRECTLY TO POSTGRES, NOT THROUGH PGBOUNCER. Under transaction
--   pooling a CONCURRENTLY build can be cancelled mid-flight, which leaves an
--   INVALID index behind.
--
--   CREATE INDEX CONCURRENTLY waits for every in-flight transaction touching
--   offline_sync to finish, so a long-running transaction will stall it.

-- Disable any statement_timeout / idle-in-transaction limit on the role or
-- server for this session. A large CONCURRENTLY build that trips a timeout is
-- cancelled and leaves an INVALID index. Session-level, so it works under
-- autocommit and does not need a transaction.
SET statement_timeout = 0;
SET idle_in_transaction_session_timeout = 0;

-- ---------------------------------------------------------------------------
-- STEP 1 - baseline. Capture this BEFORE creating the index, and keep the output.
-- ---------------------------------------------------------------------------
SELECT c.relname,
       pg_size_pretty(pg_total_relation_size(c.oid)) AS total_size,
       c.reltuples::bigint AS est_rows
FROM pg_class c
JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = 'public' AND c.relname = 'offline_sync';

-- ---------------------------------------------------------------------------
-- STEP 2 - create the index. Same name, columns, and predicate as the migration.
-- ---------------------------------------------------------------------------
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_offline_sync_stuck_in_progress
    ON public.offline_sync (updated_at, id)
    WHERE is_deleted = false AND status = 'InProgress';

ANALYZE public.offline_sync;

-- ---------------------------------------------------------------------------
-- STEP 3 - verify. THIS IS THE RELEASE GATE.
--
-- Attach the output to UHIS-3190 before any build containing
-- V2026_10_30_000__ADD_OFFLINE_SYNC_OUTBOX.sql is promoted to prod.
-- MUST return one row with valid = true and the predicate below. A missing
-- index returns zero rows. An INVALID index still has the name, so Flyway
-- would skip it and report success while prod stays unindexed.
-- ---------------------------------------------------------------------------
SELECT i.indisvalid AS valid,
       pg_get_indexdef(i.indexrelid) AS index_def
FROM pg_index i
WHERE i.indexrelid::regclass::text = 'idx_offline_sync_stuck_in_progress';

-- Expected index_def:
--   CREATE INDEX idx_offline_sync_stuck_in_progress ON public.offline_sync USING btree (updated_at, id) WHERE ((is_deleted = false) AND ((status)::text = 'InProgress'::text))

-- Cleanup for a failed CONCURRENTLY build: drop the INVALID index (also
-- CONCURRENTLY) and re-run STEP 2.
--   SELECT indexrelid::regclass FROM pg_index WHERE NOT indisvalid;
--   DROP INDEX CONCURRENTLY idx_offline_sync_stuck_in_progress;
