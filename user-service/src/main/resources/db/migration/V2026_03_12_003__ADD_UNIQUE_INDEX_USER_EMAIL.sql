-- 1. Soft-delete duplicate emails (case-insensitive): keep one row per LOWER(email), mark the rest as deleted.
--    Among non-null, non-deleted users we keep the row with the smallest id per email and soft-delete the others.
UPDATE "user" u
SET is_deleted = true,
    updated_at = CURRENT_TIMESTAMP
FROM (
    SELECT id,
           MIN(id) OVER (PARTITION BY LOWER(email)) AS keeper_id
    FROM "user"
    WHERE email IS NOT NULL AND is_deleted = false
) dupes
WHERE u.id = dupes.id
  AND dupes.id != dupes.keeper_id;

-- 2. Ensure duplicate emails are rejected at DB level (email column only; null emails allowed).
--    Index is partial: only non-null, non-deleted users so multiple null emails remain allowed.
CREATE UNIQUE INDEX IF NOT EXISTS idx_user_email_unique
    ON "user" (LOWER(email))
    WHERE email IS NOT NULL AND is_deleted = false;
