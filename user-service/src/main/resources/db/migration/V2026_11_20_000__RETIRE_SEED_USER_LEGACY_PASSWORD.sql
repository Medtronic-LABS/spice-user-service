-- UHIS-3487: the V1 seed super-user's legacy credential was encrypted under a hardcoded
-- pgcrypto key literal. That key is being rotated/retired; a fresh database created after
-- rotation would fail to decrypt this row (key mismatch) the first time anything loads the
-- User entity for it. This migration gives the seed row the same Argon2id password_hash every
-- other migrated account now has, so no fresh install ever depends on that key again.
--
-- The hash below is Argon2id of the same HMAC credential V1 already stored in the clear for this
-- row - not a new secret, and not derived by decrypting anything. No-op wherever the real
-- PasswordHashMigration job already converted this row (password_hash IS NOT NULL).
UPDATE public."user"
SET password = NULL,
    password_hash = '$argon2id$v=19$m=19456,t=2,p=1$lbSgwiT6BUX25EPknTS1uw$H1EIaZ0I947xqJtPD0H58dG7XNcgbgohb57o/1gWa7c'
WHERE username = 'superuser@test.com' AND password_hash IS NULL;

-- V2026_03_05_003 and V2026_06_11_001 copy the super-user's *legacy* `password` column
-- (ciphertext under the same old key) into region_admin, jobuser@test.com, and data_migration
-- on a fresh database, running before this migration in sequence. Propagate the fix the same
-- way they propagated the original credential: copy the super-user's now-fixed password_hash
-- into each of them too. No-op wherever a row is already migrated or doesn't exist.
UPDATE public."user" u
SET password = NULL,
    password_hash = su.password_hash
FROM (SELECT password_hash FROM public."user" WHERE username = 'superuser@test.com') su
WHERE u.username IN ('region_admin', 'jobuser@test.com', 'data_migration')
  AND u.password_hash IS NULL
  AND su.password_hash IS NOT NULL;
