-- UHIS-1882/1883 / UHIS-1892: FHIR store partition_id is derived by casting district.code to int.
-- code was a plain nullable varchar with no uniqueness/format guard; a bad upload
-- (UHIS-1872) could produce a null/duplicate/non-numeric code and corrupt the
-- partition key. Enforce data integrity at the DB layer before UHIS-1883 rollout.
--
-- Format: ^[1-9][0-9]*$ (no leading zeros) AND char_length BETWEEN 1 AND 4 — matches
-- spice-service isValidCode (length ≤ 4) + isValidDistrictCode. Caps values to a safe
-- int partition_id range (max 9999); without the length guard, other clients could insert
-- huge digit strings that break int cast. Uniqueness is on CAST(code AS bigint) for active
-- rows. Keep in sync with VillageServiceImpl / DistrictServiceImpl /
-- existsByNumericCodeAndIsDeletedFalse.
--
-- PRE-DEPLOY (mandatory per env — do not treat a failed Flyway as a surprise):
--   Run the read-only inventory BEFORE promote:
--     docs/sql/V2026_08_07_001_district_code_predeploy_inventory.sql
--   Rollout owners + pass criteria + cross-repo order:
--     docs/DISTRICT_CODE_CONSTRAINTS_ROLLOUT.md
--   The DO $$ preflight below mirrors that inventory and WILL abort if counts are non-zero.
--
-- DEPLOY ORDER (paired with spice-service feature/uhis-1892):
--   1. Data audit (inventory) → fix until clean.
--   2. Apply THIS user-service migration.
--   3. Deploy spice-service validation (upload + DistrictServiceImpl CRUD → API 2103/2104).
--      Before step 2, writers can still insert bad codes if spice is not yet validating.
--      After step 2 without step 3, UI may hit raw DB errors — keep the gap short.
--
-- CONCURRENCY: App check-then-insert can race; district_code_active_uidx is the source of truth.
-- spice-service catches DataIntegrityViolationException on this index and converts to skip/conflict.

-- Fail loudly per-environment instead of silently applying a constraint that data can't satisfy.
-- Same checks as docs/sql/V2026_08_07_001_district_code_predeploy_inventory.sql — fix data first.
-- Duplicate abort includes sample partition_ids/codes in EXCEPTION DETAIL (+ NOTICE) for faster remediation.
DO $$
DECLARE
    bad_count INT;
    sample_detail TEXT;
BEGIN
    SELECT COUNT(*) INTO bad_count
    FROM district
    WHERE code IS NULL
       OR TRIM(code) = ''
       OR code !~ '^[1-9][0-9]*$'
       OR char_length(code) > 4;
    IF bad_count > 0 THEN
        SELECT string_agg(
                   format('id=%s code=%s', id, coalesce(quote_literal(code), 'NULL')),
                   ', '
                   ORDER BY id
               )
        INTO sample_detail
        FROM (
            SELECT id, code
            FROM district
            WHERE code IS NULL
               OR TRIM(code) = ''
               OR code !~ '^[1-9][0-9]*$'
               OR char_length(code) > 4
            ORDER BY id
            LIMIT 30
        ) bad_codes;

        RAISE NOTICE
            'V2026_08_07_001: invalid district.code samples (up to 30): %',
            sample_detail;

        RAISE EXCEPTION
            'V2026_08_07_001: % district row(s) have a null/blank/non-numeric/leading-zero/too-long (>4) code; fix data before this migration can run',
            bad_count
            USING DETAIL = coalesce(sample_detail, '(none)');
    END IF;

    SELECT COUNT(*) INTO bad_count
    FROM (
        SELECT CAST(code AS bigint) AS partition_id
        FROM district
        WHERE is_deleted = false
        GROUP BY CAST(code AS bigint)
        HAVING COUNT(*) > 1
    ) duplicate_active_partition_ids;
    IF bad_count > 0 THEN
        -- Sample up to 20 duplicate groups: partition_id, distinct codes, district ids
        SELECT string_agg(
                   format(
                       'partition_id=%s codes=[%s] ids=[%s]',
                       partition_id,
                       codes,
                       ids
                   ),
                   '; '
                   ORDER BY partition_id
               )
        INTO sample_detail
        FROM (
            SELECT
                CAST(code AS bigint) AS partition_id,
                string_agg(DISTINCT code, ',' ORDER BY code) AS codes,
                string_agg(id::text, ',' ORDER BY id) AS ids
            FROM district
            WHERE is_deleted = false
            GROUP BY CAST(code AS bigint)
            HAVING COUNT(*) > 1
            ORDER BY CAST(code AS bigint)
            LIMIT 20
        ) dup_groups;

        RAISE NOTICE
            'V2026_08_07_001: duplicate active partition_id samples (up to 20 groups): %',
            sample_detail;

        RAISE EXCEPTION
            'V2026_08_07_001: % duplicate active district partition id(s) (CAST(code AS bigint)); fix data before this migration can run — see DETAIL for samples; full inventory: docs/sql/V2026_08_07_001_district_code_predeploy_inventory.sql',
            bad_count
            USING DETAIL = coalesce(sample_detail, '(none)');
    END IF;
END $$;

ALTER TABLE district ALTER COLUMN code SET NOT NULL;

-- Guarded (rather than plain ADD CONSTRAINT) so this migration can be re-run safely if a prior
-- attempt applied it outside Flyway's transaction (e.g. a SQL client run statement-by-statement).
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conrelid = 'public.district'::regclass
          AND conname = 'district_code_numeric_chk'
    ) THEN
        ALTER TABLE district DROP CONSTRAINT district_code_numeric_chk;
    END IF;
    -- Length 1–4 matches app AdminConstants.FOUR; keeps partition_id safely inside int range.
    ALTER TABLE district ADD CONSTRAINT district_code_numeric_chk
        CHECK (code ~ '^[1-9][0-9]*$' AND char_length(code) BETWEEN 1 AND 4);
END $$;

DROP INDEX IF EXISTS district_code_active_uidx;
CREATE UNIQUE INDEX district_code_active_uidx ON district ((CAST(code AS bigint))) WHERE is_deleted = false;
