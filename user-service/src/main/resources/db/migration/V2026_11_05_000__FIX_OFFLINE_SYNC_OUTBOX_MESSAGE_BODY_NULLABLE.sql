-- V2026_10_30_000 was edited after some databases had already applied it, so Flyway never re-ran
-- the DROP NOT NULL on message_body there. markPublished and markFailed set message_body to NULL,
-- so on those databases every publish confirm failed to save, the row stayed PENDING and the
-- message was published again. Idempotent: a no-op where the earlier script already ran.
ALTER TABLE public.offline_sync_outbox ALTER COLUMN message_body DROP NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'ck_offline_sync_outbox_publish_status'
          AND conrelid = 'public.offline_sync_outbox'::regclass
    ) THEN
        ALTER TABLE public.offline_sync_outbox
            ADD CONSTRAINT ck_offline_sync_outbox_publish_status
            CHECK (publish_status IN ('PENDING', 'PUBLISHED', 'FAILED'));
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'ck_offline_sync_outbox_message_body'
          AND conrelid = 'public.offline_sync_outbox'::regclass
    ) THEN
        ALTER TABLE public.offline_sync_outbox
            ADD CONSTRAINT ck_offline_sync_outbox_message_body
            CHECK (publish_status <> 'PENDING' OR message_body IS NOT NULL);
    END IF;
END $$;
