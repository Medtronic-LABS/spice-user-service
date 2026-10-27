-- How many manual retries an admin has queued for this row, over its whole lifetime.
-- Separate from retry_attempts, which stays the automatic retry budget and is reset to 0 on every
-- manual claim. This counter is never reset, so a row that ends Success with manual_retry_count > 0
-- is one that only succeeded because somebody retried it by hand.
ALTER TABLE public.offline_sync ADD COLUMN IF NOT EXISTS manual_retry_count int4 NOT NULL DEFAULT 0;
