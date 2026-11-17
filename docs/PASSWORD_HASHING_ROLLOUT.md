# UHIS-1033: server-side password hashing

## Contract and implementation

Web and Android continue sending their existing HMAC-SHA512 hex credential over TLS.
The server stores Argon2id of that credential (random 16-byte salt, 32-byte output,
19 MiB memory, two iterations, one lane). The encoded value carries its algorithm and
parameters. Benchmark concurrent login traffic on deployment hardware before activation.

**Threat model.** This protects against a leaked database or backup. It does not stop replay
of a captured credential: the HMAC key is a public client-side constant, so the credential is
password-equivalent. Replay resistance needs a separate change (second factor, or a PAKE such
as OPAQUE). Keep login bodies out of ingress, gateway and APM logs.

The web HMAC key (`passwordHashKey`) must never change for a given user database: every stored
hash is derived from its output, so changing it forces a reset for every user. It must also match
across web, report web and Android, and across any environments sharing or restoring a DB.

The shared helper `PasswordCredentials` (common-service) pads lowercase hex shorter than
128 characters to 128 before hashing and verification, because Android's `BigInteger` formatting
drops leading zero digits while the web retains them. Non-hex legacy credentials keep their exact
representation. Credentials longer than 128 characters are rejected.

A non-null `password_hash` is authoritative. A mismatch or malformed hash never falls back to the
legacy `password` column. `password_hash` is excluded from JSON and `toString`; the legacy
`password` is excluded from `toString` and is write-only in JSON, so neither credential can leave
the service in a serialized `User`. Both are also in `AuditColumnDenylist`, so neither is copied
into `audit_log.changes` (`User` itself is not `@RestrictAudit`, so its other columns stay audited).

`User` uses `@DynamicUpdate`, so a stale profile save writes only the columns it changed and
cannot restore an old credential. There is no version column.

## Where credentials are written

- **user-service** writes every new credential (create, set, reset, change). While
  `APP_PASSWORD_HASHING_ENABLED=false` it stores the legacy value; once enabled it stores the hash and
  clears `password`. An account that already has a hash is never downgraded, whatever the flag.
- **auth-service** only reads. It accepts either format and no longer migrates on login.
- **`PasswordHashMigration`** (user-service) converts all remaining legacy rows in one pass.

## Deployment: expand, deploy readers, activate, migrate

**New installs need none of this:** hashing is on by default (`APP_PASSWORD_HASHING_ENABLED` defaults to `true`), and a
database with no users has nothing to migrate. The steps below are for upgrading a database that has legacy credentials;
set `APP_PASSWORD_HASHING_ENABLED=false` explicitly for steps 1 and 2.

`APP_PASSWORD_HASHING_ENABLED` (default `true`) and `APP_PASSWORD_MIGRATION_ENABLED` (default `false`) are passed through
`docker-compose.yml` for user-service; set them in `.env` for compose deployments. Kubernetes environments set them in the ConfigMap (owned by DevOps).

1. Apply `V2026_10_12_001__ADD_PASSWORD_HASH.sql` (adds nullable `password_hash`) via the existing
   Flyway process **before** deploying anything using the new `User` entity.
2. Build common-service, then auth-service and user-service, plus any other consumer of the shared
   `User` entity. Deploy with `APP_PASSWORD_HASHING_ENABLED=false`. Both formats are readable.
3. Drain all old instances and disallow rollback to versions lacking hash support. Set
   `APP_PASSWORD_HASHING_ENABLED=true` on user-service.
4. Run the bulk migration: set `APP_PASSWORD_MIGRATION_ENABLED=true` on a single user-service instance
   and restart it (it refuses to run while hashing is disabled). The job runs on a background thread, so it does
   not delay readiness or trip startup probes however many users there are; watch the log for the result. It
   converts rows in batches of
   `app.password-migration.batch-size` (default 200) and logs `migrated=N skipped=M`. Each row is one
   conditional UPDATE that re-checks the legacy credential it read and `password_hash IS NULL`, so a concurrent
   reset or a second replica cannot be overwritten and the job can be re-run. Skipped rows hold a blank or
   over-128-character credential, which login already rejects; those users need a reset. A failure is logged and the
   job resumes from the remaining rows on the next start. Turn the flag back off afterwards: while it is on, every
   start re-runs the (then empty) job and re-logs skipped rows.
5. Smoke-test web, report web and installed mobile clients: login, failed login, lockout, setup, reset and
   change. Reset on one client and log in on another, including credentials whose HMAC begins with a zero digit.
   Mobile offline login is a separate concern.
6. Verify, without exporting credential values:

   ```sql
   SELECT count(*) FILTER (WHERE password_hash IS NOT NULL) AS migrated,
          count(*) FILTER (WHERE password_hash IS NULL AND password IS NOT NULL) AS legacy,
          count(*) FILTER (WHERE password_hash IS NULL AND password IS NULL) AS not_set
   FROM public."user";
   ```

   `legacy` should be 0 apart from rows the job reported as skipped.

The legacy `password` column is **not** dropped by this release. Once `legacy` is 0 and a bake period has
passed, remove the legacy read path and ship a separate Flyway drop migration. Old backups still contain
reusable legacy credentials and must follow the existing retention/access policy.

## Related work

UHIS-2851 owns browser persistent sessions. Mobile offline credential storage is unchanged. Externalizing or
rotating the shared PII encryption key is a separate coordinated deployment, and UHIS-2648 moves
`passwordHashKey` into a public runtime config, which is acceptable only because it is a public constant.
Update UHIS-1033's BCrypt-only acceptance wording to Argon2id; the ticket already permits it.

## Verification

From common-service: `mvn -Dtest=PasswordCredentialsTest test`, then `mvn -DskipTests install`.
From the user-service repository root:
`mvn -pl user-service,auth-service -Dtest=AuthenticationProviderTest,UserServiceTest -Dsurefire.failIfNoSpecifiedTests=false test`.

The database test runs the real migration job and entity persistence against a disposable PostgreSQL. It
creates and drops tables, and is gated to the exact URL below with test-only credentials:

```sh
docker run --detach --rm --name uhis1033-password-test -e POSTGRES_PASSWORD=uhis1033-test -e POSTGRES_DB=uhis1033_test -p 127.0.0.1:55433:5432 postgres:18-alpine
# Wait until PostgreSQL is ready.
docker exec uhis1033-password-test psql -U postgres -d uhis1033_test -c 'CREATE EXTENSION pgcrypto'
mvn -pl user-service -Dtest=PasswordHashMigrationTest -Dpassword.test.jdbc.url=jdbc:postgresql://127.0.0.1:55433/uhis1033_test test
docker stop uhis1033-password-test
```
