-- Count of permanently failed outbox rows for the 15 second metrics refresh.
-- The pending and published partial indexes do not cover FAILED, so that count would scan
-- every retained row. This index holds only FAILED rows. Flyway is transactional, so the
-- build is not CONCURRENTLY; the predicate is the small failed set.
CREATE INDEX IF NOT EXISTS idx_offline_sync_outbox_failed
    ON public.offline_sync_outbox (id)
    WHERE publish_status = 'FAILED';

-- Rollback, after no offline-service pod is on this build:
--   DROP INDEX IF EXISTS public.idx_offline_sync_outbox_failed;
--   DELETE FROM flyway_schema_history WHERE version = '2026.11.03.000';
