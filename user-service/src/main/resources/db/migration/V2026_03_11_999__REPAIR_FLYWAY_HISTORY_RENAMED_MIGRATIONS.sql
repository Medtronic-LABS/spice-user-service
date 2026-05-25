-- Repair flyway_schema_history after correcting non-standard migration filenames
-- (DD_MM was used instead of YYYY_MM_DD). Version is intentionally earlier than the
-- renamed migrations so this runs before Flyway can re-apply them on existing databases.

-- Remove failed entries for old script names so the corrected migrations can run.
DELETE FROM flyway_schema_history
WHERE success = false
  AND script IN (
    'V2026_12_03_000__NCD_CVD_RISK_ALGORITHM.sql',
    'V2026_24_03_000__META_CODE_DETAILS_EYE_CARE.sql',
    'V2026_22_04_001__ASSIGN_REPORT_ADMIN_TO_SUPER_USER.sql'
  );

-- NCD CVD risk algorithm: 2026_12_03_000 (invalid month) -> 2026_03_12_000 (12 Mar 2026)
UPDATE flyway_schema_history
SET version = '2026.03.12.000',
    script = 'V2026_03_12_000__NCD_CVD_RISK_ALGORITHM.sql',
    description = 'NCD CVD RISK ALGORITHM'
WHERE script = 'V2026_12_03_000__NCD_CVD_RISK_ALGORITHM.sql'
  AND success = true;

-- Eye care meta codes: 2026_24_03_000 (invalid month) -> 2026_03_24_000 (24 Mar 2026)
UPDATE flyway_schema_history
SET version = '2026.03.24.000',
    script = 'V2026_03_24_000__META_CODE_DETAILS_EYE_CARE.sql',
    description = 'META CODE DETAILS EYE CARE'
WHERE script = 'V2026_24_03_000__META_CODE_DETAILS_EYE_CARE.sql'
  AND success = true;

-- Report admin assignment: 2026_22_04_001 (invalid month) -> 2026_04_22_001 (22 Apr 2026)
UPDATE flyway_schema_history
SET version = '2026.04.22.001',
    script = 'V2026_04_22_001__ASSIGN_REPORT_ADMIN_TO_SUPER_USER.sql',
    description = 'ASSIGN REPORT ADMIN TO SUPER USER'
WHERE script = 'V2026_22_04_001__ASSIGN_REPORT_ADMIN_TO_SUPER_USER.sql'
  AND success = true;
