-- Idempotency key for offline sync item retries (mobile-generated UUID per create/edit).
-- Optional: older app versions that omit txn_id keep working. Partial unique index ignores NULLs
-- so multiple legacy rows without txn_id remain valid.
ALTER TABLE public.offline_sync ADD COLUMN IF NOT EXISTS txn_id VARCHAR(255);

CREATE UNIQUE INDEX IF NOT EXISTS idx_offline_sync_txn_id_unique
    ON public.offline_sync (txn_id)
    WHERE txn_id IS NOT NULL;
