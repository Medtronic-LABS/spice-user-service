-- ============================================================================================================
-- SimpleApp backfill: at most one waiting or running run per district, enforced by the database
-- ------------------------------------------------------------------------------------------------------------
-- admin-service (POST /simpleapp-integration/backfills) checked for a REQUESTED/RUNNING run of the district and then
-- inserted a new one. Two requests at the same time both passed the check and stored two runs for one district, and
-- simple_app_integration_backfill_run_unfinished_idx is not unique, so nothing refused the second. This partial unique
-- index refuses it; admin-service answers 409 BACKFILL_IN_PROGRESS, as for the check.
--
-- Writers of the run table: admin-service inserts REQUESTED runs; simple-integration-service's backfill job moves a run
-- REQUESTED -> RUNNING -> COMPLETED / FAILED and never makes a second run of a district active, so it is not affected.
-- partition_ids is the district code as text; a NULL scope is not constrained (unique indexes ignore NULL).
--
-- Duplicates stored before this migration would make the index fail: the oldest active run of each district is kept
-- and the later ones are marked FAILED with the reason in last_error (request them again once the kept run finishes).
--
-- Rollback (manual):
--   DROP INDEX IF EXISTS simple_app_integration_backfill_run_one_active_uq;
-- ============================================================================================================

UPDATE simple_app_integration_backfill_run r
SET status = 'FAILED',
    last_error = 'Duplicate active backfill run of district ' || r.partition_ids || ': run ' || keep.run_id
        || ' is kept (one active run per district)',
    updated_at = now()
FROM (SELECT partition_ids, min(run_id) AS run_id
      FROM simple_app_integration_backfill_run
      WHERE status IN ('REQUESTED', 'RUNNING') AND partition_ids IS NOT NULL
      GROUP BY partition_ids
      HAVING count(*) > 1) keep
WHERE r.partition_ids = keep.partition_ids
  AND r.status IN ('REQUESTED', 'RUNNING')
  AND r.run_id <> keep.run_id;

CREATE UNIQUE INDEX IF NOT EXISTS simple_app_integration_backfill_run_one_active_uq
    ON simple_app_integration_backfill_run (partition_ids)
    WHERE status IN ('REQUESTED', 'RUNNING');
