-- Indexes to optimize offline_sync GET/status/summary/count lookups and the
-- offline_sync_log method_name+created_by lookup (see UHIS-2383).
CREATE INDEX IF NOT EXISTS idx_offline_sync_request_id_deleted
    ON public.offline_sync (request_id, is_deleted)
    WHERE is_deleted = false;

CREATE INDEX IF NOT EXISTS idx_offline_sync_status_deleted
    ON public.offline_sync (status, is_deleted)
    WHERE is_deleted = false;

CREATE INDEX IF NOT EXISTS idx_offline_sync_created_by_deleted
    ON public.offline_sync (created_by, is_deleted)
    WHERE is_deleted = false;

CREATE INDEX IF NOT EXISTS idx_offline_sync_deleted_updated_at
    ON public.offline_sync (is_deleted, updated_at)
    WHERE is_deleted = false;

CREATE INDEX IF NOT EXISTS idx_offline_sync_active_id
    ON public.offline_sync (id)
    WHERE is_deleted = false;

CREATE INDEX IF NOT EXISTS idx_offline_sync_log_method_created_by
    ON public.offline_sync_log (method_name, created_by, id DESC);
