# initdb-seed/

Optional SQL files loaded by `postgres` on **first boot** (i.e. when the
postgres volume is empty). The whole directory is bind-mounted into the
container at `/docker-entrypoint-initdb.d/seed/` and walked by
[`../docker-entrypoint-initdb.sh`](../docker-entrypoint-initdb.sh).

Every file here is **optional**:
- Present → loaded once into the matching database, then never again.
- Absent → init script logs "ℹ No seed file..." and moves on; the
  application's own migrations (Flyway / Liquibase) create the schema
  on first connect.

## Recognised filenames

| File                          | Target DB / schema      | Notes |
|-------------------------------|-------------------------|-------|
| `uhis_starter.sql`            | `uhis_db`               | Imported only if the `user` table is missing. |
| `fhir_starter.sql`            | `fhir_db`               | Currently commented out in the init script — re-enable there if you want it. |
| `report-core-schema.sql`      | `report_db` (`core`)    | Imported only if the `core` schema has no tables yet. |
| `report-report-schema.sql`    | `report_db` (`report`)  | Imported only if the `report` schema has no tables yet. |

## Where the report-etl schemas come from

The two `report-*-schema.sql` files are not maintained here — they live in
the sibling [`report-etl`](../../../report-etl/sql) repo. **Copy** (don't
symlink) them in once:

```sh
# from this directory:
cp ../../../report-etl/sql/core-schema.sql   report-core-schema.sql
cp ../../../report-etl/sql/report-schema.sql report-report-schema.sql
```

> Symlinks won't work: the bind mount into the postgres container doesn't
> follow host-side relative symlinks, so the init script sees the file as
> missing and silently skips the import.

Re-copy after any update to the report-etl schemas.

The `sql/migrations/*.sql` files in report-etl are **manual** in-place
upgrade DDL — they are *not* auto-applied here, and fresh installs don't
need them (the baseline `core-schema.sql` + `report-schema.sql` are
self-sufficient).

## Re-running the seed

The seed only fires when the corresponding table/schema is empty. To force
a re-seed: stop the stack, remove the postgres volume (`docker compose
down -v`), then `docker compose up -d`.

## Why a directory mount, not per-file mounts

Per-file bind mounts (`./uhis_starter.sql:/...:ro`) cause Docker to silently
create an empty *directory* on the host when the source file is missing.
Mounting this single directory (always present thanks to `.gitkeep`)
eliminates that surprise.
