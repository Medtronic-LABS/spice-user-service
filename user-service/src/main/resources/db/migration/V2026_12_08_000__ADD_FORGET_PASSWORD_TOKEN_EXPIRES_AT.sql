-- UHIS-3574: reset links no longer use a JWT signed with a hardcoded secret. The token is now opaque random
-- (only its SHA-256 is stored in forget_password_short_token) and its expiry lives in its own column.
ALTER TABLE public."user" ADD COLUMN IF NOT EXISTS forget_password_token_expires_at TIMESTAMP;

-- Outstanding links were issued under the old scheme (plaintext short token + JWT) and can no longer be verified;
-- clearing them also removes the plaintext tokens from the table.
UPDATE public."user"
SET forget_password_token = NULL,
    forget_password_short_token = NULL
WHERE forget_password_token IS NOT NULL OR forget_password_short_token IS NOT NULL;
