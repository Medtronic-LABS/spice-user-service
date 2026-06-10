-- Soft-delete SPICE group roles that are no longer in the allowed role list.
UPDATE public."role"
SET is_deleted = true,
    is_active = false,
    updated_at = CURRENT_TIMESTAMP
WHERE group_name = 'SPICE'
  AND name NOT IN (
    'AREA_MANAGER',
    'CHCP',
    'DIVISIONAL_MANAGER',
    'FO',
    'HE',
    'JOB_USER',
    'NURSE',
    'PO',
    'REGION_ADMIN',
    'SHASTIYA_KORMI',
    'SUPER_ADMIN',
    'SUPER_USER'
  )
  AND is_deleted = false;
