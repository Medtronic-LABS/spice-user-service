-- Sync operations health page: per-user lookups on the two sync tables over a date window.
-- offline_sync_log had only (method_name, created_by, id); offline_sync only (created_by, is_deleted).
-- Neither can read "this user's rows since <date>" without scanning the user's whole history.
--
-- Prod: run docs/sql/V2026_11_28_000_sync_health_prod_concurrently.sql first (CREATE INDEX CONCURRENTLY);
-- the names and predicates match, so IF NOT EXISTS makes this a no-op there. CONCURRENTLY is absent here
-- because Flyway runs each migration in a transaction.
CREATE INDEX IF NOT EXISTS idx_offline_sync_log_created_by_created_at
    ON public.offline_sync_log (created_by, created_at DESC) WHERE is_deleted = false;

CREATE INDEX IF NOT EXISTS idx_offline_sync_created_by_created_at
    ON public.offline_sync (created_by, created_at DESC) WHERE is_deleted = false;
