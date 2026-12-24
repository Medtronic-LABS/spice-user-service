-- UHIS-4074: clear the old pre-built follow-up files, once, at the UHIS-4031 release.
--
-- Why: UHIS-4031 makes a first follow-up sync (lastSyncTime = null) return completed follow-ups too,
-- with their calls. Where pre-built first-sync files are served (PRE_SYNC_SERVE_ENABLED=true), that
-- request is answered from pre_sync_file, and files built before the release hold open follow-ups
-- only. Without this script, existing users could get the old file, without their history, for up to
-- 30 days (the LAZY full-rebuild interval).
--
-- What: soft-deletes every active FOLLOW_UPS row. Other collections (HOUSEHOLDS, MEMBERS,
-- MEMBER_ASSESSMENT_HISTORY) are not touched. A soft-deleted row counts as "no file": the user's next
-- first sync is assembled live, and offline-service rebuilds the file, reviving the same row. Nothing
-- is deleted from object storage; the rebuilt file overwrites it.
--
-- When: right AFTER spice-service and offline-service with UHIS-4031 are deployed. Run it earlier and
-- the files may be rebuilt by the old code, still without completed follow-ups.
--
-- How: database uhis_db, with psql. Safe to run again: the second run updates 0 rows.
-- If PRE_SYNC_SERVE_ENABLED is false in the environment, the script is harmless (it may update 0 rows).
--
-- Load: with PRE_SYNC_SCHEDULING_ENABLED=true, the next nightly pre-sync run rebuilds the follow-up file
-- of every user it covers in full, like a periodic full-rebuild night.

-- 1. Before: active rows per collection (note the FOLLOW_UPS count).
SELECT collection, count(*) AS active_rows
FROM public.pre_sync_file
WHERE is_deleted = false
GROUP BY collection
ORDER BY collection;

-- 2. Clear the follow-up files. psql prints "UPDATE n": n should equal the FOLLOW_UPS count above.
BEGIN;

UPDATE public.pre_sync_file
SET is_deleted = true,
    updated_at = CURRENT_TIMESTAMP,
    updated_by = 1
WHERE collection = 'FOLLOW_UPS'
  AND is_deleted = false;

COMMIT;

-- 3. After: FOLLOW_UPS should no longer be listed; the other collections keep their counts.
SELECT collection, count(*) AS active_rows
FROM public.pre_sync_file
WHERE is_deleted = false
GROUP BY collection
ORDER BY collection;
