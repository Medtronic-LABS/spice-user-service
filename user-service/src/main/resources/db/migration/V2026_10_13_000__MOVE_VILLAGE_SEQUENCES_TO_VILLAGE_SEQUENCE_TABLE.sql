-- UHIS-2712: getMemberSequenceByVillageId / getHouseholdSequenceByVillageId used to
-- UPDATE village SET member_sequence/household_sequence = ... + 1, which row-locks the
-- heavily-read village table for every member/household creation and leaves a dead
-- tuple behind each call. Move the counters to a dedicated table so they no longer
-- contend with village reads/writes. village.member_sequence/household_sequence are
-- left in place (now unused) rather than dropped, to keep this change reversible.
--
-- Rollback (manual, run as one transaction if this migration must be reverted after
-- some calls have already landed on village_sequence):
--   UPDATE village v SET
--       member_sequence = GREATEST(v.member_sequence, s.member_sequence),
--       household_sequence = GREATEST(v.household_sequence, s.household_sequence)
--   FROM village_sequence s WHERE s.village_id = v.id;
--   -- then recreate the pre-UHIS-2712 procedure bodies (UPDATE village ... + 1) from
--   -- V2024_10_7_000__MEMBER_SEQUENCE.sql / V2024_10_14_000__HOUSEHOLD_SEQUENCE.sql.
-- Using GREATEST (not a plain overwrite) matters because village's columns stop
-- advancing the moment this migration lands, so village_sequence is always >= village.
--
-- Unknown villageId behaviour change: the procedures used to silently return NULL for
-- an id with no village row; they now raise a FK violation (caught by admin-service's
-- shared exception handler as a 500) instead of minting a "null"-suffixed patient/
-- household number. Flag this to QA. Inactive/deleted villages still get counters,
-- same as before.
--
-- Concurrent registrations in the same village still serialize against each other
-- (now on the village_sequence row, not village) -- that's inherent to a gapless
-- per-village counter, not something this migration removes. The win is that village
-- reads/writes no longer contend with registrations, and village gets no more dead
-- tuples from this path.

-- Fail fast rather than hang app startup indefinitely if some other long-running
-- transaction is already holding a lock on village when this migration runs.
SET LOCAL lock_timeout = '5s';

-- Explicit, so the backfill-is-race-free guarantee doesn't silently depend on the
-- village_sequence(village_id) FK below -- a future edit that drops that FK, or that
-- moves this table's creation into an earlier migration, would otherwise quietly
-- reopen the lost-increment window during cutover.
LOCK TABLE village IN SHARE ROW EXCLUSIVE MODE;

CREATE TABLE village_sequence (
    village_id BIGINT PRIMARY KEY REFERENCES village(id),
    member_sequence BIGINT NOT NULL DEFAULT 0,
    household_sequence BIGINT NOT NULL DEFAULT 0
) WITH (fillfactor = 75);

-- COALESCE guards against pre-existing NULL rows: the source columns are nullable
-- (added via ADD COLUMN ... DEFAULT 0 with no NOT NULL in V2024_10_7_000 /
-- V2024_10_14_000), but village_sequence's columns are NOT NULL.
INSERT INTO village_sequence (village_id, member_sequence, household_sequence)
SELECT id, COALESCE(member_sequence, 0), COALESCE(household_sequence, 0) FROM village;

DROP PROCEDURE IF EXISTS getMemberSequenceByVillageId;

CREATE PROCEDURE getMemberSequenceByVillageId(IN villageId BIGINT, OUT sequence BIGINT)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO village_sequence (village_id, member_sequence)
    VALUES (villageId, 1)
    ON CONFLICT (village_id) DO UPDATE
        SET member_sequence = village_sequence.member_sequence + 1
    RETURNING member_sequence INTO sequence;
END;
$$;

DROP PROCEDURE IF EXISTS getHouseholdSequenceByVillageId;

CREATE PROCEDURE getHouseholdSequenceByVillageId(IN villageId BIGINT, OUT sequence BIGINT)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO village_sequence (village_id, household_sequence)
    VALUES (villageId, 1)
    ON CONFLICT (village_id) DO UPDATE
        SET household_sequence = village_sequence.household_sequence + 1
    RETURNING household_sequence INTO sequence;
END;
$$;
