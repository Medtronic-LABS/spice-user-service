-- UHIS-3441: archive tables for old offline_sync and offline_sync_log rows.
--
-- offline-service moves rows here once they are old enough (Success after 30 days, any other status after
-- 90 days) and deletes them from the live tables. Both archive tables are partitioned by month on created_at, so
-- a later purge is a DROP of a month's partition.
--
-- The columns are copied with LIKE, so the archive has exactly the columns the live table has now
-- (including processing_started_at on offline_sync). A column added to a live table later must also be added
-- to its archive table: the archive job checks this at the start of a run and stops if a column is missing.

-- ---------------------------------------------------------------------------------------------
-- offline_sync_archive
-- ---------------------------------------------------------------------------------------------
-- The primary key has to contain the partition column, so it is (id, created_at). created_at becomes
-- NOT NULL here; the job never moves a row whose created_at is NULL.
CREATE TABLE IF NOT EXISTS public.offline_sync_archive (
    LIKE public.offline_sync INCLUDING DEFAULTS,
    archived_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (id, created_at)
) PARTITION BY RANGE (created_at);

-- LIKE ... INCLUDING DEFAULTS copies the id default, which would share the live table's sequence.
ALTER TABLE public.offline_sync_archive ALTER COLUMN id DROP DEFAULT;

CREATE INDEX IF NOT EXISTS idx_offline_sync_archive_request_id
    ON public.offline_sync_archive (request_id);

CREATE INDEX IF NOT EXISTS idx_offline_sync_archive_txn_id
    ON public.offline_sync_archive (txn_id)
    WHERE txn_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_offline_sync_archive_type_reference
    ON public.offline_sync_archive (type, reference_id);

-- ---------------------------------------------------------------------------------------------
-- offline_sync_log_archive
-- ---------------------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.offline_sync_log_archive (
    LIKE public.offline_sync_log INCLUDING DEFAULTS,
    archived_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (id, created_at)
) PARTITION BY RANGE (created_at);

ALTER TABLE public.offline_sync_log_archive ALTER COLUMN id DROP DEFAULT;

CREATE INDEX IF NOT EXISTS idx_offline_sync_log_archive_created_by
    ON public.offline_sync_log_archive (created_by, method_name);

-- ---------------------------------------------------------------------------------------------
-- Default partitions
-- ---------------------------------------------------------------------------------------------
-- Safety net only: the job creates the month's partition before it moves a row, so these stay empty.
-- A default partition that holds rows blocks creating a monthly partition for the same range, so a row
-- landing here has to be moved out by hand before that month can be created.
CREATE TABLE IF NOT EXISTS public.offline_sync_archive_default
    PARTITION OF public.offline_sync_archive DEFAULT;

CREATE TABLE IF NOT EXISTS public.offline_sync_log_archive_default
    PARTITION OF public.offline_sync_log_archive DEFAULT;

-- ---------------------------------------------------------------------------------------------
-- Monthly partition helper, used by this script and by the archive job
-- ---------------------------------------------------------------------------------------------
-- Creates the partition of p_parent that covers the month of p_ts, if it does not exist yet. The month is
-- taken in UTC and the bounds are written with an explicit +00, so the result does not depend on the
-- session time zone of whoever calls it. Partition name: <parent>_y<YYYY>m<MM>.
CREATE OR REPLACE FUNCTION public.ensure_offline_archive_partition(p_parent regclass, p_ts timestamptz)
RETURNS void
LANGUAGE plpgsql
AS $$
DECLARE
    v_start timestamp := date_trunc('month', p_ts AT TIME ZONE 'UTC');
    v_end   timestamp := date_trunc('month', p_ts AT TIME ZONE 'UTC') + interval '1 month';
    v_name  text := format('%s_y%sm%s', (SELECT relname FROM pg_class WHERE oid = p_parent),
                           to_char(date_trunc('month', p_ts AT TIME ZONE 'UTC'), 'YYYY'),
                           to_char(date_trunc('month', p_ts AT TIME ZONE 'UTC'), 'MM'));
BEGIN
    EXECUTE format('CREATE TABLE IF NOT EXISTS public.%I PARTITION OF %s FOR VALUES FROM (%L) TO (%L)',
                   v_name, p_parent,
                   to_char(v_start, 'YYYY-MM-DD HH24:MI:SS') || '+00',
                   to_char(v_end, 'YYYY-MM-DD HH24:MI:SS') || '+00');
END;
$$;

-- Current month and the next three, for both archive tables. Older months are created by the job, on demand,
-- while it works through the history.
DO $$
DECLARE
    v_month timestamptz;
    v_offset integer;
BEGIN
    FOR v_offset IN 0..3 LOOP
        v_month := date_trunc('month', now() AT TIME ZONE 'UTC') AT TIME ZONE 'UTC' + (v_offset || ' month')::interval;
        PERFORM public.ensure_offline_archive_partition('public.offline_sync_archive'::regclass, v_month);
        PERFORM public.ensure_offline_archive_partition('public.offline_sync_log_archive'::regclass, v_month);
    END LOOP;
END;
$$;

-- Rollback, after no offline-service pod is on a build that runs the archive job (the archived rows are lost
-- if the tables are dropped, so move them back first):
--   DROP FUNCTION IF EXISTS public.ensure_offline_archive_partition(regclass, timestamptz);
--   DROP TABLE IF EXISTS public.offline_sync_archive, public.offline_sync_log_archive;
--   DELETE FROM flyway_schema_history WHERE version = '2026.11.12.000';
