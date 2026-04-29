--Updating REPORT_ADMIN level and group name
UPDATE role
SET group_name = 'REPORTS',
    level = 5
WHERE name = 'REPORT_ADMIN'
  AND group_name = 'SPICE INSIGHTS';
