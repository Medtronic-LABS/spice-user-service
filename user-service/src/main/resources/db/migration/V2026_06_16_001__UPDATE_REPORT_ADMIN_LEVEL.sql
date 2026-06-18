-- Raise REPORT_ADMIN role level so HO/DM users can assign Reports suite access
-- when creating Area Manager / Divisional Manager users (roles-list filters by level).
UPDATE public."role"
SET level = 13,
    updated_at = CURRENT_TIMESTAMP
WHERE name = 'REPORT_ADMIN'
  AND level = 5
  AND is_deleted = false;
