# District code constraints rollout (UHIS-1882 / UHIS-1892)

## Why this exists

Flyway migration `V2026_08_07_001__ADD_DISTRICT_CODE_CONSTRAINTS.sql` **intentionally aborts** if any environment has:

- null / blank / non-numeric / leading-zero / **too-long (&gt; 4 chars)** `district.code`, or
- more than one **active** (`is_deleted = false`) row sharing the same `CAST(code AS bigint)` (partition id)

A failed Flyway run is **expected** when pre-deploy data is dirty — it is not a surprise defect. Run the read-only inventory and fix data **before** promote. If Flyway still aborts, the exception **DETAIL** (and a preceding **NOTICE**) lists sample offending codes / duplicate partition groups for faster remediation; use the full inventory SQL for the complete set.

## Cross-repo coordinate (user-service + spice-service `feature/uhis-1892`)

App-layer writers live in **spice-service** (geo upload + `DistrictServiceImpl` CRUD). Until **this** migration is applied, those paths (and any other writer) can still insert bad codes if validation is not yet deployed. After the migration is live but spice-service validation is not, admin/UI can hit **raw DB** constraint errors.

**Required deploy order per env:**

1. **Data audit** — run inventory; fix until clean  
2. **Apply this user-service migration**  
3. **Deploy spice-service** `feature/uhis-1892` (upload + admin validation) in the same window or immediately after  

Do **not** ship spice-only first (partition key under-protected). Prefer not to leave a long gap after migration before spice-service (operators would see opaque DB failures from old UI).

### Admin create/update API errors (confirmed on spice-service)

`DistrictServiceImpl` already validates before save — no extra work needed for clear API errors:

| Case | HTTP / exception | Code | Message |
|------|------------------|------|---------|
| Missing / non-numeric / leading zero / length &gt; 4 | Bad request | **2103** | District code is invalid. Use a positive integer without leading zeros (e.g. 52). |
| Duplicate numeric / partition id (pre-check or unique-index race) | Conflict | **2104** | District code already exists: {0}. |

Upload duplicate-code skips remain **log-only** (no structured skip report) — see spice-service `VillageService.uploadRegionFile` javadoc.

## Pre-deploy checklist (per env: dev / staging / prod)

| Step | Action | Owner |
|------|--------|--------|
| 1 | Backup / snapshot DB (env policy) | **DBA / Platform** |
| 2 | Run read-only inventory SQL (below) against that env | **DBA / Platform** (execute); attach results to release ticket |
| 3 | If inventory is non-empty: decide keep/merge/correct codes | **Geo / master-data owner** (product + ops for that country) |
| 4 | Apply agreed data fixes; re-run inventory until both counts are **0** | **Geo / master-data owner** (+ DBA if SQL assist needed) |
| 5 | Promote **user-service** (this Flyway); treat abort as “data not ready”, not “retry blindly” | **Release engineer** |
| 6 | Promote **spice-service** `feature/uhis-1892` (same window or immediately after) | **Release engineer** |
| 7 | Smoke: admin district create with bad code → 2103; duplicate → 2104; upload with bad/dup code → skipped + log | **QA / release engineer** |

Fill concrete names/teams in the release ticket for each env (e.g. BRAC/prod may differ from staging).

## Inventory script (read-only)

Path: [`docs/sql/V2026_08_07_001_district_code_predeploy_inventory.sql`](sql/V2026_08_07_001_district_code_predeploy_inventory.sql)

```bash
# Example — adjust connection for the target env
psql "$DATABASE_URL" -f docs/sql/V2026_08_07_001_district_code_predeploy_inventory.sql
```

**Pass criteria for promote**

- Section 1: `invalid_format_row_count = 0` and `duplicate_active_partition_id_count = 0`
- Sections 2–3: no rows

## What Flyway does after a clean inventory

1. Preflight `DO $$` blocks (same rules as inventory) — abort with counts if dirty  
2. `ALTER COLUMN code SET NOT NULL`  
3. `CHECK (code ~ '^[1-9][0-9]*$' AND char_length(code) BETWEEN 1 AND 4)` (`district_code_numeric_chk`) — matches app length ≤ 4 / safe int partition_id  
4. Partial unique index `district_code_active_uidx` on `(CAST(code AS bigint)) WHERE is_deleted = false`

## Data-fix guidance (owners decide)

Not automated — inventory only lists offenders. Typical remediations:

| Issue | Guidance |
|-------|----------|
| `NULL` / blank | Set the official district code (BBS / national id) or soft-delete if obsolete |
| Leading zero (`033`) | Canonicalize to `33` if no collision; otherwise resolve duplicate partition first |
| Non-numeric | Replace with canonical numeric code |
| Too long (&gt; 4 digits) | Shorten to official ≤ 4-digit code (app + CHECK cap for int partition_id) |
| Duplicate partition id | Keep one active row; soft-delete or re-code the other(s) so active `CAST(code AS bigint)` values are unique |

Re-run the inventory after each fix batch. Do **not** “fix” by disabling the migration preflight.

## Related

- Migration: `user-service/src/main/resources/db/migration/V2026_08_07_001__ADD_DISTRICT_CODE_CONSTRAINTS.sql`
- spice-service `feature/uhis-1892`: `VillageServiceImpl` (upload), `DistrictServiceImpl` (CRUD 2103/2104)
