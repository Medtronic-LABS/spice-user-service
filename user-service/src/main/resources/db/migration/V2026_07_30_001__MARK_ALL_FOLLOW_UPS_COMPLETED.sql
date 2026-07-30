-- One-time data fix for this release: close out all outstanding follow-up
-- (call_register) records so they stop surfacing in follow-up worklists.
UPDATE call_register
SET is_completed = true,
    updated_at = CURRENT_TIMESTAMP
WHERE is_completed IS DISTINCT FROM true
  AND is_deleted = false;
