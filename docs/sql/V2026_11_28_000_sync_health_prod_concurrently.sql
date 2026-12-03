-- Prod pre-deploy for V2026_11_28_000__ADD_SYNC_HEALTH_USER_INDEXES.sql.
--
-- Run BEFORE deploying that migration. Same rules as V2026_10_30_000_uhis_3190_prod_concurrently.sql:
-- psql in autocommit (no BEGIN/COMMIT), connect directly to Postgres and not through PgBouncer,
-- and check for an INVALID index afterwards (IF NOT EXISTS matches on name only):
--   select indexrelid::regclass from pg_index where not indisvalid;
-- offline_sync and offline_sync_log are large, so expect the builds to take a while.

CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_offline_sync_log_created_by_created_at
    ON public.offline_sync_log (created_by, created_at DESC) WHERE is_deleted = false;

CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_offline_sync_created_by_created_at
    ON public.offline_sync (created_by, created_at DESC) WHERE is_deleted = false;
