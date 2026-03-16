-- Ensure duplicate emails are rejected at DB level (email column only; null emails allowed).
-- Index is partial: only non-null, non-deleted users so multiple null emails remain allowed.
CREATE UNIQUE INDEX IF NOT EXISTS idx_user_email_unique
    ON "user" (LOWER(email))
    WHERE email IS NOT NULL AND is_deleted = false;
