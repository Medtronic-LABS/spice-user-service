-- =============================================================================
-- READ-ONLY pre-deploy inventory for V2026_08_07_001__ADD_DISTRICT_CODE_CONSTRAINTS
-- UHIS-1882 / UHIS-1892 — run BEFORE promoting user-service to each env.
--
-- Safe to run anytime: SELECT only. Does not change data.
-- A non-empty result from sections 2 or 3 means Flyway WILL abort — fix data first.
-- See docs/DISTRICT_CODE_CONSTRAINTS_ROLLOUT.md for owners and rollout steps.
--
-- Invalid format (matches CHECK district_code_numeric_chk):
--   code ~ '^[1-9][0-9]*$' AND char_length(code) BETWEEN 1 AND 4
-- =============================================================================

-- ---------------------------------------------------------------------------
-- 1) Summary (expect zeros before promote)
-- ---------------------------------------------------------------------------
SELECT
    (SELECT COUNT(*) FROM district
     WHERE code IS NULL
        OR TRIM(code) = ''
        OR code !~ '^[1-9][0-9]*$'
        OR char_length(code) > 4) AS invalid_format_row_count,
    (SELECT COUNT(*) FROM (
         SELECT CAST(code AS bigint)
         FROM district
         WHERE is_deleted = false
           AND code IS NOT NULL
           AND TRIM(code) <> ''
           AND code ~ '^[0-9]+$'
         GROUP BY CAST(code AS bigint)
         HAVING COUNT(*) > 1
     ) d) AS duplicate_active_partition_id_count;

-- ---------------------------------------------------------------------------
-- 2) Rows that fail format / NOT NULL / length
--    Matches migration preflight (null, blank, non-numeric, leading zero, length > 4)
-- ---------------------------------------------------------------------------
SELECT
    d.id,
    d.name,
    d.code,
    char_length(d.code) AS code_length,
    d.country_id,
    d.division_id,
    d.tenant_id,
    d.is_active,
    d.is_deleted,
    CASE
        WHEN d.code IS NULL THEN 'NULL'
        WHEN TRIM(d.code) = '' THEN 'BLANK'
        WHEN d.code ~ '^0[0-9]*$' THEN 'LEADING_ZERO_OR_ZERO'
        WHEN d.code !~ '^[0-9]+$' THEN 'NON_NUMERIC'
        WHEN char_length(d.code) > 4 THEN 'TOO_LONG'
        ELSE 'OTHER_FORMAT'
    END AS issue
FROM district d
WHERE d.code IS NULL
   OR TRIM(d.code) = ''
   OR d.code !~ '^[1-9][0-9]*$'
   OR char_length(d.code) > 4
ORDER BY d.is_deleted, d.country_id, d.id;

-- ---------------------------------------------------------------------------
-- 3) Active rows that share the same CAST(code AS bigint) partition_id
--    Matches migration preflight duplicate check (unique index target).
--    Only includes rows whose code casts cleanly; fix section-2 rows first.
-- ---------------------------------------------------------------------------
SELECT
    CAST(d.code AS bigint) AS partition_id,
    COUNT(*) AS active_row_count,
    array_agg(d.id ORDER BY d.id) AS district_ids,
    array_agg(d.name ORDER BY d.id) AS district_names,
    array_agg(d.code ORDER BY d.id) AS codes,
    array_agg(d.country_id ORDER BY d.id) AS country_ids
FROM district d
WHERE d.is_deleted = false
  AND d.code IS NOT NULL
  AND TRIM(d.code) <> ''
  AND d.code ~ '^[0-9]+$'
GROUP BY CAST(d.code AS bigint)
HAVING COUNT(*) > 1
ORDER BY partition_id;

-- Detail rows for those duplicate partition_ids
SELECT
    CAST(d.code AS bigint) AS partition_id,
    d.id,
    d.name,
    d.code,
    d.country_id,
    d.division_id,
    d.tenant_id,
    d.is_active,
    d.updated_at
FROM district d
WHERE d.is_deleted = false
  AND d.code IS NOT NULL
  AND TRIM(d.code) <> ''
  AND d.code ~ '^[0-9]+$'
  AND CAST(d.code AS bigint) IN (
      SELECT CAST(x.code AS bigint)
      FROM district x
      WHERE x.is_deleted = false
        AND x.code IS NOT NULL
        AND TRIM(x.code) <> ''
        AND x.code ~ '^[0-9]+$'
      GROUP BY CAST(x.code AS bigint)
      HAVING COUNT(*) > 1
  )
ORDER BY partition_id, d.id;
