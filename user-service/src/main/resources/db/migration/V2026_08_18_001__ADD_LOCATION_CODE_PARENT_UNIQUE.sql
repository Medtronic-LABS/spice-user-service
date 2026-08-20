-- UHIS-1872 follow-up: location hierarchy bulk-upload must be idempotent on (code, parent).
-- District already has a stronger global unique on CAST(code AS bigint) WHERE is_deleted = false
-- (V2026_08_07_001 / district_code_active_uidx) for FHIR partition_id. Same numeric code in two
-- divisions is already illegal. district_code_division_active_uidx is kept so the (code, parent)
-- story is visible in the DB — it is NOT the district source of truth. spice-service still
-- matches district globally by numeric code (partition_id) and must catch BOTH index names
-- on insert races (Postgres may report either).
-- This migration also adds:
--   division (code, country_id)
--   district (code, division_id) for rows that have a division  [narrative; see above]
--   chiefdom (code, district_id)
--   village (code, chiefdom_id)
--   sub_village (code, village_id)
-- Partial WHERE is_deleted = false AND code is non-blank so soft-deleted / legacy blank codes
-- do not block the index. Blank codes are rejected on import; they are not a unique key.
-- spice-service upserts division by (countryId, code); without this index a concurrent /
-- double upload can still insert duplicate divisions.
--
-- PRE-DEPLOY (every env — do not treat a failed Flyway as a surprise):
--   Run the read-only inventory BEFORE promote:
--     docs/sql/V2026_08_18_001_location_code_parent_predeploy_inventory.sql
--   Rollout owners + pass criteria + cross-repo order:
--     docs/LOCATION_CODE_PARENT_UNIQUE_ROLLOUT.md
--   Attach inventory output to the release ticket. Geo owner merge/soft-delete until
--   every duplicate_*_count = 0, THEN promote. The DO $$ below mirrors that inventory
--   and WILL abort on remaining UHIS-1872 (code, parent) groups — that is intentional.
--   Do not retry Flyway on dirty data.
--
-- DEPLOY ORDER (paired with spice-service feature/uhis-1875; same release window):
--   1. Inventory clean (all duplicate_*_count = 0) + ticket attachment
--   2. Apply this user-service Flyway
--   3. Deploy spice-service feature/uhis-1875 jar (upsert keys off the index names below)
-- Must ship together. Upsert without indexes → duplicates still insert.
-- Indexes without upsert → re-upload unique violations bubble to admin as raw DB / INVALID_FILE (10003).

DO $$
DECLARE
    bad_count INT;
    sample_detail TEXT;
BEGIN
    SELECT COUNT(*) INTO bad_count
    FROM (
        SELECT code, country_id
        FROM division
        WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
        GROUP BY code, country_id
        HAVING COUNT(*) > 1
    ) dups;
    IF bad_count > 0 THEN
        SELECT string_agg(format('code=%s country_id=%s', quote_literal(code), country_id), ', ' ORDER BY code)
        INTO sample_detail
        FROM (
            SELECT code, country_id
            FROM division
            WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
            GROUP BY code, country_id
            HAVING COUNT(*) > 1
            ORDER BY code
            LIMIT 20
        ) samples;
        RAISE EXCEPTION
            'V2026_08_18_001 abort is intentional: % duplicate active division (code, country_id) group(s) (UHIS-1872). Run inventory; geo owner merge/soft-delete until duplicate_*_count = 0; then promote. Do not retry Flyway on dirty data.',
            bad_count
            USING DETAIL = coalesce(sample_detail, '(none)');
    END IF;

    SELECT COUNT(*) INTO bad_count
    FROM (
        SELECT code, division_id
        FROM district
        WHERE is_deleted = false AND division_id IS NOT NULL
          AND code IS NOT NULL AND btrim(code) <> ''
        GROUP BY code, division_id
        HAVING COUNT(*) > 1
    ) dups;
    IF bad_count > 0 THEN
        SELECT string_agg(format('code=%s division_id=%s', quote_literal(code), division_id), ', ' ORDER BY code)
        INTO sample_detail
        FROM (
            SELECT code, division_id
            FROM district
            WHERE is_deleted = false AND division_id IS NOT NULL
              AND code IS NOT NULL AND btrim(code) <> ''
            GROUP BY code, division_id
            HAVING COUNT(*) > 1
            ORDER BY code
            LIMIT 20
        ) samples;
        RAISE EXCEPTION
            'V2026_08_18_001 abort is intentional: % duplicate active district (code, division_id) group(s) (UHIS-1872). Run inventory; geo owner merge/soft-delete until duplicate_*_count = 0; then promote. Do not retry Flyway on dirty data.',
            bad_count
            USING DETAIL = coalesce(sample_detail, '(none)');
    END IF;

    SELECT COUNT(*) INTO bad_count
    FROM (
        SELECT code, district_id
        FROM chiefdom
        WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
        GROUP BY code, district_id
        HAVING COUNT(*) > 1
    ) dups;
    IF bad_count > 0 THEN
        SELECT string_agg(format('code=%s district_id=%s', quote_literal(code), district_id), ', ' ORDER BY code)
        INTO sample_detail
        FROM (
            SELECT code, district_id
            FROM chiefdom
            WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
            GROUP BY code, district_id
            HAVING COUNT(*) > 1
            ORDER BY code
            LIMIT 20
        ) samples;
        RAISE EXCEPTION
            'V2026_08_18_001 abort is intentional: % duplicate active chiefdom (code, district_id) group(s) (UHIS-1872). Run inventory; geo owner merge/soft-delete until duplicate_*_count = 0; then promote. Do not retry Flyway on dirty data.',
            bad_count
            USING DETAIL = coalesce(sample_detail, '(none)');
    END IF;

    SELECT COUNT(*) INTO bad_count
    FROM (
        SELECT code, chiefdom_id
        FROM village
        WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
        GROUP BY code, chiefdom_id
        HAVING COUNT(*) > 1
    ) dups;
    IF bad_count > 0 THEN
        SELECT string_agg(format('code=%s chiefdom_id=%s', quote_literal(code), chiefdom_id), ', ' ORDER BY code)
        INTO sample_detail
        FROM (
            SELECT code, chiefdom_id
            FROM village
            WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
            GROUP BY code, chiefdom_id
            HAVING COUNT(*) > 1
            ORDER BY code
            LIMIT 20
        ) samples;
        RAISE EXCEPTION
            'V2026_08_18_001 abort is intentional: % duplicate active village (code, chiefdom_id) group(s) (UHIS-1872). Run inventory; geo owner merge/soft-delete until duplicate_*_count = 0; then promote. Do not retry Flyway on dirty data.',
            bad_count
            USING DETAIL = coalesce(sample_detail, '(none)');
    END IF;

    SELECT COUNT(*) INTO bad_count
    FROM (
        SELECT code, village_id
        FROM sub_village
        WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
        GROUP BY code, village_id
        HAVING COUNT(*) > 1
    ) dups;
    IF bad_count > 0 THEN
        SELECT string_agg(format('code=%s village_id=%s', quote_literal(code), village_id), ', ' ORDER BY code)
        INTO sample_detail
        FROM (
            SELECT code, village_id
            FROM sub_village
            WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
            GROUP BY code, village_id
            HAVING COUNT(*) > 1
            ORDER BY code
            LIMIT 20
        ) samples;
        RAISE EXCEPTION
            'V2026_08_18_001 abort is intentional: % duplicate active sub_village (code, village_id) group(s) (UHIS-1872). Run inventory; geo owner merge/soft-delete until duplicate_*_count = 0; then promote. Do not retry Flyway on dirty data.',
            bad_count
            USING DETAIL = coalesce(sample_detail, '(none)');
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS division_code_country_active_uidx
    ON division (code, country_id)
    WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> '';

CREATE UNIQUE INDEX IF NOT EXISTS district_code_division_active_uidx
    ON district (code, division_id)
    WHERE is_deleted = false AND division_id IS NOT NULL AND code IS NOT NULL AND btrim(code) <> '';
-- Narrative (code, parent) only. Source of truth remains district_code_active_uidx
-- (CAST(code AS bigint)). Same code in two divisions is already illegal.

CREATE UNIQUE INDEX IF NOT EXISTS chiefdom_code_district_active_uidx
    ON chiefdom (code, district_id)
    WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> '';

CREATE UNIQUE INDEX IF NOT EXISTS village_code_chiefdom_active_uidx
    ON village (code, chiefdom_id)
    WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> '';

CREATE UNIQUE INDEX IF NOT EXISTS sub_village_code_village_active_uidx
    ON sub_village (code, village_id)
    WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> '';
