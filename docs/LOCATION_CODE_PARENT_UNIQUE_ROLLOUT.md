# Location (code, parent) unique indexes rollout (UHIS-1872)

## Why this exists

Flyway `V2026_08_18_001__ADD_LOCATION_CODE_PARENT_UNIQUE.sql` **intentionally aborts** if any environment still has UHIS-1872-style duplicate active `(code, parent)` groups. A failed migrate is **expected** on dirty data — not a Flyway defect. Do **not** retry Flyway until inventory is clean.

Partial unique indexes (active, non-blank code) so location-hierarchy bulk upload cannot insert a second row for the same key:

| Table | Index | Key |
|-------|--------|-----|
| division | `division_code_country_active_uidx` | `(code, country_id)` |
| district | `district_code_division_active_uidx` | `(code, division_id)` when division is set |
| chiefdom | `chiefdom_code_district_active_uidx` | `(code, district_id)` |
| village | `village_code_chiefdom_active_uidx` | `(code, chiefdom_id)` |
| sub_village | `sub_village_code_village_active_uidx` | `(code, village_id)` |

### District index

`district_code_division_active_uidx` is largely redundant with existing global `district_code_active_uidx` (`CAST(code AS bigint)`). Same code in two divisions is already illegal. Keep it so the `(code, parent)` story is documented in the DB; **do not treat it as the district source of truth**. spice-service still matches district globally by numeric code (correct for FHIR `partition_id`) and **must catch both index names** on insert races (Postgres may report either).

See [`DISTRICT_CODE_CONSTRAINTS_ROLLOUT.md`](DISTRICT_CODE_CONSTRAINTS_ROLLOUT.md).

## Cross-repo coordinate (user-service + spice-service `feature/uhis-1875`)

**Must ship with spice-service `feature/uhis-1875`.** Same release window per env: inventory → this Flyway → spice-service jar.

spice-service upload **upserts** on these keys and match-and-reuses when Postgres reports a unique violation. Catch logic keys off the **index names in the table above**. For district, catch **both** `district_code_active_uidx` (source of truth) and `district_code_division_active_uidx` (Postgres may report either). That catch only works when this Flyway is live.

| If you deploy… | What happens |
|----------------|----------------|
| **Upsert without indexes** (`feature/uhis-1875` jar, this Flyway not applied) | Duplicates still insert; DB is not a backstop |
| **Indexes without upsert** (this Flyway, old insert-always upload) | Re-upload unique violations bubble to admin as raw DB / **INVALID_FILE (10003)** |

**Required deploy order per env, same window:**

1. **Inventory** — attach output to the release ticket; geo owner merge/soft-delete until every `duplicate_*_count` is **0**; re-run and attach the clean result
2. **This user-service Flyway**
3. **spice-service jar** (`feature/uhis-1875` upsert)

Do **not** ship the spice jar first. Do **not** leave indexes live without the `feature/uhis-1875` jar.

## Pre-deploy checklist (per env: dev / staging / prod)

| Step | Action | Owner |
|------|--------|--------|
| 1 | Backup / snapshot DB (env policy) | **DBA / Platform** |
| 2 | Run read-only inventory SQL (below) against that env | **DBA / Platform** (execute); attach results to the release ticket |
| 3 | If any `duplicate_*_count` &gt; 0: merge or soft-delete extras | **Geo / master-data owner** (product + ops for that country) |
| 4 | Re-run inventory until all counts are **0**; attach the clean result | **Geo / master-data owner** (+ DBA if SQL assist needed) |
| 5 | Promote **user-service** (this Flyway); abort = data not ready — do **not** retry on dirty data | **Release engineer** |
| 6 | Promote **spice-service** `feature/uhis-1875` jar (same window — immediately after Flyway) | **Release engineer** |
| 7 | Smoke: upload once → `created &gt; 0`; same sheet again → `created = 0` | **QA / release engineer** |

Fill concrete names/teams in the release ticket for each env.

## Inventory script (read-only)

Path: [`docs/sql/V2026_08_18_001_location_code_parent_predeploy_inventory.sql`](sql/V2026_08_18_001_location_code_parent_predeploy_inventory.sql)

```bash
# Example — adjust connection for the target env
psql "$DATABASE_URL" -f docs/sql/V2026_08_18_001_location_code_parent_predeploy_inventory.sql
```

**Pass criteria for promote** — all of these are **0**:

- `duplicate_division_code_country_count`
- `duplicate_district_code_division_count`
- `duplicate_chiefdom_code_district_count`
- `duplicate_village_code_chiefdom_count`
- `duplicate_sub_village_code_village_count`

Detail queries (ids per duplicate group) must also be empty. Attach inventory output (dirty and clean) to the release ticket.

## What Flyway does after a clean inventory

1. Preflight `DO $$` (same groups as inventory) — abort with counts + DETAIL samples if dirty
2. Create the five partial unique indexes named above

## Related

- Migration: `user-service/src/main/resources/db/migration/V2026_08_18_001__ADD_LOCATION_CODE_PARENT_UNIQUE.sql`
- spice-service `feature/uhis-1875`: `VillageServiceImpl` (upload upsert + unique-index match-and-reuse on these index names)
