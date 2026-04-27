-- ============================================================================
-- PgBouncer auth_user + auth_query bootstrap.
--
-- This runs once, inside the postgres container's /docker-entrypoint-initdb.d
-- phase, against the template `postgres` database. Its single job is to give
-- PgBouncer the smallest possible privilege set it needs to look up SCRAM
-- hashes for any app role at connect time.
--
-- Why this pattern instead of a static userlist.txt:
--   * No duplication of secrets across files.
--   * Rotating an app password only touches postgres — pgbouncer picks up the
--     new SCRAM hash on the next login.
--   * Works unchanged when new app users are added later.
--
-- Security note: user_lookup is SECURITY DEFINER and owned by the superuser
-- executing this script (CURRENT_USER) so it can read pg_authid.rolpassword
-- (which is normally locked down). EXECUTE is revoked from PUBLIC and granted
-- only to pgbouncer_auth.
-- ============================================================================

-- Create the low-privilege role PgBouncer will log in as. The password here
-- is only meaningful to pgbouncer; it's the SCRAM handshake used between
-- pgbouncer <-> postgres. Apps never see it.
--
-- Uses DO block so this script is idempotent across volume-preserving restarts.
DO
$do$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pgbouncer_auth') THEN
        CREATE ROLE pgbouncer_auth WITH LOGIN PASSWORD 'pgbouncer_auth_local_only';
    END IF;
END
$do$;

-- Dedicated schema so we don't pollute public with internal infra functions.
CREATE SCHEMA IF NOT EXISTS pgbouncer_auth AUTHORIZATION CURRENT_USER;
GRANT USAGE ON SCHEMA pgbouncer_auth TO pgbouncer_auth;

-- The lookup function. PgBouncer will call it as:
--     SELECT uname, phash FROM pgbouncer_auth.user_lookup($1)
-- and expect back exactly one row — the role's name and its stored SCRAM hash
-- (or NULLs if the role doesn't exist, which pgbouncer translates into an
-- auth failure).
CREATE OR REPLACE FUNCTION pgbouncer_auth.user_lookup(
    IN  i_username TEXT,
    OUT uname      TEXT,
    OUT phash      TEXT
) RETURNS record
LANGUAGE plpgsql
SECURITY DEFINER  -- <-- critical: runs as postgres so it can read pg_authid
SET search_path = pg_catalog, pg_temp
AS $func$
BEGIN
    SELECT a.rolname, a.rolpassword
      INTO uname, phash
      FROM pg_authid a
     WHERE a.rolname = i_username
       AND a.rolcanlogin = TRUE;
END;
$func$;

ALTER FUNCTION pgbouncer_auth.user_lookup(TEXT) OWNER TO CURRENT_USER;
REVOKE ALL ON FUNCTION pgbouncer_auth.user_lookup(TEXT) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION pgbouncer_auth.user_lookup(TEXT) TO pgbouncer_auth;
