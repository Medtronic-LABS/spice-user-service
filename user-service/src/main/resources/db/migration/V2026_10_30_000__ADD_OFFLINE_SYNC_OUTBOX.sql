-- Durable publish queue for offline sync. A row is written in the same transaction as the
-- offline_sync record it carries, and is marked PUBLISHED only after RabbitMQ confirms it.
-- Existing InProgress rows created before this table are recovered by the sweeper, which inserts
-- a pending outbox row for a queueable record; it does not insert another offline_sync row.

ALTER TABLE public.offline_sync
    ADD COLUMN IF NOT EXISTS processing_started_at timestamp NULL;

-- Sweeper lookup on the existing offline_sync table. Applied to prod ahead of this
-- deploy with CREATE INDEX CONCURRENTLY
-- (see docs/sql/V2026_10_30_000_uhis_3190_prod_concurrently.sql). The name and
-- predicate match that script so IF NOT EXISTS is a no-op on prod; this statement
-- is what brings dev/training up to the same state.
--
-- CONCURRENTLY is deliberately absent: Flyway runs each migration inside a
-- transaction block and CREATE INDEX CONCURRENTLY cannot run there.
CREATE INDEX IF NOT EXISTS idx_offline_sync_stuck_in_progress
    ON public.offline_sync (updated_at, id)
    WHERE is_deleted = false AND status = 'InProgress';

-- offline_sync_id has no foreign key. Enqueue runs in the request transaction and again from the
-- sweeper while the consumer updates that offline_sync row; a foreign key would take FOR KEY SHARE
-- on the parent for every enqueue. The parent primary key and idx_offline_sync_outbox_sync_id are
-- the lookup. This flow does not delete offline_sync rows, so the outbox does not use ON DELETE.
--
-- message_body repeats offline_sync.request_data for the broker publish. It is required only while
-- the row is PENDING. markPublished and markFailed set it NULL in the same update that leaves
-- PENDING, and the row stays so the sweeper can count recoveries. request_data remains the payload.
CREATE TABLE IF NOT EXISTS public.offline_sync_outbox (
    id               bigserial PRIMARY KEY,
    offline_sync_id  bigint       NOT NULL,
    message_body     text         NULL,
    trace_id         varchar(64),
    txn_id           varchar(255),
    destination      varchar(128) NOT NULL,
    publish_status   varchar(16)  NOT NULL,
    attempt_count    integer      NOT NULL DEFAULT 0,
    next_retry_at    timestamp    NULL,
    created_at       timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at     timestamp    NULL,
    last_error       varchar(1000) NULL
);

-- Status-agnostic lookups by offline_sync_id: the sweeper's COUNT(*) and countByOfflineSyncId.
-- The PENDING partial indexes below do not cover those. This index has no predicate.
CREATE INDEX IF NOT EXISTS idx_offline_sync_outbox_sync_id
    ON public.offline_sync_outbox (offline_sync_id);

-- Daily delete of PUBLISHED rows by published_at. Partial on the literal so the purge does not
-- read PENDING or FAILED rows. The delete inlines publish_status = 'PUBLISHED'.
CREATE INDEX IF NOT EXISTS idx_offline_sync_outbox_published
    ON public.offline_sync_outbox (published_at, id)
    WHERE publish_status = 'PUBLISHED';

-- One pending message per offline sync row. A second publisher cannot enqueue a duplicate
-- while the first is still waiting to be confirmed.
CREATE UNIQUE INDEX IF NOT EXISTS uq_offline_sync_outbox_pending
    ON public.offline_sync_outbox (offline_sync_id)
    WHERE publish_status = 'PENDING';

CREATE INDEX IF NOT EXISTS idx_offline_sync_outbox_pending_retry
    ON public.offline_sync_outbox (next_retry_at, id)
    WHERE publish_status = 'PENDING';

-- CREATE TABLE IF NOT EXISTS does not alter a table left behind by an earlier copy of this script.
ALTER TABLE public.offline_sync_outbox ALTER COLUMN message_body DROP NOT NULL;

-- publish_status is the application enum (PENDING, PUBLISHED, FAILED). A pending row still has to
-- carry the payload the publisher sends.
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

-- Owner and grants. user-service Flyway and offline-service both connect as DATABASE_USERNAME
-- (one variable in user-service/docker-compose.yml). This table and its bigserial sequence are
-- owned by that role, which already has every privilege on them. pre_sync_file and audit_log are
-- created the same way and do not GRANT. There is no separate database role named jobuser.
-- A prod role that is not this owner would already need a grant on offline_sync; this script
-- does not add one.
--
-- Rollback. Flyway Community has no undo. Run only while no offline-service pod is on this
-- build, then delete the flyway_schema_history row for this version (confirm the version text
-- first; Flyway records V2026_10_30_000 as 2026.10.30.000):
--   DROP TABLE IF EXISTS public.offline_sync_outbox;
--   DROP INDEX IF EXISTS public.idx_offline_sync_stuck_in_progress;
--   ALTER TABLE public.offline_sync DROP COLUMN IF EXISTS processing_started_at;
--   DELETE FROM flyway_schema_history WHERE version = '2026.10.30.000';

-- Monitoring (also documented with the UHIS-3120 change):
-- Pending:  SELECT id, offline_sync_id, txn_id, attempt_count, next_retry_at, last_error
--           FROM offline_sync_outbox WHERE publish_status = 'PENDING' ORDER BY id;
-- Failed:   SELECT id, offline_sync_id, txn_id, attempt_count, last_error, updated_at
--           FROM offline_sync_outbox WHERE publish_status = 'FAILED' ORDER BY updated_at DESC;
-- Stuck:    SELECT id, type, txn_id, retry_attempts, updated_at, processing_started_at
--           FROM offline_sync
--           WHERE status = 'InProgress' AND is_deleted = false
--             AND updated_at < NOW() - INTERVAL '15 minutes'
--           ORDER BY updated_at;
-- Exhausted: SELECT o.id, COUNT(x.id) AS outbox_rows
--            FROM offline_sync o JOIN offline_sync_outbox x ON x.offline_sync_id = o.id
--            WHERE o.status = 'InProgress' AND o.is_deleted = false
--            GROUP BY o.id HAVING COUNT(x.id) >= 5;
