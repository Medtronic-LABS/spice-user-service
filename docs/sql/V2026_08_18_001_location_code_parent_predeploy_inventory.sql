-- Read-only inventory for V2026_08_18_001__ADD_LOCATION_CODE_PARENT_UNIQUE.sql (UHIS-1872).
-- Safe to run anytime: SELECT only. Does not change data.
--
-- See docs/LOCATION_CODE_PARENT_UNIQUE_ROLLOUT.md for owners, pass criteria, and
-- cross-repo order (must ship with spice-service feature/uhis-1875).
-- Same release window: inventory → this Flyway → spice-service jar.
--   Upsert without indexes → duplicates still insert
--   Indexes without upsert → re-upload unique violations bubble to admin as raw DB / INVALID_FILE
--
-- Per env (do not skip):
--   1. Run this script.
--   2. Attach the output to the release ticket.
--   3. Geo owner merge / soft-delete until every duplicate_*_count = 0.
--   4. Re-run this script; attach the clean result; THEN promote Flyway.
--
-- Flyway DO $$ WILL abort on any remaining (code, parent) duplicate group. That is
-- intentional — treating a failed migrate as a surprise (or a Flyway defect) is wrong.
-- Do not retry Flyway on dirty data.
--
-- Pass criteria: every duplicate_*_count = 0.

-- 1. Division (code, country_id)
SELECT COUNT(*) AS duplicate_division_code_country_count
FROM (
    SELECT code, country_id
    FROM division
    WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
    GROUP BY code, country_id
    HAVING COUNT(*) > 1
) dups;

SELECT code, country_id, COUNT(*) AS row_count, array_agg(id ORDER BY id) AS ids
FROM division
WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
GROUP BY code, country_id
HAVING COUNT(*) > 1
ORDER BY row_count DESC, code
LIMIT 100;

-- 2. District (code, division_id) among active rows that have a division.
--    Narrative (code, parent) only — source of truth is district_code_active_uidx
--    (CAST(code AS bigint)); same code in two divisions is already illegal.
SELECT COUNT(*) AS duplicate_district_code_division_count
FROM (
    SELECT code, division_id
    FROM district
    WHERE is_deleted = false AND division_id IS NOT NULL
      AND code IS NOT NULL AND btrim(code) <> ''
    GROUP BY code, division_id
    HAVING COUNT(*) > 1
) dups;

SELECT code, division_id, COUNT(*) AS row_count, array_agg(id ORDER BY id) AS ids
FROM district
WHERE is_deleted = false AND division_id IS NOT NULL
  AND code IS NOT NULL AND btrim(code) <> ''
GROUP BY code, division_id
HAVING COUNT(*) > 1
ORDER BY row_count DESC, code
LIMIT 100;

-- 3. Chiefdom (code, district_id)
SELECT COUNT(*) AS duplicate_chiefdom_code_district_count
FROM (
    SELECT code, district_id
    FROM chiefdom
    WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
    GROUP BY code, district_id
    HAVING COUNT(*) > 1
) dups;

SELECT code, district_id, COUNT(*) AS row_count, array_agg(id ORDER BY id) AS ids
FROM chiefdom
WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
GROUP BY code, district_id
HAVING COUNT(*) > 1
ORDER BY row_count DESC, code
LIMIT 100;

-- 4. Village (code, chiefdom_id)
SELECT COUNT(*) AS duplicate_village_code_chiefdom_count
FROM (
    SELECT code, chiefdom_id
    FROM village
    WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
    GROUP BY code, chiefdom_id
    HAVING COUNT(*) > 1
) dups;

SELECT code, chiefdom_id, COUNT(*) AS row_count, array_agg(id ORDER BY id) AS ids
FROM village
WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
GROUP BY code, chiefdom_id
HAVING COUNT(*) > 1
ORDER BY row_count DESC, code
LIMIT 100;

-- 5. Sub-village (code, village_id)
SELECT COUNT(*) AS duplicate_sub_village_code_village_count
FROM (
    SELECT code, village_id
    FROM sub_village
    WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
    GROUP BY code, village_id
    HAVING COUNT(*) > 1
) dups;

SELECT code, village_id, COUNT(*) AS row_count, array_agg(id ORDER BY id) AS ids
FROM sub_village
WHERE is_deleted = false AND code IS NOT NULL AND btrim(code) <> ''
GROUP BY code, village_id
HAVING COUNT(*) > 1
ORDER BY row_count DESC, code
LIMIT 100;
