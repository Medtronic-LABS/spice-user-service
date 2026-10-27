-- Expand only: the legacy "password" column is deliberately retained until the migration is verified.
ALTER TABLE public."user" ADD COLUMN IF NOT EXISTS password_hash TEXT;
